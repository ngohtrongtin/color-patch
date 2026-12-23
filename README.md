# CC_HOS1_ColorPatch

LSPosed module **version 7.0** (`versionCode 7`).
Release artifact: **`CC_HOS1_ColorPatch.apk`**.

Release numbering was restarted: `v1.0`-`v7.0` replace the former `v8.0`-`v14.0` releases. `v7.0` contains the same patches as the former `v14.0`.

## What it patches

Only thirteen icon tints remain:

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
| Brightness icon | `ImageView.setImageResource`, resource name lowercased contains `brightness`, not auto | Android `#FFFF8C00`, displayed `#FF8C00` — dark orange |
| Auto brightness icon | resource name lowercased contains `auto` + `brightness`, checked first; or matching brightness icon when `screen_brightness_mode == 1` | Android `#FFFF9500`, displayed `#FF9500` |
| Volume icon | `ImageView.setImageResource`, resource name lowercased contains `volume` | Android `#FF277AF7`, displayed `#277AF7` — blue |

Color format is Android **`#AARRGGBB`**; displayed RGB is commonly written **`#RRGGBB`**.
Requested `fff9500` has only seven hex digits; the module uses valid **`#FFFF9500`**, displayed `#FF9500`.
Matching hooks target MIUI / HyperOS `com.android.systemui` + `miui.systemui.plugin`. Source + APK checks are verified; rendered output for existing hooks was tested on a connected phone. Matching + `Drawable.setTint` for the v7.0 feature set was verified on a Redmi Note 11 (HyperOS) for `wifi`, `cell`, `rotation`, `brightness`, `volume`, `hotspot`, `screen record` and `reading mode` (`papermode`); rendered screenshot verification was attempted but `screencap` returned blank for the control center.

## Hooks

```text
Drawable.setTint(int)
ImageView.setImageResource(int)
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
```

`QSCardItemIconView.setIcon` + `QSTileItemIconView.updateIcon` are registered to read `QSTile.State`; matching QS icons are recolored through `Drawable.setTint`.
Brightness + auto brightness + volume are recolored by `ImageView.setImageResource` resource-name matching, then `Drawable.mutate().setTint(color)`.

## Install

1. Install `CC_HOS1_ColorPatch.apk`:

```powershell
adb install -r CC_HOS1_ColorPatch.apk
```

2. Enable module **`local.wificell.colorpatch`** in LSPosed for user `0`.
3. Enable scope:

```text
com.android.systemui
miui.systemui.plugin
```

4. Restart SystemUI:

```powershell
adb shell "su -c 'killall com.android.systemui'"
```

The app itself remains named `WiFi Cell Color Patch`; `CC_HOS1_ColorPatch` is the APK / release name.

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

Use your own secure keystore and export `KEYSTORE_PASSWORD` + `KEY_PASSWORD`. No private key is included. Release APKs in GitHub Releases are built with a temporary test key unless otherwise noted.

## Verify

```bash
java -jar apksigner.jar verify --verbose CC_HOS1_ColorPatch.apk
```

```powershell
(Get-FileHash CC_HOS1_ColorPatch.apk).Hash
```

Release `v7.0` SHA-256:

```text
27F444EFBF79B0573A08F4958F8AC75E651FD0BB2CE2615FFDEFD97A3E9D9A33
```
