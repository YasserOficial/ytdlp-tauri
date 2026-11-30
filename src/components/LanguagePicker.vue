<script setup>
// Seletor de idioma no canto de cima. Os idiomas vêm dos arquivos em locales/:
// um arquivo novo aparece aqui sozinho. A escolha fica salva e também vale para
// as mensagens do Rust (erros e progresso).
import { watch } from "vue";
import { invoke } from "@tauri-apps/api/core";
import { languages, locale, setLocale, t } from "../i18n";

function tellRust(code) {
  invoke("set_language", { lang: code }).catch(() => {});
}

tellRust(locale.value);
watch(locale, tellRust);
</script>

<template>
  <label class="language-picker" :title="t('language.label')">
    <span aria-hidden="true">🌐</span>
    <select :value="locale" :aria-label="t('language.label')" @change="setLocale($event.target.value)">
      <option v-for="lang in languages" :key="lang.code" :value="lang.code">{{ lang.name }}</option>
    </select>
  </label>
</template>

<style scoped>
.language-picker {
  position: fixed;
  top: 12px;
  right: 14px;
  z-index: 20;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 6px 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.language-picker select {
  width: auto;
  padding: 4px 6px;
  border: none;
  border-radius: 999px;
  background: transparent;
  color: inherit;
  font-size: 13px;
  cursor: pointer;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
}

.language-picker select:focus {
  outline: none;
  box-shadow: none;
}

.language-picker option {
  background: #1a1a2e;
  color: #fff;
}
</style>
