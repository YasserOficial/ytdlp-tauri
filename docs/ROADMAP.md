# Roadmap

Os planos maiores do YT-DLP GUI. Cada item tem o porquê, como fica e as fases. Os três itens estão prontos. O que falta: instalar com um clique no Windows, que espera a chave do updater. O motivo das escolhas já feitas está em [DECISOES.md](DECISOES.md).

| Item | Situação | Detalhes |
|---|---|---|
| Unificação dos projetos no GitHub (desktop + Android) | ✅ Pronto | nesta página |
| Atualização automática do app pelo GitHub | ✅ Pronto, exceto instalar com um clique no Windows, que espera a chave | nesta página |
| Suporte a vários idiomas (português e inglês primeiro) | ✅ Pronto | [ROADMAP-idiomas.md](ROADMAP-idiomas.md) |

**Ordem sugerida:** primeiro a unificação, porque ela traz os builds automáticos no GitHub, e a atualização automática depende deles. Depois a atualização automática. Os idiomas por último, já cobrindo as três plataformas de uma vez.

---

## Unificação dos projetos no GitHub

**Hoje:** o app Android é um projeto separado (Kotlin, Jetpack Compose, youtubedl-android) que existe só no computador, em `OneDrive\Documentos\ytdlp-android`, sem Git e sem GitHub. Os APKs (156 MB universal, 54 MB só arm64) também estão só lá.

**Objetivo:** um repositório e uma página de download para as três plataformas. O código de cada uma continua como está.

### Como fica

```
ytdlp-tauri/
  src/  src-tauri/  ...   ← desktop, onde já está (nada se move)
  android/                ← o projeto Kotlin inteiro
  docs/
  README.md               ← uma página para Windows, Linux e Android
```

- **Releases:** cada versão traz os instaladores de Windows e Linux, os agentes e o APK do Android.
- **Versão:** o Android segue o número do desktop, lido do `package.json`, para uma versão valer para todas as plataformas. O `versionCode` interno sai do mesmo número e só cresce.
- **O desktop não vai para `desktop/`:** só ficaria mais simétrico, e quebraria os caminhos de build, os scripts e o README sem ganho.

### Atenção antes de começar

1. **Assinatura do Android.** Decidido: sem chave própria. O APK é assinado com a chave de teste do computador (`~/.android/debug.keystore`). O app não guarda nada importante, então, se a chave mudar (computador formatado, build em outra máquina), basta desinstalar e instalar de novo. Uma chave própria continua possível pelas variáveis `ANDROID_KEYSTORE_*`.
2. **O que não entra no Git:** builds, `.gradle`, `local.properties`, os APKs, o `ytdlp.zip` e a pasta `.github/java-upgrade` (registros de uma ferramenta, não automação). O `.gitignore` do projeto já cobre quase tudo; o código tem só 463 KB.

### Fases

1. **Assinatura.** ✅ O release assina com a chave de teste do computador, ou com uma chave indicada por variáveis de ambiente.
2. **Entrada no repositório.** ✅ Projeto em `android/`, limpo, num commit próprio.
3. **Versão alinhada.** ✅ O Gradle lê a versão do `package.json` da raiz; o `versionCode` sai dela (0.1.8 → 108). Subir a versão do desktop já sobe a do Android.
4. **README único.** ✅ Seção "No Android" (instalar o APK fora da loja, reinstalar se a assinatura mudar, login pelo navegador interno), Android em "Como baixar" e o build do APK em "Desenvolvimento". O README antigo de `android/` saiu.
5. **Releases com APK.** ✅ Desde a 0.1.9: `YT-DLP-GUI_<versão>_android-universal.apk` e `YT-DLP-GUI_<versão>_android-arm64.apk`.
6. **Builds automáticos (GitHub Actions).** ✅ Workflow em `.github/workflows/build.yml`: Windows (toolchain GNU, igual ao build local), Linux (Ubuntu 24.04) e Android. Rodando à mão, gera os 7 arquivos como artefatos; com uma tag `v*`, cria um rascunho de release com eles, e as notas continuam escritas à mão. O APK assina com a chave de teste deste computador, guardada no segredo `ANDROID_DEBUG_KEYSTORE`. O Windows usa o Rust 1.91.1 fixo (ver [DECISOES.md](DECISOES.md)). Isso também prepara a atualização automática, que precisa de arquivos assinados em toda release.

**Fica fora:** reescrever o Android com Tauri para ter código único. O yt-dlp no Android precisa de um Python embutido, que é o que a youtubedl-android resolve; seria praticamente refazer o app.

---

