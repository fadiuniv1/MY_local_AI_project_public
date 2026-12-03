# MY local AI

Android app for talking to an [Agent Bridge](https://github.com/fadiuniv1/agent-bridge-public) running on your own Ubuntu machine over Tailscale. You type what you want done, the bridge runs it on the PC, and the app shows the answer and tool activity in the same chat.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=black)
![Tests](https://github.com/fadiuniv1/MY_local_AI_project_public/actions/workflows/test.yml/badge.svg)

## What it does

- **Chat over Tailscale** - the app talks to the FastAPI bridge on your PC. The bridge talks to Ollama or an optional cloud model you configured on the host.
- **Async jobs** - chat requests go through `/api/chat/jobs` with an idempotency key. SSE events stream tokens and tool progress back into the message.
- **Sessions** - chats are stored locally in Room. You can search, rename, pin, delete, and switch sessions from the drawer.
- **Tool visibility** - tool start/result events show up inline. File writes can show diffs, and some results can be opened/downloaded from the phone.
- **Queue and recovery** - you can queue prompts while one is running. Jobs reconnect after app restart/network drops when the bridge still has them.
- **Ubuntu tools** - stats/health, logs, file browser, packages/services/schedules, downloads, plan/review, and other bridge actions are available from the UI.

## Project layout

| Path | Purpose |
| --- | --- |
| `app/src/main/java/.../ui/` | Compose screens, ViewModel, UI components |
| `app/src/main/java/.../data/` | Repository, Retrofit API, Room, DataStore |
| `app/src/main/java/.../model/` | API and UI models |
| `app/src/main/java/.../worker/` | WorkManager/background tasks |
| `app/src/main/java/.../notification/` | Notifications and actions |
| `cli/agent_cli.py` | Small terminal client for the same bridge API |

## Build

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug --no-daemon --max-workers=1
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

If Gradle runs out of memory on a small machine, stop stale Java processes and keep `--no-daemon --max-workers=1`.

## Configuration

Copy `.env.example` to `.env` and set:

```env
REMOTE_API_BASE_URL=http://<tailscale-ip>:8081
BRIDGE_TOKEN=
```

`.env` is gitignored. The Android app reads the bridge URL/token from app config; cloud API keys stay on the bridge host, not in the app repo.

Useful checks:

```bash
curl -s http://<tailscale-ip>:8081/api/health
curl -s http://<tailscale-ip>:8081/api/version
```

## Screenshots

<p align="center">
  <img src="docs/screenshots/empty-state.png" width="230" alt="Workspace home and quick actions">
  <img src="docs/screenshots/chat.png" width="230" alt="Agent chat with message actions">
  <img src="docs/screenshots/chat-details.png" width="230" alt="Assistant response with actions">
</p>
<p align="center">
  <img src="docs/screenshots/sessions.png" width="230" alt="Session drawer">
  <img src="docs/screenshots/settings.png" width="230" alt="Connection and model settings">
  <img src="docs/screenshots/ubuntu-menu.png" width="230" alt="Command palette">
</p>

Tailscale IPs and local paths in screenshots are redacted.

## Notes

- The app is designed for a trusted Tailscale network. Bridge auth token support exists; use it if you expose the bridge beyond your own tailnet.
- Chat history and preferences are not backed up (`allowBackup=false`). Cleartext HTTP stays enabled because the bridge address is a local/Tailscale IP chosen at runtime; system CAs are the only trust anchors.
- Local Hebrew/Arabic answers depend on the bridge/model setup. The app can send the selected language to the bridge, but model quality varies.
- Signed release details, security notes, and changelog are in `PUBLIC_RELEASE.md`, `SECURITY.md`, `SECURITY_AUDIT.md`, and `CHANGELOG.md`.

## License

MIT. See `LICENSE`.
