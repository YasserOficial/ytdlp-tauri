// Confere os idiomas: o que falta ou sobra em cada locales/*.json comparado ao
// português, variáveis {nome} diferentes, e chaves usadas no código que não
// existem no português. Sai com código 1 se achar problema.
//   npm run i18n:check
import fs from "node:fs";
import path from "node:path";

const root = path.resolve(path.dirname(new URL(import.meta.url).pathname.replace(/^\/(\w:)/, "$1")), "..");
const dir = path.join(root, "locales");
const BASE = "pt-BR";
const load = (code) => JSON.parse(fs.readFileSync(path.join(dir, `${code}.json`), "utf8"));
const base = load(BASE);
const vars = (value) =>
  [...JSON.stringify(value).matchAll(/\{(\w+)\}/g)].map((m) => m[1]).sort().join(",");

let problems = 0;
const report = (msg) => { problems++; console.log("  " + msg); };

for (const file of fs.readdirSync(dir).filter((f) => f.endsWith(".json"))) {
  const code = file.replace(".json", "");
  if (code === BASE) continue;
  const data = load(code);
  console.log(`${code}:`);
  const before = problems;
  for (const key of Object.keys(base)) {
    if (key.startsWith("_")) continue;
    if (!(key in data)) report(`falta: ${key}`);
    else if (vars(data[key]) !== vars(base[key])) report(`variáveis diferentes: ${key}`);
  }
  for (const key of Object.keys(data)) {
    if (!key.startsWith("_") && !(key in base)) report(`sobra: ${key}`);
  }
  if (problems === before) console.log("  ok");
}

// Chaves usadas no código: t("x"), tv("x", ...), $t('x'), tr(R.string...) não conta.
const used = new Set();
const walk = (d, exts) => {
  for (const entry of fs.readdirSync(d, { withFileTypes: true })) {
    const full = path.join(d, entry.name);
    if (entry.isDirectory()) {
      if (!["node_modules", "target", "build", "gen", "dist"].includes(entry.name)) walk(full, exts);
    } else if (exts.some((e) => entry.name.endsWith(e))) {
      const text = fs.readFileSync(full, "utf8");
      for (const m of text.matchAll(/\b(?:t|tv|\$t)\(\s*["'`]([a-z0-9_]+(?:\.[a-z0-9_]+)+)["'`]/g)) used.add(m[1]);
    }
  }
};
walk(path.join(root, "src"), [".vue", ".js"]);
walk(path.join(root, "src-tauri", "src"), [".rs"]);
walk(path.join(root, "android", "app", "src", "main", "java"), [".kt"]);
console.log("código:");
const before = problems;
for (const key of [...used].sort()) if (!key.startsWith("test.") && !(key in base)) report(`usada no código e ausente em ${BASE}.json: ${key}`);
if (problems === before) console.log(`  ok (${used.size} chaves usadas)`);

process.exit(problems ? 1 : 0);
