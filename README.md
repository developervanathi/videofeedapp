# VideoFeedApp - Infinite Scroll Video Feed

A high-performance, full-screen vertical video feed application built with Jetpack Compose and Media3 ExoPlayer. This project demonstrates modern Android development practices, including Clean Architecture, MVI-style state management, and optimized video playback.

---

## 🚀 Project Overview

VideoFeedApp allows users to browse a continuous stream of popular videos fetched from the Pexels API. It provides a TikTok/Reels-like experience with:
- Full-screen vertical scrolling.
- Automatic playback of the visible video.
- Infinite scrolling with seamless pagination.
- Real-time seekable progress indicators.

---

## 🏗 Architecture

The project follows **Clean Architecture** principles to ensure scalability, maintainability, and testability.

### Layers:
1.  **Data Layer**:
    - **API Services**: Retrofit interface for Pexels API.
    - **Repositories**: Implementation of domain repository contracts.
    - **Mappers/Selectors**: Logic to convert API DTOs to Domain Models and select the best video quality.
2.  **Domain Layer**:
    - **Models**: Pure Kotlin data classes representing the business entities.
    - **Repository Contracts**: Interfaces defining data requirements.
    - **Use Cases**: Encapsulated business logic for fetching videos.
3.  **Presentation Layer**:
    - **MVI State Management**: UI is driven by a single `VideoFeedUiState` flow.
    - **ViewModel**: Orchestrates data flow and UI events.
    - **Composables**: Lightweight, state-driven UI components.

---

## 🛠 Technology Stack

- **UI**: Jetpack Compose
- **Language**: Kotlin
- **Dependency Injection**: Hilt
- **Asynchronous Flow**: Kotlin Coroutines & Flow
- **Networking**: Retrofit & OkHttp
- **Video Playback**: AndroidX Media3 (ExoPlayer)
- **Image Loading**: Coil
- **Architecture**: Clean Architecture + MVVM/MVI

---

## ⚙️ API Setup Instructions

This app uses the **Pexels API**. To run the project, you need an API key.

1.  Get your free API key from [Pexels API](https://www.pexels.com/api/).
2.  Open `local.properties` in the root directory.
3.  Add your key as follows:
    ```properties
    PEXELS_API_KEY=your_actual_api_key_here
    ```
    *Note: The `build.gradle.kts` is configured to inject this key into `BuildConfig` safely.*

---

## 🛠 Build and Run

1.  Clone the repository.
2.  Open in **Android Studio (Ladybug or newer)**.
3.  Ensure you have the API key set in `local.properties`.
4.  Sync Gradle.
5.  Run the `app` module on an emulator or physical device (Min SDK 24).

---

## 🧪 Testing

The project includes unit tests for critical business logic:
- **Run Unit Tests**: `./gradlew test`
- **Coverage**:
    - `VideoFeedViewModelTest`: Validates state transitions, pagination logic, and error handling.
    - `GetPopularVideosUseCaseTest`: Ensures business rules are applied.
    - `VideoFileSelectorTest`: Verifies the high-quality video selection logic.

---

## 📂 Folder Structure

```text
com.example.vanathiinterviewtask/
├── data/
│   ├── api/            # Retrofit interfaces & Safe API Call wrappers
│   ├── dto/            # API Data Transfer Objects
│   ├── mapper/         # DTO to Domain mapping & Video selection logic
│   └── repo/           # Repository implementations
├── domain/
│   ├── model/          # Business entities (Video, VideoPage)
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic (GetPopularVideosUseCase)
├── presentation/
│   ├── ui/
│   │   ├── components/ # Reusable Composables (PlayerManager, VideoPlayerView)
│   │   ├── theme.kt    # Compose Theme & Colors
│   │   ├── VideoFeedScreen.kt # Main Feed UI
│   │   └── MainActivity.kt
│   ├── VideoFeedViewModel.kt
│   └── VideoFeedUiState.kt
└── VideoFeedApplication.kt # Hilt Application class
```

---

## 🎞 Implementation Details

### Video Playback
- **PlayerManager**: A lifecycle-aware wrapper around a single `ExoPlayer` instance. It ensures only one player is active, minimizing memory footprint.
- **Auto-Play/Pause**: Using `VerticalPager`'s state, we determine the visible index. Only the visible video is loaded into the player.
- **Progress Updates**: A `Handler`-based ticker in `PlayerManager` emits progress updates every 200ms to the `ViewModel`, which updates the UI state.

### Pagination
- Triggered when the user is 2 items away from the end of the current list.
- **Guards**: The `ViewModel` prevents duplicate network calls using a `Job` check and an `isPaginationLoading` flag.
- **De-duplication**: Uses a `Set` of video IDs to ensure no duplicate content is added if the API returns overlapping results.

---

## ⚠️ Known Limitations

- **Caching**: Currently uses ExoPlayer's default buffering. Advanced disk caching (using `CacheDataSource`) is not yet implemented.
- **Preloading**: Only the currently visible video is loaded. Pre-loading the next video would further reduce start time.

---

## 🚀 Future Improvements

- **Offline Support**: Implement Room database to cache video metadata for offline viewing.
- **Advanced Pre-fetching**: Use a `SimpleCache` to pre-download the next video in the pager.
- **Enhanced UI**: Add like/comment overlays and share functionality.
- **Performance**: Move to `LazyLayout` if the feed grows extremely large to further optimize memory.
