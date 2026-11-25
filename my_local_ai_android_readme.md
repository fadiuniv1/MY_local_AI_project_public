# MY local AI — Android Agent Client

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=black)
![Tailscale](https://img.shields.io/badge/Tailscale-242424?style=flat-square&logo=tailscale&logoColor=white)

A Jetpack Compose Android app that talks to an **Agent Bridge** server over Tailscale. Designed as a *conversation-as-task* agent console (Claude Code / OpenCode style): you type a request in chat, the agent works on the Ubuntu PC, and tool activity appears inline under the answer—with no separate "create task" form in the main flow.

```text
Android Client (Jetpack Compose) ──(Tailscale)──▶ Agent Bridge (:8081) ──▶ Ollama (:11434)
        │
        ├─▶ Room DB (schema v3) & DataStore (in-flight state)
        └─▶ WorkManager (background completion & notifications)
```

## Features & Capabilities

### Execution & Streaming
- **Async chat jobs:** `POST /api/chat/jobs` with a persisted `Idempotency-Key` per user send—retries are safe with no duplicate jobs.
- **Live progress over SSE:** `GET /api/chat/jobs/{id}/events/stream` with automatic reconnect and JSON event backfill (`after_id` / `next_after_id`).
- **Live answer streaming:** `token` events append to the assistant bubble as the model writes; the final `completed` response replaces them once to avoid duplication. First token typically appears in ~20–30 s instead of waiting 2–3 minutes.
- **Live work feedback:** `tool_started` events fire as soon as the model names a tool (before finishing large file writes), alongside a `model_step` heartbeat every 15 s—rendered as inline chips under the answer.
- **Direct mode by default:** Chat sends `tool_mode: "direct"` so the agent works inline (file/command/research tools) without spawning a durable background task. *"Delegate long work to background task"* in Settings is opt-in (`tool_mode: "full"`).
  > **Note:** Background software tasks are experimental (100% failure rate observed on this host). Keep *"Delegate long work"* disabled so execution stays inline in chat.

### Resilience & State Recovery
- **Offline resilience:** If connectivity drops, sends hold as *"Waiting for internet…"* and automatically resume with the same idempotency key when online. A WorkManager worker finishes watching the job if the app is killed.
- **Resume after process death:** In-flight job state (`request_id`, session, message ID, cursor, key, started time) is persisted in DataStore and restored on launch.
- **Health awareness:** Low-RAM and stuck-worker warning banners driven by `/api/health`.
- **Legacy sync fallback:** `POST /api/chat` remains available as a compatibility fallback (toggle in **Settings → Debug**).

### Output & PC Management
- **Clean replies & failure summaries:** Raw tool narration, JSON dumps, tool-output fences, and *"Reached max tool iterations"* dumps are stripped (while keeping real code blocks) and replaced with a friendly completed-steps summary with deduplicated errors.
- **Whole-PC file browser:** Browse via `GET /api/files`, upload to the current folder, copy/move/delete, and toggle root elevation.
- **Server-side speed optimizations:** Relies on Ollama running with `think: false` (avoiding ~2 min `qwen3.5` reasoning overhead/empty responses), minimal/zero tool schemas on non-action questions, and a `16384` context window (freeing ~3 GB RAM on the host).

## Architecture

| Layer | Files |
| :--- | :--- |
| **UI** | `MainActivity.kt`, `ui/ChatViewModel.kt`, `ui/components/*` |
| **Data** | `data/ChatRepository.kt`, `data/remote/ApiService.kt`, `data/local/*` (Room), `data/PreferencesRepository.kt` (DataStore) |
| **Models** | `model/ApiModels.kt`, `model/ChatMessage.kt`, `model/RemoteFileEntry.kt` |
| **Background** | `worker/JobCompletionWorker.kt`, `worker/ChatJobCompletionWorker.kt`, `notification/*` |
| **Connectivity** | `network/NetworkMonitor.kt`, `MyLocalAIApplication.kt` |
| **Utilities** | `util/AgentAnswerSanitizer.kt`, `data/remote/ApiError.kt` |

- **Database schema:** Room schema version `3` (`MIGRATION_2_3`) adds job status, elapsed time, failure flag, latest event, and delegated-task fields to chat messages.

## Build & Test

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

- **Debug APK output:** `app/build/outputs/apk/debug/app-debug.apk`
- **Unit test suite (20 tests):** `AgentAnswerSanitizerTest`, `AsyncChatJobParserTest`, `SoftwareTaskParserTest`, `ExampleUnitTest`

## Server Connection & Compatibility

- **Default base URL:** `http://100.67.146.29:8081` (Tailscale IP), configured in `app/build.gradle.kts` and overridable in Settings. Ollama runs on the same host at `:11434`.
- **Expected bridge features:** Supports `tool_mode: "direct"` and emits `token` events on the chat-job stream. Older bridge versions remain compatible (unknown `tool_mode` falls back to `full`, and missing `token` events simply display the full answer upon completion).

Verify bridge health and `tool_mode` support:

```bash
curl -s http://100.67.146.29:8081/api/health | grep -o '"status":"[^"]*"'
curl -s http://100.67.146.29:8081/openapi.json | grep -o 'tool_mode'
```

## Important Behaviors

- **Never auto-replay timed-out sends:** Timeouts require manual retry because server-side side effects may have already occurred.
- **Safe network retries:** Reuses the exact same `Idempotency-Key` across network drops so the server deduplicates and returns the original `request_id`.
- **Key rotation on terminal failure:** Tapping **Edit & Retry** after `failed`, `cancelled`, or `interrupted` generates a fresh key and creates a new job.
- **Quiet task tracking:** Task screens never auto-open; tasks are tracked inline and dedicated Software Tasks / Jobs screens open only via explicit navigation (**Drawer → Ubuntu PC**).
- **Single terminal replacement:** `token` events append incrementally, and the terminal `completed` response overwrites the bubble once (sanitized). Reconnects deduplicate replayed tokens via `event_id`.

## Troubleshooting

- **Unexpected `[Duplicate response suppressed]`:** Ensure the HTTP `202` line reads `Job request ID:` and the rendered marker reads `Response rendered:`—they must remain distinct strings.
- **Stuck *"Working…"* timer:** The local elapsed tick inside `runAgentChatJobFlow` is authoritative, as the server reports `elapsed_seconds: 0` while a job is still running.
- **Gradle / Kotlin JVM crashes on low-memory hosts:** Stop stale `java` processes and run with `--no-daemon`. `gradle.properties` is configured with `-Xmx1024m` for this host.
- **On-device logcat debugging:** Filter by the `MyLocalAI` tag—it logs job IDs, completion statuses, and errors only (never prompt content):
  ```bash
  adb logcat -s MyLocalAI:D
  ```