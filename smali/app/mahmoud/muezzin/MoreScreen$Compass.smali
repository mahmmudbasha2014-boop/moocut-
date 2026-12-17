.class Lapp/mahmoud/muezzin/MoreScreen$Compass;
.super Landroid/view/View;
.source "MoreScreen.java"

# interfaces
.implements Landroid/hardware/SensorEventListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lapp/mahmoud/muezzin/MoreScreen;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x8
    name = "Compass"
.end annotation


# instance fields
.field azimuth:F

.field p:Landroid/graphics/Paint;

.field qibla:D

.field sm:Landroid/hardware/SensorManager;


# direct methods
.method constructor <init>(Landroid/content/Context;D)V
    .locals 2

    .line 118
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const/4 v0, 0x0

    .line 117
    iput v0, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->azimuth:F

    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    .line 118
    iput-wide p2, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->qibla:D

    const-string p2, "sensor"

    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/hardware/SensorManager;

    iput-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->sm:Landroid/hardware/SensorManager;

    return-void
.end method


# virtual methods
.method public onAccuracyChanged(Landroid/hardware/Sensor;I)V
    .locals 0

    return-void
.end method

.method protected onAttachedToWindow()V
    .locals 3

    .line 119
    invoke-super {p0}, Landroid/view/View;->onAttachedToWindow()V

    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->sm:Landroid/hardware/SensorManager;

    const/16 v1, 0xb

    invoke-virtual {v0, v1}, Landroid/hardware/SensorManager;->getDefaultSensor(I)Landroid/hardware/Sensor;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->sm:Landroid/hardware/SensorManager;

    const/4 v2, 0x2

    invoke-virtual {v1, p0, v0, v2}, Landroid/hardware/SensorManager;->registerListener(Landroid/hardware/SensorEventListener;Landroid/hardware/Sensor;I)Z

    :cond_0
    return-void
.end method

.method protected onDetachedFromWindow()V
    .locals 1

    .line 120
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->sm:Landroid/hardware/SensorManager;

    invoke-virtual {v0, p0}, Landroid/hardware/SensorManager;->unregisterListener(Landroid/hardware/SensorEventListener;)V

    invoke-super {p0}, Landroid/view/View;->onDetachedFromWindow()V

    return-void
.end method

.method protected onDraw(Landroid/graphics/Canvas;)V
    .locals 10

    .line 130
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen$Compass;->getWidth()I

    move-result v0

    int-to-float v0, v0

    const/high16 v1, 0x40000000    # 2.0f

    div-float/2addr v0, v1

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen$Compass;->getHeight()I

    move-result v2

    int-to-float v2, v2

    div-float/2addr v2, v1

    invoke-static {v0, v2}, Ljava/lang/Math;->min(FF)F

    move-result v1

    const/16 v3, 0x10

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    sub-float/2addr v1, v3

    .line 131
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    sget-object v4, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const/4 v4, 0x4

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    int-to-float v4, v4

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const v4, -0xf0a5b6

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v2, v1, v3}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 133
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    iget v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->azimuth:F

    neg-float v3, v3

    invoke-virtual {p1, v3, v0, v2}, Landroid/graphics/Canvas;->rotate(FFF)V

    .line 134
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    sget-object v5, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const v5, -0x4cd9e2

    invoke-virtual {v3, v5}, Landroid/graphics/Paint;->setColor(I)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const/16 v5, 0x12

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    int-to-float v6, v6

    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setTextSize(F)V

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    sget-object v6, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    sub-float v1, v2, v1

    const/4 v3, 0x2

    .line 135
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    sub-float v3, v1, v3

    const/16 v6, 0x14

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    int-to-float v6, v6

    add-float/2addr v3, v6

    iget-object v6, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const-string v7, "N"

    invoke-virtual {p1, v7, v0, v3, v6}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 136
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    .line 137
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    iget-wide v6, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->qibla:D

    iget v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->azimuth:F

    float-to-double v8, v3

    sub-double/2addr v6, v8

    double-to-float v3, v6

    invoke-virtual {p1, v3, v0, v2}, Landroid/graphics/Canvas;->rotate(FFF)V

    .line 138
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const v6, -0x365dd9

    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setColor(I)V

    .line 139
    new-instance v3, Landroid/graphics/Path;

    invoke-direct {v3}, Landroid/graphics/Path;-><init>()V

    const/16 v6, 0xa

    .line 140
    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    int-to-float v6, v6

    add-float/2addr v6, v1

    invoke-virtual {v3, v0, v6}, Landroid/graphics/Path;->moveTo(FF)V

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    int-to-float v6, v6

    sub-float v6, v0, v6

    invoke-virtual {v3, v6, v2}, Landroid/graphics/Path;->lineTo(FF)V

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    int-to-float v5, v5

    add-float/2addr v5, v0

    invoke-virtual {v3, v5, v2}, Landroid/graphics/Path;->lineTo(FF)V

    invoke-virtual {v3}, Landroid/graphics/Path;->close()V

    .line 141
    iget-object v5, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v3, v5}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 142
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    invoke-virtual {v3, v4}, Landroid/graphics/Paint;->setColor(I)V

    const/16 v3, 0x8

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    iget-object v4, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    invoke-virtual {p1, v0, v2, v3, v4}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 143
    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const/16 v3, 0x16

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    int-to-float v3, v3

    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setTextSize(F)V

    const/16 v2, 0x2c

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    int-to-float v2, v2

    add-float/2addr v1, v2

    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->p:Landroid/graphics/Paint;

    const-string v3, "\ud83d\udd4b"

    invoke-virtual {p1, v3, v0, v1, v2}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 144
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    return-void
.end method

.method public onSensorChanged(Landroid/hardware/SensorEvent;)V
    .locals 4

    const/16 v0, 0x9

    new-array v0, v0, [F

    const/4 v1, 0x3

    new-array v1, v1, [F

    .line 124
    iget-object p1, p1, Landroid/hardware/SensorEvent;->values:[F

    invoke-static {v0, p1}, Landroid/hardware/SensorManager;->getRotationMatrixFromVector([F[F)V

    .line 125
    invoke-static {v0, v1}, Landroid/hardware/SensorManager;->getOrientation([F[F)[F

    const/4 p1, 0x0

    aget p1, v1, p1

    float-to-double v0, p1

    .line 126
    invoke-static {v0, v1}, Ljava/lang/Math;->toDegrees(D)D

    move-result-wide v0

    const-wide v2, 0x4076800000000000L    # 360.0

    add-double/2addr v0, v2

    rem-double/2addr v0, v2

    double-to-float p1, v0

    iput p1, p0, Lapp/mahmoud/muezzin/MoreScreen$Compass;->azimuth:F

    .line 127
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen$Compass;->invalidate()V

    return-void
.end method
