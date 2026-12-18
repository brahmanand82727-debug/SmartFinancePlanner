# Architecture Decision Records (ADRs)
# Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Version:** 1.0
**Date:** 2026-12-17
**Status:** Phase 2 - Architecture & Data Model Design

---

## ADR Index

| ID | Title | Status | Date |
|----|-------|--------|------|
| ADR-001 | Overall Architecture: MVVM + Clean Architecture with Modular Packages | Accepted | 2026-12-17 |
| ADR-002 | Database: Room (SQLite) with Single Database Instance | Accepted | 2026-12-17 |
| ADR-003 | Planner Engine: Pure Kotlin Module (No Android Dependencies) | Accepted | 2026-12-17 |
| ADR-004 | Dependency Injection: Hilt | Accepted | 2026-12-17 |
| ADR-005 | Navigation: Navigation Compose with Type-Safe Routes | Accepted | 2026-12-17 |
| ADR-006 | Async & Reactive: Coroutines + Flow | Accepted | 2026-12-17 |
| ADR-007 | UI Framework: Jetpack Compose + Material3 | Accepted | 2026-12-17 |
| ADR-008 | Serialization: Kotlinx Serialization (JSON) + Custom CSV | Accepted | 2026-12-17 |
| ADR-009 | Security: Zero Network Permissions, Encrypted Export, Local-Only | Accepted | 2026-12-17 |
| ADR-010 | Modularity: Feature Packages + Shared Core for Future Modules | Accepted | 2026-12-17 |

---

## ADR-001: Overall Architecture

### Context
Need a maintainable, testable architecture for an Android finance app with complex business logic (bounded knapsack optimizer) that must be isolated from Android framework for unit testing.

### Decision
**MVVM + Clean Architecture with package-by-feature modularity.**

```
com.smartfinance.planner/
├── core/                    # Shared: constants, extensions, utils, Result<T>
├── data/
│   ├── local/               # Room: Database, DAOs, Entities, Migrations, TypeConverters
│   ├── repository/          # Repository implementations (BalanceRepository, RequirementRepository, etc.)
│   └── model/               # Data-layer models (Entity <-> Domain mappers)
├── domain/
│   ├── planner/             # Pure Kotlin: KnapsackEngine, PlanGenerator, Strategy, PlanResult
│   ├── balance/             # Balance logic, Transaction logic, UseCases
│   ├── requirements/        # Requirement logic, UseCases
│   └── common/              # Domain models, repository interfaces (ports)
├── presentation/
│   ├── dashboard/
│   ├── requirements/
│   ├── planner/
│   ├── history/
│   ├── settings/
│   ├── onboarding/
│   └── common/              # Theme, shared UI components, Navigation graph
├── di/                      # Hilt modules: DatabaseModule, RepositoryModule, DomainModule, PlannerModule
└── MainApplication.kt       # Hilt entry point
```

### Key Principles
- **Dependency Rule:** Inner layers don't know outer layers. Domain has zero Android deps. Data implements Domain interfaces. Presentation depends on Domain (UseCases) and Data (for DI).
- **Single Responsibility:** Each package has one reason to change.
- **Testability:** Domain (especially planner) testable on JVM without Robolectric/Emulator.

### Consequences
- More packages/boilerplate initially
- Clear separation enables parallel work (planner engine vs UI)
- Future modules (meeting-reminders, person-notes) add packages under `domain/` and `presentation/` without touching finance core

---

## ADR-002: Database - Room

### Context
Need local persistence for: Balance, Transactions, Requirements, PlanResults. Must support migrations, type safety, and reactive queries.

### Decision
**Room with single `AppDatabase` instance, DAOs per entity, Flow-based queries.**

### Schema (from PRD §6)
| Entity | Table | Key Fields | Indices |
|--------|-------|------------|---------|
| Balance | `balance` | `id` (PK, singleton=1), `currentAmount`, `lastUpdated`, `useTransactionLedger` | — |
| Transaction | `transactions` | `id` (auto), `type`, `amount`, `category`, `description`, `date`, `linkedRequirementId`, `createdAt` | `date`, `category`, `linkedRequirementId` |
| Requirement | `requirements` | `id` (auto), `name`, `expectedPrice`, `quantity` (RQ), `purchasedUnits`, `category`, `priority`, `needWant`, `desiredDate`, `notes`, `status`, `createdAt`, `updatedAt` | `category`, `priority`, `status`, `needWant` |
| PlanResult | `plan_results` | `id` (auto), `planType`, `inputBalance`, `selectedItemIds` (JSON), `totalCost`, `remainingBalance`, `explanation`, `createdAt` | `createdAt` |

