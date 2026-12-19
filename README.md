# Super Mario Coin Rush

A native Android 2D touch arcade game. Move the hero by touching either half of the screen and collect falling coins.

## Gameplay
- Touch the left or right side of the screen to move.
- Each collected coin adds 1 point.
- Every 10 coins advances the level and increases coin fall speed and spawn rate.
- Tap **EXIT** to leave the game.

## Build
Requires JDK 17 and Gradle 8.9+.

```bash
gradle assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`

## CI
GitHub Actions builds the release APK on pushes to `main` and manual dispatch. The downloadable workflow artifact is retained for 7 days. The workflow also publishes the versioned APK to GitHub Releases (v1.0.0).

## Version
1.0.0
