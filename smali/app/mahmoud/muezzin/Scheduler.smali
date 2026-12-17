.class public Lapp/mahmoud/muezzin/Scheduler;
.super Ljava/lang/Object;
.source "Scheduler.java"


# static fields
.field static final BACKUP_MIN:I = 0x4

.field static final CATCHUP_GRACE_MIN:I = 0x2d

.field static final CODE_ACT:I = 0x2bc

.field static final CODE_BACKUP:I = 0x1f4

.field static final CODE_RESCHED:I = 0x64

.field static final CODE_WATCH:I = 0xc8

.field static final IDX:[I

.field static final WATCH_MINUTES:I = 0x5

.field static volatile lastError:Ljava/lang/String;

.field static lastNext:[I

.field static volatile lastRepairWall:J


# direct methods
.method static constructor <clinit>()V
    .locals 5

    const/4 v0, 0x4

    const/4 v1, 0x5

    const/4 v2, 0x0

    const/4 v3, 0x2

    const/4 v4, 0x3

    .line 24
    filled-new-array {v2, v3, v4, v0, v1}, [I

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    const/4 v0, 0x0

    .line 36
    sput-object v0, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    const-wide/16 v0, 0x0

    .line 96
    sput-wide v0, Lapp/mahmoud/muezzin/Scheduler;->lastRepairWall:J

    .line 251
    filled-new-array {v2}, [I

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V
    .locals 3

    const/high16 v0, 0x24000000

    .line 301
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v1, p0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-static {p0, p2, v1, v0}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v1

    if-eqz v1, :cond_0

    .line 302
    invoke-virtual {p1, v1}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V

    invoke-virtual {v1}, Landroid/app/PendingIntent;->cancel()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 305
    :catchall_0
    :cond_0
    :try_start_1
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lapp/mahmoud/muezzin/AdhanActivity;

    invoke-direct {v1, p0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-static {p0, p2, v1, v0}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    if-eqz p0, :cond_1

    .line 306
    invoke-virtual {p1, p0}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V

    invoke-virtual {p0}, Landroid/app/PendingIntent;->cancel()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    :cond_1
    return-void
.end method

.method public static catchUp(Landroid/content/Context;IZ)I
    .locals 16

    move-object/from16 v0, p0

    .line 201
    new-instance v1, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v1, v0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x0

    .line 205
    :try_start_0
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v3

    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4, v2}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    move-result-object v3

    .line 206
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v4

    iget-wide v6, v3, Landroid/content/pm/PackageInfo;->lastUpdateTime:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    sub-long/2addr v4, v6

    const-wide/32 v6, 0x927c0

    cmp-long v3, v4, v6

    if-gez v3, :cond_0

    return v2

    .line 208
    :catchall_0
    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    const/4 v5, -0x1

    move v6, v2

    :goto_0
    if-gtz v5, :cond_b

    .line 211
    invoke-static {v1, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v7

    move v8, v2

    :goto_1
    const/4 v9, 0x5

    if-ge v8, v9, :cond_a

    .line 213
    sget-object v9, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v9, v9, v8

    aget-wide v9, v7, v9

    cmp-long v11, v9, v3

    if-lez v11, :cond_1

    move/from16 v13, p1

    goto/16 :goto_3

    :cond_1
    sub-long v11, v3, v9

    const-wide/32 v13, 0xea60

    .line 215
    div-long/2addr v11, v13

    move/from16 v13, p1

    int-to-long v14, v13

    cmp-long v14, v11, v14

    if-lez v14, :cond_2

    goto/16 :goto_3

    .line 217
    :cond_2
    invoke-virtual {v1, v8}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v14

    const/4 v15, 0x2

    if-ne v14, v15, :cond_3

    goto/16 :goto_3

    .line 218
    :cond_3
    invoke-virtual {v1, v9, v10}, Lapp/mahmoud/muezzin/Store;->claim(J)Z

    move-result v14

    if-nez v14, :cond_5

    .line 221
    invoke-virtual {v1, v9, v10}, Lapp/mahmoud/muezzin/Store;->played(J)Z

    move-result v14

    if-nez v14, :cond_9

    invoke-virtual {v1, v9, v10}, Lapp/mahmoud/muezzin/Store;->attempts(J)I

    move-result v14

    const/4 v15, 0x3

    if-lt v14, v15, :cond_4

    goto/16 :goto_3

    .line 222
    :cond_4
    sget-object v14, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v14, v14, v8

    new-instance v15, Ljava/lang/StringBuilder;

    const-string v2, "\u0625\u0639\u0627\u062f\u0629 \u0645\u062d\u0627\u0648\u0644\u0629 \u0623\u0630\u0627\u0646 "

    invoke-direct {v15, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v15, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " (\u0627\u062a\u062d\u062c\u0632 \u0642\u0628\u0644 \u0643\u062f\u0647 \u0648\u0645\u0627 \u0627\u0634\u062a\u063a\u0644\u0634)"

    invoke-virtual {v15, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :cond_5
    add-int/lit8 v6, v6, 0x1

    if-eqz p2, :cond_8

    .line 226
    sget-object v2, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v2, v2, v8

    new-instance v14, Ljava/lang/StringBuilder;

    const-string v15, "\u0627\u0644\u0645\u0631\u0627\u0642\u0628: \u0623\u0630\u0627\u0646 "

    invoke-direct {v14, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v14, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " \u0645\u062a\u0623\u062e\u0631 "

    invoke-virtual {v14, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14, v11, v12}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v2, " \u062f"

    invoke-virtual {v14, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 227
    invoke-virtual {v1, v8}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v2

    if-nez v2, :cond_7

    .line 232
    :try_start_1
    new-instance v2, Landroid/content/Intent;

    const-class v14, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v2, v0, v14}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v14, "prayer"

    invoke-virtual {v2, v14, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v2

    const-string v14, "file"

    invoke-virtual {v1, v8}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v2, v14, v15}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v2

    const-string v14, "time"

    invoke-virtual {v2, v14, v9, v10}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/content/Context;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    const/4 v2, 0x1

    goto :goto_2

    :catchall_1
    const-string v2, "\u062a\u0639\u0630\u0651\u0631 \u0628\u062f\u0621 \u062e\u062f\u0645\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0646 \u0627\u0644\u062e\u0644\u0641\u064a\u0629\u060c \u062a\u0634\u063a\u064a\u0644 \u0645\u0628\u0627\u0634\u0631"

    .line 235
    invoke-static {v0, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    const/4 v2, 0x0

    :goto_2
    if-nez v2, :cond_6

    .line 237
    :try_start_2
    invoke-virtual {v1, v8}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2}, Lapp/mahmoud/muezzin/DirectPlayer;->play(Landroid/content/Context;Ljava/lang/String;)V

    invoke-virtual {v1, v9, v10}, Lapp/mahmoud/muezzin/Store;->markPlayed(J)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 238
    :catchall_2
    :cond_6
    :try_start_3
    invoke-static {v0, v8, v11, v12}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    goto :goto_3

    .line 239
    :cond_7
    invoke-static {v0, v8, v11, v12}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V

    goto :goto_3

    .line 241
    :cond_8
    sget-object v2, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v2, v2, v8

    new-instance v9, Ljava/lang/StringBuilder;

    const-string v10, "\u0641\u0627\u062a \u0623\u0630\u0627\u0646 "

    invoke-direct {v9, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " (\u0643\u0627\u0646 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u063a\u0644\u0642\u0627\u064b)"

    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 242
    invoke-static {v0, v8, v11, v12}, Lapp/mahmoud/muezzin/AdhanReceiver;->missed(Landroid/content/Context;IJ)V

    :catchall_3
    :cond_9
    :goto_3
    add-int/lit8 v8, v8, 0x1

    const/4 v2, 0x0

    goto/16 :goto_1

    :cond_a
    move/from16 v13, p1

    add-int/lit8 v5, v5, 0x1

    const/4 v2, 0x0

    goto/16 :goto_0

    :cond_b
    if-lez v6, :cond_c

    .line 246
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u0645\u0639\u0627\u0644\u062c\u0629 \u0645\u0627 \u0641\u0627\u062a: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :cond_c
    return v6
.end method

.method static codesFor(II)[I
    .locals 1

    mul-int/lit8 p0, p0, 0x14

    mul-int/lit8 p1, p1, 0x2

    add-int/2addr p0, p1

    add-int/lit16 p1, p0, 0x2bc

    add-int/lit16 v0, p0, 0x1f4

    .line 273
    filled-new-array {p0, p1, v0}, [I

    move-result-object p0

    return-object p0
.end method

.method public static held(Landroid/content/Context;I)Z
    .locals 5

    const/4 v0, 0x0

    .line 279
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v1, p0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/high16 v2, 0x24000000

    invoke-static {p0, p1, v1, v2}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v1

    const/4 v3, 0x1

    if-eqz v1, :cond_0

    return v3

    .line 281
    :cond_0
    new-instance v1, Landroid/content/Intent;

    const-class v4, Lapp/mahmoud/muezzin/AdhanActivity;

    invoke-direct {v1, p0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-static {p0, p1, v1, v2}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz p0, :cond_1

    move v0, v3

    :catchall_0
    :cond_1
    return v0
.end method

.method public static heldCount(Landroid/content/Context;)I
    .locals 5

    .line 288
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->nextSlot(Landroid/content/Context;)[I

    move-result-object v0

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return v1

    .line 291
    :cond_0
    aget v2, v0, v1

    const/4 v3, 0x1

    aget v0, v0, v3

    invoke-static {v2, v0}, Lapp/mahmoud/muezzin/Scheduler;->codesFor(II)[I

    move-result-object v0

    array-length v2, v0

    move v3, v1

    :goto_0
    if-ge v1, v2, :cond_2

    aget v4, v0, v1

    invoke-static {p0, v4}, Lapp/mahmoud/muezzin/Scheduler;->held(Landroid/content/Context;I)Z

    move-result v4

    if-eqz v4, :cond_1

    add-int/lit8 v3, v3, 0x1

    :cond_1
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_2
    return v3
.end method

.method public static nextAdhan(Landroid/content/Context;)J
    .locals 3

    .line 253
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->nextSlot(Landroid/content/Context;)[I

    move-result-object v0

    if-nez v0, :cond_0

    const-wide/16 v0, 0x0

    return-wide v0

    .line 255
    :cond_0
    new-instance v1, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    const/4 p0, 0x0

    .line 256
    aget p0, v0, p0

    invoke-static {v1, p0}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object p0

    sget-object v1, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    const/4 v2, 0x1

    aget v0, v0, v2

    aget v0, v1, v0

    aget-wide v0, p0, v0

    return-wide v0
.end method

.method public static nextSlot(Landroid/content/Context;)[I
    .locals 8

    .line 261
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 262
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    const/4 p0, 0x0

    move v3, p0

    :goto_0
    const/4 v4, 0x3

    if-ge v3, v4, :cond_2

    .line 264
    invoke-static {v0, v3}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v4

    move v5, p0

    :goto_1
    const/4 v6, 0x5

    if-ge v5, v6, :cond_1

    .line 265
    invoke-virtual {v0, v5}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v6

    const/4 v7, 0x2

    if-eq v6, v7, :cond_0

    sget-object v6, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v6, v6, v5

    aget-wide v6, v4, v6

    cmp-long v6, v6, v1

    if-lez v6, :cond_0

    sget-object v0, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    aput v5, v0, p0

    filled-new-array {v3, v5}, [I

    move-result-object p0

    return-object p0

    :cond_0
    add-int/lit8 v5, v5, 0x1

    goto :goto_1

    :cond_1
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_2
    const/4 p0, 0x0

    return-object p0
.end method

.method static pi(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;
    .locals 1

    const/high16 v0, 0x4000000

    or-int/2addr p3, v0

    .line 296
    invoke-static {p0, p1, p2, p3}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    return-object p0
.end method

.method public static rearm(Landroid/content/Context;Ljava/lang/String;Z)V
    .locals 6

    .line 142
    invoke-static {p0}, Lapp/mahmoud/muezzin/Store;->lastRearmWall(Landroid/content/Context;)J

    move-result-wide v0

    .line 143
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    .line 144
    invoke-static {p0, p1, v2, v3}, Lapp/mahmoud/muezzin/Store;->setLastRearm(Landroid/content/Context;Ljava/lang/String;J)V

    .line 145
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u0625\u0639\u0627\u062f\u0629 \u062c\u062f\u0648\u0644\u0629: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    const-wide/16 v4, 0x0

    cmp-long p1, v0, v4

    if-lez p1, :cond_0

    sub-long/2addr v2, v0

    const-wide/32 v0, 0x16e360

    cmp-long p1, v2, v0

    if-lez p1, :cond_0

    const-wide/32 v0, 0xea60

    .line 147
    div-long/2addr v2, v0

    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0643\u0627\u0646 \u0645\u0648\u0642\u0648\u0641 "

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v0, " \u062f\u0642\u064a\u0642\u0629 (\u0645\u0641\u064a\u0634 \u0623\u064a \u062a\u0634\u063a\u064a\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629)"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :cond_0
    const/4 p1, 0x0

    .line 148
    :try_start_0
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception p1

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u062e\u0637\u0623 \u0625\u0639\u0627\u062f\u0629 \u062c\u062f\u0648\u0644\u0629: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_0
    if-eqz p2, :cond_1

    const/16 p1, 0x2d

    const/4 p2, 0x1

    .line 150
    :try_start_1
    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/Scheduler;->catchUp(Landroid/content/Context;IZ)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_1

    :catchall_1
    move-exception p1

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "\u062e\u0637\u0623 \u062a\u0639\u0648\u064a\u0636 \u0641\u0627\u0626\u062a: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :cond_1
    :goto_1
    return-void
.end method

.method static repairIfMissing(Landroid/content/Context;Landroid/app/AlarmManager;)V
    .locals 19

    move-object/from16 v10, p0

    move-object/from16 v11, p1

    .line 100
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide v12

    const-wide/16 v0, 0x0

    cmp-long v0, v12, v0

    if-lez v0, :cond_a

    if-nez v11, :cond_0

    goto/16 :goto_5

    :cond_0
    const-wide/32 v14, 0x2bf20

    const/16 v16, 0x1

    const/4 v9, 0x0

    .line 104
    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/app/AlarmManager;->getNextAlarmClock()Landroid/app/AlarmManager$AlarmClockInfo;

    move-result-object v0

    if-eqz v0, :cond_1

    .line 105
    invoke-virtual {v0}, Landroid/app/AlarmManager$AlarmClockInfo;->getTriggerTime()J

    move-result-wide v0

    sub-long/2addr v0, v12

    invoke-static {v0, v1}, Ljava/lang/Math;->abs(J)J

    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    cmp-long v0, v0, v14

    if-lez v0, :cond_2

    :cond_1
    move/from16 v0, v16

    goto :goto_0

    :catchall_0
    :cond_2
    move v0, v9

    :goto_0
    if-nez v0, :cond_3

    .line 107
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->heldCount(Landroid/content/Context;)I

    move-result v1

    if-nez v1, :cond_3

    move/from16 v0, v16

    :cond_3
    if-nez v0, :cond_4

    return-void

    .line 109
    :cond_4
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->nextSlot(Landroid/content/Context;)[I

    move-result-object v0

    if-nez v0, :cond_5

    return-void

    .line 111
    :cond_5
    aget v7, v0, v16

    .line 112
    aget v0, v0, v9

    mul-int/lit8 v0, v0, 0x14

    mul-int/lit8 v1, v7, 0x2

    add-int v8, v0, v1

    const-string v6, "adhan"

    const/16 v17, 0x1

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move v2, v8

    move-wide v3, v12

    move v5, v7

    move/from16 v18, v7

    move v14, v8

    move-wide v7, v12

    move v15, v9

    move/from16 v9, v17

    .line 113
    invoke-static/range {v0 .. v9}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    add-int/lit8 v2, v14, 0x1

    const-string v6, "adhan_act"

    const/4 v9, 0x1

    move/from16 v5, v18

    .line 114
    invoke-static/range {v0 .. v9}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    .line 117
    :try_start_1
    invoke-virtual/range {p1 .. p1}, Landroid/app/AlarmManager;->getNextAlarmClock()Landroid/app/AlarmManager$AlarmClockInfo;

    move-result-object v0

    if-eqz v0, :cond_7

    .line 118
    invoke-virtual {v0}, Landroid/app/AlarmManager$AlarmClockInfo;->getTriggerTime()J

    move-result-wide v0

    sub-long/2addr v0, v12

    invoke-static {v0, v1}, Ljava/lang/Math;->abs(J)J

    move-result-wide v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    const-wide/32 v2, 0x2bf20

    cmp-long v0, v0, v2

    if-lez v0, :cond_6

    goto :goto_1

    :cond_6
    move/from16 v16, v15

    :cond_7
    :goto_1
    move/from16 v9, v16

    goto :goto_2

    :catchall_1
    move v9, v15

    :goto_2
    if-eqz v9, :cond_8

    .line 123
    :try_start_2
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v0, v10, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v1, "prayer"
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    move/from16 v2, v18

    .line 124
    :try_start_3
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v0

    const-string v1, "type"

    const-string v3, "adhan"

    invoke-virtual {v0, v1, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    const-string v1, "time"

    invoke-virtual {v0, v1, v12, v13}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v0

    const/high16 v1, 0x8000000

    .line 123
    invoke-static {v10, v14, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->pi(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    invoke-virtual {v11, v15, v12, v13, v0}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    goto :goto_3

    :catchall_2
    :cond_8
    move/from16 v2, v18

    .line 128
    :catchall_3
    :goto_3
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    .line 129
    sget-wide v3, Lapp/mahmoud/muezzin/Scheduler;->lastRepairWall:J

    sub-long v3, v0, v3

    const-wide/32 v5, 0x493e0

    cmp-long v3, v3, v5

    if-lez v3, :cond_a

    .line 130
    sput-wide v0, Lapp/mahmoud/muezzin/Scheduler;->lastRepairWall:J

    .line 131
    sget-object v3, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v2, v3, v2

    if-eqz v9, :cond_9

    const-string v3, " (\u0628\u0627\u0644\u0637\u0631\u064a\u0642\u0629 \u0627\u0644\u0627\u062d\u062a\u064a\u0627\u0637\u064a\u0629)"

    goto :goto_4

    :cond_9
    const-string v3, ""

    :goto_4
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u0625\u0635\u0644\u0627\u062d \u062a\u0644\u0642\u0627\u0626\u064a: \u0645\u0646\u0628\u0647 "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " \u0643\u0627\u0646 \u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645 \u2014 \u0627\u062a\u0633\u062c\u0644 \u062a\u0627\u0646\u064a"

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v10, v2}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 133
    :try_start_4
    new-instance v2, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v2, v10}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {v2, v0, v1}, Lapp/mahmoud/muezzin/Store;->setRepairPending(J)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    :catchall_4
    :cond_a
    :goto_5
    return-void
.end method

.method public static scheduleAll(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x1

    .line 33
    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;Z)V

    return-void
.end method

.method public static scheduleAll(Landroid/content/Context;Z)V
    .locals 25

    move-object/from16 v11, p0

    .line 39
    new-instance v12, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v12, v11}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    const-string v0, "alarm"

    .line 40
    invoke-virtual {v11, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    move-object v13, v0

    check-cast v13, Landroid/app/AlarmManager;

    .line 41
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v14

    const/4 v10, 0x0

    move v8, v10

    move v9, v8

    :goto_0
    const/4 v0, 0x3

    if-ge v8, v0, :cond_5

    .line 45
    :try_start_0
    invoke-static {v12, v8}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v16
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    move/from16 v17, v9

    move v9, v10

    :goto_1
    const/4 v0, 0x5

    if-ge v9, v0, :cond_4

    .line 49
    :try_start_1
    sget-object v0, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v0, v0, v9

    aget-wide v18, v16, v0

    .line 50
    invoke-virtual {v12, v9}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v0

    mul-int/lit8 v1, v8, 0x14

    mul-int/lit8 v2, v9, 0x2

    add-int v7, v1, v2

    const/4 v1, 0x2

    if-ne v0, v1, :cond_0

    .line 53
    invoke-static {v11, v13, v7}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    add-int/lit8 v0, v7, 0x1

    invoke-static {v11, v13, v0}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    add-int/lit16 v0, v7, 0x1f4

    .line 54
    invoke-static {v11, v13, v0}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    add-int/lit16 v7, v7, 0x2bc

    invoke-static {v11, v13, v7}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    move/from16 v22, v8

    move/from16 v23, v9

    goto/16 :goto_5

    :cond_0
    cmp-long v0, v18, v14

    if-lez v0, :cond_1

    const-string v0, "adhan"
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    const/16 v20, 0x1

    move-object/from16 v1, p0

    move-object v2, v13

    move v3, v7

    move-wide/from16 v4, v18

    move v6, v9

    move/from16 v21, v7

    move-object v7, v0

    move/from16 v22, v8

    move/from16 v23, v9

    move-wide/from16 v8, v18

    move/from16 v10, v20

    .line 59
    :try_start_2
    invoke-static/range {v1 .. v10}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    move/from16 v0, v21

    add-int/lit16 v3, v0, 0x2bc

    const-string v7, "adhan_act"

    const/4 v10, 0x1

    move-object/from16 v1, p0

    move-object v2, v13

    move-wide/from16 v4, v18

    move/from16 v6, v23

    move-wide/from16 v8, v18

    .line 60
    invoke-static/range {v1 .. v10}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    add-int/lit8 v17, v17, 0x1

    goto :goto_2

    :cond_1
    move v0, v7

    move/from16 v22, v8

    move/from16 v23, v9

    .line 62
    invoke-static {v11, v13, v0}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    add-int/lit16 v7, v0, 0x2bc

    invoke-static {v11, v13, v7}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    :goto_2
    const-wide/32 v1, 0x3a980

    add-long v4, v18, v1

    cmp-long v1, v4, v14

    if-lez v1, :cond_2

    add-int/lit16 v3, v0, 0x1f4

    const-string v7, "adhan"

    const/4 v10, 0x1

    move-object/from16 v1, p0

    move-object v2, v13

    move/from16 v6, v23

    move-wide/from16 v8, v18

    .line 64
    invoke-static/range {v1 .. v10}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    goto :goto_3

    :cond_2
    add-int/lit16 v7, v0, 0x1f4

    .line 65
    invoke-static {v11, v13, v7}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V

    .line 66
    :goto_3
    invoke-virtual {v12}, Lapp/mahmoud/muezzin/Store;->pre()I

    move-result v1

    int-to-long v2, v1

    const-wide/32 v4, 0xea60

    mul-long/2addr v2, v4

    sub-long v4, v18, v2

    if-lez v1, :cond_3

    cmp-long v1, v4, v14

    if-lez v1, :cond_3

    add-int/lit8 v3, v0, 0x1

    const-string v7, "pre"

    const/4 v10, 0x0

    move-object/from16 v1, p0

    move-object v2, v13

    move/from16 v6, v23

    move-wide/from16 v8, v18

    .line 68
    invoke-static/range {v1 .. v10}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    goto :goto_5

    :cond_3
    add-int/lit8 v7, v0, 0x1

    .line 69
    invoke-static {v11, v13, v7}, Lapp/mahmoud/muezzin/Scheduler;->cancel(Landroid/content/Context;Landroid/app/AlarmManager;I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_5

    :catchall_0
    move-exception v0

    goto :goto_4

    :catchall_1
    move-exception v0

    move/from16 v22, v8

    move/from16 v23, v9

    .line 71
    :goto_4
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v1

    sput-object v1, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    .line 72
    sget-object v1, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v1, v1, v23

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u062e\u0637\u0623 \u062c\u062f\u0648\u0644\u0629 "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, ": "

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v11, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_5
    add-int/lit8 v9, v23, 0x1

    move/from16 v8, v22

    const/4 v10, 0x0

    goto/16 :goto_1

    :cond_4
    move/from16 v22, v8

    move/from16 v9, v17

    goto :goto_6

    :catchall_2
    move/from16 v22, v8

    :goto_6
    add-int/lit8 v8, v22, 0x1

    const/4 v10, 0x0

    goto/16 :goto_0

    .line 78
    :cond_5
    :try_start_3
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    const/4 v1, 0x6

    const/4 v2, 0x1

    .line 79
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->add(II)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    const/16 v1, 0xb

    const/4 v12, 0x0

    .line 80
    :try_start_4
    invoke-virtual {v0, v1, v12}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xc

    const/16 v2, 0xa

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xd

    invoke-virtual {v0, v1, v12}, Ljava/util/Calendar;->set(II)V

    const/16 v3, 0x64

    .line 81
    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v4

    const/4 v6, 0x0

    const-string v7, "resched"
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    const-wide/16 v14, 0x0

    const/4 v10, 0x0

    move-object/from16 v1, p0

    move-object v2, v13

    move/from16 v24, v9

    move-wide v8, v14

    :try_start_5
    invoke-static/range {v1 .. v10}, Lapp/mahmoud/muezzin/Scheduler;->set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;

    .line 82
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleWatchdog(Landroid/content/Context;)V

    .line 83
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    goto :goto_8

    :catchall_3
    move-exception v0

    goto :goto_7

    :catchall_4
    move-exception v0

    move/from16 v24, v9

    goto :goto_7

    :catchall_5
    move-exception v0

    move/from16 v24, v9

    const/4 v12, 0x0

    .line 84
    :goto_7
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u062e\u0637\u0623 \u0641\u064a \u0646\u0628\u0636\u0629 \u0627\u0644\u062d\u0645\u0627\u064a\u0629: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v11, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 86
    :goto_8
    :try_start_6
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide v0

    if-eqz p1, :cond_7

    const-wide/16 v2, 0x0

    cmp-long v2, v0, v2

    if-nez v2, :cond_6

    const-string v0, "\u0644\u0627 \u064a\u0648\u062c\u062f"

    goto :goto_9

    .line 87
    :cond_6
    sget-object v2, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    sget-object v3, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    aget v3, v3, v12

    aget-object v2, v2, v3

    new-instance v3, Ljava/text/SimpleDateFormat;

    const-string v4, "d/M HH:mm"

    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v3, v4, v5}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v4, Ljava/util/Date;

    invoke-direct {v4, v0, v1}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v3, v4}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_9
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "\u062c\u062f\u0648\u0644\u0629: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move/from16 v9, v24

    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v2, " \u0645\u0646\u0628\u0647 \u00b7 \u0627\u0644\u0623\u0630\u0627\u0646 \u0627\u0644\u0642\u0627\u062f\u0645 "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v11, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 92
    :catchall_6
    :cond_7
    :try_start_7
    invoke-static {v11, v13}, Lapp/mahmoud/muezzin/Scheduler;->repairIfMissing(Landroid/content/Context;Landroid/app/AlarmManager;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_7

    .line 93
    :catchall_7
    :try_start_8
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_8

    :catchall_8
    return-void
.end method

.method public static scheduleTest(Landroid/content/Context;J)Z
    .locals 9

    const-string v0, "\u0627\u062e\u062a\u0628\u0627\u0631: \u0645\u0646\u0628\u0647 \u062d\u0642\u064a\u0642\u064a \u0628\u0639\u062f "

    const/4 v1, 0x0

    :try_start_0
    const-string v2, "alarm"

    .line 157
    invoke-virtual {p0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/app/AlarmManager;

    .line 158
    new-instance v3, Landroid/content/Intent;

    const-class v4, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v3, p0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v4, "prayer"

    const/4 v5, 0x1

    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v3

    const-string v4, "type"

    const-string v6, "adhan"

    invoke-virtual {v3, v4, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v3

    const-string v4, "time"

    .line 159
    invoke-virtual {v3, v4, p1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v3

    const-string v4, "test"

    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    move-result-object v3

    const/16 v4, 0x3b7

    const/high16 v6, 0xc000000

    .line 160
    invoke-static {p0, v4, v3, v6}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v3

    .line 161
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v6, 0x1f

    if-lt v4, v6, :cond_1

    invoke-virtual {v2}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v4

    if-eqz v4, :cond_0

    goto :goto_0

    :cond_0
    move v4, v1

    goto :goto_1

    :cond_1
    :goto_0
    move v4, v5

    :goto_1
    if-eqz v4, :cond_2

    .line 163
    new-instance v6, Landroid/content/Intent;

    const-class v7, Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v6, p0, v7}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/high16 v7, 0x4000000

    const/16 v8, 0x384

    invoke-static {p0, v8, v6, v7}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v6

    .line 164
    new-instance v7, Landroid/app/AlarmManager$AlarmClockInfo;

    invoke-direct {v7, p1, p2, v6}, Landroid/app/AlarmManager$AlarmClockInfo;-><init>(JLandroid/app/PendingIntent;)V

    invoke-virtual {v2, v7, v3}, Landroid/app/AlarmManager;->setAlarmClock(Landroid/app/AlarmManager$AlarmClockInfo;Landroid/app/PendingIntent;)V

    goto :goto_2

    .line 166
    :cond_2
    invoke-virtual {v2, v1, p1, p2, v3}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    .line 168
    :goto_2
    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/Store;->setLastSet(Landroid/content/Context;J)V

    .line 169
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    sub-long/2addr p1, v2

    const-wide/16 v2, 0x3e8

    div-long/2addr p1, v2

    if-eqz v4, :cond_3

    const-string v2, ""

    goto :goto_3

    :cond_3
    const-string v2, " (\u0628\u062f\u0648\u0646 \u062f\u0642\u0629: \u0625\u0630\u0646 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629 \u0645\u063a\u0644\u0642)"

    :goto_3
    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string p1, " \u062b\u0627\u0646\u064a\u0629"

    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    return v5

    :catchall_0
    move-exception p1

    .line 172
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object p2

    sput-object p2, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    .line 173
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "\u0627\u062e\u062a\u0628\u0627\u0631: \u0641\u0634\u0644 \u0636\u0628\u0637 \u0627\u0644\u0645\u0646\u0628\u0647 "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    return v1
.end method

.method public static scheduleWatchdog(Landroid/content/Context;)V
    .locals 6

    const-string v0, "alarm"

    .line 180
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    .line 181
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    const-wide/32 v3, 0x493e0

    add-long/2addr v1, v3

    .line 182
    new-instance v3, Landroid/content/Intent;

    const-class v4, Lapp/mahmoud/muezzin/WatchdogReceiver;

    invoke-direct {v3, p0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/16 v4, 0xc8

    const/high16 v5, 0xc000000

    .line 183
    invoke-static {p0, v4, v3, v5}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    const/4 v3, 0x0

    .line 185
    :try_start_0
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v5, 0x1f

    if-lt v4, v5, :cond_1

    invoke-virtual {v0}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v4

    if-eqz v4, :cond_0

    goto :goto_0

    .line 186
    :cond_0
    invoke-virtual {v0, v3, v1, v2, p0}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    goto :goto_1

    .line 185
    :cond_1
    :goto_0
    invoke-virtual {v0, v3, v1, v2, p0}, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 188
    :catch_0
    :try_start_1
    invoke-virtual {v0, v3, v1, v2, p0}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    :goto_1
    return-void
.end method

.method static set(Landroid/content/Context;Landroid/app/AlarmManager;IJILjava/lang/String;JZ)Ljava/lang/String;
    .locals 5

    const-string v0, "adhan_act"

    .line 313
    invoke-virtual {v0, p6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const-string v1, "time"

    const-string v2, "type"

    const-string v3, "prayer"

    if-eqz v0, :cond_0

    .line 314
    new-instance v0, Landroid/content/Intent;

    const-class v4, Lapp/mahmoud/muezzin/AdhanActivity;

    invoke-direct {v0, p0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v0, v3, p5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0, v1, p7, p8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0, v2, p6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    const/high16 v1, 0xc000000

    .line 315
    invoke-static {p0, p2, v0, v1}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p2

    goto :goto_0

    .line 317
    :cond_0
    new-instance v0, Landroid/content/Intent;

    const-class v4, Lapp/mahmoud/muezzin/AdhanReceiver;

    invoke-direct {v0, p0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 318
    invoke-virtual {v0, v3, p5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v3

    invoke-virtual {v3, v2, p6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v2

    invoke-virtual {v2, v1, p7, p8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    const/high16 v1, 0x8000000

    .line 319
    invoke-static {p0, p2, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->pi(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p2

    .line 321
    :goto_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1f

    const/4 v2, 0x0

    if-lt v0, v1, :cond_2

    invoke-virtual {p1}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v0

    if-eqz v0, :cond_1

    goto :goto_1

    :cond_1
    move v0, v2

    goto :goto_2

    :cond_2
    :goto_1
    const/4 v0, 0x1

    :goto_2
    const-string v1, "adhan"

    if-eqz p9, :cond_3

    if-eqz v0, :cond_3

    .line 325
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    const-class v3, Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v0, p0, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const/high16 v3, 0x4000000

    const/16 v4, 0x384

    invoke-static {p0, v4, v0, v3}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    .line 326
    new-instance v3, Landroid/app/AlarmManager$AlarmClockInfo;

    invoke-direct {v3, p3, p4, v0}, Landroid/app/AlarmManager$AlarmClockInfo;-><init>(JLandroid/app/PendingIntent;)V

    invoke-virtual {p1, v3, p2}, Landroid/app/AlarmManager;->setAlarmClock(Landroid/app/AlarmManager$AlarmClockInfo;Landroid/app/PendingIntent;)V

    const-string v0, "\u0645\u0646\u0628\u0647 \u0646\u0638\u0627\u0645 (AlarmClock)"

    goto :goto_3

    :cond_3
    if-eqz v0, :cond_4

    .line 329
    invoke-virtual {p1, v2, p3, p4, p2}, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    const-string v0, "\u062f\u0642\u064a\u0642 (Exact)"

    goto :goto_3

    .line 332
    :cond_4
    invoke-virtual {p1, v2, p3, p4, p2}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    const-string v0, "\u063a\u064a\u0631 \u062f\u0642\u064a\u0642 (\u0628\u062f\u0648\u0646 \u0625\u0630\u0646)"

    .line 335
    :goto_3
    invoke-virtual {v1, p6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_5

    if-eqz p9, :cond_5

    invoke-static {p0, p3, p4}, Lapp/mahmoud/muezzin/Store;->setLastSet(Landroid/content/Context;J)V

    const/4 p9, 0x0

    sput-object p9, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_4

    :catchall_0
    move-exception p9

    .line 337
    invoke-virtual {p9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    .line 338
    sget-object v0, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    const/4 v3, 0x4

    invoke-static {v3, p5}, Ljava/lang/Math;->min(II)I

    move-result p5

    invoke-static {v2, p5}, Ljava/lang/Math;->max(II)I

    move-result p5

    aget-object p5, v0, p5

    invoke-static {p9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p9

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v3, "\u0641\u0634\u0644 \u0636\u0628\u0637 "

    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, " "

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p5, ": "

    invoke-virtual {v0, p5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, p9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p5

    invoke-static {p0, p5}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 340
    :try_start_1
    invoke-virtual {p1, v2, p3, p4, p2}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    const-string v0, "\u063a\u064a\u0631 \u062f\u0642\u064a\u0642 (\u0628\u0639\u062f \u0641\u0634\u0644)"
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_4

    :catchall_1
    const-string v0, "\u0641\u0634\u0644 \u0627\u0644\u0636\u0628\u0637"

    :cond_5
    :goto_4
    const-wide/16 p1, 0x0

    cmp-long p1, p7, p1

    if-lez p1, :cond_6

    .line 342
    invoke-virtual {v1, p6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_6

    :try_start_2
    new-instance p1, Lapp/mahmoud/muezzin/Store;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {p1, p7, p8, v0}, Lapp/mahmoud/muezzin/Store;->setAlarmType(JLjava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    :catchall_2
    :cond_6
    return-object v0
.end method
