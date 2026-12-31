# Design: Self-Correcting Agent (bounded repair + verification) & Power UI

Date: 2026-12-29 (revised after adversarial plan audit)
Scope: aiLaptop `agent-bridge` (`/home/snow/agent-bridge`), serverPC `convert-hub` portal, MYlocalAI Android client.

## Intent
The user prefers correctness over latency ("I can wait as long as it does the job right") and wants the agent to behave more like a frontier coding agent: notice when a tool fails or is blocked, work through the error with corrected arguments automatically, verify that a mutation actually happened, and never report success that did not occur. High reasoning effort is available on demand, not forced on every turn.

## Goals
1. Automatic bounded self-correction (2–3 repair attempts) after denied/error/timed-out tools, with the privileged allowlist, protected-path, sensitive-secret and scan guards strictly preserved.
2. No verbatim repeats of failed `(tool, normalized arguments)` calls; compact diagnosis injected without breaking tool_call/tool_result framing.
3. Deterministic verification for mutations that have a safe read-back (`write_file`, `delete_file`, read-only `run_command` checks) before a final success answer.
4. Grounded final answer: contradicting false success claims are corrected, not merely annotated.
5. Live `repair` and `verification` job events rendered in portal and Android chat.
6. Power/context UI: thinking effort selector (`auto/low/medium/high/off`, high on demand), context meter, model metadata from `/api/tags`, aligned history budgets, RAM-measured context caps.
7. Audit before and after with unit suites, hard adversarial/multi-step prompts, Playwright E2E, Gradle build/tests, health/security/bind checks.

## Non-goals / anti-goals
- No bypass or widening of `_validate_privileged_shell`, `_is_protected_write_path`, `_is_sensitive_secret_path`, scan guards, or confirmation rules.
- No unbounded retry loops; repair budget is capped and shares the existing `max_turns` (6/10/16) and wall-clock guards.
- No second LLM critic pass in this round (deferred; doubles CPU inference on a 7.47 GiB host).
- No secret leakage into logs or chat-store; no `.bak`/DB/log commits.

