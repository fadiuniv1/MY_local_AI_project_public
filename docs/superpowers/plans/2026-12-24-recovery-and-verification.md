# Recovery & End-to-End Verification Plan (2026-12-24)

## Incident found while re-checking
- `agent-bridge` live tree was switched at `14:10:08` from `codex/fix-scan-stale-replay-20261224` back to `fix/bridge-hardening` (`8bde0ee`, tag `last-good`) — reflog shows `merge last-good: Fast-forward`.
- Result: live `server.py` **lost** all 6 scan-fix commits (`98d673b`..`d02ba8f`): no `GET /`, no read-only scan guard, no `_extract_target_urls` pre-fetch, no multi-engine Bing→Brave→DuckDuckGo search. `GET :8081/` was returning **404**.

## Done in this pass
- [x] **P1 — Ported scan fixes onto production branch** `fix/bridge-hardening`:
  - Cherry-picked the 6 scan commits in a scratch worktree, resolved 2 conflicts while preserving both hardening features (localized answers, `_not_executed_content`, choices) and scan evidence notes.
  - Added `_is_readonly_scan_command()` + dispatch-time scan guard blocking `write_file`, `transfer_file`, `start_background_command`, `start_software_task`, and non-read-only shell commands (redirection, `tee`, `rm`, `http.server`, `curl -o`, POST data, heredocs, etc.) during external scan prompts.
  - New commits on `fix/bridge-hardening`: `54b6e2e`..`b83bb3f`; final `b83bb3f`.
- [x] **P2 — Deployed & verified live:**
  - `agent-bridge` restarted, `active`; `GET :8081/` → `200` (`{"service":"agent-bridge","status":"ok"}`); `/api/health` → `200`.
- [x] **P3 — Read-only scan guard verified:** helper unit checks passed — allowed read-only `curl -sI https://...`, `nmap -sV ...`; blocked `> file`, `curl -o`, `wget -O`, `rm`, `python3 -m http.server`, `nohup`, `curl -X POST`, `sed -i`, heredoc, `python -c`.
- [x] **P4 — Live scan smoke test passed:**
  - `POST /api/chat` `"check jawlany.com security headers"` ran live `fetch_url` (`output_chars=8000`), `execution_status=tools_invoked`, `tool_count=2`.
  - Answer reported real observed headers from jawlany.com (`Server: Apache`, `Content-Type: text/html; charset=UTF-8`, `Referrer-Policy: no-referrer-when-downgrade`) and missing security headers, with no fabricated "fixed" claims.
  - **No `.html` file created** (`find /home/snow -name '*.html' -mmin -30` → empty; no new user files).
- [x] **P5 — Bidirectional sync server-side verified:**
  - No `""` ghost key in `/api/chat-store` (`chats=5`, `deleted=13`).
  - Synthetic chat `sync-verify-20261224` created via `POST /api/chat-store`, then cleared with tombstone → disappeared from `chats`, appeared in `deleted` (`chats=5`, `deleted=14`); original store restored exactly (`chats=5`, `deleted=13`, `RESTORED_OK True`).
  - Reviewed Command Center JS `mergeChatStores` / `ccDeleteChat` / `ccClearAllChats` and Android `pushCurrentChatToCommandCenter` / `pullFromCommandCenter` / `syncDeletedToCommandCenter` for tombstone and in-flight preservation.
- [x] **P7 — Rollback guard:**
  - `fix/bridge-hardening` pushed to `origin/fix/bridge-hardening` (tracks upstream).
  - `last-good` tag moved from `8bde0ee` to `b83bb3f` so future "restore last-good" keeps the scan fixes.
  - Scratch worktree `/tmp/ab-test` and temp scripts removed.

## Blocked / manual
- [~] **P6 - Android device install & smoke test:** device connected (`<android-device-id>`) and latest debug APK installed/launched. Still needs manual on-device tap smoke: run `"check jawlany.com security headers"` in app, test image attach + vision answer, test `Detect (YOLO)`, and cross-test Clear/Delete propagation both ways.

## Follow-up plans (next)
- [x] **P8 - Bridge scan latency:** optimized live. Simple header/status scans now reuse server-side prefetch evidence, skip tool loop, use compact prompt and lower predict budget. Real smoke `"check jawlany.com security headers"`: ~57s end-to-end (down from ~243.7s), one prefetch fetch, no extra model re-fetch. Evidence remained live/observed.
- [~] **P9 - Android sync regression tests:** added pure helper `CommandCenterChatStoreLogic` + JVM tests (tombstone delete rule, remote-deleted skip, preserve pending/watch/queue on push, in-flight detection) and wired into `ChatViewModel`; tests passed. Portal merge regression also verified via Node harness (cleared pending not revived, in-flight pending preserved, tombstones win). More end-to-end sync cases still useful.
- [ ] **P10 - Phone real-device verification** (depends on P6 manual): confirm on-device no ghost chats, real headers displayed in Android UI, image send works, and Clear/Delete propagation both ways between Android and Command Center `:8888`.

## Additional completed (2026-12-24 follow-up)
- [x] Command Center image attach/send UI (resize/preview, vision-model auto-switch) + bridge pure-chat image support.
- [x] Local YOLOv8n ONNX (CPU, onnxruntime in bridge venv) + `POST /api/vision/detect` + agent `detect_objects` tool + optional YOLO evidence injection for image chats.
- [x] Command Center "Detect objects (YOLO)" button and Android `Detect (YOLO)` action.
- [x] "Clear server conversations" in Command Center + Android (clears CC chat store + bridge history; local reset on Android). Dry-run preview added before confirm (counts shown).
- [x] Bridge `POST /api/conversations/clear` supports `dry_run=true` (safe count preview). Real clear not executed.
- [x] Smoke DB cleanup: removed only `smoke-p8-*` and `smoke-yolo` / `smoke-yolo-tool` rows+events.

## Notes
- `:8888` (`convert-hub`) and `:8899` (`portal-test`) both `active`, HTTP `200`.
- Do not delete old branches/tags/backups without user approval (`fix/hermes-recovery-cleanup-20261222` still points at old `8bde0ee`).
- `convert-hub` has no git remote configured; latest portal commit is local-only.
