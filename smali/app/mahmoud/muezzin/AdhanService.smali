.class public Lapp/mahmoud/muezzin/AdhanService;
.super Landroid/app/Service;
.source "AdhanService.java"


# static fields
.field static final CH:Ljava/lang/String; = "adhan_ch"


# instance fields
.field mp:Landroid/media/MediaPlayer;

.field wl:Landroid/os/PowerManager$WakeLock;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 14
    invoke-direct {p0}, Landroid/app/Service;-><init>()V

    return-void
.end method


# virtual methods
.method synthetic lambda$play$0$app-mahmoud-muezzin-AdhanService(Landroid/media/MediaPlayer;)V
    .locals 0

    .line 0
    const-string p1, "\u0627\u0646\u062a\u0647\u0649 \u0627\u0644\u0623\u0630\u0627\u0646"

    .line 80
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/AdhanService;->stopSelf()V

    return-void
.end method

.method synthetic lambda$play$1$app-mahmoud-muezzin-AdhanService(Landroid/media/MediaPlayer;II)Z
    .locals 1

    .line 81
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "\u062e\u0637\u0623 MediaPlayer "

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p2, "/"

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    const/4 p1, 0x0

    return p1
.end method

.method synthetic lambda$play$2$app-mahmoud-muezzin-AdhanService(Landroid/media/MediaPlayer;)V
    .locals 3

    .line 0
    const-string v0, "\u0628\u0639\u062f \u062b\u0627\u0646\u064a\u062a\u064a\u0646: \u064a\u0639\u0645\u0644="

    .line 90
    :try_start_0
    invoke-virtual {p1}, Landroid/media/MediaPlayer;->isPlaying()Z

    move-result v1

    invoke-virtual {p1}, Landroid/media/MediaPlayer;->getCurrentPosition()I

    move-result p1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    const-string v0, " \u0627\u0644\u0645\u0648\u0636\u0639="

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p1, "ms"

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method public onBind(Landroid/content/Intent;)Landroid/os/IBinder;
    .locals 0

    const/4 p1, 0x0

    return-object p1
.end method

.method public onDestroy()V
    .locals 1

    .line 113
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;

    if-eqz v0, :cond_0

    :try_start_0
    invoke-virtual {v0}, Landroid/media/MediaPlayer;->stop()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {v0}, Landroid/media/MediaPlayer;->release()V

    const/4 v0, 0x0

    iput-object v0, p0, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;

    .line 114
    :cond_0
    :try_start_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService;->wl:Landroid/os/PowerManager$WakeLock;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Landroid/os/PowerManager$WakeLock;->isHeld()Z

    move-result v0

    if-eqz v0, :cond_1

    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService;->wl:Landroid/os/PowerManager$WakeLock;

    invoke-virtual {v0}, Landroid/os/PowerManager$WakeLock;->release()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    :cond_1
    const/4 v0, 0x1

    .line 115
    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/AdhanService;->stopForeground(Z)V

    .line 116
    invoke-super {p0}, Landroid/app/Service;->onDestroy()V

    return-void
.end method

