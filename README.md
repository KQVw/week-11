# Soccer Hub

Soccer Hub is an Android app built for the Week 11 object-oriented programming exercise. The project demonstrates generics, custom iterators, lambda-based filtering and sorting, and a Compose UI for browsing teams, players, and matches.

## Features

- Generic `Repository<T>` with duplicate protection, filtering, and lookup support
- Shared `SoccerEntity` contract for `Team`, `Player`, and `Match`
- Generic `DataProvider<T>` with reusable hardcoded sample data
- Custom `TeamIterator` implementing both a custom iterator interface and Kotlin's `Iterator`
- Tabbed UI for Teams, Players, and Matches
- Search, filter, sort, and reset controls powered by lambda expressions
- Unit tests for validation rules, repositories, iterators, and UI-facing state helpers

## Architecture

- `domain/model`
  Contains the entity classes, shared interface, validation helpers, and domain exceptions.
- `data/repository`
  Contains the generic repository and entity-specific repositories.
- `data/provider`
  Contains reusable sample-data providers.
- `data/iterator`
  Contains the custom iterator contract and the `TeamIterator` implementation.
- `ui/soccer`
  Contains the Compose screen and screen-state helper functions for filtering and sorting.

## How The Requirements Are Covered

- Generics
  `Repository<T : SoccerEntity>` and `DataProvider<T : SoccerEntity>` are both generic implementations.
- Iterators
  `CustomIterator<T>` and `TeamIterator` demonstrate a custom iterator implementation.
- Lambda expressions
  Search, filter, and sort operations use lambdas throughout the repositories and UI state helpers.
- Clean architecture
  The app is split into domain, data, and UI responsibilities.
- Android UI
  The app shows separate tabbed views for teams, players, and matches with live filtering.

## Run The Project

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run the `app` configuration on an emulator or Android device.

## Test Commands

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

## Suggested Demo Flow

1. Open the Teams tab and filter by `La Liga`.
2. Search for `Spain` to show lambda-based text filtering.
3. Switch to Players and sort Bayern Munich players by age.
4. Switch to Matches and sort by date to show newest fixtures first.
5. Use the `Reset` action to return a tab to its default state.
