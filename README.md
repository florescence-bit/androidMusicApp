# Pro-Level Music Player for Android

A sleek, modern, and fully functional music player application for Android. This app provides a professional user experience, allowing users to browse, search, sort, and play audio files from their device's local storage with a beautiful and intuitive interface.

## Key Features

- **Local Media Discovery:** Automatically scans and loads all music files from the user's device storage.
- **Modern, Professional UI:** A clean, dark-themed user interface inspired by modern music app designs.
- **Dynamic Song List:**
    - **Real-time Search:** Instantly filter the entire music library by song title or artist name.
    - **Flexible Sorting:** Sort the playlist by Song Title, Artist Name, or Date Added.
    - **Album Art Display:** Each song in the list displays its corresponding album art with a subtle "squircle" shape.
- **Full-Featured Player Screen:**
    - **Complete Playback Controls:** Includes Play/Pause, Next, Previous, Shuffle, and Repeat functions.
    - **Interactive Seek Bar:** Allows users to scrub through the current track.
    - **Scrolling Song Title:** Long song titles automatically scroll horizontally (marquee effect) to ensure they are fully readable.
    - **Graceful Text Truncation:** Long artist names are elegantly truncated with an ellipsis.
- **Robust Playback Management:**
    - **True Playback Queue:** The app uses a dedicated playback queue. The "Next" and "Previous" buttons intelligently follow the order of the list you are currently viewing (e.g., a sorted or filtered list).
    - **Stable Architecture:** Built with a clean architecture that separates data management from the UI, preventing common bugs related to playback and list manipulation.

## Architectural Overview

The application is built on a professional and robust architecture designed for stability and maintainability.

### Core Components

- **`SongListActivity.java`**: This is the main entry point of the app and acts as the **single source of truth** for all song data. It is responsible for:
    - Requesting the necessary media permissions.
    - Scanning the device for audio files using `ContentResolver`.
    - Managing the master list of all songs (`masterSongList`) and the list currently being displayed (`displayedSongList`).
    - Handling all UI logic for searching and sorting.

- **`MainActivity.java`**: This is the main player screen. It is responsible for:
    - Receiving a "PLAY" command via an `Intent`.
    - Managing the `MediaPlayer` instance for playback.
    - Updating the UI with the current song's information (title, artist, album art).
    - Handling all user interactions with the playback controls (play/pause, next, seek, etc.).

- **`MusicPlayerState.java`**: A Singleton class that acts as a lightweight global state manager. Its sole purpose is to hold the current playback queue and the index of the song to be played, allowing for clean data passing between `SongListActivity` and `MainActivity` without bulky `Intent` extras.

- **`SongAdapter.java`**: A "dumb" but efficient `ArrayAdapter`. It is only responsible for rendering the `displayedSongList` provided by the `SongListActivity`. It does not hold any internal lists or manage any application state, following best practices for Android adapters.

- **`Song.java`**: A simple data class (POJO) that represents a single song, containing its ID, title, artist, file path, and album art URI. It implements `Serializable` to be easily passed if needed.

### Data Flow for Playback

The playback logic is designed to be explicit and robust, preventing common bugs like playing the wrong song after sorting.

1.  The `SongListActivity` loads all music into the `masterSongList`.
2.  When a user sorts or searches, the `displayedSongList` is updated, and the `SongAdapter` re-renders the list.
3.  When a user clicks on an item at a specific `position` in the list:
    a. The `displayedSongList` is set as the new **Playback Queue** in the `MusicPlayerState`.
    b. The `position` of the clicked item is saved as the `currentSongIndex`.
    c. An `Intent` with the explicit action "PLAY" is fired to launch `MainActivity`.
4.  The `MainActivity` receives the "PLAY" intent, retrieves the playback queue and index from the `MusicPlayerState`, and begins playing the correct song.

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/san/musicapp/
│   │   │   ├── MainActivity.java
│   │   │   ├── MusicPlayerState.java
│   │   │   ├── Song.java
│   │   │   ├── SongAdapter.java
│   │   │   └── SongListActivity.java
│   │   ├── res/
│   │   │   ├── drawable/         // Contains vector drawables & placeholder
│   │   │   ├── layout/           // XML layout files for activities & list items
│   │   │   ├── menu/             // XML menu files
│   │   │   ├── mipmap-*/         // App launcher icons
│   │   │   └── values/           // colors.xml, strings.xml, themes.xml
│   │   └── AndroidManifest.xml
└── build.gradle.kts
```

## Dependencies

- **Glide**: An image loading and caching library for Android. Used for efficiently loading and displaying album art from the device's `MediaStore`.
- **AndroidX Libraries**: Uses standard AndroidX libraries, including `appcompat`, `cardview`, and `constraintlayout`.

## Build and Run Instructions

1.  **Clone the Repository**
    ```sh
    git clone <your-repository-url>
    ```

2.  **Open in Android Studio**
    - Open Android Studio and select "Open an existing Android Studio project".
    - Navigate to the cloned repository and select it.

3.  **Sync Gradle**
    - Android Studio should automatically sync the Gradle files. If not, click the "Sync Project with Gradle Files" button in the toolbar.

4.  **Build and Run**
    - Click the "Run 'app'" button (the green play icon) in the toolbar.
    - Alternatively, you can build a debug APK using the Gradle wrapper in the terminal:
    ```sh
    ./gradlew :app:assembleDebug
    ```
    The generated APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

## Future Improvements

- **Background Playback**: Implement a `ForegroundService` to allow music to continue playing when the app is in the background.
- **"Delete" Functionality**: Implement the `deleteSong()` method in `SongListActivity` to allow users to permanently delete songs from their device (after a confirmation dialog).
- **Playlist Management**: Implement the "Add to Playlist" feature and create a new screen for managing user-created playlists.
- **UI/UX Enhancements**: Add animations and transitions for a smoother user experience.
