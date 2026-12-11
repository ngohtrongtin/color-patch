# CC_HOS1_ColorPatch

LSPosed module **version 8.0** (`versionCode 8`).
Release artifact: **`CC_HOS1_ColorPatch.apk`**.

## What it patches

Only three icon tints remain:

| QS / slider | Condition | Color |
|---|---|---|
| `mute` icon | `QSTile.State.spec == "mute"` and `QSTile.State.state == 2` | Android `#FFFF0000`, displayed `#FF0000` — red |
| Brightness icon | `ImageView.setImageResource`, resource name lowercased contains `brightness` | Android `#FFFF8C00`, displayed `#FF8C00` — dark orange |
| Volume icon | `ImageView.setImageResource`, resource name lowercased contains `volume` | Android `#FF800080`, displayed `#800080` — purple |

Color format is Android **`#AARRGGBB`**; displayed RGB is commonly written **`#RRGGBB`**.

### Explicitly not patched

- WiFi + cellular icons
- WiFi + cellular ON backgrounds
- WiFi / cellular `QSTile.State.spec` aliases
- `QSTile.State.state == 0` / `1`, restricted, disabled or unavailable states
- DND / `quietmode`
- Battery Saver / `batterysaver`
- Battery Saver + DND colors
- Labels, borders, ripple, shadows, status bar, app icons and unrelated QS tiles

Rendered output was tested on MIUI / HyperOS `com.android.systemui` + `miui.systemui.plugin`. No matching LSPosed hook exceptions were observed.

## Hooks

```text
Drawable.setTint(int)
ImageView.setImageResource(int)
QSCardItemIconView.setIcon
QSTileItemIconView.updateIcon
```

`QSCardItemIconView.setIcon` + `QSTileItemIconView.updateIcon` are registered to read `QSTile.State`; actual recoloring for `mute` is applied through `Drawable.setTint`.
Brightness + volume are recolored by `ImageView.setImageResource` resource-name matching, then `Drawable.mutate().setTint(color)`.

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

Release `v8.0` SHA-256:

```text
C2481348C0D45820CF1283CBD0C298436D5015AF77A3B4C10A9358900BADBCF2
```
