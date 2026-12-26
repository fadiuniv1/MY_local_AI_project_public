# Changelog

## Unreleased (2026-12-26, meta fields, working pill, RAM-fit, YOLO busy, semantics, portal cleanup, bridge hardening)
- Typed meta fields (modelUsed, tokenCount, verifiedByTool) added with Room v5 migration; populated from agent and job responses.
- Working pill with progress ticker and polite TalkBack live region; localized strings for EN/HE/AR.
- RAM-fit model picker showing size indicators and a 1.2 GiB low‑RAM warning banner.
- YOLO detection with "busy" state during active scanning or streaming.
- Semantics: tools/thinking expanders expose button role and expanded state for TalkBack.

All notable changes to the Android client. Server changes are in the
`agent-bridge` repository.

## Unreleased (2026-12-03, session management)
- Session drawer: long-press a session to rename or pin/unpin it. Pinned sessions sort first.
- Room schema v4 migration adds `chat_sessions.isPinned`; session search/order includes pin state.
- Localized rename/pin labels in English, Hebrew, and Arabic.

## Unreleased (2026-11-30, notification intent)
- Notification taps now also work when the app is already open: `MainActivity.onNewIntent()` forwards the target session/task through a state flow that the Compose UI observes.

## Unreleased (2026-11-29, notification fixes)
- Notification taps now pass the target session synchronously before the ViewModel restores the saved session, so the correct chat opens instead of a new/old mix-up.
- Non-terminal software-task progress notifications are throttled (5 minutes per status/phase signature); terminal notifications always appear.

## Unreleased (2026-11-29, second pass)
- Fixed a queue stall: rejecting an invalid image prompt now drains the remaining queue.
- Error messages no longer render "null" for exceptions without a message.
- Localized toasts, destructive-action confirmations, health banners, top-bar chrome, attachment controls, Bridge Tools / task dialogs and session-goal status in English, Hebrew and Arabic (+49 strings per locale).

## Unreleased (2026-11-29)
- Fixed a queue state bug where an image prompt could leave the app permanently "streaming".
- Cancelled the real OkHttp SSE call on coroutine cancellation and made the loop cancellation-aware.
- Session switching now stops the active stream and bumps the request generation, so old responses cannot clear a newer stream's state.
- Terminal-first GUI pass: accessible queue chip, image attachments shown in the queue, honest "Run on PC…" label.
- 46 UI strings localized across English, Hebrew and Arabic (approval dialog, settings, drawer, status pills, quick actions, accessibility labels).

## 1.0.0 (2026-11-26)
- Async chat jobs with idempotent sends, live token streaming, SSE reconnect and WorkManager completion.
- Session continuity: server-backed per-tab goal/workspace/files, compact turn history, referential follow-ups, queue persistence and auto-resume.
- Chat queue with reorder/cancel, plan preview, review sub-agent, undo, per-tool permissions and notification preferences.
- File browser, download notifications, inline diffs, file chips and browser action.
- Publish-ready: `.env` config, MIT LICENSE, SECURITY.md, CONTRIBUTING.md, CI workflow, optional bridge-token auth, `PUBLISHING.md` and `NEEDS.md`.

Server compatibility
Requires a bridge exposing `/api/chat/jobs`, `/api/session-state`, `/api/plan`, `/api/review`, `/api/stats`, `/api/db/integrity` and optionally `/v1/chat/completions`.
