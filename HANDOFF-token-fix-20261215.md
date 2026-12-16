# Handoff — token-cost fix (portal + bridge + Android app) + resume state
Created 2026-12-15 evening (IST). Forked into a NEW lean chat.
New session: read this file, then execute "TASK". Do not re-investigate; root causes are confirmed below.

## TASK (user: "sending 'hey' costs too many tokens — fix both [chats], enhancements on bridge, command center, and the android app")
Make every chat turn cheap regardless of conversation length, in all three clients:
1. **Command Center / portal** (`C:\Users\fadiu\AppData\Local\Temp\opencode\portal.py`,
   PC `~/convert-hub/portal.py`)
2. **Agent Bridge** (`C:\Users\fadiu\AndroidStudioProjects\agent-bridge-public\server.py`,
   PC `~/agent-bridge/server.py`)
3. **Android app MYlocalAI** (`C:\Users\fadiu\AndroidStudioProjects\MYlocalAI\`)

### Confirmed root causes (verified by reading code — do not re-investigate)
- **Portal, Chat-only mode:** `portal.py` ~line 1406 sends
  `messages: c.messages.slice(-20).map(full text)` every turn. Assistant replies are
  stored up to 4000 chars → up to ~80k chars ≈ 20k tokens per "hey".
- **Bridge, pure chat:** `_run_pure_chat_job` (server.py ~6109) fits history by
  `history_budget = max(600, int(num_ctx * 3.0) - ...)` (~line 6140) — with a large
  num_ctx this is toothless (no absolute cap, no per-message cap).
- **Android app:** `ChatViewModel.kt` line ~3006 builds
  `historyForApi = _uiState.value.messages.dropLast(1).filter {...}` — ALL messages,
  no length caps. Sent in full to pure-chat jobs (lines ~3095–3104,
  `messages = historyForApi.map {...}`) and to the legacy direct stream
  (line ~3112 `chatRepository.streamChat(baseUrl, model, systemPrompt, historyForApi, mode)`).
- **Already lean, leave alone:** portal Agent mode (sends prompt only; bridge
  `get_session_history(limit=12, max_chars=8000)` at server.py ~781/~4999);
  Android Agent mode (ChatRequest has prompt, no messages list).

### Fix design (apply consistently)
Write one small budget rule, implemented natively in each codebase:
- Walk messages newest→oldest; include until ~**6000 chars total**.
- Per-message cap: assistant ~**1200 chars**, user ~**2000 chars** (truncate middle or end with "…").
- ALWAYS include the newest user message in full (up to its cap).
- Drop oldest first; never exceed the total budget.

1. **Portal:** replace `slice(-20)` mapping with a `trimHistoryForApi(messages, 6000)`
   helper (pure function, unit-testable). Keep `prompt`/`system_prompt` fields unchanged.
2. **Bridge:** in `_run_pure_chat_job`, hard-cap incoming messages before
   `_fit_history`: max last 12 messages, per-message ~2000 chars, total history
   ~12000 chars regardless of num_ctx. Consider a shared helper; keep
   `PureChatReq` schema unchanged (messages max_length=200 stays).
3. **Android:** add `util/ChatHistoryBudget.kt` (pure Kotlin, ~same rule) and apply at
   `ChatViewModel.kt` ~3006 (pure-chat payload) and ~3112 (legacy stream) — cap the
   list BEFORE mapping to API maps. Add JVM unit tests in `app/src/test/java/...`
   (see existing test style; find with glob `app/src/test/**/*.kt`).
   Do NOT change DB schema or UI behavior.

### Validate locally (real output only)
- Portal: `python -m py_compile portal.py`; extract JS and `node --check`
  (pattern exists: `C:\Users\fadiu\AppData\Local\Temp\opencode\portal_v2_check.py`,
  ids must stay clean: "ids 71 dup []").
- Bridge: `python -m py_compile server.py`; run its test suite if present
  (check `agent-bridge-public` for tests; `python -m pytest` or unittest discover).
  Commit conventional style. Public repo only, NEVER the Groq key, no force push,
  CI must be green before claiming push success.
- Android: `gradlew.bat :app:testDebugUnitTest` (or closest) + `:app:compileDebugKotlin`;
  fix only what your change breaks.

### Deploy to PC (`snow@100.67.146.29`, key auth, `sudo -n` works)
- Backup first: `portal.py.bak-tokenfix-20261215`, `server.py.bak-tokenfix-20261215`.
- scp portal → `~/convert-hub/portal.py`; scp bridge → `~/agent-bridge/server.py`.
- `sudo -n systemctl restart convert-hub agent-bridge`; confirm `is-active` both.
- Windows shell = PowerShell: no `head`; quoting fragile — prefer scp a Python probe
  to PC `/tmp` and run it there.

### Verify live (evidence required)
- `systemctl is-active convert-hub agent-bridge pc-files opsec-sentinel` all active;
  `systemctl --failed` empty; portal `/api/services` 25/25 online.
- Send a long-history pure-chat turn (portal or bridge API) and show that the
  request payload/history stayed ≤ budget (bridge job events or ollama
  `prompt_eval_count` before vs after; report actual numbers).
- Portal UI still works (browser click-through if available; else curl smoke).

## State verified 2026-12-15 (resume check — all live)
- Units convert-hub / opsec-sentinel / pc-files / agent-bridge: **active**, 0 failed.
- Portal: **25/25 services online**. OPSEC port in `~/Desktop/opsec-sentinel/PORT.txt`
  (was 55865; portal auto-reads).
- Docker (7): uptime-kuma, syncthing, excalidraw, dozzle, stirling-pdf, vert, vertd — up.
- PC Files (`:8091`, root=`/`, writes confined to home, dotfiles blocked, trash 7-day):
  probe **13/13 PASS**; local suite `pc-files\test_local.py` **15/15 idempotent**.
  Backups: `~/pc-files/pc_files.py.bak-resume-20261215`, `.bak-resume2-20261215`.
- Lighthouse (in-app browser): portal, OPSEC, PC Files **100/100/100, 0 failures**;
  html-validate live **0 errors** all three.
- Lab timer active; next run **Wed 2026-12-16 09:00 IST** (self-disables after Dec 22).
- Copyparty removed; rollback unit `~/copyparty-backup-20261215/`.

## Accepted residuals (user decisions — do NOT re-litigate)
- Syncthing GUI no password (tailnet-only); Kuma 0 monitors (user declined).
- PC Files root=`/` browsing, home-only writes, no login (tailnet only).
- Bridge `BRIDGE_API_TOKEN` unset; sudoers not narrowed (bridge runs as `snow`).
- QA test files cleaned from trash/Downloads.
