package local.wificell

import de.robv.android.xposed.XposedHelpers

/** Maps QS tile state to Control Center icon tint colors. */
internal object TileColors {
    const val CELLULAR = 0xFF34C759.toInt()
    const val WIFI = 0xFF277AF7.toInt()
    const val DND = 0xFF800080.toInt()
    const val FLASHLIGHT = 0xFFFFC000.toInt()
    const val LOCATION = 0xFF34C759.toInt()
    const val ROTATION = 0xFFFF0000.toInt()
    const val MUTE = 0xFFFF0000.toInt()
    const val HOTSPOT = 0xFF34C759.toInt()
    const val SCREEN_RECORD = 0xFFFF0000.toInt()
    const val READING_MODE = 0xFFFFD60A.toInt()
    const val BRIGHTNESS = 0xFFFF8C00.toInt()
    const val VOLUME = 0xFF277AF7.toInt()

    private val CELLULAR_SPECS = setOf("cell", "cellular", "mobile", "mobile_data")
    private val WIFI_SPECS = setOf("wifi", "vowifi1", "vowifi2")
    private val DND_SPECS = setOf("quietmode", "dnd")
    private val FLASHLIGHT_SPECS = setOf("flashlight", "flash_light")
    private val ROTATION_SPECS = setOf("rotation", "rotate", "autorotate", "auto_rotate")
    private val READING_SPECS = setOf("readingmode", "reading_mode", "papermode")

    fun replacementColor(state: Any?): Int? {
        if (state == null) return null

        val spec = XposedHelpers.getObjectField(state, "spec") as String?

        // Screen record: always red, even when the tile is off.
        if (spec != null && (
                spec == "screenrecord" ||
                    spec == "screen_record" ||
                    spec.contains("screenrecorder")
                )
        ) {
            return SCREEN_RECORD
        }

        val tileState = XposedHelpers.getIntField(state, "state")
        if (tileState != 2 || spec == null) return null

        return when {
            spec in CELLULAR_SPECS -> CELLULAR
            spec in WIFI_SPECS -> WIFI
            spec in DND_SPECS -> DND
            spec in FLASHLIGHT_SPECS -> FLASHLIGHT
            spec == "location" -> LOCATION
            spec in ROTATION_SPECS -> ROTATION
            spec == "mute" -> MUTE
            spec == "hotspot" -> HOTSPOT
            spec in READING_SPECS -> READING_MODE
            else -> null
        }
    }
}
