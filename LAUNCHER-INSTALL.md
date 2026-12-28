# ZERIX 0.4.0 — Minecraft Java 1.8.9

This build adds a custom in-game ZERIX control panel (Right Shift), original red/green vector icons, configurable HUD widgets, persistent settings, Fullbright and a custom crosshair.

## PojavLauncher
Install OptiFine 1.8.9 first. The parent profile ID must be exactly:
`1.8.9-OptiFine_HD_U_M5`

Copy `PojavLauncher/ZERIX.json` into:
`.minecraft/versions/ZERIX/ZERIX.json`

The version folder and JSON filename must both be `ZERIX`. Keep the OptiFine parent profile and its JAR intact. Do not rename the parent unless the actual installed OptiFine profile has a different ID; if so, update `inheritsFrom` to that exact ID.

## TLauncher
Use `TLauncher/Zerix_rade_for_luncher.json` as the ZERIX version manifest. The same OptiFine parent profile is required.

## Controls and settings
- Right Shift: open/close ZERIX menu
- HUD page: toggle Keystrokes, CPS, FPS and coordinates
- Visual page: toggle Fullbright and custom crosshair
- Settings are stored in `.minecraft/config/zerix.properties`

## Scope
OptiFine remains the Minecraft 1.8.9 rendering/base profile. ZERIX owns its menu, icons and supported HUD presentation. This does not claim to reproduce every OptiFine feature or every feature listed in the earlier catalogue. Motion blur, ping and other not-yet-implemented modules are not presented as working toggles.

## Validation
The GitHub Actions build checks Java compilation and package contents. PojavLauncher and TLauncher runtime compatibility still requires an actual launch test on each launcher.
