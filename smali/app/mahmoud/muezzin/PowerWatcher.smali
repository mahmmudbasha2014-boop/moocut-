.class public Lapp/mahmoud/muezzin/PowerWatcher;
.super Ljava/lang/Object;
.source "PowerWatcher.java"


# static fields
.field static on:Z = false

.field static r:Landroid/content/BroadcastReceiver;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static declared-synchronized start(Landroid/content/Context;)V
    .locals 5

    const-string v0, "\u0641\u0634\u0644 \u0645\u0631\u0627\u0642\u0628 \u0627\u0644\u0637\u0627\u0642\u0629: "

    const-class v1, Lapp/mahmoud/muezzin/PowerWatcher;

    monitor-enter v1

    .line 22
    :try_start_0
    sget-boolean v2, Lapp/mahmoud/muezzin/PowerWatcher;->on:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    if-eqz v2, :cond_0

    monitor-exit v1

    return-void

    .line 24
    :cond_0
    :try_start_1
    new-instance v2, Lapp/mahmoud/muezzin/PowerWatcher$1;

    invoke-direct {v2}, Lapp/mahmoud/muezzin/PowerWatcher$1;-><init>()V

    sput-object v2, Lapp/mahmoud/muezzin/PowerWatcher;->r:Landroid/content/BroadcastReceiver;

    .line 44
    new-instance v2, Landroid/content/IntentFilter;

    invoke-direct {v2}, Landroid/content/IntentFilter;-><init>()V

    const-string v3, "android.os.action.POWER_SAVE_MODE_CHANGED"

    .line 45
    invoke-virtual {v2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    const-string v3, "android.os.action.DEVICE_IDLE_MODE_CHANGED"

    .line 46
    invoke-virtual {v2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    const-string v3, "android.intent.action.USER_PRESENT"

    .line 47
    invoke-virtual {v2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    const-string v3, "android.intent.action.SCREEN_ON"

    .line 48
    invoke-virtual {v2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    const-string v3, "android.app.action.APPLICATION_STANDBY_BUCKET_CHANGED"

    .line 49
    invoke-virtual {v2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    .line 50
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object v3

    .line 51
    sget-object v4, Lapp/mahmoud/muezzin/PowerWatcher;->r:Landroid/content/BroadcastReceiver;

    invoke-virtual {v3, v4, v2}, Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;

    const/4 v2, 0x1

    .line 52
    sput-boolean v2, Lapp/mahmoud/muezzin/PowerWatcher;->on:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception v2

    .line 54
    :try_start_2
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 56
    :goto_0
    monitor-exit v1

    return-void

    :catchall_1
    move-exception p0

    monitor-exit v1

    throw p0
.end method
