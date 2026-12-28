package io.github.ngohtrongtin.colorpatch

import android.content.Context
import android.content.res.ColorStateList
import android.os.SystemClock
import android.provider.Settings
import de.robv.android.xposed.XposedBridge
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.regex.Pattern

/**
 * Hot-reloadable theme configuration for CC Color Patch.
 *
 * Sources (highest priority first):
 *  1. Settings.Secure["cc_colorpatch_config"]  (adb shell settings put secure ...)
 *  2. SystemUI filesDir/cc_colorpatch.json     (adb root push ...)
 *  3. Built-in preset "default"
 *
 * /data/local/tmp is intentionally not used: SELinux denies system_app access
 * to shell_data_file on HyperOS.
 *
 * No SystemUI restart is needed: the file mtime / secure setting is polled on
 * tile updates at most once every [RELOAD_INTERVAL_MS].
 */
internal object PatchConfig {

    private const val SETTINGS_KEY = "cc_colorpatch_config"
    private const val CONFIG_NAME = "cc_colorpatch.json"
    private const val SPECS_NAME = "cc_colorpatch_specs.txt"
    private const val RELOAD_INTERVAL_MS = 1500L
    private const val MAX_SEEN_SPECS = 128

    internal data class Rule(
        val spec: Pattern,
        val color: Int,
        val state: Int?,
        val always: Boolean,
    )

    internal data class Config(
        val colors: Map<String, Int>,
        val rules: List<Rule> = emptyList(),
        val logUnknownSpecs: Boolean = true,
        val saveDiscoveredSpecs: Boolean = true,
        val debug: Boolean = false,
        val source: String = "default",
    )

    private val DEFAULT_COLORS: Map<String, Int> = linkedMapOf(
        "cellular" to 0xFF34C759.toInt(),
        "wifi" to 0xFF277AF7.toInt(),
        "dnd" to 0xFF800080.toInt(),
        "flashlight" to 0xFFFFC000.toInt(),
        "location" to 0xFF34C759.toInt(),
        "rotation" to 0xFFFF0000.toInt(),
        "mute" to 0xFFFF0000.toInt(),
        "hotspot" to 0xFF34C759.toInt(),
        "screen_record" to 0xFFFF0000.toInt(),
        "reading_mode" to 0xFFFFD60A.toInt(),
        "brightness" to 0xFFFF8C00.toInt(),
        "volume" to 0xFF277AF7.toInt(),
    )

    private val PRESETS: Map<String, Map<String, Int>> = mapOf(
        "default" to DEFAULT_COLORS,
        "mono" to DEFAULT_COLORS + mapOf(
            "cellular" to 0xFF277AF7.toInt(),
            "dnd" to 0xFF277AF7.toInt(),
            "flashlight" to 0xFF277AF7.toInt(),
            "location" to 0xFF277AF7.toInt(),
            "hotspot" to 0xFF277AF7.toInt(),
            "reading_mode" to 0xFF277AF7.toInt(),
            "brightness" to 0xFF277AF7.toInt(),
        ),
        "material" to mapOf(
            "cellular" to 0xFF386A20.toInt(),
            "wifi" to 0xFF1B6EF3.toInt(),
            "dnd" to 0xFF7D5260.toInt(),
            "flashlight" to 0xFF9A7C00.toInt(),
            "location" to 0xFF386A20.toInt(),
            "rotation" to 0xFFB3261E.toInt(),
            "mute" to 0xFFB3261E.toInt(),
            "hotspot" to 0xFF386A20.toInt(),
            "screen_record" to 0xFFB3261E.toInt(),
            "reading_mode" to 0xFF8A6D00.toInt(),
            "brightness" to 0xFF7D5260.toInt(),
            "volume" to 0xFF6750A4.toInt(),
        ),
        "neon" to mapOf(
            "cellular" to 0xFF00FF9C.toInt(),
            "wifi" to 0xFF00D4FF.toInt(),
            "dnd" to 0xFFC77DFF.toInt(),
            "flashlight" to 0xFFFFE600.toInt(),
            "location" to 0xFF00FF9C.toInt(),
            "rotation" to 0xFFFF2E63.toInt(),
            "mute" to 0xFFFF2E63.toInt(),
            "hotspot" to 0xFF00FF9C.toInt(),
            "screen_record" to 0xFFFF2E63.toInt(),
            "reading_mode" to 0xFFFFEA00.toInt(),
            "brightness" to 0xFFFF5E00.toInt(),
            "volume" to 0xFF00D4FF.toInt(),
        ),
    )

    @Volatile private var config: Config = Config(DEFAULT_COLORS)
    @Volatile private var volumeTintList: ColorStateList =
        ColorStateList.valueOf(DEFAULT_COLORS.getValue("volume"))

