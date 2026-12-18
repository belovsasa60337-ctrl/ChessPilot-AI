# ChessPilot AI

ChessPilot AI is an Android chessboard prototype built with Kotlin and Jetpack Compose.

## Current status

This repository contains an early UI starter:
- Android app scaffold configured for API 36, with minSdk 26.
- Interactive 8×8 board display.
- Start/stop demo control and reset button.
- GitHub Actions workflow to build a debug APK and publish it as a workflow artifact.

## Not implemented yet

- Legal chess move validation and full game rules.
- Chess engine integration (for example, Stockfish).
- Position analysis, evaluation, or move suggestions.
- Persistent games, settings, and accessibility polish.

The Start button currently changes demo status only. It does not play moves or control another app.

## Build

Requirements: JDK 17, Android SDK API 36, and Gradle 8.13.

Run `gradle assembleDebug`. The APK is generated at
`app/build/outputs/apk/debug/app-debug.apk`.

You can also run the **Android build** GitHub Actions workflow. The APK will be available in the workflow run's artifacts.

## Safety and scope

The project is intended for local chess practice, analysis, and development on its own board. It is not designed to automate play on third-party online chess services.
