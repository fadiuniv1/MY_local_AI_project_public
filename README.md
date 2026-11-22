# MY local AI — Android Agent Client

A Jetpack Compose Android app that talks to an **Agent Bridge** server over Tailscale. It is designed as a *conversation-as-task* agent console (Claude Code / OpenCode style): you type a request in the chat, the agent works on the Ubuntu PC, and tool activity appears inline under the answer. There is no separate "create task" form in the main flow.

## What it does

- **Async chat jobs** (`POST /api/chat/jobs`) with a persisted `Idempotency-Key` per user send — retries are safe, no duplicate jobs.
- **Live progress over SSE** (`GET /api/chat/jobs/{id}/events/stream`) with automatic reconnect and JSON event backfill (`after_id`/`next_after_id`).
- **Live answer streaming** — `token` events are appended to the assistant bubble as the model writes; the final `completed` response replaces them once, so there is no duplication. First token typically appears in ~20–30 s instead of the answer arriving all at once after 2–3 minutes.
- **Direct mode by default** — chat sends `tool_mode: "direct"`: the agent works inline in the conversation (file/command/research tools) and does **not** spawn a durable background task. "Delegate long work to background task" in Settings is opt-in (`tool_mode: "full"`).
- **Offline resilience** — if the phone loses internet, the send is held as "Waiting for internet…" and automatically resumes with the same key when connectivity returns. A WorkManager worker finishes watching the job if the app is killed.
- **Resume after process death** — in-flight job state (request id, session, message id, cursor, key, started time) is stored in DataStore and restored on launch.
- **Clean replies** — raw tool narration and JSON dumps are stripped; real code blocks are kept.
- **Whole-PC file browser** — `GET /api/files`, upload to the current folder, copy/move/delete, elevation toggle.
- **Health awareness** — low-RAM/stuck-worker banner derived from `/api/health`.
- **Legacy sync** `/api/chat` remains as a compatibility fallback (toggle in Settings → Debug).
- **Server-side speed fixes the app relies on:** Ollama is called with `think: false` (qwen3.5 reasoning mode otherwise burns ~2 min and can return empty content), non-action questions send zero/minimal tool schemas, and Ollama context is 16384 instead of 32768 (frees ~3 GB RAM on the host). The app benefits automatically with no extra settings.
- **Live work feedback:** `tool_started` events fire as soon as the model names a tool (before it finishes writing a large file), plus a `model_step` heartbeat every 15 s. These appear as inline chips under the answer.
- **Clean failure text:** raw tool-output fences and "Reached max tool iterations" dumps are stripped from the answer; a friendly "completed steps" summary is shown instead. Duplicate error lines are removed.
- **Background tasks are experimental:** 100% of durable software tasks failed on this host, so keep "Delegate long work" off — the work stays inline in chat.

## Architecture

| Layer | Files |
|---|---|
| UI | `MainActivity.kt`, `ui/ChatViewModel.kt`, `ui/components/*` |
| Data | `data/ChatRepository.kt`, `data/remote/ApiService.kt`, `data/local/*` (Room), `data/PreferencesRepository.kt` (DataStore) |
| Models | `model/ApiModels.kt`, `model/ChatMessage.kt`, `model/RemoteFileEntry.kt` |
| Background | `worker/JobCompletionWorker.kt`, `worker/ChatJobCompletionWorker.kt`, `notification/*` |
| Connectivity | `network/NetworkMonitor.kt`, `MyLocalAIApplication.kt` |
| Utilities | `util/AgentAnswerSanitizer.kt`, `data/remote/ApiError.kt` |

Room schema version 3 (`MIGRATION_2_3`) adds job status, elapsed, failure flag, latest event and delegated-task fields to chat messages.

## Build & test

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Unit tests: `AgentAnswerSanitizerTest`, `AsyncChatJobParserTest`, `SoftwareTaskParserTest`, `ExampleUnitTest` (20 tests total).

## Server connection

Default base URL: `http://100.67.146.29:8081` (Tailscale IP), configured in `app/build.gradle.kts` and overridable in Settings. Ollama runs on the same host at `:11434`.

## Important behaviors

- **Never auto-replay a timed-out chat send** — timeouts require manual retry (side effects may have happened).
- **Network drops are safe** — the same idempotency key is reused; the server dedupes and returns the original `request_id`.
- **Terminal failures rotate the key** — an explicit "Edit & Retry" after `failed`/`cancelled`/`interrupted` creates a new job.
- **Task screens never auto-open** — tasks are tracked quietly and shown inline; the Software tasks / Jobs screens open only on an explicit tap (drawer → Ubuntu PC).
- **Live tokens then one final replacement** — `token` events append to the growing answer; the terminal `completed` response overwrites the bubble exactly once (sanitized). Reconnect dedupes replayed tokens by `event_id`.

## Server compatibility (after updates)

The app expects the bridge to support `tool_mode: "direct"` and emit `token` events on the chat-job stream. If the server is older, the app still works: unknown `tool_mode` falls back to full and no token events means the answer simply appears at completion. Verify with:

```bash
curl -s http://100.67.146.29:8081/api/health | grep -o '"status":"[^"]*"'
curl -s http://100.67.146.29:8081/openapi.json | grep -o 'tool_mode'
```

## Troubleshooting

- If the reply says `[Duplicate response suppressed]` unexpectedly, check that the 202 line reads `Job request ID:` and the rendered marker reads `Response rendered:` — they must be different strings.
- If the "Working…" timer looks stuck, the local elapsed tick in `runAgentChatJobFlow` is authoritative (the server reports `elapsed_seconds: 0` while running).
- Gradle/Kotlin JVM crashes on low-memory machines: run with `--no-daemon` after stopping stale `java` processes. `gradle.properties` is set to `-Xmx1024m` for this host.
- To debug a chat job on the device, filter logcat by tag `MyLocalAI` (`adb logcat -s MyLocalAI:D`) — it logs job IDs, completion statuses and errors only, never prompt content.
