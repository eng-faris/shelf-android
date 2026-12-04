# Shelf

A reading-library app for Android, written in Kotlin with Jetpack Compose. It is the capstone project of the book *Android App Development from Zero to Professional*. You can build and run it without the book.

## What it does
- Shows a library of books with search, status filters and sorting.
- Adds, edits and deletes books, with validation; works in portrait and landscape (two panes on wide screens).
- Stores everything on the device (Room); keeps settings (DataStore).
- Searches Open Library online and fills the form from a result.
- Backs up the library to a JSON file, on demand or weekly (WorkManager).
- English and Arabic text.

## Build and run
1. Install Android Studio and open this folder.
2. Run the `app` configuration on an emulator or a device.

From a terminal (use the JDK that comes with Android Studio):

```
./gradlew assembleDebug        # debug app
./gradlew test                 # unit tests
./gradlew lintDebug            # lint
./gradlew connectedDebugAndroidTest   # tests that need an emulator or device
```

The project uses `compileSdk` 37 and `minSdk` 24 and was built with Android Studio Rabbit 2 (2026.2.2 Patch 3).

## Release builds
`keystore.properties` and the key file are not in this repository on purpose. To build a signed release, create your own key and a `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

## Application ID
The application ID is the placeholder `com.example.shelfandroid`. Change it before you publish an app of your own.

## License
MIT. See `LICENSE`.
