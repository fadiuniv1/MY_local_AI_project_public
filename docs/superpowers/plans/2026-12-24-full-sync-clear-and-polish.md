successfully downloaded text file (SHA: 232454f356941b00b12d34cfb4899dbbba9d20d1)# Full Bidirectional Sync, Clear Propagation & Final Polish Plan

**Goal:** Ensure Clear/Delete in either Command Center (`:8888`) or Android (`MYlocalAI`) propagates cleanly both ways, verify `agent-bridge` scan/search reliability, and run all build/unit checks.

- [x] **Phase 1: Bidirectional Clear/Delete Sync (`ChatViewModel.kt`)**
  - Update `pullFromCommandCenter()` to delete local Room sessions listed in Command Center `deleted` map (unless currently streaming).
  - Add `syncDeletedToCommandCenter(sessionIds)` and call it from `clearCurrentConversation()`, `clearAllChats()`, and `deleteSession()`.
- [x] **Phase 2: Server & Sync Verification (`100.64.0.1`)**
  - Prune our synthetic smoke-test sessions (`smoke-scan-*`, `chunk1-live-scan-test`) from `sessions.db` so user history stays clean.
  - Verify `agent-bridge`, `convert-hub` (`8888`), and `portal-test` (`8899`) are all `active` and healthy.
- [x] **Phase 3: Android Build, Unit Tests, Device Install (if connected) & Push**
  - Run `.\gradlew.bat :app:assembleDebug` and `.\gradlew.bat :app:testDebugUnitTest`.
  - Commit & push `feat/agent-engine-selector`.
