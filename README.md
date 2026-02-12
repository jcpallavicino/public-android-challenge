# Todo App - Android Take-Home Exercise

A modern Android todo list application built with Clean Architecture, Jetpack Compose, and MVI pattern.

## 📋 Features

- **Task Management**
  - View all tasks in a clean, organized list
  - Add new tasks with title (max 50 chars) and description (max 200 chars)
  - Mark tasks as completed/uncompleted
  - Delete tasks with confirmation dialog
  
- **Network Simulation**
  - Random delay between 0.5-2.5 seconds when adding tasks
  - 75% success rate simulation
  - Graceful error handling with user feedback

- **User Experience**
  - Reactive UI updates with Flow
  - Loading states during network operations
  - Success/Error messages via Snackbar
  - Empty state placeholder
  - Material 3 design

## 🏗️ Architecture

This project follows **Clean Architecture** principles with clear separation of concerns:

```
app/                          # Main application module
├── TodoApplication          # Application class with Hilt
└── MainActivity            # Single activity with Compose

feature/tasks/               # Tasks feature module
├── data/                   # Data layer
│   ├── local/             # Room database
│   │   ├── TaskEntity     # Database entity
│   │   ├── TaskDao        # Data Access Object
│   │   └── TaskDatabase   # Room database
│   ├── repository/        # Repository implementation
│   │   └── TasksRepositoryImpl
│   └── mapper/            # Entity ↔ Domain mappers
│       └── TaskMapper
├── domain/                # Domain layer (Business logic)
│   ├── model/            # Domain models
│   │   └── Task
│   └── repository/       # Repository interfaces
│       └── TasksRepository
├── presentation/         # Presentation layer (UI)
│   ├── viewmodel/       # ViewModels
│   │   └── TasksViewModel
│   ├── state/           # MVI State & Events
│   │   ├── TasksUiState
│   │   └── TasksUiEvent
│   └── ui/              # Composables
│       ├── TasksScreen
│       ├── TaskItem
│       └── AddTaskDialog
└── di/                  # Dependency injection
    ├── DatabaseModule
    └── RepositoryModule

core/                    # Shared modules
├── common/             # Common utilities
│   ├── Result         # Result wrapper
│   └── Extensions     # String validation
├── network/           # Network simulation
│   └── NetworkSimulator
└── ui/                # Shared UI components
    ├── theme/        # Material 3 theme
    └── components/   # Reusable components
```

## 🎯 Technical Stack

### Architecture & Patterns
- **Clean Architecture** (Data → Domain → Presentation)
- **MVI Pattern** (Model-View-Intent) for state management
- **Repository Pattern** for data abstraction
- **No Use Cases** - ViewModels call Repositories directly

### Android Components
- **Jetpack Compose** - Modern declarative UI
- **Material 3** - Latest Material Design
- **StateFlow** - Reactive state management
- **Kotlin Coroutines & Flow** - Asynchronous programming

### Dependency Injection
- **Hilt** - Dependency injection framework

### Data Persistence
- **Room** - Local database for task storage

### Testing
- **JUnit 4** - Unit testing framework
- **MockK** - Mocking library for Kotlin
- **Turbine** - Flow testing library
- **Coroutines Test** - Testing coroutines

## 🔑 Key Design Decisions

### 1. Clean Architecture without Use Cases
- **Why**: For a simple CRUD app, Use Cases would add unnecessary boilerplate
- **Benefit**: Simpler codebase while maintaining separation of concerns
- **Trade-off**: ViewModels have slightly more responsibility but remain testable

### 2. MVI Pattern
- **Why**: Single source of truth for UI state, predictable state updates
- **Benefit**: Easier to test, debug, and maintain
- **Implementation**: 
  - `TasksUiState` - Complete UI state
  - `TasksUiEvent` - All possible user actions
  - Unidirectional data flow

### 3. Repository as Single Source of Truth
- **Why**: Centralized data management
- **Benefit**: Easy to switch between local/remote data sources
- **Implementation**: Room database with Flow for reactive updates

### 4. Network Simulation in Repository
- **Why**: Keeps network concerns in data layer
- **Benefit**: Easy to replace with real network calls later
- **Implementation**: NetworkSimulator with configurable delay and success rate

### 5. Result Wrapper
- **Why**: Type-safe error handling
- **Benefit**: Explicit handling of success/error states
- **Implementation**: Sealed class with Success, Error, Loading states

## 🧪 Testing

The project includes comprehensive unit tests:

### ViewModel Tests (`TasksViewModelTest`)
- State initialization
- Event handling
- Success/error scenarios
- State updates validation
- Repository interaction

### Repository Tests (`TasksRepositoryImplTest`)
- CRUD operations
- Network simulation integration
- Error handling
- Data mapping

### Network Tests (`NetworkSimulatorTest`)
- Delay validation
- Success/failure distribution
- Error handling

Run tests:
```bash
./gradlew test
```

## 📦 Modular Structure

### Modules
1. **app** - Application entry point
2. **feature:tasks** - Tasks feature (complete vertical slice)
3. **core:ui** - Shared UI components and theme
4. **core:common** - Common utilities
5. **core:network** - Network simulation

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Gradle 8.2

## 🔮 Future Enhancements

- Task categories/tags
- Task priorities
- Due dates and reminders
- Task search and filtering
- Task sorting options
- Undo delete functionality
- Data backup and restore
- Multi-user support
- Cloud synchronization




