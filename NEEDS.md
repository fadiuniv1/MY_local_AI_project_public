successfully downloaded text file (SHA: 5765b881aee584c505462cfc33d651c144449433)# Inputs still needed from the user (2026-12-03)

Code-side items are implemented, tested, and published where noted. Remaining items need you.

## 1. Optional: back up the signing keystore
The release APK was signed with `Temp\opencode\my-local-ai.jks` (gitignored config in
`keystore.properties`). If that temp directory is cleaned, the exact published
signature cannot be reproduced. Copy both files somewhere safe if you care about
future signed updates using the same identity.

## 2. Optional: rename the public repos
Both old repos are archived, so the original names are effectively free. Renaming
`MY_local_AI_project_public` -> `MY_local_AI_project` and `agent-bridge-public` ->
`agent-bridge` would require updating local remotes and docs. Not required.

## 3. Optional: 2FA on the publishing GitHub account
Account-level setting, not repo-level. Confirm in GitHub Settings -> Security.

## 4. Host ops: reconcile live agent-bridge clone
Live Ubuntu server `100.64.0.1:8081` was redeployed with the minimal disk-total
`/api/health` fix and verified healthy. The host clone at `/home/snow/agent-bridge`
is `fadiuniv1/agent-bridge` (not the public repo), on `main` ahead 1 with local
modifications/untracked files. Sync or clean it deliberately without discarding local work.

## Already decided and done (no action needed)

- **Fresh repos (Option A):** published with clean history; old repos private + archived.
- **Free cloud model:** Groq key configured in a root-only systemd drop-in on the
  Ubuntu host; never committed or pasted in chat.
- **Signed APK:** built, signature verified with `apksigner`, attached to `v1.0.0`.
- **Releases / secret scanning / push protection / branch protection / private
  vulnerability reporting:** enabled and verified via GitHub API.
- **Screenshots:** redacted captures added and README/docs updated (app PR #8).
- **Agent-only endpoint routing / PC stats:** fixed and verified on device (app PR #9).
- **Server disk totals in /api/health:** merged in agent-bridge PR #7; live host patched/restarted.
