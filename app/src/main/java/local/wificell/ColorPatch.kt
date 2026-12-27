package local.wificell

import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.widget.ImageView
import de.robv.android.xposed.IXposedHookLoadPackage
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

        XposedBridge.hookAllMethods(Drawable::class.java, "setTint", DrawableTintHook())
        XposedBridge.hookAllMethods(ImageView::class.java, "setImageResource", IconResourceHook())
        XposedBridge.hookAllMethods(ImageView::class.java, "setImageTintList", ImageTintHook())

        val factory = XposedHelpers.findClass(
            "com.android.systemui.shared.plugins.PluginInstance\$Factory",
            cl,
        )
        XposedBridge.hookAllMethods(factory, "getClassLoader", PluginClassLoaderHook())

        XposedBridge.log(
            "ColorPatch loaded in com.android.systemui; waiting for miui.systemui.plugin ClassLoader",
        )
    }

    companion object {
        private val PENDING = ThreadLocal<Int?>()
        private val VOLUME_TINT_LIST = ColorStateList.valueOf(TileColors.VOLUME)
        private val VOLUME_VIEWS: MutableMap<Any, Boolean> =
            Collections.synchronizedMap(WeakHashMap())

        @Volatile
        private var hookedQs = false

        fun registerQs(pluginCl: ClassLoader?) {
            if (pluginCl == null || hookedQs) return

            val cardIcon = XposedHelpers.findClass(
                "miui.systemui.controlcenter.qs.tileview.QSCardItemIconView",
                pluginCl,
            )
            XposedBridge.hookAllMethods(cardIcon, "setIcon", QSMethodHook())

            val tileIcon = XposedHelpers.findClass(
                "miui.systemui.controlcenter.qs.tileview.QSTileItemIconView",
                pluginCl,
            )
            XposedBridge.hookAllMethods(tileIcon, "updateIcon", QSMethodHook())

            val volumeDialog = XposedHelpers.findClassIfExists(
                "com.android.systemui.miui.volume.MiuiVolumeDialogImpl",
                pluginCl,
            )
            if (volumeDialog != null) {
                XposedBridge.hookAllMethods(volumeDialog, "updateIconTint", VolumeDialogTintHook())
                XposedBridge.log("ColorPatch volume dialog icon tint hook registered")
            }

            hookedQs = true
            XposedBridge.log("ColorPatch QS hooks registered with plugin ClassLoader")
        }

        fun setPending(color: Int?) {
            PENDING.set(color)
        }

        fun getPending(): Int? = PENDING.get()

        fun clearPending() {
            PENDING.remove()
        }

        fun markVolumeView(view: Any?) {
            if (view != null) VOLUME_VIEWS[view] = true
        }

        fun isVolumeView(view: Any?): Boolean =
            view != null && VOLUME_VIEWS.containsKey(view)

        fun volumeTintList(): ColorStateList = VOLUME_TINT_LIST

        fun tintIconResource(viewObj: Any?, resId: Int) {
            if (viewObj == null || resId == 0) return
            val view = viewObj as? ImageView ?: return

            val name = try {
                view.resources.getResourceEntryName(resId).lowercase()
            } catch (_: Exception) {
                return
            }

            val color = when {
                name.contains("brightness") -> TileColors.BRIGHTNESS
                name.contains("volume") -> {
                    markVolumeView(view)
                    view.imageTintList = VOLUME_TINT_LIST
                    TileColors.VOLUME
                }
                else -> return
            }

            view.drawable?.mutate()?.setTint(color)
        }
    }
}
