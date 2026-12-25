# ZERIX CLIENT — Java 1.8.9

![ZERIX CLIENT](assets/zerix-logo.svg)

Clean-room Java source project targeting Minecraft 1.8.9 + OptiFine (no Forge).

## Current status
This is the initial source foundation, **not yet a finished playable client**. It contains a Java 8 core model for settings and movable HUD layout. The Minecraft 1.8.9 runtime adapter, in-game GUI, live CPS/FPS/Ping/coordinates, and launcher testing remain to be implemented.

## Planned features
- Right Shift menu
- Red primary / green secondary theme
- Movable HUD layout
- Minimal Keystrokes overlay
- CPS, FPS, Ping and XYZ modules
- Crosshair and brightness options
- Persistent settings

## Build
Requires JDK 8+ and Gradle 7.6+.

```sh
gradle clean build
```

The core JAR is generated under `build/libs/`.

A pure resource pack cannot provide Java client-side live counters or editable GUI. This repository is separate from the Bedrock resource-pack project.
