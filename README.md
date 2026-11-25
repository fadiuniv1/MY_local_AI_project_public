# MY local AI — Android Agent Client

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=black)
![Tailscale](https://img.shields.io/badge/Tailscale-242424?style=flat-square&logo=tailscale&logoColor=white)

A Jetpack Compose Android app that talks to an **Agent Bridge** server over Tailscale. The conversation is the task surface: you type a request, the agent works on the Ubuntu PC, and tool activity appears inline under the answer — no separate "create task" form in the main flow.

```text
Android Client (Jetpack Compose) ──(Tailscale)──▶ Agent Bridge (:8081) ──▶ Ollama (:11434)
        │                                          │
        ├─▶ Room DB (schema v3) & DataStore         ├─▶ sessions.db (SQLite)
        └─▶ WorkManager (completion & notifications)
```

## Features & Capabilities

### Execution & streaming
- **Async chat jobs** (`POST /api/chat/jobs`) with a persisted `Idempotency-Key` per send — retries are safe, no duplicate jobs.
- **Live SSE progress** with reconnect and event backfill (`after_id` / `next_after_id`).
- **Token streaming**: `token` events append live to the assistant bubble; the final `completed` response replaces them once.
- **Inline tool activity**: `tool_started` / `tool_result` events, a 15 s heartbeat, and a single "Working… · Xs" header. Heartbeats no longer clutter the tool log.
- **Direct mode default** (`tool_mode: "direct"`): inline file/command/research work, never an automatic background task. Full/delegation mode is opt-in in Settings and is experimental on this host.

### Session continuity (per chat tab)
- **Server-backed session memory**: each tab shows *"Continuing: <goal>"* in the header and `↳ <goal> · status` in the drawer.
- **Durable task context**: goal, workspace, files touched, decisions and last successful turn survive no-op turns, process death and network drops.
- **Continue last task** button in the empty state reuses the stored goal and workspace.
- **Referential follow-ups** ("enhance it", "the website") are resolved against the last successful task, so the agent edits existing files rather than creating a second project.
- **Prompt send queue**: send several prompts while one is running; they queue with `⏳ N` in the top bar, and a panel lets you reorder (↑/↓) or cancel. The queue persists across app restarts.

### Control & safety
- **Plan preview** (📋 Plan button): short read-only plan from the small model, with an approval dialog before work starts.
- **Review sub-agent** (🔍 Review): small-model review of the files touched in the session, shown in a dialog.
- **Undo** (↶ Undo on file tool cards): restores previous file content from the bounded snapshot in the tool result.
- **Per-tool permissions** in Settings: individually disable `read_file`, `list_files`, `write_file`, `run_command`, `transfer_file`, web/research/status tools.
- **Notification preferences** in Settings: agent replies, file downloads, software tasks.
- **Approval dialog** for every command macro and free-form command request.

### Files, diffs & downloads
- Whole-PC file browser via `GET /api/files`, root toggle, read/write/copy/move/delete/upload/download.
- Download from the file viewer or explorer: success/failure **system notification** plus an in-chat status banner.
- **Clickable file chips** in answers (preview, copy path, 🌐 Open in browser for HTML).
- **Inline unified diff cards** for `write_file` overwrites, plus JS/HTML/Python verification results.
- Chat export via ⋮ → **Export chat** (Android share sheet); message delete on user bubbles.

### Resilience
- Offline sends hold as *"Reconnecting over Tailscale…"* and resume with the same key when online.
- In-flight jobs restore on launch, on reconnect and on session open; cancelling the phone's tracker no longer kills the PC job.
- "Retry on 4B" chip on failed/no-op/interrupted replies; WorkManager finishes watching jobs if the app is killed.
- Low-RAM and stuck-worker banners from `/api/health`.

## Architecture

| Layer | Files |
| :--- | :--- |
| **UI** | `MainActivity.kt`, `ui/ChatViewModel.kt`, `ui/components/*` |
| **Data** | `data/ChatRepository.kt`, `data/remote/ApiService.kt`, `data/local/*` (Room), `data/PreferencesRepository.kt` (DataStore) |
| **Models** | `model/ApiModels.kt`, `model/ChatMessage.kt`, `model/SessionStateDto.kt`, `model/QueuedPromptData.kt`, `model/AgentExtras.kt` |
| **Background** | `worker/JobCompletionWorker.kt`, `worker/ChatJobCompletionWorker.kt`, `notification/*` |
| **Connectivity** | `network/NetworkMonitor.kt`, `MyLocalAIApplication.kt` |
| **Utilities** | `util/AgentAnswerSanitizer.kt`, `data/remote/ApiError.kt` |

Room schema version `3` adds job status, elapsed time, failure flag, latest event and delegated-task fields.

## Build & test

```powershell
Get-Process java,javaw -ErrorAction SilentlyContinue | Stop-Process -Force
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug --no-daemon --max-workers=1
```

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Unit tests: **30 tests**, 0 failures (`AgentAnswerSanitizerTest`, `AsyncChatJobParserTest`, `FileChipExtractionTest`, `SoftwareTaskParserTest`, `ExampleUnitTest`).

## Server connection

Default base URL `http://100.67.146.29:8081` (Tailscale IP), overridable in Settings. Ollama at `:11434`. Expected new endpoints: `/api/session-state`, `/api/plan`, `/api/review`, `/api/stats`; older bridges remain compatible (unknown fields ignored), but session memory and plan/review features require an updated bridge.

```bash
curl -s http://100.67.146.29:8081/api/health | head -c 200
curl -s 'http://100.67.146.29:8081/api/session-state?session_id=<id>'
```

## Important behaviors

- Never auto-replay timed-out sends — side effects may already have occurred.
- Network retries reuse the exact same `Idempotency-Key`; terminal failures rotate it on explicit retry.
- Task screens never auto-open; Software Tasks / Jobs dialogs open only on explicit tap.
- `token` events append and the terminal response replaces the bubble once (sanitized); reconnect dedupes by `event_id`.
- No-op answers show only a clear "No PC changes were made" message — never narrated fake edits.

## Troubleshooting

- **JVM OOM on this low-RAM host**: stop stale `java` processes, use `--no-daemon --max-workers=1`; retry once.
- **`[Duplicate response suppressed]`**: check that the `202` line reads `Job request ID:` and the rendered marker reads `Response rendered:`.
- **Missing task memory**: ensure the server exposes `GET /api/session-state` and the app has the latest APK.
- **On-device logs**: `adb logcat -s MyLocalAI:D` — IDs/statuses only, never prompt content.
