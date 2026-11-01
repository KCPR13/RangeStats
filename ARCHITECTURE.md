# ARCHITECTURE.md — MVVM, Navigation, DI reference

Use when: adding screens, setting up navigation routes, registering Koin modules,
or verifying architectural correctness.

---

## MVVM + Unidirectional Data Flow

Each screen = 5 files in `ui/<screen>/`: `*UiModel`, `*Action`, `*ViewModel`, `*Screen`,
`*Navigation`. See the `viewmodel` skill (UiModel/Action/ViewModel) and `screen` skill
(Screen/Navigation) for full templates.

- ViewModels mutate state with `_uiModel.update { it.copy(…) }`
- Screens are stateless composables — no ViewModel reference
- ViewModel resolved in `*Navigation.kt` via `koinViewModel<>()`
- Business logic in `domain/usecase/` as `operator fun invoke()` classes
- ViewModels call use cases only — never repositories directly (a stateless `Converter`, see
  below, is the one other thing a ViewModel may depend on)

## Error Logging in ViewModels

A UseCase that can fail returns `Result<T>` (see the `usecase` skill). In the ViewModel, unwrap
it with `.fold()` and log the failure in `onFailure` via the injected `Logger`
(`core:logging`, see the `screen`/`viewmodel` skills for DI wiring):

```kotlin
class ExampleViewModel(
    private val doSomethingUseCase: DoSomethingUseCase,
    private val logger: Logger,
) : ViewModel() {
    private fun loadSomething() {
        viewModelScope.launch {
            val result = doSomethingUseCase()
            _uiModel.update {
                result.fold(
                    onSuccess = { value -> it.copy(/* ... */) },
                    onFailure = { throwable ->
                        logger.e(TAG, "loadSomething", throwable)
                        it.copy(/* error state */)
                    },
                )
            }
        }
    }

    private companion object {
        const val TAG = "ExampleViewModel"
    }
}
```

- `tag` = the class name, as a `TAG` constant in a `private companion object`.
- `message` = the name of the method where the failure occurred — nothing else, no manual
  duplication of `TAG` in the string.
- If the `.fold()` call sits directly in `init { }` (no enclosing method), extract it into a
  named private method first so the log has a real method name to cite — never log `"init"`.
- This only applies to UseCases returning `Result<T>`. For `Flow<T>`, see below.

A UseCase returning `Flow<T>` is consumed as an `onEach` / `catch` / `collect` chain, in this order:

```kotlin
private fun fetchWeapons() {
    viewModelScope.launch {
        getWeaponsUseCase()
            .onEach { weapons ->
                _uiModel.update { it.copy(/* ... */) }
            }.catch { throwable ->
                logger.e(TAG, "fetchWeapons", throwable)
            }.collect()
    }
}
```

- Success logic goes in `onEach { }`. `collect()` is always bare, with no lambda, and needs an
  explicit `import kotlinx.coroutines.flow.collect`.
- Every `catch { }` logs with `logger.e(TAG, "methodName", throwable)`, using the same `tag` and
  `message` rules as above.
- Don't use `.first()` / `.firstOrNull()` for a top-level call, even if the Flow emits only once.
- With no success logic, skip `onEach` and use `.catch { }.collect()`: an empty `onEach { }` trips
  Detekt's `EmptyFunctionBlock`.
- A UseCase called inside a success handler uses `.first()` / `.firstOrNull()`, not a second chain.

## Navigation

Routes defined in `core:navigation` as `sealed class AppRoutes`. Never use `const val ROUTE`
in feature modules.

```kotlin
sealed class AppRoutes(val route: String) {
    data object Dashboard  : AppRoutes("dashboard")
    data object NewSession : AppRoutes("new_session")
    // ...
    data class SessionDetail(val sessionId: String) : AppRoutes("session_detail/{sessionId}") {
        fun createRoute() = "session_detail/$sessionId"
        companion object { const val ARG = "sessionId" }
    }
}
```

## Dependency Injection (Koin)

Each feature exposes one `val <name>Module = module { … }` in `di/`. `composeApp` collects
all modules in `startKoin {}`.

- Repos: `single<Interface> { Impl(get(), get()) }`
- UseCases: `factory { XxxUseCase(get(), get(ioDispatcherQualifier)) }` — always `factory`, never
  `single` (see the `usecase` skill)
- Converters: `single { XxxConverter() }` — see "Converters" below
- ViewModels: `viewModelOf(::XxxViewModel)`

## Converters

A pure, stateless, synchronous transformation with no Repository dependency and nothing that can
fail or run async (e.g. `UnitConverter`, `core/domain/.../converter/UnitConverter.kt`) is not a
UseCase — it doesn't wrap a Repository call and doesn't validate/throw, so forcing it into
`operator fun invoke(...): Flow<T>` buys nothing. Converters live in `domain/converter/`
(feature-local or `core:domain` if shared), expose named methods instead of a single `operator
fun invoke`, and register in Koin as `single` (not `factory` — there's no per-call-site state to
freshen). ViewModels may depend on a Converter directly, the same as a UseCase — see
`SettingsViewModel` (`unitConverter: UnitConverter`).

## Naming Conventions

A constructor/class property whose type is a single-purpose collaborator (`UseCase`,
`Repository`, `DataSource`, `Dao`, or similar) must be named the camelCase of its full type
name — never a generic word (`repo`, `repository`, `dataSource`, `dao`, `manager`) and never
just the verb phrase with the type suffix dropped.

```kotlin
// Correct
private val startSessionUseCase: StartSessionUseCase
private val sessionRepository: SessionRepository
private val weaponDataSource: WeaponDataSource

// Wrong
private val startSession: StartSessionUseCase
private val repository: SessionRepository
private val dataSource: WeaponDataSource
```

This keeps call sites unambiguous when a class depends on more than one use case or
repository. Applies to ViewModels (UseCase deps), UseCase implementations (Repository deps),
and Repository implementations (DataSource deps).

## Layer Separation

See CLAUDE.md → "Package Structure Inside a Feature Module" for the layer diagram and rules.

Enforced by `code-reviewer`, excluding test source sets. DI modules may import `data/`.