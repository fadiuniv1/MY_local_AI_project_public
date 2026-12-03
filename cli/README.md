# Terminal client

Small Python CLI for the Agent Bridge API. It uses the same HTTP endpoints as the Android app.

## Setup

```bash
python cli/agent_cli.py
```

Reads from the gitignored `.env` if present:

- `REMOTE_API_BASE_URL` - bridge URL, default `http://localhost:8081`
- `CLI_SESSION_ID` - optional fixed session id
- `CLI_MODEL` - model name, default `qwen3.5:4b`

## Commands

- `/help` - show commands
- `/model <name>` - set model
- `/session <id>` - set session
- `/models` - list models
- `/plan <text>` - request a plan
- `/review` - review current session changes
- `/files [path]` - list files
- `/read <path>` - read a file
- `/run <command>` - run a command
- `/quit` - exit

Plain text is sent as a chat prompt. Token events stream to the terminal when available.
