# CC Color Patch

LSPosed module that recolors HyperOS / MIUI Control Center icons.

| | |
|---|---|
| **LSPosed name** | CC Color Patch |
| **Package** | `local.wificell.colorpatch` (unchanged for upgrades) |
| **Version** | **13.0** (`versionCode` 16) |
| **Artifact** | `CC_ColorPatch.apk` |
| **Scope** | `com.android.systemui`, `miui.systemui.plugin` |

## What it patches

| QS / slider | Condition | Color |
|---|---|---|
| Cellular | `spec` ∈ `cell`, `cellular`, `mobile`, `mobile_data`; `state == 2` | `#34C759` green |
| Wi‑Fi | `spec` ∈ `wifi`, `vowifi1`, `vowifi2`; `state == 2` | `#277AF7` blue |
| DND | `spec` ∈ `quietmode`, `dnd`; `state == 2` | `#800080` purple |
| Flashlight | `spec` ∈ `flashlight`, `flash_light`; `state == 2` | `#FFC000` darker yellow |
| Location | `spec == location`; `state == 2` | `#34C759` green |
| Rotation | `spec` ∈ `rotation`, `rotate`, `autorotate`, `auto_rotate`; `state == 2` | `#FF0000` red |
| Mute | `spec == mute`; `state == 2` | `#FF0000` red |
| Hotspot | `spec == hotspot`; `state == 2` | `#34C759` green |
| Screen record | `screenrecord` / `screen_record` / contains `screenrecorder`; **any state** | `#FF0000` red |
| Reading mode | `spec` ∈ `readingmode`, `reading_mode`, `papermode`; `state == 2` | `#FFD60A` yellow |
| Brightness | `ImageView` resource name contains `brightness` | `#FF8C00` dark orange |
| Volume | `ImageView` resource name contains `volume` (+ volume dialog tints) | `#277AF7` blue |

Colors above are display RGB (`#RRGGBB`); Android tint ints use `#AARRGGBB`.

## Hooks

```text
Drawable.setTint(int)
ImageView.setImageResource(int)
ImageView.setImageTintList(ColorStateList)
MiuiVolumeDialogImpl.updateIconTint
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
PluginInstance.Factory.getClassLoader  (to reach miui.systemui.plugin)
```

## Install

1. Build or download `CC_ColorPatch.apk` (from `dist/` or GitHub Releases).
2. `adb install -r dist/CC_ColorPatch.apk`
3. Enable module **CC Color Patch** (`local.wificell.colorpatch`) in LSPosed for user `0`.
4. Select recommended scope (`com.android.systemui`, `miui.systemui.plugin`).
5. Restart SystemUI:

```powershell
adb shell "su -c 'killall com.android.systemui'"
```

No launcher icon is added.

## Build (Gradle)

Requires JDK 17+ and Android SDK (`compileSdk` 34).

```powershell
# Optional: point at your SDK
# echo sdk.dir=C:/Users/You/AppData/Local/Android/Sdk > local.properties

.\gradlew.bat copyReleaseApk
```

```bash
./gradlew copyReleaseApk
```

Output: **`dist/CC_ColorPatch.apk`** (debug-signed for local install).

### Production signing

Release CI artifacts are debug-signed for convenience. For distribution, resign with your keystore:

```bash
zipalign -f -p 4 dist/CC_ColorPatch.apk dist/CC_ColorPatch_aligned.apk
java -jar apksigner.jar sign \
  --ks "$KEYSTORE_PATH" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass env:KEYSTORE_PASSWORD \
  --key-pass env:KEY_PASSWORD \
  --out dist/CC_ColorPatch_signed.apk \
  dist/CC_ColorPatch_aligned.apk
```

No private key is included in this repo.

### Verify

```powershell
(Get-FileHash dist\CC_ColorPatch.apk).Hash
```

## Project layout

Kotlin / Android Gradle module (not Apktool smali). Entry class: `local.wificell.ColorPatch` via `assets/xposed_init`.

## Changelog

- **13.0** — Rebrand to **CC Color Patch**; migrate source from Apktool smali to Kotlin + Gradle. Same hooks and colors as 12.2; package id unchanged.
- **12.2** — Remove hot-path LSPosed log spam.
- **12.1** — Keep volume icon permanently `#277AF7`.
- **12.0** — Module-only (no launcher/updater); declare `xposedscope`.
