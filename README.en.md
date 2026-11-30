<p align="center">
  <img src="src-tauri/icons/128x128.png" width="96" alt="YT-DLP GUI icon">
</p>

<h1 align="center">YT-DLP GUI</h1>

<p align="center">
  A graphical app for Windows, Linux and Android that downloads video and audio with
  <a href="https://github.com/yt-dlp/yt-dlp">yt-dlp</a> and FFmpeg.
  On the computer, the same flow also works without a window, for scripts and agents.
</p>

<p align="center">
  <img alt="Tauri 2" src="https://img.shields.io/badge/Tauri-2-24C8DB?logo=tauri&logoColor=white">
  <img alt="Vue 3" src="https://img.shields.io/badge/Vue-3-4FC08D?logo=vuedotjs&logoColor=white">
  <img alt="Windows" src="https://img.shields.io/badge/Windows-10%2F11-0078D6?logo=windows&logoColor=white">
  <img alt="Linux" src="https://img.shields.io/badge/Linux-Ubuntu%2024.04-E95420?logo=linux&logoColor=white">
  <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white">
</p>

<p align="center">
  <a href="https://github.com/YasserOficial/ytdlp-tauri/releases/latest">Download the latest version</a> · <a href="README.md">Português</a>
</p>

A step-by-step assistant: paste the link, choose what to download, the format and the folder. On first launch the app installs yt-dlp by itself. On Windows it also installs FFmpeg; on Linux it uses the system `ffmpeg` when it is already in the PATH and downloads one otherwise.

## What it does

- Downloads a video, a playlist or a radio
- Lets you pick items from a list before starting
- Saves as video (best, 1080p, 720p, 480p, 360p) or audio (best, 320, 256, 192, 128 kbps)
- Shows the duration, an estimated size and a summary of the chosen quality
- Uses the Firefox cookies when the content needs a sign-in, without exporting a file, or a `cookies.txt` (advanced option)
- Waits a minute after a YouTube block before asking again
- Goes back through the steps without asking the site again
- Shows progress, speed and time left, can be cancelled at any time and shows the real error if the download fails
- Opens the folder when the download finishes
- Works in Portuguese or English: the app follows the system language, and the 🌐 picker in the top corner switches it right away

## Download

