<script setup>
import { t } from "../i18n";
// Aviso de versão nova do próprio app.
// - Confere no máximo uma vez por dia, alguns segundos depois de abrir.
// - "Agora não" não pergunta de novo pela mesma versão; uma mais nova volta a avisar.
// - Dá para desligar os avisos e ligar de novo.
// - Sem internet ou com o GitHub fora do ar, nada aparece.
import { ref, onMounted } from "vue";
import { invoke } from "@tauri-apps/api/core";
import { check } from "@tauri-apps/plugin-updater";
import { relaunch } from "@tauri-apps/plugin-process";
import { openUrl } from "@tauri-apps/plugin-opener";

const KEY_DISABLED = "appUpdate.disabled";
const KEY_SKIPPED = "appUpdate.skippedVersion";
const KEY_LAST_CHECK = "appUpdate.lastCheck";
const ONE_DAY = 24 * 60 * 60 * 1000;

function readPref(key) {
  try { return localStorage.getItem(key); } catch { return null; }
}
function writePref(key, value) {
  try {
    if (value === null) localStorage.removeItem(key);
    else localStorage.setItem(key, value);
  } catch { /* sem armazenamento: só não lembra a escolha */ }
}

const update = ref(null);
const disabled = ref(readPref(KEY_DISABLED) === "1");
const installing = ref(false);
const percent = ref(0);
const error = ref("");

async function checkForUpdate() {
  if (disabled.value) return;
  const last = Number(readPref(KEY_LAST_CHECK) || 0);
  if (Date.now() - last < ONE_DAY) return;
  try {
    const found = await invoke("check_app_update");
    writePref(KEY_LAST_CHECK, String(Date.now()));
    if (found && found.latest !== readPref(KEY_SKIPPED)) {
      update.value = found;
    }
  } catch {
    // Sem internet ou GitHub fora do ar: tenta de novo na próxima abertura.
  }
}

onMounted(() => {
  setTimeout(checkForUpdate, 3000);
});

function notNow() {
  writePref(KEY_SKIPPED, update.value.latest);
  update.value = null;
}

function turnOff() {
  writePref(KEY_DISABLED, "1");
  disabled.value = true;
  update.value = null;
}

function turnOn() {
  writePref(KEY_DISABLED, null);
  writePref(KEY_LAST_CHECK, null);
  disabled.value = false;
  checkForUpdate();
}

async function openPage() {
  try { await openUrl(update.value.url); } catch (e) { error.value = String(e); }
}

async function installNow() {
  error.value = "";
  installing.value = true;
  percent.value = 0;
  try {
    const found = await check();
    if (!found) {
      // A release não tem o arquivo de atualização: baixa pela página.
      installing.value = false;
      await openPage();
      return;
    }
    let total = 0;
    let done = 0;
    await found.downloadAndInstall((event) => {
      if (event.event === "Started") total = event.data.contentLength || 0;
      if (event.event === "Progress") {
        done += event.data.chunkLength;
        if (total) percent.value = Math.min(100, Math.round((done / total) * 100));
      }
      if (event.event === "Finished") percent.value = 100;
    });
    await relaunch();
  } catch (e) {
    installing.value = false;
    error.value = t("update.install_error", { details: e });
  }
}
</script>

<template>
  <div v-if="update" class="update-overlay">
    <div class="update-card">
      <h2>{{ $t('update.title') }}</h2>
      <p class="update-versions">
        {{ $t('update.you_have') }} <strong>{{ update.current }}</strong>. {{ $t('update.out_now_before') }} <strong>{{ update.latest }}</strong> {{ $t('update.out_now_after') }}
      </p>

      <div v-if="update.notes" class="update-notes">{{ update.notes }}</div>

      <div v-if="installing" class="update-progress">
        <div class="update-bar"><div class="update-bar-fill" :style="{ width: percent + '%' }"></div></div>
        <span>{{ percent < 100 ? $t('update.downloading', { percent }) : $t('update.installing') }}</span>
      </div>

      <p v-if="error" class="update-error">{{ error }}</p>

      <div v-if="!installing" class="update-actions">
        <button class="btn-secondary" @click="notNow">{{ $t('update.not_now') }}</button>
        <button v-if="update.can_install" class="btn-primary" @click="installNow">{{ $t('update.install_now') }}</button>
        <button v-else class="btn-primary" @click="openPage">{{ $t('update.open_page') }}</button>
      </div>
      <button v-if="!installing" class="update-off" @click="turnOff">{{ $t('update.turn_off') }}</button>
    </div>
  </div>

  <button v-else-if="disabled" class="update-off-badge" @click="turnOn" :title="$t('update.turn_on_title')">
    {{ $t('update.off_badge') }}
  </button>
</template>

<style scoped>
.update-overlay {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(5, 5, 12, 0.6);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
}

.update-card {
  width: 100%;
  max-width: 520px;
  max-height: calc(100vh - 48px);
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 28px;
  border-radius: 20px;
  background: rgba(26, 26, 46, 0.85);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5), 0 0 40px rgba(233, 69, 96, 0.15);
}

h2 {
  margin: 0;
  font-size: 24px;
  text-align: center;
}

.update-versions {
  margin: 0;
  text-align: center;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
}

.update-versions strong {
  color: #ff6b6b;
}

.update-notes {
  overflow-y: auto;
  min-height: 0;
  max-height: 220px;
  padding: 14px 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  white-space: pre-wrap;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
}

.update-actions {
  display: flex;
  gap: 12px;
}

.update-actions button {
  flex: 1;
}

.update-progress {
  display: flex;
  flex-direction: column;
  gap: 8px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
}

.update-bar {
  height: 10px;
  border-radius: 5px;
  background: rgba(255, 255, 255, 0.08);
  overflow: hidden;
}

.update-bar-fill {
  height: 100%;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  transition: width 0.2s;
}

.update-error {
  margin: 0;
  font-size: 14px;
  color: #ff8a8a;
  text-align: center;
}

.update-off {
  align-self: center;
  background: transparent;
  border: none;
  padding: 4px 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
  box-shadow: none;
}

.update-off:hover {
  color: rgba(255, 255, 255, 0.8);
  transform: none;
}

.update-off-badge {
  position: fixed;
  left: 12px;
  bottom: 10px;
  z-index: 5;
  background: transparent;
  border: none;
  padding: 4px 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  box-shadow: none;
}

.update-off-badge:hover {
  color: rgba(255, 255, 255, 0.75);
  transform: none;
}
</style>
