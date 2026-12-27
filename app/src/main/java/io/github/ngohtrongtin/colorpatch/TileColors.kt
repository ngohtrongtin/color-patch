package io.github.ngohtrongtin.colorpatch

import de.robv.android.xposed.XposedHelpers

/** Maps QS tile state to Control Center icon tint colors (config-driven). */
internal object TileColors {

    private val CELLULAR_SPECS = setOf("cell", "cellular", "mobile", "mobile_data")
    private val WIFI_SPECS = setOf("wifi", "vowifi1", "vowifi2")
    private val DND_SPECS = setOf("quietmode", "dnd")
    private val FLASHLIGHT_SPECS = setOf("flashlight", "flash_light")
    private val ROTATION_SPECS = setOf("rotation", "rotate", "autorotate", "auto_rotate")
    private val READING_SPECS = setOf("readingmode", "reading_mode", "papermode")
    private val LOCATION_SPECS = setOf("location", "gps")

    private val SPEC_TO_KEY: List<Pair<Set<String>, String>> = listOf(
        CELLULAR_SPECS to "cellular",
        WIFI_SPECS to "wifi",
        DND_SPECS to "dnd",
        FLASHLIGHT_SPECS to "flashlight",
        LOCATION_SPECS to "location",
        ROTATION_SPECS to "rotation",
        setOf("mute") to "mute",
        setOf("hotspot") to "hotspot",
        READING_SPECS to "reading_mode",
    )

    fun replacementColor(state: Any?): Int? {
        val cfg = PatchConfig.current()
        val spec = runSafe("tile spec") {
            XposedHelpers.getObjectField(state, "spec") as String?
        } ?: return null
        val tileState = runSafe("tile state") {
            XposedHelpers.getIntField(state, "state")
        } ?: return null

        // User rules take priority over built-in mappings.
        for (rule in cfg.rules) {
            if ((rule.always || rule.state == null || rule.state == tileState) &&
                rule.spec.matcher(spec).find()
            ) {
                return rule.color
            }
        }

        // Screen record: always red, even when the tile is off.
        val lower = spec.lowercase()
        if (lower == "screenrecord" || lower == "screen_record" ||
            lower.contains("screenrecorder")
        ) {
            return PatchConfig.color("screen_record")
        }

        if (tileState != 2) return null

        val key = SPEC_TO_KEY.firstOrNull { (specs, _) -> spec in specs }?.second
        if (key == null) {
            PatchConfig.recordUnknownSpec(spec, tileState)
            return null
        }
        return PatchConfig.color(key)
    }

    fun describe(state: Any?): String {
        val spec = runSafe("debug spec") { XposedHelpers.getObjectField(state, "spec") as String? }
        val value = runSafe("debug state") { XposedHelpers.getIntField(state, "state") }
        return "spec=$spec state=$value"
    }

    fun brightnessColor(): Int = PatchConfig.color("brightness")
    fun volumeColor(): Int = PatchConfig.color("volume")
}
