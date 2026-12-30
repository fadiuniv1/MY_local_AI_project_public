successfully downloaded text file (SHA: 5677026fadb0ed21d48eb36048aae836a87644a8)# Chunked UI/UX & Web-Scan Grounding Plan (Resumable)

> **For agentic / next-session workers:** Execute one chunk at a time, verify on `<android-device-id>` / `100.64.0.1`, commit & push after each chunk so progress is never lost if tokens run out.

**Goal:** Ensure every web/URL scan or check prompt fetches live internet data (never creates local HTML files), fix remaining Android `ui-ux-pro-max` polish items, and keep Command Center (`:8888`) + Android Room DB cleanly synced.

---

## Chunk 1 (Completed): Fix Double-Bolt Pill + Reinstall + Server-Side Live `fetch_url` Grounding
- [x] **1.1 Android (`BottomInputBar.kt`):** Strip emoji `"⚡"` from `agent_mode` display text so only the crisp vector `Icons.Default.Bolt` renders (`AGENT MODE`, not `⚡ ⚡ AGENT MODE`).
- [x] **1.2 Android Build & Install:** Run `.\gradlew.bat :app:assembleDebug`, install on `<android-device-id>`, capture screenshot to confirm clean single-bolt `AGENT MODE` + visible `Send` + visible `Model`.
- [x] **1.3 `agent-bridge` (`server.py`):**
  - Expand `_is_security_scan_request` / add `_is_external_url_inspection_request` so `"check <domain>"`, `"scan <url>"`, `"inspect <url>"`, `"test <domain>"` (when not a website build) get read-only web tools (`fetch_url`, `web_search`, `research`, `run_command`) and NEVER `write_file`.
  - Add deterministic **live pre-fetch grounding** for external URL/scan prompts: extract the target URL (`https://<domain>` if scheme omitted), call `fetch_url(target_url)` server-side if no `fetch_url` tool result exists yet, record it in `tool_results` + `actions_taken`, and pass the real HTTP headers + body to the model so it cannot fabricate or create local HTML files.
- [x] **1.4 Live Smoke Test & Commit:** Run a live scan prompt on `jawlany.com` via `/api/chat/jobs`, confirm `fetch_url` ran with `HTTP 200` headers, zero local files created, and commit/push both repos.

---

## Chunk 2 (Completed): Android UI/UX Polish (`ui-ux-pro-max` Message Cards & Tool Cards)
- [x] **2.1 Tool Card Grouping:** Collapse consecutive `toolResults` (`> 2`) in `ChatMessageItem.kt` into a compact expandable summary (`"N tool calls (tool1, tool2)"`) so long agent runs don't flood the screen.
- [x] **2.2 Touch Targets on Message Action Chips:** Ensure `Copy`, `Share`, `Review`, `Regenerate` buttons in `ChatMessageItem.kt` meet `heightIn(min = 44.dp)` for mobile accessibility.
- [x] **2.3 Build, Install, Verify & Commit:** Verify on `<android-device-id>`, commit & push `feat/agent-engine-selector`.

---

## Chunk 3 (Completed): Command Center (`:8888`) + Android Sync Polish
- [x] **3.1 Command Center (`portal.py`):** Add a manual "Sync" button (`#cc-syncnow`) in the sidebar header and verify `8888` vs `8899` parity.
- [x] **3.2 Android (`ChatViewModel.kt`):** Throttle foreground `pullFromCommandCenter(manual = false)` (`>= 30s`) without interrupting active streaming jobs.
