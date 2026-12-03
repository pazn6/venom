# VenomWK

Starter Android Studio project for VenomWK, a dark symbiote-inspired gaming utility.

## Included in this starter
- Jetpack Compose dashboard
- Installed launcher-app discovery and launch
- Battery percentage
- DNS profile selector UI (selection only; does not silently change Android Private DNS)
- Honest capability labels for FPS/CPU temperature restrictions

## Build
Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then choose:
Build > Build Bundle(s) / APK(s) > Build APK(s).

The APK is not included because an Android SDK/build environment is not guaranteed in this workspace.

## Important Android limitations
- Third-party apps generally cannot change another game's internal resolution or graphics settings.
- Reliable cross-app FPS overlays require special capabilities and may be blocked by Android/game anti-cheat.
- CPU temperature sensors are device-specific and often restricted.
- DNS changes require Android Private DNS settings or an explicitly consented VPN-based implementation.
- QUERY_ALL_PACKAGES is subject to Google Play policy; distribution may require a narrower package visibility declaration.

## Automatic APK build (GitHub Actions)
1. Create a GitHub repository named `VenomWK`.
2. Upload the contents of this project to the repository (the `.github/workflows/build-apk.yml` file must be included).
3. Open the repository's **Actions** tab and select **Build VenomWK APK**.
4. If it has not run automatically, choose **Run workflow**.
5. When the run finishes successfully, open the run and download the `VenomWK-Android-APK` artifact. It contains `app-debug.apk` and `VenomWK-APK.zip`.

The workflow builds a real debug APK on GitHub's Android build runner. This workspace cannot access your GitHub account or publish the repository on your behalf.
