.class public Lapp/mahmoud/muezzin/KeepAliveService;
.super Landroid/app/Service;
.source "KeepAliveService.java"


# static fields
.field static final CH:Ljava/lang/String; = "keep_ch2"

.field static volatile running:Z = false


# instance fields
.field final h:Landroid/os/Handler;

.field shownNext:J

.field final tick:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 13
    invoke-direct {p0}, Landroid/app/Service;-><init>()V

    const-wide/16 v0, -0x1

    .line 16
    iput-wide v0, p0, Lapp/mahmoud/muezzin/KeepAliveService;->shownNext:J

    .line 48
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/KeepAliveService;->h:Landroid/os/Handler;

    .line 49
    new-instance v0, Lapp/mahmoud/muezzin/KeepAliveService$1;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/KeepAliveService$1;-><init>(Lapp/mahmoud/muezzin/KeepAliveService;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/KeepAliveService;->tick:Ljava/lang/Runnable;

    return-void
.end method

.method public static ensureRunning(Landroid/content/Context;)V
    .locals 6

    .line 31
    sget-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    if-eqz v0, :cond_0

    return-void

    .line 32
    :cond_0
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result v0

    if-nez v0, :cond_1

    return-void

    .line 33
    :cond_1
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/KeepAliveService;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, v0}, Landroid/content/Context;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    return-void

    :catchall_0
    :try_start_1
    const-string v0, "alarm"

    .line 36
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    if-nez v0, :cond_2

    return-void

    .line 38
    :cond_2
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v1, p0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v2, "type"

    const-string v3, "wake"

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v1

    const/16 v2, 0x3d1

    const/high16 v3, 0xc000000

    .line 39
    invoke-static {p0, v2, v1, v3}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v1

    .line 41
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    const-wide/32 v4, 0xafc8

    add-long/2addr v2, v4

    const/4 v4, 0x0

    invoke-virtual {v0, v4, v2, v3, v1}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    const-string v0, "\u0627\u0644\u062e\u062f\u0645\u0629 \u0648\u0627\u0642\u0639\u0629 \u0648\u0627\u0644\u0646\u0638\u0627\u0645 \u0631\u0627\u0641\u0636 \u064a\u0634\u063a\u0651\u0644\u0647\u0627 \u0645\u0646 \u0627\u0644\u062e\u0644\u0641\u064a\u0629 \u2014 \u0647\u062a\u062a\u0634\u063a\u0644 \u0645\u0646 \u0645\u0646\u0628\u0647"

    .line 42
    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_0

    :catchall_1
    move-exception v0

    .line 44
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u062a\u0639\u0630\u0651\u0631 \u062a\u0631\u062a\u064a\u0628 \u0625\u0639\u0627\u062f\u0629 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062e\u062f\u0645\u0629: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method public static refresh(Landroid/content/Context;)V
    .locals 3

    .line 19
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result v0

    const-class v1, Lapp/mahmoud/muezzin/KeepAliveService;

    if-nez v0, :cond_0

    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, v0}, Landroid/content/Context;->stopService(Landroid/content/Intent;)Z

    return-void

    .line 20
    :cond_0
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, v0}, Landroid/content/Context;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception v0

    .line 21
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u062a\u0639\u0630\u0651\u0631 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062e\u062f\u0645\u0629 \u0645\u0646 \u0627\u0644\u062e\u0644\u0641\u064a\u0629: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_0
    return-void
.end method


