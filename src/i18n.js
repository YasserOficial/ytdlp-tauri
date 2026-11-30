// Textos do app em vários idiomas. Cada idioma é um arquivo em locales/ na raiz;
// um arquivo novo aparece sozinho no seletor, sem mexer em código. O Rust usa
// os mesmos arquivos com as mesmas regras (src-tauri/src/i18n.rs).
//
// - Variáveis {nome} são trocadas pelos valores passados.
// - Plural simples: um valor { "one": ..., "other": ... } escolhe pela variável count.
// - Faltando no idioma escolhido, usa o português; faltando lá também, mostra a chave.
import { ref } from "vue";

export const BASE = "pt-BR";
const STORAGE_KEY = "lang";

const files = import.meta.glob("../locales/*.json", { eager: true, import: "default" });
const messages = Object.fromEntries(
  Object.entries(files).map(([path, data]) => [path.split("/").pop().replace(".json", ""), data])
);

/** Idiomas disponíveis, como [{ code: "en", name: "English" }]. */
export const languages = Object.entries(messages)
  .map(([code, data]) => ({ code, name: data._language || code }))
  .sort((a, b) => a.name.localeCompare(b.name));

/** Escolhe o idioma disponível mais próximo: "pt-PT" vira "pt-BR", "en-US" vira "en". */
export function resolve(requested) {
  const wanted = String(requested || "").replace("_", "-");
  const codes = Object.keys(messages);
  const exact = codes.find((c) => c.toLowerCase() === wanted.toLowerCase());
  if (exact) return exact;
  const prefix = wanted.split("-")[0].toLowerCase();
  const close = prefix && codes.find((c) => c.split("-")[0].toLowerCase() === prefix);
  if (close) return close;
  return messages.en ? "en" : BASE;
}

function readSaved() {
  try { return localStorage.getItem(STORAGE_KEY); } catch { return null; }
}

/** Idioma em uso: o escolhido e salvo, ou o do sistema. */
export const locale = ref(resolve(readSaved() || navigator.language || BASE));

export function setLocale(code) {
  locale.value = resolve(code);
  try { localStorage.setItem(STORAGE_KEY, locale.value); } catch { /* só não lembra */ }
  document.documentElement.lang = locale.value;
}

document.documentElement.lang = locale.value;

/** Texto pela chave, com variáveis {nome} e plural pela variável count. */
export function t(key, vars = {}) {
  let value = messages[locale.value]?.[key] ?? messages[BASE]?.[key];
  if (value === undefined) return key;
  if (typeof value === "object") {
    value = (vars.count === 1 ? value.one : value.other) ?? value.other ?? key;
  }
  return String(value).replace(/\{(\w+)\}/g, (match, name) =>
    vars[name] === undefined ? match : String(vars[name])
  );
}
