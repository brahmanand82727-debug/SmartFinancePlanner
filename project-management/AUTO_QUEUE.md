# AUTO_QUEUE — SmartFinancePlanner file-based hybrid loop skeleton

Status: SKELETON ONLY. No external API calls made. No master app code modified.
Purpose: give the agent (and the human) a single, monitorable queue of pending
feature-branch work plus hard guardrails. Items are worked on FEATURE BRANCHES
only; nothing reaches master without explicit human approval.

This file is read by the loop driver via file protocol (request in / reply out).
Keep secrets out of this file and all loop files — never put tokens/keys here.

--------------------------------------------------------------------------------
GUARDRAILS (strict — violations stop the run)
--------------------------------------------------------------------------------
G1. NO auto-merge to master. Merges require explicit human approval.
G2. NO tag mutations. Do not create/move/delete tags. Existing 15 tags are
    read-only landmarks; "keep all 15 tags untouched".
G3. NO secrets. Never read/print/store credentials, cookies, tokens, API keys,
    keystore passwords, or signing material in loop files or logs. Reference by
    placeholder name only (e.g. <KEYSTORE_PATH>, <STORE_PASSWORD>).
G4. No modifications to master app code without a feature branch + review.
G5. Every work item: branch -> implement -> build/test -> report; do not merge.
G6. If a step needs a secret or a master/tag change: stop and ask the human.
G7. Remote-debugging / browser automation stays loopback-only (127.0.0.1).
G8. Do not log out of, or rewrite, the user's real browser profile.

--------------------------------------------------------------------------------
PENDING ITEMS (feature-branch work — not started / not merged)
--------------------------------------------------------------------------------
[ ] MEETING-PREP-EDIT-DELETE-POLISH
    Branch: feature/meeting-prep-polish
    Scope: Meeting Prep talking-point edit + delete UX polish (inline edit,
           delete confirm, empty states, keyboard/Enter behavior).
    Verify: :app:testDebugUnitTest :app:assembleDebug; device install if connected.
    Notes: builds on the discussion-category feature already merged to master.

[ ] PROD-RELEASE-KEYSTORE-WIRING-CHECKLIST
    Branch: feature/release-keystore
    Scope: Release signing wiring checklist (keystore path/alias placeholder
           wiring via env, not hardcoded secrets; R8/minify; provenance).
    Verify: assembleRelease (or dry-run) + confirm no secrets committed.
    Notes: KEYSTORE/PASSWORDS are secrets — reference only, never store here.

[ ] (add more feature-branch items here as they are agreed; each = one item)

--------------------------------------------------------------------------------
WORKFLOW (per item)
--------------------------------------------------------------------------------
1. Create/switch to a feature branch (never commit to master directly).
2. Implement the scoped change; keep it minimal and reviewable.
3. Run unit tests + assembleDebug (and relevant release checks) with JAVA_HOME
   set to the project JDK; stream to /tmp/agent-live.log.
4. Update STATUS.txt and this queue (mark item status).
5. Report: branch, commit, test counts, APK SHA-256, any blockers.
6. STOP. Await explicit human approval before any merge/tag action.

--------------------------------------------------------------------------------
MONITORING
--------------------------------------------------------------------------------
- Live log:        tail -f /tmp/agent-live.log
- Queue status:    cat project-management/AUTO_QUEUE.md
- Run status:      cat STATUS.txt
- Handoff notes:   cat HANDOFF.md   (ignored by git; local only)