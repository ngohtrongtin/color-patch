package local.wificell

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
        // hookAllMethods("setTint") covers int, ColorStateList and BlendMode overloads.
        if (args.isEmpty() || args[0] !is Int) return
        args[0] = pending
    }
}

internal class IconResourceHook : XC_MethodHook() {
    override fun afterHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        if (args.isEmpty()) return
        val resId = args[0] as? Int ?: return
        ColorPatch.tintIconResource(param.thisObject, resId)
    }
}

internal class ImageTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        if (!ColorPatch.isVolumeView(param.thisObject)) return
        val args = param.args ?: return
        if (args.isEmpty()) return
        args[0] = ColorPatch.volumeTintList()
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
        val color = runSafe("tile color") {
            TileColors.replacementColor(param.args?.getOrNull(0))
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
