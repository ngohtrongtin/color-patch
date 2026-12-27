package local.wificell

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers

internal class DrawableTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val pending = ColorPatch.getPending() ?: return
        param.args[0] = pending
    }
}

internal class IconResourceHook : XC_MethodHook() {
    override fun afterHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        val resId = args[0] as? Int ?: return
        ColorPatch.tintIconResource(param.thisObject, resId)
    }
}

internal class ImageTintHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        if (!ColorPatch.isVolumeView(param.thisObject)) return
        val args = param.args ?: return
        args[0] = ColorPatch.volumeTintList()
    }
}

internal class PluginClassLoaderHook : XC_MethodHook() {
    override fun afterHookedMethod(param: MethodHookParam) {
        val args = param.args ?: return
        val pluginInfo = args[0] ?: return
        val packageName = XposedHelpers.getObjectField(pluginInfo, "packageName") as? String
        if (packageName != "miui.systemui.plugin") return
        val classLoader = param.result as? ClassLoader ?: return
        ColorPatch.registerQs(classLoader)
    }
}

internal class QSMethodHook : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        val color = TileColors.replacementColor(param.args[0])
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
        XposedHelpers.setObjectField(dialog, "mIconTintLight", tint)
        XposedHelpers.setObjectField(dialog, "mIconTintDark", tint)
    }
}
