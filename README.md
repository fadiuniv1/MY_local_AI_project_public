# MY local AI — Android Agent Client

A Jetpack Compose Android app that talks to an **Agent Bridge** server over Tailscale. It is designed as a *conversation-as-task* agent console (Claude Code / OpenCode style): you type a request in the chat, the agent works on the Ubuntu PC, and tool activity appears inline under the answer. There is no separate "create task" form in the main flow.

## What it does

- **Async chat jobs** (`POST /api/chat/jobs`) with a persisted `Idempotency-Key` per user send — retries are safe, no duplicate jobs.
- **Live progress over SSE** (`GET /api/chat/jobs/{id}/events/stream`) with automatic reconnect and JSON event backfill (`after_id`/`next_after_id`).
- **Offline resilience** — if the phone loses internet, the send is held as "Waiting for internet…" and automatically resumes with the same key when connectivity returns. A WorkManager worker finishes watching the job if the app is killed.
- **Resume after process death** — in-flight job state (request id, session, message id, cursor, key, started time) is stored in DataStore and restored on launch.
- **Clean replies** — raw tool narration and JSON dumps are stripped; real code blocks are kept.
- **Whole-PC file browser** — `GET /api/files`, upload to the current folder, copy/move/delete, elevation toggle.
- **Health awareness** — low-RAM/stuck-worker banner derived from `/api/health`.
- **Legacy sync** `/api/chat` remains as a compatibility fallback (toggle in Settings → Debug).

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

## Troubleshooting

- If the reply says `[Duplicate response suppressed]` unexpectedly, check that the 202 line reads `Job request ID:` and the rendered marker reads `Response rendered:` — they must be different strings.
- If the "Working…" timer looks stuck, the local elapsed tick in `runAgentChatJobFlow` is authoritative (the server reports `elapsed_seconds: 0` while running).
- Gradle/Kotlin JVM crashes on low-memory machines: run with `--no-daemon` after stopping stale `java` processes.
