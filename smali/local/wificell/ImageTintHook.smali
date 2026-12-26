.class public final Llocal/wificell/ImageTintHook;
.super Lde/robv/android/xposed/XC_MethodHook;

.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Lde/robv/android/xposed/XC_MethodHook;-><init>()V

    return-void
.end method

.method protected beforeHookedMethod(Lde/robv/android/xposed/XC_MethodHook$MethodHookParam;)V
    .locals 3

    iget-object v0, p1, Lde/robv/android/xposed/XC_MethodHook$MethodHookParam;->thisObject:Ljava/lang/Object;

    invoke-static {v0}, Llocal/wificell/ColorPatch;->isVolumeView(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :return

    iget-object v0, p1, Lde/robv/android/xposed/XC_MethodHook$MethodHookParam;->args:[Ljava/lang/Object;

    if-eqz v0, :return

    invoke-static {}, Llocal/wificell/ColorPatch;->volumeTintList()Landroid/content/res/ColorStateList;

    move-result-object v1

    const/4 v2, 0x0

    aput-object v1, v0, v2

    :return
    return-void
.end method
