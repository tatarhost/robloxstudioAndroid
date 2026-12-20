# Studio Mobile

An independent Android-first 3D place editor prototype inspired by desktop creation workflows.

## Current implementation
- Native Android / Jetpack Compose interface with Scene, Script, Assets and MCP panels.
- Touch-drag viewport with a lightweight perspective wireframe preview rendered on Canvas.
- Scene Explorer, selection, basic object creation and deletion.
- Luau text editing surface.
- Local JSON project save to the app's private files directory.

## Compatibility and scope
This is **not** an Android port of the proprietary Roblox Studio executable. The supplied archive is a Windows distribution containing EXE/DLL binaries and bundled plugins. Those binaries are not Android-compatible and are not copied into this project. Roblox Studio's proprietary engine, publishing pipeline, collaboration services and runtime are not reimplemented here. This repository is a clean-room, independent editor foundation; Roblox/Luau/asset interoperability will be added only through documented and permitted interfaces.

## Build
Open with Android Studio (JDK 17, Android SDK 35), or run `gradle assembleDebug`.

GitHub Actions builds a debug APK and uploads it as an artifact.
