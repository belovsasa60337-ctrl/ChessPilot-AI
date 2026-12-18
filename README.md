# ChessPilot AI

ChessPilot AI is an Android chess practice and analysis app built with Kotlin and Jetpack Compose.

## Features in this version

- Interactive chessboard with legal move validation.
- Full standard chess rules supplied by Chesslib, including check, checkmate, stalemate, castling, en passant and promotion.
- Undo last move and start a new game.
- Local Stockfish 18 analysis using the lite NNUE network.
- Position evaluation and best-move suggestion.
- Optional **AI move** button applies Stockfish's best move to this app's own board.
- GitHub Actions builds a debug APK and uploads it as an artifact.

## Build

Requirements:
- JDK 17
- Android SDK platform 37 (the app targets API 36 / Android 16)
- Gradle 8.13

Run:

```bash
gradle --no-daemon assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

Every push to `main` triggers the **Android build** workflow. Open the repository's Actions tab, select the latest successful run, and download the `chesspilot-debug-apk` artifact.

## Dependencies and licenses

- [Chesslib](https://github.com/bhlangonijr/chesslib) — Apache License 2.0.
- [Stockfish](https://github.com/official-stockfish/Stockfish) 18 via [Stockfish Multiplatform](https://github.com/Axl-Lvy/Stockfish-Multiplatform) — GPLv3. Review the upstream license and its distribution requirements before redistributing modified APKs.

## Scope

ChessPilot AI is designed for local chess practice and analysis on its own board. It does not automate play on third-party online chess services.
