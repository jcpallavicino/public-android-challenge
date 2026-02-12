# Architecture Deep Dive - Interview Preparation Guide

## 🎯 Core Architecture Decisions

### 1. Clean Architecture Without Use Cases

**Decision**: Implement Clean Architecture but skip the Use Case layer, having ViewModels call Repositories directly.

**Why This Works**:
- **Simplicity**: For a CRUD app, Use Cases would be thin wrappers around Repository calls
- **YAGNI Principle**: Don't add layers until you need them
- **Maintainability**: Less code = less bugs, easier to understand
- **Still Testable**: ViewModels remain unit testable with mocked Repositories

**When to Add Use Cases**:
- Complex business logic spanning multiple repositories
- Need to compose multiple operations into reusable workflows
- Business rules that don't fit cleanly in Repository or ViewModel

**Interview Defense**:
> "I chose to omit Use Cases for this exercise because they would add boilerplate without value. Each task operation maps 1:1 to a repository method. However, I structured the code so Use Cases could be added later if business logic complexity increases - the domain layer is already separated, and adding a `usecases` package would be straightforward."

---

### 2. MVI (Model-View-Intent) Pattern

**Decision**: Use MVI with StateFlow instead of MVVM with LiveData.

**Components**:
```kotlin
// Single source of truth for UI state
data class TasksUiState(
    val tasks: List<Task>,
    val isLoading: Boolean,
    val error: String?,
    // ... all UI state in one place
)

// All possible user actions
sealed class TasksUiEvent {
    object ShowAddDialog : TasksUiEvent()
    data class DeleteTask(val taskId: String) : TasksUiEvent()
    // ... every possible action
}

// Single event handler
fun onEvent(event: TasksUiEvent) {
    when(event) { /* handle each event */ }
}
```

**Benefits**:
- **Unidirectional Data Flow**: User → Event → State → UI
- **Single Source of Truth**: One state object, no scattered LiveData
- **Predictable**: Easy to reason about what state the UI is in
- **Testable**: Input events, verify state changes
- **Time Travel Debugging**: Can replay state changes

**Interview Defense**:
> "I chose MVI because it provides better state management than traditional MVVM. With MVVM, you often end up with multiple LiveData objects (loading, error, data) which can get out of sync. MVI's single state object eliminates impossible states and makes the UI completely predictable. For example, you can't be both loading and showing an error - the state makes it explicit what's happening."

---

### 3. Repository Pattern as Single Source of Truth

**Decision**: Repository manages both local (Room) and simulated network data.

**Flow**:
```
ViewModel → Repository → [NetworkSimulator + Room] → Flow<List<Task>>
```

**Key Points**:
- Repository exposes `Flow<List<Task>>` for reactive updates
- Room database is the source of truth
- Network simulation only for adding tasks (per requirements)
- Offline-first approach

**Interview Defense**:
> "The Repository pattern abstracts data sources from the ViewModel. Currently it uses Room + NetworkSimulator, but I could easily swap NetworkSimulator for a real Retrofit service without changing any presentation code. The Flow-based API ensures the UI always has the latest data - when a task is added, Room emits a new list and the UI updates automatically."

---

### 4. Modular Architecture

**Structure**:
```
app/                    # Thin orchestration layer
feature/tasks/          # Complete vertical slice
  ├── data/            # Implementation details
  ├── domain/          # Business models & contracts
  └── presentation/    # UI layer
core/
  ├── common/          # Shared utilities
  ├── network/         # Network simulation
  └── ui/              # Shared UI components
```

**Benefits**:
- **Scalability**: New features are isolated modules
- **Team Scalability**: Different teams can own different features
- **Build Performance**: Gradle builds modules in parallel
- **Clear Boundaries**: Dependencies flow inward (domain has no deps)
- **Reusability**: Core modules can be shared

**Interview Defense**:
> "I chose feature-based modularization to simulate how this would scale. If we add a 'User Profile' feature later, it would be its own module with its own data/domain/presentation layers. Core modules contain truly shared code. This also enforces dependency rules at compile time - the domain module can't accidentally depend on Android framework code."

---

### 5. StateFlow over LiveData

