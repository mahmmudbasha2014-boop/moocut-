.class public Lapp/mahmoud/muezzin/HadithScreen;
.super Ljava/lang/Object;
.source "HadithScreen.java"


# static fields
.field static final BOOKS:[[Ljava/lang/String;


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field h:Landroid/os/Handler;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    const-string v0, "\u0627\u0644\u0623\u0631\u0628\u0639\u0648\u0646 \u0627\u0644\u0646\u0648\u0648\u064a\u0629"

    const-string v1, "\u0644\u0644\u0625\u0645\u0627\u0645 \u0627\u0644\u0646\u0648\u0648\u064a"

    const-string v2, "nawawi"

    .line 21
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v0

    const-string v1, "bukhari"

    const-string v2, "\u0635\u062d\u064a\u062d \u0627\u0644\u0628\u062e\u0627\u0631\u064a"

    const-string v3, "\u0645\u0646 \u0627\u0644\u0635\u062d\u064a\u062d\u064a\u0646\u060c \u0643\u0644 \u0623\u062d\u0627\u062f\u064a\u062b\u0647 \u0635\u062d\u064a\u062d\u0629"

    filled-new-array {v1, v2, v3}, [Ljava/lang/String;

    move-result-object v1

    const-string v2, "muslim"

    const-string v4, "\u0635\u062d\u064a\u062d \u0645\u0633\u0644\u0645"

    filled-new-array {v2, v4, v3}, [Ljava/lang/String;

    move-result-object v2

    filled-new-array {v0, v1, v2}, [[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/HadithScreen;->BOOKS:[[Ljava/lang/String;

    return-void
.end method

.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen;->h:Landroid/os/Handler;

    .line 19
    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    return-void
.end method


# virtual methods
.method book([Ljava/lang/String;)Landroid/view/View;
    .locals 13

    .line 43
    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 44
    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v2, 0x1

    aget-object v3, p1, v2

    invoke-static {v1, v3}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 45
    new-instance v8, Landroid/widget/EditText;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v8, v1}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v1, "\u0627\u0628\u062d\u062b (\u062b\u0645 \u0627\u0636\u063a\u0637 \u0628\u062d\u062b)"

    .line 46
    invoke-virtual {v8, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const/4 v1, 0x4

    .line 47
    invoke-virtual {v8, v1}, Landroid/widget/EditText;->setTextDirection(I)V

    .line 48
    invoke-virtual {v8, v2}, Landroid/widget/EditText;->setSingleLine(Z)V

    const/4 v3, 0x3

    .line 49
    invoke-virtual {v8, v3}, Landroid/widget/EditText;->setImeOptions(I)V

    const v3, -0x222223

    const/4 v4, -0x1

    const/16 v5, 0x8

    .line 50
    invoke-static {v4, v5, v3, v2}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v8, v3}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v3, 0xc

    .line 51
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    const/16 v7, 0xa

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v8, v6, v9, v10, v7}, Landroid/widget/EditText;->setPadding(IIII)V

    .line 52
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v7, -0x2

    invoke-direct {v6, v4, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v6, v3, v5, v3, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v0, v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 53
    new-instance v9, Landroid/widget/ListView;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v9, v1}, Landroid/widget/ListView;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x0

    .line 54
    invoke-virtual {v9, v1}, Landroid/widget/ListView;->setDividerHeight(I)V

    const/high16 v3, 0x3f800000    # 1.0f

    .line 55
    invoke-static {v4, v1, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v0, v9, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 56
    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v4, 0x41700000    # 15.0f

    const v5, -0x91898e

    const-string v6, "\u062c\u0627\u0631\u064d \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0643\u062a\u0627\u0628\u2026"

    invoke-static {v3, v6, v4, v5, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    const/16 v1, 0x10

    .line 57
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {v6, v3, v4, v5, v1}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 58
    invoke-virtual {v0, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-array v10, v2, [Lapp/mahmoud/muezzin/Data$Book;

    .line 60
    new-instance v11, Ljava/lang/Thread;

    new-instance v12, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda0;

    move-object v1, v12

    move-object v2, p0

    move-object v3, p1

    move-object v4, v10

    move-object v5, v0

    move-object v7, v9

    invoke-direct/range {v1 .. v7}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/HadithScreen;[Ljava/lang/String;[Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V

    invoke-direct {v11, v12}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 66
    invoke-virtual {v11}, Ljava/lang/Thread;->start()V

    .line 67
    new-instance p1, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;

    invoke-direct {p1, p0, v10, v8, v9}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/HadithScreen;[Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/EditText;Landroid/widget/ListView;)V

    invoke-virtual {v8, p1}, Landroid/widget/EditText;->setOnEditorActionListener(Landroid/widget/TextView$OnEditorActionListener;)V

    return-object v0
.end method

.method detail(Lapp/mahmoud/muezzin/Data$Book;I)Landroid/view/View;
    .locals 8

    .line 103
    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 104
    iget-object v1, p1, Lapp/mahmoud/muezzin/Data$Book;->title:Ljava/lang/String;

    if-eqz v1, :cond_0

    iget-object v1, p1, Lapp/mahmoud/muezzin/Data$Book;->title:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_0

    iget-object v1, p1, Lapp/mahmoud/muezzin/Data$Book;->title:Ljava/lang/String;

    goto :goto_0

    :cond_0
    const-string v1, "\u0627\u0644\u0623\u0631\u0628\u0639\u0648\u0646 \u0627\u0644\u0646\u0648\u0648\u064a\u0629"

    .line 105
    :goto_0
    iget-object v2, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2, v1}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 106
    new-instance v2, Landroid/widget/ScrollView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v2, v3}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 107
    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v3

    const/16 v4, 0x10

    .line 108
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/16 v6, 0xe

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v7, 0x18

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v3, v5, v6, v4, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 109
    invoke-virtual {v2, v3}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 110
    iget-object v4, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v5, p1, Lapp/mahmoud/muezzin/Data$Book;->nums:Ljava/util/List;

    invoke-interface {v5, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/String;

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, " \u00b7 \u062d\u062f\u064a\u062b \u0631\u0642\u0645 "

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/high16 v5, 0x41600000    # 14.0f

    const v6, -0x7585c6

    const/4 v7, 0x1

    invoke-static {v4, v1, v5, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v3, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 111
    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v4, p1, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    invoke-interface {v4, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ljava/lang/String;

    const v4, -0xe0dbdf

    sget-object v5, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const/high16 v6, 0x41c00000    # 24.0f

    invoke-static {v1, p2, v6, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p2

    const/4 v1, 0x0

    const v4, 0x3fcccccd    # 1.6f

    .line 112
    invoke-virtual {p2, v1, v4}, Landroid/widget/TextView;->setLineSpacing(FF)V

    const/16 v1, 0xa

    .line 113
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/4 v5, 0x0

    invoke-virtual {p2, v5, v4, v5, v1}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 114
    invoke-virtual {p2, v7}, Landroid/widget/TextView;->setTextIsSelectable(Z)V

    .line 115
    invoke-virtual {v3, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 116
    iget-object p2, p1, Lapp/mahmoud/muezzin/Data$Book;->note:Ljava/lang/String;

    if-eqz p2, :cond_1

    iget-object p2, p1, Lapp/mahmoud/muezzin/Data$Book;->note:Ljava/lang/String;

    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    move-result p2

    if-nez p2, :cond_1

    iget-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object p1, p1, Lapp/mahmoud/muezzin/Data$Book;->note:Ljava/lang/String;

    const/high16 v1, 0x41400000    # 12.0f

    const v4, -0x91898e

    invoke-static {p2, p1, v1, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v3, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_1
    const/4 p1, -0x1

    const/high16 p2, 0x3f800000    # 1.0f

    .line 117
    invoke-static {p1, v5, p2}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p1

    invoke-virtual {v0, v2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method synthetic lambda$book$1$app-mahmoud-muezzin-HadithScreen(Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
    .locals 0

    .line 65
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    invoke-virtual {p0, p3, p4, p5}, Lapp/mahmoud/muezzin/HadithScreen;->show(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    return-void
.end method

.method synthetic lambda$book$2$app-mahmoud-muezzin-HadithScreen([Ljava/lang/String;[Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;)V
    .locals 9

    .line 61
    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v1, 0x0

    aget-object v2, p1, v1

    const/4 v3, 0x1

    aget-object v3, p1, v3

    const/4 v4, 0x2

    aget-object v4, p1, v4

    invoke-static {v0, v2, v3, v4}, Lapp/mahmoud/muezzin/Data;->book(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lapp/mahmoud/muezzin/Data$Book;

    move-result-object v5

    .line 62
    aput-object v5, p2, v1

    .line 63
    new-instance v6, Ljava/util/ArrayList;

    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 64
    :goto_0
    iget-object v0, v5, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v0

    if-ge v1, v0, :cond_0

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    invoke-virtual {v6, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 65
    :cond_0
    iget-object v7, p0, Lapp/mahmoud/muezzin/HadithScreen;->h:Landroid/os/Handler;

    new-instance v8, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda5;

    move-object v0, v8

    move-object v1, p0

    move-object v2, p3

    move-object v3, p4

    move-object v4, p5

    invoke-direct/range {v0 .. v6}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/HadithScreen;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    invoke-virtual {v7, v8}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method synthetic lambda$book$3$app-mahmoud-muezzin-HadithScreen(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
    .locals 0

    .line 77
    invoke-virtual {p0, p1, p2, p3}, Lapp/mahmoud/muezzin/HadithScreen;->show(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    return-void
.end method

.method synthetic lambda$book$4$app-mahmoud-muezzin-HadithScreen(Lapp/mahmoud/muezzin/Data$Book;Ljava/lang/String;Landroid/widget/ListView;)V
    .locals 4

    .line 72
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    const/4 v1, 0x0

    .line 73
    :goto_0
    iget-object v2, p1, Lapp/mahmoud/muezzin/Data$Book;->stripped:Ljava/util/List;

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v2

    if-ge v1, v2, :cond_3

    .line 74
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_0

    iget-object v2, p1, Lapp/mahmoud/muezzin/Data$Book;->stripped:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    invoke-virtual {v2, p2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v2

    if-eqz v2, :cond_1

    :cond_0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 75
    :cond_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v2

    const/16 v3, 0x190

    if-lt v2, v3, :cond_2

    goto :goto_1

    :cond_2
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 77
    :cond_3
    :goto_1
    iget-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;

    invoke-direct {v1, p0, p3, p1, v0}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/HadithScreen;Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    invoke-virtual {p2, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method synthetic lambda$book$5$app-mahmoud-muezzin-HadithScreen([Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/EditText;Landroid/widget/ListView;Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z
    .locals 0

    .line 0
    const/4 p4, 0x0

    .line 68
    aget-object p5, p1, p4

    const/4 p6, 0x1

    if-nez p5, :cond_0

    return p6

    .line 69
    :cond_0
    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p2

    invoke-static {p2}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 70
    aget-object p1, p1, p4

    .line 71
    new-instance p4, Ljava/lang/Thread;

    new-instance p5, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;

    invoke-direct {p5, p0, p1, p2, p3}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/HadithScreen;Lapp/mahmoud/muezzin/Data$Book;Ljava/lang/String;Landroid/widget/ListView;)V

    invoke-direct {p4, p5}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 78
    invoke-virtual {p4}, Ljava/lang/Thread;->start()V

    return p6
.end method

.method synthetic lambda$list$0$app-mahmoud-muezzin-HadithScreen([Ljava/lang/String;Landroid/view/View;)V
    .locals 0

    .line 33
    iget-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/HadithScreen;->book([Ljava/lang/String;)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p2, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$show$6$app-mahmoud-muezzin-HadithScreen(Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 99
    iget-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p2, p5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    invoke-virtual {p0, p1, p2}, Lapp/mahmoud/muezzin/HadithScreen;->detail(Lapp/mahmoud/muezzin/Data$Book;I)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p3, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method list()Landroid/view/View;
    .locals 13

    .line 27
    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 28
    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0623\u062d\u0627\u062f\u064a\u062b \u0627\u0644\u0646\u0628\u0648\u064a\u0629"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 29
    sget-object v1, Lapp/mahmoud/muezzin/HadithScreen;->BOOKS:[[Ljava/lang/String;

    array-length v2, v1

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    const v5, -0x91898e

    if-ge v4, v2, :cond_0

    aget-object v6, v1, v4

    .line 30
    iget-object v7, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 31
    iget-object v8, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v9, 0x1

    aget-object v9, v6, v9

    const v10, -0xf0a5b6

    sget-object v11, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/high16 v12, 0x41d00000    # 26.0f

    invoke-static {v8, v9, v12, v10, v11}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v8

    invoke-virtual {v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 32
    iget-object v8, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v9, 0x2

    aget-object v9, v6, v9

    const/high16 v10, 0x41500000    # 13.0f

    invoke-static {v8, v9, v10, v5, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v7, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 33
    new-instance v5, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda2;

    invoke-direct {v5, p0, v6}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/HadithScreen;[Ljava/lang/String;)V

    invoke-virtual {v7, v5}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 34
    invoke-virtual {v0, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    .line 36
    :cond_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0646\u0635\u0648\u0635 \u0645\u062d\u0641\u0648\u0638\u0629 \u062f\u0627\u062e\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0648\u062a\u0639\u0645\u0644 \u0628\u062f\u0648\u0646 \u0625\u0646\u062a\u0631\u0646\u062a. \u0627\u0628\u062d\u062b \u0641\u064a \u0623\u064a \u0643\u062a\u0627\u0628 \u0628\u0643\u0644\u0645\u0629 \u0645\u0646 \u0627\u0644\u062d\u062f\u064a\u062b."

    const/high16 v4, 0x41400000    # 12.0f

    invoke-static {v1, v2, v4, v5, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    const/16 v2, 0x10

    .line 37
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0x8

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {v1, v4, v5, v2, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 38
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method show(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/widget/ListView;",
            "Lapp/mahmoud/muezzin/Data$Book;",
            "Ljava/util/ArrayList<",
            "Ljava/lang/Integer;",
            ">;)V"
        }
    .end annotation

    .line 85
    new-instance v0, Lapp/mahmoud/muezzin/HadithScreen$1;

    invoke-direct {v0, p0, p3, p2}, Lapp/mahmoud/muezzin/HadithScreen$1;-><init>(Lapp/mahmoud/muezzin/HadithScreen;Ljava/util/ArrayList;Lapp/mahmoud/muezzin/Data$Book;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 99
    new-instance v0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;

    invoke-direct {v0, p0, p2, p3}, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/HadithScreen;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    invoke-virtual {p1, v0}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    return-void
.end method
