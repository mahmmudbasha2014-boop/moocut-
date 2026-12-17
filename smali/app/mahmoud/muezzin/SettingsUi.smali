.class public Lapp/mahmoud/muezzin/SettingsUi;
.super Ljava/lang/Object;
.source "SettingsUi.java"


# static fields
.field static final MODES:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    const-string v0, "\u062a\u0646\u0628\u064a\u0647 \u0641\u0642\u0637"

    const-string v1, "\u0635\u0627\u0645\u062a"

    const-string v2, "\u0623\u0630\u0627\u0646"

    .line 21
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/SettingsUi;->MODES:[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 5

    .line 324
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getContext()Landroid/content/Context;

    move-result-object v0

    check-cast v0, Lapp/mahmoud/muezzin/MainActivity;

    .line 325
    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const/16 v2, 0xb

    .line 326
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v4, 0x0

    invoke-virtual {v1, v4, v3, v4, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    if-nez p3, :cond_0

    const-string v2, "\u203a"

    goto :goto_0

    .line 327
    :cond_0
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_1

    const-string v2, "\u2713"

    goto :goto_0

    :cond_1
    const-string v2, "\u2717"

    .line 328
    :goto_0
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, ") "

    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/high16 p2, 0x41500000    # 13.0f

    const v3, -0xe0dbdf

    invoke-static {v0, p1, p2, v3, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    if-nez p3, :cond_2

    const p2, -0x91898e

    goto :goto_1

    .line 329
    :cond_2
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    if-eqz p2, :cond_3

    const p2, -0xe494b1

    goto :goto_1

    :cond_3
    const p2, -0x4cd9e2

    :goto_1
    const/high16 p3, 0x41700000    # 15.0f

    const/4 v3, 0x1

    invoke-static {v0, v2, p3, p2, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p2

    const/4 p3, -0x2

    const/high16 v2, 0x3f800000    # 1.0f

    .line 330
    invoke-static {v4, p3, v2}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p3

    invoke-virtual {v1, p1, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 331
    invoke-virtual {v1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 332
    new-instance p1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda30;

    invoke-direct {p1, p4, p5, v1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda30;-><init>(Ljava/lang/Runnable;Ljava/lang/Runnable;Landroid/widget/LinearLayout;)V

    invoke-virtual {v1, p1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 333
    new-instance p1, Landroid/view/View;

    invoke-direct {p1, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const p2, -0x12192a

    .line 334
    invoke-virtual {p1, p2}, Landroid/view/View;->setBackgroundColor(I)V

    .line 335
    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 336
    new-instance p2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 p3, -0x1

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p4

    invoke-direct {p2, p3, p4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p0, p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method static adjText(I)Ljava/lang/String;
    .locals 2

    if-nez p0, :cond_0

    const-string p0, "\u0660 \u062f\u0642\u064a\u0642\u0629"

    goto :goto_1

    :cond_0
    if-lez p0, :cond_1

    const-string v0, "+"

    goto :goto_0

    :cond_1
    const-string v0, "\u2212"

    .line 339
    :goto_0
    invoke-static {p0}, Ljava/lang/Math;->abs(I)I

    move-result p0

    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p0, " \u062f"

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_1
    return-object p0
.end method

.method static build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;
    .locals 22

    move-object/from16 v6, p0

    .line 53
    new-instance v7, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v7, v6}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 54
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v8

    const-string v0, "\u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0648\u0627\u0644\u0623\u0630\u0627\u0646"

    const-string v1, "\u0627\u0644\u0645\u0648\u0627\u0642\u064a\u062a \u00b7 \u0627\u0644\u062d\u0645\u0627\u064a\u0629 \u00b7 \u0627\u0644\u0623\u0635\u0648\u0627\u062a"

    .line 55
    invoke-static {v6, v0, v1}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 56
    new-instance v0, Landroid/widget/ScrollView;

    invoke-direct {v0, v6}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 57
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v9

    const/4 v1, 0x6

    .line 58
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/16 v2, 0x18

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v10, 0x0

    invoke-virtual {v9, v10, v1, v10, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 59
    invoke-virtual {v0, v9}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    const/4 v11, -0x1

    const/high16 v12, 0x3f800000    # 1.0f

    .line 60
    invoke-static {v11, v10, v12}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v8, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 63
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 64
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const-string v2, "\u062d\u0627\u0644\u0629 \u0627\u0644\u062a\u0646\u0628\u064a\u0647\u0627\u062a"

    const/high16 v3, 0x41700000    # 15.0f

    const v13, -0xe0dbdf

    const/4 v14, 0x1

    .line 65
    invoke-static {v6, v2, v3, v13, v14}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    const/4 v15, -0x2

    invoke-static {v10, v15, v12}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v1, v2, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v2, ""

    const v5, -0xf0a5b6

    const/high16 v4, 0x41300000    # 11.0f

    .line 66
    invoke-static {v6, v2, v5, v11, v4}, Lapp/mahmoud/muezzin/Ui;->pill(Landroid/content/Context;Ljava/lang/String;IIF)Landroid/widget/TextView;

    move-result-object v12

    .line 67
    invoke-virtual {v1, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 68
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 v1, 0x41400000    # 12.0f

    .line 69
    invoke-static {v6, v2, v1, v13, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    const/16 v1, 0x8

    .line 70
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v2, v10, v5, v10, v10}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 71
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 72
    new-instance v5, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;

    invoke-direct {v5, v6, v7, v12, v2}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/widget/TextView;)V

    .line 98
    invoke-interface {v5}, Ljava/lang/Runnable;->run()V

    const-string v2, "\ud83d\udd04 \u0625\u0639\u0627\u062f\u0629 \u0627\u0644\u062c\u062f\u0648\u0644\u0629 \u0648\u062a\u062d\u062f\u064a\u062b \u0627\u0644\u062d\u0627\u0644\u0629"

    const v12, -0xc1223

    .line 99
    invoke-static {v6, v2, v12, v13}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 100
    new-instance v12, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda20;

    invoke-direct {v12, v6, v5}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda20;-><init>(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    invoke-virtual {v2, v12}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 101
    new-instance v12, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v12, v11, v15}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v4, 0xa

    invoke-static {v12, v10, v4, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    invoke-virtual {v0, v2, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v2, "\ud83d\udd0d \u062a\u0634\u062e\u064a\u0635 \u0643\u0627\u0645\u0644 \u2014 \u0643\u0644 \u062a\u0635\u0631\u064a\u062d \u0648\u062d\u0627\u0644\u062a\u0647"

    const v12, -0x365dd9

    .line 102
    invoke-static {v6, v2, v12, v11}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 103
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda21;

    invoke-direct {v4, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda21;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 104
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v4, v11, v15}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v4, v10, v1, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v0, v2, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 105
    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 108
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 109
    invoke-virtual {v7}, Lapp/mahmoud/muezzin/Store;->city()Ljava/lang/String;

    move-result-object v2

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v1, "\ud83d\udccd \u0627\u0644\u0645\u062f\u064a\u0646\u0629: "

    invoke-direct {v4, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v6, v1, v3, v13, v14}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 110
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda22;

    invoke-direct {v2, v6, v1, v7, v5}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda22;-><init>(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 111
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v1, "\u0637\u0631\u064a\u0642\u0629 \u0627\u0644\u062d\u0633\u0627\u0628: \u0627\u0644\u0647\u064a\u0626\u0629 \u0627\u0644\u0645\u0635\u0631\u064a\u0629 \u0627\u0644\u0639\u0627\u0645\u0629 \u0644\u0644\u0645\u0633\u0627\u062d\u0629 \u00b7 \u0628\u062f\u0648\u0646 \u0625\u0646\u062a\u0631\u0646\u062a"

    const v4, -0x91898e

    const/high16 v3, 0x41300000    # 11.0f

    .line 112
    invoke-static {v6, v1, v3, v4, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 113
    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 116
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "\ud83c\udf99 \u0645\u0643\u062a\u0628\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0648\u0627\u062e\u062a\u064a\u0627\u0631 \u0627\u0644\u0645\u0624\u0630\u0646 \u0644\u0643\u0644 \u0635\u0644\u0627\u0629"

    .line 117
    invoke-static {v6, v1, v12, v11}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v1

    .line 118
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda23;

    invoke-direct {v2, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda23;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 119
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 120
    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v0, "\u0644\u0643\u0644 \u0635\u0644\u0627\u0629"

    .line 123
    invoke-static {v6, v0}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move v2, v10

    :goto_0
    const/4 v0, 0x5

    if-ge v2, v0, :cond_2

    .line 126
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 127
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v12

    .line 128
    sget-object v16, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v1, v16, v2

    const/high16 v3, 0x41800000    # 16.0f

    invoke-static {v6, v1, v3, v13, v14}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    const/high16 v3, 0x3f800000    # 1.0f

    invoke-static {v10, v15, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v12, v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 129
    sget-object v1, Lapp/mahmoud/muezzin/SettingsUi;->MODES:[Ljava/lang/String;

    invoke-virtual {v7, v2}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v3

    aget-object v1, v1, v3

    invoke-virtual {v7, v2}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v3

    if-nez v3, :cond_0

    const v3, -0xf0a5b6

    :goto_1
    const/high16 v4, 0x41400000    # 12.0f

    goto :goto_2

    :cond_0
    invoke-virtual {v7, v2}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v3

    if-ne v3, v14, :cond_1

    const v3, -0x365dd9

    goto :goto_1

    :cond_1
    const v3, -0x91898e

    goto :goto_1

    :goto_2
    invoke-static {v6, v1, v3, v11, v4}, Lapp/mahmoud/muezzin/Ui;->pill(Landroid/content/Context;Ljava/lang/String;IIF)Landroid/widget/TextView;

    move-result-object v3

    .line 130
    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;

    move-object v11, v0

    move-object v0, v1

    move v15, v4

    const/16 v17, 0x4

    const/16 v19, 0x8

    move-object v4, v1

    move-object v1, v7

    move/from16 v20, v2

    move-object/from16 v21, v3

    const/high16 v16, 0x41300000    # 11.0f

    move-object v15, v4

    move/from16 v13, v16

    const v14, -0x91898e

    move-object/from16 v4, p0

    move-object/from16 v18, v5

    invoke-direct/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;-><init>(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    move-object/from16 v0, v21

    invoke-virtual {v0, v15}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 131
    invoke-virtual {v12, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 132
    invoke-virtual {v11, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move/from16 v0, v20

    .line 133
    invoke-virtual {v7, v0}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lapp/mahmoud/muezzin/AdhanLib;->name(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u0627\u0644\u0645\u0624\u0630\u0646: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v6, v1, v13, v14, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 134
    invoke-static/range {v17 .. v17}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {v1, v10, v2, v10, v10}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 135
    invoke-virtual {v11, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 136
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 137
    invoke-static/range {v19 .. v19}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {v1, v10, v2, v10, v10}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 138
    invoke-virtual {v7, v0}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result v2

    invoke-static {v2}, Lapp/mahmoud/muezzin/SettingsUi;->adjText(I)Ljava/lang/String;

    move-result-object v2

    const/high16 v3, 0x41600000    # 14.0f

    const v4, -0xe0dbdf

    const/4 v5, 0x1

    invoke-static {v6, v2, v3, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    const/16 v3, 0x11

    .line 139
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setGravity(I)V

    const-string v3, "\u2212"

    const v5, -0xc1223

    .line 140
    invoke-static {v6, v3, v5, v4}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    const-string v12, "+"

    invoke-static {v6, v12, v5, v4}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v12

    .line 141
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda25;

    invoke-direct {v4, v7, v0, v2, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda25;-><init>(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 142
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda26;

    invoke-direct {v4, v7, v0, v2, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda26;-><init>(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v12, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-string v4, "\u0636\u0628\u0637 \u0627\u0644\u062f\u0642\u0627\u0626\u0642"

    const/high16 v5, 0x41400000    # 12.0f

    .line 143
    invoke-static {v6, v4, v5, v14, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    const/high16 v5, 0x40000000    # 2.0f

    const/4 v15, -0x2

    invoke-static {v10, v15, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v1, v4, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/high16 v4, 0x3f800000    # 1.0f

    .line 144
    invoke-static {v10, v15, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v1, v3, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 145
    invoke-static {v10, v15, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 146
    invoke-static {v10, v15, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v1, v12, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 147
    invoke-virtual {v11, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 148
    invoke-virtual {v9, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v2, v0, 0x1

    move v4, v14

    move-object/from16 v5, v18

    const/high16 v3, 0x41300000    # 11.0f

    const/4 v11, -0x1

    const v12, -0x365dd9

    const v13, -0xe0dbdf

    const/4 v14, 0x1

    const/4 v15, -0x2

    goto/16 :goto_0

    :cond_2
    move v14, v4

    move-object/from16 v18, v5

    const/16 v17, 0x4

    const/16 v19, 0x8

    const-string v0, "\u062a\u0646\u0628\u064a\u0647\u0627\u062a"

    .line 152
    invoke-static {v6, v0}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 153
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 154
    invoke-virtual {v7}, Lapp/mahmoud/muezzin/Store;->pre()I

    move-result v1

    invoke-static {v1}, Lapp/mahmoud/muezzin/SettingsUi;->preText(I)Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u062a\u0646\u0628\u064a\u0647 \u0642\u0628\u0644 \u0627\u0644\u0623\u0630\u0627\u0646: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/4 v2, -0x1

    const v3, -0x365dd9

    invoke-static {v6, v1, v3, v2}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v1

    .line 155
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda27;

    invoke-direct {v2, v7, v1, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda27;-><init>(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 156
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 157
    invoke-virtual {v7}, Lapp/mahmoud/muezzin/Store;->hijriAdj()I

    move-result v1

    invoke-static {v1}, Lapp/mahmoud/muezzin/SettingsUi;->hjText(I)Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u062a\u0627\u0631\u064a\u062e \u0627\u0644\u0647\u062c\u0631\u064a: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const v2, -0xe0dbdf

    const v3, -0xc1223

    invoke-static {v6, v1, v3, v2}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v1

    .line 158
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda28;

    invoke-direct {v2, v7, v1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda28;-><init>(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 159
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x1

    const/4 v4, -0x2

    invoke-direct {v2, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    move/from16 v5, v19

    invoke-static {v2, v10, v5, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v1, "\ud83d\udd0a \u062a\u062c\u0631\u0628\u0629 \u0635\u0648\u062a \u0627\u0644\u0623\u0630\u0627\u0646"

    const v11, -0xf0a5b6

    .line 160
    invoke-static {v6, v1, v11, v3}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v1

    .line 161
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;

    invoke-direct {v2, v6, v7}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 162
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v2, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v2, v10, v5, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 163
    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v0, "\u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 (\u0645\u0647\u0645\u0629 \u0639\u0644\u0649 \u0634\u0627\u0648\u0645\u064a)"

    .line 166
    invoke-static {v6, v0}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 167
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v12

    const-string v0, "\u0646\u0641\u0651\u0630 \u0627\u0644\u062e\u0637\u0648\u0627\u062a \u062f\u064a \u0645\u0631\u0629 \u0648\u0627\u062d\u062f\u0629\u060c \u0648\u0628\u0639\u062f \u0623\u064a \u062a\u062d\u062f\u064a\u062b \u0644\u0644\u0646\u0638\u0627\u0645 \u0631\u0627\u062c\u0639\u0647\u0627."

    const/high16 v1, 0x41400000    # 12.0f

    .line 168
    invoke-static {v6, v0, v1, v14, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v12, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 169
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 170
    invoke-virtual {v12, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v0, 0x1

    new-array v13, v0, [Ljava/lang/Runnable;

    .line 172
    new-instance v14, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda17;

    move-object v0, v14

    move-object/from16 v2, p0

    move-object v3, v13

    move-object v4, v7

    move-object/from16 v5, v18

    invoke-direct/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda17;-><init>(Landroid/widget/LinearLayout;Lapp/mahmoud/muezzin/MainActivity;[Ljava/lang/Runnable;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    aput-object v14, v13, v10

    aget-object v0, v13, v10

    .line 283
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 284
    invoke-virtual {v9, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v0, "\u0622\u062e\u0631 \u0627\u0644\u0623\u062d\u062f\u0627\u062b"

    .line 287
    invoke-static {v6, v0}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 288
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 289
    invoke-virtual {v7}, Lapp/mahmoud/muezzin/Store;->logText()Ljava/lang/String;

    move-result-object v1

    const v2, -0xe0dbdf

    const/high16 v3, 0x41300000    # 11.0f

    invoke-static {v6, v1, v3, v2, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 290
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 291
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v3

    const-string v4, "\u0645\u0633\u062d \u0627\u0644\u0633\u062c\u0644"

    const v5, -0xc1223

    .line 292
    invoke-static {v6, v4, v5, v2}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 293
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda18;

    invoke-direct {v4, v7, v1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda18;-><init>(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;)V

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-string v4, "\u062a\u062d\u062f\u064a\u062b"

    const/4 v5, -0x1

    .line 294
    invoke-static {v6, v4, v11, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v4

    .line 295
    new-instance v5, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda19;

    move-object/from16 v6, v18

    invoke-direct {v5, v1, v7, v6}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda19;-><init>(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/high16 v1, 0x3f800000    # 1.0f

    const/4 v5, -0x2

    .line 296
    invoke-static {v10, v5, v1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    move/from16 v7, v17

    const/16 v11, 0xa

    invoke-static {v6, v10, v11, v7, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v3, v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 297
    invoke-static {v10, v5, v1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-static {v1, v7, v11, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v3, v4, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 298
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 299
    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v8
.end method

.method static hjText(I)Ljava/lang/String;
    .locals 2

    if-nez p0, :cond_0

    const-string p0, "\u0628\u062f\u0648\u0646"

    goto :goto_1

    :cond_0
    if-lez p0, :cond_1

    const-string v0, "+"

    goto :goto_0

    :cond_1
    const-string v0, "\u2212"

    .line 341
    :goto_0
    invoke-static {p0}, Ljava/lang/Math;->abs(I)I

    move-result p0

    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p0, " \u064a\u0648\u0645"

    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_1
    return-object p0
.end method

.method static synthetic lambda$addStep$32(Ljava/lang/Runnable;Ljava/lang/Runnable;Landroid/widget/LinearLayout;Landroid/view/View;)V
    .locals 2

    .line 332
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    if-eqz p1, :cond_0

    const-wide/16 v0, 0x2bc

    invoke-virtual {p2, p1, v0, v1}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    :cond_0
    return-void
.end method

.method static synthetic lambda$build$10(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Landroid/view/View;)V
    .locals 1

    .line 142
    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result p4

    add-int/lit8 p4, p4, 0x1

    const/16 v0, 0x1e

    invoke-static {v0, p4}, Ljava/lang/Math;->min(II)I

    move-result p4

    invoke-virtual {p0, p1, p4}, Lapp/mahmoud/muezzin/Store;->setAdj(II)V

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result p0

    invoke-static {p0}, Lapp/mahmoud/muezzin/SettingsUi;->adjText(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static {p3}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    return-void
.end method

.method static synthetic lambda$build$11(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Landroid/view/View;)V
    .locals 5

    const/16 p3, 0xf

    const/16 v0, 0x14

    const/4 v1, 0x0

    const/4 v2, 0x5

    const/16 v3, 0xa

    .line 155
    filled-new-array {v1, v2, v3, p3, v0}, [I

    move-result-object p3

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/Store;->pre()I

    move-result v0

    move v3, v2

    :goto_0
    if-ge v1, v2, :cond_1

    aget v4, p3, v1

    if-ne v4, v0, :cond_0

    add-int/lit8 v3, v1, 0x1

    rem-int/2addr v3, v2

    aget v3, p3, v3

    :cond_0
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_1
    invoke-virtual {p0, v3}, Lapp/mahmoud/muezzin/Store;->setPre(I)V

    invoke-static {v3}, Lapp/mahmoud/muezzin/SettingsUi;->preText(I)Ljava/lang/String;

    move-result-object p0

    new-instance p3, Ljava/lang/StringBuilder;

    const-string v0, "\u062a\u0646\u0628\u064a\u0647 \u0642\u0628\u0644 \u0627\u0644\u0623\u0630\u0627\u0646: "

    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static {p2}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    return-void
.end method

.method static synthetic lambda$build$12(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 158
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/Store;->hijriAdj()I

    move-result p2

    add-int/lit8 p2, p2, 0x1

    const/4 v0, 0x2

    if-le p2, v0, :cond_0

    const/4 p2, -0x2

    :cond_0
    invoke-virtual {p0, p2}, Lapp/mahmoud/muezzin/Store;->setHijriAdj(I)V

    invoke-static {p2}, Lapp/mahmoud/muezzin/SettingsUi;->hjText(I)Ljava/lang/String;

    move-result-object p0

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "\u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u062a\u0627\u0631\u064a\u062e \u0627\u0644\u0647\u062c\u0631\u064a: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$build$13(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/view/View;)V
    .locals 2

    .line 161
    :try_start_0
    new-instance p2, Landroid/content/Intent;

    const-class v0, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {p2, p0, v0}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v0, "file"

    const/4 v1, 0x0

    invoke-virtual {p1, v1}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, v0, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method static synthetic lambda$build$14(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 3

    .line 177
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.APP_NOTIFICATION_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v1, "android.provider.extra.APP_PACKAGE"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method static synthetic lambda$build$15(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 5

    const-string v0, "package:"

    .line 179
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1f

    if-lt v1, v2, :cond_0

    .line 180
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v3

    invoke-direct {v1, v2, v3}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 181
    :catch_0
    new-instance v1, Landroid/content/Intent;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    const-string v2, "android.settings.APPLICATION_DETAILS_SETTINGS"

    invoke-direct {v1, v2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V

    goto :goto_0

    :cond_0
    const-string v0, "\u0645\u062f\u0639\u0648\u0645 \u062a\u0644\u0642\u0627\u0626\u064a\u0627\u064b \u0639\u0644\u0649 \u0646\u0633\u062e\u062a\u0643"

    const/4 v1, 0x0

    .line 182
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method static synthetic lambda$build$16(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 5

    const-string v0, "package:"

    .line 185
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v1, v2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 186
    :catch_0
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V

    :goto_0
    return-void
.end method

.method static synthetic lambda$build$17(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 4

    const-string v0, "com.miui.securitycenter"

    .line 190
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    const-string v2, "com.miui.permcenter.autostart.AutoStartManagementActivity"

    .line 191
    invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 192
    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 195
    :catch_0
    :try_start_1
    new-instance v1, Landroid/content/Intent;

    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    const-string v2, "com.miui.appmanager.ApplicationsDetailsActivity"

    .line 196
    invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v0, "package_name"

    .line 197
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 198
    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_0

    .line 200
    :catch_1
    new-instance v0, Landroid/content/Intent;

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "package:"

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v1

    const-string v2, "android.settings.APPLICATION_DETAILS_SETTINGS"

    invoke-direct {v0, v2, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V

    const-string v0, "\u0641\u0639\u0651\u0644 \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a \u0645\u0646 \u0647\u0646\u0627"

    const/4 v1, 0x1

    .line 201
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method static synthetic lambda$build$18(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 205
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string p0, "\u0642\u0641\u0644 \u0635\u0644\u0627\u0648\u062a\u064a"

    .line 206
    invoke-virtual {v0, p0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    const-string v0, "\u0627\u0641\u062a\u062d \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0627\u0644\u0623\u062e\u064a\u0631\u0629\u060c \u0627\u0636\u063a\u0637 \u0645\u0637\u0648\u0651\u0644\u0627\u064b \u0639\u0644\u0649 \u0628\u0637\u0627\u0642\u0629 \u0635\u0644\u0627\u0648\u062a\u064a \u0648\u0627\u062e\u062a\u0631 \u0627\u0644\u0642\u0641\u0644 \ud83d\udd12 (\u0623\u0648 \u0627\u0633\u062d\u0628\u0647\u0627 \u0644\u0623\u0633\u0641\u0644). \u062f\u0647 \u064a\u0645\u0646\u0639 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0646 \u0625\u063a\u0644\u0627\u0642\u0647\u0627.\n\n\u0648\u0628\u0639\u062f \u0625\u0639\u0627\u062f\u0629 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0645\u0648\u0628\u0627\u064a\u0644 \u0627\u0641\u062a\u062d \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u0631\u0629 \u0648\u0627\u062d\u062f\u0629."

    .line 207
    invoke-virtual {p0, v0}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    const-string v0, "\u062a\u0645"

    const/4 v1, 0x0

    .line 208
    invoke-virtual {p0, v0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method static synthetic lambda$build$19(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 5

    const-string v0, "package:"

    .line 211
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    const-string v2, "com.miui.powerkeeper"

    const-string v3, "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"

    .line 212
    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, "package_name"

    .line 213
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, "package_label"

    const-string v3, "\u0635\u0644\u0627\u0648\u062a\u064a"

    .line 214
    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 215
    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 217
    :catch_0
    :try_start_1
    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.APPLICATION_DETAILS_SETTINGS"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v1, v2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    const-string v0, "\u0627\u0641\u062a\u062d: \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629 \u062b\u0645 \u0627\u062e\u062a\u0631 \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    const/4 v1, 0x1

    .line 218
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method static synthetic lambda$build$2(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p2

    .line 73
    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0627\u0644\u0642\u0627\u062f\u0645: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 74
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide v3

    const-wide/16 v5, 0x0

    cmp-long v7, v3, v5

    const/4 v8, 0x0

    if-nez v7, :cond_0

    const-string v3, "\u0644\u0627 \u064a\u0648\u062c\u062f"

    goto :goto_0

    .line 75
    :cond_0
    sget-object v7, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    sget-object v9, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    aget v9, v9, v8

    aget-object v7, v7, v9

    invoke-static {v3, v4}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v7, " "

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    :goto_0
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "\n\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a: "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "notification"

    .line 76
    invoke-virtual {v0, v3}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/app/NotificationManager;

    invoke-virtual {v3}, Landroid/app/NotificationManager;->areNotificationsEnabled()Z

    move-result v3

    const-string v4, "\u0645\u0633\u0645\u0648\u062d\u0629 \u2713"

    if-eqz v3, :cond_1

    move-object v7, v4

    goto :goto_1

    :cond_1
    const-string v7, "\u0645\u063a\u0644\u0642\u0629 \u2717"

    .line 77
    :goto_1
    invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v7, "\n\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629: "

    invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 78
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v9, 0x1f

    if-lt v7, v9, :cond_3

    const-string v7, "alarm"

    invoke-virtual {v0, v7}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Landroid/app/AlarmManager;

    invoke-virtual {v7}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v7

    if-eqz v7, :cond_2

    goto :goto_2

    :cond_2
    move v7, v8

    goto :goto_3

    :cond_3
    :goto_2
    const/4 v7, 0x1

    :goto_3
    if-eqz v7, :cond_4

    goto :goto_4

    :cond_4
    const-string v4, "\u063a\u064a\u0631 \u0645\u0633\u0645\u0648\u062d\u0629 \u2717"

    .line 79
    :goto_4
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629: "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "power"

    .line 80
    invoke-virtual {v0, v4}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Landroid/os/PowerManager;

    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v9, v11}, Landroid/os/PowerManager;->isIgnoringBatteryOptimizations(Ljava/lang/String;)Z

    move-result v9

    if-eqz v9, :cond_5

    const-string v11, "\u0645\u0633\u062a\u062b\u0646\u0649 \u2713"

    goto :goto_5

    :cond_5
    const-string v11, "\u063a\u064a\u0631 \u0645\u0633\u062a\u062b\u0646\u0649 \u2717"

    .line 81
    :goto_5
    invoke-virtual {v2, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v11, "\n"

    invoke-virtual {v2, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    :try_start_0
    invoke-virtual {v0, v4}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/os/PowerManager;

    invoke-virtual {v4}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    move-result v4

    if-eqz v4, :cond_6

    const-string v4, "\u26a0 \u0648\u0636\u0639 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0637\u0627\u0642\u0629 \u0645\u0641\u0639\u0651\u0644 \u0627\u0644\u0622\u0646\u060c \u0642\u062f \u064a\u0645\u0646\u0639 \u0627\u0644\u0623\u0630\u0627\u0646 \u0627\u0644\u0643\u0627\u0645\u0644\n"

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 83
    :catch_0
    :cond_6
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Jobs;->isScheduled(Landroid/content/Context;)Z

    move-result v4

    const-string v12, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 (\u0648\u0638\u064a\u0641\u0629 \u062f\u0648\u0631\u064a\u0629): "

    .line 84
    invoke-virtual {v2, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v4, :cond_7

    const-string v12, "\u0645\u0633\u062c\u0651\u0644\u0629 \u2713"

    goto :goto_6

    :cond_7
    const-string v12, "\u063a\u064a\u0631 \u0645\u0633\u062c\u0651\u0644\u0629 \u2717"

    :goto_6
    invoke-virtual {v2, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v12, "\n\u0622\u062e\u0631 \u0625\u0639\u0627\u062f\u0629 \u062c\u062f\u0648\u0644\u0629: "

    invoke-virtual {v2, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    new-instance v12, Ljava/text/SimpleDateFormat;

    const-string v13, "d/M HH:mm:ss"

    sget-object v14, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v12, v13, v14}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 86
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lastRearmWall(Landroid/content/Context;)J

    move-result-wide v13

    cmp-long v15, v13, v5

    const-string v16, "\u2014"

    if-nez v15, :cond_8

    move-object/from16 v8, v16

    goto :goto_7

    .line 87
    :cond_8
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lastRearmWhy(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v15

    new-instance v8, Ljava/util/Date;

    invoke-direct {v8, v13, v14}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v12, v8}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v8

    new-instance v13, Ljava/lang/StringBuilder;

    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v13, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v14, " \u00b7 "

    invoke-virtual {v13, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    :goto_7
    invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v8, "\n\u0622\u062e\u0631 \u0645\u0646\u0628\u0647 \u0636\u064f\u0628\u0637: "

    invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lastSetWall(Landroid/content/Context;)J

    move-result-wide v13

    move-object v15, v11

    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Store;->lastFiredWall(Landroid/content/Context;)J

    move-result-wide v10

    cmp-long v0, v13, v5

    if-nez v0, :cond_9

    move-object/from16 v0, v16

    goto :goto_8

    .line 89
    :cond_9
    new-instance v0, Ljava/util/Date;

    invoke-direct {v0, v13, v14}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v12, v0}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    :goto_8
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\n\u0622\u062e\u0631 \u0645\u0646\u0628\u0647 \u0648\u0635\u0644: "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    cmp-long v0, v10, v5

    if-nez v0, :cond_a

    goto :goto_9

    .line 90
    :cond_a
    new-instance v0, Ljava/util/Date;

    invoke-direct {v0, v10, v11}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v12, v0}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v16

    :goto_9
    move-object/from16 v0, v16

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-object v0, v15

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    sget-object v5, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    if-eqz v5, :cond_b

    const-string v5, "\u26a0 \u062e\u0637\u0623 \u0645\u0646\u0628\u0647: "

    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    sget-object v5, Lapp/mahmoud/muezzin/Scheduler;->lastError:Ljava/lang/String;

    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_b
    const-string v0, "\u0646\u0628\u0636\u0629 \u0627\u0644\u062d\u0645\u0627\u064a\u0629: \u0643\u0644 "

    .line 92
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v0, 0x5

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u062f\u0642\u064a\u0642\u0629 (\u062a\u0639\u0648\u0651\u0636 \u0623\u064a \u0645\u0646\u0628\u0647 \u064a\u0641\u0648\u062a\u0647 \u0627\u0644\u0646\u0638\u0627\u0645)"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v0, 0x1

    xor-int/2addr v3, v0

    xor-int/lit8 v5, v7, 0x1

    add-int/2addr v3, v5

    xor-int/lit8 v5, v9, 0x1

    add-int/2addr v3, v5

    .line 93
    invoke-virtual/range {p1 .. p1}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result v5

    xor-int/2addr v5, v0

    add-int/2addr v3, v5

    xor-int/2addr v0, v4

    add-int/2addr v3, v0

    if-nez v3, :cond_c

    const-string v0, "\u0645\u062d\u0645\u064a \u2713"

    goto :goto_a

    .line 94
    :cond_c
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u0646\u0627\u0642\u0635 "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_a
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-nez v3, :cond_d

    const v0, -0xf0a5b6

    goto :goto_b

    :cond_d
    const v0, -0x365dd9

    :goto_b
    const/16 v3, 0x28

    const/4 v4, 0x0

    .line 95
    invoke-static {v0, v3, v4, v4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 96
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    move-object/from16 v1, p3

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$build$20(Lapp/mahmoud/muezzin/MainActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 231
    :try_start_0
    new-instance p1, Landroid/content/Intent;

    const-string p2, "android.settings.BATTERY_SAVER_SETTINGS"

    invoke-direct {p1, p2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method static synthetic lambda$build$21(Lapp/mahmoud/muezzin/MainActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 232
    invoke-static {p0}, Lapp/mahmoud/muezzin/SettingsUi;->openUltraList(Lapp/mahmoud/muezzin/MainActivity;)V

    return-void
.end method

.method static synthetic lambda$build$22(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 3

    .line 223
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v1, "\u0627\u0644\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0641\u0627\u0626\u0642 \u0641\u064a MIUI"

    .line 224
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "\u0641\u064a \u0648\u0636\u0639 Ultra \u0628\u064a\u0642\u0641\u0644 \u0627\u0644\u0646\u0638\u0627\u0645 \u0643\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0645\u0627 \u0639\u062f\u0627 \u0627\u0644\u0644\u064a \u0625\u0646\u062a \u062a\u062e\u062a\u0627\u0631\u0647\u0627\u060c \u0648\u062f\u0647 \u062e\u0627\u0631\u062c \u0633\u064a\u0637\u0631\u0629 \u0623\u064a \u062a\u0637\u0628\u064a\u0642.\n\n\u0627\u0644\u0623\u0636\u0645\u0646: \u0627\u0642\u0641\u0644 \u0648\u0636\u0639 Ultra \u0648\u0642\u062a \u0627\u0644\u0635\u0644\u0627\u0629\u060c \u0623\u0648 \u0627\u0633\u062a\u0639\u0645\u0644 \u0627\u0644\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0639\u0627\u062f\u064a.\n\u0627\u0644\u0623\u0636\u0645\u0646 \u0641\u064a Ultra: \u0623\u0636\u0641 \u0635\u0644\u0627\u0648\u062a\u064a \u0644\u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0627\u0644\u0645\u0633\u0645\u0648\u062d\u0629 \u062c\u0648\u0647 \u0627\u0644\u0648\u0636\u0639 \u0646\u0641\u0633\u0647\u060c \u0648\u0627\u0642\u0641\u0644 \u0627\u0644\u0648\u0636\u0639 \u0623\u0648\u0644 \u0645\u0627 \u062a\u062e\u0644\u0635.\n\n\u0645\u0644\u0627\u062d\u0638\u0629: \u0635\u0648\u062a \u0627\u0644\u0623\u0630\u0627\u0646 \u0627\u0644\u0643\u0627\u0645\u0644 \u0645\u0634 \u0645\u0636\u0645\u0648\u0646 \u0641\u064a Ultra\u060c \u0627\u0644\u0645\u0636\u0645\u0648\u0646 \u0647\u0648 \u0631\u0646\u0651\u0629 \u0645\u0646\u0628\u0647 \u0627\u0644\u0633\u0627\u0639\u0629.\n\n\u0627\u0644\u0645\u0647\u0645: \u0623\u0648\u0644 \u0645\u0627 \u062a\u062e\u0631\u062c \u0645\u0646 Ultra\u060c \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u064a\u0631\u062c\u0639 \u064a\u0638\u0628\u0637 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0644\u0648\u062d\u062f\u0647 \u0641\u064a \u0623\u0642\u0644 \u0645\u0646 \u0631\u0628\u0639 \u0633\u0627\u0639\u0629 \u2014 \u0645\u0646 \u063a\u064a\u0631 \u0645\u0627 \u062a\u0641\u062a\u062d\u0647."

    .line 225
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "\u0641\u0647\u0645\u062a"

    const/4 v2, 0x0

    .line 230
    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda31;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda31;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    const-string v2, "\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629"

    .line 231
    invoke-virtual {v0, v2, v1}, Landroid/app/AlertDialog$Builder;->setNeutralButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda32;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda32;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    const-string p0, "\u0642\u0627\u0626\u0645\u0629 Ultra"

    .line 232
    invoke-virtual {v0, p0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    .line 233
    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method static synthetic lambda$build$23(Lapp/mahmoud/muezzin/Store;Lapp/mahmoud/muezzin/MainActivity;Landroid/content/DialogInterface;I)V
    .locals 11

    const/4 p2, 0x0

    .line 238
    invoke-static {p0, p2}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object p0

    move p3, p2

    move v0, p3

    :goto_0
    const/4 v1, 0x5

    const/4 v2, 0x1

    if-ge p3, v1, :cond_0

    .line 242
    :try_start_0
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v3

    .line 243
    sget-object v4, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v4, v4, p3

    aget-wide v4, p0, v4

    invoke-virtual {v3, v4, v5}, Ljava/util/Calendar;->setTimeInMillis(J)V

    .line 244
    new-instance v4, Landroid/content/Intent;

    const-string v5, "android.intent.action.SET_ALARM"

    invoke-direct {v4, v5}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v5, "android.intent.extra.alarm.HOUR"

    const/16 v6, 0xb

    .line 245
    invoke-virtual {v3, v6}, Ljava/util/Calendar;->get(I)I

    move-result v6

    invoke-virtual {v4, v5, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v4

    const-string v5, "android.intent.extra.alarm.MINUTES"

    const/16 v6, 0xc

    .line 246
    invoke-virtual {v3, v6}, Ljava/util/Calendar;->get(I)I

    move-result v3

    invoke-virtual {v4, v5, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v3

    const-string v4, "android.intent.extra.alarm.MESSAGE"

    sget-object v5, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v5, v5, p3

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    const-string v7, "\u0623\u0630\u0627\u0646 "

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    .line 247
    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v3

    const-string v4, "android.intent.extra.alarm.DAYS"

    new-instance v5, Ljava/util/ArrayList;

    const/4 v6, 0x7

    new-array v7, v6, [Ljava/lang/Integer;

    .line 248
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v8

    aput-object v8, v7, p2

    const/4 v8, 0x2

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    aput-object v9, v7, v2

    const/4 v9, 0x3

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    aput-object v10, v7, v8

    const/4 v8, 0x4

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    aput-object v10, v7, v9

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    aput-object v9, v7, v8

    const/4 v8, 0x6

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    aput-object v9, v7, v1

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    aput-object v1, v7, v8

    invoke-static {v7}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v1

    invoke-direct {v5, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/io/Serializable;)Landroid/content/Intent;

    move-result-object v1

    const-string v3, "android.intent.extra.alarm.SKIP_UI"

    .line 249
    invoke-virtual {v1, v3, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    move-result-object v1

    const/high16 v2, 0x10000000

    .line 250
    invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    move-result-object v1

    .line 251
    invoke-virtual {p1, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    add-int/lit8 v0, v0, 0x1

    goto :goto_1

    :catch_0
    move-exception v1

    .line 253
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u0641\u0634\u0644 \u0636\u0628\u0637 \u0645\u0646\u0628\u0647 \u0627\u0644\u0633\u0627\u0639\u0629: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {p1, v1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_1
    add-int/lit8 p3, p3, 0x1

    goto/16 :goto_0

    :cond_0
    if-ne v0, v1, :cond_1

    const-string p0, "\u062a\u0645 \u0636\u0628\u0637 \u0665 \u0645\u0646\u0628\u0647\u0627\u062a \u0641\u064a \u0627\u0644\u0633\u0627\u0639\u0629"

    goto :goto_2

    .line 255
    :cond_1
    new-instance p0, Ljava/lang/StringBuilder;

    const-string p2, "\u062a\u0645 \u0636\u0628\u0637 "

    invoke-direct {p0, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p2, " \u0641\u0642\u0637\u060c \u0631\u0627\u062c\u0639 \u062a\u0637\u0628\u064a\u0642 \u0627\u0644\u0633\u0627\u0639\u0629"

    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_2
    invoke-static {p1, p0, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method static synthetic lambda$build$24(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;)V
    .locals 2

    .line 234
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v1, "\u0645\u0646\u0628\u0647 \u0627\u062d\u062a\u064a\u0627\u0637\u064a"

    .line 235
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "\u0647\u0646\u0636\u0628\u0637 \u0665 \u0645\u0646\u0628\u0647\u0627\u062a \u064a\u0648\u0645\u064a\u0629 \u0641\u064a \u062a\u0637\u0628\u064a\u0642 \u0627\u0644\u0633\u0627\u0639\u0629 \u0628\u0645\u0648\u0627\u0639\u064a\u062f \u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u062d\u0627\u0644\u064a\u0629. \u062f\u064a \u0634\u0628\u0643\u0629 \u0623\u0645\u0627\u0646 \u062a\u0639\u0645\u0644 \u062d\u062a\u0649 \u0641\u064a \u0627\u0644\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0641\u0627\u0626\u0642. \u0645\u0648\u0627\u0639\u064a\u062f \u0627\u0644\u0635\u0644\u0627\u0629 \u0628\u062a\u062a\u063a\u064a\u0631 \u0634\u0648\u064a\u0629 \u0645\u0639 \u0627\u0644\u0648\u0642\u062a\u060c \u0641\u062c\u062f\u0651\u062f\u0647\u0627 \u0643\u0644 \u0623\u0633\u0628\u0648\u0639\u064a\u0646 \u062a\u0642\u0631\u064a\u0628\u0627\u064b. \u0648\u0644\u0648 \u0633\u0645\u0639\u062a \u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0646 \u0627\u0644\u0627\u062a\u0646\u064a\u0646 \u0627\u0642\u0641\u0644 \u0645\u0646\u0628\u0647 \u0627\u0644\u0633\u0627\u0639\u0629."

    .line 236
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda1;

    invoke-direct {v1, p1, p0}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/Store;Lapp/mahmoud/muezzin/MainActivity;)V

    const-string p0, "\u0627\u0636\u0628\u0637"

    .line 237
    invoke-virtual {v0, p0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    const-string p1, "\u0625\u0644\u063a\u0627\u0621"

    const/4 v0, 0x0

    .line 257
    invoke-virtual {p0, p1, v0}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method static synthetic lambda$build$25(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 259
    invoke-static {p0}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V

    .line 260
    invoke-static {p0}, Lapp/mahmoud/muezzin/Jobs;->kick(Landroid/content/Context;)V

    const-string v0, "\u0627\u062a\u0633\u062c\u0644\u062a. \u0647\u062a\u0639\u064a\u062f \u0636\u0628\u0637 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0643\u0644 \u0661\u0665 \u062f\u0642\u064a\u0642\u0629 \u0645\u0646 \u063a\u064a\u0631 \u0645\u0627 \u062a\u0641\u062a\u062d \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    const/4 v1, 0x1

    .line 261
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method static synthetic lambda$build$26(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 265
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result p4

    xor-int/lit8 p4, p4, 0x1

    invoke-virtual {p0, p4}, Lapp/mahmoud/muezzin/Store;->setKeepAlive(Z)V

    if-eqz p4, :cond_0

    const-string p0, "\u2713 "

    goto :goto_0

    :cond_0
    const-string p0, "\u25cb "

    :goto_0
    const-string p4, "10) \u0625\u0634\u0639\u0627\u0631 \u0627\u0644\u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u062f\u0627\u0626\u0645"

    invoke-virtual {p0, p4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static {p2}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V

    invoke-interface {p3}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$27(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 4

    .line 269
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const-wide/32 v2, 0xea60

    add-long/2addr v0, v2

    invoke-static {p0, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->scheduleTest(Landroid/content/Context;J)Z

    move-result p2

    if-eqz p2, :cond_0

    const-string p2, "\u0633\u064a\u0628\u062f\u0623 \u0627\u0644\u0623\u0630\u0627\u0646 \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629. \u0627\u0642\u0641\u0644 \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0627\u062e\u0631\u062c \u0645\u0646 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0644\u062a\u062c\u0631\u0628\u0629 \u0627\u0644\u0648\u0627\u0642\u0639"

    goto :goto_0

    :cond_0
    const-string p2, "\u062a\u0639\u0630\u0651\u0631 \u0636\u0628\u0637 \u0627\u0644\u0645\u0646\u0628\u0647 \u2014 \u0634\u0648\u0641 \u0627\u0644\u0633\u062c\u0644 \u062a\u062d\u062a"

    :goto_0
    const/4 v0, 0x1

    .line 270
    invoke-static {p0, p2, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 271
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$28(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 2

    const-string p3, "\u0636\u063a\u0637 \u0627\u0644\u0627\u062e\u062a\u0628\u0627\u0631 \u0627\u0644\u0645\u0628\u0627\u0634\u0631"

    .line 276
    invoke-static {p0, p3}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 277
    :try_start_0
    new-instance p3, Landroid/content/Intent;

    const-class v0, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {p3, p0, v0}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v0, "prayer"

    const/4 v1, 0x1

    invoke-virtual {p3, v0, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object p3

    const-string v0, "file"

    invoke-virtual {p1, v1}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p3, v0, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    .line 278
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    new-instance p3, Ljava/lang/StringBuilder;

    const-string v0, "\u0641\u0634\u0644 \u0628\u062f\u0621 \u0627\u0644\u062e\u062f\u0645\u0629: "

    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 279
    :goto_0
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$29(Landroid/widget/LinearLayout;Lapp/mahmoud/muezzin/MainActivity;[Ljava/lang/Runnable;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V
    .locals 14

    move-object v6, p0

    move-object v7, p1

    move-object/from16 v8, p3

    move-object/from16 v9, p4

    .line 173
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->removeAllViews()V

    const-string v0, "notification"

    .line 174
    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/NotificationManager;

    invoke-virtual {v0}, Landroid/app/NotificationManager;->areNotificationsEnabled()Z

    move-result v0

    .line 175
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1f

    const/4 v10, 0x0

    if-lt v1, v2, :cond_1

    const-string v1, "alarm"

    invoke-virtual {p1, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/AlarmManager;

    invoke-virtual {v1}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v1

    if-eqz v1, :cond_0

    goto :goto_0

    :cond_0
    move v11, v10

    goto :goto_1

    :cond_1
    :goto_0
    const/4 v1, 0x1

    move v11, v1

    :goto_1
    const-string v12, "power"

    .line 176
    invoke-virtual {p1, v12}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/os/PowerManager;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/os/PowerManager;->isIgnoringBatteryOptimizations(Ljava/lang/String;)Z

    move-result v13

    const/4 v1, 0x1

    const-string v2, "\u0627\u0644\u0633\u0645\u0627\u062d \u0628\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    .line 177
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda3;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    move-object v0, p0

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/4 v1, 0x2

    const-string v2, "\u0627\u0644\u0633\u0645\u0627\u062d \u0628\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629"

    .line 178
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda6;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/4 v1, 0x3

    const-string v2, "\u0625\u0644\u063a\u0627\u0621 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629"

    .line 184
    invoke-static {v13}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda7;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/4 v1, 0x4

    const-string v2, "\u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a (Autostart)"

    const/4 v3, 0x0

    .line 188
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda8;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda8;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/4 v1, 0x5

    const-string v2, "\u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0641\u064a \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u0645\u0647\u0627\u0645"

    .line 205
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda9;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/4 v1, 0x6

    const-string v2, "MIUI: \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629 \u2190 \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    .line 209
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda10;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 222
    :try_start_0
    invoke-virtual {p1, v12}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/PowerManager;

    invoke-virtual {v0}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    move-result v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_2

    :catch_0
    move v0, v10

    :goto_2
    const/4 v1, 0x7

    if-eqz v0, :cond_2

    const-string v2, " \u00b7 \u0645\u0641\u0639\u0651\u0644 \u0627\u0644\u0622\u0646 \u26a0"

    goto :goto_3

    :cond_2
    const-string v2, ""

    :goto_3
    const-string v3, "\u0648\u0636\u0639 \u0627\u0644\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0641\u0627\u0626\u0642 (Ultra)"

    .line 223
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    if-eqz v0, :cond_3

    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    goto :goto_4

    :cond_3
    const/4 v0, 0x0

    :goto_4
    move-object v3, v0

    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda11;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    move-object v0, p0

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/16 v1, 0x8

    const-string v2, "\u0645\u0646\u0628\u0647 \u0627\u062d\u062a\u064a\u0627\u0637\u064a \u0641\u064a \u0633\u0627\u0639\u0629 \u0627\u0644\u0647\u0627\u062a\u0641 (\u0644\u0644\u0635\u0644\u0648\u0627\u062a \u0627\u0644\u062e\u0645\u0633)"

    const/4 v3, 0x0

    .line 234
    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda12;

    invoke-direct {v4, p1, v8}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda12;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;)V

    aget-object v5, p2, v10

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    const/16 v1, 0x9

    const-string v2, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 (\u0648\u0638\u064a\u0641\u0629 \u062f\u0648\u0631\u064a\u0629 \u0643\u0644 \u0661\u0665 \u062f\u0642\u064a\u0642\u0629)"

    .line 258
    invoke-static {p1}, Lapp/mahmoud/muezzin/Jobs;->isScheduled(Landroid/content/Context;)Z

    move-result v0

    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    new-instance v4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda13;

    invoke-direct {v4, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda13;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    aget-object v5, p2, v10

    move-object v0, p0

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->addStep(Landroid/widget/LinearLayout;ILjava/lang/String;Ljava/lang/Boolean;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 263
    invoke-virtual/range {p3 .. p3}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result v0

    if-eqz v0, :cond_4

    const-string v0, "\u2713 "

    goto :goto_5

    :cond_4
    const-string v0, "\u25cb "

    :goto_5
    const-string v1, "10) \u0625\u0634\u0639\u0627\u0631 \u0627\u0644\u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u062f\u0627\u0626\u0645"

    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const/high16 v1, 0x41500000    # 13.0f

    const v2, -0xe0dbdf

    invoke-static {p1, v0, v1, v2, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    const/16 v1, 0xa

    .line 264
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v0, v10, v2, v10, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 265
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;

    invoke-direct {v2, v8, v0, p1, v9}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;-><init>(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 266
    invoke-virtual {p0, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v0, "11) \u0627\u062e\u062a\u0628\u0631 \u0627\u0644\u0645\u0646\u0628\u0647 \u0627\u0644\u0622\u0646 (\u064a\u0631\u0646\u0651 \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629)"

    const v2, -0xf0a5b6

    const/4 v3, -0x1

    .line 267
    invoke-static {p1, v0, v2, v3}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v0

    .line 268
    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda4;

    invoke-direct {v2, p1, v9}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 273
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v4, -0x2

    invoke-direct {v2, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v2, v10, v1, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {p0, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v0, "12) \u0627\u062e\u062a\u0628\u0631 \u0627\u0644\u0635\u0648\u062a \u0641\u0648\u0631\u0627\u064b (\u0628\u062f\u0648\u0646 \u0645\u0646\u0628\u0647)"

    const v1, -0x365dd9

    .line 274
    invoke-static {p1, v0, v1, v3}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v0

    .line 275
    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda5;

    invoke-direct {v1, p1, v8, v9}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 281
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v1, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v2, 0x8

    invoke-static {v1, v10, v2, v10, v10}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {p0, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method static synthetic lambda$build$3(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 100
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    const-string p1, "\u062a\u0645\u062a \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    const/4 p2, 0x0

    invoke-static {p0, p1, p2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method static synthetic lambda$build$30(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 0

    .line 293
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/Store;->clearLog()V

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/Store;->logText()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$build$31(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 295
    invoke-virtual {p1}, Lapp/mahmoud/muezzin/Store;->logText()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$4(Lapp/mahmoud/muezzin/MainActivity;Landroid/view/View;)V
    .locals 0

    .line 103
    new-instance p1, Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/DiagnoseScreen;->build()Landroid/view/View;

    move-result-object p1

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method static synthetic lambda$build$5(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V
    .locals 2

    .line 110
    invoke-virtual {p1}, Lapp/mahmoud/muezzin/Store;->city()Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\ud83d\udccd \u0627\u0644\u0645\u062f\u064a\u0646\u0629: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$6(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 110
    new-instance p4, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;

    invoke-direct {p4, p1, p2, p3}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;-><init>(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    invoke-static {p0, p4}, Lapp/mahmoud/muezzin/SettingsUi;->pickCity(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    return-void
.end method

.method static synthetic lambda$build$7(Lapp/mahmoud/muezzin/MainActivity;Landroid/view/View;)V
    .locals 0

    .line 118
    invoke-static {p0}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method static synthetic lambda$build$8(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 1

    .line 130
    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result p5

    const/4 v0, 0x1

    add-int/2addr p5, v0

    rem-int/lit8 p5, p5, 0x3

    invoke-virtual {p0, p1, p5}, Lapp/mahmoud/muezzin/Store;->setMode(II)V

    sget-object p0, Lapp/mahmoud/muezzin/SettingsUi;->MODES:[Ljava/lang/String;

    aget-object p0, p0, p5

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-nez p5, :cond_0

    const p0, -0xf0a5b6

    goto :goto_0

    :cond_0
    if-ne p5, v0, :cond_1

    const p0, -0x365dd9

    goto :goto_0

    :cond_1
    const p0, -0x91898e

    :goto_0
    const/16 p1, 0x28

    const/4 p5, 0x0

    invoke-static {p0, p1, p5, p5}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p0

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    invoke-static {p3}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    invoke-interface {p4}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$9(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Landroid/view/View;)V
    .locals 1

    .line 141
    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result p4

    add-int/lit8 p4, p4, -0x1

    const/16 v0, -0x1e

    invoke-static {v0, p4}, Ljava/lang/Math;->max(II)I

    move-result p4

    invoke-virtual {p0, p1, p4}, Lapp/mahmoud/muezzin/Store;->setAdj(II)V

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/Store;->adj(I)I

    move-result p0

    invoke-static {p0}, Lapp/mahmoud/muezzin/SettingsUi;->adjText(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static {p3}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    return-void
.end method

.method static synthetic lambda$manualCity$1(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/Runnable;Landroid/content/DialogInterface;I)V
    .locals 6

    .line 46
    :try_start_0
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p5

    invoke-virtual {p5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p5

    invoke-virtual {p5}, Ljava/lang/String;->isEmpty()Z

    move-result p5

    if-eqz p5, :cond_0

    const-string p1, "\u0645\u0648\u0642\u0639 \u0645\u062e\u0635\u0635"

    goto :goto_0

    :cond_0
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    :goto_0
    move-object v1, p1

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-virtual {p3}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v4

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/Store;->setCity(Ljava/lang/String;DD)V

    .line 47
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    invoke-interface {p4}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    :catch_0
    const-string p1, "\u0627\u0644\u0625\u062d\u062f\u0627\u062b\u064a\u0627\u062a \u063a\u064a\u0631 \u0635\u062d\u064a\u062d\u0629"

    const/4 p2, 0x0

    .line 48
    invoke-static {p0, p1, p2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    :goto_1
    return-void
.end method

.method static synthetic lambda$pickCity$0(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/content/DialogInterface;I)V
    .locals 6

    .line 28
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 29
    sget-object p2, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    array-length p2, p2

    if-ge p3, p2, :cond_0

    .line 30
    sget-object p2, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    aget-object p2, p2, p3

    const/4 v1, 0x0

    aget-object v1, p2, v1

    sget-object p2, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    aget-object p2, p2, p3

    const/4 v2, 0x1

    aget-object p2, p2, v2

    invoke-static {p2}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v2

    sget-object p2, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    aget-object p2, p2, p3

    const/4 p3, 0x2

    aget-object p2, p2, p3

    invoke-static {p2}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v4

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/Store;->setCity(Ljava/lang/String;DD)V

    .line 31
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V

    .line 32
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    goto :goto_0

    .line 33
    :cond_0
    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/SettingsUi;->manualCity(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    :goto_0
    return-void
.end method

.method static manualCity(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V
    .locals 11

    .line 38
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0x10

    .line 39
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/16 v3, 0x8

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/4 v4, 0x0

    invoke-virtual {v0, v2, v3, v1, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 40
    new-instance v7, Landroid/widget/EditText;

    invoke-direct {v7, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v1, "\u0627\u0633\u0645 \u0627\u0644\u0645\u0643\u0627\u0646"

    invoke-virtual {v7, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 41
    new-instance v8, Landroid/widget/EditText;

    invoke-direct {v8, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v1, "\u062e\u0637 \u0627\u0644\u0639\u0631\u0636 (\u0645\u062b\u0627\u0644 30.92)"

    invoke-virtual {v8, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const/16 v1, 0x3002

    invoke-virtual {v8, v1}, Landroid/widget/EditText;->setInputType(I)V

    .line 42
    new-instance v9, Landroid/widget/EditText;

    invoke-direct {v9, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v2, "\u062e\u0637 \u0627\u0644\u0637\u0648\u0644 (\u0645\u062b\u0627\u0644 30.18)"

    invoke-virtual {v9, v2}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    invoke-virtual {v9, v1}, Landroid/widget/EditText;->setInputType(I)V

    .line 43
    invoke-virtual {v0, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v0, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v0, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 44
    new-instance v1, Landroid/app/AlertDialog$Builder;

    invoke-direct {v1, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v2, "\u0645\u0648\u0642\u0639 \u064a\u062f\u0648\u064a"

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;

    move-object v5, v1

    move-object v6, p0

    move-object v10, p1

    invoke-direct/range {v5 .. v10}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;-><init>(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/Runnable;)V

    const-string p0, "\u062d\u0641\u0638"

    invoke-virtual {v0, p0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    const-string p1, "\u0625\u0644\u063a\u0627\u0621"

    const/4 v0, 0x0

    .line 49
    invoke-virtual {p0, p1, v0}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method static openUltraList(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 7

    const-string v0, "com.miui.powerkeeper.ui.UltraPowerSaveActivity"

    const-string v1, "com.miui.powerkeeper"

    .line 305
    filled-new-array {v1, v0}, [Ljava/lang/String;

    move-result-object v0

    const-string v2, "com.miui.powerkeeper.ui.PowerSaveModeActivity"

    filled-new-array {v1, v2}, [Ljava/lang/String;

    move-result-object v1

    const-string v2, "com.miui.securitycenter"

    const-string v3, "com.miui.powercenter.PowerSettings"

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    filled-new-array {v0, v1, v2}, [[Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x0

    move v2, v1

    :goto_0
    const/4 v3, 0x3

    if-ge v2, v3, :cond_0

    .line 310
    aget-object v3, v0, v2

    .line 312
    :try_start_0
    new-instance v4, Landroid/content/Intent;

    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 313
    aget-object v5, v3, v1

    const/4 v6, 0x1

    aget-object v3, v3, v6

    invoke-virtual {v4, v5, v3}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const/high16 v3, 0x10000000

    .line 314
    invoke-virtual {v4, v3}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 315
    invoke-virtual {p0, v4}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 319
    :cond_0
    :try_start_1
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.BATTERY_SAVER_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    return-void
.end method

.method static pickCity(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V
    .locals 5

    .line 24
    sget-object v0, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    array-length v0, v0

    add-int/lit8 v0, v0, 0x1

    new-array v1, v0, [Ljava/lang/String;

    const/4 v2, 0x0

    move v3, v2

    .line 25
    :goto_0
    sget-object v4, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    array-length v4, v4

    if-ge v3, v4, :cond_0

    sget-object v4, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    aget-object v4, v4, v3

    aget-object v4, v4, v2

    aput-object v4, v1, v3

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_0
    add-int/lit8 v0, v0, -0x1

    const-string v2, "\u0625\u062f\u062e\u0627\u0644 \u0625\u062d\u062f\u0627\u062b\u064a\u0627\u062a \u064a\u062f\u0648\u064a\u0627\u064b\u2026"

    .line 26
    aput-object v2, v1, v0

    .line 27
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v2, "\u0627\u062e\u062a\u0631 \u0627\u0644\u0645\u062f\u064a\u0646\u0629"

    invoke-virtual {v0, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v2, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;

    invoke-direct {v2, p0, p1}, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setItems([Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    .line 34
    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method static preText(I)Ljava/lang/String;
    .locals 1

    if-nez p0, :cond_0

    const-string p0, "\u0628\u062f\u0648\u0646"

    goto :goto_0

    .line 340
    :cond_0
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p0, " \u062f\u0642\u0627\u0626\u0642"

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_0
    return-object p0
.end method
