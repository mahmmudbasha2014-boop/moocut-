.class public Lapp/mahmoud/muezzin/AdhkarScreen;
.super Ljava/lang/Object;
.source "AdhkarScreen.java"


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 0

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    return-void
.end method


# virtual methods
.method category(Ljava/lang/String;)Landroid/view/View;
    .locals 14

    .line 81
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 82
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1, p1}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 83
    new-instance v1, Landroid/widget/ScrollView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 84
    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/4 v3, 0x6

    .line 85
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0x14

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/4 v6, 0x0

    invoke-virtual {v2, v6, v4, v6, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 86
    invoke-virtual {v1, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 87
    sget-object v4, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    const/4 v7, -0x1

    if-eqz v5, :cond_3

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lapp/mahmoud/muezzin/Data$Dhikr;

    .line 88
    iget-object v8, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;

    invoke-virtual {v8, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v8

    if-nez v8, :cond_0

    goto :goto_0

    .line 89
    :cond_0
    iget-object v8, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v8}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v8

    .line 90
    iget-object v9, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v10, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->text:Ljava/lang/String;

    const v11, -0xe0dbdf

    sget-object v12, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const/high16 v13, 0x41b00000    # 22.0f

    invoke-static {v9, v10, v13, v11, v12}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v9

    .line 91
    invoke-virtual {v8, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 92
    iget-object v9, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->desc:Ljava/lang/String;

    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_1

    .line 93
    iget-object v9, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v10, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->desc:Ljava/lang/String;

    const/high16 v11, 0x41500000    # 13.0f

    const v12, -0x91898e

    invoke-static {v9, v10, v11, v12, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v9

    .line 94
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-virtual {v9, v6, v10, v6, v6}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 95
    invoke-virtual {v8, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 97
    :cond_1
    iget-object v9, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->ref:Ljava/lang/String;

    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_2

    .line 98
    iget-object v9, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v10, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->ref:Ljava/lang/String;

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "\u0627\u0644\u0645\u0635\u062f\u0631: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    const/high16 v11, 0x41400000    # 12.0f

    const v12, -0x7585c6

    invoke-static {v9, v10, v11, v12, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v9

    const/4 v10, 0x4

    .line 99
    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-virtual {v9, v6, v10, v6, v6}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 100
    invoke-virtual {v8, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 102
    :cond_2
    iget v5, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->count:I

    filled-new-array {v5}, [I

    move-result-object v5

    .line 103
    iget-object v9, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    aget v10, v5, v6

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v10

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "\u0627\u0644\u062a\u0643\u0631\u0627\u0631: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    const v11, -0xf0a5b6

    invoke-static {v9, v10, v11, v7}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v9

    .line 104
    new-instance v10, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda0;

    invoke-direct {v10, p0, v5, v9}, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;[ILandroid/widget/TextView;)V

    invoke-virtual {v9, v10}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 110
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v10, -0x2

    invoke-direct {v5, v7, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v7, 0xa

    invoke-static {v5, v6, v7, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v8, v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 111
    invoke-virtual {v2, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto/16 :goto_0

    :cond_3
    const/high16 p1, 0x3f800000    # 1.0f

    .line 113
    invoke-static {v7, v6, p1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p1

    invoke-virtual {v0, v1, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method synthetic lambda$category$3$app-mahmoud-muezzin-AdhkarScreen([ILandroid/widget/TextView;Landroid/view/View;)V
    .locals 3

    .line 0
    const/4 p3, 0x0

    .line 105
    aget v0, p1, p3

    if-lez v0, :cond_0

    add-int/lit8 v0, v0, -0x1

    aput v0, p1, p3

    .line 106
    :cond_0
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "vibrator"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/Vibrator;

    const-wide/16 v1, 0x14

    invoke-virtual {v0, v1, v2}, Landroid/os/Vibrator;->vibrate(J)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 107
    :catch_0
    aget p1, p1, p3

    if-nez p1, :cond_1

    const-string p1, "\u062a\u0645 \u2713"

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const p1, -0x365dd9

    const/16 v0, 0x8

    invoke-static {p1, v0, p3, p3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    goto :goto_0

    .line 108
    :cond_1
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance p3, Ljava/lang/StringBuilder;

    const-string v0, "\u0627\u0644\u062a\u0643\u0631\u0627\u0631: "

    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$list$0$app-mahmoud-muezzin-AdhkarScreen(Landroid/view/View;)V
    .locals 1

    .line 30
    iget-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "\u0623\u0630\u0643\u0627\u0631 \u0627\u0644\u0635\u0628\u0627\u062d"

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/AdhkarScreen;->category(Ljava/lang/String;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$list$1$app-mahmoud-muezzin-AdhkarScreen(Landroid/view/View;)V
    .locals 1

    .line 31
    iget-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "\u0623\u0630\u0643\u0627\u0631 \u0627\u0644\u0645\u0633\u0627\u0621"

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/AdhkarScreen;->category(Ljava/lang/String;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$list$2$app-mahmoud-muezzin-AdhkarScreen(Ljava/util/List;Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 62
    iget-object p2, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-interface {p1, p4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/String;

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/AdhkarScreen;->category(Ljava/lang/String;)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p2, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method list()Landroid/view/View;
    .locals 13

    .line 22
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Data;->loadAdhkar(Landroid/content/Context;)V

    .line 23
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 24
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u0623\u0630\u0643\u0627\u0631 \u0648\u0627\u0644\u0623\u062f\u0639\u064a\u0629"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 26
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const/16 v2, 0xa

    .line 27
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v4, 0x8

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    const/4 v7, 0x4

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-virtual {v1, v3, v5, v6, v8}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 28
    iget-object v3, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v5, "\u2600\ufe0f \u0623\u0630\u0643\u0627\u0631 \u0627\u0644\u0635\u0628\u0627\u062d"

    const v6, -0xf0a5b6

    const/4 v8, -0x1

    invoke-static {v3, v5, v6, v8}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 29
    iget-object v5, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, "\ud83c\udf19 \u0623\u0630\u0643\u0627\u0631 \u0627\u0644\u0645\u0633\u0627\u0621"

    const v9, -0x365dd9

    invoke-static {v5, v6, v9, v8}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v5

    .line 30
    new-instance v6, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda1;

    invoke-direct {v6, p0}, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;)V

    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 31
    new-instance v6, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda2;

    invoke-direct {v6, p0}, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;)V

    invoke-virtual {v5, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/4 v6, 0x0

    const/4 v9, -0x2

    const/high16 v10, 0x3f800000    # 1.0f

    .line 32
    invoke-static {v6, v9, v10}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v11

    const/4 v12, 0x3

    invoke-static {v11, v6, v6, v12, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v11

    invoke-virtual {v1, v3, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 33
    invoke-static {v6, v9, v10}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-static {v3, v12, v6, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v1, v5, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 34
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 35
    new-instance v1, Landroid/widget/EditText;

    iget-object v3, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v3}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v3, "\u0627\u0628\u062d\u062b \u0641\u064a \u0627\u0644\u0623\u0630\u0643\u0627\u0631"

    .line 36
    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 37
    invoke-virtual {v1, v7}, Landroid/widget/EditText;->setTextDirection(I)V

    const/4 v3, 0x1

    .line 38
    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setSingleLine(Z)V

    const v5, -0x222223

    .line 39
    invoke-static {v8, v4, v5, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v3, 0xc

    .line 40
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {v1, v4, v5, v11, v2}, Landroid/widget/EditText;->setPadding(IIII)V

    .line 41
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v2, v8, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v2, v3, v7, v3, v7}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 42
    new-instance v2, Landroid/widget/ListView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v2, v3}, Landroid/widget/ListView;-><init>(Landroid/content/Context;)V

    .line 43
    invoke-virtual {v2, v6}, Landroid/widget/ListView;->setDividerHeight(I)V

    .line 44
    invoke-static {v8, v6, v10}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v0, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 45
    new-instance v3, Ljava/util/ArrayList;

    sget-object v4, Lapp/mahmoud/muezzin/Data;->adhkarCats:Ljava/util/List;

    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 46
    new-instance v4, Lapp/mahmoud/muezzin/AdhkarScreen$1;

    invoke-direct {v4, p0, v3}, Lapp/mahmoud/muezzin/AdhkarScreen$1;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;Ljava/util/List;)V

    .line 61
    invoke-virtual {v2, v4}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 62
    new-instance v5, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda3;

    invoke-direct {v5, p0, v3}, Lapp/mahmoud/muezzin/AdhkarScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;Ljava/util/List;)V

    invoke-virtual {v2, v5}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    .line 63
    new-instance v2, Lapp/mahmoud/muezzin/AdhkarScreen$2;

    invoke-direct {v2, p0, v3, v4}, Lapp/mahmoud/muezzin/AdhkarScreen$2;-><init>(Lapp/mahmoud/muezzin/AdhkarScreen;Ljava/util/List;Landroid/widget/BaseAdapter;)V

    invoke-virtual {v1, v2}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    return-object v0
.end method
