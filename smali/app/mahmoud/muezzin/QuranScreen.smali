.class public Lapp/mahmoud/muezzin/QuranScreen;
.super Ljava/lang/Object;
.source "QuranScreen.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lapp/mahmoud/muezzin/QuranScreen$Hit;,
        Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;
    }
.end annotation


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field h:Landroid/os/Handler;

.field final s:Lapp/mahmoud/muezzin/Store;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 27
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 25
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->h:Landroid/os/Handler;

    .line 27
    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    return-void
.end method

.method static synthetic lambda$reader$10(I[ILandroid/widget/TextView;Landroid/widget/ScrollView;)V
    .locals 1

    const/4 v0, 0x1

    if-le p0, v0, :cond_0

    .line 177
    array-length v0, p1

    if-ge p0, v0, :cond_0

    .line 179
    :try_start_0
    invoke-virtual {p2}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    move-result-object v0

    aget p0, p1, p0

    invoke-virtual {v0, p0}, Landroid/text/Layout;->getLineForOffset(I)I

    move-result p0

    .line 180
    invoke-virtual {p2}, Landroid/widget/TextView;->getTop()I

    move-result p1

    invoke-virtual {p2}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    move-result-object p2

    invoke-virtual {p2, p0}, Landroid/text/Layout;->getLineTop(I)I

    move-result p0

    add-int/2addr p1, p0

    const/4 p0, 0x0

    invoke-virtual {p3, p0, p1}, Landroid/widget/ScrollView;->scrollTo(II)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    return-void
.end method


# virtual methods
.method synthetic lambda$list$0$app-mahmoud-muezzin-QuranScreen(Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V
    .locals 0

    .line 50
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    invoke-virtual {p0, p3}, Lapp/mahmoud/muezzin/QuranScreen;->showSurahs(Landroid/widget/ListView;)V

    return-void
.end method

.method synthetic lambda$list$1$app-mahmoud-muezzin-QuranScreen(Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V
    .locals 2

    .line 49
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 50
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda2;

    invoke-direct {v1, p0, p1, p2, p3}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V

    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :catch_0
    return-void
.end method

.method synthetic lambda$list$2$app-mahmoud-muezzin-QuranScreen(Landroid/widget/ListView;Ljava/util/ArrayList;)V
    .locals 0

    .line 66
    invoke-virtual {p0, p1, p2}, Lapp/mahmoud/muezzin/QuranScreen;->showHits(Landroid/widget/ListView;Ljava/util/ArrayList;)V

    return-void
.end method

.method synthetic lambda$list$3$app-mahmoud-muezzin-QuranScreen(Ljava/lang/String;Landroid/widget/ListView;)V
    .locals 6

    .line 56
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    const/4 v1, 0x1

    move v2, v1

    :goto_0
    const/16 v3, 0x72

    if-gt v2, v3, :cond_2

    move v3, v1

    .line 59
    :goto_1
    sget-object v4, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v4, v4, v2

    if-gt v3, v4, :cond_1

    .line 60
    invoke-static {v2, v3}, Lapp/mahmoud/muezzin/Data;->ayah(II)Ljava/lang/String;

    move-result-object v4

    .line 61
    invoke-static {v4}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v5

    if-eqz v5, :cond_0

    .line 62
    new-instance v5, Lapp/mahmoud/muezzin/QuranScreen$Hit;

    invoke-direct {v5}, Lapp/mahmoud/muezzin/QuranScreen$Hit;-><init>()V

    iput v2, v5, Lapp/mahmoud/muezzin/QuranScreen$Hit;->s:I

    iput v3, v5, Lapp/mahmoud/muezzin/QuranScreen$Hit;->a:I

    iput-object v4, v5, Lapp/mahmoud/muezzin/QuranScreen$Hit;->text:Ljava/lang/String;

    invoke-virtual {v0, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 63
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v4

    const/16 v5, 0x96

    if-lt v4, v5, :cond_0

    goto :goto_2

    :cond_0
    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    :cond_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 66
    :cond_2
    :goto_2
    iget-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;

    invoke-direct {v1, p0, p2, v0}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/ListView;Ljava/util/ArrayList;)V

    invoke-virtual {p1, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method synthetic lambda$list$4$app-mahmoud-muezzin-QuranScreen(Landroid/widget/EditText;Landroid/widget/ListView;Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z
    .locals 0

    .line 53
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    .line 54
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    move-result p3

    const/4 p4, 0x2

    const/4 p5, 0x1

    if-ge p3, p4, :cond_0

    invoke-virtual {p0, p2}, Lapp/mahmoud/muezzin/QuranScreen;->showSurahs(Landroid/widget/ListView;)V

    return p5

    .line 55
    :cond_0
    new-instance p3, Ljava/lang/Thread;

    new-instance p4, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda11;

    invoke-direct {p4, p0, p1, p2}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Ljava/lang/String;Landroid/widget/ListView;)V

    invoke-direct {p3, p4}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 67
    invoke-virtual {p3}, Ljava/lang/Thread;->start()V

    return p5
.end method

.method synthetic lambda$reader$11$app-mahmoud-muezzin-QuranScreen(Landroid/widget/TextView;Landroid/widget/ScrollView;I[I)V
    .locals 2

    .line 187
    :try_start_0
    invoke-virtual {p1}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    move-result-object v0

    if-nez v0, :cond_0

    return-void

    .line 188
    :cond_0
    invoke-virtual {p2}, Landroid/widget/ScrollView;->getScrollY()I

    move-result p2

    invoke-virtual {p1}, Landroid/widget/TextView;->getTop()I

    move-result v0

    sub-int/2addr p2, v0

    const/4 v0, 0x0

    invoke-static {v0, p2}, Ljava/lang/Math;->max(II)I

    move-result p2

    .line 189
    invoke-virtual {p1}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    move-result-object v0

    invoke-virtual {v0, p2}, Landroid/text/Layout;->getLineForVertical(I)I

    move-result p2

    .line 190
    invoke-virtual {p1}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    move-result-object p1

    invoke-virtual {p1, p2}, Landroid/text/Layout;->getLineStart(I)I

    move-result p1

    const/4 p2, 0x1

    move v0, p2

    .line 192
    :goto_0
    sget-object v1, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v1, v1, p3

    if-gt p2, v1, :cond_2

    aget v1, p4, p2

    if-gt v1, p1, :cond_1

    move v0, p2

    :cond_1
    add-int/lit8 p2, p2, 0x1

    goto :goto_0

    .line 193
    :cond_2
    iget-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p1, p3, v0}, Lapp/mahmoud/muezzin/Store;->setLast(II)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method synthetic lambda$reader$7$app-mahmoud-muezzin-QuranScreen(Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 159
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/Store;->quranSize()I

    move-result p2

    add-int/lit8 p2, p2, -0x2

    const/16 v0, 0x12

    invoke-static {v0, p2}, Ljava/lang/Math;->max(II)I

    move-result p2

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0, p2}, Lapp/mahmoud/muezzin/Store;->setQuranSize(I)V

    int-to-float p2, p2

    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setTextSize(F)V

    return-void
.end method

.method synthetic lambda$reader$8$app-mahmoud-muezzin-QuranScreen(Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 160
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/Store;->quranSize()I

    move-result p2

    add-int/lit8 p2, p2, 0x2

    const/16 v0, 0x2c

    invoke-static {v0, p2}, Ljava/lang/Math;->min(II)I

    move-result p2

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0, p2}, Lapp/mahmoud/muezzin/Store;->setQuranSize(I)V

    int-to-float p2, p2

    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setTextSize(F)V

    return-void
.end method

.method synthetic lambda$reader$9$app-mahmoud-muezzin-QuranScreen(ILandroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 163
    iget-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p3, p1}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result p3

    xor-int/lit8 p3, p3, 0x1

    .line 164
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0, p1, p3}, Lapp/mahmoud/muezzin/Store;->setSurahRead(IZ)V

    if-eqz p3, :cond_0

    const-string p1, "\u062a\u0645\u062a \u0627\u0644\u0642\u0631\u0627\u0621\u0629 \u2713"

    goto :goto_0

    :cond_0
    const-string p1, "\u0639\u0644\u0651\u0645\u0647\u0627 \u0645\u0642\u0631\u0648\u0621\u0629"

    .line 165
    :goto_0
    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-eqz p3, :cond_1

    const p1, -0x365dd9

    goto :goto_1

    :cond_1
    const p1, -0xf0a5b6

    :goto_1
    const/16 p3, 0x8

    const/4 v0, 0x0

    .line 166
    invoke-static {p1, p3, v0, v0}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    return-void
.end method

.method synthetic lambda$showHits$6$app-mahmoud-muezzin-QuranScreen(Ljava/util/ArrayList;Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 122
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p1, p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p3

    check-cast p3, Lapp/mahmoud/muezzin/QuranScreen$Hit;

    iget p3, p3, Lapp/mahmoud/muezzin/QuranScreen$Hit;->s:I

    invoke-virtual {p1, p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;

    iget p1, p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;->a:I

    invoke-virtual {p0, p3, p1}, Lapp/mahmoud/muezzin/QuranScreen;->reader(II)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p2, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$showSurahs$5$app-mahmoud-muezzin-QuranScreen(Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 96
    iget-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    add-int/lit8 p3, p3, 0x1

    const/4 p2, 0x0

    invoke-virtual {p0, p3, p2}, Lapp/mahmoud/muezzin/QuranScreen;->reader(II)Landroid/view/View;

    move-result-object p2

    invoke-virtual {p1, p2}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method list()Landroid/view/View;
    .locals 10

    .line 32
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 33
    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0645\u0635\u062d\u0641 \u0627\u0644\u0634\u0631\u064a\u0641"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 34
    new-instance v1, Landroid/widget/EditText;

    iget-object v2, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v2, "\u0627\u0628\u062d\u062b \u0641\u064a \u0627\u0644\u0642\u0631\u0622\u0646 (\u0643\u0644\u0645\u0629 \u0623\u0648 \u062c\u0632\u0621 \u0645\u0646 \u0622\u064a\u0629)"

    .line 35
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const/4 v2, 0x4

    .line 36
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setTextDirection(I)V

    const/4 v3, 0x1

    .line 37
    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setSingleLine(Z)V

    const/4 v4, 0x3

    .line 38
    invoke-virtual {v1, v4}, Landroid/widget/EditText;->setImeOptions(I)V

    const v4, -0x222223

    const/4 v5, -0x1

    const/16 v6, 0x8

    .line 39
    invoke-static {v5, v6, v4, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v3, 0xc

    .line 40
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v7, 0xa

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v1, v4, v8, v9, v7}, Landroid/widget/EditText;->setPadding(IIII)V

    .line 41
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v7, -0x2

    invoke-direct {v4, v5, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v4, v3, v6, v3, v2}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 42
    new-instance v2, Landroid/widget/ListView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v2, v3}, Landroid/widget/ListView;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x0

    .line 43
    invoke-virtual {v2, v3}, Landroid/widget/ListView;->setDividerHeight(I)V

    const/high16 v4, 0x3f800000    # 1.0f

    .line 44
    invoke-static {v5, v3, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v0, v2, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 45
    iget-object v4, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v5, 0x41700000    # 15.0f

    const v6, -0x91898e

    const-string v7, "\u062c\u0627\u0631\u064d \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0635\u062d\u0641\u2026"

    invoke-static {v4, v7, v5, v6, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    const/16 v4, 0x10

    .line 46
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-virtual {v3, v5, v6, v7, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 47
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 48
    new-instance v4, Ljava/lang/Thread;

    new-instance v5, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda3;

    invoke-direct {v5, p0, v0, v3, v2}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V

    invoke-direct {v4, v5}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 51
    invoke-virtual {v4}, Ljava/lang/Thread;->start()V

    .line 52
    new-instance v3, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;

    invoke-direct {v3, p0, v1, v2}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/EditText;Landroid/widget/ListView;)V

    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setOnEditorActionListener(Landroid/widget/TextView$OnEditorActionListener;)V

    return-object v0
.end method

.method reader(II)Landroid/view/View;
    .locals 17

    move-object/from16 v6, p0

    move/from16 v4, p1

    move/from16 v0, p2

    const/4 v1, 0x0

    .line 127
    :try_start_0
    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 128
    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 129
    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v3, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v3, v3, v4

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v8, "\u0633\u0648\u0631\u0629 "

    invoke-direct {v5, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-static {v2, v3}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 130
    new-instance v3, Landroid/widget/ScrollView;

    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v3, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 131
    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/16 v5, 0x10

    .line 132
    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    const/16 v9, 0xc

    invoke-static {v9}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/16 v10, 0x18

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-virtual {v2, v8, v9, v5, v10}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 133
    invoke-virtual {v3, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    const v5, -0xf0a5b6

    const/4 v8, 0x1

    if-eq v4, v8, :cond_0

    const/16 v9, 0x9

    if-eq v4, v9, :cond_0

    .line 135
    iget-object v9, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v10, 0x41d00000    # 26.0f

    sget-object v11, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    const-string v12, "\u0628\u0650\u0633\u0652\u0645\u0650 \u0671\u0644\u0644\u064e\u0651\u0647\u0650 \u0671\u0644\u0631\u064e\u0651\u062d\u0652\u0645\u064e\u0670\u0646\u0650 \u0671\u0644\u0631\u064e\u0651\u062d\u0650\u064a\u0645\u0650"

    invoke-static {v9, v12, v10, v5, v11}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v9

    const/16 v10, 0x11

    .line 136
    invoke-virtual {v9, v10}, Landroid/widget/TextView;->setGravity(I)V

    .line 137
    invoke-virtual {v2, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 139
    :cond_0
    new-instance v9, Landroid/text/SpannableStringBuilder;

    invoke-direct {v9}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 140
    sget-object v10, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v10, v10, v4

    add-int/lit8 v10, v10, 0x2

    new-array v10, v10, [I

    move v11, v8

    .line 141
    :goto_0
    sget-object v12, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v12, v12, v4

    const v13, -0x365dd9

    if-gt v11, v12, :cond_1

    .line 142
    invoke-virtual {v9}, Landroid/text/SpannableStringBuilder;->length()I

    move-result v12

    aput v12, v10, v11

    .line 143
    invoke-static {v4, v11}, Lapp/mahmoud/muezzin/Data;->ayah(II)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v9, v12}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 144
    invoke-virtual {v9}, Landroid/text/SpannableStringBuilder;->length()I

    move-result v12

    const-string v14, " \ufd3f"

    .line 145
    invoke-virtual {v9, v14}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    move-result-object v14

    invoke-static {v11}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v14, v15}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    move-result-object v14

    const-string v15, "\ufd3e "

    invoke-virtual {v14, v15}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 146
    new-instance v14, Landroid/text/style/ForegroundColorSpan;

    invoke-direct {v14, v13}, Landroid/text/style/ForegroundColorSpan;-><init>(I)V

    invoke-virtual {v9}, Landroid/text/SpannableStringBuilder;->length()I

    move-result v13

    const/16 v15, 0x21

    invoke-virtual {v9, v14, v12, v13, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    add-int/lit8 v11, v11, 0x1

    goto :goto_0

    .line 148
    :cond_1
    iget-object v11, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v12, v6, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v12}, Lapp/mahmoud/muezzin/Store;->quranSize()I

    move-result v12

    int-to-float v12, v12

    sget-object v14, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    const-string v15, ""

    const v5, -0xe0dbdf

    invoke-static {v11, v15, v12, v5, v14}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v11

    .line 149
    invoke-virtual {v11, v9}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/4 v9, 0x0

    const v12, 0x3fd9999a    # 1.7f

    .line 150
    invoke-virtual {v11, v9, v12}, Landroid/widget/TextView;->setLineSpacing(FF)V

    const/4 v9, 0x5

    .line 151
    invoke-virtual {v11, v9}, Landroid/widget/TextView;->setTextAlignment(I)V

    .line 152
    new-instance v9, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v12, -0x1

    const/4 v14, -0x2

    invoke-direct {v9, v12, v14}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v15, 0x8

    invoke-static {v9, v1, v15, v1, v15}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v9

    invoke-virtual {v2, v11, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 154
    iget-object v2, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    .line 155
    invoke-static {v15}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    const/16 v16, 0x6

    invoke-static/range {v16 .. v16}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v13

    invoke-static {v15}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v15

    invoke-static/range {v16 .. v16}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-virtual {v2, v9, v13, v15, v8}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 156
    invoke-static {v12, v1, v1, v1}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v8

    invoke-virtual {v2, v8}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 157
    iget-object v8, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v9, "\u0623-"

    const v13, -0x171d30

    invoke-static {v8, v9, v13, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v8

    .line 158
    iget-object v9, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v15, "\u0623+"

    invoke-static {v9, v15, v13, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v5

    .line 159
    new-instance v9, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda5;

    invoke-direct {v9, v6, v11}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/TextView;)V

    invoke-virtual {v8, v9}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 160
    new-instance v9, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda6;

    invoke-direct {v9, v6, v11}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/TextView;)V

    invoke-virtual {v5, v9}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 161
    iget-object v9, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v13, v6, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v13, v4}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result v13

    if-eqz v13, :cond_2

    const-string v13, "\u062a\u0645\u062a \u0627\u0644\u0642\u0631\u0627\u0621\u0629 \u2713"

    goto :goto_1

    :cond_2
    const-string v13, "\u0639\u0644\u0651\u0645\u0647\u0627 \u0645\u0642\u0631\u0648\u0621\u0629"

    :goto_1
    iget-object v15, v6, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v15, v4}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result v15

    if-eqz v15, :cond_3

    const v15, -0x365dd9

    goto :goto_2

    :cond_3
    const v15, -0xf0a5b6

    :goto_2
    invoke-static {v9, v13, v15, v12}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v9

    .line 162
    new-instance v13, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda7;

    invoke-direct {v13, v6, v4, v9}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/QuranScreen;ILandroid/widget/TextView;)V

    invoke-virtual {v9, v13}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/high16 v13, 0x3f800000    # 1.0f

    .line 168
    invoke-static {v1, v14, v13}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v15

    const/4 v12, 0x4

    invoke-static {v15, v1, v1, v12, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v15

    invoke-virtual {v2, v8, v15}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 169
    invoke-static {v1, v14, v13}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-static {v8, v1, v1, v12, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-virtual {v2, v5, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/high16 v5, 0x40400000    # 3.0f

    .line 170
    invoke-static {v1, v14, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v2, v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/4 v5, -0x1

    .line 172
    invoke-static {v5, v1, v13}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v7, v3, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 173
    invoke-virtual {v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 176
    new-instance v1, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;

    invoke-direct {v1, v0, v10, v11, v3}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;-><init>(I[ILandroid/widget/TextView;Landroid/widget/ScrollView;)V

    invoke-virtual {v3, v1}, Landroid/widget/ScrollView;->post(Ljava/lang/Runnable;)Z

    .line 184
    iget-object v1, v6, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    const/4 v2, 0x1

    invoke-static {v2, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    invoke-virtual {v1, v4, v0}, Lapp/mahmoud/muezzin/Store;->setLast(II)V

    .line 185
    invoke-virtual {v3}, Landroid/widget/ScrollView;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object v8

    new-instance v9, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;

    move-object v0, v9

    move-object/from16 v1, p0

    move-object v2, v11

    move/from16 v4, p1

    move-object v5, v10

    invoke-direct/range {v0 .. v5}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/TextView;Landroid/widget/ScrollView;I[I)V

    invoke-virtual {v8, v9}, Landroid/view/ViewTreeObserver;->addOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    return-object v7

    .line 127
    :catch_0
    iget-object v0, v6, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v2, 0x41800000    # 16.0f

    const v3, -0x4cd9e2

    const-string v4, "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0635\u062d\u0641"

    invoke-static {v0, v4, v2, v3, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    return-object v0
.end method

.method showHits(Landroid/widget/ListView;Ljava/util/ArrayList;)V
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/widget/ListView;",
            "Ljava/util/ArrayList<",
            "Lapp/mahmoud/muezzin/QuranScreen$Hit;",
            ">;)V"
        }
    .end annotation

    .line 108
    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen$2;

    invoke-direct {v0, p0, p2}, Lapp/mahmoud/muezzin/QuranScreen$2;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Ljava/util/ArrayList;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 122
    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;

    invoke-direct {v0, p0, p2}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/QuranScreen;Ljava/util/ArrayList;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    .line 123
    invoke-virtual {p2}, Ljava/util/ArrayList;->isEmpty()Z

    move-result p1

    if-eqz p1, :cond_0

    iget-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string p2, "\u0644\u0627 \u062a\u0648\u062c\u062f \u0646\u062a\u0627\u0626\u062c"

    const/4 v0, 0x0

    invoke-static {p1, p2, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    :cond_0
    return-void
.end method

.method showSurahs(Landroid/widget/ListView;)V
    .locals 1

    .line 74
    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen$1;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/QuranScreen$1;-><init>(Lapp/mahmoud/muezzin/QuranScreen;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 96
    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda1;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/QuranScreen;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    return-void
.end method
