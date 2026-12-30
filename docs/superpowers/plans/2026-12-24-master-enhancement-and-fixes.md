# Master Enhancement & Bug-Fix Plan (Agent-Bridge, Command Center, MYlocalAI Android)

> **For agentic workers:** REQUIRED SUB-SKILL: Use subagent-driven-development (recommended) or executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix `fetch_url`/`web_search` and scan reasoning on `agent-bridge`, improve WCAG AA contrast and touch targets in `MYlocalAI` Android + Command Center, and complete safe Android↔Command Center chat/job sync.

**Architecture:** Treat `agent-bridge` (`:8081`) as execution truth, Command Center (`:8888`) `/api/chat-store` as thread mirror, and `MYlocalAI` Android Room DB as local client state with timestamp-preserving merges. Every fix is grounded in live log/runtime evidence collected on `2026-12-24`.

**Tech Stack:** Python/FastAPI (`server.py`, `portal.py`), Kotlin/Jetpack Compose/Room (`MYlocalAI`), ADB (`<android-device-id>`).

## Global Constraints
- Keep `8888` canonical and `8899` (`portal-test.service`) running for comparison.
- Never overwrite running/pending jobs during chat-store sync.
- Never delete files/services without explicit user approval.
- Touch targets >= `44dp` (Android/mobile) and contrast >= `4.5:1` (WCAG AA).

## Review Focus
- `web_search` DuckDuckGo `HTTP 202` fallback returning Bing `ck/a` tracking URLs instead of clean target URLs.
- `fetch_url` stripping HTTP headers/status/HTML tags, leaving security/debug prompts blind to CSP/HSTS/cookies/forms.
- `GET /` returning `404` in `agent-bridge` logs on every health/browser probe.
- `AppTokens.TextFaint` (`0xFF7F849C`) on `SurfaceRaised` (`0xFF26263A`) failing WCAG AA at `4.00:1`.
- Android `LocalChatRepository.saveMessage()` rewriting timestamps if used for remote sync merge.

---

### Task 1: Fix `web_search`, `fetch_url`, and `GET /` on `agent-bridge`

**Files:**
- Modify: `/home/snow/agent-bridge/server.py` (`search_web_results`, `fetch_url`, root `GET /`)

**Interfaces:**
- `web_search(query: str, max_results: int = 5) -> dict` returns decoded destination URLs (unwrapping Bing `ck/a` `u=` base64 param) and handles DDG `202` cleanly.
- `fetch_url(url: str, include_headers: bool = False) -> str` returns HTTP status, final URL, key security/content headers (`content-type`, `strict-transport-security`, `content-security-policy`, `x-frame-options`, `set-cookie` names only) + bounded body text.
- `GET /` returns `200 OK` JSON status (`{"service":"agent-bridge","status":"ok","health":"/api/health"}`) to eliminate `404` log noise.

- [ ] **Step 1:** Write a verification script testing `web_search("jawlany.com", 3)` (asserting no `bing.com/ck/a` URLs), `fetch_url("https://jawlany.com")` (asserting `HTTP 200` + header summary), and `GET /` (`200 OK`).
- [ ] **Step 2:** Run the script before patching to confirm current failures (`bing.com/ck/a`, missing headers, `404` on `/`).
- [ ] **Step 3:** Patch `/home/snow/agent-bridge/server.py`, run `python3 -m py_compile server.py`, restart `agent-bridge`, and verify `systemctl is-active agent-bridge`.
- [ ] **Step 4:** Re-run the verification script and confirm all assertions pass, then commit & push to `codex/fix-scan-stale-replay-20261224`.

---

### Task 2: Android UI/UX Contrast, Touch Targets, and Sync Indicator

**Files:**
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\ui\theme\AppTokens.kt`
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\ui\components\BottomInputBar.kt`
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\ui\ChatViewModel.kt`

- [ ] **Step 1:** Lighten `AppTokens.TextFaint` from `0xFF7F849C` to `0xFF9399B2` (achieves >= `5.1:1` on `SurfaceRaised` `0xFF26263A` and `5.8:1` on `SurfaceBase` `0xFF1E1E2E`).
- [ ] **Step 2:** In `BottomInputBar.kt`, add `heightIn(min = 44.dp)` to clickable chips (`Clear images`, `Queue`, `Model`, `Engine`, `Clear`) so every interactive target meets >= `44dp`.
- [ ] **Step 3:** Add a lightweight `lastCommandCenterSyncAt` / `syncStatusText` indicator in `ChatUiState` + `HealthDiagnosticsDialog` so users see when the chat was last mirrored to `:8888`.
- [ ] **Step 4:** Build (`.\gradlew.bat :app:assembleDebug`), install on `<android-device-id>`, launch `MainActivity`, and verify clean `logcat` (no `AndroidRuntime` errors).

---

### Task 3: Safe Timestamp-Preserving Room Merge (P1 Full Sync)

**Files:**
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\data\local\ChatDao.kt`
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\data\local\LocalChatRepository.kt`
- Modify: `C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\app\src\main\java\com\example\mylocalai\ui\ChatViewModel.kt`

- [ ] **Step 1:** Add `upsertSessionPreservingTimestamps` and `insertMessagesIgnoreDuplicates` in `ChatDao.kt` / `LocalChatRepository.kt` (never calling `saveMessage()` which overwrites `createdAt`).
- [ ] **Step 2:** Add `pullFromCommandCenter()` in `ChatViewModel.kt` that skips any session with an active/pending/queued bridge job (`pending`/`watch`/`queue` non-empty) and merges only newer/missing messages.
- [ ] **Step 3:** Build, install on `<android-device-id>`, smoke-test prompt send + Command Center visibility + app rotation/reopen, then commit & push `feat/agent-engine-selector`.

---

### Task 4: Command Center Polish & Re-Verification

**Files:**
- Modify: `/home/snow/convert-hub/portal.py`

- [ ] **Step 1:** Add a subtle "Synced from Android" badge (`source === "android"`) in the Command Center chat list/header on `:8888`.
- [ ] **Step 2:** Verify `py_compile portal.py`, restart `convert-hub`, and confirm `200 OK` on `/api/services`, `/api/chat-store`, and `/api/stirling/status`.
