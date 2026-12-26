.class public final Llocal/wificell/ColorPatch;
.super Ljava/lang/Object;
.implements Lde/robv/android/xposed/IXposedHookLoadPackage;

.field private static final PENDING:Ljava/lang/ThreadLocal;

.field private static final VOLUME_COLOR:I = -14189833

.field private static final VOLUME_TINT_LIST:Landroid/content/res/ColorStateList;

.field private static final VOLUME_VIEWS:Ljava/util/Map;

.field private static hookedQs:Z

.method static constructor <clinit>()V
    .locals 1

    new-instance v0, Ljava/lang/ThreadLocal;

    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    sput-object v0, Llocal/wificell/ColorPatch;->PENDING:Ljava/lang/ThreadLocal;

    const v0, -14189833  # 0xFF277AF7

    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object v0

    sput-object v0, Llocal/wificell/ColorPatch;->VOLUME_TINT_LIST:Landroid/content/res/ColorStateList;

    new-instance v0, Ljava/util/WeakHashMap;

    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    invoke-static {v0}, Ljava/util/Collections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v0

    sput-object v0, Llocal/wificell/ColorPatch;->VOLUME_VIEWS:Ljava/util/Map;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public handleLoadPackage(Lde/robv/android/xposed/callbacks/XC_LoadPackage$LoadPackageParam;)V
    .locals 5

    iget-object v0, p1, Lde/robv/android/xposed/callbacks/XC_LoadPackage$LoadPackageParam;->packageName:Ljava/lang/String;

    const-string v1, "com.android.systemui"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :return

    iget-object v0, p1, Lde/robv/android/xposed/callbacks/XC_LoadPackage$LoadPackageParam;->classLoader:Ljava/lang/ClassLoader;

    # Drawable.setTint(int): replace arg0 only if QSMethodHook computed an override.
    const-class v2, Landroid/graphics/drawable/Drawable;

    const-string v1, "setTint"

    new-instance v3, Llocal/wificell/DrawableTintHook;

    invoke-direct {v3}, Llocal/wificell/DrawableTintHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    # Brightness + volume icons loaded through ImageView.setImageResource.
    const-class v2, Landroid/widget/ImageView;

    const-string v1, "setImageResource"

    new-instance v3, Llocal/wificell/IconResourceHook;

    invoke-direct {v3}, Llocal/wificell/IconResourceHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    # Keep volume ImageViews permanently tinted blue even when setImageTintList is called later.
    const-class v2, Landroid/widget/ImageView;

    const-string v1, "setImageTintList"

    new-instance v3, Llocal/wificell/ImageTintHook;

    invoke-direct {v3}, Llocal/wificell/ImageTintHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    # Locate plugin ClassLoader when SystemUI creates it.
    const-string v1, "com.android.systemui.shared.plugins.PluginInstance$Factory"

    invoke-static {v1, v0}, Lde/robv/android/xposed/XposedHelpers;->findClass(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/lang/Class;

    move-result-object v2

    const-string v1, "getClassLoader"

    new-instance v3, Llocal/wificell/PluginClassLoaderHook;

    invoke-direct {v3}, Llocal/wificell/PluginClassLoaderHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    const-string v1, "ColorPatch loaded in com.android.systemui; waiting for miui.systemui.plugin ClassLoader"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    :return
    return-void
.end method

.method public static registerQs(Ljava/lang/ClassLoader;)V
    .locals 5

    if-eqz p0, :return

    sget-boolean v0, Llocal/wificell/ColorPatch;->hookedQs:Z

    if-nez v0, :return

    # QSCardItemIconView.setIcon
    const-string v1, "miui.systemui.controlcenter.qs.tileview.QSCardItemIconView"

    invoke-static {v1, p0}, Lde/robv/android/xposed/XposedHelpers;->findClass(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/lang/Class;

    move-result-object v2

    const-string v1, "setIcon"

    new-instance v3, Llocal/wificell/QSMethodHook;

    invoke-direct {v3}, Llocal/wificell/QSMethodHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    # QSTileItemIconView.updateIcon
    const-string v1, "miui.systemui.controlcenter.qs.tileview.QSTileItemIconView"

    invoke-static {v1, p0}, Lde/robv/android/xposed/XposedHelpers;->findClass(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/lang/Class;

    move-result-object v2

    const-string v1, "updateIcon"

    new-instance v3, Llocal/wificell/QSMethodHook;

    invoke-direct {v3}, Llocal/wificell/QSMethodHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    # Override MiuiVolumeDialogImpl light/dark tint lists so volume icon stays blue at all levels.
    const-string v1, "com.android.systemui.miui.volume.MiuiVolumeDialogImpl"

    invoke-static {v1, p0}, Lde/robv/android/xposed/XposedHelpers;->findClassIfExists(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/lang/Class;

    move-result-object v2

    if-eqz v2, :skip_volume_dialog

    const-string v1, "updateIconTint"

    new-instance v3, Llocal/wificell/VolumeDialogTintHook;

    invoke-direct {v3}, Llocal/wificell/VolumeDialogTintHook;-><init>()V

    invoke-static {v2, v1, v3}, Lde/robv/android/xposed/XposedBridge;->hookAllMethods(Ljava/lang/Class;Ljava/lang/String;Lde/robv/android/xposed/XC_MethodHook;)Ljava/util/Set;

    move-result-object v4

    const-string v1, "ColorPatch volume dialog icon tint hook registered"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    :skip_volume_dialog
    const/4 v0, 0x1

    sput-boolean v0, Llocal/wificell/ColorPatch;->hookedQs:Z

    const-string v1, "ColorPatch QS hooks registered with plugin ClassLoader"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    :return
    return-void
.end method

.method public static replacementColor(Ljava/lang/Object;)Ljava/lang/Integer;
    .locals 3

    if-eqz p0, :return_null

    # Screen record: always red, even when the tile is off.
    const-string v0, "spec"

    invoke-static {p0, v0}, Lde/robv/android/xposed/XposedHelpers;->getObjectField(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    if-eqz v0, :check_state

    const-string v1, "screenrecord"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :screen_record_color

    const-string v1, "screen_record"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :screen_record_color

    # Custom TileService spec, e.g. custom(com.miui.screenrecorder/.service.QuickService)
    const-string v1, "screenrecorder"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :screen_record_color

    :check_state
    const-string v0, "state"

    invoke-static {p0, v0}, Lde/robv/android/xposed/XposedHelpers;->getIntField(Ljava/lang/Object;Ljava/lang/String;)I

    move-result v0

    const/4 v1, 0x2

    if-ne v0, v1, :return_null

    const-string v0, "spec"

    invoke-static {p0, v0}, Lde/robv/android/xposed/XposedHelpers;->getObjectField(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    if-eqz v0, :return_null

    # Mobile/cellular
    const-string v1, "cell"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cell_color

    const-string v1, "cellular"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cell_color

    const-string v1, "mobile"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cell_color

    const-string v1, "mobile_data"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cell_color

    # WiFi / VoWiFi
    const-string v1, "wifi"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :wifi_color

    const-string v1, "vowifi1"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :wifi_color

    const-string v1, "vowifi2"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :wifi_color

    # DND / quiet mode -> purple
    const-string v1, "quietmode"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :dnd_color

    const-string v1, "dnd"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :dnd_color

    # Flashlight -> darker yellow
    const-string v1, "flashlight"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :flashlight_color

    const-string v1, "flash_light"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :flashlight_color

    # Location -> green
    const-string v1, "location"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :location_color

    # Rotation / auto rotate -> red
    const-string v1, "rotation"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :rotation_color

    const-string v1, "rotate"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :rotation_color

    const-string v1, "autorotate"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :rotation_color

    const-string v1, "auto_rotate"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :rotation_color

    # Mute mode -> red
    const-string v1, "mute"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :mute_color

    # Hotspot -> green
    const-string v1, "hotspot"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :hotspot_color

    # Reading mode -> yellow
    const-string v1, "readingmode"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :reading_mode_color

    const-string v1, "reading_mode"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :reading_mode_color

    const-string v1, "papermode"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :reading_mode_color

    goto :return_null

    :cell_color
    const-string v1, "ColorPatch cell -> green"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -13318311  # 0xFF34C759, Android #FF34C759, RGB #34C759

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :wifi_color
    const-string v1, "ColorPatch wifi -> cyan"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -14189833  # 0xFF277AF7, Android #FF277AF7, RGB #277AF7

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :dnd_color
    const-string v1, "ColorPatch DND/quietmode -> purple"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -8388480  # 0xFF800080, Android #FF800080, RGB #800080

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :flashlight_color
    const-string v1, "ColorPatch flashlight -> darker yellow"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -16384  # 0xFFFFC000, Android #FFFFC000, RGB #FFC000

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :location_color
    const-string v1, "ColorPatch location -> green"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -13318311  # 0xFF34C759, Android #FF34C759, RGB #34C759

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :rotation_color
    const-string v1, "ColorPatch rotation -> red"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -65536  # 0xFFFF0000, Android #FFFF0000, RGB #FF0000

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :mute_color
    const-string v1, "ColorPatch mute -> red"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -65536  # 0xFFFF0000, Android #FFFF0000, RGB #FF0000

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :screen_record_color
    const-string v1, "ColorPatch screen record -> red"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -65536  # 0xFFFF0000, Android #FFFF0000, RGB #FF0000

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :hotspot_color
    const-string v1, "ColorPatch hotspot -> green"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -13318311  # 0xFF34C759, Android #FF34C759, RGB #34C759

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :reading_mode_color
    const-string v1, "ColorPatch reading mode -> yellow"

    invoke-static {v1}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    const v0, -10742  # 0xFFFFD60A, Android #FFFFD60A, RGB #FFD60A

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    return-object v0

    :return_null
    const/4 v0, 0x0

    return-object v0
.end method

.method public static tintIconResource(Ljava/lang/Object;I)V
    .locals 5

    if-eqz p0, :return

    if-eqz p1, :return

    move-object v0, p0

    check-cast v0, Landroid/widget/ImageView;

    invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1, p1}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v1

    # Brightness slider resources: ic_brightness_slider / ic_brightness_slider_animate_icon.
    const-string v2, "brightness"

    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :brightness_icon

    # Volume slider resources: ic_volume_slider_media_* / ic_volume_slider_animate_icon.
    const-string v2, "volume"

    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :volume_icon

    goto :return

    :brightness_icon
    const v1, -29696  # 0xFFFF8C00, Android #FFFF8C00, RGB #FF8C00, dark orange

    const-string v2, "ColorPatch brightness icon -> dark orange"

    invoke-static {v2}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    goto :apply_icon_color

    :volume_icon
    const v1, -14189833  # 0xFF277AF7, Android #FF277AF7, RGB #277AF7

    invoke-static {v0}, Llocal/wificell/ColorPatch;->markVolumeView(Ljava/lang/Object;)V

    sget-object v2, Llocal/wificell/ColorPatch;->VOLUME_TINT_LIST:Landroid/content/res/ColorStateList;

    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V

    const-string v2, "ColorPatch volume icon -> FF277AF7"

    invoke-static {v2}, Lde/robv/android/xposed/XposedBridge;->log(Ljava/lang/String;)V

    :apply_icon_color
    invoke-virtual {v0}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    if-eqz v2, :return

    invoke-virtual {v2}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    move-result-object v2

    invoke-virtual {v2, v1}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    :return
    return-void
.end method

.method public static setPending(Ljava/lang/Integer;)V
    .locals 1

    sget-object v0, Llocal/wificell/ColorPatch;->PENDING:Ljava/lang/ThreadLocal;

    invoke-virtual {v0, p0}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    return-void
.end method

.method public static getPending()Ljava/lang/Integer;
    .locals 1

    sget-object v0, Llocal/wificell/ColorPatch;->PENDING:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Integer;

    return-object v0
.end method

.method public static clearPending()V
    .locals 1

    sget-object v0, Llocal/wificell/ColorPatch;->PENDING:Ljava/lang/ThreadLocal;

    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->remove()V

    return-void
.end method

.method public static markVolumeView(Ljava/lang/Object;)V
    .locals 2

    if-eqz p0, :return

    sget-object v0, Llocal/wificell/ColorPatch;->VOLUME_VIEWS:Ljava/util/Map;

    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :return
    return-void
.end method

.method public static isVolumeView(Ljava/lang/Object;)Z
    .locals 1

    if-eqz p0, :return_false

    sget-object v0, Llocal/wificell/ColorPatch;->VOLUME_VIEWS:Ljava/util/Map;

    invoke-interface {v0, p0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v0

    return v0

    :return_false
    const/4 v0, 0x0

    return v0
.end method

.method public static volumeTintList()Landroid/content/res/ColorStateList;
    .locals 1

    sget-object v0, Llocal/wificell/ColorPatch;->VOLUME_TINT_LIST:Landroid/content/res/ColorStateList;

    return-object v0
.end method
