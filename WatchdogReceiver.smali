.class public Lapp/mahmoud/muezzin/WatchdogReceiver;
.super Landroid/content/BroadcastReceiver;
.source "WatchdogReceiver.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 11
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    return-void
.end method


# virtual methods
.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 3

    invoke-static {p1}, Lapp/mahmoud/muezzin/KeepAliveService;->ensureRunning(Landroid/content/Context;)V

    const-string p2, "\u062e\u0637\u0623 \u0641\u064a \u0627\u0644\u0645\u0631\u0627\u0642\u0628: "

    const/4 v0, 0x0

    :try_start_0
    const-string v1, "\u0646\u0628\u0636\u0629 \u0627\u0644\u062d\u0645\u0627\u064a\u0629"

    const/4 v2, 0x1

    .line 14
    invoke-static {p1, v1, v2}, Lapp/mahmoud/muezzin/Scheduler;->rearm(Landroid/content/Context;Ljava/lang/String;Z)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    :goto_0
    :try_start_1
    invoke-static {p1, v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_1

    :catchall_0
    move-exception p2

    goto :goto_2

    :catch_0
    move-exception v1

    .line 16
    :try_start_2
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p1, p2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_0

    :catchall_1
    :goto_1
    return-void

    .line 18
    :goto_2
    :try_start_3
    invoke-static {p1, v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 19
    :catchall_2
    throw p2
.end method
