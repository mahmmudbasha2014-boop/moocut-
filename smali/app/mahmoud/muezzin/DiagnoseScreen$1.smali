.class Lapp/mahmoud/muezzin/DiagnoseScreen$1;
.super Ljava/lang/Object;
.source "DiagnoseScreen.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lapp/mahmoud/muezzin/DiagnoseScreen;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/DiagnoseScreen;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V
    .locals 0

    .line 113
    iput-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$1;->this$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 115
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$1;->this$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->tick()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 116
    :catchall_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$1;->this$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    iget-wide v0, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    const-wide/16 v2, 0x0

    cmp-long v0, v0, v2

    if-lez v0, :cond_0

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$1;->this$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    iget-object v0, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    const-wide/16 v1, 0x3e8

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    :cond_0
    return-void
.end method
