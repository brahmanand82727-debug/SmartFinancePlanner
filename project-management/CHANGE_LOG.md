# Change Log - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-17
**Phase:** 0 - Initial Setup

---

## Change Log Template

| Change ID | Date | Requested By | Description | Scope Impact | Approval Status | Implementation Status | Related Docs |
|-----------|------|--------------|-------------|--------------|-----------------|----------------------|--------------|

---

## Changes

| Change ID | Date | Requested By | Description | Scope Impact | Approval Status | Implementation Status | Related Docs |
|-----------|------|--------------|-------------|--------------|-----------------|----------------------|--------------|
| CHG-001 | 2026-12-17 | User (via docs) | Initial project setup: folder structure, docs copy, project mgmt docs created | None (setup only) | ✅ Auto-approved (Phase 0) | 🟢 Done | PROJECT_STATUS.md, REQUIREMENTS_LOG.md, DECISION_LOG.md, TASK_BOARD.md, RISKS_AND_ISSUES.md |
| CHG-002 | 2026-12-17 | PM (derived) | Consolidated requirement IDs from R-001-R-012 (brief) + derived R-013-R-085 | Documentation only | ✅ Auto-approved | 🟢 Done | REQUIREMENTS_LOG.md |

---

## Pending Changes (Awaiting Phase 1 Decisions)

| Change ID | Description | Scope Impact | Requires Decision |
|-----------|-------------|--------------|-------------------|
| CHG-003 | Finance model: opening balance vs transaction ledger | Data model, UI, calculations | DEC-001 |
| CHG-004 | Scope: personal vs household vs business | Data model, permissions | DEC-002 |
| CHG-005 | Offline-only vs cloud sync | Architecture, auth, storage | DEC-003 |
| CHG-006 | Currency: INR only vs multi-currency | Formatting, storage, calc | DEC-004 |
| CHG-007 | Item quantity model: 0/1 vs bounded knapsack | Optimizer algorithm, UI | DEC-005 |
| CHG-008 | Default purchase strategy | Core UX, optimizer design | DEC-006 |
| CHG-009 | Reserve amount feature | Budget calc, UI | DEC-007 |
| CHG-010 | Need vs Want classification | Item model, filtering | DEC-008 |
| CHG-011 | Payment method tracking | Transaction model, reports | DEC-009 |
| CHG-012 | Refund transaction type | Balance calc, types | DEC-010 |
| CHG-013 | Login/account requirement | Architecture, onboarding | DEC-011 |
| CHG-014 | Meeting reminders scope | New module vs defer | DEC-012 |
| CHG-015 | Light/dark mode | Design system, testing | DEC-013 |
| CHG-016 | Export format | Reports implementation | DEC-014 |

---

## Change Control Process

1. **Request** - Any stakeholder identifies need
2. **Log** - PM adds to CHANGE_LOG.md with CHG-XXX ID
3. **Impact Analysis** - PM assesses scope, timeline, risk
4. **Decision** - User approves/rejects/modifies
5. **Implementation** - Assigned specialist executes
6. **Verification** - QA confirms; docs updated
7. **Close** - Status → Done, evidence linked

---

## Version History

| Version | Date | Phase | Description |
|---------|------|-------|-------------|
| 0.1.0 | 2026-12-17 | 0 | Initial project setup from provided documents |