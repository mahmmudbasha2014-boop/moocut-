.class Lapp/mahmoud/muezzin/AdhanLibraryUi$1;
.super Ljava/lang/Object;
.source "AdhanLibraryUi.java"

# interfaces
.implements Landroid/view/View$OnAttachStateChangeListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/AdhanLibraryUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# direct methods
.method constructor <init>()V
    .locals 0

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onViewAttachedToWindow(Landroid/view/View;)V
    .locals 0

    return-void
.end method

.method public onViewDetachedFromWindow(Landroid/view/View;)V
    .locals 0

    .line 30
    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    return-void
.end method
