# Send/Stop + 8 GB Uncensored Model Design

## Intent
- Restore a clear Send action in portrait and landscape, and make the same right-side action act as Stop/Pause while a response is running.
- On the Ubuntu PC with ~8 GB RAM running Ollama + Agent Bridge, use an uncensored Hugging Face model that fits in memory and appears in the app’s model list.
- Plan, but do not implement in this slice, a later app→PC model downloader.

## Goals
- Single combined Send/Stop action in `BottomInputBar`; no orientation-specific hiding.
- Keyboard `ImeAction.Send` while streaming triggers Stop instead of being ignored.
- Stop uses existing `viewModel.stopStreaming()`; it stops local output/tracking, clears queued prompts, clears persisted resume state; server-side cancellation uses `cancelAgentChatJobById`; true pause/resume is not added in this slice.
- Model: `TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF`, quant `Q4_K_M`, ~7B GGUF sized for 8 GB RAM; pull with `ollama pull hf.co/TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF:Q4_K_M`.
- App model list comes from `/api/tags`; no schema change; selected model remains `selectedModel`.
- Keep app and bridge on public repos only; no new dependencies; no DB schema changes; no screenshots unless asked; no signing/systemd/sudoers/repo settings changes.

## Non-goals
- No app→PC model downloader in this slice.
- No true pause/resume persistence in this slice.
- No bridge API change for model pulling in this slice.
- No new uncensored-model category in app; model is just another Ollama tag.

## Constraints
- Public repos only.
- No new dependencies.
- No DB schema changes.
- No screenshots unless asked.
- Keep system fonts / existing Material3 / Catppuccin styling.
- CI must stay green; verify with real output.
- No hard-to-undo actions without explicit approval. Model pulling downloads data but does not modify repo settings; still requires Ubuntu PC available.

## Approaches
1. **Approach 1 (chosen for current slice):** Minimal `BottomInputBar` change + manual Ollama pull + refresh `/api/tags`. Smallest scope; no bridge change; no app downloader.
2. **Approach 2:** Always show separate Send + Stop/Pause. Clearer but not current code behavior; rejected.
3. **Approach 3 (deferred follow-up):** Full app→PC model downloader. App sends request to bridge; bridge runs Ollama pull on PC; progress shown; refresh `/api/tags`. Larger; planned separately later.

## Parts / Interfaces
- `BottomInputBar` consumes `isStreaming`, `onSendClick`, `onStopClick`; `onStopClick` calls `viewModel.stopStreaming()`. `isStreaming` only; no `isStartingJob`.
- `ChatViewModel.stopStreaming(keepPersistedJob=false)` cancels `streamingJob`, clears `activeAgentChatJobId`, clears queued prompts, sets `isStreaming=false`, clears persisted active job when `!keepPersistedJob`. Server-side job cancellation uses `cancelAgentChatJobById`, not `stopStreaming`.
- `ChatViewModel.fetchModels` reads `/api/tags`, sets `availableModels`, preserves `selectedModel` when returned; app can include cloud/fallback entries, so verify a pulled model appears before selecting it.
- `ChatViewModel.selectModel(model)` persists selected model.
- `ChatRepository.packageAction` is system package management, not model download.
- Agent Bridge `/api/tags` returns Ollama `/api/tags`; `/api/logs` returns server logs; `/api/health` returns health.
- No app→PC downloader API in this slice.

## Deferred App→PC Model Downloader Plan (follow-up only)
- Add app UI “Download model” with HF repo + quant, no new app deps.
- Requires public bridge API endpoint to request model pull on PC, e.g. POST model-pull with `hf.co/<repo>:<quant>`, progress events, cancellation, no secrets in logs, safe path handling, no DB schema changes.
- App refreshes `/api/tags`; selected model persists only after model is available.
- Do not implement in current slice.

## Builder Notes
- Android/Kotlin app `app/`; agent-bridge public repo separate; current app repo `MYlocalAI`.
- Keep existing code style; no new modules.
