.class public Lapp/mahmoud/muezzin/Ui;
.super Ljava/lang/Object;
.source "Ui.java"


# static fields
.field public static AR_DIGIT:[Ljava/lang/String; = null

.field public static final BG:I = -0x90b12

.field public static final CARD:I = -0x1

.field public static final DEEP:I = -0xf4c2ca

.field public static final EMERALD:I = -0xe58098

.field public static final GOLD:I = -0x365dd9

.field public static final GOLD_L:I = -0xc2d86

.field public static final GRAY:I = -0x91898e

.field public static final HERO_A:I = -0xfbdfe4

.field public static final HERO_B:I = -0xeda3b4

.field public static final INK:I = -0xe0dbdf

.field public static final LINE:I = -0x12192a

.field public static final MUTED:I = -0x655c61

.field public static final NIGHT:I = -0xfbdfe4

.field public static final RED:I = -0x4cd9e2

.field public static final SAND:I = -0xc1223

.field public static final TEAL:I = -0xf0a5b6

.field public static final WHITE:I = -0x1

.field public static amiri:Landroid/graphics/Typeface; = null

.field static density:F = 3.0f

.field public static quran:Landroid/graphics/Typeface;

.field public static ruqaa:Landroid/graphics/Typeface;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    const-string v0, "\u0660"

    const-string v1, "\u0661"

    const-string v2, "\u0662"

    const-string v3, "\u0663"

    const-string v4, "\u0664"

    const-string v5, "\u0665"

    const-string v6, "\u0666"

    const-string v7, "\u0667"

    const-string v8, "\u0668"

    const-string v9, "\u0669"

    .line 146
    filled-new-array/range {v0 .. v9}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Ui;->AR_DIGIT:[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static ar2(I)Ljava/lang/String;
    .locals 2

    const/16 v0, 0xa

    if-ge p0, v0, :cond_0

    .line 153
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u0660"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    goto :goto_0

    :cond_0
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    :goto_0
    return-object p0
.end method

.method public static arNum(I)Ljava/lang/String;
    .locals 5

    .line 148
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 149
    invoke-static {p0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->toCharArray()[C

    move-result-object p0

    array-length v1, p0

    const/4 v2, 0x0

    :goto_0
    if-ge v2, v1, :cond_0

    aget-char v3, p0, v2

    sget-object v4, Lapp/mahmoud/muezzin/Ui;->AR_DIGIT:[Ljava/lang/String;

    add-int/lit8 v3, v3, -0x30

    aget-object v3, v4, v3

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 150
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;
    .locals 2

    const/high16 v0, 0x41700000    # 15.0f

    const/4 v1, 0x1

    .line 105
    invoke-static {p0, p1, v0, p3, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    const/16 p1, 0x11

    .line 106
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setGravity(I)V

    const/4 p1, 0x0

    const/16 p3, 0xe

    .line 107
    invoke-static {p2, p3, p1, p1}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 108
    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    const/16 p2, 0xc

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p2

    invoke-virtual {p0, p1, v0, p3, p2}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object p0
.end method

.method public static card(Landroid/content/Context;)Landroid/widget/LinearLayout;
    .locals 6

    .line 81
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p0

    const/4 v0, -0x1

    const/16 v1, 0x14

    const v2, -0x12192a

    const/4 v3, 0x1

    .line 82
    invoke-static {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v1, 0x10

    .line 83
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/16 v4, 0xe

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-virtual {p0, v2, v5, v1, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 84
    invoke-static {p0, v3}, Lapp/mahmoud/muezzin/Ui;->shadow(Landroid/view/View;I)V

    .line 85
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x2

    invoke-direct {v1, v0, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v0, 0xc

    .line 86
    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v3, 0x5

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v1, v2, v4, v0, v3}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    .line 87
    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    return-object p0
.end method

.method public static col(Landroid/content/Context;)Landroid/widget/LinearLayout;
    .locals 1

    .line 69
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 p0, 0x1

    invoke-virtual {v0, p0}, Landroid/widget/LinearLayout;->setOrientation(I)V

    return-object v0
.end method

.method public static dp(I)I
    .locals 1

    int-to-float p0, p0

    .line 27
    sget v0, Lapp/mahmoud/muezzin/Ui;->density:F

    mul-float/2addr p0, v0

    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    move-result p0

    return p0
.end method

.method public static ellipsis(Landroid/widget/TextView;I)Landroid/widget/TextView;
    .locals 0

    .line 144
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setMaxLines(I)V

    sget-object p1, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    return-object p0
.end method

.method public static grad(IILandroid/graphics/drawable/GradientDrawable$Orientation;)Landroid/graphics/drawable/GradientDrawable;
    .locals 1

    .line 64
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    filled-new-array {p0, p1}, [I

    move-result-object p0

    invoke-direct {v0, p2, p0}, Landroid/graphics/drawable/GradientDrawable;-><init>(Landroid/graphics/drawable/GradientDrawable$Orientation;[I)V

    return-object v0
.end method

.method public static gradFor(I)[I
    .locals 1

    const v0, -0xf0a5b6

    if-ne p0, v0, :cond_0

    const p0, -0xf4c2ca

    const v0, -0xe58098

    .line 46
    filled-new-array {p0, v0}, [I

    move-result-object p0

    return-object p0

    :cond_0
    const v0, -0x365dd9

    if-ne p0, v0, :cond_1

    const p0, -0x2656d5

    const v0, -0x638cec

    .line 47
    filled-new-array {p0, v0}, [I

    move-result-object p0

    return-object p0

    :cond_1
    const/4 v0, -0x1

    if-ne p0, v0, :cond_2

    const p0, -0x70e24

    .line 48
    filled-new-array {v0, p0}, [I

    move-result-object p0

    return-object p0

    :cond_2
    const v0, -0x171d30

    if-ne p0, v0, :cond_3

    const p0, -0xa1335

    const v0, -0x1c2a5a

    .line 49
    filled-new-array {p0, v0}, [I

    move-result-object p0

    return-object p0

    :cond_3
    const v0, -0xfbdfe4

    if-ne p0, v0, :cond_4

    const p0, -0xeda3b4

    .line 50
    filled-new-array {v0, p0}, [I

    move-result-object p0

    return-object p0

    :cond_4
    const/4 p0, 0x0

    return-object p0
.end method

.method public static header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;
    .locals 1

    const/4 v0, 0x0

    .line 128
    invoke-static {p0, p1, v0}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;

    move-result-object p0

    return-object p0
.end method

.method public static header(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;
    .locals 5

    .line 131
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const v1, -0xeda3b4

    .line 132
    sget-object v2, Landroid/graphics/drawable/GradientDrawable$Orientation;->TL_BR:Landroid/graphics/drawable/GradientDrawable$Orientation;

    const v3, -0xfbdfe4

    invoke-static {v3, v1, v2}, Lapp/mahmoud/muezzin/Ui;->grad(IILandroid/graphics/drawable/GradientDrawable$Orientation;)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v1, 0x12

    .line 133
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/16 v3, 0x10

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    if-nez p2, :cond_0

    goto :goto_0

    :cond_0
    const/16 v3, 0xc

    :goto_0
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v0, v2, v4, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/4 v1, -0x1

    .line 134
    sget-object v2, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/high16 v3, 0x41b80000    # 23.0f

    invoke-static {p0, p1, v3, v1, v2}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    .line 135
    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    if-eqz p2, :cond_1

    const/high16 p1, 0x41400000    # 12.0f

    const v1, -0x563844

    const/4 v2, 0x0

    .line 137
    invoke-static {p0, p2, p1, v1, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    const/4 p1, 0x2

    .line 138
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    invoke-virtual {p0, v2, p1, v2, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 139
    invoke-virtual {v0, p0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_1
    return-object v0
.end method

.method public static init(Landroid/content/Context;)V
    .locals 2

    .line 21
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    sput v0, Lapp/mahmoud/muezzin/Ui;->density:F

    .line 22
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v0

    const-string v1, "fonts/Amiri-Regular.ttf"

    invoke-static {v0, v1}, Landroid/graphics/Typeface;->createFromAsset(Landroid/content/res/AssetManager;Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    .line 23
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v0

    const-string v1, "fonts/AmiriQuran-Regular.ttf"

    invoke-static {v0, v1}, Landroid/graphics/Typeface;->createFromAsset(Landroid/content/res/AssetManager;Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    .line 24
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object p0

    const-string v0, "fonts/ArefRuqaa-Bold.ttf"

    invoke-static {p0, v0}, Landroid/graphics/Typeface;->createFromAsset(Landroid/content/res/AssetManager;Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object p0

    sput-object p0, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    return-void
.end method

.method public static lp(IIF)Landroid/widget/LinearLayout$LayoutParams;
    .locals 1

    .line 121
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v0, p0, p1, p2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    return-object v0
.end method

.method public static margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;
    .locals 0

    .line 125
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p2

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-static {p4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p4

    invoke-virtual {p0, p1, p2, p3, p4}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    return-object p0
.end method

.method public static pill(Landroid/content/Context;Ljava/lang/String;IIF)Landroid/widget/TextView;
    .locals 1

    const/4 v0, 0x1

    .line 113
    invoke-static {p0, p1, p4, p3, v0}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    const/16 p1, 0x11

    .line 114
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setGravity(I)V

    const/16 p1, 0x28

    const/4 p3, 0x0

    .line 115
    invoke-static {p2, p1, p3, p3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 p1, 0xc

    .line 116
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p2

    const/4 p3, 0x6

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p4

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-virtual {p0, p2, p4, p1, p3}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object p0
.end method

.method public static round(IIII)Landroid/graphics/drawable/GradientDrawable;
    .locals 2

    .line 55
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 56
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->gradFor(I)[I

    move-result-object v1

    if-eqz v1, :cond_0

    .line 57
    sget-object p0, Landroid/graphics/drawable/GradientDrawable$Orientation;->TL_BR:Landroid/graphics/drawable/GradientDrawable$Orientation;

    invoke-virtual {v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setOrientation(Landroid/graphics/drawable/GradientDrawable$Orientation;)V

    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setColors([I)V

    goto :goto_0

    :cond_0
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 58
    :goto_0
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p0

    int-to-float p0, p0

    invoke-virtual {v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    if-lez p3, :cond_1

    .line 59
    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p0

    invoke-virtual {v0, p0, p2}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    :cond_1
    return-object v0
.end method

.method public static row(Landroid/content/Context;)Landroid/widget/LinearLayout;
    .locals 1

    .line 73
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 p0, 0x0

    invoke-virtual {v0, p0}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 p0, 0x10

    invoke-virtual {v0, p0}, Landroid/widget/LinearLayout;->setGravity(I)V

    return-object v0
.end method

.method public static section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;
    .locals 6

    .line 93
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0x12

    .line 94
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/16 v3, 0xe

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/4 v4, 0x2

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v0, v2, v3, v1, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 95
    new-instance v1, Landroid/view/View;

    invoke-direct {v1, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const v2, -0x365dd9

    const/4 v3, 0x0

    .line 96
    invoke-static {v2, v4, v3, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 97
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v4, 0x4

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0x10

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-direct {v2, v4, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const v1, -0xe0dbdf

    const/4 v2, 0x1

    const/high16 v4, 0x41700000    # 15.0f

    .line 98
    invoke-static {p0, p1, v4, v1, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    const/16 p1, 0x8

    .line 99
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    invoke-virtual {p0, p1, v3, v3, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 100
    invoke-virtual {v0, p0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method public static shadow(Landroid/view/View;I)V
    .locals 0

    .line 77
    :try_start_0
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p1

    int-to-float p1, p1

    invoke-virtual {p0, p1}, Landroid/view/View;->setElevation(F)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    return-void
.end method

.method public static tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;
    .locals 1

    .line 30
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 31
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setTextSize(F)V

    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    if-eqz p4, :cond_0

    .line 32
    sget-object p0, Landroid/graphics/Typeface;->DEFAULT_BOLD:Landroid/graphics/Typeface;

    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    :cond_0
    const/4 p0, 0x4

    .line 33
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setTextDirection(I)V

    const p0, 0x800003

    .line 34
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setGravity(I)V

    return-object v0
.end method

.method public static tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;
    .locals 1

    const/4 v0, 0x0

    .line 39
    invoke-static {p0, p1, p2, p3, v0}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    .line 40
    invoke-virtual {p0, p4}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    const/4 p1, 0x0

    const p2, 0x3faccccd    # 1.35f

    .line 41
    invoke-virtual {p0, p1, p2}, Landroid/widget/TextView;->setLineSpacing(FF)V

    return-object p0
.end method
