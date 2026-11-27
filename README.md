# MY local AI — Android Agent Client

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=black)
![Tailscale](https://img.shields.io/badge/Tailscale-242424?style=flat-square&logo=tailscale&logoColor=white)
![Tests](https://github.com/fadiuniv1/MY_local_AI_project_public/actions/workflows/test.yml/badge.svg)

A Jetpack Compose Android app that talks to an **Agent Bridge** over Tailscale. The
conversation is the task surface: you type a request, the agent works on the Ubuntu PC,
and tool activity appears inline — no separate "create task" form in the main flow.

```text
Android Client (Jetpack Compose) ──(Tailscale)──▶ Agent Bridge (:8081) ──▶ Ollama (:11434)
        │                                          │
        ├─▶ Room DB (schema v3) & DataStore         ├─▶ SQLite (jobs, sessions, memory)
        └─▶ WorkManager (completion & notifications)
```

## Features

### Execution & streaming
- Async chat jobs (`POST /api/chat/jobs`) with a stable `Idempotency-Key`; no duplicate jobs on retry.
- Live SSE progress with reconnect and event backfill; `token` events stream into the answer. An immediate "Starting on your request…" token shows real text in the bubble while the PC model evaluates the prompt and buffers tool calls; the final answer replaces it exactly once.
- Inline tool activity (`tool_started` / `tool_result`) appears as compact chips as soon as the model names the tool; 15 s heartbeats keep one "Working… · Xs" header fresh during long steps.
- Direct mode by default (inline file/command/research work); durable task delegation is opt-in, marked experimental, and currently unreliable on this host — never enabled by default.
- The Jobs and Software tasks screens never auto-open from a chat message: they are manual-only views.

### Session continuity
- Server-backed session memory: goal, workspace, touched files, decisions, last successful turn.
- Referential follow-ups ("enhance it", "the website") continue the same task in the same workspace.
- Per-chat task shown in the header and drawer; **Continue last task** button.
- Prompt queue: send several prompts while one runs; `⏳ N` in the top bar, reorder/cancel panel; queue persists.

### Control & safety
- Plan preview before work; small-model review sub-agent; Undo for file writes.
- Per-tool allow-list, notification preferences, command approval dialog.
- Optional `X-Bridge-Token` auth configured from `.env`.
- Clean final answers: no raw tool dumps, no fake success claims.

### Files, diffs & downloads
- Whole-PC file browser with root toggle, read/write/copy/move/delete/upload/download.
- Download notifications + in-chat status banner.
- Clickable file chips (preview, copy path, browser), inline unified diff cards.
- Python/JS/HTML verification results inline.
- Chat export via share sheet; message deletion.

### Resilience
- Offline hold/reconnect with the same key; jobs restore on app start, reconnect and tab switch.
- Network drops and backgrounding show "Waiting for internet…" and resume with the same idempotency key; a WorkManager worker finishes watching the job and posts the final notification if the app dies.
- Timed-out sends are never auto-replayed (side effects may already have happened); after a terminal failure the key is rotated so an explicit retry creates a new job.
- Cancelling the phone's tracker no longer kills the PC job.

## Architecture

| Layer | Files |
| :--- | :--- |
| **UI** | `MainActivity.kt`, `ui/ChatViewModel.kt`, `ui/components/*` |
| **Data** | `data/ChatRepository.kt`, `data/remote/ApiService.kt`, `data/local/*`, `data/PreferencesRepository.kt` |
| **Models** | `model/ApiModels.kt`, `ChatMessage.kt`, `SessionStateDto.kt`, `QueuedPromptData.kt`, `AgentExtras.kt` |
| **Background** | `worker/*`, `notification/*` |
| **CLI** | `cli/agent_cli.py` — original MIT terminal client |
| **Connectivity** | `network/NetworkMonitor.kt`, `MyLocalAIApplication.kt` |

## Build & test

```powershell
Get-Process java,javaw -ErrorAction SilentlyContinue | Stop-Process -Force
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug --no-daemon --max-workers=1
```

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Unit tests: **34 tests**, 0 failures. CI runs them on push/PR.

## Configuration

Copy `.env.example` to `.env` and set `REMOTE_API_BASE_URL` (your Tailscale bridge URL),
optionally `BRIDGE_TOKEN`, `CLI_MODEL`. `.env` is gitignored; nothing sensitive is committed.

```bash
curl -s http://<tailscale-ip>:8081/api/health
curl -s http://<tailscale-ip>:8081/api/version
```

## Publishing

See `PUBLIC_RELEASE.md` for the published `v1.0.0` signed APK and bridge installer,
`SECURITY_AUDIT.md` for the verified final state, `SECURITY.md`, `LICENSE` and `CHANGELOG.md`.

## Languages / RTL
- Settings → Language: System default, English, **עברית**, **العربية**.
- Full Hebrew and Arabic translations of all UI strings; RTL layout is enabled.
- The selected language is sent to the bridge so final answers are localized.

## Verified status (2026-11-27)
- Android: 34/34 unit tests pass in a fresh public clone, release APK builds, CI green.
- Bridge: 81/81 unit tests and `smoke_test.py` 11/11 checks in a fresh public clone.
- Forced local app regression: `--rerun-tasks --no-daemon --max-workers=1` → `BUILD SUCCESSFUL`, 34/34 tests, fresh debug APK.
- Live phone-style job `07b1e0b0-83d3-4013-87e7-f6692f6697d9` (`create a small website and run it`, direct mode, `qwen3.5:4b`): first text appeared in <1 s, then 23 `token` events streamed. It emitted 2 `tool_started` + 5 `tool_result` chips and 20 heartbeats, all keyed to the job UUID, with **zero failed tools** and a clean natural-language answer containing no raw dumps.
- That job created real files (`~/Desktop/index.html`, `~/Desktop/style.css`) and a live HTTP server (`http://100.67.146.29:8000/`, HTTP 200). A retry with the same `Idempotency-Key` returned the same running job (`reused: true`); no Jobs or Software tasks screen opened.
- Host checks: bridge bound to `100.67.146.29:8081`, `think:false`, `num_ctx=16384`, and 4.1–5.2 GiB available RAM at idle after the leaked `gsd-media-keys` helper was removed.
- Both public repos on `main` at `v1.0.0`; no secrets in tracked files.

## Screenshots

<p align="center">
  <img src="docs/screenshots/chat.png" width="230" alt="Chat thread with inline results">
  <img src="docs/screenshots/chat-details.png" width="230" alt="Tool details and review actions">
  <img src="docs/screenshots/empty-state.png" width="230" alt="Empty state and quick actions">
</p>
<p align="center">
  <img src="docs/screenshots/settings.png" width="230" alt="Connection and model settings">
  <img src="docs/screenshots/sessions.png" width="230" alt="Per-tab session memory drawer">
  <img src="docs/screenshots/ubuntu-menu.png" width="230" alt="Ubuntu PC menu">
</p>

Internal Tailscale addresses and home-directory paths in the original screenshots were
replaced with placeholders before publishing.

## Troubleshooting

- **JVM OOM:** stop stale `java` processes and use `--no-daemon --max-workers=1`; retry once.
- **No task memory:** ensure the bridge exposes `GET /api/session-state` and the APK is current.
- **On-device logs:** `adb logcat -s MyLocalAI:D` — IDs/statuses only, never prompt content.
