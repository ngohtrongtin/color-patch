package io.github.ngohtrongtin.colorpatch

import android.content.res.ColorStateList
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers

/** Run a block without letting a ROM-specific failure crash SystemUI. */
internal inline fun <T> runSafe(label: String, block: () -> T): T? = try {
    block()
} catch (t: Throwable) {
    XposedBridge.log("ColorPatch [$label] failed: ${t.javaClass.simpleName}: ${t.message}")
    null
}

internal inline fun safeHook(label: String, block: () -> Unit): Boolean =
    runSafe(label, block) != null

internal class DrawableTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val pending = ColorPatch.getPending() ?: return
        val args = param.args ?: return
        if (args.isEmpty()) return
        if (ColorPatch.isDebug()) {
            XposedBridge.log(
                "ColorPatch[dbg] setTint ${param.thisObject.javaClass.simpleName} " +
                    "arg0=${args[0]} pending=#${pending.toUInt().toString(16)} " +
                    "thread=${Thread.currentThread().id}",
            )
        }
        // hookAllMethods("setTint") covers int, ColorStateList and BlendMode overloads.
        if (args.isEmpty() || args[0] !is Int) return
        args[0] = pending
    }
}

internal class DrawableTintListHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        if (args.isEmpty()) return

        val pending = ColorPatch.getPending()
        if (pending != null && (args[0] == null || args[0] is ColorStateList)) {
            args[0] = ColorStateList.valueOf(pending)
        }

        if (ColorPatch.isDebug()) {
            val default = (args[0] as? ColorStateList)?.defaultColor
            val hex = default?.let { "#${it.toUInt().toString(16)}" } ?: "null"
            XposedBridge.log(
                "ColorPatch[dbg] setTintList ${param.thisObject.javaClass.simpleName} " +
                    "default=$hex thread=${Thread.currentThread().id}",
            )
        }
    }
}

internal class IconResourceHook : XC_MethodHook() {
    override fun afterHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        if (args.isEmpty()) return
        val resId = args[0] as? Int ?: return
        if (ColorPatch.isDebug()) {
            val entry = runSafe("dbg res name") {
                param.thisObject.javaClass.simpleName + ":" +
                    (param.thisObject as? android.widget.ImageView)
                        ?.resources?.getResourceEntryName(resId)
            }
            XposedBridge.log(
                "ColorPatch[dbg] setImageResource $entry thread=${Thread.currentThread().id}",
            )
        }
        ColorPatch.tintIconResource(param.thisObject, resId)
    }
}

internal class ImageTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        if (args.isEmpty()) return

        val pending = ColorPatch.getPending()
        if (pending != null && (args[0] == null || args[0] is ColorStateList)) {
            args[0] = ColorStateList.valueOf(pending)
            return
        }

        if (ColorPatch.isVolumeView(param.thisObject)) {
            args[0] = ColorPatch.volumeTintList()
        }
    }
}

internal class PluginClassLoaderHook : XC_MethodHook() {
    override fun afterHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        if (args.isEmpty()) return
        val pluginInfo = args[0] ?: return
        val packageName = runSafe("plugin info") {
            XposedHelpers.getObjectField(pluginInfo, "packageName") as? String
        } ?: return
        if (packageName != "miui.systemui.plugin") return
        val classLoader = param.result as? ClassLoader ?: return
        ColorPatch.registerQs(classLoader)
    }
}

internal class QSMethodHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        // Always overwrite PENDING, including with null, so an exception in a
        // previous call can never leak a color into the next setTint on this thread.
        val arg = param.args?.getOrNull(0)
        val color = runSafe("tile color") {
            TileColors.replacementColor(arg)
        }
        if (ColorPatch.isDebug()) {
            XposedBridge.log(
                "ColorPatch[dbg] QS ${param.method.name} ${TileColors.describe(arg)} " +
                    "color=${color?.let { "#${it.toUInt().toString(16)}" }} " +
                    "thread=${Thread.currentThread().id}",
            )
        }
        ColorPatch.setPending(color)
    }

    override fun afterHookedMethod(param: MethodHookParam) {
        ColorPatch.clearPending()
    }
}

internal class VolumeDialogTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val dialog = param.thisObject ?: return
        val tint = ColorPatch.volumeTintList()
        runSafe("volume dialog tint") {
            XposedHelpers.setObjectField(dialog, "mIconTintLight", tint)
            XposedHelpers.setObjectField(dialog, "mIconTintDark", tint)
        }
    }
}
