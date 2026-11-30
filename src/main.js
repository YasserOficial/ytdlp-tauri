import { createApp } from "vue";
import App from "./App.vue";
import { t } from "./i18n";

const app = createApp(App);
// $t nos templates; nos <script setup>, importar { t } de "./i18n".
app.config.globalProperties.$t = t;
app.mount("#app");