### TypeConverters
- `Instant` / `Long` (Unix timestamp) ↔ `DateTime` (if using ThreeTenABP)
- `Priority`, `NeedWant`, `RequirementStatus`, `TransactionType`, `PlanType` → `String`
- `List<Long>` (selected item IDs) ↔ JSON String (via Kotlinx Serialization)

### Migration Strategy
- Start at version 1 with full schema above
- Future migrations: `MIGRATION_1_2`, etc. in `DatabaseMigrations.kt`
- Test migrations with `room-testing` artifact

### Consequences
- Single DB instance simplifies transactions across entities
- Flow queries enable reactive UI
- TypeConverters keep entities clean

---

## ADR-003: Planner Engine - Pure Kotlin Module

### Context
The bounded knapsack optimizer is the core differentiator. Must be:
- Deterministic & testable without Android
- Fast (<500ms for 100 items, ₹10k budget)
- Reusable (future: desktop, server, other platforms)

### Decision
**Separate `planner` package under `domain/` with ZERO Android dependencies.**

```kotlin
// domain/planner/model/PlanInput.kt
data class PlanInput(
    val usableBalance: Long,           // in rupees (paise/100)
    val items: List<PlanItem>,
    val strategy: PlanStrategy
)

data class PlanItem(
    val id: Long,                      // Requirement.id
    val name: String,
    val unitPrice: Int,                // rupees (₹1 = 1)
    val requiredQuantity: Int,         // RQ
    val purchasedUnits: Int,           // already bought
    val priority: Priority,
    val needWant: NeedWant
)

enum class PlanStrategy { PRIORITY_FIRST, MAX_ITEMS, BALANCED }

// domain/planner/model/PlanOutput.kt
data class PlanOutput(
    val strategy: PlanStrategy,
    val selectedItems: List<SelectedItem>,  // id, plannedQuantity
    val totalCost: Int,                     // rupees
    val remainingBalance: Int,
    val explanation: String,
    val perItemReasons: Map<Long, String>
)

data class SelectedItem(
    val requirementId: Long,
    val plannedQuantity: Int,         // PQ
    val unitPrice: Int,
    val priority: Priority,
    val needWant: NeedWant
)

// domain/planner/KnapsackEngine.kt (interface)
interface KnapsackEngine {
    fun solve(input: PlanInput): PlanOutput
}

// domain/planner/BoundedKnapsackEngine.kt (implementation)
class BoundedKnapsackEngine : KnapsackEngine { ... }
```

### Value Calculation (Integer, Scaled ×10)
```kotlin
// Priority weights ×10 for integer arithmetic
val PRIORITY_WEIGHTS = mapOf(
    Priority.CRITICAL to 1000,
    Priority.HIGH to 500,
    Priority.MEDIUM to 200,
    Priority.LOW to 100
)
val NEED_MULTIPLIER = mapOf(NeedWant.NEED to 15, NeedWant.WANT to 10) // ×10

// Balanced affordability: min(1500, 1500000 / unitPrice)  // ×10 scaled
fun affordabilityScore(unitPrice: Int): Int = min(1500, 1_500_000 / unitPrice)

// Value per unit (×10 scaled)
fun valuePerUnit(item: PlanItem, strategy: PlanStrategy): Int = when (strategy) {
    PlanStrategy.PRIORITY_FIRST -> PRIORITY_WEIGHTS[item.priority]!! * NEED_MULTIPLIER[item.needWant]!!
    PlanStrategy.MAX_ITEMS -> 10  // constant → DP packs max count
    PlanStrategy.BALANCED -> {
        val importance = PRIORITY_WEIGHTS[item.priority]!! * NEED_MULTIPLIER[item.needWant]!!
        val affordability = affordabilityScore(item.unitPrice)
        importance + affordability  // W_p=1.0, W_v=1.0 defaults
    }
}
```

### Testing
- Pure JVM unit tests (JUnit 5) in `domain/planner/test/`
- Test cases: UT-001 to UT-017 from PRD §11.1
- Property-based testing for tie-breaking determinism

### Consequences
- Cannot directly access Android APIs (Context, Resources) — fine, engine is pure logic
- Requires domain models (PlanInput/PlanOutput) separate from Room entities
- Mapping in Repository/UseCase layer

---

## ADR-004: Dependency Injection - Hilt

### Context
Need compile-time safe DI for: Database, DAOs, Repositories, UseCases, PlannerEngine, ViewModels.

### Decision
**Hilt (Dagger-based) with modules per layer.**

