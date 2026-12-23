# SmartFinancePlanner

Offline-first personal finance planner for Android — track expenses, run a Khatabook
(lightweight ledger) for who-owes-whom, plan purchases with a knapsack optimiser,
and prep for meetings — all with **no internet permission and no network calls**.

Built with **Kotlin + Jetpack Compose (Material 3) + Room + Hilt**, targeting a
clean, private, local-only experience.

> Status: active development. Expense Tracker, Khatabook Ledger, Meeting Prep and
> the Planner (Knapsack) are implemented. See [Features](#features) and
> [Releases](#install-from-github-releases) for the current build.

---

## Features

- **Dashboard** — balance snapshot, quick actions, an **Expenses Summary Card**
  (This Week / This Month / This Year totals) with *View All* and *+ Add Expense*,
  a Khatabook/Ledger card, and Top Priorities (when requirements exist).
  Quick actions: 🧮 Plan Purchases, 🙋 Meeting Prep, − Add Expense, 📒 Khatabook / Ledger.
- **Expense Tracker** — add / edit / delete expenses with amount, category and note;
  filter by category and period; live **weekly, monthly and yearly totals** that
  recalculate on every add/edit/delete. Backed by unit + instrumentation tests.
- **Khatabook / Ledger** — lightweight who-owes-whom ledger (entries, balances).
- **Meeting Prep** — a prep screen for meetings/reminders.
- **Planner (Knapsack)** — plan purchases with a knapsack optimiser
  (`KnapsackEngine`) to choose the best set of purchases within a budget.
- **Requirements / Top Priorities** — list requirements surfaced on the Dashboard.
- **History** — transaction/entry history.
- **Settings** — app settings.
- **Backup** — data backup/restore support.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin (2.0.20) |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM, unidirectional data flow, Hilt dependency injection (2.52) |
| Local DB | Room (2.6.1) with KSP code generation |
| Build | Android Gradle Plugin 8.5.2, Gradle 8.x, Kotlin KSP |
| Serialization | Kotlin Serialization |
| Compile/Target SDK | 35 (min 24) |
| JDK | 21 (Temurin) to build |

## Project structure (high level)

```
app/src/main/java/com/smartfinance/planner/
├── presentation/     # Compose screens + ViewModels (dashboard, expense, khatabook, ...)
├── domain/           # models, repositories, use cases (planner/KnapsackEngine, etc.)
└── data/             # Room entities/dao/db, repository implementations, DI
```

Navigation routes (see `AppRoute`): `Dashboard`, `Requirements`, `PlannerInputs`,
`History`, `Settings`, `MeetingPrep`, `Khatabook`, `Expenses`.

## Build from source

Requires **JDK 21**, Android SDK (compile/target SDK 35), and Android Studio or
the Android command-line tools.

```bash
# Clone
git clone https://github.com/brahmanand82727-debug/SmartFinancePlanner.git
cd SmartFinancePlanner

# (Optional) local SDK path — if not using an SDK manager default
echo "sdk.dir=/path/to/Android/sdk" > local.properties   # keep local.properties gitignored

# Unit tests + debug APK
./gradlew :app:testDebugUnitTest :app:assembleDebug

# Output
#   app/build/outputs/apk/debug/app-debug.apk
```

Run tests only:

```bash
./gradlew :app:testDebugUnitTest
```

Install on a connected device/emulator:

```bash
./gradlew :app:installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Install from GitHub Releases

Official builds are published as **draft/release artifacts** with an **APK** and an
**`apk-sha256.txt`** checksum file.

1. Open the **Releases** page:
   https://github.com/brahmanand82727-debug/SmartFinancePlanner/releases
2. Download the latest `app-debug.apk` (and `apk-sha256.txt`) for the version you want.
3. Verify the checksum before installing (see below).
4. Install (enable "install unknown apps" for your browser/file manager if needed):

```bash
adb install -r app-debug.apk
```

Or open the APK on the device and install it.

### Verify SHA-256

The release includes `apk-sha256.txt` containing the expected SHA-256 of the APK.

Linux / macOS:

```bash
sha256sum app-debug.apk        # Linux
shasum -a 256 app-debug.apk    # macOS
```

Compare the printed hash with the value in `apk-sha256.txt` (or the release notes).
They must match **exactly** before you install.

Windows (PowerShell):

```powershell
Get-FileHash app-debug.apk -Algorithm SHA256
```

If the hashes do not match, do **not** install — re-download or check the release.

> Note: debug builds are signed with the debug key and are intended for
> testing/development. For production use, a release build with your own signing
> key is recommended.

## Privacy / offline-first

- The app declares **no internet / network permissions** and makes **no network
  calls** — all data stays on-device.
- Financial data is stored locally in a **Room** SQLite database.
- No accounts, no analytics, no ad/telemetry services.
- Optional backup/restore works locally (export/import on device).

## Screenshots

_Stub — screenshots to be added here once captured._

| Screen | Preview |
|---|---|
| Dashboard | _(pending)_ |
| Expenses (add/list) | _(pending)_ |
| Khatabook / Ledger | _(pending)_ |
| Meeting Prep | _(pending)_ |

## GitHub Actions / CI

A minimal workflow (`.github/workflows/android-ci.yml`) runs `:app:testDebugUnitTest`
and `:app:assembleDebug`, uploads the debug APK + SHA-256 as an artifact, and can
create a **draft** release on `v*` tags using the automatic `GITHUB_TOKEN`
(no hardcoded secrets). Manual runs via *Actions → Android CI / Releases →
Run workflow*.

## License

_TBD — add a license (e.g. MIT) and the corresponding `LICENSE` file before the
first public release._

## Changelog

See [GitHub Releases](https://github.com/brahmanand82727-debug/SmartFinancePlanner/releases)
for structured release notes (`What's New`, `Fixes`, `APK`, `SHA-256`).
