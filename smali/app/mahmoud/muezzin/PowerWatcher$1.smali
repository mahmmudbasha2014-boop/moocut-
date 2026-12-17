.class Lapp/mahmoud/muezzin/PowerWatcher$1;
.super Landroid/content/BroadcastReceiver;
.source "PowerWatcher.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/PowerWatcher;->start(Landroid/content/Context;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# direct methods
.method constructor <init>()V
    .locals 0

    .line 24
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    return-void
.end method


# virtual methods
.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 7

    if-nez p2, :cond_0

    const-string p2, ""

    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    move-result-object p2

    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    :goto_0
    const/4 v0, 0x0

    :try_start_0
    const-string v1, "power"

    .line 28
    invoke-virtual {p1, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/os/PowerManager;

    invoke-virtual {v1}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_1

    :catchall_0
    move v1, v0

    :goto_1
    const-string v2, "android.os.action.POWER_SAVE_MODE_CHANGED"

    .line 30
    invoke-virtual {v2, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    const-string v3, "android.intent.action.SCREEN_ON"

    const-string v4, "android.intent.action.USER_PRESENT"

    if-eqz v2, :cond_2

    if-eqz v1, :cond_1

    const-string v1, "\u062f\u062e\u0644 \u0648\u0636\u0639 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0637\u0627\u0642\u0629"

    goto :goto_2

    :cond_1
    const-string v1, "\u062e\u0631\u062c \u0645\u0646 \u0648\u0636\u0639 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0637\u0627\u0642\u0629"

    goto :goto_2

    :cond_2
    const-string v1, "android.os.action.DEVICE_IDLE_MODE_CHANGED"

    .line 31
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_3

    const-string v1, "\u062a\u063a\u064a\u0651\u0631 \u0648\u0636\u0639 \u0627\u0644\u062e\u0645\u0648\u0644"

    goto :goto_2

    .line 32
    :cond_3
    invoke-virtual {v4, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_4

    const-string v1, "\u0641\u062a\u062d \u0627\u0644\u0634\u0627\u0634\u0629"

    goto :goto_2

    .line 33
    :cond_4
    invoke-virtual {v3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_5

    const-string v1, "\u0627\u0644\u0634\u0627\u0634\u0629 \u0627\u0634\u062a\u063a\u0644\u062a"

    goto :goto_2

    :cond_5
    const-string v1, "android.app.action.APPLICATION_STANDBY_BUCKET_CHANGED"

    .line 34
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_6

    const-string v1, "\u062a\u063a\u064a\u0651\u0631 \u062d\u0632\u0645\u0629 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    goto :goto_2

    :cond_6
    move-object v1, p2

    .line 36
    :goto_2
    invoke-virtual {v4, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    const/4 v4, 0x1

    if-nez v2, :cond_8

    invoke-virtual {v3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_7

    goto :goto_3

    :cond_7
    move p2, v0

    goto :goto_4

    :cond_8
    :goto_3
    move p2, v4

    :goto_4
    if-eqz p2, :cond_9

    .line 38
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-static {p1}, Lapp/mahmoud/muezzin/Store;->lastRearmWall(Landroid/content/Context;)J

    move-result-wide v5

    sub-long/2addr v2, v5

    const-wide/32 v5, 0x2bf20

    cmp-long v2, v2, v5

    if-gez v2, :cond_9

    return-void

    :cond_9
    if-nez p2, :cond_a

    move v0, v4

    .line 41
    :cond_a
    :try_start_1
    invoke-static {p1, v1, v0}, Lapp/mahmoud/muezzin/Scheduler;->rearm(Landroid/content/Context;Ljava/lang/String;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_5

    :catchall_1
    move-exception p2

    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u062e\u0637\u0623 \u0625\u0639\u0627\u062f\u0629 \u0627\u0644\u062c\u062f\u0648\u0644\u0629: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p1, p2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_5
    return-void
.end method
