package local.wificell

import android.app.Application
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.widget.ImageView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.Collections
import java.util.WeakHashMap

/**
 * LSPosed entry: recolors HyperOS / MIUI Control Center icons in SystemUI.
 * Package identity remains [local.wificell.colorpatch] for upgrade continuity.
 */
class ColorPatch : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") return

        val cl = lpparam.classLoader

        safeHook("Application.onCreate") {
            XposedHelpers.findAndHookMethod(
                Application::class.java,
                "onCreate",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        runSafe("attach context") {
                            PatchConfig.attach(param.thisObject as? Context)
                        }
                    }
                },
            )
        }
        safeHook("Drawable.setTint") {
            XposedBridge.hookAllMethods(Drawable::class.java, "setTint", DrawableTintHook())
        }
        safeHook("Drawable.setTintList (debug)") {
            XposedBridge.hookAllMethods(Drawable::class.java, "setTintList", DebugTintListHook())
        }
        safeHook("ImageView.setImageResource") {
            XposedBridge.hookAllMethods(ImageView::class.java, "setImageResource", IconResourceHook())
        }
        safeHook("ImageView.setImageTintList") {
            XposedBridge.hookAllMethods(ImageView::class.java, "setImageTintList", ImageTintHook())
        }
        safeHook("PluginInstance.Factory.getClassLoader") {
            val factory = XposedHelpers.findClass(
                "com.android.systemui.shared.plugins.PluginInstance\$Factory",
                cl,
            )
            XposedBridge.hookAllMethods(factory, "getClassLoader", PluginClassLoaderHook())
        }

        XposedBridge.log(
            "ColorPatch loaded in com.android.systemui; waiting for miui.systemui.plugin ClassLoader",
        )
    }

    companion object {
        private const val PENDING_TTL_MS = 2_000L

        private class Pending(val color: Int, val expiresAtMs: Long)

        private val PENDING = ThreadLocal<Pending?>()
        private val VOLUME_VIEWS: MutableMap<Any, Boolean> =
            Collections.synchronizedMap(WeakHashMap())

        @Volatile
        private var hookedQs = false

        @Volatile
        private var debug = false

        fun setDebug(enabled: Boolean) {
            debug = enabled
        }

        fun isDebug(): Boolean = debug

        fun registerQs(pluginCl: ClassLoader?) {
            if (pluginCl == null || hookedQs) return

            var registered = 0

            if (safeHook("QSCardItemIconView.setIcon") {
                val cardIcon = XposedHelpers.findClass(
                    "miui.systemui.controlcenter.qs.tileview.QSCardItemIconView",
                    pluginCl,
                )
                XposedBridge.hookAllMethods(cardIcon, "setIcon", QSMethodHook())
            }) registered++

            if (safeHook("QSTileItemIconView.updateIcon") {
                val tileIcon = XposedHelpers.findClass(
                    "miui.systemui.controlcenter.qs.tileview.QSTileItemIconView",
                    pluginCl,
                )
                XposedBridge.hookAllMethods(tileIcon, "updateIcon", QSMethodHook())
            }) registered++

            val volumeDialog = runSafe("find volume dialog") {
                XposedHelpers.findClassIfExists(
                    "com.android.systemui.miui.volume.MiuiVolumeDialogImpl",
                    pluginCl,
                )
            }
            if (volumeDialog != null && safeHook("MiuiVolumeDialogImpl.updateIconTint") {
                XposedBridge.hookAllMethods(volumeDialog, "updateIconTint", VolumeDialogTintHook())
            }) registered++

            if (registered == 0) {
                XposedBridge.log("ColorPatch QS hooks: none registered (incompatible plugin?)")
                return
            }

            hookedQs = true
            XposedBridge.log("ColorPatch QS hooks registered ($registered) with plugin ClassLoader")
        }

        fun setPending(color: Int?) {
            if (color == null) {
                PENDING.remove()
            } else {
                PENDING.set(Pending(color, System.currentTimeMillis() + PENDING_TTL_MS))
            }
        }

        fun getPending(): Int? {
            val pending = PENDING.get() ?: return null
            if (System.currentTimeMillis() > pending.expiresAtMs) {
                PENDING.remove()
                return null
            }
            return pending.color
        }

        fun clearPending() {
            PENDING.remove()
        }

        fun markVolumeView(view: Any?) {
            if (view != null) VOLUME_VIEWS[view] = true
        }

        fun isVolumeView(view: Any?): Boolean =
            view != null && VOLUME_VIEWS.containsKey(view)

        fun volumeTintList(): ColorStateList = PatchConfig.volumeTintList()

        fun tintIconResource(viewObj: Any?, resId: Int) {
            if (viewObj == null || resId == 0) return
            val view = viewObj as? ImageView ?: return

            val name = runSafe("resource name") {
                view.resources.getResourceEntryName(resId).lowercase()
            } ?: return

            val color = when {
                name.contains("brightness") -> TileColors.brightnessColor()
                name.contains("volume") -> {
                    markVolumeView(view)
                    val tint = volumeTintList()
                    runSafe("volume view tint") { view.imageTintList = tint }
                    TileColors.volumeColor()
                }
                else -> return
            }

            runSafe("icon tint") { view.drawable?.mutate()?.setTint(color) }
        }
    }
}
