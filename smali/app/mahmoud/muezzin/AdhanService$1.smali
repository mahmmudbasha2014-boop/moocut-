.class Lapp/mahmoud/muezzin/AdhanService$1;
.super Ljava/lang/Object;
.source "AdhanService.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/AdhanService;->play(Ljava/lang/String;I)Z
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field n:I

.field final synthetic this$0:Lapp/mahmoud/muezzin/AdhanService;

.field final synthetic val$dur:I

.field final synthetic val$h:Landroid/os/Handler;

.field final synthetic val$mm:Landroid/media/MediaPlayer;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/AdhanService;Landroid/media/MediaPlayer;ILandroid/os/Handler;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 92
    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhanService$1;->this$0:Lapp/mahmoud/muezzin/AdhanService;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$mm:Landroid/media/MediaPlayer;

    iput p3, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$dur:I

    iput-object p4, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$h:Landroid/os/Handler;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, 0x0

    .line 93
    iput p1, p0, Lapp/mahmoud/muezzin/AdhanService$1;->n:I

    return-void
.end method


# virtual methods
.method public run()V
    .locals 5

    const-string v0, "\u0627\u0644\u0645\u0648\u0636\u0639 "

    .line 96
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$mm:Landroid/media/MediaPlayer;

    invoke-virtual {v1}, Landroid/media/MediaPlayer;->isPlaying()Z

    move-result v1

    if-eqz v1, :cond_0

    iget v1, p0, Lapp/mahmoud/muezzin/AdhanService$1;->n:I

    const/16 v2, 0x14

    if-ge v1, v2, :cond_0

    .line 97
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhanService$1;->this$0:Lapp/mahmoud/muezzin/AdhanService;

    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$mm:Landroid/media/MediaPlayer;

    invoke-virtual {v2}, Landroid/media/MediaPlayer;->getCurrentPosition()I

    move-result v2

    div-int/lit16 v2, v2, 0x3e8

    iget v3, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$dur:I

    div-int/lit16 v3, v3, 0x3e8

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v0, " \u0645\u0646 "

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v0, " \u062b\u0627\u0646\u064a\u0629"

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 98
    iget v0, p0, Lapp/mahmoud/muezzin/AdhanService$1;->n:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lapp/mahmoud/muezzin/AdhanService$1;->n:I

    .line 99
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService$1;->val$h:Landroid/os/Handler;

    const-wide/16 v1, 0x7530

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    return-void
.end method
