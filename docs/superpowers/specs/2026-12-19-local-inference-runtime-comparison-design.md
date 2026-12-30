successfully downloaded text file (SHA: 9aea3a6e8c2671946b58d1e0b55ab6cd2fbdfc04)# Local Inference Runtime Comparison Design

## Intent

Determine whether Edge0 or smolmaxxing improves MYlocalAI's existing Ollama setup on the SSH-managed Ubuntu PC, especially for answer quality, response speed, offline operation, and low hardware cost. Keep Android app and Bridge behavior unchanged unless results justify a later, separately approved integration.

## Goals

- Establish reproducible Ollama baseline on the live Bridge host.
- Evaluate Edge0's compatible legacy `edge0-35b` CPU path on that host if measured RAM, CPU, and disk headroom permit.
- Evaluate whether smolmaxxing has a useful x86_64 Linux path for the Bridge host; its published tuning targets ARM small devices, so do not presume it helps this PC.
- Compare quality on identical short prompts and report first-token latency, generation throughput, peak resource use, stability, setup/download footprint, and offline usability.
- Keep inference endpoints loopback-only; test through Bridge or SSH tunnel, never expose test runtimes publicly or through Tailscale.

## Non-goals

- No Android client changes, Bridge routing changes, system service changes, deployment, push, or model removal.
- No 120B/145B Edge0 model downloads; these target substantially stronger GPU systems.
- No large download, conversion, build, or benchmark until SSH access works and host resource limits/model footprint are reviewed.
- No claims that upstream benchmark figures predict this host's performance.

## Constraints

- User specified SSH-managed Ubuntu PC as sole target; Windows laptop and Android device are out of scope.
- Preserve existing Bridge/Ollama behavior and user data.
- Bridge must remain tailnet-only; test servers bind to `127.0.0.1`.
- Keep CPU/RAM/disk bounded, run one benchmark at a time, use short prompts, and stop if host becomes memory-pressured or Ollama/Bridge health degrades.
- No deployment or persistent service changes without separate approval.

## Current evidence

- Bridge `http://100.64.0.1:8081` returns healthy `/api/health` and `/api/diagnostics`; Ollama check returns HTTP 200.
- Ollama catalog lists 17 installed entries, including Gemma 4, Qwen 3.5, Ministral, Llama 3.x, and Qwen 2.5 Coder models.
- Bridge host diagnostics report 7.65 GB total RAM, about 5.6 GB available at inspection, 116.7 GB free on root/home filesystem, 8 logical CPUs, and no active Bridge workers. GPU and CPU model are not yet known.
- SSH public-key auth from workstation currently fails for `fadiu@100.64.0.1`; user is restoring access.
- Edge0's latest 120B/145B models are unsuitable for this host-class pilot. Its legacy `edge0-35b` has a CPU build and OpenAI-compatible local server. Upstream docs state roughly 18 GB original weights and 20 GB converted assets, plus temporary conversion space; published CPU reference is a different 32 GB Windows machine, not this host.
- smolmaxxing is a patched `llama.cpp`; documented performance work centers on ARM NEON devices. x86_64 benefit on this host is unproven and must be a low-cost compatibility probe before any large model transfer.

## Approaches considered

1. **Install both runtimes immediately.** Fast comparison, but risks contention, large downloads, and wasted storage on an unverified x86 host. Rejected.
2. **Ollama baseline, then host capability/compatibility gates, then bounded sequential pilots.** Preserves live setup and spends resources only when warranted. Chosen.
3. **Desktop/phone-client testing.** Out of scope because user specified SSH PC only.

## Measurement design

- Use 3–5 short, fixed tasks covering factual instruction following, concise reasoning, code explanation, and a small deterministic code edit proposal; no secrets or personal data.
- Run each task twice after one warm-up where feasible. Keep context/output limits fixed and one runtime active at a time.
- Baseline at least two already-installed Ollama models: one fast/small and one stronger model. Select exact models after capturing `/api/tags` metadata and confirming their disk/RAM cost.
- For quality, score task-specific rubric (correctness, completeness, instruction adherence, hallucination) blind to runtime where practical; retain sanitized outputs.
- Record TTFT, total duration, output tokens/tokens per second, process peak RSS, CPU/GPU use if measurable, host available RAM, swap delta, and Bridge/Ollama health before/after.
- Edge0 pilot only if source/model storage and host memory thresholds allow; bind local server to loopback, compare same tasks, then stop it.
- smolmaxxing pilot begins with repository/build target review and x86_64 compile or test using existing local assets only. Do not download large model weights unless this probe shows a relevant x86 path and a smaller compatible model fits budget.
- Stop criteria: available memory falls below 1.5 GiB, swap use rises by more than 1 GiB during a run, Bridge/Ollama health fails, host thermal/resource distress appears, or any runtime attempts non-loopback listening.

## Deliverables

- A report in `docs/benchmarks/` with exact host/runtime/model versions, commands, raw sanitized timings, quality rubric/results, resource costs, failures, and recommendation.
- No production changes in this evaluation. Any follow-on integration proposal requires separate design approval and tests.

## Open implementation calls

- After SSH recovery, inspect CPU/GPU, OS, disk, installed tools, Ollama model sizes, service configuration, and resource headroom.
- Pick Ollama baseline models and whether Edge0 35B asset preparation fits the budget.
- Decide whether smolmaxxing x86 build probe is relevant based on repository build targets and host CPU ISA.
- Keep all experimental data under user home or approved temp; clean only newly created test artifacts after confirming exact paths and preserving downloaded model cache unless user approves removal.
