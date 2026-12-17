.class public Lapp/mahmoud/muezzin/MoreScreen;
.super Ljava/lang/Object;
.source "MoreScreen.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lapp/mahmoud/muezzin/MoreScreen$Compass;
    }
.end annotation


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field final s:Lapp/mahmoud/muezzin/Store;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 1

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    return-void
.end method

.method static bearing(DD)D
    .locals 8

    const-wide v0, 0x40356c28f5c28f5cL    # 21.4225

    .line 109
    invoke-static {v0, v1}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide v0

    const-wide v2, 0x4043e9c0ebedfa44L    # 39.8262

    invoke-static {v2, v3}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide v2

    invoke-static {p0, p1}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide p0

    invoke-static {p2, p3}, Ljava/lang/Math;->toRadians(D)D

    move-result-wide p2

    sub-double/2addr v2, p2

    .line 111
    invoke-static {v2, v3}, Ljava/lang/Math;->sin(D)D

    move-result-wide p2

    invoke-static {v0, v1}, Ljava/lang/Math;->cos(D)D

    move-result-wide v4

    mul-double/2addr p2, v4

    .line 112
    invoke-static {p0, p1}, Ljava/lang/Math;->cos(D)D

    move-result-wide v4

    invoke-static {v0, v1}, Ljava/lang/Math;->sin(D)D

    move-result-wide v6

    mul-double/2addr v4, v6

    invoke-static {p0, p1}, Ljava/lang/Math;->sin(D)D

    move-result-wide p0

    invoke-static {v0, v1}, Ljava/lang/Math;->cos(D)D

    move-result-wide v0

    mul-double/2addr p0, v0

    invoke-static {v2, v3}, Ljava/lang/Math;->cos(D)D

    move-result-wide v0

    mul-double/2addr p0, v0

    sub-double/2addr v4, p0

    .line 113
    invoke-static {p2, p3, v4, v5}, Ljava/lang/Math;->atan2(DD)D

    move-result-wide p0

    invoke-static {p0, p1}, Ljava/lang/Math;->toDegrees(D)D

    move-result-wide p0

    const-wide p2, 0x4076800000000000L    # 360.0

    add-double/2addr p0, p2

    rem-double/2addr p0, p2

    return-wide p0
.end method

.method static creditList()Ljava/lang/String;
    .locals 6

    .line 47
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    sget-object v1, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    array-length v2, v1

    const/4 v3, 0x0

    :goto_0
    if-ge v3, v2, :cond_0

    aget-object v4, v1, v3

    const-string v5, "\n   - "

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v5, 0x1

    aget-object v5, v4, v5

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, ": "

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v5, 0x3

    aget-object v4, v4, v5

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method


