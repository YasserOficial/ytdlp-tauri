package com.ytdlp.gui.util

import android.content.Context
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.util.Locale

/**
 * Textos do app em vários idiomas, lidos dos mesmos `locales/<idioma>.json` da raiz do
 * projeto (o Gradle copia os arquivos para dentro do APK). Um idioma novo é só
 * mais um arquivo na pasta.
 *
 * Mesmas regras da interface e do Rust:
 * - variáveis `{nome}` são trocadas pelos valores passados;
 * - plural simples: um valor `{ "one": ..., "other": ... }` escolhe pela variável `count`;
 * - faltando no idioma escolhido, usa o português; faltando lá também, mostra a chave.
 *
 * O idioma segue o do sistema (no Android 13+, também o escolhido para o app
 * nas configurações).
 */
object I18n {
    const val BASE = "pt-BR"
    private var messages: Map<String, JsonObject> = emptyMap()

    fun init(context: Context) {
        val assets = context.assets
        load((assets.list("locales") ?: emptyArray())
            .filter { it.endsWith(".json") }
            .associate { file ->
                file.removeSuffix(".json") to assets.open("locales/$file").bufferedReader().use { it.readText() }
            })
    }

    /** Idioma -> conteúdo do JSON. Separado do [init] para os testes. */
    internal fun load(files: Map<String, String>) {
        messages = files.mapValues { JsonParser.parseString(it.value).asJsonObject }
    }

    /** Escolhe o idioma disponível mais próximo: "pt-PT" vira "pt-BR", "en-US" vira "en". */
    fun resolve(requested: String): String {
        val wanted = requested.replace('_', '-')
        messages.keys.firstOrNull { it.equals(wanted, ignoreCase = true) }?.let { return it }
        val prefix = wanted.substringBefore('-').lowercase()
        messages.keys.firstOrNull { it.substringBefore('-').lowercase() == prefix }?.let { return it }
        return if ("en" in messages) "en" else BASE
    }

    fun current(): String = resolve(Locale.getDefault().toLanguageTag())

    private fun lookup(lang: String, key: String): JsonElement? =
        messages[lang]?.get(key)?.takeIf { !it.isJsonNull }

    /** Texto pela chave, com variáveis `{nome}` e plural pela variável `count`. */
    fun t(key: String, vararg vars: Pair<String, Any?>): String {
        val value = lookup(current(), key) ?: lookup(BASE, key) ?: return key
        var text = if (value.isJsonObject) {
            val count = vars.firstOrNull { it.first == "count" }?.second?.toString()?.toLongOrNull()
            val forms = value.asJsonObject
            (forms.get(if (count == 1L) "one" else "other") ?: forms.get("other"))?.asString ?: key
        } else {
            value.asString
        }
        for ((name, v) in vars) {
            text = text.replace("{$name}", v?.toString() ?: "")
        }
        return text
    }
}

/** Atalho para [I18n.t]. */
fun t(key: String, vararg vars: Pair<String, Any?>): String = I18n.t(key, *vars)