# virtual methods
.method check()V
    .locals 14

    .line 57
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 58
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    const/4 v5, 0x2

    if-ge v4, v5, :cond_5

    .line 60
    invoke-static {v0, v4}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v6

    move v7, v3

    :goto_1
    const/4 v8, 0x5

    if-ge v7, v8, :cond_4

    .line 62
    sget-object v8, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v8, v8, v7

    aget-wide v8, v6, v8

    .line 63
    invoke-virtual {v0, v7}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v10

    if-eq v10, v5, :cond_3

    cmp-long v10, v1, v8

    if-ltz v10, :cond_3

    sub-long v10, v1, v8

    const-wide/32 v12, 0x1d4c0

    cmp-long v10, v10, v12

    if-lez v10, :cond_0

    goto :goto_2

    .line 64
    :cond_0
    invoke-virtual {v0, v8, v9}, Lapp/mahmoud/muezzin/Store;->claim(J)Z

    move-result v8

    if-nez v8, :cond_1

    goto :goto_2

    .line 65
    :cond_1
    sget-object v8, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v8, v8, v7

    new-instance v9, Ljava/lang/StringBuilder;

    const-string v10, "\u0627\u0644\u0645\u0631\u0627\u0642\u0628 \u0627\u0644\u062f\u0627\u062e\u0644\u064a \u0634\u063a\u0651\u0644 \u0623\u0630\u0627\u0646 "

    invoke-direct {v9, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    invoke-static {p0, v8}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 66
    invoke-virtual {v0, v7}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v8

    const-wide/16 v9, 0x0

    if-nez v8, :cond_2

    .line 67
    :try_start_0
    new-instance v8, Landroid/content/Intent;

    const-class v11, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v8, p0, v11}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v11, "prayer"

    invoke-virtual {v8, v11, v7}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v8

    const-string v11, "file"

    invoke-virtual {v0, v7}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v8, v11, v12}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v8

    invoke-virtual {p0, v8}, Lapp/mahmoud/muezzin/KeepAliveService;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_2

    .line 68
    :catch_0
    invoke-static {p0, v7, v9, v10}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V

    goto :goto_2

    .line 69
    :cond_2
    invoke-static {p0, v7, v9, v10}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V

    :cond_3
    :goto_2
    add-int/lit8 v7, v7, 0x1

    goto :goto_1

    :cond_4
    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    .line 72
    :cond_5
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide v0

    .line 73
    iget-wide v2, p0, Lapp/mahmoud/muezzin/KeepAliveService;->shownNext:J

    cmp-long v2, v0, v2

    if-eqz v2, :cond_6

    iput-wide v0, p0, Lapp/mahmoud/muezzin/KeepAliveService;->shownNext:J

    invoke-virtual {p0, v0, v1}, Lapp/mahmoud/muezzin/KeepAliveService;->post(J)V

    :cond_6
    return-void
.end method

.method public onBind(Landroid/content/Intent;)Landroid/os/IBinder;
    .locals 0

    const/4 p1, 0x0

    return-object p1
.end method

