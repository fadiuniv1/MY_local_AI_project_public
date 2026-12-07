# Send/Stop + 8 GB Uncensored Model Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use subagent-driven-development (recommended) or executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Keep Send visible in portrait/landscape, make it act as Stop/Pause while streaming, and use an uncensored Hugging Face model on an Ubuntu PC with ~8 GB RAM.

**Architecture:** Minimal app change in `BottomInputBar`; reuse existing `viewModel.stopStreaming()`. Model is installed in Ollama on the Ubuntu PC and discovered through `/api/tags`; no app schema or bridge API change.

**Tech Stack:** Kotlin, Jetpack Compose Material3, Android `BottomInputBar`, Ollama on Ubuntu, Hugging Face GGUF, Agent Bridge `/api/tags`, Gradle `:app:testDebugUnitTest :app:compileDebugKotlin`.

**Spec:** `docs/superpowers/specs/2026-12-07-send-stop-uncensored-model-design.md`

## Global Constraints

- Public repos only.
- No new dependencies.
- No DB schema changes.
- No screenshots unless asked.
- Keep system fonts; keep existing Material3/Catppuccin styling.
- No signing-key, systemd, sudoers, repo-settings, branch-protection, or private-repo changes.
- CI must stay green; verify with real output.
- `Stop/Pause` in this slice = `viewModel.stopStreaming()` local stop + queued-prompt/resume-state cleanup; no true pause/resume; server-side cancellation uses `cancelAgentChatJobById`.
- Model `TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF`, quant `Q4_K_M`, ~7B GGUF for ~8 GB RAM.
- Ollama pull syntax `ollama pull hf.co/TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF:Q4_K_M`.
- HF verification must not expose tokens; use public repo only.
- App lists models from `/api/tags`; `selectedModel` persisted; no schema change.

## Review Focus

- **Portrait + landscape:** right-side Send/Stop/Pause action remains visible and not clipped in both orientations; keyboard insets don’t hide it; short 407dp phone still works.
- **Streaming keyboard path:** `ImeAction.Send` while `isStreaming=true` calls `onStopClick()`, not ignored `onSendClick()`; idle keyboard still calls `onSendClick()`.
- **Starting job:** no requirement to expose Stop before `isStreaming=true` in this slice; `isStartingJob` remains separate; no accidental double-submit reliance.
- **Cancellation state:** Stop/Pause calls `viewModel.stopStreaming()`, cancels `streamingJob`, clears queued prompts, sets `isStreaming=false`, clears persisted resume state when `keepPersistedJob=false`; server-side cancellation uses `cancelAgentChatJobById`; no true pause/resume.
- **8 GB RAM:** Q4_K_M ~4 GB model + Ollama + Android/app/bridge memory; verify on actual Ubuntu PC; don’t claim on-device pass without `adb` + Ubuntu connected.
- **Uncensored model truth:** don’t claim model is verified from HF if network/auth failed; verify repo + GGUF `Q4_K_M` + pull + `/api/tags` before use.
- **Model discovery:** `/api/tags` returns model; app refreshes; `selectedModel` preserved if present; no model schema change; don't claim added/selected unless verified returned; no silent claim if pull failed.
- **No app→PC downloader in this slice:** model pull is manual `ollama pull`; app downloader is deferred.

---

### Task 1: Combined Send/Stop keyboard action

**Files:**
- Modify: `app/src/main/java/com/example/mylocalai/ui/components/BottomInputBar.kt`
- Test source: `app/src/test/java/com/example/mylocalai/ui/components/BottomInputBarActionTest.kt`; verify `.\gradlew.bat :app:testDebugUnitTest :app:compileDebugKotlin`

**Interfaces:**
- Consumes: `isStreaming: Boolean`, `onSendClick: () -> Unit`, `onStopClick: () -> Unit`.
- Produces: keyboard `KeyboardActions.onSend` chooses `onStopClick()` when `isStreaming`, else `onSendClick()`. Right-side `if (isStreaming) Stop else Send` remains. No signature changes.

- [ ] **Step 1: Write failing check**
  On-device/uiautomator or Compose test check: idle keyboard `ImeAction.Send` calls `onSendClick`; streaming keyboard `ImeAction.Send` calls `onStopClick`. If no Compose harness exists, do not invent one; rely on minimal code + unit + on-device verification.
- [ ] **Step 2: Implement minimal keyboard action**
  `keyboardActions = KeyboardActions(onSend = { if (isStreaming) onStopClick() else onSendClick() })` in `BottomInputBar`.
  Keep right-side combined action unchanged; no orientation branch; no new dependency.
- [ ] **Step 3: Keep cancellation path**
  `onStopClick` remains `viewModel.stopStreaming()` in `MainActivity`; no new pause API.
