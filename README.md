# Android Auto: child list opens at the parent's scroll offset

Minimal media3 `MediaLibraryService` that reproduces an Android Auto browse bug:
scroll far down a long browsable list, open a browsable child, and the child list
opens scrolled to its bottom instead of its top.

The app has one browse tree and nothing else: root > "Albums" (150 browsable
albums) > each album (12 playable tracks). Children are answered synchronously.

## Build and install

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

media3 1.10.1, compileSdk 36, minSdk 24.

## Reproduce

1. Enable Android Auto developer settings and "Unknown sources", start the
   Desktop Head Unit (or use a car).
2. Open "Scroll Repro" in the Android Auto launcher.
3. Open "Albums" and scroll well down the list.
4. Tap an album.

Expected: the album's track list opens at the top.
Actual: it opens scrolled to the bottom.

Opening an album without scrolling the parent first opens it at the top.

## Content-style hints

Every content-style hint the app sends is in `BrowseHints.kt`, each one switchable,
so the hints can be ruled in or out.
