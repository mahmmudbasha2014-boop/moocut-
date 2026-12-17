.class Lapp/mahmoud/muezzin/HomeScreen$2;
.super Ljava/lang/Object;
.source "HomeScreen.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/HomeScreen;->startTick()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/HomeScreen;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/HomeScreen;)V
    .locals 0

    .line 160
    iput-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen$2;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 160
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen$2;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/HomeScreen;->update()V

    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen$2;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    iget-object v0, v0, Lapp/mahmoud/muezzin/HomeScreen;->h:Landroid/os/Handler;

    const-wide/16 v1, 0x3e8

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method
