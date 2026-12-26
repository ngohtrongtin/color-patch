# CC_HOS1_ColorPatch

LSPosed module **version 12.2** (`versionCode 15`).
Release artifact: **`CC_HOS1_ColorPatch.apk`**.

## What it patches

Only twelve icon tints remain:

| QS / slider | Condition | Color |
|---|---|---|
| Cellular icon | `QSTile.State.spec` is `cell`, `cellular`, `mobile`, `mobile_data`; `state == 2` | Android `#FF34C759`, displayed `#34C759` — green |
| WiFi icon | `QSTile.State.spec` is `wifi`, `vowifi1`, `vowifi2`; `state == 2` | Android `#FF277AF7`, displayed `#277AF7` — blue |
| DND icon | `QSTile.State.spec` is `quietmode` or `dnd`; `state == 2` | Android `#FF800080`, displayed `#800080` — purple |
| Flashlight icon | `QSTile.State.spec` is `flashlight` or `flash_light`; `state == 2` | Android `#FFFFC000`, displayed `#FFC000` - darker yellow |
| Location icon | `QSTile.State.spec == "location"` and `state == 2` | Android `#FF34C759`, displayed `#34C759` — green |
| Rotation icon | `QSTile.State.spec` is `rotation`, `rotate`, `autorotate`, `auto_rotate`; `state == 2` | Android `#FFFF0000`, displayed `#FF0000` — red |
| `mute` icon | `QSTile.State.spec == "mute"` and `QSTile.State.state == 2` | Android `#FFFF0000`, displayed `#FF0000` — red |
| Hotspot icon | `QSTile.State.spec == "hotspot"` and `state == 2` | Android `#FF34C759`, displayed `#34C759` — green |
| Screen record icon | `QSTile.State.spec` is `screenrecord`, `screen_record`, or contains `screenrecorder` (custom TileService `custom(com.miui.screenrecorder/.service.QuickService)`); **any state** (always red, even when off) | Android `#FFFF0000`, displayed `#FF0000` — red |
| Reading mode icon | `QSTile.State.spec` is `readingmode`, `reading_mode`, or `papermode`; `state == 2` | Android `#FFFFD60A`, displayed `#FFD60A` — yellow |
| Brightness icon | `ImageView.setImageResource`, resource name lowercased contains `brightness` | Android `#FFFF8C00`, displayed `#FF8C00` — dark orange |
| Volume icon | `ImageView.setImageResource`, resource name lowercased contains `volume` | Android `#FF277AF7`, displayed `#277AF7` — blue |

Color format is Android **`#AARRGGBB`**; displayed RGB is commonly written **`#RRGGBB`**.
Brightness uses `#FFFF8C00` for both normal and automatic modes.
Matching hooks target MIUI / HyperOS `com.android.systemui` + `miui.systemui.plugin`.
Version 12.0 removes the standalone launcher app, update checker (`INTERNET` / `POST_NOTIFICATIONS`), and hide-icon toggle so the module only patches Control Center icon colors, and declares the LSPosed recommended scope properly via `xposedscope` meta-data pointing to `@array/xposed_scope` (`res/values/arrays.xml`).

Version 12.1 locks volume icon tinting permanently to `#FF277AF7` across all volume levels (including muted/low `<10%` states) by hooking `ImageView.setImageTintList` for volume icon views and overriding `MiuiVolumeDialogImpl`'s `mIconTintLight`/`mIconTintDark` tint lists.
Version 12.2 removes per-tile, per-icon, `setTint`, and plugin-query log spam, keeping only the three one-time startup/registration logs.

## Hooks

```text
Drawable.setTint(int)
ImageView.setImageResource(int)
ImageView.setImageTintList(ColorStateList)
MiuiVolumeDialogImpl.updateIconTint
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
```

`QSCardItemIconView.setIcon` + `QSTileItemIconView.updateIcon` are registered to read `QSTile.State`; matching QS icons are recolored through `Drawable.setTint`.
Brightness + volume are recolored by `ImageView.setImageResource` resource-name matching, then `Drawable.mutate().setTint(color)`.

## Recommended Scope

Declared in `AndroidManifest.xml` (`android:name="xposedscope"`, `android:resource="@array/xposed_scope"`) and `res/values/arrays.xml`:

```text
com.android.systemui
miui.systemui.plugin
```

## Install

1. Install `CC_HOS1_ColorPatch.apk`:

```powershell
adb install -r CC_HOS1_ColorPatch.apk
```

2. Enable module **`local.wificell.colorpatch`** in LSPosed for user `0`.
3. Select the recommended scope (`com.android.systemui` and `miui.systemui.plugin`).
4. Restart SystemUI:

```powershell
adb shell "su -c 'killall com.android.systemui'"
```

The module remains named `WiFi Cell Color Patch` in LSPosed; `CC_HOS1_ColorPatch` is the APK / release name. No launcher icon is added to the home screen.

## Build from source

This is an **Apktool Smali** project, not a Gradle project.

```bash
java -jar apktool_3.0.3.jar b -f -o CC_HOS1_ColorPatch_unsigned.apk .
zipalign -f -p 4 CC_HOS1_ColorPatch_unsigned.apk CC_HOS1_ColorPatch_aligned.apk
```

Sign with your own key; no signing key is included:

```bash
java -jar apksigner.jar sign \
  --ks "$KEYSTORE_PATH" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass env:KEYSTORE_PASSWORD \
  --key-pass env:KEY_PASSWORD \
  --out CC_HOS1_ColorPatch.apk \
  CC_HOS1_ColorPatch_aligned.apk
```

Use your own secure keystore and export `KEYSTORE_PASSWORD` + `KEY_PASSWORD`. No private key is included.

## Verify

```bash
java -jar apksigner.jar verify --verbose CC_HOS1_ColorPatch.apk
```

```powershell
(Get-FileHash CC_HOS1_ColorPatch.apk).Hash
```

Release `v12.2` SHA-256:

```text
2B97AFBA1C5C83C075F1568C4AE762E91722577FD6482C4D5A349CA7176F829B
```
