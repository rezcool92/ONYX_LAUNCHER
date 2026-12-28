# ZERIX launcher manifests (Java 1.8.9 + OptiFine)

This branch adds separate version manifests for TLauncher and PojavLauncher.
Both manifests deliberately inherit the exact OptiFine profile ID:
`1.8.9-OptiFine_HD_U_M5`. Do not rename this parent unless the installed
OptiFine profile uses a different exact ID.

## PojavLauncher
Copy `PojavLauncher/ZERIX.json` to:
`.minecraft/versions/ZERIX/ZERIX.json`

The parent profile must already exist at:
`.minecraft/versions/1.8.9-OptiFine_HD_U_M5/1.8.9-OptiFine_HD_U_M5.json`

Keep the original OptiFine profile and the existing Minecraft libraries. Merge
the ZERIX library entries; do not delete or replace the whole libraries folder.

## TLauncher
Use `TLauncher/Zerix_rade_for_luncher.json` as the ZERIX version manifest.
The same OptiFine parent profile and ZERIX library artifact must be present.

## Important
These are manifests, not a complete binary release. The referenced
`Zerix_app-0.3.1.jar` must be published at the GitHub release URL shown in
the manifests. This branch does not upload or replace that binary. No successful
launch on Pojav or TLauncher is claimed until tested on both launchers.
