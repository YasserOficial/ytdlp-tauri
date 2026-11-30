# Decisões

O porquê das escolhas do YT-DLP GUI, para quem for mexer no projeto. O que mudou em cada versão está nos commits e nas [releases](https://github.com/YasserOficial/ytdlp-tauri/releases); aqui fica o motivo. Planos futuros estão no [roadmap](ROADMAP.md).

## Princípios

- **O app é para quem não é técnico.** Passos grandes e destacados, uma decisão por tela, poucos elementos, o importante bem grande. Densidade e aparência "nativa" ficam em segundo plano.
- **O visual é identidade.** Fundo escuro com os ícones caindo, vidro fosco, vermelho, emoji nos títulos. O fundo animado é parte da arte e fica atrás do conteúdo. Mexer no visual é corrigir defeito dentro desse estilo, não redesenhar.
- **A interface e o agente usam o mesmo código.** O download, a limpeza e as correções valem para os dois. O agente é o mesmo programa sem janela.

## 0.1.6 — downloads que não perdem arquivo

- **Falha parcial não apaga o que terminou.** Com `--ignore-errors`, o yt-dlp sai com código 1 se um item da lista falhar, mesmo baixando os outros. Antes, isso apagava todos os arquivos. Agora só as sobras saem: `.part`, `.ytdl` e os pedaços `titulo.fNNN.ext` que não chegaram a ser juntados. No modo áudio, só conta como pronto o `.mp3` final.
- **"Só este vídeo" usa uma URL sem `list=`.** Com `list=` na URL, o yt-dlp baixa a lista inteira.
- **Download cancelável**, por um botão e pelo processo: no Windows com `taskkill /T`, que também derruba o ffmpeg.
- **`get_formats` virou `async`.** Comando Tauri síncrono roda na thread principal e congelava a janela enquanto o yt-dlp respondia.
- **Esperas ativas trocadas por `spawn_blocking`.** O laço que conferia a cada 50 ms prendia uma thread do runtime sem necessidade.

## 0.1.7 — navegação e defeitos de tela

- **"Voltar" volta para a última decisão.** A verificação de acesso e o resumo "é uma rádio, 50 vídeos" não pedem nada da pessoa, então não são destino do Voltar. O botão diz para onde vai (Link, Escolha, Itens, Formato).
- **"Cancelar" em todo passo.** Antes não havia saída a não ser voltar passo a passo.
- **A escolha do passo 2 fica guardada no App.** Ao voltar, o componente era montado de novo e perdia "só este vídeo / baixar tudo / selecionar". "Baixar tudo" já leva todos os itens e pula a seleção.
- **Trocar o link descarta o que veio dele.** Sem isso, um link novo mostrava os itens do anterior.
- **"Cancelar download" fica na barra de baixo.** Dentro do painel ele ficava cortado na janela de 900×700. O painel rola em vez de esconder o que não cabe.
- **A estimativa de tamanho é um rodapé do painel.** Antes era uma caixa escura solta e se sobrepunha ao resumo.
- **Arquivo de cookies como opção avançada.** O caminho principal continua sendo o Firefox. O `cookies.txt` fica numa área "Avançado", para não confundir quem é iniciante.
- **Redesenho compacto descartado.** Uma versão mais densa e "nativa" foi feita e revertida: perdia justamente a clareza para iniciantes e o fundo animado. Ficaram só as correções de defeito.

## 0.1.8 — agente

- **Processos filhos não herdam a entrada.** No MCP, a entrada do agente é o canal do protocolo. No Windows, um filho que herda esse pipe trava ao iniciar enquanto o agente espera a próxima mensagem nele, e o download pelo MCP nunca saía. Isso também impede um filho de ler mensagens do protocolo.
- **Checagem de update do yt-dlp a cada 6 horas, não em todo comando.** Antes, cada comando abria o yt-dlp duas vezes só para ver a versão e consultava o GitHub duas vezes, uns 10 s no total. A checagem continua porque o yt-dlp quebra quando os sites mudam. O estado fica em `tools/update-check.json`, e a versão instalada só é lida de novo quando o arquivo do yt-dlp muda.
- **O agente atualiza o yt-dlp sozinho.** Diferente da interface, não há ninguém para clicar em "Atualizar". Ele só mexe no yt-dlp que o app instalou, nunca num do sistema, e avisa em `ytdlp_updated`. Se não conseguir trocar o arquivo, segue com a versão atual e tenta de novo depois.
- **MCP com progresso e cancelamento.** As chamadas rodam em outra thread para o servidor continuar respondendo. É um download por vez, para o cancelamento saber qual processo parar.
- **Descrições das ferramentas MCP em português, por enquanto.** O roadmap de idiomas prevê passá-las para inglês, que é o padrão do ecossistema.

## Android no repositório

- **Sem chave de assinatura própria.** O APK de release é assinado com a chave de teste do computador. O app não guarda nada importante, e reinstalar não é problema, então não vale o cuidado de guardar uma chave e uma senha para sempre. Se a chave mudar, a versão nova pede para desinstalar a antiga. Os APKs antigos já tinham sido assinados com uma chave de teste que não existe mais.

- **Builds no GitHub Actions, release em rascunho.** Uma tag `v*` compila as três plataformas e cria um rascunho com os 7 arquivos; as notas continuam escritas à mão antes de publicar. O APK assina com a chave de teste deste computador, guardada no segredo `ANDROID_DEBUG_KEYSTORE`, para sair com a mesma assinatura do build local.

## Atualização automática do app

- **Quem decide se há versão nova é a API do GitHub, não o `latest.json`.** O comando `check_app_update` lê a última release e as notas dela, nas duas plataformas. No Windows, "Atualizar agora" usa o plugin do Tauri, que baixa o instalador, confere a assinatura e instala. Se a release não tiver `latest.json`, o botão abre a página.
- **Sem chave pública, o Windows também só avisa.** Com `plugins.updater.pubkey` vazio, o plugin não confere o instalador; o comando devolve `can_install: false` e o botão abre a página. Basta pôr a chave para o "Atualizar agora" aparecer.
- **Linux só avisa.** O plugin do Tauri 2.9 não instala `.deb`, e publicar um AppImage só para isso seria mais um arquivo em toda release.
- **Instalação continua por máquina.** A atualização pede administrador uma vez; trocar para por usuário mudaria a pasta do app e do agente para quem já usa.
- **Chave do updater sem senha.** Mesmo motivo da chave do Android: perder a chave só obriga quem usa o app a baixar a próxima versão na mão.
- **O build local não precisa da chave.** A assinatura do updater só é ligada no GitHub Actions (`createUpdaterArtifacts` por `--config`), para `npm run tauri build` continuar funcionando sem segredo nenhum.
- **Plugins na mesma versão do Tauri.** `tauri-plugin-updater` 2.9 e `tauri-plugin-process` 2.3, e `@tauri-apps/api` fixo em 2.9. As versões mais novas dos plugins puxavam o Tauri inteiro para 2.12, e o `tauri build` recusa JS e Rust em versões diferentes.

## Idiomas

- **Um arquivo por idioma, o mesmo para as três plataformas.** `locales/<idioma>.json` com chaves planas (`step1.title`). A interface lê pelo Vite, o Rust embute pelo `build.rs` e o Android copia para o APK pelo Gradle. Nenhum lugar tem lista de idiomas para manter.
- **Uma `t()` própria em cada lado, em vez de biblioteca.** Precisava ser o mesmo formato no JavaScript, no Rust e no Kotlin: variáveis `{nome}`, plural `one`/`other` pela variável `count`, português como reserva e a chave aparecendo quando falta em todos.
- **No Android, JSON e não `strings.xml`.** Converter para o formato do Android exigiria escapar aspas, apóstrofos e `%` e trocar variáveis por posição. Lendo o JSON, a `t()` funciona até no ViewModel e no serviço de notificação, sem `Context`. O `strings.xml` ficou só com o nome do app.
- **O Android não tem seletor dentro do app.** Segue o idioma do sistema, e no Android 13+ a escolha por app fica nas configurações, com a lista gerada dos arquivos (`locales_config.xml`).
- **Idioma desconhecido cai no inglês, não no português.** Quem usa o sistema em espanhol entende mais inglês que português. O português continua como reserva de texto que falte num idioma.
- **Descrições das ferramentas MCP sempre em inglês.** É o que os modelos de linguagem e os clientes MCP esperam; as mensagens do agente seguem o idioma.
- **O `.msi` continua só em inglês.** Gerar um por idioma mudaria o nome do arquivo da release. O instalador principal (NSIS) escolhe entre inglês e português pelo idioma do Windows.

## Ambiente de build

- **Windows com toolchain GNU.** O `gcc` precisa ser de 64 bits; com um de 32 bits no PATH, o `zstd-sys` não compila.
- **Testes do Rust rodam no Linux.** No Windows, o executável de teste do crate não abre por causa da DLL do Tauri.
- **Rust 1.91.1 fixo no build do Windows no GitHub.** O Rust 1.100 mudou a pasta de build (`build/<pacote>/<hash>/out`), e o tauri-build 2.5 não acha mais o `WebView2Loader.dll` nela. Ao atualizar o Tauri, testar se dá para tirar a fixação. Numa máquina limpa, o DLL é copiado do pacote do `webview2-com-sys` antes do build, porque o Tauri confere os recursos antes de compilar.
- **O `.deb` é compilado no Ubuntu,** para depender das bibliotecas do Ubuntu 24.04.