**Decision**: Use StateFlow for state management.

**Comparison**:
| Feature | StateFlow | LiveData |
|---------|-----------|----------|
| Lifecycle aware | ❌ (use collectAsStateWithLifecycle) | ✅ |
| Requires initial value | ✅ | ❌ |
| Thread-safe | ✅ | ✅ |
| Kotlin-first | ✅ | ❌ (Java heritage) |
| Operators | ✅ (Flow operators) | ❌ (limited) |
| Testing | ✅ (Turbine library) | ⚠️ (requires InstantTaskExecutorRule) |

**Interview Defense**:
> "I used StateFlow because it's the modern Kotlin-first approach to reactive state. Unlike LiveData, StateFlow integrates seamlessly with Kotlin Coroutines and provides powerful operators like map, filter, combine. For testing, Turbine makes it trivial to verify state emissions. The collectAsStateWithLifecycle API in Compose handles lifecycle automatically."

---

### 6. Result Wrapper Pattern

**Decision**: Use a custom Result sealed class instead of throwing exceptions.

```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
```

**Benefits**:
- **Type Safety**: Compiler enforces handling all cases
- **Explicit**: No hidden control flow via exceptions
- **Composable**: Easy to transform with map/flatMap
- **Testable**: Mock different result types easily

**Interview Defense**:
> "The Result wrapper makes error handling explicit. Instead of try-catch blocks scattered everywhere, callers must handle Success/Error/Loading cases. This is inspired by Kotlin's Result type and functional programming. It also makes testing cleaner - I can return Result.Error in tests without needing to throw exceptions."

---

## 🧪 Testing Strategy

### What's Tested

1. **ViewModel Tests** (Most Important)
   - State initialization
   - Event handling logic
   - State updates for each event
   - Error scenarios
   - Repository interaction (mocked)

2. **Repository Tests**
   - CRUD operations
   - Data mapping (Entity ↔ Domain)
   - Network simulation integration
   - Error propagation

3. **NetworkSimulator Tests**
   - Delay ranges
   - Success rate distribution
   - Exception handling

### What's NOT Tested (And Why)

- **Composables**: UI tests are slow, brittle, and often test framework code
- **Mappers**: Simple data transformations, tested indirectly via Repository tests
- **Room DAOs**: Framework code, tested by Room itself
- **Hilt Modules**: Dependency injection setup, no business logic

**Interview Defense**:
> "I focused tests on business logic - the ViewModel and Repository. These are where bugs are most likely and where tests provide the most value. I used MockK for mocking and Turbine for testing Flows, which makes tests clean and readable. UI tests are expensive and fragile - for a production app I'd add them selectively for critical user flows."

---

## 🎨 UI/UX Decisions

### Material 3 Design System

**Why**:
- Modern, cohesive look
- Built-in theming support
- Accessibility features
- Dynamic color on Android 12+

### Compose Over XML

**Benefits**:
- Declarative UI = less boilerplate
- Type-safe (no findViewById)
- Live preview
- Reusable components
- Better integration with Kotlin

### State Hoisting Pattern

```kotlin
// Dumb component - no state
@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
)

// Smart component - owns state
@Composable
fun TasksScreen(viewModel: TasksViewModel)
```

**Interview Defense**:
> "I followed Compose best practices by hoisting state to the ViewModel. TaskItem is a pure function that renders UI based on inputs - this makes it testable, reusable, and easy to preview. All state management and business logic lives in the ViewModel, keeping components simple."

---

## 🔄 Data Flow

### Adding a Task (Happy Path)

```
User fills form
    ↓
onEvent(SubmitTask)
    ↓
ViewModel.submitTask()
    ↓
repository.addTask(title, desc)
    ↓
NetworkSimulator.simulateNetworkCall()
    ↓ (delay 0.5-2.5s)
    ↓ (75% success)
taskDao.insertTask(entity)
    ↓
Room emits new Flow
    ↓
Repository.getTasks() updates
    ↓
ViewModel updates uiState
    ↓
Compose recomposes UI
```

### Error Handling Flow

