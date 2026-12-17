.class Lapp/mahmoud/muezzin/HomeScreen$1;
.super Ljava/lang/Object;
.source "HomeScreen.java"

# interfaces
.implements Landroid/view/View$OnAttachStateChangeListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/HomeScreen;->build()Landroid/view/View;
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

    .line 78
    iput-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen$1;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onViewAttachedToWindow(Landroid/view/View;)V
    .locals 0

    .line 79
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen$1;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/HomeScreen;->refreshAll()V

    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen$1;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/HomeScreen;->startTick()V

    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .locals 1

    .line 80
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen$1;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    iget-object p1, p1, Lapp/mahmoud/muezzin/HomeScreen;->h:Landroid/os/Handler;

    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen$1;->this$0:Lapp/mahmoud/muezzin/HomeScreen;

    iget-object v0, v0, Lapp/mahmoud/muezzin/HomeScreen;->tick:Ljava/lang/Runnable;

    invoke-virtual {p1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    return-void
.end method
