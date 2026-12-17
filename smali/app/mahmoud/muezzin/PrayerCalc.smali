.class public Lapp/mahmoud/muezzin/PrayerCalc;
.super Ljava/lang/Object;
.source "PrayerCalc.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static asrTime(DDDD)D
    .locals 9

    add-double v0, p0, p6

    .line 44
    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->sunPos(D)[D

    move-result-object v0

    const/4 v1, 0x0

    aget-wide v1, v0, v1

    sub-double v0, p2, v1

    .line 45
    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    move-result-wide v0

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Math;->tan(D)D

    move-result-wide v0

    add-double/2addr v0, p4

    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    div-double/2addr v2, v0

    invoke-static {v2, v3}, Ljava/lang/Math;->atan(D)D

    move-result-wide v0

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->deg(D)D

    move-result-wide v0

    neg-double v4, v0

    const/4 v8, 0x0

    move-wide v0, p0

    move-wide v2, p2

    move-wide v6, p6

    .line 46
    invoke-static/range {v0 .. v8}, Lapp/mahmoud/muezzin/PrayerCalc;->sunAngleTime(DDDDZ)D

    move-result-wide v0

    return-wide v0
.end method

.method public static compute(IIIDDD)[D
    .locals 21

    .line 51
    invoke-static/range {p0 .. p2}, Lapp/mahmoud/muezzin/PrayerCalc;->julian(III)D

    move-result-wide v0

    const-wide v2, 0x4076800000000000L    # 360.0

    div-double v2, p5, v2

    sub-double/2addr v0, v2

    const-wide v8, 0x4033800000000000L    # 19.5

    const-wide v10, 0x3fcaaaaaaaaaaaabL    # 0.20833333333333334

    const/4 v12, 0x1

    move-wide v4, v0

    move-wide/from16 v6, p3

    .line 52
    invoke-static/range {v4 .. v12}, Lapp/mahmoud/muezzin/PrayerCalc;->sunAngleTime(DDDDZ)D

    move-result-wide v2

    const-wide v8, 0x3feaa7ef9db22d0eL    # 0.833

    const-wide/high16 v10, 0x3fd0000000000000L    # 0.25

    .line 53
    invoke-static/range {v4 .. v12}, Lapp/mahmoud/muezzin/PrayerCalc;->sunAngleTime(DDDDZ)D

    move-result-wide v13

    const-wide/high16 v4, 0x3fe0000000000000L    # 0.5

    .line 54
    invoke-static {v0, v1, v4, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->midDay(DD)D

    move-result-wide v15

    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    const-wide v10, 0x3fe1555555555555L    # 0.5416666666666666

    move-wide v4, v0

    .line 55
    invoke-static/range {v4 .. v11}, Lapp/mahmoud/muezzin/PrayerCalc;->asrTime(DDDD)D

    move-result-wide v17

    const-wide v8, 0x3feaa7ef9db22d0eL    # 0.833

    const-wide/high16 v10, 0x3fe8000000000000L    # 0.75

    const/4 v12, 0x0

    .line 56
    invoke-static/range {v4 .. v12}, Lapp/mahmoud/muezzin/PrayerCalc;->sunAngleTime(DDDDZ)D

    move-result-wide v19

    const-wide v8, 0x4031800000000000L    # 17.5

    .line 57
    invoke-static/range {v4 .. v12}, Lapp/mahmoud/muezzin/PrayerCalc;->sunAngleTime(DDDDZ)D

    move-result-wide v0

    const-wide/high16 v4, 0x402e000000000000L    # 15.0

    div-double v4, p5, v4

    sub-double v4, p7, v4

    const/4 v6, 0x6

    new-array v6, v6, [D

    const/4 v7, 0x0

    add-double/2addr v2, v4

    aput-wide v2, v6, v7

    const/4 v2, 0x1

    add-double/2addr v13, v4

    aput-wide v13, v6, v2

    const/4 v2, 0x2

    add-double/2addr v15, v4

    aput-wide v15, v6, v2

    const/4 v2, 0x3

    add-double v17, v17, v4

    aput-wide v17, v6, v2

    const/4 v2, 0x4

    add-double v19, v19, v4

    aput-wide v19, v6, v2

    const/4 v2, 0x5

    add-double/2addr v0, v4

    aput-wide v0, v6, v2

    return-object v6
.end method

.method public static dayMillis(Lapp/mahmoud/muezzin/Store;I)[J
    .locals 20

    .line 64
    invoke-static {}, Ljava/util/TimeZone;->getDefault()Ljava/util/TimeZone;

    move-result-object v0

    .line 65
    invoke-static {v0}, Ljava/util/Calendar;->getInstance(Ljava/util/TimeZone;)Ljava/util/Calendar;

    move-result-object v1

    const/4 v2, 0x6

    move/from16 v3, p1

    .line 66
    invoke-virtual {v1, v2, v3}, Ljava/util/Calendar;->add(II)V

    const/16 v3, 0xb

    const/4 v4, 0x0

    .line 67
    invoke-virtual {v1, v3, v4}, Ljava/util/Calendar;->set(II)V

    const/16 v3, 0xc

    invoke-virtual {v1, v3, v4}, Ljava/util/Calendar;->set(II)V

    const/16 v3, 0xd

    invoke-virtual {v1, v3, v4}, Ljava/util/Calendar;->set(II)V

    const/16 v3, 0xe

    invoke-virtual {v1, v3, v4}, Ljava/util/Calendar;->set(II)V

    .line 68
    invoke-virtual {v1}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v5

    const-wide/32 v7, 0x2932e00

    add-long/2addr v7, v5

    .line 69
    invoke-virtual {v0, v7, v8}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v0

    int-to-double v7, v0

    const-wide v9, 0x414b774000000000L    # 3600000.0

    div-double v18, v7, v9

    const/4 v0, 0x1

    .line 70
    invoke-virtual {v1, v0}, Ljava/util/Calendar;->get(I)I

    move-result v11

    const/4 v3, 0x2

    invoke-virtual {v1, v3}, Ljava/util/Calendar;->get(I)I

    move-result v7

    add-int/lit8 v12, v7, 0x1

    const/4 v0, 0x5

    invoke-virtual {v1, v0}, Ljava/util/Calendar;->get(I)I

    move-result v13

    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lat()D

    move-result-wide v14

    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lng()D

    move-result-wide v16

    invoke-static/range {v11 .. v19}, Lapp/mahmoud/muezzin/PrayerCalc;->compute(IIIDDD)[D

    move-result-object v1

    new-array v7, v2, [J

    const/4 v8, 0x3

    const/4 v9, 0x4

    .line 72
    filled-new-array {v4, v3, v8, v9, v0}, [I

    move-result-object v3

    move v8, v4

    :goto_0
    const-wide/32 v9, 0xea60

    if-ge v8, v2, :cond_0

    .line 74
    aget-wide v11, v1, v8

    const-wide/high16 v13, 0x404e000000000000L    # 60.0

    mul-double/2addr v11, v13

    invoke-static {v11, v12}, Ljava/lang/Math;->round(D)J

    move-result-wide v11

    mul-long/2addr v11, v9

    add-long/2addr v11, v5

    .line 75
    aput-wide v11, v7, v8

    add-int/lit8 v8, v8, 0x1

    goto :goto_0

    :cond_0
    :goto_1
    if-ge v4, v0, :cond_1

    .line 77
    aget v1, v3, v4

    aget-wide v5, v7, v1

    move-object/from16 v2, p0

    invoke-virtual {v2, v4}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result v8

    int-to-long v11, v8

    mul-long/2addr v11, v9

    add-long/2addr v5, v11

    aput-wide v5, v7, v1

    add-int/lit8 v4, v4, 0x1

    goto :goto_1

    :cond_1
    return-object v7
.end method

.method static deg(D)D
    .locals 0

    .line 9
    invoke-static {p0, p1}, Ljava/lang/Math;->toDegrees(D)D

    move-result-wide p0

    return-wide p0
.end method

.method static fixAngle(D)D
    .locals 4

    const-wide v0, 0x4076800000000000L    # 360.0

    div-double v2, p0, v0

    .line 10
    invoke-static {v2, v3}, Ljava/lang/Math;->floor(D)D

    move-result-wide v2

    mul-double/2addr v2, v0

    sub-double/2addr p0, v2

    return-wide p0
.end method

.method static fixHour(D)D
    .locals 4

    const-wide/high16 v0, 0x4038000000000000L    # 24.0

    div-double v2, p0, v0

    .line 11
    invoke-static {v2, v3}, Ljava/lang/Math;->floor(D)D

    move-result-wide v2

    mul-double/2addr v2, v0

    sub-double/2addr p0, v2

    return-wide p0
.end method

.method static julian(III)D
    .locals 6

    const/4 v0, 0x2

    if-gt p1, v0, :cond_0

    add-int/lit8 p0, p0, -0x1

    add-int/lit8 p1, p1, 0xc

    :cond_0
    int-to-double v0, p0

    const-wide/high16 v2, 0x4059000000000000L    # 100.0

    div-double/2addr v0, v2

    .line 15
    invoke-static {v0, v1}, Ljava/lang/Math;->floor(D)D

    move-result-wide v0

    const-wide/high16 v2, 0x4000000000000000L    # 2.0

    sub-double/2addr v2, v0

    const-wide/high16 v4, 0x4010000000000000L    # 4.0

    div-double/2addr v0, v4

    .line 16
    invoke-static {v0, v1}, Ljava/lang/Math;->floor(D)D

    move-result-wide v0

    add-double/2addr v2, v0

    add-int/lit16 p0, p0, 0x126c

    int-to-double v0, p0

    const-wide v4, 0x4076d40000000000L    # 365.25

    mul-double/2addr v0, v4

    .line 17
    invoke-static {v0, v1}, Ljava/lang/Math;->floor(D)D

    move-result-wide v0

    add-int/lit8 p1, p1, 0x1

    int-to-double p0, p1

    const-wide v4, 0x403e99a027525461L    # 30.6001

    mul-double/2addr p0, v4

    invoke-static {p0, p1}, Ljava/lang/Math;->floor(D)D

    move-result-wide p0

    add-double/2addr v0, p0

    int-to-double p0, p2

    add-double/2addr v0, p0

    add-double/2addr v0, v2

    const-wide p0, 0x4097d20000000000L    # 1524.5

    sub-double/2addr v0, p0

    return-wide v0
.end method

.method static midDay(DD)D
    .locals 2

    add-double/2addr p0, p2

    .line 32
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/PrayerCalc;->sunPos(D)[D

    move-result-object p0

    const/4 p1, 0x1

    aget-wide p1, p0, p1

    const-wide/high16 v0, 0x4028000000000000L    # 12.0

    sub-double/2addr v0, p1

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->fixHour(D)D

    move-result-wide p0

    return-wide p0
.end method

.method static rad(D)D
    .locals 0

    .line 8
    invoke-static {p0, p1}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide p0

    return-wide p0
.end method

.method static sunAngleTime(DDDDZ)D
    .locals 5

    add-double v0, p0, p6

    .line 35
    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->sunPos(D)[D

    move-result-object v0

    const/4 v1, 0x0

    aget-wide v1, v0, v1

    .line 36
    invoke-static {p0, p1, p6, p7}, Lapp/mahmoud/muezzin/PrayerCalc;->midDay(DD)D

    move-result-wide p0

    .line 37
    invoke-static {p4, p5}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p4

    invoke-static {p4, p5}, Ljava/lang/Math;->sin(D)D

    move-result-wide p4

    neg-double p4, p4

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p6

    invoke-static {p6, p7}, Ljava/lang/Math;->sin(D)D

    move-result-wide p6

    invoke-static {p2, p3}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v3

    invoke-static {v3, v4}, Ljava/lang/Math;->sin(D)D

    move-result-wide v3

    mul-double/2addr p6, v3

    sub-double/2addr p4, p6

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p6

    invoke-static {p6, p7}, Ljava/lang/Math;->cos(D)D

    move-result-wide p6

    invoke-static {p2, p3}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p2

    invoke-static {p2, p3}, Ljava/lang/Math;->cos(D)D

    move-result-wide p2

    mul-double/2addr p6, p2

    div-double/2addr p4, p6

    const-wide/high16 p2, 0x3ff0000000000000L    # 1.0

    .line 38
    invoke-static {p2, p3, p4, p5}, Ljava/lang/Math;->min(DD)D

    move-result-wide p2

    const-wide/high16 p4, -0x4010000000000000L    # -1.0

    invoke-static {p4, p5, p2, p3}, Ljava/lang/Math;->max(DD)D

    move-result-wide p2

    .line 39
    invoke-static {p2, p3}, Ljava/lang/Math;->acos(D)D

    move-result-wide p2

    invoke-static {p2, p3}, Lapp/mahmoud/muezzin/PrayerCalc;->deg(D)D

    move-result-wide p2

    const-wide/high16 p4, 0x402e000000000000L    # 15.0

    div-double/2addr p2, p4

    if-eqz p8, :cond_0

    neg-double p2, p2

    :cond_0
    add-double/2addr p0, p2

    return-wide p0
.end method

.method static sunPos(D)[D
    .locals 8

    const-wide v0, 0x4142b42c80000000L    # 2451545.0

    sub-double/2addr p0, v0

    const-wide v0, 0x3fef8a099930e901L    # 0.98560028

    mul-double/2addr v0, p0

    const-wide v2, 0x40765876c8b43958L    # 357.529

    add-double/2addr v0, v2

    .line 22
    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->fixAngle(D)D

    move-result-wide v0

    const-wide v2, 0x3fef8a6c5512d6f2L    # 0.98564736

    mul-double/2addr v2, p0

    const-wide v4, 0x4071875810624dd3L    # 280.459

    add-double/2addr v2, v4

    .line 23
    invoke-static {v2, v3}, Lapp/mahmoud/muezzin/PrayerCalc;->fixAngle(D)D

    move-result-wide v2

    .line 24
    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v4

    invoke-static {v4, v5}, Ljava/lang/Math;->sin(D)D

    move-result-wide v4

    const-wide v6, 0x3ffea3d70a3d70a4L    # 1.915

    mul-double/2addr v4, v6

    add-double/2addr v4, v2

    const-wide/high16 v6, 0x4000000000000000L    # 2.0

    mul-double/2addr v0, v6

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Math;->sin(D)D

    move-result-wide v0

    const-wide v6, 0x3f947ae147ae147bL    # 0.02

    mul-double/2addr v0, v6

    add-double/2addr v4, v0

    invoke-static {v4, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->fixAngle(D)D

    move-result-wide v0

    const-wide v4, 0x3e9828c0be769dc1L    # 3.6E-7

    mul-double/2addr p0, v4

    const-wide v4, 0x403770624dd2f1aaL    # 23.439

    sub-double/2addr v4, p0

    .line 26
    invoke-static {v4, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p0

    invoke-static {p0, p1}, Ljava/lang/Math;->cos(D)D

    move-result-wide p0

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v6

    invoke-static {v6, v7}, Ljava/lang/Math;->sin(D)D

    move-result-wide v6

    mul-double/2addr p0, v6

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v6

    invoke-static {v6, v7}, Ljava/lang/Math;->cos(D)D

    move-result-wide v6

    invoke-static {p0, p1, v6, v7}, Ljava/lang/Math;->atan2(DD)D

    move-result-wide p0

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/PrayerCalc;->deg(D)D

    move-result-wide p0

    const-wide/high16 v6, 0x402e000000000000L    # 15.0

    div-double/2addr p0, v6

    div-double/2addr v2, v6

    .line 27
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/PrayerCalc;->fixHour(D)D

    move-result-wide p0

    sub-double/2addr v2, p0

    .line 28
    invoke-static {v4, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide p0

    invoke-static {p0, p1}, Ljava/lang/Math;->sin(D)D

    move-result-wide p0

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/PrayerCalc;->rad(D)D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Math;->sin(D)D

    move-result-wide v0

    mul-double/2addr p0, v0

    invoke-static {p0, p1}, Ljava/lang/Math;->asin(D)D

    move-result-wide p0

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/PrayerCalc;->deg(D)D

    move-result-wide p0

    const/4 v0, 0x2

    new-array v0, v0, [D

    const/4 v1, 0x0

    aput-wide p0, v0, v1

    const/4 p0, 0x1

    aput-wide v2, v0, p0

    return-object v0
.end method