- [ ] **Step 4: Verify**
  Run `.\gradlew.bat :app:testDebugUnitTest :app:compileDebugKotlin`; expect `BUILD SUCCESSFUL`. On device, verify portrait + landscape, idle keyboard send, streaming stop/pause, no clipping.
- [ ] **Step 5: Commit**
  Commit only `BottomInputBar.kt` (+ test if added) with `fix(ui): Route keyboard send to stop while streaming`.

### Task 2: Verify send/stop action state visually

**Files:**
- No app code change unless verification finds clipping/orientation issue.
- Test: on-device `adb` checks (no screenshots unless asked; uiautomator dump if needed).

**Interfaces:**
- Consumes: combined action from Task 1; `MainActivity` `bottomBar` `Scaffold`.
- Produces: evidence portrait + landscape show action; no new code unless failure.

- [ ] **Step 1: Require connected phone + Ubuntu PC**
  `adb devices` non-empty; Ubuntu PC reachable; app debug reinstalled if code changes. Current `adb devices` empty must be resolved by user.
- [ ] **Step 2: Check portrait + landscape**
  Open app portrait; verify Send visible; start streaming; verify Stop/Pause visible + clickable; rotate landscape; repeat; no clipped/overlapping text; keyboard open doesn’t hide action.
- [ ] **Step 3: Verify cancellation**
  While streaming, press keyboard `ImeAction.Send` and right-side Stop/Pause; verify streaming stops; no crash; no duplicate send.
- [ ] **Step 4: Report honestly**
  If no device, say on-device verification not completed; don’t claim visual pass.

### Task 3: Install uncensored model on Ubuntu PC (manual, no app change)

**Files:**
- No repo changes for model itself. App discovers via `/api/tags`.
- Test: `ollama list`, `curl /api/tags`, app model menu.

**Interfaces:**
- Consumes: Ubuntu PC + Ollama + Agent Bridge + `agentBaseUrl`.
- Produces: Ollama tag `TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF:Q4_K_M` (or `hf.co/...` name as returned); app `availableModels` includes it; `selectedModel` persisted.

- [ ] **Step 1: Verify public HF repo + quant**
  On Ubuntu PC, verify repo `TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF` is public and has `Q4_K_M` GGUF; no HF token in repo/logs. If unavailable, stop and pick another public uncensored Q4_K_M GGUF ~4–5 GB for 8 GB RAM; don’t fake.
- [ ] **Step 2: Pull model**
  `ollama pull hf.co/TheBloke/Wizard-Vicuna-7B-Uncensored-GGUF:Q4_K_M`
- [ ] **Step 3: Verify Ollama + bridge**
  `ollama list`; `curl -s http://localhost:8081/api/tags` (and app `agentBaseUrl` equivalent); expect model listed. Bridge `/api/health` still `status:ok`; `/api/logs` inspect no secrets.
- [ ] **Step 4: Select in app**
  Refresh models; choose model in app model menu; send simple prompt; verify response; no model schema change.
- [ ] **Step 5: Report honestly**
  Report exact tag pulled + tests + on-device status; no claim uncensored quality beyond repo label.

### Task 4: Read changes/logs and verify green CI

**Files:**
- No changes.

**Interfaces:**
- Consumes: git, app logs, `/api/logs`, CI.

- [ ] **Step 1: Read changes**
  `git status --short --branch`; `git diff`; `git log --oneline -8`; confirm only intended files changed; no temp files; no secrets.
- [ ] **Step 2: Read logs**
  App logs via `adb logcat` when device connected; server logs via `/api/logs` or app Server Logs; confirm no raw-JSON regression; `/api/health`.
- [ ] **Step 3: Verify app**
  `.\gradlew.bat :app:testDebugUnitTest :app:compileDebugKotlin`; real output `BUILD SUCCESSFUL`.
- [ ] **Step 4: CI**
  `app-tests` green before merge; public app repo only; no force pushes; no history rewrite.
- [ ] **Step 5: Defer app→PC downloader**
  Don’t implement app model download in this slice; write separate plan after current slice verified.

## Self-Review

- Spec coverage: Send/Stop + keyboard + no orientation hide; `stopStreaming`; 8 GB uncensored HF Q4_K_M; pull + `/api/tags` + select; read changes/logs; defer app→PC downloader. All covered.
- Step scan: minimal code + exact test + verification; no TBD; no unnamed functions.
- Type consistency: `isStreaming`, `onSendClick`, `onStopClick`, `viewModel.stopStreaming()`, `/api/tags`, `selectedModel`, `availableModels`.
- Review Focus: orientation, keyboard, cancellation, memory, model truth, discovery, deferred downloader; tasks verify.
- Proportion: small app change + manual model + verification; not full downloader.
