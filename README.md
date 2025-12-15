<<<<<<< HEAD
# Expense Tracker App

A modern, offline Android application for tracking personal expenses. Built with Kotlin, Jetpack Compose, and Hilt.

## Features

- **Track Expenses**: Add expenses with title, amount, category, and date.
- **View History**: Scrollable list of all expenses with delete functionality.
- **Statistics**: Visual breakdown of spending (Today, Month, Weekly Chart).
- **Offline Only**: All data is stored locally using Room Database.
- **Modern UI**: Material 3 design with dark/light theme support.

## Architecture

The app follows the **MVVM (Model-View-ViewModel)** architecture pattern:

- **Data Layer**:
  - `ExpenseEntity`: Room Database table.
  - `ExpenseDao`: Data Access Object.
  - `ExpenseDatabase`: Abstract database class.
- **Repository Layer**:
  - `ExpenseRepository`: Interface for data operations.
  - `ExpenseRepositoryImpl`: Implementation managed by Hilt.
- **UI Layer**:
  - `ViewModel`: Handles business logic and UI state (`HomeViewModel`, `AddExpenseViewModel`, `StatsViewModel`).
  - `Compose`: Declarative UI using Material 3 components.
- **Navigation**:
  - Single Activity (`MainActivity`) using `Navigation Compose`.
- **Dependency Injection**:
  - **Hilt** is used for providing Database, DAO, and Repository instances.

## Setup Instructions

1.  Open the project in **Android Studio**.
2.  Wait for Gradle Sync to complete.
3.  Run the app on an Emulator or Physical Device (API 24+).

## Tech Stack

- **Kotlin**: Programming language.
- **Jetpack Compose**: UI Toolkit.
- **Room**: Local Database.
- **Hilt**: Dependency Injection.
- **Coroutines & Flow**: Asynchronous programming.
- **Material 3**: Design system.
=======
# android_final
>>>>>>> 5fdec911ded2c06caa778af4a962a53e8f05db93
