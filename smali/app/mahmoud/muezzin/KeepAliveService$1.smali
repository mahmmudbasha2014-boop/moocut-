.class Lapp/mahmoud/muezzin/KeepAliveService$1;
.super Ljava/lang/Object;
.source "KeepAliveService.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lapp/mahmoud/muezzin/KeepAliveService;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/KeepAliveService;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/KeepAliveService;)V
    .locals 0

    .line 49
    iput-object p1, p0, Lapp/mahmoud/muezzin/KeepAliveService$1;->this$0:Lapp/mahmoud/muezzin/KeepAliveService;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 51
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/KeepAliveService$1;->this$0:Lapp/mahmoud/muezzin/KeepAliveService;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/KeepAliveService;->check()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    iget-object v1, p0, Lapp/mahmoud/muezzin/KeepAliveService$1;->this$0:Lapp/mahmoud/muezzin/KeepAliveService;

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u062e\u0637\u0623 \u0627\u0644\u0645\u0631\u0627\u0642\u0628: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 52
    :goto_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/KeepAliveService$1;->this$0:Lapp/mahmoud/muezzin/KeepAliveService;

    iget-object v0, v0, Lapp/mahmoud/muezzin/KeepAliveService;->h:Landroid/os/Handler;

    const-wide/16 v1, 0x2710

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method
