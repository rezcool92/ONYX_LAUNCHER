# ZERIX CLIENT — Java 1.8.9 foundation

![ZERIX CLIENT](assets/zerix-logo.svg)

ZERIX is an original red/green Java project targeting Minecraft 1.8.9 + OptiFine (no Forge).

## Settings center added
The standalone desktop settings center includes searchable feature groups:
- PvP: animations, armor status, combo counter, hit color, hitboxes, reach display, particles, perspective, crosshair, block overlay, keystrokes, CPS and movement toggles.
- HUD: FPS, ping, coordinates, direction, potion status, saturation, memory, clock, scoreboard, boss bar, tab, server address, pack display, player counter, level head, item counter, protection, stopwatch and timers.
- Visual: fullbright, motion blur, inventory blur, time/weather visuals, FOV, zoom, glass, enchant glint, item physics, color saturation and nick hiding.
- World: minimap, waypoints, chunk borders, light overlay, block info/counter, height overlay, item info/tracker and helpers.
- Utility, Performance, Profiles and Controls groups.
- Search, animated red/green header, and locally persisted module preferences.

## Important implementation status
The settings catalogue and module enable preferences are implemented in the desktop app. **A saved toggle does not yet activate a Minecraft feature.** Each live feature still needs its Minecraft 1.8.9 + OptiFine adapter, rendering/input hooks and testing. The desktop settings center is not an in-game menu, and no Pojav/TLauncher/FoldCraft compatibility is claimed yet.

## Build and run
Requires JDK 8+ and Gradle 8.7.

```sh
gradle clean build
java -jar build/libs/ZERIX-CLIENT-0.2.0.jar
```

Settings are stored in `~/.zerix/modules.properties`.
GitHub Actions builds the JAR on pushes to `main` and uploads it as an artifact.