.method public onStartCommand(Landroid/content/Intent;II)I
    .locals 10

    const-string p2, "stop"

    const/4 p3, 0x2

    if-eqz p1, :cond_0

    .line 22
    invoke-virtual {p1}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/AdhanService;->stopSelf()V

    return p3

    :cond_0
    const/4 v0, -0x1

    if-nez p1, :cond_1

    goto :goto_0

    :cond_1
    const-string v1, "prayer"

    .line 23
    invoke-virtual {p1, v1, v0}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    move-result v0

    :goto_0
    const/4 v1, 0x0

    if-nez p1, :cond_2

    move-object v2, v1

    goto :goto_1

    :cond_2
    const-string v2, "file"

    .line 24
    invoke-virtual {p1, v2}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    :goto_1
    if-eqz v2, :cond_3

    .line 25
    invoke-static {v2}, Lapp/mahmoud/muezzin/AdhanLib;->exists(Ljava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_4

    :cond_3
    const-string v2, "medina"

    :cond_4
    const/4 v3, 0x1

    :try_start_0
    const-string v4, "power"

    .line 27
    invoke-virtual {p0, v4}, Lapp/mahmoud/muezzin/AdhanService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/os/PowerManager;

    const-string v5, "salawati:adhan"

    .line 28
    invoke-virtual {v4, v3, v5}, Landroid/os/PowerManager;->newWakeLock(ILjava/lang/String;)Landroid/os/PowerManager$WakeLock;

    move-result-object v4

    iput-object v4, p0, Lapp/mahmoud/muezzin/AdhanService;->wl:Landroid/os/PowerManager$WakeLock;

    const-wide/32 v5, 0xdbba0

    .line 29
    invoke-virtual {v4, v5, v6}, Landroid/os/PowerManager$WakeLock;->acquire(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    const-string v4, "notification"

    .line 31
    invoke-virtual {p0, v4}, Lapp/mahmoud/muezzin/AdhanService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/app/NotificationManager;

    .line 32
    new-instance v5, Landroid/app/NotificationChannel;

    const-string v6, "\u0627\u0644\u0623\u0630\u0627\u0646"

    const-string v7, "adhan_ch"

    invoke-direct {v5, v7, v6, p3}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

    const/4 v6, 0x0

    .line 33
    invoke-virtual {v5, v6}, Landroid/app/NotificationChannel;->setShowBadge(Z)V

    .line 34
    invoke-virtual {v5, v1, v1}, Landroid/app/NotificationChannel;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)V

    .line 35
    invoke-virtual {v4, v5}, Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V

    .line 36
    new-instance v4, Landroid/content/Intent;

    const-class v5, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v4, p0, v5}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v4, p2}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object p2

    const/high16 v4, 0xc000000

    invoke-static {p0, v3, p2, v4}, Landroid/app/PendingIntent;->getService(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p2

    .line 37
    new-instance v5, Landroid/content/Intent;

    const-class v8, Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v5, p0, v8}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-static {p0, v6, v5, v4}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v4

    if-ltz v0, :cond_5

    .line 38
    sget-object v5, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v5, v5, v0

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v8, "\u0623\u0630\u0627\u0646 "

    invoke-direct {v6, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    goto :goto_2

    :cond_5
    const-string v5, "\u0627\u062e\u062a\u0628\u0627\u0631 \u0635\u0648\u062a \u0627\u0644\u0623\u0630\u0627\u0646"

    .line 39
    :goto_2
    invoke-static {v2}, Lapp/mahmoud/muezzin/AdhanLib;->name(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    .line 40
    new-instance v8, Landroid/app/Notification$Builder;

    invoke-direct {v8, p0, v7}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    const v7, 0x7f020001

    .line 41
    invoke-virtual {v8, v7}, Landroid/app/Notification$Builder;->setSmallIcon(I)Landroid/app/Notification$Builder;

    move-result-object v7

    const v8, -0xe58098

    .line 42
    invoke-virtual {v7, v8}, Landroid/app/Notification$Builder;->setColor(I)Landroid/app/Notification$Builder;

    move-result-object v7

    .line 43
    invoke-virtual {v7, v5}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 44
    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object v5

    new-instance v7, Landroid/app/Notification$BigTextStyle;

    invoke-direct {v7}, Landroid/app/Notification$BigTextStyle;-><init>()V

    new-instance v8, Ljava/lang/StringBuilder;

    const-string v9, "\u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0635\u0644\u0627\u0629 \u00b7 \u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0641\u0644\u0627\u062d\n"

    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    .line 45
    invoke-virtual {v7, v6}, Landroid/app/Notification$BigTextStyle;->bigText(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    move-result-object v6

    invoke-virtual {v5, v6}, Landroid/app/Notification$Builder;->setStyle(Landroid/app/Notification$Style;)Landroid/app/Notification$Builder;

    move-result-object v5

    .line 46
    invoke-virtual {v5, v4}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    move-result-object v4

    .line 47
    invoke-virtual {v4, v3}, Landroid/app/Notification$Builder;->setVisibility(I)Landroid/app/Notification$Builder;

    move-result-object v4

    .line 48
    invoke-virtual {v4, v3}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    move-result-object v4

    new-instance v5, Landroid/app/Notification$Action$Builder;

    const-string v6, "\u0625\u064a\u0642\u0627\u0641 \u0627\u0644\u0623\u0630\u0627\u0646"

    invoke-direct {v5, v1, v6, p2}, Landroid/app/Notification$Action$Builder;-><init>(Landroid/graphics/drawable/Icon;Ljava/lang/CharSequence;Landroid/app/PendingIntent;)V

    .line 49
    invoke-virtual {v5}, Landroid/app/Notification$Action$Builder;->build()Landroid/app/Notification$Action;

    move-result-object p2

    invoke-virtual {v4, p2}, Landroid/app/Notification$Builder;->addAction(Landroid/app/Notification$Action;)Landroid/app/Notification$Builder;

    move-result-object p2

    .line 50
    invoke-virtual {p2, v3}, Landroid/app/Notification$Builder;->setOngoing(Z)Landroid/app/Notification$Builder;

    move-result-object p2

    .line 51
    invoke-virtual {p2, v3}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    move-result-object p2

    .line 52
    invoke-virtual {p2}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object p2

    const/16 v1, 0x4d

    .line 53
    invoke-virtual {p0, v1, p2}, Lapp/mahmoud/muezzin/AdhanService;->startForeground(ILandroid/app/Notification;)V

    .line 54
    new-instance p2, Ljava/lang/StringBuilder;

    const-string v1, "\u062e\u062f\u0645\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0628\u062f\u0623\u062a (\u0635\u0644\u0627\u0629 "

    invoke-direct {p2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v0, ")"

    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p0, p2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    const/4 p2, 0x4

    .line 55
    invoke-virtual {p0, v2, p2}, Lapp/mahmoud/muezzin/AdhanService;->play(Ljava/lang/String;I)Z

    move-result p2

    if-nez p2, :cond_6

    .line 56
    invoke-virtual {p0, v2, v3}, Lapp/mahmoud/muezzin/AdhanService;->play(Ljava/lang/String;I)Z

    move-result p2

    :cond_6
    if-eqz p2, :cond_7

    if-eqz p1, :cond_7

    const-string v0, "time"

    const-wide/16 v1, 0x0

    .line 58
    invoke-virtual {p1, v0, v1, v2}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J

    move-result-wide v3

    cmp-long p1, v3, v1

    if-lez p1, :cond_7

    .line 59
    :try_start_1
    new-instance p1, Lapp/mahmoud/muezzin/Store;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {p1, v3, v4}, Lapp/mahmoud/muezzin/Store;->markPlayed(J)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :catchall_0
    :cond_7
    if-nez p2, :cond_8

    const-string p1, "\u0641\u0634\u0644 \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0628\u0627\u0644\u0637\u0631\u064a\u0642\u062a\u064a\u0646"

    .line 61
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/AdhanService;->stopSelf()V

    :cond_8
    return p3
.end method

.method play(Ljava/lang/String;I)Z
    .locals 20

    move-object/from16 v1, p0

    move-object/from16 v0, p1

    move/from16 v2, p2

    const-string v3, "\u0645\u062f\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 "

    const-string v4, "adhan/"

    const-string v5, "\u062a\u0634\u063a\u064a\u0644 ("

    const/4 v6, 0x4

    if-ne v2, v6, :cond_0

    const-string v7, "\u0645\u0646\u0628\u0647"

    goto :goto_0

    :cond_0
    const-string v7, "\u0648\u0633\u0627\u0626\u0637"

    :goto_0
    const/4 v8, 0x0

    .line 68
    :try_start_0
    iget-object v9, v1, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz v9, :cond_1

    :try_start_1
    invoke-virtual {v9}, Landroid/media/MediaPlayer;->release()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :catch_0
    const/4 v9, 0x0

    :try_start_2
    iput-object v9, v1, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;

    :cond_1
    const-string v9, "audio"

    .line 69
    invoke-virtual {v1, v9}, Lapp/mahmoud/muezzin/AdhanService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Landroid/media/AudioManager;

    if-ne v2, v6, :cond_2

    goto :goto_1

    :cond_2
    const/4 v6, 0x3

    .line 71
    :goto_1
    invoke-virtual {v9, v6}, Landroid/media/AudioManager;->getStreamVolume(I)I

    move-result v10

    invoke-virtual {v9, v6}, Landroid/media/AudioManager;->getStreamMaxVolume(I)I

    move-result v11
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    mul-int/lit8 v12, v10, 0x3

    const/4 v13, 0x1

    if-ge v12, v11, :cond_3

    mul-int/lit8 v12, v11, 0x6

    .line 72
    :try_start_3
    div-int/lit8 v12, v12, 0xa

    invoke-static {v13, v12}, Ljava/lang/Math;->max(II)I

    move-result v12

    invoke-virtual {v9, v6, v12, v8}, Landroid/media/AudioManager;->setStreamVolume(III)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 73
    :catch_1
    :cond_3
    :try_start_4
    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, ") \u0627\u0644\u0635\u0648\u062a "

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v5, "/"

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v5, " \u0627\u0644\u0645\u0644\u0641 "

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-static {v1, v5}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 74
    new-instance v5, Landroid/media/MediaPlayer;

    invoke-direct {v5}, Landroid/media/MediaPlayer;-><init>()V

    .line 75
    iput-object v5, v1, Lapp/mahmoud/muezzin/AdhanService;->mp:Landroid/media/MediaPlayer;

    .line 76
    new-instance v6, Landroid/media/AudioAttributes$Builder;

    invoke-direct {v6}, Landroid/media/AudioAttributes$Builder;-><init>()V

    invoke-virtual {v6, v2}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v2

    const/4 v6, 0x2

    invoke-virtual {v2, v6}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v2

    invoke-virtual {v2}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v2

    invoke-virtual {v5, v2}, Landroid/media/MediaPlayer;->setAudioAttributes(Landroid/media/AudioAttributes;)V

    .line 77
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/AdhanService;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v2

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ".mp3"

    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Landroid/content/res/AssetManager;->openFd(Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;

    move-result-object v0

    .line 78
    invoke-virtual {v0}, Landroid/content/res/AssetFileDescriptor;->getFileDescriptor()Ljava/io/FileDescriptor;

    move-result-object v15

    invoke-virtual {v0}, Landroid/content/res/AssetFileDescriptor;->getStartOffset()J

    move-result-wide v16

    invoke-virtual {v0}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    move-result-wide v18

    move-object v14, v5

    invoke-virtual/range {v14 .. v19}, Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V

    .line 79
    invoke-virtual {v0}, Landroid/content/res/AssetFileDescriptor;->close()V

    .line 80
    new-instance v0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda0;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/AdhanService;)V

    invoke-virtual {v5, v0}, Landroid/media/MediaPlayer;->setOnCompletionListener(Landroid/media/MediaPlayer$OnCompletionListener;)V

    .line 81
    new-instance v0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda1;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/AdhanService;)V

    invoke-virtual {v5, v0}, Landroid/media/MediaPlayer;->setOnErrorListener(Landroid/media/MediaPlayer$OnErrorListener;)V

    .line 82
    invoke-virtual {v5}, Landroid/media/MediaPlayer;->prepare()V

    const/high16 v0, 0x3f800000    # 1.0f

    .line 83
    invoke-virtual {v5, v0, v0}, Landroid/media/MediaPlayer;->setVolume(FF)V

    .line 84
    invoke-virtual {v5}, Landroid/media/MediaPlayer;->start()V

    .line 86
    invoke-virtual {v5}, Landroid/media/MediaPlayer;->getDuration()I

    move-result v0

    .line 87
    div-int/lit16 v2, v0, 0x3e8

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v2, " \u062b\u0627\u0646\u064a\u0629"

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 88
    new-instance v2, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v3

    invoke-direct {v2, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 89
    new-instance v3, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v4

    invoke-direct {v3, v4}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance v4, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;

    invoke-direct {v4, v1, v5}, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/AdhanService;Landroid/media/MediaPlayer;)V

    const-wide/16 v9, 0x7d0

    invoke-virtual {v3, v4, v9, v10}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 92
    new-instance v3, Lapp/mahmoud/muezzin/AdhanService$1;

    invoke-direct {v3, v1, v5, v0, v2}, Lapp/mahmoud/muezzin/AdhanService$1;-><init>(Lapp/mahmoud/muezzin/AdhanService;Landroid/media/MediaPlayer;ILandroid/os/Handler;)V

    const-wide/16 v4, 0x7530

    .line 104
    invoke-virtual {v2, v3, v4, v5}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    return v13

    :catchall_0
    move-exception v0

    .line 107
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u062e\u0637\u0623 \u062a\u0634\u063a\u064a\u0644 ("

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "): "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    return v8
.end method
