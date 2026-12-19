# Super Mario Coin Rush

A small native Android 2D arcade game inspired by classic platform-game characters. The current gameplay is a touch-controlled coin-collection game.

## Gameplay
- Touch the left half of the screen to move left.
- Touch the right half of the screen to move right.
- Collect falling coins to increase your score.
- Every 10 coins advances the level and increases the falling speed and spawn rate.
- Tap **EXIT** in the top-right corner to leave the game.

## Android compatibility
- Minimum Android version: Android 6.0 (API 23).
- Target Android version: API 35.
- Built with Java 17, Android Gradle Plugin 8.7.3, and Gradle 8.9.
- No network, storage, or other runtime permissions are required.

## Build
Requires JDK 17, Android SDK (platform 35), and Gradle 8.9.

```bash
gradle --no-daemon :app:assembleRelease
```

The APK is generated at:

`app/build/outputs/apk/release/app-release.apk`

## Download
The published release APK is available from [GitHub Releases](https://github.com/artingung-cpu/supermario/releases/tag/v1.0.1).

The release is currently signed with the standard Android debug signing key for direct testing/sideloading. This is suitable for testing, not for a production Play Store release. If Android refuses to update an older copy signed with a different key, uninstall the older copy first and then install the new APK. Uninstalling removes that app's local game data.

## Continuous integration
GitHub Actions builds the release APK on pushes to `main` and on manual dispatch. The workflow uploads a 7-day build artifact and publishes the APK to GitHub Releases.

## Version
1.0.1
