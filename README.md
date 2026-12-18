# ChessPilot AI

ChessPilot AI is an Android screen companion for chess practice. It is not a separate chess game.

## Current prototype

- Requests Android's special "display over other apps" permission for a floating panel.
- Requests explicit MediaProjection consent before screen capture.
- Runs capture in a foreground service with the required media-projection service type.
- Displays a floating ChessPilot panel over other apps.
- Acquires and releases screen frames through Android ImageReader. The panel reports when a frame arrives.
- Does not tap squares or automate moves in third-party chess apps.

## Planned next stages

1. Detect the chessboard region and its orientation in captured frames.
2. Recognize pieces and convert the position to FEN, with a confidence check and manual correction.
3. Analyze the verified position with Stockfish.
4. Draw a suggested move arrow in the overlay for the user to play manually.

The current prototype captures frames but does not yet recognize chess positions or recommend moves. Those features must not be presented as complete until implemented and tested.

## Build

Requirements:
- JDK 17
- Android SDK platform 37
- Gradle 9.5.0

Run:

```bash
gradle --no-daemon assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions uploads the debug APK as the `chesspilot-debug-apk` artifact after a successful build.

## Dependencies and licenses

- AndroidX Activity and Jetpack Compose.
- Chesslib and Stockfish dependencies are retained for the upcoming board-position validation and analysis stages.
- Stockfish is GPLv3; review its license and distribution requirements before distributing builds.
