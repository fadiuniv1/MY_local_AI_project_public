# Chunked UI/UX & Web-Scan Grounding Plan (Resumable)

> **For agentic / next-session workers:** Execute one chunk at a time, verify on `JNGYUOHU49N7D6JV` / `100.67.146.29`, commit & push after each chunk so progress is never lost if tokens run out.

**Goal:** Ensure every web/URL scan or check prompt fetches live internet data (never creates local HTML files), fix remaining Android `ui-ux-pro-max` polish items, and keep Command Center (`:8888`) + Android Room DB cleanly synced.

---

## Chunk 1 (Active Now): Fix Double-Bolt Pill + Reinstall + Server-Side Live `fetch_url` Grounding
- [ ] **1.1 Android (`BottomInputBar.kt`):** Strip emoji `"⚡"` from `agent_mode` display text so only the crisp vector `Icons.Default.Bolt` renders (`AGENT MODE`, not `⚡ ⚡ AGENT MODE`).
- [ ] **1.2 Android Build & Install:** Run `.\gradlew.bat :app:assembleDebug`, install on `JNGYUOHU49N7D6JV`, capture screenshot to confirm clean single-bolt `AGENT MODE` + visible `Send` + visible `Model`.
- [ ] **1.3 `agent-bridge` (`server.py`):**
  - Expand `_is_security_scan_request` / add `_is_external_url_inspection_request` so `"check <domain>"`, `"scan <url>"`, `"inspect <url>"`, `"test <domain>"` (when not a website build) get read-only web tools (`fetch_url`, `web_search`, `research`, `run_command`) and NEVER `write_file`.
  - Add deterministic **live pre-fetch grounding** for external URL/scan prompts: extract the target URL (`https://<domain>` if scheme omitted), call `fetch_url(target_url)` server-side if no `fetch_url` tool result exists yet, record it in `tool_results` + `actions_taken`, and pass the real HTTP headers + body to the model so it cannot fabricate or create local HTML files.
- [ ] **1.4 Live Smoke Test & Commit:** Run a live scan prompt on `jawlany.com` via `/api/chat/jobs`, confirm `fetch_url` ran with `HTTP 200` headers, zero local files created, and commit/push both repos.

---

## Chunk 2 (Next): Android UI/UX Polish (`ui-ux-pro-max` Message Cards & Tool Cards)
- [ ] **2.1 Tool Card Grouping:** Collapse consecutive identical `run_command` / `read_file` tool cards in `ChatMessageItem.kt` into a compact expandable summary (`"6 tool calls · tap to expand"`) so long agent runs don't flood the screen.
- [ ] **2.2 Touch Targets on Message Action Chips:** Ensure `Copy`, `Share`, `Review`, `Regenerate` buttons in `ChatMessageItem.kt` meet `heightIn(min = 44.dp)` for mobile accessibility.
- [ ] **2.3 Build, Install, Screenshot & Commit:** Verify on `JNGYUOHU49N7D6JV`, commit & push `feat/agent-engine-selector`.

---

## Chunk 3 (Future): Command Center (`:8888`) + Android Sync Polish
- [ ] **3.1 Command Center (`portal.py`):** Add a manual "Sync now" / refresh indicator in the sidebar header and verify `8888` vs `8899` parity.
- [ ] **3.2 Android (`ChatViewModel.kt`):** Periodically pull Command Center updates when the app is foregrounded (`>= 30s` throttle) without interrupting active streaming jobs.
