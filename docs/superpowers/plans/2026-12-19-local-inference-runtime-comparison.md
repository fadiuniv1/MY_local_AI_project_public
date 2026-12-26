# Local Inference Runtime Comparison Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Measure whether Edge0 or smolmaxxing improve the existing Ollama baseline on the SSH-managed Ubuntu PC, without changing production routing.

**Architecture:** Run read-only SSH inventory and Ollama baseline first, then evaluate Edge0 and smolmaxxing through isolated, loopback-only experiments gated by host capability and resource budgets. Store reproducible commands, sanitized measurements, and conclusions in a benchmark report; do not modify Android or Bridge runtime behavior.

**Tech Stack:** SSH/OpenSSH, existing Agent Bridge HTTP API, Ollama API, Edge0 `edge0-infer`, smolmaxxing patched `llama.cpp`, shell/Python benchmark scripts only if necessary.

**Spec:** `docs/superpowers/specs/2026-12-19-local-inference-runtime-comparison-design.md`

## Global Constraints

- Target SSH-managed Ubuntu PC only; do not use Windows laptop or Android phone.
- Keep Bridge and experimental inference listeners bound to loopback; do not expose through tailnet or public interfaces.
- No Bridge routing changes, Android changes, deployment, push, model deletion, or persistent service changes.
- Run one inference runtime/benchmark at a time; use short synthetic prompts and fixed output/context caps.
- Stop if available memory <1.5 GiB, swap use increases >1 GiB during a run, Bridge/Ollama health fails, host shows resource distress, or listener binds non-loopback.
- Do not download or convert large model assets before checking exact size and available disk/RAM; Edge0 35B documented path needs about 18 GB source and 20 GB converted assets plus temporary conversion space.
- Preserve existing models, services, files, and user data. Remove only test-created artifacts after reviewing exact paths.

## Review Focus

- **SSH identity/auth failure:** Must stop host actions and request access recovery; no password guessing or alternate access bypass. Verify with `ssh ... true` before any host command.
- **Stale or unsupported Bridge routes:** Baseline uses existing `/api/health`, `/api/diagnostics`, and `/api/tags`; record errors without changing service state.
- **Unknown host resource state:** Inventory CPU ISA, GPU, RAM, disk, current processes, service settings, and model sizes before install/download; threshold check must precede each pilot.
- **Experimental server accidentally network-exposed:** Verify bind address is exactly `127.0.0.1`; terminate run if any listener binds `0.0.0.0`, `::`, or tailnet address.
- **OOM/swap churn or degraded Ollama:** Sample resources and health before/during/after every run; stop at stated thresholds and do not rerun automatically.

---

### Task 1: SSH host inventory and baseline selection

**Files:**
- Create: `docs/benchmarks/2026-12-19-local-inference-runtime-comparison.md`
- No source-code changes.

**Interfaces:**
- Consumes: SSH credentials restored by user; existing Bridge endpoints.
- Produces: Inventory table with CPU model/ISA, GPU, memory, disk, OS, Ollama/runtime versions, installed model tags/sizes, and resource stop thresholds; selected two Ollama baseline models.

- [ ] Confirm key access with a non-mutating remote command such as `ssh -o BatchMode=yes <target> 'hostname && id -un && uname -a'`.
- [ ] Read-only inventory: CPU/ISA (`lscpu`), memory (`free -h`), disk (`df -h`), GPU (`nvidia-smi` when present), Ollama version, service environment/bind address without printing secrets, and current load/processes.
- [ ] Capture Bridge `/api/health`, `/api/diagnostics`, `/api/tags`; record only model names, sizes, and metadata needed for selection.
- [ ] Select smallest available Ollama model as fast baseline and strongest currently installed practical model as quality baseline; confirm memory footprint before any inference.
- [ ] Record exact inventory and selection rationale in report; do not disclose tokens or environment secrets.
- [ ] Verify health still reports `ok`, resources remain above stop threshold, and no user data changed.

### Task 2: Reproducible Ollama baseline

**Files:**
- Modify: `docs/benchmarks/2026-12-19-local-inference-runtime-comparison.md`
- Optional create: `tools/runtime_comparison.py` only if repeated timed requests cannot be measured reliably with existing Bridge/API tooling.

