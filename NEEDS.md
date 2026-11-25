# What I need from you to finish 100%

Small checklist — everything else is implemented and tested.

## 1. Optional (for fast cloud model)
- A free API key from **Groq** (recommended: `https://console.groq.com/keys`).
  Free tier: 30 req/min, 1,000 req/day, 8k tokens/min. `llama-3.3-70b` was retired;
  use `openai/gpt-oss-20b` (fast) or `openai/gpt-oss-120b` (strong). Alternatives:
  Gemini AI Studio (free Flash models, but prompts may be used for training) or
  OpenRouter `:free` models (20/min, 50/day). All need a free key — there is no
  reliable anonymous free endpoint; the bridge stays fully local without one.
  Set on the Ubuntu host:
  ```bash
  sudo systemctl edit agent-bridge
  # [Service]
  # Environment=CLOUD_BASE_URL=https://api.groq.com/openai/v1
  # Environment=CLOUD_API_KEY=your_key
  # Environment=CLOUD_FAST_MODEL=openai/gpt-oss-20b
  # Environment=CLOUD_STRONG_MODEL=openai/gpt-oss-120b
  sudo systemctl daemon-reload && sudo systemctl restart agent-bridge
  ```
  Without this the app stays fully local — nothing breaks.

## 2. Before making GitHub repos public (decision needed)
Both repos are private. Old commits still contain internal data (server: a DB snapshot
and logs; app: the Tailscale IP). Choose one:
- **(a) Fresh repo** from the current clean tree, archive the old ones (safest), or
- **(b)** I can run `git filter-repo` in a fresh clone and force-push (rewrites hashes).
Tell me which; I won't rewrite shared history without your go-ahead.

## 3. Desktop screenshots (environment, not code)
GNOME 50 denies screenshot D-Bus to the service. To fix: on the Ubuntu desktop,
install/allow `gnome-screenshot` for the `snow` session, or grant the screenshot D-Bus
interface to the service user. You previously said to skip this — no action needed.

## 4. Images / assets (optional, for a nicer GitHub page)
No code changes needed — the app already has a custom launcher icon (`ai_logo`) and
adaptive mipmaps. If you want richer README screenshots, send me:
- 1–2 phone screenshots of the chat screen (tool cards + final answer).
- 1 screenshot of the chat queue panel.
- Optional: a 1280×640 feature graphic for the repo banner.
I can then embed them in `README.md`. I cannot capture the phone screen myself.

## 5. Release signing (optional, for Play/Distribution)
If you want a signed release build, provide a keystore path + alias, or let me generate
one locally (it will stay gitignored). Debug APK is already produced.
