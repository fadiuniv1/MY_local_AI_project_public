# Next Moves Plan (After Ghost-Chat Fix)

## Done just now
- [x] Removed empty-key (`""`) ghost chat from Command Center `/api/chat-store`.
- [x] `pushCurrentChatToCommandCenter()`: skip blank `sessionId` and empty non-manual pushes (prevents ghost "Android chat" entries before state loads).
- [x] `pullFromCommandCenter()`: skip blank keys.
- [x] Rebuilt + `testDebugUnitTest` → `BUILD SUCCESSFUL`.

## Next (in order)
- [ ] **1. Reconnect & Install APK:** Phone `<android-device-id>` is currently not shown in `adb devices` (USB unplugged). Reconnect USB, run `adb install -r -d app\build\outputs\apk\debug\app-debug.apk`, launch app, confirm no ghost chats appear in Command Center.
- [ ] **2. Real Scan Verification on Phone:** Send a fresh chat prompt in the app: `"check jawlany.com security headers"`. Confirm live `fetch_url` runs, real HTTP headers appear in the answer, and **no `.html` file is written** (log + `find /home/snow -name '*.html' -mmin -10`).
- [ ] **3. Clear Button Cross-Test:** Clear one chat on Command Center → verify it disappears from Android; clear one on Android → verify it disappears from Command Center `/api/chat-store`.
- [ ] **4. Latest Commit Note:** `agent-bridge` (`d02ba8f`) and `convert-hub` are live and `active`; no server code changes needed unless Step 2 reveals a new issue.
