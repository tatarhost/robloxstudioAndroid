# StudioBox for Android

A custom-branded Android Windows compatibility environment based on Winlator (Wine + Box64).

- Standalone APK build under the StudioBox name.
- Touch controls and configurable mouse/keyboard overlay inherited from Winlator.
- Intended to test the original Windows Roblox Studio executable.

## Build
GitHub Actions workflow: `.github/workflows/build-studiobox.yml`. It builds a debug APK from the upstream Winlator application source and uploads it as `StudioBox-Android-APK`.

## Important
Roblox Studio compatibility is not guaranteed. Wine/Box64, graphics APIs, Roblox runtime/security checks, and GPU support may prevent startup. Roblox Studio binaries/assets are not included; use your own legitimate Windows installation files.

## Licensing
Winlator is LGPL-2.1. This derivative build must retain applicable license notices and source availability. Upstream: https://github.com/brunodev85/winlator-app