```
NetworkSimulator fails (25% chance)
    ↓
Returns Result.Error(exception)
    ↓
ViewModel catches error
    ↓
Updates uiState.error
    ↓
LaunchedEffect shows Snackbar
    ↓
User sees error message
    ↓
Dialog stays open for retry
```

---

## 🚀 Scalability Considerations

### How to Add a New Feature

1. Create new feature module: `feature:reminders`
2. Add data/domain/presentation structure
3. Implement following same patterns
4. Add module dependency in app/build.gradle.kts
5. Navigate to new screen from existing feature

### How to Add Real API

1. Add Retrofit to core:network
2. Create API interface
3. Replace NetworkSimulator with real network calls in Repository
4. Everything else stays the same (ViewModel, UI unchanged)

### How to Add Use Cases

1. Create `domain/usecase` package
2. Create UseCase classes (e.g., `AddTaskUseCase`)
3. Inject UseCase into ViewModel
4. ViewModel calls UseCase instead of Repository
5. Repository remains implementation detail

---

## 🎤 Common Interview Questions & Answers

### "Why didn't you use Use Cases?"

> "For this scope, Use Cases would be thin wrappers with no business logic. I applied YAGNI - don't add layers until you need them. However, the architecture is prepared for Use Cases - the domain layer is separated, and I could add a usecases package if complex workflows emerge. For example, if we needed to 'Duplicate task and notify assignees', that's a good Use Case."

### "How would you handle pagination?"

> "I'd add a Paging3 PagingSource in the data layer, update the Repository to return Flow<PagingData<Task>>, and use LazyPagingItems in the UI. The ViewModel would remain largely unchanged - it just exposes a different Flow type. The architecture supports this cleanly because the Repository abstracts the data source."

### "How do you handle configuration changes?"

> "StateFlow survives configuration changes because it's in the ViewModel, which survives rotation. Compose's collectAsStateWithLifecycle handles lifecycle correctly - it stops collecting when the app is backgrounded and resumes when foregrounded. No manual lifecycle handling needed."

### "What about testing the UI?"

> "For this exercise I focused on unit tests for business logic. In production, I'd add:
> - Screenshot tests for visual regression
> - UI tests for critical user flows using Compose Testing
> - Accessibility tests
> But unit tests provide the most bang for buck - they're fast, deterministic, and catch logic bugs."

### "How would you optimize performance?"

> "Current optimizations:
> - Room database indexed on primary key
> - Flow-based updates = only changed items recompose
> - Stable keys in LazyColumn for efficient recomposition
> - StateFlow conflates rapid updates
> 
> Future optimizations:
> - Add database indices on frequently queried fields
> - Implement pagination for large task lists
> - Use remember {} to cache expensive calculations
> - Profile with Android Profiler and optimize hot paths"

### "Why separate modules?"

> "Multi-module architecture provides:
> 1. **Build time**: Gradle caches unchanged modules
> 2. **Team scalability**: Teams can own features independently
> 3. **Code organization**: Forces good boundaries
> 4. **Reusability**: Core modules can be library modules
> 
> The cost is setup complexity, but for anything beyond a tiny app, it pays off."

---

## 💡 Things I'd Do Differently in Production

1. **Error Tracking**: Add Sentry/Crashlytics for error monitoring
2. **Analytics**: Track user interactions for product insights
3. **Logging**: Timber for better debug logging
4. **ProGuard**: More aggressive rules for smaller APK
5. **CI/CD**: GitHub Actions for automated testing and deployment
6. **Screenshot Tests**: Paparazzi for visual regression testing
7. **Lint Rules**: Custom lint rules for architecture enforcement
8. **Code Coverage**: Jacoco for coverage reporting
9. **Accessibility**: Full TalkBack support and testing
10. **Offline Resilience**: Better sync strategies for poor connectivity

---

## 📚 Further Reading

- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [MVI Architecture](https://www.raywenderlich.com/817602-mvi-architecture-for-android-tutorial-getting-started)
- [Modularization](https://developer.android.com/topic/modularization)
- [StateFlow vs LiveData](https://medium.com/androiddevelopers/migrating-from-livedata-to-kotlins-flow-379292f419fb)
