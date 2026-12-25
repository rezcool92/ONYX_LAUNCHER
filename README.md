# ZERIX CLIENT — Java 1.8.9 foundation

![ZERIX CLIENT](assets/zerix-logo.svg)

Red/green ZERIX-themed Java project. The current build contains a **standalone desktop settings preview** and a Java 8-compatible core model.

## Included now
- Animated red/green desktop header and HUD preview.
- Settings toggles for Keystrokes, CPS, FPS, Ping, XYZ, Crosshair and Fullbright.
- Settings persistence at `~/.zerix/client.properties`.
- Runnable JAR build through Gradle and a GitHub Actions build workflow.

## Important compatibility note
The desktop settings preview is **not an in-game Minecraft screen**. The project still needs a Minecraft 1.8.9 + OptiFine runtime adapter (without Forge), including the Right Shift screen hook, live HUD data/rendering and in-game settings integration. No Pojav/TLauncher/FoldCraft compatibility is claimed until tested in those launchers.

## Build
Requires JDK 8+ and Gradle 8.7 (Gradle itself can run on a supported newer JDK while compiling Java 8-compatible bytecode).

```sh
gradle clean build
java -jar build/libs/ZERIX-CLIENT-0.2.0.jar
```

The CI workflow builds the JAR on pushes to `main` and uploads it as a workflow artifact.
