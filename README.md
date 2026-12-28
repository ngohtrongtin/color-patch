# CC Color Patch

LSPosed module that recolors HyperOS / MIUI Control Center icons.

| | |
|---|---|
| **LSPosed name** | CC Color Patch |
| **Package** | `io.github.ngohtrongtin.colorpatch` |
| **Version** | **14.3** (`versionCode` 20) |
| **Artifact** | `CC_ColorPatch.apk` |
| **Scope** | `com.android.systemui`, `miui.systemui.plugin` |

## What it patches

| QS / slider | Condition | Color |
|---|---|---|
| Cellular | `spec` ∈ `cell`, `cellular`, `mobile`, `mobile_data`; `state == 2` | `#34C759` green |
| Wi‑Fi | `spec` ∈ `wifi`, `vowifi1`, `vowifi2`; `state == 2` | `#277AF7` blue |
| DND | `spec` ∈ `quietmode`, `dnd`; `state == 2` | `#800080` purple |
| Flashlight | `spec` ∈ `flashlight`, `flash_light`; `state == 2` | `#FFC000` darker yellow |
| Location / GPS | `spec` ∈ `location`, `gps`; `state == 2` | `#34C759` green |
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
Drawable.setTintList(ColorStateList)
ImageView.setImageResource(int)
ImageView.setImageTintList(ColorStateList)
MiuiVolumeDialogImpl.updateIconTint
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
PluginInstance.Factory.getClassLoader  (to reach miui.systemui.plugin)
```

## Theme config (hot-reload, no SystemUI restart)

Colors and custom tile rules can be overridden without rebuilding the APK. Sources, highest priority first:

1. `Settings.Secure["cc_colorpatch_config"]` — a bare preset name or JSON string:
   ```powershell
   adb shell "su -c 'settings put secure cc_colorpatch_config neon'"
   ```
   For JSON with nested quotes on PowerShell, push a tiny script:
   ```powershell
   Set-Content "$env:TEMP\cc_cfg.sh" -Value 'settings put secure cc_colorpatch_config ''{"preset":"neon","colors":{"wifi":"#00A8FF"}}'''
   adb push "$env:TEMP\cc_cfg.sh" /data/local/tmp/cc_cfg.sh
   adb shell "su -c 'sh /data/local/tmp/cc_cfg.sh'"
   ```
2. SystemUI's `filesDir/cc_colorpatch.json` (usually `/data/user_de/0/com.android.systemui/files/`) — root-pushable file.
3. Built-in `default` palette (same colors as 13.0).

(`/data/local/tmp` is intentionally not used: HyperOS SELinux denies `system_app` access to `shell_data_file`.)

The config is checked at most once every 1.5 s on QS tile updates, so editing the file or secure setting applies immediately. A bad config falls back to `default` safely.

```json
{
  "preset": "default",
  "colors": {
    "wifi": "#00A8FF",
    "brightness": "#FF8C00",
    "volume": "#277AF7"
  },
  "rules": [
    { "spec": "^(vpn|wireguard)", "color": "#FF00FF", "always": true },
    { "spec": "bluetooth", "state": 2, "color": "#277AF7" }
  ],
  "logUnknownSpecs": true,
  "saveDiscoveredSpecs": true
}
```

- **Presets:** `default`, `mono`, `material`, `neon`. Keys under `colors` override the preset (`cellular`, `wifi`, `dnd`, `flashlight`, `location`, `rotation`, `mute`, `hotspot`, `screen_record`, `reading_mode`, `brightness`, `volume`). Accepts `#RGB`, `#RRGGBB`, or `#AARRGGBB`.
- **Rules:** `spec` is a case-insensitive regex matched against the QS tile `spec`; `state` defaults to `2` (active), or set `"always": true` to color the tile in any state (like Screen Record). Rules override built-in mappings.
- **Discovery:** active tiles with an unknown `spec` are logged once per spec to logcat (`ColorPatch unknown QS spec: ...`) and appended asynchronously to SystemUI's `filesDir/cc_colorpatch_specs.txt` (usually `/data/user_de/0/com.android.systemui/files/cc_colorpatch_specs.txt`). Set `logUnknownSpecs` / `saveDiscoveredSpecs` to `false` to disable. Clearing config resets discovery.
- **Debug:** `"debug": true` logs each QS tile resolution and `setTint` call (`ColorPatch[dbg]`); off by default to avoid hot-path log spam.

## Install

1. Build or download `CC_ColorPatch.apk` (from `dist/` or GitHub Releases).
2. `adb install -r dist/CC_ColorPatch.apk`
3. Enable module **CC Color Patch** (`io.github.ngohtrongtin.colorpatch`) in LSPosed for user `0`.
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

Kotlin / Android Gradle module (not Apktool smali). Entry class: `io.github.ngohtrongtin.colorpatch.ColorPatch` via `assets/xposed_init`.

## Changelog

- **14.3** — Apply QS colors through `Drawable.setTintList` and `ImageView.setImageTintList` as well as integer tint; move unknown-spec file writes off the UI hook; make config refresh monotonic and serialized.
- **14.2** — Migrate application/package identity to `io.github.ngohtrongtin.colorpatch` for LSPosed repository verification.
- **14.1** — Map `gps` spec to Location tint by default; add config-gated `debug` hook logging.
- **14.0** — Hot-reloadable theme config (presets, per-tile colors, regex rules, Settings.Secure or JSON file); one-time unknown spec discovery to logcat / SystemUI's `filesDir`; safer hooks (TTL-guarded `ThreadLocal`, overload checks, per-hook isolation).
- **13.0** — Rebrand to **CC Color Patch**; migrate source from Apktool smali to Kotlin + Gradle. Same hooks and colors as 12.2; package id unchanged.
- **12.2** — Remove hot-path LSPosed log spam.
- **12.1** — Keep volume icon permanently `#277AF7`.
- **12.0** — Module-only (no launcher/updater); declare `xposedscope`.
