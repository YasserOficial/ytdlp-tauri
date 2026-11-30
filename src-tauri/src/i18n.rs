//! Textos do app em vários idiomas. Os arquivos são os mesmos da interface
//! (`locales/*.json` na raiz), embutidos no executável pelo `build.rs`, então o
//! agente funciona sem nenhum arquivo ao lado.
//!
//! Regras iguais às da `t()` da interface:
//! - variáveis `{nome}` são trocadas pelos valores passados;
//! - plural simples: um valor `{ "one": ..., "other": ... }` escolhe pela variável `count`;
//! - faltando no idioma escolhido, usa o português; faltando lá também, mostra a chave.

use std::collections::HashMap;
use std::sync::{OnceLock, RwLock};

include!(concat!(env!("OUT_DIR"), "/locales.rs"));

/// Idioma base e reserva.
pub const BASE: &str = "pt-BR";

static PARSED: OnceLock<HashMap<String, serde_json::Value>> = OnceLock::new();
static CURRENT: RwLock<String> = RwLock::new(String::new());

fn parsed() -> &'static HashMap<String, serde_json::Value> {
    PARSED.get_or_init(|| {
        LOCALES
            .iter()
            .filter_map(|(code, text)| Some((code.to_string(), serde_json::from_str(text).ok()?)))
            .collect()
    })
}

/// Códigos e nomes dos idiomas disponíveis, como ("en", "English").
pub fn available() -> Vec<(String, String)> {
    let mut list: Vec<(String, String)> = parsed()
        .iter()
        .map(|(code, data)| {
            let name = data["_language"].as_str().unwrap_or(code).to_string();
            (code.clone(), name)
        })
        .collect();
    list.sort();
    list
}

/// Escolhe o idioma disponível mais próximo: "pt" e "pt-PT" viram "pt-BR",
/// "en-US" vira "en". Sem nada parecido, inglês (ou o português, se não houver inglês).
pub fn resolve(requested: &str) -> String {
    let requested = requested.trim().replace('_', "-");
    let codes: Vec<&String> = parsed().keys().collect();
    if let Some(code) = codes.iter().find(|c| c.eq_ignore_ascii_case(&requested)) {
        return code.to_string();
    }
    let prefix = requested.split('-').next().unwrap_or("").to_ascii_lowercase();
    if !prefix.is_empty() {
        if let Some(code) = codes
            .iter()
            .find(|c| c.split('-').next().unwrap_or("").eq_ignore_ascii_case(&prefix))
        {
            return code.to_string();
        }
    }
    if parsed().contains_key("en") {
        "en".to_string()
    } else {
        BASE.to_string()
    }
}

/// Idioma do sistema operacional, já resolvido para um disponível.
pub fn system_language() -> String {
    resolve(&sys_locale::get_locale().unwrap_or_default())
}

pub fn set_language(requested: &str) {
    let code = resolve(requested);
    if let Ok(mut current) = CURRENT.write() {
        *current = code;
    }
}

/// Idioma em uso. Sem escolha feita, o do sistema.
pub fn current() -> String {
    let chosen = CURRENT.read().map(|c| c.clone()).unwrap_or_default();
    if chosen.is_empty() {
        system_language()
    } else {
        chosen
    }
}

fn lookup(lang: &str, key: &str) -> Option<&'static serde_json::Value> {
    parsed().get(lang)?.get(key)
}

/// Texto pela chave, no idioma em uso.
pub fn t(key: &str) -> String {
    tv(key, &[])
}

/// Texto pela chave, com variáveis `{nome}` e plural pela variável `count`.
pub fn tv(key: &str, vars: &[(&str, String)]) -> String {
    let lang = current();
    let value = lookup(&lang, key).or_else(|| lookup(BASE, key));
    let Some(value) = value else {
        return key.to_string();
    };
    let template = match value {
        serde_json::Value::String(text) => text.as_str(),
        serde_json::Value::Object(forms) => {
            let count = vars
                .iter()
                .find(|(name, _)| *name == "count")
                .and_then(|(_, v)| v.parse::<i64>().ok());
            let form = if count == Some(1) { "one" } else { "other" };
            forms
                .get(form)
                .or_else(|| forms.get("other"))
                .and_then(|v| v.as_str())
                .unwrap_or(key)
        }
        _ => key,
    };
    let mut text = template.to_string();
    for (name, value) in vars {
        text = text.replace(&format!("{{{name}}}"), value);
    }
    text
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn every_locale_parses() {
        for (code, text) in LOCALES {
            assert!(
                serde_json::from_str::<serde_json::Value>(text).is_ok(),
                "{code}.json não é um JSON válido"
            );
        }
    }

    #[test]
    fn resolves_close_languages() {
        assert_eq!(resolve("pt"), "pt-BR");
        assert_eq!(resolve("pt_PT"), "pt-BR");
        assert_eq!(resolve("en-US"), "en");
        assert_eq!(resolve("xx"), "en");
    }

    #[test]
    fn missing_key_shows_the_key() {
        assert_eq!(t("test.missing_key"), "test.missing_key");
    }
}
