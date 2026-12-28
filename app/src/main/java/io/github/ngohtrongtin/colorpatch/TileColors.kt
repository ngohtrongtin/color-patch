package io.github.ngohtrongtin.colorpatch

import de.robv.android.xposed.XposedHelpers
import java.util.Locale

/** Maps QS tile state to Control Center icon tint colors (config-driven). */
internal object TileColors {

    private val SPEC_TO_KEY: Map<String, String> = mapOf(
        "cell" to "cellular",
        "cellular" to "cellular",
        "mobile" to "cellular",
        "mobile_data" to "cellular",
        "wifi" to "wifi",
        "vowifi1" to "wifi",
        "vowifi2" to "wifi",
        "quietmode" to "dnd",
        "dnd" to "dnd",
        "flashlight" to "flashlight",
        "flash_light" to "flashlight",
        "location" to "location",
        "gps" to "location",
        "rotation" to "rotation",
        "rotate" to "rotation",
        "autorotate" to "rotation",
        "auto_rotate" to "rotation",
        "mute" to "mute",
        "hotspot" to "hotspot",
        "readingmode" to "reading_mode",
        "reading_mode" to "reading_mode",
        "papermode" to "reading_mode",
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
        val lower = spec.lowercase(Locale.ROOT)
        if (lower == "screenrecord" || lower == "screen_record" ||
            lower.contains("screenrecorder")
        ) {
            return PatchConfig.color("screen_record")
        }

        if (tileState != 2) return null

        val key = SPEC_TO_KEY[lower]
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