**Interfaces:**
- Consumes: Task 1 baseline model names and host inventory.
- Produces: Fixed prompt set, sanitized outputs, per-run TTFT/total time/tokens-per-second, CPU/RAM/swap snapshots, quality scores.

- [ ] Define 3–5 short synthetic tasks: factual instruction following, concise reasoning, code explanation, and small deterministic code-edit proposal; define correctness/completeness/adherence/hallucination rubric.
- [ ] Run one warm-up and two measured repetitions per task for each baseline model, sequentially, with same prompt, context, and output cap; use existing Bridge chat job/API path and retain request IDs only if useful.
- [ ] Capture server timing from response metadata where available; otherwise label client-observed latency distinctly.
- [ ] Score sanitized outputs without runtime/model labels where practical; do not include secrets or real personal data.
- [ ] Verify all baseline tasks complete, host remains above stop thresholds, Bridge/Ollama health stays healthy, and repeated runs are comparable; document variance and failures.

### Task 3: Edge0 feasibility and bounded pilot

**Files:**
- Modify: `docs/benchmarks/2026-12-19-local-inference-runtime-comparison.md`
- Create no persistent service/configuration files.

**Interfaces:**
- Consumes: Host inventory and Ollama task corpus/results.
- Produces: Edge0 feasibility decision; if eligible, same-task measurements and teardown confirmation.

- [ ] Check Edge0 current model/engine requirements against actual host CPU/GPU, RAM, free disk, OS, and supported backend. Exclude 120B/145B from PC test.
- [ ] Gate `edge0-35b` asset preparation against documented source/converted/temp storage, free disk, RAM headroom, transfer duration, and budget; if it fails, skip model download and record concrete blocker.
- [ ] If eligible, use a temporary isolated directory, pin source revision/version, verify model asset integrity, and ensure listener binds only `127.0.0.1`; no systemd or automatic startup.
- [ ] Run same fixed prompts sequentially with identical limits and resource telemetry. Do not run Ollama and Edge0 concurrently.
- [ ] Stop Edge0 server and verify process/listener gone; verify Bridge/Ollama health and host resources recovered.
- [ ] Record quality, latency, RSS, disk, setup time, failures, and fairness caveats beside Ollama baseline; mark any upstream model claim unverified locally.

### Task 4: smolmaxxing x86_64 feasibility probe

**Files:**
- Modify: `docs/benchmarks/2026-12-19-local-inference-runtime-comparison.md`
- No production code changes.

**Interfaces:**
- Consumes: Host ISA/OS inventory and Ollama prompt corpus.
- Produces: x86_64 build/support conclusion; optionally bounded same-task comparison if an appropriate existing small model is compatible.

- [ ] Inspect upstream build targets and patches for x86_64 support and whether target optimizations are architecture-specific ARM NEON.
- [ ] Prefer source/docs assessment and compile-only check using existing local dependencies; no model-weight download for this probe.
- [ ] If x86_64 path exists and a locally available compatible model can run, build in temp/worktree and run same fixed prompts under same caps; otherwise record why no valid inference comparison can be made.
- [ ] Verify any temporary process/listener stopped, no production files/services changed, Bridge/Ollama health healthy, and resource budget restored.

### Task 5: Decision report and cleanup review

**Files:**
- Modify: `docs/benchmarks/2026-12-19-local-inference-runtime-comparison.md`

**Interfaces:**
- Consumes: Tasks 1–4 evidence.
- Produces: Clear keep/switch/optional-runtime/no-go recommendation and reproducible evidence.

- [ ] Summarize all-runtime scorecard: quality, TTFT, generation speed, memory/swap, disk, setup burden, offline status, compatibility, and failure rate.
- [ ] State winner by goal (quality, speed, offline, low cost) and one overall recommendation; disclose missing or non-comparable data.
- [ ] Review exact temporary artifacts and remove only newly created test files/build products that are safe to remove; never remove downloaded model cache or prior user files without explicit approval.
- [ ] Final read-only checks: Bridge `/api/health`, `/api/diagnostics`, Ollama `/api/tags`, host resources, no experimental listener/process, `git diff --check`.
- [ ] Leave all production app/Bridge routing unchanged; request separate approval for any proposed integration or model pull on production.