```kotlin
// di/DatabaseModule.kt
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "smartfinance.db")
            .addMigrations(*DatabaseMigrations.ALL)
            .build()

    @Provides
    fun provideBalanceDao(db: AppDatabase): BalanceDao = db.balanceDao()
    // ... other DAOs
}

// di/RepositoryModule.kt
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideBalanceRepository(dao: BalanceDao, txDao: TransactionDao): BalanceRepository =
        BalanceRepositoryImpl(dao, txDao)
    // ... other repositories
}

// di/DomainModule.kt
@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides
    @Singleton
    fun provideKnapsackEngine(): KnapsackEngine = BoundedKnapsackEngine()
    
    @Provides
    @Singleton
    fun provideGeneratePlanUseCase(
        engine: KnapsackEngine,
        reqRepo: RequirementRepository,
        balRepo: BalanceRepository
    ): GeneratePlanUseCase = GeneratePlanUseCaseImpl(engine, reqRepo, balRepo)
    // ... other UseCases
}

// di/ViewModelModule.kt
@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {
    @Provides
    @ViewModelScoped
    fun providePlannerViewModel(
        generatePlan: GeneratePlanUseCase,
        confirmPurchase: ConfirmPurchaseUseCase
    ): PlannerViewModel = PlannerViewModel(generatePlan, confirmPurchase)
}
```

### Consequences
- Compile-time validation of dependency graph
- Easy to swap implementations (e.g., test doubles)
- ViewModel scoping handled automatically

---

## ADR-005: Navigation - Navigation Compose

### Context
10 screens with type-safe arguments (requirement IDs, plan types). Need bottom navigation + nested graphs.

### Decision
**Navigation Compose with sealed route classes.**

```kotlin
// presentation/common/navigation/AppRoutes.kt
@Serializable sealed interface AppRoute {
    @Serializable data object Dashboard : AppRoute
    @Serializable data object Requirements : AppRoute
    @Serializable data class RequirementDetail(val requirementId: Long, val isEdit: Boolean = false) : AppRoute
    @Serializable data object PlannerInputs : AppRoute
    @Serializable data class PlanResults(val planType: PlanType? = null) : AppRoute
    @Serializable data class PurchaseConfirmation(val planType: PlanType) : AppRoute
    @Serializable data object History : AppRoute
    @Serializable data object Settings : AppRoute
    @Serializable data object Onboarding : AppRoute
}

// NavHost setup with bottom bar destinations + nested graphs
```

### Consequences
- Type-safe navigation (no stringly-typed routes)
- Deep link ready
- Bottom bar state preserved

---

## ADR-006: Async & Reactive - Coroutines + Flow

### Context
Database queries, planner computation, UI state all need async handling with lifecycle awareness.

### Decision
- **Room DAOs:** Return `Flow<List<T>>` for reactive queries
- **UseCases:** Suspend functions for one-shot operations (generate plan, confirm purchase)
- **ViewModels:** `stateIn` / `combine` for UI state; `viewModelScope` for launches
- **Planner Engine:** Runs on `Dispatchers.Default` (CPU-bound), wrapped in `withContext`

```kotlin
// Example ViewModel
@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val generatePlan: GeneratePlanUseCase,
    private val confirmPurchase: ConfirmPurchaseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlannerUiState.Loading)
    val uiState: StateFlow<PlannerUiState> = _uiState

    fun generate(overrideBalance: Long? = null) {
        viewModelScope.launch {
            _uiState.value = PlannerUiState.Loading
            val result = generatePlan.execute(overrideBalance)
            _uiState.value = PlannerUiState.Success(result)
        }
    }
}
```

### Consequences
- Structured concurrency via ViewModel scopes
- Flow integrates with Compose `collectAsStateWithLifecycle()`
- No manual lifecycle handling

---

## ADR-007: UI Framework - Jetpack Compose + Material3

### Context
Modern, declarative UI with Material3 theming, accessibility, and performance.

### Decision
**Compose with Material3, custom theme, and shared component library.**

```kotlin
// presentation/common/theme/Theme.kt
@Composable
fun SmartFinanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = TypographyDefaults.material3Typography
    MaterialTheme(colorScheme, typography, content)
}

// Shared components: PrimaryButton, InputField, Chip, Card, EmptyState, ErrorBanner, etc.
```

### Accessibility
- `contentDescription` on all interactive elements
- `semantics` for custom components
- Minimum touch target 48dp
- Text scaling support (sp units)
- Color contrast ratios ≥4.5:1

### Consequences
- Single UI codebase (no XML layouts)
- Recomposition optimization via `stable` / `immutable` annotations
- Material3 components handle dark theme (post-MVP toggle via `darkTheme` param)

---

## ADR-008: Serialization - Kotlinx Serialization (JSON) + Custom CSV

### Context
Export/import for backup/restore. JSON for full fidelity; CSV for spreadsheet compatibility.

