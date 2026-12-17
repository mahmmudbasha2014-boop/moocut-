.class Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;
.super Landroid/widget/FrameLayout;
.source "QuranScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lapp/mahmoud/muezzin/QuranScreen;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "FrameLayoutWrap"
.end annotation


# direct methods
.method constructor <init>(Landroid/content/Context;Landroid/view/View;)V
    .locals 3

    .line 101
    invoke-direct {p0, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    const/16 p1, 0xc

    .line 102
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    const/4 v1, 0x4

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {p0, v0, v2, p1, v1}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;->setPadding(IIII)V

    .line 103
    new-instance p1, Landroid/widget/FrameLayout$LayoutParams;

    const/4 v0, -0x1

    const/4 v1, -0x2

    invoke-direct {p1, v0, v1}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p0, p2, p1}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method
