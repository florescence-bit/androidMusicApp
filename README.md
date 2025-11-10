# Music Player App

This is a fully featured music player application for Android. It allows users to browse and play audio files from their device's local storage.

## Features

- **Local Music Playback:** Scans and plays all audio files from the device's local storage.
- **Modern User Interface:** A clean, professional, and user-friendly interface for both the song list and the main player screen.
- **Song List:** A full-featured song list with support for:
    - **Search:** Filter the song list in real-time by song title or artist.
    - **Sort:** Sort the playlist by name, artist, or date added.
    - **Shuffle All:** Start playing a random song from the entire library.
- **Player Controls:** A full suite of player controls, including:
    - Play, Pause, Next, and Previous
    - Shuffle and Repeat
    - A seek bar for scrubbing through the track
- **Dynamic Album Art:** The app automatically fetches and displays the album art for each song.
- **Robust Architecture:** The app is built with a professional architecture that is stable, maintainable, and ready for future features.

## Project Structure

The project is organized into the following key files:

- **`SongListActivity.java`:** The main entry point of the app. It displays the full list of songs and handles all search, sort, and shuffle logic.
- **`MainActivity.java`:** The main player screen. It displays the currently playing song and handles all playback controls.
- **`Song.java`:** A simple data class to represent a single song.
- **`SongAdapter.java`:** An adapter to display the song list in the `SongListActivity`.
- **`MusicPlayerState.java`:** A singleton class to manage the global playback state, including the playback queue and the currently playing song.
- **`activity_main.xml`:** The layout for the main player screen.
- **`activity_song_list.xml`:** The layout for the song list screen.
- **`list_item_song.xml`:** The layout for a single item in the song list.

## Build Instructions

To build and run the app, you will need Android Studio. You can build the debug APK directly from the IDE or by using the following Gradle command:

```bash
./gradlew :app:assembleDebug
```

The generated APK will be located at `/app/build/outputs/apk/debug/app-debug.apk`.
# SMusicAndroid
# SMusicAndroid
# SMusicAndroid
