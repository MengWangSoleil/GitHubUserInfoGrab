# GitHub user info Grabber

## Overview

Input GitHub username then Display a scrollable list of public repositories owned by that user.
On the repository detail screen, display last updated date, star count, fork count, and repository description

## Features

- List of public repositories by username.
- On the repository detail screen, 
  display last updated date, star count, fork count, and repository description

## Architecture: MVVM

### Presentation Layer

- Use Jetpack Compose
- One Activity and 2 screens
- MainActivity is for calling NavHost for 2 screens
- 1st screen is UserScreen which is for accepting input username then
  display list of public repositories owned by that user or alert dialog
  if username is not found or other errors
- 2nd screen is RepositoryDetailScreen for displaying detail info for specific
  clicked repository from 1st screen

### ViewModel Layer
- UserViewModel.kt provide APIs and UI state for UserScreen.kt
- RepositoryDeyailViewModel.kt provide APIs and UI state for RepositoryDetailScreen.kt

### Data Layer
- under data directory

  - Interface for getting data
    repository/GitHubApiService.kt is an interface for providing fun for getting data which may
    be from Retrofit or Room.
    repository/CachingGitHubApiService.kt implements interface GitHubApiService.If data is successfully
    downloaded from retrofit save it to Room.
  
  - Get remote data
      module/remote/UserDeatilDto.kt is used for keeping User information.
      module/remote/RepositoryDto.kt is used for keeping repository info from API.

  - Save remote data to local
      module/local/UserEntity.kt is for saving UserDto to DB.
      module/local/RepositoryEntity.kt is for saving RepositoryDto to DB.
      module/local/UserDao.kt is for operating User DB.
      module/local/RepositoryDao.kt is for operating Repository DB.
      module/local/GitHubDatabase.kt is Room DB for saving data.
      module/local/EntityMappers.kt for converting DAO to Entity for DB.
  
    
### Dependency Injection

- Using Hilt as Dependency Injection

```mermaid
flowchart TD
    App[GitHubUserInfoGrabApplication] -->|@HiltAndroidApp| Activity
    MainActivity -->|@AndroidEntryPoint| -->|ComposeScreens[Compose Screens]
    ComposeScreens -->|hiltViewModel| ViewModel
    ViewModel --> GitHubApiService[CachingGitHubApiService]
    
    GitHubApiService -->|Remote Data| Retrofit[Retrofit / GitHub API]
    GitHubApiService -->|Local Cache| Room[Room Database]
```

## UI State Management

- for UserScreen, UIState could be
 
  1.Idle --- default screen,only show Input username box and search button

  2.loading --- show progress bar

  3.data loaded --- show user avatar pic ,username and all repositories under this username

  4.repositories are empty --- show user avatar pic ,username,and 'No public repositories found'

  5.User Not Found 404 --- popup alert dialog

  6.Error --- show error message and retry button, click button will search again

- for RepositoryDetailScreen , UIState could be

  1.Idle --- default screen,only show back button and title button

  2.loading --- show progress bar

  3.data loaded --- show current repository's stars forks description and updating time

  6.Error --- show error message and retry button, click button will load repository info again



## Technologies

- Kotlin
- Jetpack Compose
- Kotlin Coroutines
- Jetpack Hilt
- Retrofit
- Room

## Build and install apk
### Build
 for Win，run
  ‘.\gradlew.bat clean build’

 for Ubuntu
  ‘./gradlew clean build’
### install
 Make sure Device is launched

 APK folder is 'app\build\outputs\apk'

 Go to debug or release folder run

 adb install app-debug.apk

 or

 adb install app-release.apk

## Testing

### Unit Tests
Win Run ‘.\gradlew.bat testDebugUnitTest’

Ubuntu Run ‘./gradlew testDebugUnitTest’

### UI Espresso Test
Make sure Device is launched

Win Run ‘.\gradlew.bat connectedDebugAndroidTest’

Ubuntu Run ‘./gradlew connectedDebugAndroidTest’

## AI Usage Statement

I confirm that I did not use generative AI tools to design, write, refactor, or generate this assignment submission.