# F-Droid-MIUI-InstallerFix

A patched build of F-Droid Client for MIUI / HyperOS.

## What this patch does
This patch fixes the issue on MIUI and HyperOS where the new version of F-Droid requires turning off MIUI System Optimization before installing apps, and cannot invoke third-party package installers.
The fix works by explicitly specifying the installer package name when sending install intent.

> ⚠️ WARNING: This build is **NOT FULLY TESTED**.
> Theoretically it works for other devices with similar package installer / system optimization restrictions, but there is no guarantee. Use at your own risk.

## Upstream Source
Original F-Droid Client: https://gitlab.com/fdroid/fdroidclient
License of upstream project: GNU GPL v3 or later

## Changes made
- Added code to specify installer package name for package installation intent
- No other upstream source modifications

## Build instructions
1. Clone this repository
2. Install Android Studio or Android SDK build tools
3. Run `./gradlew assembleRelease` to build the release APK

## License
This project is licensed under the **GNU General Public License Version 3 (GPLv3)**.
See the `LICENSE` file for full license text.

If you distribute modified binaries (APK), you **MUST** provide the corresponding source code under GPLv3.

## Disclaimer
This is an unofficial third-party patched version, NOT affiliated with the official F-Droid project.
Do NOT use official F-Droid logo and trademarks.
