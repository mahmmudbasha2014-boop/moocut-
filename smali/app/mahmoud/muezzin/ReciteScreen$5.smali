.class Lapp/mahmoud/muezzin/ReciteScreen$5;
.super Ljava/lang/Object;
.source "ReciteScreen.java"

# interfaces
.implements Landroid/view/View$OnAttachStateChangeListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/ReciteScreen;->surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field final synthetic val$poll:[Ljava/lang/Runnable;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;[Ljava/lang/Runnable;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 196
    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->val$poll:[Ljava/lang/Runnable;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onViewAttachedToWindow(Landroid/view/View;)V
    .locals 2

    .line 197
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p1, p1, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->val$poll:[Ljava/lang/Runnable;

    const/4 v1, 0x0

    aget-object v0, v0, v1

    invoke-virtual {p1, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .locals 2

    .line 198
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p1, p1, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$5;->val$poll:[Ljava/lang/Runnable;

    const/4 v1, 0x0

    aget-object v0, v0, v1

    invoke-virtual {p1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    return-void
.end method
