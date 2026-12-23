.class public final Llocal/wificell/update/CheckTask;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;

.field private final mActivity:Llocal/wificell/update/UpdateActivity;

.method public constructor <init>(Llocal/wificell/update/UpdateActivity;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llocal/wificell/update/CheckTask;->mActivity:Llocal/wificell/update/UpdateActivity;

    return-void
.end method

.method public run()V
    .locals 2

    invoke-static {}, Llocal/wificell/update/UpdateChecker;->latestVersionCode()I

    move-result v0

    iget-object v1, p0, Llocal/wificell/update/CheckTask;->mActivity:Llocal/wificell/update/UpdateActivity;

    if-eqz v1, :return

    iput v0, v1, Llocal/wificell/update/UpdateActivity;->mRemoteCode:I

    invoke-virtual {v1, v1}, Landroid/app/Activity;->runOnUiThread(Ljava/lang/Runnable;)V

    :return
    return-void
.end method
