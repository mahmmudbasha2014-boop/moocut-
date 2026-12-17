.class public Lapp/mahmoud/muezzin/RearmJobService;
.super Landroid/app/job/JobService;
.source "RearmJobService.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 7
    invoke-direct {p0}, Landroid/app/job/JobService;-><init>()V

    return-void
.end method


# virtual methods
.method public onStartJob(Landroid/app/job/JobParameters;)Z
    .locals 3

    if-eqz p1, :cond_0

    .line 10
    :try_start_0
    invoke-virtual {p1}, Landroid/app/job/JobParameters;->getJobId()I

    move-result v0

    const/16 v1, 0x1b59

    if-ne v0, v1, :cond_0

    const-string v0, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 \u0627\u0644\u062f\u0648\u0631\u064a\u0629"

    goto :goto_0

    :cond_0
    const-string v0, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 (\u0641\u0648\u0631\u064a)"

    :goto_0
    const/4 v1, 0x1

    .line 11
    invoke-static {p0, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->rearm(Landroid/content/Context;Ljava/lang/String;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_1

    :catchall_0
    move-exception v0

    .line 13
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u062e\u0637\u0623 \u0641\u064a \u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 15
    :goto_1
    :try_start_1
    invoke-static {p0}, Lapp/mahmoud/muezzin/KeepAliveService;->ensureRunning(Landroid/content/Context;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    const/4 v0, 0x0

    if-eqz p1, :cond_1

    .line 16
    :try_start_2
    invoke-virtual {p0, p1, v0}, Lapp/mahmoud/muezzin/RearmJobService;->jobFinished(Landroid/app/job/JobParameters;Z)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    :catchall_2
    :cond_1
    return v0
.end method

.method public onStopJob(Landroid/app/job/JobParameters;)Z
    .locals 0

    const/4 p1, 0x1

    return p1
.end method