# virtual methods
.method about()Landroid/view/View;
    .locals 8

    .line 50
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 51
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0639\u0646 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 52
    new-instance v1, Landroid/widget/ScrollView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 53
    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/16 v3, 0x10

    .line 54
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0xc

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v6, 0x18

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-virtual {v2, v4, v5, v3, v6}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 55
    invoke-virtual {v1, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 63
    invoke-static {}, Lapp/mahmoud/muezzin/MoreScreen;->creditList()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u062a\u0637\u0628\u064a\u0642 \u00ab\u0635\u0644\u0627\u0648\u062a\u064a\u00bb \u0644\u0644\u0627\u0633\u062a\u062e\u062f\u0627\u0645 \u0627\u0644\u0634\u062e\u0635\u064a. \u0645\u0648\u0627\u0642\u064a\u062a \u0627\u0644\u0635\u0644\u0627\u0629 \u062a\u064f\u062d\u0633\u0628 \u062f\u0627\u062e\u0644 \u0627\u0644\u0647\u0627\u062a\u0641 \u0628\u062f\u0648\u0646 \u0625\u0646\u062a\u0631\u0646\u062a \u0628\u0637\u0631\u064a\u0642\u0629 \u0627\u0644\u0647\u064a\u0626\u0629 \u0627\u0644\u0645\u0635\u0631\u064a\u0629 \u0627\u0644\u0639\u0627\u0645\u0629 \u0644\u0644\u0645\u0633\u0627\u062d\u0629 (\u0627\u0644\u0641\u062c\u0631 19.5\u00b0 \u0648\u0627\u0644\u0639\u0634\u0627\u0621 17.5\u00b0)\u060c \u0648\u064a\u0645\u0643\u0646 \u0636\u0628\u0637 \u0643\u0644 \u0635\u0644\u0627\u0629 \u0628\u0627\u0644\u062f\u0642\u0627\u0626\u0642 \u0645\u0646 \u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0644\u062a\u0637\u0627\u0628\u0642 \u0627\u0644\u062a\u0642\u0648\u064a\u0645 \u0627\u0644\u0645\u0639\u062a\u0645\u062f \u0639\u0646\u062f\u0643.\n\n\u0627\u0644\u062a\u0627\u0631\u064a\u062e \u0627\u0644\u0647\u062c\u0631\u064a \u0645\u062d\u0633\u0648\u0628 \u0628\u062a\u0642\u0648\u064a\u0645 \u0623\u0645 \u0627\u0644\u0642\u0631\u0649\u060c \u0648\u0642\u062f \u064a\u062e\u062a\u0644\u0641 \u064a\u0648\u0645\u0627\u064b \u0639\u0646 \u0627\u0644\u0625\u0639\u0644\u0627\u0646 \u0627\u0644\u0645\u0635\u0631\u064a\u060c \u0648\u062a\u0642\u062f\u0631 \u062a\u0639\u062f\u0651\u0644\u0647 \u0645\u0646 \u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a.\n\n\u0627\u0644\u0645\u0635\u0627\u062f\u0631:\n\u2022 \u0646\u0635 \u0627\u0644\u0645\u0635\u062d\u0641: \u0627\u0644\u0645\u0635\u062d\u0641 \u0627\u0644\u0639\u062b\u0645\u0627\u0646\u064a \u0645\u0646 \u0645\u0634\u0631\u0648\u0639 Tanzil (tanzil.net) \u0639\u0628\u0631 alquran.cloud\u060c \u0628\u0634\u0631\u0637 \u0639\u062f\u0645 \u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u0646\u0635.\n\u2022 \u0627\u0644\u0623\u0630\u0643\u0627\u0631: \u0645\u062c\u0645\u0648\u0639\u0629 \u00ab\u062d\u0635\u0646 \u0627\u0644\u0645\u0633\u0644\u0645\u00bb \u0645\u0646 \u0642\u0627\u0639\u062f\u0629 osamayy/azkar-db.\n\u2022 \u0627\u0644\u0623\u062d\u0627\u062f\u064a\u062b: \u0645\u062c\u0645\u0648\u0639\u0629 hadith-api (fawazahmed0) \u0644\u0644\u0623\u0631\u0628\u0639\u064a\u0646 \u0627\u0644\u0646\u0648\u0648\u064a\u0629 \u0648\u0635\u062d\u064a\u062d \u0627\u0644\u0628\u062e\u0627\u0631\u064a \u0648\u0635\u062d\u064a\u062d \u0645\u0633\u0644\u0645.\n\u2022 \u0627\u0644\u062a\u0644\u0627\u0648\u0627\u062a: \u062a\u064f\u0628\u062b\u0651 \u0645\u0646 mp3quran.net.\n\u2022 \u0623\u0635\u0648\u0627\u062a \u0627\u0644\u0623\u0630\u0627\u0646 (\u0645\u0646 Wikimedia Commons): "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "\n\u2022 \u0627\u0644\u062e\u0637\u0648\u0637: Amiri \u0648Aref Ruqaa (\u0631\u062e\u0635\u0629 OFL).\n\n\u0645\u0644\u0627\u062d\u0638\u0629: \u0627\u0644\u062a\u0642\u062f\u064a\u0631 \u0627\u0644\u0634\u0631\u0639\u064a \u0644\u0635\u062d\u0629 \u0627\u0644\u0623\u062d\u0627\u062f\u064a\u062b \u062e\u0627\u0631\u062c \u0627\u0644\u0635\u062d\u064a\u062d\u064a\u0646 \u063a\u064a\u0631 \u0645\u0636\u0645\u064e\u0651\u0646."

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    .line 66
    iget-object v4, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v5, -0xe0dbdf

    sget-object v6, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const/high16 v7, 0x41880000    # 17.0f

    invoke-static {v4, v3, v7, v5, v6}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    .line 67
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v2, 0x0

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v4, -0x1

    .line 68
    invoke-static {v4, v2, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method build()Landroid/view/View;
    .locals 11

    .line 23
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 24
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0645\u0632\u064a\u062f"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v1, "\ud83d\udee1 \u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u2014 \u0643\u0644 \u0627\u0644\u062e\u0637\u0648\u0627\u062a \u0641\u064a \u0634\u0627\u0634\u0629 \u0648\u0627\u062d\u062f\u0629"

    const-string v2, "g"

    .line 25
    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v3

    const-string v1, "\ud83e\udded \u0627\u062a\u062c\u0627\u0647 \u0627\u0644\u0642\u0628\u0644\u0629"

    const-string v2, "q"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v4

    const-string v1, "\ud83d\udcff \u0627\u0644\u0645\u0633\u0628\u062d\u0629"

    const-string v2, "t"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v5

    const-string v1, "\ud83c\udf99 \u0645\u0643\u062a\u0628\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0648\u0627\u062e\u062a\u064a\u0627\u0631 \u0627\u0644\u0645\u0624\u0630\u0646"

    const-string v2, "l"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v6

    const-string v1, "\ud83d\udd0d \u0627\u0644\u062a\u0634\u062e\u064a\u0635 \u2014 \u0643\u0644 \u062a\u0635\u0631\u064a\u062d \u0648\u062d\u0627\u0644\u062a\u0647"

    const-string v2, "d"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v7

    const-string v1, "\u2699\ufe0f \u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0648\u0627\u0644\u0623\u0630\u0627\u0646"

    const-string v2, "s"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v8

    const-string v1, "\u2139\ufe0f \u0639\u0646 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0648\u0627\u0644\u0645\u0635\u0627\u062f\u0631"

    const-string v2, "i"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v9

    filled-new-array/range {v3 .. v9}, [[Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    const/4 v4, 0x7

    if-ge v3, v4, :cond_0

    .line 26
    aget-object v4, v1, v3

    .line 27
    iget-object v5, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v5

    .line 28
    iget-object v6, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    aget-object v7, v4, v2

    const/high16 v8, 0x41a00000    # 20.0f

    const v9, -0xe0dbdf

    const/4 v10, 0x1

    invoke-static {v6, v7, v8, v9, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    const/16 v7, 0xa

    .line 29
    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v6, v2, v8, v2, v7}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 30
    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 31
    new-instance v6, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda0;

    invoke-direct {v6, p0, v4}, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/MoreScreen;[Ljava/lang/String;)V

    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 42
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_0
    return-object v0
.end method

.method synthetic lambda$build$0$app-mahmoud-muezzin-MoreScreen([Ljava/lang/String;Landroid/view/View;)V
    .locals 2

    .line 0
    const/4 p2, 0x1

    .line 32
    aget-object p1, p1, p2

    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    move-result v0

    const/4 v1, -0x1

    sparse-switch v0, :sswitch_data_0

    :goto_0
    move p2, v1

    goto :goto_1

    :sswitch_0
    const-string p2, "t"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_0

    goto :goto_0

    :cond_0
    const/4 p2, 0x5

    goto :goto_1

    :sswitch_1
    const-string p2, "s"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_1

    goto :goto_0

    :cond_1
    const/4 p2, 0x4

    goto :goto_1

    :sswitch_2
    const-string p2, "q"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_2

    goto :goto_0

    :cond_2
    const/4 p2, 0x3

    goto :goto_1

    :sswitch_3
    const-string p2, "l"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_3

    goto :goto_0

    :cond_3
    const/4 p2, 0x2

    goto :goto_1

    :sswitch_4
    const-string v0, "g"

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_5

    goto :goto_0

    :sswitch_5
    const-string p2, "d"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_4

    goto :goto_0

    :cond_4
    const/4 p2, 0x0

    :cond_5
    :goto_1
    packed-switch p2, :pswitch_data_0

    .line 39
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen;->about()Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 35
    :pswitch_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen;->tasbih()Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 37
    :pswitch_1
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/SettingsUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 34
    :pswitch_2
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MoreScreen;->qibla()Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 38
    :pswitch_3
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 33
    :pswitch_4
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance p2, Lapp/mahmoud/muezzin/GuardScreen;

    invoke-direct {p2, p1}, Lapp/mahmoud/muezzin/GuardScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/GuardScreen;->build()Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 36
    :pswitch_5
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance p2, Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-direct {p2, p1}, Lapp/mahmoud/muezzin/DiagnoseScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/DiagnoseScreen;->build()Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    :goto_2
    return-void

    :sswitch_data_0
    .sparse-switch
        0x64 -> :sswitch_5
        0x67 -> :sswitch_4
        0x6c -> :sswitch_3
        0x71 -> :sswitch_2
        0x73 -> :sswitch_1
        0x74 -> :sswitch_0
    .end sparse-switch

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method synthetic lambda$tasbih$1$app-mahmoud-muezzin-MoreScreen(Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 2

    .line 84
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->tasbih()I

    move-result v0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/Store;->tasbihTarget()I

    move-result p1

    if-nez p1, :cond_0

    const-string p1, "\u0628\u062f\u0648\u0646 \u062d\u062f"

    goto :goto_0

    :cond_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/Store;->tasbihTarget()I

    move-result p1

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u0627\u0644\u0647\u062f\u0641: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    :goto_0
    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method synthetic lambda$tasbih$2$app-mahmoud-muezzin-MoreScreen(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 4

    .line 87
    iget-object p2, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/Store;->tasbih()I

    move-result p2

    add-int/lit8 p2, p2, 0x1

    .line 88
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->tasbihTarget()I

    move-result v0

    .line 89
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "vibrator"

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/os/Vibrator;

    if-lez v0, :cond_0

    .line 90
    :try_start_0
    rem-int v0, p2, v0

    if-nez v0, :cond_0

    const-wide/16 v2, 0xc8

    goto :goto_0

    :cond_0
    const-wide/16 v2, 0xf

    :goto_0
    invoke-virtual {v1, v2, v3}, Landroid/os/Vibrator;->vibrate(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 91
    :catch_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0, p2}, Lapp/mahmoud/muezzin/Store;->setTasbih(I)V

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method synthetic lambda$tasbih$3$app-mahmoud-muezzin-MoreScreen(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 1

    .line 98
    iget-object p2, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    const/4 v0, 0x0

    invoke-virtual {p2, v0}, Lapp/mahmoud/muezzin/Store;->setTasbih(I)V

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method synthetic lambda$tasbih$4$app-mahmoud-muezzin-MoreScreen(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 5

    .line 0
    const/16 p2, 0x21

    const/16 v0, 0x64

    const/16 v1, 0x3e8

    const/4 v2, 0x0

    .line 100
    filled-new-array {p2, v0, v1, v2}, [I

    move-result-object p2

    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->tasbihTarget()I

    move-result v0

    aget v1, p2, v2

    :goto_0
    const/4 v3, 0x4

    if-ge v2, v3, :cond_1

    aget v4, p2, v2

    if-ne v4, v0, :cond_0

    add-int/lit8 v1, v2, 0x1

    rem-int/2addr v1, v3

    aget v1, p2, v1

    :cond_0
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    :cond_1
    iget-object p2, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p2, v1}, Lapp/mahmoud/muezzin/Store;->setTasbihTarget(I)V

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method qibla()Landroid/view/View;
    .locals 9

    .line 149
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 150
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u062a\u062c\u0627\u0647 \u0627\u0644\u0642\u0628\u0644\u0629"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 151
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/Store;->lat()D

    move-result-wide v1

    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/Store;->lng()D

    move-result-wide v3

    invoke-static {v1, v2, v3, v4}, Lapp/mahmoud/muezzin/MoreScreen;->bearing(DD)D

    move-result-wide v1

    .line 152
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v4, p0, Lapp/mahmoud/muezzin/MoreScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/Store;->city()Ljava/lang/String;

    move-result-object v4

    invoke-static {v1, v2}, Ljava/lang/Math;->round(D)J

    move-result-wide v5

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "\u0645\u0646 "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, ": \u0627\u0644\u0642\u0628\u0644\u0629 \u0639\u0644\u0649 \u0632\u0627\u0648\u064a\u0629 "

    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v4, "\u00b0 \u0645\u0646 \u0627\u0644\u0634\u0645\u0627\u0644. \u0636\u0639 \u0627\u0644\u0647\u0627\u062a\u0641 \u0623\u0641\u0642\u064a\u0627\u064b \u0628\u0639\u064a\u062f\u0627\u064b \u0639\u0646 \u0627\u0644\u0645\u0639\u0627\u062f\u0646\u060c \u0648\u062d\u0631\u0651\u0643\u0647 \u0639\u0644\u0649 \u0634\u0643\u0644 \u0668 \u0644\u0636\u0628\u0637 \u0627\u0644\u0628\u0648\u0635\u0644\u0629. \u0627\u0644\u0633\u0647\u0645 \u0627\u0644\u0630\u0647\u0628\u064a \u064a\u0634\u064a\u0631 \u0644\u0644\u0642\u0628\u0644\u0629."

    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    const/high16 v5, 0x41600000    # 14.0f

    const v6, -0x91898e

    const/4 v7, 0x0

    invoke-static {v3, v4, v5, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    const/16 v4, 0x10

    .line 153
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/16 v6, 0xa

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/4 v8, 0x4

    invoke-static {v8}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-virtual {v3, v5, v6, v4, v8}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 154
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 155
    new-instance v3, Lapp/mahmoud/muezzin/MoreScreen$Compass;

    iget-object v4, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v3, v4, v1, v2}, Lapp/mahmoud/muezzin/MoreScreen$Compass;-><init>(Landroid/content/Context;D)V

    const/4 v1, -0x1

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-static {v1, v7, v2}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v0, v3, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method tasbih()Landroid/view/View;
    .locals 12

    .line 74
    iget-object v0, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 75
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0645\u0633\u0628\u062d\u0629"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v1, 0x1

    .line 76
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 77
    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, ""

    const/high16 v4, 0x42800000    # 64.0f

    const v5, -0xf0a5b6

    invoke-static {v2, v3, v4, v5, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    const/16 v4, 0x11

    .line 78
    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setGravity(I)V

    .line 79
    iget-object v6, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v7, 0x41800000    # 16.0f

    const v8, -0x91898e

    const/4 v9, 0x0

    invoke-static {v6, v3, v7, v8, v9}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    .line 80
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setGravity(I)V

    .line 81
    iget-object v6, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u0633\u0628\u0651\u062d"

    const/high16 v8, 0x41f00000    # 30.0f

    const/4 v10, -0x1

    invoke-static {v6, v7, v8, v10, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 82
    invoke-virtual {v1, v4}, Landroid/widget/TextView;->setGravity(I)V

    const/4 v4, 0x6

    const/16 v6, 0x6e

    const v7, -0x365dd9

    .line 83
    invoke-static {v5, v6, v7, v4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v4

    invoke-virtual {v1, v4}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 84
    new-instance v4, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda1;

    invoke-direct {v4, p0, v2, v3}, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/MoreScreen;Landroid/widget/TextView;Landroid/widget/TextView;)V

    .line 85
    invoke-interface {v4}, Ljava/lang/Runnable;->run()V

    .line 86
    new-instance v6, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda2;

    invoke-direct {v6, p0, v4}, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/MoreScreen;Ljava/lang/Runnable;)V

    invoke-virtual {v1, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 93
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v8, -0x2

    invoke-direct {v6, v10, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v11, 0x18

    invoke-static {v6, v9, v11, v9, v9}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v0, v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 94
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 95
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v3, 0xdc

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-direct {v2, v6, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v2, v9, v11, v9, v11}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 96
    iget-object v1, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 97
    iget-object v2, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u062a\u0635\u0641\u064a\u0631"

    invoke-static {v2, v3, v7, v10}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 98
    new-instance v3, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda3;

    invoke-direct {v3, p0, v4}, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/MoreScreen;Ljava/lang/Runnable;)V

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 99
    iget-object v3, p0, Lapp/mahmoud/muezzin/MoreScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, "\u0627\u0644\u0647\u062f\u0641"

    invoke-static {v3, v6, v5, v10}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 100
    new-instance v5, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda4;

    invoke-direct {v5, p0, v4}, Lapp/mahmoud/muezzin/MoreScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/MoreScreen;Ljava/lang/Runnable;)V

    invoke-virtual {v3, v5}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/high16 v4, 0x3f800000    # 1.0f

    .line 101
    invoke-static {v9, v8, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    const/16 v6, 0xc

    const/4 v7, 0x4

    invoke-static {v5, v6, v9, v7, v9}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v1, v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 102
    invoke-static {v9, v8, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-static {v2, v7, v9, v6, v9}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v1, v3, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 103
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method
