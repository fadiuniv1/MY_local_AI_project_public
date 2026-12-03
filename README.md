# MY local AI

Android app for talking to an Agent Bridge on your own Ubuntu machine over Tailscale. You type what you want done, the bridge runs it on the PC, and the app shows the answer and tool activity in the chat.

## What it does

- Chat with a local/hosted model through the bridge (`/api/chat/jobs`, SSE updates).
- Keep local chat sessions in Room (search, rename, pin, delete).
- Show tool progress, file results, and basic job status in the UI.
- Queue prompts while another one is running.
- Use bridge tools from the app: stats, logs, file browser, packages/services, downloads, etc.

## Screenshots

| | | |
|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Chat](docs/screenshots/chat.png) | ![Sessions](docs/screenshots/sessions.png) |
| ![Settings](docs/screenshots/settings.png) | ![Ubuntu tools](docs/screenshots/ubuntu-tools.png) | ![Command palette](docs/screenshots/command-palette.png) |

More: [About](docs/screenshots/about.png)

## Build

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug --no-daemon --max-workers=1
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Config

Copy `.env.example` to `.env` and set:

```env
REMOTE_API_BASE_URL=http://<tailscale-ip>:8081
BRIDGE_TOKEN=
```

`.env` is gitignored. Cloud API keys belong on the bridge host, not in this repo.

## Project layout

- `app/src/main/java/.../ui/` - Compose UI and ViewModel
- `app/src/main/java/.../data/` - Retrofit, Room, DataStore
- `app/src/main/java/.../model/` - API/UI models
- `app/src/main/java/.../worker/` - background work
- `cli/agent_cli.py` - small terminal client

## Notes

- Chat history and preferences are not backed up (`allowBackup=false`). Cleartext HTTP stays enabled because the bridge address is a local/Tailscale IP chosen at runtime; system CAs are the only trust anchors.

## License

MIT. See `LICENSE`.
