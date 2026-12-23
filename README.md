# CC_HOS1_ColorPatch

LSPosed module **version 11.1** (`versionCode 12`).
Release artifact: **`CC_HOS1_ColorPatch.apk`**.

## What it patches

Only twelve icon tints remain:

| QS / slider | Condition | Color |
|---|---|---|
| Cellular icon | `QSTile.State.spec` is `cell`, `cellular`, `mobile`, `mobile_data`; `state == 2` | Android `#FF34C759`, displayed `#34C759` â€” green |
| WiFi icon | `QSTile.State.spec` is `wifi`, `vowifi1`, `vowifi2`; `state == 2` | Android `#FF277AF7`, displayed `#277AF7` â€” blue |
| DND icon | `QSTile.State.spec` is `quietmode` or `dnd`; `state == 2` | Android `#FF800080`, displayed `#800080` â€” purple |
| Flashlight icon | `QSTile.State.spec` is `flashlight` or `flash_light`; `state == 2` | Android `#FFFFC000`, displayed `#FFC000` - darker yellow |
| Location icon | `QSTile.State.spec == "location"` and `state == 2` | Android `#FF34C759`, displayed `#34C759` â€” green |
| Rotation icon | `QSTile.State.spec` is `rotation`, `rotate`, `autorotate`, `auto_rotate`; `state == 2` | Android `#FFFF0000`, displayed `#FF0000` â€” red |
| `mute` icon | `QSTile.State.spec == "mute"` and `QSTile.State.state == 2` | Android `#FFFF0000`, displayed `#FF0000` â€” red |
| Hotspot icon | `QSTile.State.spec == "hotspot"` and `state == 2` | Android `#FF34C759`, displayed `#34C759` â€” green |
| Screen record icon | `QSTile.State.spec` is `screenrecord`, `screen_record`, or contains `screenrecorder` (custom TileService `custom(com.miui.screenrecorder/.service.QuickService)`); **any state** (always red, even when off) | Android `#FFFF0000`, displayed `#FF0000` â€” red |
| Reading mode icon | `QSTile.State.spec` is `readingmode`, `reading_mode`, or `papermode`; `state == 2` | Android `#FFFFD60A`, displayed `#FFD60A` â€” yellow |
| Brightness icon | `ImageView.setImageResource`, resource name lowercased contains `brightness`, not auto | Android `#FFFF8C00`, displayed `#FF8C00` â€” dark orange |
| Volume icon | `ImageView.setImageResource`, resource name lowercased contains `volume` | Android `#FF277AF7`, displayed `#277AF7` â€” blue |

Color format is Android **`#AARRGGBB`**; displayed RGB is commonly written **`#RRGGBB`**.
Brightness uses `#FFFF8C00` for both normal and automatic modes.
Matching hooks target MIUI / HyperOS `com.android.systemui` + `miui.systemui.plugin`. Source + APK checks are verified; rendered output for existing hooks was tested on a connected phone. Matching + `Drawable.setTint` for the v7.0 feature set was verified on a Redmi Note 11 (HyperOS) for `wifi`, `cell`, `rotation`, `brightness`, `volume`, `hotspot`, `screen record` and `reading mode` (`papermode`); rendered screenshot verification was attempted but `screencap` returned blank for the control center.

## Hooks

```text
Drawable.setTint(int)
ImageView.setImageResource(int)
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
```

`QSCardItemIconView.setIcon` + `QSTileItemIconView.updateIcon` are registered to read `QSTile.State`; matching QS icons are recolored through `Drawable.setTint`.
Brightness + volume are recolored by `ImageView.setImageResource` resource-name matching, then `Drawable.mutate().setTint(color)`.

## Update checker

The module includes an update checker:

- `UpdateActivity` (launcher icon **WiFi Cell Color Patch**): shows the installed version, a **Kiá»ƒm tra cáº­p nháº­t** button and a **Má»Ÿ GitHub** button.
- On open it queries:

```text
https://api.github.com/repos/ngohtrongtin/color-patch/releases/latest
```

- It parses the GitHub release tag and compares its major number with the installed versionName major. If the GitHub API fails (network or rate limit), it falls back to parsing the releases.atom feed.
- If the remote version is newer, it also posts a notification that opens the release page.
- Permissions: `INTERNET` and `POST_NOTIFICATIONS` (grant notification permission in Settings; the Activity does not request it).
- Custom launcher icon (`ic_launcher`).
- **Hide icon launcher**: a checkbox in the Activity toggles the `LauncherAlias` activity-alias via `PackageManager.setComponentEnabledSetting` (checked = hidden). Reopen with `adb shell am start -n local.wificell.colorpatch/local.wificell.update.UpdateActivity` and uncheck it if hidden.
- Update installs require the same signing key; this build is signed with the local debug key.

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

Release `v11.1` SHA-256:

```text
08C1A6A1C335155AC6A3DA211B8883CCB5A365B509128482C2E40AFD285B3111
```