The current version is **0.1.10**, in [Releases](https://github.com/YasserOficial/ytdlp-tauri/releases/tag/v0.1.10).

- **Windows:** `YT-DLP GUI_0.1.10_x64-setup.exe` (NSIS installer). The `.msi` is the alternative. The installer asks for administrator permission.
- **Linux (Ubuntu 24.04 and derivatives):** `YT-DLP GUI_0.1.10_amd64.deb`. Install it with `sudo apt install ./YT-DLP\ GUI_0.1.10_amd64.deb` so apt brings WebKitGTK along. The package depends on `libwebkit2gtk-4.1-0` and `libgtk-3-0`. Those names do not exist on Ubuntu 22.04, so this `.deb` does not work there.
- **Android 7.0 or newer:** `YT-DLP-GUI_0.1.10_android-universal.apk` works on any device; `YT-DLP-GUI_0.1.10_android-arm64.apk` is smaller and fits almost every current phone. See [On Android](#on-android).
- **Agent:** `ytdlp-tauri-agent-windows-x64.zip` or `ytdlp-tauri-agent-linux-x64.tar.gz`. It is the same program without the window: manual commands or an MCP server.

## How to use

1. Open the app.
2. Wait for the yt-dlp and FFmpeg check. If anything is missing, the app downloads it.
3. Paste the URL.
4. If the link is protected, sign in with Firefox and confirm the cookies.
5. Choose the content type and, for a list, tick the items.
6. Choose video or audio and the quality.
7. Choose the folder and start the download.

When a new version of the app comes out, it tells you on launch (at most once a day) and shows what changed. The notice opens the release page to download the installer or the `.deb`. "Not now" skips that version, and the notices can be turned off.

The tools live in `%LOCALAPPDATA%\ytdlp-tauri\tools` on Windows and in `~/.local/share/ytdlp-tauri/tools` on Linux (`$XDG_DATA_HOME`, if set).

## On Android

The Android app has the same steps, with yt-dlp and FFmpeg already inside the APK. It is not on the Play Store, which does not accept apps like this; you install it from the release APK.

1. Download the APK on the phone. The **universal** one works on any device; **arm64** is smaller and fits almost every current phone.
2. Open the file. The first time, Android asks you to allow installs from the browser or the file manager.
3. If an old version is installed and Android says the app is not compatible, uninstall the old one and install again. The app does not keep anything important.
4. On first launch, the app prepares yt-dlp and offers to update it.

When a new version of the app comes out, it tells you on launch (at most once a day). "Download" opens the right APK for the phone in the browser; open the downloaded file to install over the current version.

For content that needs a sign-in on YouTube, Instagram or X, the app opens the site in a built-in browser and keeps the cookies after you sign in. Files can go to the phone's Downloads, Music or Movies folder, or to a folder of the app's own. The app follows the phone's language; on Android 13+ you can also pick the app's language in the system settings.

## Use by agents

`ytdlp-tauri-agent` is the same program without a window. It does not need the app open: the MCP client or the script starts it when needed. The tools folder is the same as the app's, so the yt-dlp and FFmpeg installed by one work for the other.

If you installed the app, you already have the agent:

- **Windows:** `C:\Program Files\YT-DLP GUI\ytdlp-tauri-agent.exe`, next to the app. It is not on the PATH, so use the full path.
- **Linux (`.deb`):** `/usr/bin/ytdlp-tauri-agent`, already on the PATH.

Without installing the app, download `ytdlp-tauri-agent-windows-x64.zip` or `ytdlp-tauri-agent-linux-x64.tar.gz` from the release. Both uses, manual and MCP, come in that same file.

Manual use: one command, JSON output. The last line has `"event":"result"`.

```bash
ytdlp-tauri-agent tools
ytdlp-tauri-agent analyze "https://www.youtube.com/playlist?list=..."
ytdlp-tauri-agent formats "https://www.youtube.com/watch?v=..."
ytdlp-tauri-agent download "https://www.youtube.com/watch?v=..." --mode video --quality 720p --out "~/Videos"
```

If part of a list fails, the result lists the saved files and a `warning` field, and the command exits with code 2.

`--lang en` (or the `YTDLP_GUI_LANG` variable) picks the language of the messages; without it, the system language is used. The MCP tool descriptions are always in English.

`--firefox` uses the Firefox cookies of the machine where the command runs. `--cookies` points to a Netscape file. `--item` can repeat to download only some items of the list. `--quiet` hides the progress. `--radio-limit` caps the radio; the default is 50. `--out` and `--cookies` accept `~` for the home folder.

`--quality` depends on the mode: for video, `best` or a height (`1080p`, `720p`...); for audio, `best` or a bitrate in kbps (`320`, `256`, `192`, `128`). An invalid combination is refused before starting.

If yt-dlp or FFmpeg are not installed, the command downloads both before going on. The app's yt-dlp also updates itself: every 6 hours the agent asks GitHub whether there is a new version and, if so, updates before going on. When that happens, the result includes `ytdlp_updated` with both versions. `tools` runs that check right away. If there is a new version of the app and agent themselves, `tools` (and `check_tools` over MCP) includes `app_update` with the current version, the new one and the page to download it.

MCP server: `ytdlp-tauri-agent mcp`. With no arguments, if the input is already piped, it also starts as MCP. The tools are `check_tools`, `analyze_url`, `list_formats`, `download` and `cancel_download`.

`download` runs one download at a time. If the call includes `progressToken`, the server sends `notifications/progress` from 0 to 100 while downloading. It can be stopped with `cancel_download` or `notifications/cancelled`; files that already finished stay in the folder. While a download runs, the server keeps answering the other calls.

```json
{
  "mcpServers": {
    "ytdlp": {
      "command": "C:\\path\\ytdlp-tauri-agent.exe",
      "args": ["mcp"]
    }
  }
}
```

With the app installed on Windows, `command` is `"C:\\Program Files\\YT-DLP GUI\\ytdlp-tauri-agent.exe"` (the backslash is doubled in JSON). On Linux, `ytdlp-tauri-agent` (installed by the `.deb`) or the path of the binary extracted from the `.tar.gz`.

In Claude Code, a single command registers the server:

```powershell
claude mcp add ytdlp -- "C:\Program Files\YT-DLP GUI\ytdlp-tauri-agent.exe" mcp
```

```bash
claude mcp add ytdlp -- ytdlp-tauri-agent mcp
```

## Development

Common requirements: [Node.js](https://nodejs.org/) 18+ and [Rust](https://www.rust-lang.org/tools/install).

On Windows you also need [WebView2](https://developer.microsoft.com/microsoft-edge/webview2/) (it ships with Windows 11). On Ubuntu 24.04:

```bash
sudo apt install build-essential curl wget xz-utils pkg-config libssl-dev \
  libwebkit2gtk-4.1-dev libgtk-3-dev libayatana-appindicator3-dev librsvg2-dev patchelf
```

```bash
npm install
npm run tauri dev
```

To build the NSIS installer and the MSI on Windows:

```bash
npm run tauri build
```

To build only the `.deb` on Linux:

```bash
npm run tauri build -- --bundles deb
```

The packages end up in `src-tauri/target/release/bundle/`.

If Rust on Windows uses the GNU toolchain (`x86_64-pc-windows-gnu`), create `src-tauri/.cargo/config.toml` pointing `linker` and `ar` to MinGW's `gcc.exe` and `ar.exe`. That file is local and stays out of Git.

To build the Android APK, with [Java](https://adoptium.net/) 17+ and the Android SDK (Android Studio's works), set in `android/local.properties` as `sdk.dir=C:/Users/.../Android/Sdk`:

```powershell
cd android
.\gradlew.bat assembleRelease
```

On Linux, `./gradlew assembleRelease`. The APKs end up in `android/app/build/outputs/apk/release/`: a universal one and one per architecture. The version comes from the root `package.json`. The APK is signed with the computer's debug key (`~/.android/debug.keystore`); to use another one, set `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`.

### Languages

Each language is one file in `locales/` (`pt-BR.json`, `en.json`). The app, the agent and the Android app use the same files. To add a language, copy `en.json` to, for example, `es.json`, change `_language` and translate the values. It shows up by itself in the picker and in the agent on the next build.

Texts can have variables (`{count}`) and plurals (`{ "one": "...", "other": "..." }`). Anything missing in a language shows in Portuguese. To check what is missing or extra in each file:

```bash
npm run i18n:check
```

To regenerate the icons from `src-tauri/icons/icon.png`:

```powershell
powershell -ExecutionPolicy Bypass -File .\create-ico.ps1
```

## Layout

```
src/                          Vue app (the assistant's steps)
src-tauri/src/                Rust commands: tools, analysis and download
src-tauri/src/bin/            ytdlp-tauri-agent, manual use and MCP
src-tauri/icons/              app icons
android/                      Android app (Kotlin and Jetpack Compose)
locales/                      texts of each language, used by all three platforms
scripts/                      language checker
docs/                         decisions and roadmap (in Portuguese)
```

## Notice

The app only organizes the use of yt-dlp. Respect each site's terms and the rights of whoever published the content. Download only what you are allowed to download.

yt-dlp and FFmpeg are third-party projects and are not part of this repository.