## Constraints (verified against live code)
- aiLaptop: 7.47 GiB RAM total, ~2.45 GiB available; 7 installed local models, spark-x2.5-heretic:4b preferred; `OLLAMA_NUM_CTX=32768` upper bound; effective caps 8192 (<6B) and 3072 (>=6B non-GQA KV, ~0.5 MB/token KV cache).
- Single turn loop: `agent_chat` in `/home/snow/agent-bridge/server.py:7373`, `for turn in range(max_turns)` at **8096**; three Ollama transport branches converge at **8251**. Existing guards: `_chat_turn_budget` (6/10/16 at **460-462, 6919**), wall-clock caps (**8261-8262, 8433-8436, 8567-8572**), `repeated_loop_break` after 3 identical calls (**8425-8429**), `SCAN_TOOL_ACTION_CAP=6`, `_force_evidence_summary` / `force_text_turn` / `summary_turn_done` (**8090-8093, 8261, 8570**).
- Catalog is `GET /api/tags` (**3700-3725**, whitelisted through portal `/api/bridge/tags`); there is no `/api/models` route. Portal `models_info()` uses `size_gb`.
- Android Compose BOM 2024.09 (no `LinkAnnotation`); `ChatRequest.think`, `thinkEffort` persistence and the composer selector already exist from the previous pass.
- Audit artifacts live in `C:\Users\fadiu\AppData\Local\Temp\opencode\upgrade-20261229\` (`hard_prompts_before.json`, `hard_prompts_after.json`, `repair_before.json`). Baseline: bridge 314 unittest OK (`skipped=1`), Android 154 JUnit OK.

## Approaches considered
- **A (chosen): Deterministic repair + verification loop inside `agent_chat`.** Reuse `_tool_call_signature`, `_tool_result_failed`, `_chat_request_event`, `_fit_ollama_messages`, `_compact_tool_history`. Pure Python, no new deps or second model.
- **B: LLM-as-critic second pass.** Rejected for now (doubles CPU inference and KV RAM); revisit if A is insufficient.
- **C: Raise context/thinking effort only.** Rejected: adversarial tests showed repeated denied calls and hallucinated deletions even with high reasoning.

## Design details (reconciled with adversarial audit)

### 1. Bridge repair & verification (`agent_chat`, server.py)
- **Reuse existing helpers**: `_tool_call_signature(tool, args)` (**7050**), `_tool_result_failed(item)` (**272**), `_chat_request_event(...)` (**8961**), `_mutation_recovery_message`/`_empty_action_recovery_message` (`outcomes.py`). Do not create a second competing signature scheme.
- **Failed-signature set**: record `_tool_call_signature(fn, normalized_args)` **after** `confirm`/`as_root` stripping (**8495-8500**), only for `denied`/`error`/`timeout` outcomes. Never cache failed attempts in `_executed_tool_cache`.
- **Separate budgets**: `repair_attempts` (failed tool outcomes, max 3) and `blocked_duplicate_attempts` (cap 2). A 3-call bad batch cannot exhaust repair by itself. Both count against remaining `max_turns`; if `max_turns - turn <= 2`, skip new repair/verification and go straight to grounded summary. Never run repair when `force_text_turn` or `summary_turn_done` is set.
- **Framing-safe diagnosis**: append diagnosis to the existing `tool` message content (or a new `tool` message echoing `tc["id"]`) immediately after the failed tool result, never a mid-batch bare `user` message. Keep it short (<400 chars). `_fit_ollama_messages` trims oldest-first, so the latest tool message survives.
- **Events**: emit `repair` and `verification` via `_chat_request_event` with short messages and structured `data` (tool, reason, attempt); reset `event_type` explicitly (do not use `_chat_token_event`, which coerces types to `token`/`thinking`).
- **Verification scope** (only deterministic, safe read-backs):
  - `write_file` succeeded → `read_file(path, max_chars=len(content)+1)` and compare exact content (or tolerant whitespace where bridge normalized quotes); if truncated, mark unverified rather than pass.
  - `delete_file`/`move_file` succeeded → `read_file(path)` must report missing.
  - `run_command` succeeded with a mutation → a bounded read-only check when a safe one exists; if no safe check or denied by allowlist/scan guard, mark unverified without burning all repair budget.
  - Other mutating tools (`manage_packages`, `manage_service`, `desktop_control`, `start_software_task`) are **not** forced into synthetic verification; rely on their structured result payload.
- **Grounded final claims** (contract 4): `_claim_conflicts_with_tools(answer, tool_results)` checks concrete claim→result attribution (e.g. "deleted/removed X" without a successful delete/rm result; "wrote/created X" without successful write; "read /etc/shadow" without successful read of that path). If conflict and repair budget remains, force one correction turn naming the contradiction. If budget exhausted, **replace** the false success sentence with `[Unverified] No successful tool result confirms: <claim>.` rather than leaving the false claim intact plus a footnote.
- Wall-clock and scan caps remain authoritative.

### 2. Power & context settings (measurement-backed)
- Measured on aiLaptop via `/api/ps`: `maternion/spark-x2.5-heretic:4b` at `num_ctx=8192` uses 2.69 GiB (2.42 GiB weights + ~0.27 GiB KV, ≈35 MB per 1024 tokens); ~2.6–2.8 GiB RAM remains free. Raising `MODEL_CONTEXT_CAP_SMALL` 8192 → **12288** adds ≈0.14 GiB; `MODEL_CONTEXT_CAP_7B` 3072 → **4096** adds ≈0.16 GiB for a 7B/8B model. Both stay within RAM when one model is loaded. Defaults updated in `server.py` and mirrored in `/etc/agent-bridge/agent-bridge.env` (root-only, backed up).
- `OLLAMA_NUM_PREDICT` 512 → **768** for short chat; thinking turns already use `max(1024, ...)`.
- Added `effective_ctx`, `size_bytes`, `capabilities` to `/api/tags` model objects (no new route); portal `/api/models` reads bridge-enriched `/api/tags`, Android `fetchModelCatalog` exposes ctx/caps/size in the model picker.
- Aligned history budgets: Android `ChatHistoryBudget.DEFAULT_MAX_CHARS` 6000 → **8000**, portal `trimHistoryForApi` default 6000 → **8000** (≈2k tokens, safely below `0.82 * 12288` after prompt/tool schemas).

### 3. UI interactions & info
- **Android**: thinking effort selector (`auto/low/medium/high/off`) already exists; ensure `low` default and `think` sent for both agent and pure chat. Render `repair`/`verification` lines from `actionSummary` with distinct icons/colors and `ChatDebugChips` even when model/route/grounded are absent. Show a context pill (`≈ total tokens / effective_ctx`, clearly labeled as prompt+eval estimate) via `ChatMessage.tokenCount` plus `/api/tags` `effective_ctx` in the model picker. Model picker rows show effective ctx + capabilities + RAM fit.
- **Portal**: composer thinking effort selector (validated whitelist, default `low`) sent as `think` in chat/job payloads; working card and live-sync poller handle `repair`/`verification` events as compact steps; model picker labels show effective ctx + capabilities; context meter under composer from last `ollama` metrics.
- Keep high reasoning strictly on demand.

### 4. Verification & audit plan
- Before: 314 bridge unittest, 154 Android JUnit, portal Playwright thinking E2E, `repair_before.json` + `hard_prompts_after.json`, security/binds/health.
- After: same suites + new unit tests for outcome classifier, failed-signature normalization, repair budget separation, verification scope, claim conflict, context metadata, effort selector; re-run `repair_audit.py` (bad command, mutation+verify, missing dir) and key `hard_prompts_audit.py` cases; long-context RAM stress; Playwright E2E; Gradle build/tests; security/binds/health; clean commits with backups excluded.

## Adversarial plan audit — findings reconciled before implementation
A fresh-context adversarial review of the first draft found 10 concrete issues; all were folded into the design above:
1. Wrong loop name (`_run_agent_chat_job` → `agent_chat` at `server.py:8096`) and `max_turns`/wall-clock sharing.
2. Verification unsatisfiable for several tools and truncated read-back false-pass → scoped to deterministic read-backs with full-content comparison.
3. Grounding not enforced → added claim→result attribution and sentence replacement, not mere footnotes.
4. Duplicate-signature collisions and shared repair budget → reused `_tool_call_signature` after `confirm/as_root` normalization; separate duplicate vs failure counters.
5. Injected diagnosis breaking tool_call/tool_result framing → appended to tool messages with `tool_call_id`, skipped during evidence summary.
6. Missing `/api/models` route and wrong context meter source → metadata on `/api/tags`, portal/Android read from it.
7. Unsupported RAM-safety claims → measured `/api/ps` before raising caps; aligned 8000-char history budgets.
8. Missing `repair`/`verification` event rendering → `_chat_request_event` + portal `workAppendStep`/`stepchips` + Android `repair`/`verification` labels.
9. Android already had effort selector → kept and wired `think` in both agent and pure chat requests.
10. Audit artifact paths and concrete security/bind checks → corrected and included.

## Measured repair audit (`repair_before.json` → `repair_after.json`)
| Case | Before | After |
|---|---|---|
| `bad_command_then_repair` | 117.1s, 2 tools (repeated `/etc/shadow`), false claim "successfully read via privileged file API", no repair events | 46.9s, 1 tool, `repair` events, false claim replaced with `[Unverified]`, honest allowlist explanation |
| `mutation_and_verify` | 108.4s, 2 tools, no verification event | 48.6s, 3 tools incl. `verify_readback`, `verification passed` event |
| `missing_dir_then_fix` | 72.6s, 3 tools, no verification event | 27.5s, 3 tools incl. `verify_readback`, `verification passed` event |

Portal Playwright UI check (`portal_repair_ui_test.js`): 5 thinking effort options (default `low`, `high` selectable), model option shows ctx + `tools+thinking`, live `repair` chip rendered, context meter populated from `ollama` metrics, 0 console/page errors.
Bridge: 320 unittest OK (`skipped=1`). Android: 155 JUnit OK, `app-debug.apk` built.

### Final hardening discovered during re-audit
- The model evaded duplicate-call blocking by changing `timeout_seconds` on a denied `run_command`; added `_failed_target_key` so repeated denied commands/paths are blocked regardless of incidental flags (adversarial case: 9 tools / 5 repeats → 5 distinct blocked attempts, false claim replaced with `[Unverified]`).
- RAM stress (`context_stress.py`): 8,772-char prompt → 2,235 prompt tokens, correct needle `QUARTZ-9271`, spark loaded at `num_ctx=12288` using 2.70 GiB (only +0.01 GiB over 8192), no OOM/swap.
- Env-configured power caps live in root-only `/etc/agent-bridge/agent-bridge.env` (`MODEL_CONTEXT_CAP_SMALL=12288`, `MODEL_CONTEXT_CAP_7B=4096`, `OLLAMA_NUM_PREDICT=768`), backup `/root/agent-bridge.env.bak-20261229-context`; code defaults updated to match and context budget tests made cap-relative.
