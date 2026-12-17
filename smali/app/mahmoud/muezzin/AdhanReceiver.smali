.class public Lapp/mahmoud/muezzin/AdhanReceiver;
.super Landroid/content/BroadcastReceiver;
.source "AdhanReceiver.java"


# static fields
.field static final ALERT_CH:Ljava/lang/String; = "alert_ch"

.field static final MISS_CH:Ljava/lang/String; = "miss_ch"

.field static final PRE_CH:Ljava/lang/String; = "pre_ch"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 11
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    return-void
.end method

.method static alert(Landroid/content/Context;IJ)V
    .locals 3

    const-string v0, "\u062a\u0646\u0628\u064a\u0647\u0627\u062a \u0627\u0644\u0635\u0644\u0627\u0629"

    const/4 v1, 0x4

    const-string v2, "alert_ch"

    .line 94
    invoke-static {p0, v2, v0, v1}, Lapp/mahmoud/muezzin/AdhanReceiver;->channel(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;I)V

    const-wide/16 v0, 0x1

    cmp-long v0, p2, v0

    if-lez v0, :cond_0

    long-to-int p2, p2

    .line 95
    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p2

    new-instance p3, Ljava/lang/StringBuilder;

    const-string v0, "\u0641\u0627\u062a \u0645\u0648\u0639\u062f\u0647 \u0628\u0640 "

    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p2, " \u062f\u0642\u064a\u0642\u0629"

    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    goto :goto_0

    :cond_0
    const-string p2, "\u062d\u0627\u0646 \u0627\u0644\u0622\u0646 \u0645\u0648\u0639\u062f \u0627\u0644\u0635\u0644\u0627\u0629"

    .line 96
    :goto_0
    sget-object p3, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object p3, p3, p1

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u062d\u0627\u0646 \u0627\u0644\u0622\u0646 \u0645\u0648\u0639\u062f \u0635\u0644\u0627\u0629 "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p3

    .line 97
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p2, " \u00b7 \u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0635\u0644\u0627\u0629\u060c \u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0641\u0644\u0627\u062d"

    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    add-int/lit16 p1, p1, 0xc8

    .line 98
    invoke-static {p0, v2, p3, p2, p1}, Lapp/mahmoud/muezzin/AdhanReceiver;->base(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Landroid/app/Notification$Builder;

    move-result-object p2

    const/4 p3, 0x1

    .line 99
    invoke-virtual {p2, p3}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    move-result-object p2

    new-instance p3, Landroid/app/Notification$Action$Builder;

    const-string v0, "\u0625\u064a\u0642\u0627\u0641"

    .line 100
    invoke-static {p0}, Lapp/mahmoud/muezzin/AdhanReceiver;->stopAdhan(Landroid/content/Context;)Landroid/app/PendingIntent;

    move-result-object v1

    const/4 v2, 0x0

    invoke-direct {p3, v2, v0, v1}, Landroid/app/Notification$Action$Builder;-><init>(Landroid/graphics/drawable/Icon;Ljava/lang/CharSequence;Landroid/app/PendingIntent;)V

    invoke-virtual {p3}, Landroid/app/Notification$Action$Builder;->build()Landroid/app/Notification$Action;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/app/Notification$Builder;->addAction(Landroid/app/Notification$Action;)Landroid/app/Notification$Builder;

    move-result-object p2

    .line 101
    invoke-virtual {p2}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object p2

    .line 102
    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/AdhanReceiver;->notify(Landroid/content/Context;ILandroid/app/Notification;)V

    return-void
.end method

.method static base(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Landroid/app/Notification$Builder;
    .locals 0

    .line 123
    new-instance p4, Landroid/app/Notification$Builder;

    invoke-direct {p4, p0, p1}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    const p1, 0x7f020001

    .line 124
    invoke-virtual {p4, p1}, Landroid/app/Notification$Builder;->setSmallIcon(I)Landroid/app/Notification$Builder;

    move-result-object p1

    const p4, -0xe58098

    .line 125
    invoke-virtual {p1, p4}, Landroid/app/Notification$Builder;->setColor(I)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 126
    invoke-virtual {p1, p2}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 127
    invoke-virtual {p1, p3}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    move-result-object p1

    new-instance p2, Landroid/app/Notification$BigTextStyle;

    invoke-direct {p2}, Landroid/app/Notification$BigTextStyle;-><init>()V

    .line 128
    invoke-virtual {p2, p3}, Landroid/app/Notification$BigTextStyle;->bigText(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/app/Notification$Builder;->setStyle(Landroid/app/Notification$Style;)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 129
    invoke-static {p0}, Lapp/mahmoud/muezzin/AdhanReceiver;->open(Landroid/content/Context;)Landroid/app/PendingIntent;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    move-result-object p1

    const-string p2, "alarm"

    .line 130
    invoke-virtual {p1, p2}, Landroid/app/Notification$Builder;->setCategory(Ljava/lang/String;)Landroid/app/Notification$Builder;

    move-result-object p1

    const/4 p2, 0x1

    .line 131
    invoke-virtual {p1, p2}, Landroid/app/Notification$Builder;->setVisibility(I)Landroid/app/Notification$Builder;

    move-result-object p1

    const/4 p3, 0x0

    .line 132
    invoke-virtual {p1, p3}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 133
    invoke-virtual {p1, p3}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 134
    invoke-virtual {p1, p3}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    move-result-object p1

    .line 135
    invoke-static {p0}, Lapp/mahmoud/muezzin/AdhanReceiver;->open(Landroid/content/Context;)Landroid/app/PendingIntent;

    move-result-object p0

    invoke-virtual {p1, p0, p2}, Landroid/app/Notification$Builder;->setFullScreenIntent(Landroid/app/PendingIntent;Z)Landroid/app/Notification$Builder;

    move-result-object p0

    return-object p0
.end method

.method static channel(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 1

    const-string v0, "notification"

    .line 68
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/app/NotificationManager;

    .line 69
    new-instance v0, Landroid/app/NotificationChannel;

    invoke-direct {v0, p1, p2, p3}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

    const/4 p1, 0x1

    .line 70
    invoke-virtual {v0, p1}, Landroid/app/NotificationChannel;->setShowBadge(Z)V

    const/4 p2, 0x4

    if-lt p3, p2, :cond_0

    .line 71
    invoke-virtual {v0, p1}, Landroid/app/NotificationChannel;->enableVibration(Z)V

    new-array p1, p2, [J

    fill-array-data p1, :array_0

    invoke-virtual {v0, p1}, Landroid/app/NotificationChannel;->setVibrationPattern([J)V

    .line 72
    :cond_0
    invoke-virtual {p0, v0}, Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V

    return-void

    nop

    :array_0
    .array-data 8
        0x0
        0x190
        0xc8
        0x190
    .end array-data
.end method

.method static clock(J)Ljava/lang/String;
    .locals 2

    .line 85
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    .line 86
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/16 p0, 0xb

    .line 87
    invoke-virtual {v0, p0}, Ljava/util/Calendar;->get(I)I

    move-result p0

    const/16 p1, 0xc

    invoke-virtual {v0, p1}, Ljava/util/Calendar;->get(I)I

    move-result v0

    .line 88
    rem-int/lit8 v1, p0, 0xc

    if-nez v1, :cond_0

    move v1, p1

    .line 89
    :cond_0
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->ar2(I)Ljava/lang/String;

    move-result-object v0

    if-lt p0, p1, :cond_1

    const-string p0, " \u0645"

    goto :goto_0

    :cond_1
    const-string p0, " \u0635"

    :goto_0
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, ":"

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method static missed(Landroid/content/Context;IJ)V
    .locals 7

    const-string v0, "\u0635\u0644\u0648\u0627\u062a \u0641\u0627\u062a\u062a"

    const/4 v1, 0x3

    const-string v2, "miss_ch"

    .line 114
    invoke-static {p0, v2, v0, v1}, Lapp/mahmoud/muezzin/AdhanReceiver;->channel(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;I)V

    .line 115
    sget-object v0, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v0, v0, p1

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "\u0641\u0627\u062a \u0623\u0630\u0627\u0646 "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 116
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    const-wide/32 v5, 0xea60

    mul-long/2addr p2, v5

    sub-long/2addr v3, p2

    invoke-static {v3, v4}, Lapp/mahmoud/muezzin/AdhanReceiver;->clock(J)Ljava/lang/String;

    move-result-object p2

    new-instance p3, Ljava/lang/StringBuilder;

    const-string v1, "\u0627\u0644\u0645\u0641\u0631\u0648\u0636 "

    invoke-direct {p3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p2, " \u00b7 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0643\u0627\u0646 \u0645\u063a\u0644\u0642\u0627\u064b. \u0627\u0636\u063a\u0637 \u0644\u0645\u0631\u0627\u062c\u0639\u0629 \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u062d\u0645\u0627\u064a\u0629"

    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    add-int/lit16 p1, p1, 0x190

    .line 118
    invoke-static {p0, v2, v0, p2, p1}, Lapp/mahmoud/muezzin/AdhanReceiver;->base(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Landroid/app/Notification$Builder;

    move-result-object p2

    const/4 p3, 0x1

    invoke-virtual {p2, p3}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    move-result-object p2

    invoke-virtual {p2}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object p2

    .line 119
    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/AdhanReceiver;->notify(Landroid/content/Context;ILandroid/app/Notification;)V

    return-void
.end method

.method static notify(Landroid/content/Context;ILandroid/app/Notification;)V
    .locals 1

    :try_start_0
    const-string v0, "notification"

    .line 140
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/app/NotificationManager;

    .line 141
    invoke-virtual {p0, p1, p2}, Landroid/app/NotificationManager;->notify(ILandroid/app/Notification;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method static open(Landroid/content/Context;)Landroid/app/PendingIntent;
    .locals 3

    .line 76
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/high16 v1, 0xc000000

    const/4 v2, 0x0

    invoke-static {p0, v2, v0, v1}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    return-object p0
.end method

.method static preAlert(Landroid/content/Context;II)V
    .locals 4

    const-string v0, "\u062a\u0646\u0628\u064a\u0647 \u0642\u0628\u0644 \u0627\u0644\u0623\u0630\u0627\u0646"

    const/4 v1, 0x4

    const-string v2, "pre_ch"

    .line 106
    invoke-static {p0, v2, v0, v1}, Lapp/mahmoud/muezzin/AdhanReceiver;->channel(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;I)V

    .line 107
    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p2

    sget-object v0, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v0, v0, p1

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "\u0628\u0627\u0642\u064a "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p2, " \u062f\u0642\u0627\u0626\u0642 \u0639\u0644\u0649 \u0635\u0644\u0627\u0629 "

    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    add-int/lit16 p1, p1, 0x12c

    const-string v0, "\u0627\u0633\u062a\u0639\u062f \u0644\u0644\u0635\u0644\u0627\u0629 \u00b7 \u062a\u0642\u0628\u0651\u0644 \u0627\u0644\u0644\u0647"

    .line 108
    invoke-static {p0, v2, p2, v0, p1}, Lapp/mahmoud/muezzin/AdhanReceiver;->base(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Landroid/app/Notification$Builder;

    move-result-object p2

    invoke-virtual {p2}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    move-result-object p2

    .line 109
    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/AdhanReceiver;->notify(Landroid/content/Context;ILandroid/app/Notification;)V

    return-void
.end method

.method static stopAdhan(Landroid/content/Context;)Landroid/app/PendingIntent;
    .locals 3

    .line 80
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v1, "stop"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    const/4 v1, 0x1

    const/high16 v2, 0xc000000

    .line 81
    invoke-static {p0, v1, v0, v2}, Landroid/app/PendingIntent;->getService(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    return-object p0
.end method


# virtual methods
.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 22

    move-object/from16 v1, p1

    move-object/from16 v0, p2

    const-string v2, "time"

    const-string v3, "prayer"

    const-string v4, "\u0641\u0634\u0644 \u062a\u0634\u063a\u064a\u0644 \u062e\u062f\u0645\u0629 \u0627\u0644\u0623\u0630\u0627\u0646: "

    const-string v5, "\u0641\u0634\u0644 \u0625\u0634\u0639\u0627\u0631 \u0627\u0644\u0635\u0644\u0627\u0629: "

    const-string v6, "\u0648\u0635\u0644 \u0645\u0646\u0628\u0647: "

    const-string v7, " (\u0645\u062a\u0623\u062e\u0631 "

    const-string v8, "\u062e\u0637\u0623 \u0641\u064a \u0645\u0633\u062a\u0642\u0628\u0644 \u0627\u0644\u0645\u0646\u0628\u0647: "

    const/4 v9, 0x0

    :try_start_0
    const-string v10, "type"

    .line 18
    invoke-virtual {v0, v10}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    .line 19
    invoke-virtual {v0, v3, v9}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    move-result v11

    const-wide/16 v12, 0x0

    .line 20
    invoke-virtual {v0, v2, v12, v13}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J

    move-result-wide v14

    const-string v0, "resched"

    .line 21
    invoke-virtual {v0, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_9

    if-eqz v0, :cond_0

    .line 63
    :try_start_1
    invoke-static {v1, v9}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :catchall_0
    return-void

    :cond_0
    :try_start_2
    const-string v0, "wake"

    .line 24
    invoke-virtual {v0, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_1

    invoke-static/range {p1 .. p1}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_9

    .line 63
    :try_start_3
    invoke-static {v1, v9}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :catchall_1
    return-void

    :cond_1
    :try_start_4
    const-string v0, "selftest"

    .line 26
    invoke-virtual {v0, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const-wide/32 v16, 0xea60

    if-eqz v0, :cond_2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    add-long v2, v2, v16

    invoke-static {v1, v2, v3}, Lapp/mahmoud/muezzin/Scheduler;->scheduleTest(Landroid/content/Context;J)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_9

    .line 63
    :try_start_5
    invoke-static {v1, v9}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    :catchall_2
    return-void

    .line 27
    :cond_2
    :try_start_6
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    invoke-static {v1, v12, v13}, Lapp/mahmoud/muezzin/Store;->setLastFired(Landroid/content/Context;J)V

    const/4 v0, 0x4

    .line 28
    invoke-static {v0, v11}, Ljava/lang/Math;->min(II)I

    move-result v0

    invoke-static {v9, v0}, Ljava/lang/Math;->max(II)I

    move-result v11

    .line 29
    new-instance v12, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v12, v1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 30
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v20

    move-object v0, v10

    const-wide/16 v9, 0x0

    cmp-long v18, v14, v9

    if-gtz v18, :cond_3

    move-wide/from16 v18, v14

    goto :goto_0

    :cond_3
    sub-long v20, v20, v14

    move-wide/from16 v18, v14

    .line 31
    div-long v13, v20, v16

    invoke-static {v9, v10, v13, v14}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v9

    .line 32
    :goto_0
    sget-object v13, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v13, v13, v11

    const-wide/16 v14, 0x1

    cmp-long v14, v9, v14

    if-lez v14, :cond_4

    new-instance v14, Ljava/lang/StringBuilder;

    invoke-direct {v14, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v14, v9, v10}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v7, " \u062f)"

    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    goto :goto_1

    :cond_4
    const-string v7, ""

    :goto_1
    new-instance v14, Ljava/lang/StringBuilder;

    invoke-direct {v14, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v6, " \u0635\u0644\u0627\u0629 "

    invoke-virtual {v14, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-static {v1, v6}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 33
    invoke-virtual {v12, v11}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v6
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_9

    const/4 v7, 0x2

    if-ne v6, v7, :cond_5

    const/4 v6, 0x0

    .line 63
    :try_start_7
    invoke-static {v1, v6}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    :catchall_3
    return-void

    :cond_5
    const-wide/16 v6, 0x2d

    cmp-long v6, v9, v6

    if-lez v6, :cond_6

    :try_start_8
    const-string v0, "\u062a\u0623\u062e\u0631 \u0627\u0644\u062a\u0646\u0628\u064a\u0647 \u0623\u0643\u062b\u0631 \u0645\u0646 45 \u062f\u0642\u064a\u0642\u0629"

    .line 36
    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 37
    invoke-static {v1, v11, v9, v10}, Lapp/mahmoud/muezzin/AdhanReceiver;->missed(Landroid/content/Context;IJ)V

    move-wide/from16 v6, v18

    .line 38
    invoke-virtual {v12, v6, v7}, Lapp/mahmoud/muezzin/Store;->markPlayed(J)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_9

    const/4 v2, 0x0

    .line 63
    :try_start_9
    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    :catchall_4
    return-void

    :cond_6
    move-wide/from16 v6, v18

    :try_start_a
    const-string v14, "adhan"

    .line 41
    invoke-virtual {v14, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v14

    if-eqz v14, :cond_9

    .line 42
    invoke-virtual {v12, v6, v7}, Lapp/mahmoud/muezzin/Store;->claim(J)Z

    move-result v0

    if-nez v0, :cond_7

    const-string v0, "\u062a\u0645 \u062a\u0634\u063a\u064a\u0644 \u0647\u0630\u0627 \u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0633\u0628\u0642\u0627\u064b\u060c \u062a\u062c\u0627\u0647\u0644 \u0627\u0644\u0645\u0643\u0631\u0631"

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_9

    const/4 v2, 0x0

    .line 63
    :try_start_b
    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    :catchall_5
    return-void

    .line 44
    :cond_7
    :try_start_c
    invoke-static {v1, v11, v9, v10}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    goto :goto_2

    :catchall_6
    move-exception v0

    move-object v9, v0

    :try_start_d
    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v9, Ljava/lang/StringBuilder;

    invoke-direct {v9, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v9, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 45
    :goto_2
    invoke-virtual {v12, v11}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v0

    if-nez v0, :cond_8

    .line 46
    new-instance v0, Landroid/content/Intent;

    const-class v5, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v0, v1, v5}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v0, v3, v11}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v0

    const-string v3, "file"

    invoke-virtual {v12, v11}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v0, v3, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0, v2, v6, v7}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_9

    .line 47
    :try_start_e
    invoke-virtual {v1, v0}, Landroid/content/Context;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_7

    goto :goto_3

    :catchall_7
    move-exception v0

    move-object v2, v0

    .line 51
    :try_start_f
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u2014 \u062a\u0634\u063a\u064a\u0644 \u0645\u0628\u0627\u0634\u0631"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_9

    .line 52
    :try_start_10
    invoke-virtual {v12, v11}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/DirectPlayer;->play(Landroid/content/Context;Ljava/lang/String;)V

    invoke-virtual {v12, v6, v7}, Lapp/mahmoud/muezzin/Store;->markPlayed(J)V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_8

    goto :goto_3

    .line 54
    :cond_8
    :try_start_11
    invoke-virtual {v12, v6, v7}, Lapp/mahmoud/muezzin/Store;->markPlayed(J)V

    goto :goto_3

    :cond_9
    const-string v2, "pre"

    .line 57
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_a

    .line 58
    invoke-virtual {v12}, Lapp/mahmoud/muezzin/Store;->pre()I

    move-result v0

    invoke-static {v1, v11, v0}, Lapp/mahmoud/muezzin/AdhanReceiver;->preAlert(Landroid/content/Context;II)V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_9

    :catchall_8
    :cond_a
    :goto_3
    const/4 v2, 0x0

    .line 63
    :goto_4
    :try_start_12
    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_a

    goto :goto_5

    :catchall_9
    move-exception v0

    .line 61
    :try_start_13
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_b

    const/4 v2, 0x0

    goto :goto_4

    :catchall_a
    :goto_5
    return-void

    :catchall_b
    move-exception v0

    const/4 v2, 0x0

    .line 63
    :try_start_14
    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_c

    .line 64
    :catchall_c
    throw v0
.end method
