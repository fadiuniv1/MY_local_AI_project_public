# Design: Universal Pairing QR + Power Tools for Snow (2026-12-30)

## Intent
Make connecting the Android app to this whole 3-PC setup **one scan**, independent of hardcoded addresses, and give the agent a few deterministic tools so it works like a frontier coding agent rather than looping over file reads.

## Part 1 — Universal pairing (recommended: bridge-hosted QR, usable from anywhere)

### The human flow
1. Open **Command Center** → click **"Pair phone"** (or open the bridge's `/pair` page directly on any PC/browser).
2. The **agent-bridge** — the execution truth the phone actually talks to — generates a QR and a short 8-character one-time code.
3. Scan with **MYlocalAI** → "Scan pairing QR" in Settings (or paste the code manually).
4. The app shows a clear confirmation screen: *"Connect to Agent Bridge at `<bridge>` and Command Center at `<portal>`?"*
5. Tap **Connect** → app saves both endpoints to DataStore, refreshes models/agents, and shows `ONLINE` + `● CC`.

### Why the bridge hosts it (not just the portal)
- The phone's primary dependency is the **bridge**; the portal may live on a different PC (this setup) or be temporarily down.
- One endpoint (`GET /pair`, `GET /api/pair/qr`, `POST /api/pair/verify`) on the bridge serves both the Command Center "Pair phone" button and direct bridge access. Everyone uses the **same** QR.
- Nothing is hardcoded: bridge and portal URLs come from the running host config (Tailscale IP / env), so the setup is general for any network.

### Alternatives considered
- **Portal-only QR:** simpler, but fails when the portal is down or on a different PC from the bridge; two sources of truth.
- **QR containing `BRIDGE_TOKEN`:** puts a shared secret on screen and in screenshots — rejected on security grounds.
- **Manual URLs only:** keep as fallback, not the primary flow.

### Security
- QR payload: `{"v":1,"bridge":"http://<tailscale-ip>:8081","portal":"http://<tailscale-ip>:8888","pair":"<8 random chars>"}` — **no tokens or passwords**.
- One-time code valid 5 minutes, in-memory only, single-use, rate-limited; verified by the bridge (`POST /api/pair/verify`).
- App validates scheme/host (private/Tailscale/LAN/localhost only), shows explicit confirmation, never stores the code.
- Portal QR uses `qrcode` Python SVG generator (installed on serverPC); Android uses CameraX + ZXing core with runtime camera permission.

## Part 2 — New deterministic agent tools (bridge)
Five bounded, read-only tools added to `DISPATCH` and tool schemas, with unit tests:
1. `search_files` — bounded regex/text search under HOME_DIR (excludes `.git`, `venv`, secrets), path:line snippets.
2. `git_inspect` — `status` / `diff --stat` / `log -n` / `show --stat`, no arbitrary git subcommands.
3. `json_query` — dotted-key lookup on JSON file/string, no eval.
4. `calculate` — safe AST arithmetic for exact math.
5. `model_stats` — effective `num_ctx`, loaded models, RAM and token budget facts to self-regulate context.

## Part 3 — Audit & big-prompt test plan
- **Before:** 320 bridge unittest, 155 Android JUnit, portal Playwright, `big_prompt_before.json`, `repair_final.json` + `hard_prompts_repair.json`, GitHub secret/IP audit, security/binds/health.
- **After:** same suites + new tool/security tests + `big_prompt_after.json` + QR pairing E2E on the 360dp emulator and Playwright portal QR check; clean commits with `.bak-*` excluded and no real IPs in public repos.