.method public onCreate()V
    .locals 1

    .line 110
    invoke-super {p0}, Landroid/app/Service;->onCreate()V

    const/4 v0, 0x1

    .line 111
    sput-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    .line 112
    :try_start_0
    invoke-static {p0}, Lapp/mahmoud/muezzin/PowerWatcher;->start(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 113
    :catchall_0
    :try_start_1
    invoke-static {p0}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    return-void
.end method

.method public onDestroy()V
    .locals 2

    const/4 v0, 0x0

    .line 105
    sput-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    iget-object v0, p0, Lapp/mahmoud/muezzin/KeepAliveService;->h:Landroid/os/Handler;

    iget-object v1, p0, Lapp/mahmoud/muezzin/KeepAliveService;->tick:Ljava/lang/Runnable;

    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    invoke-super {p0}, Landroid/app/Service;->onDestroy()V

    return-void
.end method

.method public onStartCommand(Landroid/content/Intent;II)I
    .locals 0

    const/4 p1, 0x1

    .line 117
    sput-boolean p1, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    const-wide/16 p2, -0x1

    .line 118
    iput-wide p2, p0, Lapp/mahmoud/muezzin/KeepAliveService;->shownNext:J

    .line 119
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide p2

    invoke-virtual {p0, p2, p3}, Lapp/mahmoud/muezzin/KeepAliveService;->post(J)V

    .line 120
    iget-object p2, p0, Lapp/mahmoud/muezzin/KeepAliveService;->h:Landroid/os/Handler;

    iget-object p3, p0, Lapp/mahmoud/muezzin/KeepAliveService;->tick:Ljava/lang/Runnable;

    invoke-virtual {p2, p3}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    iget-object p2, p0, Lapp/mahmoud/muezzin/KeepAliveService;->h:Landroid/os/Handler;

    iget-object p3, p0, Lapp/mahmoud/muezzin/KeepAliveService;->tick:Ljava/lang/Runnable;

    invoke-virtual {p2, p3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return p1
.end method

.method public onTaskRemoved(Landroid/content/Intent;)V
    .locals 2

    .line 125
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/KeepAliveService;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/KeepAliveService;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    const/4 v0, 0x0

    .line 126
    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V

    .line 127
    invoke-super {p0, p1}, Landroid/app/Service;->onTaskRemoved(Landroid/content/Intent;)V

    return-void
.end method

.method post(J)V
    .locals 6

    const-string v0, "notification"

    .line 77
    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/KeepAliveService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/NotificationManager;

    .line 78
    new-instance v1, Landroid/app/NotificationChannel;

    const-string v2, "\u062d\u0627\u0644\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    const/4 v3, 0x2

    const-string v4, "keep_ch2"

    invoke-direct {v1, v4, v2, v3}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

    const/4 v2, 0x0

    .line 79
    invoke-virtual {v1, v2}, Landroid/app/NotificationChannel;->setShowBadge(Z)V

    const/4 v3, 0x0

    .line 80
    invoke-virtual {v1, v3, v3}, Landroid/app/NotificationChannel;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)V

    .line 81
    invoke-virtual {v1, v2}, Landroid/app/NotificationChannel;->enableVibration(Z)V

    .line 82
    invoke-virtual {v0, v1}, Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V

    :try_start_0
    const-string v1, "keep_ch"

    .line 83
    invoke-virtual {v0, v1}, Landroid/app/NotificationManager;->deleteNotificationChannel(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 84
    :catchall_0
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/high16 v1, 0xc000000

    invoke-static {p0, v2, v0, v1}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    .line 85
    new-instance v1, Landroid/app/Notification$Builder;

    invoke-direct {v1, p0, v4}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    const v3, 0x7f020001

    .line 86
    invoke-virtual {v1, v3}, Landroid/app/Notification$Builder;->setSmallIcon(I)Landroid/app/Notification$Builder;

    move-result-object v1

    const v3, -0xe58098

    .line 87
    invoke-virtual {v1, v3}, Landroid/app/Notification$Builder;->setColor(I)Landroid/app/Notification$Builder;

    move-result-object v1

    const-string v3, "\u0635\u0644\u0627\u0648\u062a\u064a"

    .line 88
    invoke-virtual {v1, v3}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v1

    .line 89
    invoke-virtual {v1, v0}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    move-result-object v0

    const/4 v1, 0x1

    .line 90
    invoke-virtual {v0, v1}, Landroid/app/Notification$Builder;->setOngoing(Z)Landroid/app/Notification$Builder;

    move-result-object v0

    .line 91
    invoke-virtual {v0, v1}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    move-result-object v0

    .line 92
    invoke-virtual {v0, v2}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    move-result-object v0

    const-wide/16 v3, 0x0

    cmp-long v3, p1, v3

    if-lez v3, :cond_0

    .line 94
    sget-object v3, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    sget-object v4, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    aget v2, v4, v2

    aget-object v2, v3, v2

    invoke-static {p1, p2}, Lapp/mahmoud/muezzin/AdhanReceiver;->clock(J)Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u0642\u0627\u062f\u0645\u0629: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " "

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v2

    const-string v3, "\u0628\u0627\u0642\u064a"

    .line 95
    invoke-virtual {v2, v3}, Landroid/app/Notification$Builder;->setSubText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v2

    .line 96
    invoke-virtual {v2, p1, p2}, Landroid/app/Notification$Builder;->setWhen(J)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 97
    invoke-virtual {p1, v1}, Landroid/app/Notification$Builder;->setUsesChronometer(Z)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 98
    invoke-virtual {p1, v1}, Landroid/app/Notification$Builder;->setChronometerCountDown(Z)Landroid/app/Notification$Builder;

    goto :goto_0

    :cond_0
    const-string p1, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0641\u0639\u0651\u0644"

    .line 100
    invoke-virtual {v0, p1}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    :goto_0
    const/16 p1, 0x4e

    .line 102
    invoke-virtual {v0}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object p2

    invoke-virtual {p0, p1, p2}, Lapp/mahmoud/muezzin/KeepAliveService;->startForeground(ILandroid/app/Notification;)V

    return-void
.end method
