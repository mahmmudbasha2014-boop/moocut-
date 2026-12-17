.class public Lapp/mahmoud/muezzin/DirectPlayer;
.super Ljava/lang/Object;
.source "DirectPlayer.java"


# static fields
.field static mp:Landroid/media/MediaPlayer;

.field static wl:Landroid/os/PowerManager$WakeLock;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic lambda$play$0(Landroid/media/MediaPlayer;)V
    .locals 0

    .line 30
    invoke-static {}, Lapp/mahmoud/muezzin/DirectPlayer;->stop()V

    return-void
.end method

.method static synthetic lambda$play$1(Landroid/content/Context;Landroid/media/MediaPlayer;II)Z
    .locals 1

    .line 31
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "\u062e\u0637\u0623 \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0645\u0628\u0627\u0634\u0631 "

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p2, "/"

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    invoke-static {}, Lapp/mahmoud/muezzin/DirectPlayer;->stop()V

    const/4 p0, 0x0

    return p0
.end method

.method public static declared-synchronized play(Landroid/content/Context;Ljava/lang/String;)V
    .locals 13

    const-string v0, "\u062a\u0634\u063a\u064a\u0644 \u0645\u0628\u0627\u0634\u0631 \u0644\u0644\u0623\u0630\u0627\u0646 ("

    const-string v1, "adhan/"

    const-string v2, "\u0641\u0634\u0644 \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0645\u0628\u0627\u0634\u0631: "

    const-class v3, Lapp/mahmoud/muezzin/DirectPlayer;

    monitor-enter v3

    .line 19
    :try_start_0
    invoke-static {p1}, Lapp/mahmoud/muezzin/AdhanLib;->exists(Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_0

    const-string p1, "medina"

    .line 20
    :cond_0
    invoke-static {}, Lapp/mahmoud/muezzin/DirectPlayer;->stop()V

    const-string v4, "power"

    .line 21
    invoke-virtual {p0, v4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/os/PowerManager;

    const-string v5, "salawati:direct"

    const/4 v6, 0x1

    .line 22
    invoke-virtual {v4, v6, v5}, Landroid/os/PowerManager;->newWakeLock(ILjava/lang/String;)Landroid/os/PowerManager$WakeLock;

    move-result-object v4

    sput-object v4, Lapp/mahmoud/muezzin/DirectPlayer;->wl:Landroid/os/PowerManager$WakeLock;

    const-wide/32 v5, 0x927c0

    .line 23
    invoke-virtual {v4, v5, v6}, Landroid/os/PowerManager$WakeLock;->acquire(J)V

    .line 24
    new-instance v4, Landroid/media/MediaPlayer;

    invoke-direct {v4}, Landroid/media/MediaPlayer;-><init>()V

    .line 25
    sput-object v4, Lapp/mahmoud/muezzin/DirectPlayer;->mp:Landroid/media/MediaPlayer;

    .line 26
    new-instance v5, Landroid/media/AudioAttributes$Builder;

    invoke-direct {v5}, Landroid/media/AudioAttributes$Builder;-><init>()V

    const/4 v6, 0x4

    invoke-virtual {v5, v6}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v5

    const/4 v6, 0x2

    invoke-virtual {v5, v6}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v5

    invoke-virtual {v5}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/media/MediaPlayer;->setAudioAttributes(Landroid/media/AudioAttributes;)V

    .line 27
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v5

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, ".mp3"

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v5, v1}, Landroid/content/res/AssetManager;->openFd(Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;

    move-result-object v1

    .line 28
    invoke-virtual {v1}, Landroid/content/res/AssetFileDescriptor;->getFileDescriptor()Ljava/io/FileDescriptor;

    move-result-object v8

    invoke-virtual {v1}, Landroid/content/res/AssetFileDescriptor;->getStartOffset()J

    move-result-wide v9

    invoke-virtual {v1}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    move-result-wide v11

    move-object v7, v4

    invoke-virtual/range {v7 .. v12}, Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V

    .line 29
    invoke-virtual {v1}, Landroid/content/res/AssetFileDescriptor;->close()V

    .line 30
    new-instance v1, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda0;

    invoke-direct {v1}, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda0;-><init>()V

    invoke-virtual {v4, v1}, Landroid/media/MediaPlayer;->setOnCompletionListener(Landroid/media/MediaPlayer$OnCompletionListener;)V

    .line 31
    new-instance v1, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda1;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda1;-><init>(Landroid/content/Context;)V

    invoke-virtual {v4, v1}, Landroid/media/MediaPlayer;->setOnErrorListener(Landroid/media/MediaPlayer$OnErrorListener;)V

    .line 32
    invoke-virtual {v4}, Landroid/media/MediaPlayer;->prepare()V

    .line 33
    invoke-virtual {v4}, Landroid/media/MediaPlayer;->start()V

    .line 34
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, ") \u0628\u062f\u0648\u0646 \u062e\u062f\u0645\u0629"

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception p1

    .line 36
    :try_start_1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 37
    invoke-static {}, Lapp/mahmoud/muezzin/DirectPlayer;->stop()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 39
    :goto_0
    monitor-exit v3

    return-void

    :catchall_1
    move-exception p0

    monitor-exit v3

    throw p0
.end method

.method public static declared-synchronized stop()V
    .locals 3

    const-class v0, Lapp/mahmoud/muezzin/DirectPlayer;

    monitor-enter v0

    .line 42
    :try_start_0
    sget-object v1, Lapp/mahmoud/muezzin/DirectPlayer;->mp:Landroid/media/MediaPlayer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    if-eqz v1, :cond_0

    :try_start_1
    invoke-virtual {v1}, Landroid/media/MediaPlayer;->stop()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :catchall_0
    :try_start_2
    sget-object v1, Lapp/mahmoud/muezzin/DirectPlayer;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {v1}, Landroid/media/MediaPlayer;->release()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    :catchall_1
    :cond_0
    const/4 v1, 0x0

    .line 43
    :try_start_3
    sput-object v1, Lapp/mahmoud/muezzin/DirectPlayer;->mp:Landroid/media/MediaPlayer;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 44
    :try_start_4
    sget-object v2, Lapp/mahmoud/muezzin/DirectPlayer;->wl:Landroid/os/PowerManager$WakeLock;

    if-eqz v2, :cond_1

    invoke-virtual {v2}, Landroid/os/PowerManager$WakeLock;->isHeld()Z

    move-result v2

    if-eqz v2, :cond_1

    sget-object v2, Lapp/mahmoud/muezzin/DirectPlayer;->wl:Landroid/os/PowerManager$WakeLock;

    invoke-virtual {v2}, Landroid/os/PowerManager$WakeLock;->release()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 45
    :catchall_2
    :cond_1
    :try_start_5
    sput-object v1, Lapp/mahmoud/muezzin/DirectPlayer;->wl:Landroid/os/PowerManager$WakeLock;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 46
    monitor-exit v0

    return-void

    :catchall_3
    move-exception v1

    monitor-exit v0

    throw v1
.end method
