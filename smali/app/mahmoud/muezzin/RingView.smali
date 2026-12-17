.class public Lapp/mahmoud/muezzin/RingView;
.super Landroid/view/View;
.source "RingView.java"


# instance fields
.field label:Ljava/lang/String;

.field name:Ljava/lang/String;

.field p:Landroid/graphics/Paint;

.field progress:F

.field time:Ljava/lang/String;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 15
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 11
    new-instance p1, Landroid/graphics/Paint;

    const/4 v0, 0x1

    invoke-direct {p1, v0}, Landroid/graphics/Paint;-><init>(I)V

    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const-string p1, ""

    .line 12
    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->name:Ljava/lang/String;

    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->time:Ljava/lang/String;

    const-string p1, "\u0628\u0639\u062f"

    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->label:Ljava/lang/String;

    const/4 p1, 0x0

    .line 13
    iput p1, p0, Lapp/mahmoud/muezzin/RingView;->progress:F

    return-void
.end method


# virtual methods
.method protected onDraw(Landroid/graphics/Canvas;)V
    .locals 12

    .line 29
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/RingView;->getWidth()I

    move-result v0

    int-to-float v0, v0

    const/high16 v1, 0x40000000    # 2.0f

    div-float/2addr v0, v1

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/RingView;->getHeight()I

    move-result v1

    const/4 v2, 0x2

    div-int/2addr v1, v2

    int-to-float v1, v1

    const/4 v3, 0x7

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    sub-float v4, v0, v3

    .line 30
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    int-to-float v5, v5

    sub-float/2addr v4, v5

    .line 31
    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v6, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const v6, 0x14ffffff

    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v1, v4, v5}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 32
    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v6, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v5, v6}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {v5, v3}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v5, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 33
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const v5, 0x33ffffff

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v1, v4, v3}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 34
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const v5, -0xc2d86

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setColor(I)V

    .line 35
    new-instance v7, Landroid/graphics/RectF;

    sub-float v3, v0, v4

    sub-float v6, v1, v4

    add-float v8, v0, v4

    add-float/2addr v4, v1

    invoke-direct {v7, v3, v6, v8, v4}, Landroid/graphics/RectF;-><init>(FFFF)V

    const/high16 v8, -0x3d4c0000    # -90.0f

    const/high16 v3, 0x43b40000    # 360.0f

    iget v4, p0, Lapp/mahmoud/muezzin/RingView;->progress:F

    mul-float/2addr v4, v3

    const v3, 0x3ecccccd    # 0.4f

    invoke-static {v3, v4}, Ljava/lang/Math;->max(FF)F

    move-result v9

    const/4 v10, 0x0

    iget-object v11, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    move-object v6, p1

    invoke-virtual/range {v6 .. v11}, Landroid/graphics/Canvas;->drawArc(Landroid/graphics/RectF;FFZLandroid/graphics/Paint;)V

    .line 36
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v4, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 37
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v4, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    .line 38
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v4, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const/16 v4, 0x1e

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    int-to-float v4, v4

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 39
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->name:Ljava/lang/String;

    const/16 v4, 0x14

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    int-to-float v4, v4

    sub-float v4, v1, v4

    iget-object v5, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v3, v0, v4, v5}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 40
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v4, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const v4, -0x66000001

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const/16 v4, 0xd

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    int-to-float v4, v4

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 41
    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->label:Ljava/lang/String;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    int-to-float v2, v2

    add-float/2addr v2, v1

    iget-object v4, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v3, v0, v2, v4}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 42
    iget-object v2, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    sget-object v3, Landroid/graphics/Typeface;->DEFAULT_BOLD:Landroid/graphics/Typeface;

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    iget-object v2, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const/4 v3, -0x1

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v2, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    const/16 v3, 0x19

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 43
    iget-object v2, p0, Lapp/mahmoud/muezzin/RingView;->time:Ljava/lang/String;

    const/16 v3, 0x22

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    add-float/2addr v1, v3

    iget-object v3, p0, Lapp/mahmoud/muezzin/RingView;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v2, v0, v1, v3}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    return-void
.end method

.method protected onMeasure(II)V
    .locals 0

    const/16 p1, 0xb0

    .line 24
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    .line 25
    invoke-virtual {p0, p1, p1}, Lapp/mahmoud/muezzin/RingView;->setMeasuredDimension(II)V

    return-void
.end method

.method public set(Ljava/lang/String;Ljava/lang/String;F)V
    .locals 0

    .line 18
    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->name:Ljava/lang/String;

    iput-object p2, p0, Lapp/mahmoud/muezzin/RingView;->time:Ljava/lang/String;

    iput p3, p0, Lapp/mahmoud/muezzin/RingView;->progress:F

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/RingView;->invalidate()V

    return-void
.end method

.method public setLabel(Ljava/lang/String;)V
    .locals 0

    .line 21
    iput-object p1, p0, Lapp/mahmoud/muezzin/RingView;->label:Ljava/lang/String;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/RingView;->invalidate()V

    return-void
.end method