## Atualização automática do app pelo GitHub

**Hoje:** o app só atualiza o yt-dlp. O próprio app não avisa quando sai versão nova; a pessoa precisa voltar ao GitHub, baixar e instalar na mão. O agente instalado junto com o app fica na versão do app. O agente avulso (`.zip`/`.tar.gz`) também não avisa.

**Objetivo:** ao abrir, o app descobre se há versão nova no GitHub, mostra o que mudou e atualiza com um clique, com a garantia de que o arquivo veio mesmo da release oficial.

### Como fica, por plataforma

- **Windows (instalador `.exe` e `.msi`):** plugin oficial de atualização do Tauri (`tauri-plugin-updater`). A cada release vai junto um `latest.json` com a versão, as notas e o link de cada arquivo, e cada instalador ganha uma assinatura (`.sig`). O app baixa, confere a assinatura com a chave pública embutida, instala e reinicia.
- **Linux (`.deb`):** decidido: o app só avisa e abre a página da release. O plugin do Tauri 2.9 não atualiza `.deb`, e um AppImage seria mais um arquivo para manter.
- **Android:** o app consulta a última release pela API do GitHub e oferece baixar o APK novo. A instalação passa pela tela do próprio Android (precisa da permissão de instalar apps de outras fontes). Se a assinatura mudar entre versões, o Android recusa instalar por cima e o app precisa orientar a desinstalar antes.
- **Agente:** o instalado é atualizado junto com o app. O avulso ganha um aviso no `tools` quando há versão nova e, talvez, um comando `self-update`.

### Experiência na interface

- Checagem ao abrir, sem atrasar a tela inicial, e no máximo uma vez por dia.
- Aviso com a versão nova e as notas da release, e os botões **Atualizar agora** e **Agora não**.
- "Agora não" não pergunta de novo pela mesma versão; uma versão mais nova volta a avisar.
- Opção para desligar a checagem.
- Sem internet ou com o GitHub fora do ar, nada aparece e o app segue normal.

### Atenção antes de começar

1. **Chave de assinatura das atualizações (desktop).** O Tauri usa um par de chaves próprio: a pública fica no app, a privada assina cada release. A privada nunca vai para o repositório. **Perdida a chave privada, os apps instalados não aceitam mais nenhuma atualização** e todo mundo precisa reinstalar na mão.
2. **Instalação por máquina pede administrador.** Decidido: continua `perMachine`. Cada atualização abre a confirmação de administrador do Windows uma vez. Trocar para `currentUser` mudaria a pasta do app e do agente (o README e as configurações MCP apontam para `C:\Program Files`) e deixaria duas instalações em quem já tem o app.
3. **Toda release precisa sair assinada e com o `latest.json`.** À mão é fácil esquecer; com os builds automáticos da unificação isso sai sozinho.

### Fases

1. **Chaves e configuração.** Plugin configurado (`tauri-plugin-updater` 2.9, endereço do `latest.json` na última release). **Falta:** gerar o par de chaves (`npx tauri signer generate --ci -w ~/.tauri/ytdlp-tauri-updater.key`), pôr a pública em `plugins.updater.pubkey` no `tauri.conf.json` e a privada no segredo `TAURI_SIGNING_PRIVATE_KEY`. Enquanto a chave pública estiver vazia, o Windows também só avisa e abre a página, como o Linux.
2. **Release assinada.** O workflow já assina o instalador quando o segredo existe e põe o `latest.json` no rascunho da release. **Falta:** publicar a primeira versão com o updater. A partir dela, as seguintes chegam sozinhas.
3. **Aviso na interface.** ✅ `UpdateNotice.vue`: versão, notas da release, "Atualizar agora" (Windows) ou "Abrir a página da versão" (Linux), "Agora não" e "Não avisar mais", com um botão discreto para ligar de novo.
4. **Linux.** ✅ Só avisa e abre a página.
5. **Android.** ✅ `AppUpdateChecker.kt` e `UpdateNotice.kt`: mesmas regras do desktop. "Baixar" abre no navegador o APK certo para o aparelho (arm64 ou universal), e o Android instala por cima ao abrir o arquivo.
6. **Agente avulso.** ✅ O `tools` e a ferramenta MCP `check_tools` trazem `app_update` (`current`, `latest`, `url`) quando há versão nova. Sem `self-update`: o agente instalado sai junto com o app, e o avulso é só baixar de novo.

**Pronto quando** uma instalação da versão com o updater receber a versão seguinte sozinha, conferida pela assinatura, no Windows e no Android, e o Linux pelo menos avisar.