### Decision
**Kotlinx Serialization for JSON (no reflection, fast). Custom CSV writer/reader for transactions & requirements.**

```kotlin
// data/model/ExportModels.kt
@Serializable data class FullBackup(
    val version: Int = 1,
    val exportedAt: Long,
    val balance: BalanceExport,
    val transactions: List<TransactionExport>,
    val requirements: List<RequirementExport>,
    val planResults: List<PlanResultExport>
)

// CSV: Simple column mapping, RFC 4180 compliant
// Used only for transactions & requirements (tabular)
```

### Consequences
- JSON: Round-trip safe, includes all entities
- CSV: Human-readable, Excel-compatible
- No external dependencies beyond `kotlinx-serialization-json`

---

## ADR-009: Security & Privacy

### Context
Financial data, user privacy, offline-first requirement.

### Decision
**Zero network permissions. Local-only storage. Encrypted export optional.**

| Measure | Implementation |
|---------|----------------|
| **No Network** | `android.permission.INTERNET` NOT in manifest |
| **Local DB** | Room (SQLite) — files in app-private directory |
| **Encrypted Export** | AES-256-GCM via `javax.crypto`; password-derived key (PBKDF2, 100k iterations); user enters password at export/import |
| **No Analytics** | No Firebase, Play Services, or third-party trackers |
| **No Crash Reporting** | Unless user explicitly opts in (post-MVP) |
| **Data Deletion** | `Delete All Data` → drops Room tables + clears SharedPreferences |
| **Backup Location** | User chooses via `ACTION_CREATE_DOCUMENT` (Storage Access Framework) — app never requests broad storage permission |

### Consequences
- Cannot auto-backup to cloud (by design)
- Export/import requires user interaction (SAF picker)
- AES encryption adds ~200ms overhead on export

---

## ADR-010: Modularity for Future Modules

### Context
Architecture must support: meeting-reminders, person-notes, cloud-sync, multi-currency without MVP disruption.

### Decision
**Feature packages under `domain/` and `presentation/`; shared `core/`; database extensible via new entities/DAOs.**

```
domain/
├── planner/           # Finance MVP (locked)
├── balance/           # Finance MVP (locked)
├── requirements/      # Finance MVP (locked)
├── meetings/          # Future: MeetingReminder, ReminderRepository, UseCases
├── persons/           # Future: Person, Note, PersonRepository
├── sync/              # Future: SyncEngine, CloudRepository
└── currency/          # Future: ExchangeRate, CurrencyRepository

presentation/
├── planner/           # MVP
├── meetings/          # Future screens
├── persons/           # Future screens
└── common/            # Shared: theme, nav, components (stable API)

data/local/
├── AppDatabase.kt     # Add new entities to @Database(entities = [...])
├── dao/               # New DAOs per module
└── migrations/        # Versioned migrations
```

**Extension Rules:**
1. New modules add packages — never modify finance MVP packages
2. New entities added to `AppDatabase.entities` array
3. New DAOs provided in `DatabaseModule`
4. New repositories implement Domain interfaces
5. New UseCases in respective `domain/<module>/`
6. Navigation graph extended via `AppRoute` sealed interface

### Consequences
- MVP packages remain stable
- New features isolated
- Shared `core/` provides: `Result<T>`, `Resource<T>`, extensions, constants

---

## Technical Decisions Summary

| Area | Decision | Trade-off |
|------|----------|-----------|
| Architecture | MVVM + Clean (package-by-feature) | More initial structure |
| Database | Room + Flow | SQLite limitations (no full-text search without FTS) |
| Planner | Pure Kotlin, integer DP | Budget ceiling ₹50k for performance |
| DI | Hilt | Compile-time annotation processing |
| Navigation | Navigation Compose + sealed routes | Learning curve if new to Compose nav |
| Async | Coroutines + Flow | Structured concurrency required |
| UI | Compose + Material3 | No XML fallback |
| Serialization | Kotlinx JSON + custom CSV | CSV writer maintenance |
| Security | Zero network, AES export | No auto-sync |
| Modularity | Feature packages + shared core | Discipline required to not couple |

---

## Next Steps (Phase 2 Deliverables)

1. **Database Implementation** — Entities, DAOs, TypeConverters, Database, Migrations
2. **Repository Layer** — Interfaces (Domain) + Implementations (Data)
3. **Domain Models & UseCases** — Balance, Requirement, Planner UseCases
4. **Planner Engine** — Pure Kotlin `BoundedKnapsackEngine` + unit tests (UT-001 to UT-017)
5. **DI Modules** — Hilt setup
6. **Navigation Graph** — Route definitions + NavHost
7. **Theme & Shared Components** — Material3 theme, common composables

**All deliverables documented for review before Phase 3 implementation begins.**