    @Volatile private var appContext: Context? = null
    @Volatile private var lastCheckMs = 0L
    private val refreshLock = Any()
    private var lastFingerprint = ""
    private val seenSpecs = HashSet<String>()
    private val discoveryExecutor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "CC-Patch-discovery").apply { isDaemon = true }
    }

    fun attach(context: Context?) {
        val ctx = context?.applicationContext ?: return
        appContext = ctx
        lastCheckMs = -RELOAD_INTERVAL_MS
        refreshIfChanged()
    }

    fun current(): Config {
        refreshIfChanged()
        return config
    }

    fun color(key: String): Int =
        current().colors[key] ?: DEFAULT_COLORS[key] ?: DEFAULT_COLORS.getValue("wifi")

    fun volumeTintList(): ColorStateList {
        refreshIfChanged()
        return volumeTintList
    }

    /** Log and persist each unknown active QS spec at most once per config epoch. */
    fun recordUnknownSpec(spec: String, state: Int) {
        val cfg = config
        if (!cfg.logUnknownSpecs && !cfg.saveDiscoveredSpecs) return
        val key = spec.lowercase(Locale.ROOT)
        synchronized(seenSpecs) {
            if (seenSpecs.size >= MAX_SEEN_SPECS || !seenSpecs.add(key)) return
        }
        if (cfg.logUnknownSpecs) safeHook("discover spec") {
            XposedBridge.log("ColorPatch unknown QS spec: $spec (state=$state)")
        }
        if (cfg.saveDiscoveredSpecs) {
            val safeSpec = spec.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ')
            runSafe("queue spec") {
                discoveryExecutor.execute {
                    val specsFile = appFile(SPECS_NAME)
                    if (specsFile != null) {
                        runSafe("save spec") {
                            specsFile.appendText("$safeSpec\t$state\n")
                        }
                    }
                }
            }
        }
    }

    private fun appFile(name: String): File? = try {
        appContext?.filesDir?.let { File(it, name) }
    } catch (_: Throwable) {
        null
    }

    private fun refreshIfChanged() {
        if (SystemClock.elapsedRealtime() - lastCheckMs < RELOAD_INTERVAL_MS) return
        synchronized(refreshLock) {
            val nowMs = SystemClock.elapsedRealtime()
            if (nowMs - lastCheckMs < RELOAD_INTERVAL_MS) return
            lastCheckMs = nowMs

            val fp = safeFingerprint() ?: return
            if (fp == lastFingerprint) return
            lastFingerprint = fp

            val next = runSafe("config load") {
                val settings = readSettings()
                val privateConfig = appFile(CONFIG_NAME)
                when {
                    !settings.isNullOrBlank() -> loadFrom(settings, "settings")
                    privateConfig?.isFile == true -> loadFrom(privateConfig.readText(Charsets.UTF_8), "app-files")
                    else -> Config(DEFAULT_COLORS)
                }
            } ?: Config(DEFAULT_COLORS, source = "fallback")

            config = next
            ColorPatch.setDebug(next.debug)
            volumeTintList = ColorStateList.valueOf(next.colors["volume"] ?: DEFAULT_COLORS.getValue("volume"))
            synchronized(seenSpecs) { seenSpecs.clear() }
            XposedBridge.log(
                "ColorPatch config loaded (source=${next.source}, rules=${next.rules.size})",
            )
        }
    }

    private fun safeFingerprint(): String? = try {
        val s = readSettings()
        val privateConfig = appFile(CONFIG_NAME)
        val f = if (privateConfig?.isFile == true) {
            "app:${privateConfig.lastModified()}:${privateConfig.length()}"
        } else {
            "none"
        }
        "${s.orEmpty()}|$f"
    } catch (_: Throwable) {
        null
    }

    private fun readSettings(): String? = try {
        val ctx = appContext ?: return null
        Settings.Secure.getString(ctx.contentResolver, SETTINGS_KEY)
    } catch (_: Throwable) {
        null
    }

    /** Accepts either a full JSON config or a bare preset name (e.g. "neon"). */
    private fun loadFrom(text: String, source: String): Config {
        val trimmed = text.trim()
        if (!trimmed.startsWith("{")) {
            val preset = trimmed.lowercase(Locale.ROOT)
            if (preset in PRESETS) return Config(PRESETS.getValue(preset), source = "$source:$preset")
        }
        return parse(trimmed, source)
    }

    private fun parse(jsonText: String, source: String): Config {
        val json = JSONObject(jsonText)
        val preset = json.optString("preset", "default").lowercase(Locale.ROOT)
        val colors = LinkedHashMap(PRESETS[preset] ?: DEFAULT_COLORS)

        json.optJSONObject("colors")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val argb = parseColor(obj.opt(k)) ?: continue
                colors[normalizeKey(k)] = argb
            }
        }

        val rules = ArrayList<Rule>()
        json.optJSONArray("rules")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val spec = o.optString("spec", "")
                val color = parseColor(o.opt("color")) ?: continue
                val pattern = try {
                    Pattern.compile(spec, Pattern.CASE_INSENSITIVE)
                } catch (_: Throwable) {
                    continue
                }
                val always = o.optBoolean("always", false)
                val state = if (always) null else o.optInt("state", 2)
                rules.add(Rule(pattern, color, state, always))
            }
        }

        return Config(
            colors = colors,
            rules = rules,
            logUnknownSpecs = json.optBoolean("logUnknownSpecs", true),
            saveDiscoveredSpecs = json.optBoolean("saveDiscoveredSpecs", true),
            debug = json.optBoolean("debug", false),
            source = if (json.has("preset")) "$source:$preset" else source,
        )
    }

    private fun normalizeKey(key: String): String =
        key.trim().lowercase(Locale.ROOT).replace('-', '_').replace(' ', '_')

    private fun parseColor(value: Any?): Int? = try {
        when (value) {
            is Int -> value
            is Number -> value.toInt()
            is String -> parseHex(value.trim().removePrefix("#"))
            else -> null
        }
    } catch (_: Throwable) {
        null
    }

    private fun parseHex(input: String): Int? {
        var hex = input
        if (hex.length == 3) hex = hex.map { "$it$it" }.joinToString("")
        if (hex.length == 6) hex = "FF$hex"
        if (hex.length != 8) return null
        return hex.toLong(16).toInt()
    }
}
