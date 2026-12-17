.class public Lapp/mahmoud/muezzin/ReciteScreen;
.super Ljava/lang/Object;
.source "ReciteScreen.java"


# static fields
.field static final RARE:[Ljava/lang/String;

.field static curTitle:Ljava/lang/String; = ""

.field static mp:Landroid/media/MediaPlayer;

.field static prepared:Z

.field static reciters:Lorg/json/JSONArray;


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field h:Landroid/os/Handler;


# direct methods
.method static constructor <clinit>()V
    .locals 11

    const-string v0, "\u0627\u0644\u062d\u0635\u0631\u064a"

    const-string v1, "\u0627\u0644\u0645\u0646\u0634\u0627\u0648\u064a"

    const-string v2, "\u0645\u0635\u0637\u0641\u0649 \u0625\u0633\u0645\u0627\u0639\u064a\u0644"

    const-string v3, "\u0639\u0628\u062f\u0627\u0644\u0628\u0627\u0633\u0637"

    const-string v4, "\u0627\u0644\u0628\u0646\u0627"

    const-string v5, "\u0631\u0641\u0639\u062a"

    const-string v6, "\u0627\u0644\u0637\u0628\u0644\u0627\u0648\u064a"

    const-string v7, "\u0646\u0639\u064a\u0646\u0639"

    const-string v8, "\u0627\u0644\u0634\u0639\u0634\u0627\u0639\u064a"

    const-string v9, "\u0627\u0644\u062d\u0630\u064a\u0641\u064a"

    const-string v10, "\u0627\u0644\u062d\u0635\u0631\u0649"

    .line 33
    filled-new-array/range {v0 .. v10}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->RARE:[Ljava/lang/String;

    return-void
.end method

.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 29
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    .line 36
    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    return-void
.end method

.method static synthetic lambda$build$1(Landroid/widget/EditText;Ljava/util/ArrayList;[ZLandroid/widget/BaseAdapter;)V
    .locals 14

    .line 103
    invoke-virtual {p0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 104
    invoke-virtual {p1}, Ljava/util/ArrayList;->clear()V

    const/4 v1, 0x0

    move v2, v1

    .line 105
    :goto_0
    sget-object v3, Lapp/mahmoud/muezzin/ReciteScreen;->reciters:Lorg/json/JSONArray;

    invoke-virtual {v3}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-ge v2, v3, :cond_6

    .line 106
    sget-object v3, Lapp/mahmoud/muezzin/ReciteScreen;->reciters:Lorg/json/JSONArray;

    invoke-virtual {v3, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    if-nez v3, :cond_1

    :cond_0
    move-object v4, p1

    goto :goto_2

    :cond_1
    const-string v4, "name"

    .line 108
    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 110
    aget-boolean v5, p2, v1

    const/4 v6, 0x1

    if-eqz v5, :cond_4

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    if-eqz v5, :cond_4

    sget-object v5, Lapp/mahmoud/muezzin/ReciteScreen;->RARE:[Ljava/lang/String;

    array-length v7, v5

    move v8, v1

    move v9, v8

    :goto_1
    if-ge v8, v7, :cond_3

    aget-object v10, v5, v8

    const-string v11, " "

    const-string v12, ""

    invoke-virtual {v4, v11, v12}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v10, v11, v12}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v13, v10}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v10

    if-eqz v10, :cond_2

    move v9, v6

    :cond_2
    add-int/lit8 v8, v8, 0x1

    goto :goto_1

    :cond_3
    move v6, v9

    .line 111
    :cond_4
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    if-nez v5, :cond_5

    invoke-static {v4}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v6

    :cond_5
    if-eqz v6, :cond_0

    move-object v4, p1

    .line 112
    invoke-virtual {p1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :goto_2
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 114
    :cond_6
    invoke-virtual/range {p3 .. p3}, Landroid/widget/BaseAdapter;->notifyDataSetChanged()V

    return-void
.end method

.method static synthetic lambda$build$2([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 1

    const/4 p4, 0x1

    const/4 v0, 0x0

    .line 116
    aput-boolean p4, p0, v0

    const p0, -0xf0a5b6

    const/16 p4, 0x8

    invoke-static {p0, p4, v0, v0}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/4 p0, -0x1

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setTextColor(I)V

    const p0, -0x171d30

    invoke-static {p0, p4, v0, v0}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p0

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const p0, -0xe0dbdf

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setTextColor(I)V

    invoke-interface {p3}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$build$3([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 1

    const/4 p4, 0x0

    .line 117
    aput-boolean p4, p0, p4

    const p0, -0xf0a5b6

    const/16 v0, 0x8

    invoke-static {p0, v0, p4, p4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/4 p0, -0x1

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setTextColor(I)V

    const p0, -0x171d30

    invoke-static {p0, v0, p4, p4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p0

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const p0, -0xe0dbdf

    invoke-virtual {p2, p0}, Landroid/widget/TextView;->setTextColor(I)V

    invoke-interface {p3}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static synthetic lambda$play$9(Landroid/widget/TextView;Landroid/media/MediaPlayer;)V
    .locals 1

    const/4 v0, 0x1

    .line 218
    sput-boolean v0, Lapp/mahmoud/muezzin/ReciteScreen;->prepared:Z

    invoke-virtual {p1}, Landroid/media/MediaPlayer;->start()V

    sget-object p1, Lapp/mahmoud/muezzin/ReciteScreen;->curTitle:Ljava/lang/String;

    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$surahs$7(Landroid/view/View;)V
    .locals 1

    .line 185
    sget-object p0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    if-eqz p0, :cond_1

    sget-boolean v0, Lapp/mahmoud/muezzin/ReciteScreen;->prepared:Z

    if-eqz v0, :cond_1

    invoke-virtual {p0}, Landroid/media/MediaPlayer;->isPlaying()Z

    move-result p0

    if-eqz p0, :cond_0

    sget-object p0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p0}, Landroid/media/MediaPlayer;->pause()V

    goto :goto_0

    :cond_0
    sget-object p0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p0}, Landroid/media/MediaPlayer;->start()V

    :cond_1
    :goto_0
    return-void
.end method

.method static releasePlayer()V
    .locals 1

    .line 38
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    if-eqz v0, :cond_0

    :try_start_0
    invoke-virtual {v0}, Landroid/media/MediaPlayer;->release()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    const/4 v0, 0x0

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    :cond_0
    return-void
.end method


# virtual methods
.method build()Landroid/view/View;
    .locals 15

    .line 60
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/ReciteScreen;->loadReciters()V

    .line 61
    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 62
    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u062a\u0644\u0627\u0648\u0627\u062a"

    invoke-static {v1, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 63
    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const/16 v2, 0xa

    .line 64
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v4, 0x8

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    const/4 v7, 0x2

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v1, v3, v5, v6, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/4 v3, 0x1

    new-array v5, v3, [Z

    const/4 v6, 0x0

    aput-boolean v3, v5, v6

    .line 66
    iget-object v7, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v8, "\u2b50 \u062a\u0644\u0627\u0648\u0627\u062a \u0646\u0627\u062f\u0631\u0629"

    const v9, -0xf0a5b6

    const/4 v10, -0x1

    invoke-static {v7, v8, v9, v10}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v7

    .line 67
    iget-object v8, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v9, -0x171d30

    const v11, -0xe0dbdf

    const-string v12, "\u0643\u0644 \u0627\u0644\u0642\u0631\u0651\u0627\u0621"

    invoke-static {v8, v12, v9, v11}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v8

    const/4 v9, -0x2

    const/high16 v11, 0x3f800000    # 1.0f

    .line 68
    invoke-static {v6, v9, v11}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    const/4 v13, 0x3

    invoke-static {v12, v6, v6, v13, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    invoke-virtual {v1, v7, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 69
    invoke-static {v6, v9, v11}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    invoke-static {v12, v13, v6, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    invoke-virtual {v1, v8, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 70
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 71
    new-instance v1, Landroid/widget/EditText;

    iget-object v12, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v12}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const-string v12, "\u0627\u0628\u062d\u062b \u0628\u0627\u0633\u0645 \u0627\u0644\u0642\u0627\u0631\u0626"

    .line 72
    invoke-virtual {v1, v12}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const/4 v12, 0x4

    .line 73
    invoke-virtual {v1, v12}, Landroid/widget/EditText;->setTextDirection(I)V

    .line 74
    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setSingleLine(Z)V

    const v13, -0x222223

    .line 75
    invoke-static {v10, v4, v13, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v3, 0xc

    .line 76
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v13

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v14

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {v1, v4, v13, v14, v2}, Landroid/widget/EditText;->setPadding(IIII)V

    .line 77
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v2, v10, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/4 v4, 0x6

    invoke-static {v2, v3, v4, v3, v12}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 78
    new-instance v2, Landroid/widget/ListView;

    iget-object v9, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v2, v9}, Landroid/widget/ListView;-><init>(Landroid/content/Context;)V

    .line 79
    invoke-virtual {v2, v6}, Landroid/widget/ListView;->setDividerHeight(I)V

    .line 80
    invoke-static {v10, v6, v11}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v9

    invoke-virtual {v0, v2, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 81
    iget-object v9, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v10, 0x41300000    # 11.0f

    const v11, -0x91898e

    const-string v13, "\u062a\u064f\u0634\u063a\u064e\u0651\u0644 \u0645\u0646 \u0627\u0644\u0625\u0646\u062a\u0631\u0646\u062a (mp3quran.net) \u0648\u064a\u0645\u0643\u0646 \u062a\u062d\u0645\u064a\u0644 \u0623\u064a \u0633\u0648\u0631\u0629 \u0644\u0644\u0627\u0633\u062a\u0645\u0627\u0639 \u0628\u062f\u0648\u0646 \u0625\u0646\u062a\u0631\u0646\u062a."

    invoke-static {v9, v13, v10, v11, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    .line 82
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v12}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-virtual {v6, v9, v10, v3, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 83
    invoke-virtual {v0, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 84
    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 85
    new-instance v4, Lapp/mahmoud/muezzin/ReciteScreen$1;

    invoke-direct {v4, p0, v3}, Lapp/mahmoud/muezzin/ReciteScreen$1;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/util/ArrayList;)V

    .line 101
    invoke-virtual {v2, v4}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 102
    new-instance v6, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;

    invoke-direct {v6, v1, v3, v5, v4}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;-><init>(Landroid/widget/EditText;Ljava/util/ArrayList;[ZLandroid/widget/BaseAdapter;)V

    .line 116
    new-instance v4, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;

    invoke-direct {v4, v5, v7, v8, v6}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;-><init>([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;)V

    invoke-virtual {v7, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 117
    new-instance v4, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda2;

    invoke-direct {v4, v5, v8, v7, v6}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda2;-><init>([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;)V

    invoke-virtual {v8, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 118
    new-instance v4, Lapp/mahmoud/muezzin/ReciteScreen$2;

    invoke-direct {v4, p0, v6}, Lapp/mahmoud/muezzin/ReciteScreen$2;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/lang/Runnable;)V

    invoke-virtual {v1, v4}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 123
    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda3;

    invoke-direct {v1, p0, v3}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/util/ArrayList;)V

    invoke-virtual {v2, v1}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    .line 124
    invoke-interface {v6}, Ljava/lang/Runnable;->run()V

    return-object v0
.end method

.method download(Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V
    .locals 8

    .line 226
    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v1, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v1, v1, p3

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u0628\u062f\u0623 \u0627\u0644\u062a\u062d\u0645\u064a\u0644: \u0633\u0648\u0631\u0629 "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 227
    new-instance v0, Ljava/lang/Thread;

    new-instance v7, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;

    move-object v1, v7

    move-object v2, p0

    move-object v3, p1

    move-object v4, p2

    move v5, p3

    move-object v6, p4

    invoke-direct/range {v1 .. v6}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V

    invoke-direct {v0, v7}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 243
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method synthetic lambda$build$4$app-mahmoud-muezzin-ReciteScreen(Ljava/util/ArrayList;Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 123
    invoke-virtual {p1, p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lorg/json/JSONObject;

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/ReciteScreen;->pickMoshaf(Lorg/json/JSONObject;)V

    return-void
.end method

.method synthetic lambda$download$12$app-mahmoud-muezzin-ReciteScreen(Landroid/widget/BaseAdapter;I)V
    .locals 2

    .line 238
    invoke-virtual {p1}, Landroid/widget/BaseAdapter;->notifyDataSetChanged()V

    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v0, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object p2, v0, p2

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u062a\u0645 \u062a\u062d\u0645\u064a\u0644 \u0633\u0648\u0631\u0629 "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    const/4 v0, 0x0

    invoke-static {p1, p2, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$download$13$app-mahmoud-muezzin-ReciteScreen()V
    .locals 3

    .line 241
    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0641\u0634\u0644 \u0627\u0644\u062a\u062d\u0645\u064a\u0644"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$download$14$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V
    .locals 6

    .line 228
    invoke-virtual {p0, p1, p2, p3}, Lapp/mahmoud/muezzin/ReciteScreen;->local(Lorg/json/JSONObject;Lorg/json/JSONObject;I)Ljava/io/File;

    move-result-object p1

    new-instance v0, Ljava/io/File;

    invoke-virtual {p1}, Ljava/io/File;->getPath()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, ".part"

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 230
    :try_start_0
    new-instance v1, Ljava/net/URL;

    const-string v2, "server"

    invoke-virtual {p2, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    const-string v2, "%03d.mp3"

    const/4 v3, 0x1

    new-array v3, v3, [Ljava/lang/Object;

    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    const/4 v5, 0x0

    aput-object v4, v3, v5

    invoke-static {v2, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-direct {v1, p2}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object p2

    check-cast p2, Ljava/net/HttpURLConnection;

    const/16 v1, 0x2710

    .line 231
    invoke-virtual {p2, v1}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    const/16 v1, 0x7530

    invoke-virtual {p2, v1}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 232
    invoke-virtual {p2}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object p2

    .line 233
    new-instance v1, Ljava/io/FileOutputStream;

    invoke-direct {v1, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    const/high16 v2, 0x10000

    new-array v2, v2, [B

    .line 235
    :goto_0
    invoke-virtual {p2, v2}, Ljava/io/InputStream;->read([B)I

    move-result v3

    if-lez v3, :cond_0

    invoke-virtual {v1, v2, v5, v3}, Ljava/io/FileOutputStream;->write([BII)V

    goto :goto_0

    .line 236
    :cond_0
    invoke-virtual {v1}, Ljava/io/FileOutputStream;->close()V

    invoke-virtual {p2}, Ljava/io/InputStream;->close()V

    .line 237
    invoke-virtual {v0, p1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 238
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    new-instance p2, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;

    invoke-direct {p2, p0, p4, p3}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Landroid/widget/BaseAdapter;I)V

    invoke-virtual {p1, p2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 240
    :catch_0
    invoke-virtual {v0}, Ljava/io/File;->delete()Z

    .line 241
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    new-instance p2, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda9;

    invoke-direct {p2, p0}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;)V

    invoke-virtual {p1, p2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :goto_1
    return-void
.end method

.method synthetic lambda$loadReciters$0$app-mahmoud-muezzin-ReciteScreen()V
    .locals 5

    .line 50
    :try_start_0
    new-instance v0, Ljava/net/URL;

    const-string v1, "https://www.mp3quran.net/api/v3/reciters?language=ar"

    invoke-direct {v0, v1}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object v0

    check-cast v0, Ljava/net/HttpURLConnection;

    const/16 v1, 0x1f40

    .line 51
    invoke-virtual {v0, v1}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    const/16 v1, 0x3a98

    invoke-virtual {v0, v1}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 52
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object v0

    invoke-virtual {v0}, Ljava/io/InputStream;->readAllBytes()[B

    move-result-object v0

    .line 53
    new-instance v1, Lorg/json/JSONObject;

    new-instance v2, Ljava/lang/String;

    const-string v3, "UTF-8"

    invoke-direct {v2, v0, v3}, Ljava/lang/String;-><init>([BLjava/lang/String;)V

    invoke-direct {v1, v2}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    const-string v2, "reciters"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 54
    new-instance v1, Ljava/io/FileOutputStream;

    new-instance v2, Ljava/io/File;

    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getFilesDir()Ljava/io/File;

    move-result-object v3

    const-string v4, "reciters.json"

    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-direct {v1, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    invoke-virtual {v1, v0}, Ljava/io/FileOutputStream;->write([B)V

    invoke-virtual {v1}, Ljava/io/FileOutputStream;->close()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method synthetic lambda$pickMoshaf$5$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONArray;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 134
    iget-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p2, p4}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object p2

    invoke-virtual {p0, p1, p2}, Lapp/mahmoud/muezzin/ReciteScreen;->surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p3, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$play$10$app-mahmoud-muezzin-ReciteScreen(ILjava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;Landroid/widget/TextView;Landroid/widget/SeekBar;Landroid/media/MediaPlayer;)V
    .locals 7

    .line 0
    add-int/lit8 v4, p1, 0x1

    .line 219
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    move-result p1

    if-ge v4, p1, :cond_0

    move-object v0, p0

    move-object v1, p3

    move-object v2, p4

    move-object v3, p2

    move-object v5, p5

    move-object v6, p6

    invoke-virtual/range {v0 .. v6}, Lapp/mahmoud/muezzin/ReciteScreen;->play(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;ILandroid/widget/TextView;Landroid/widget/SeekBar;)V

    :cond_0
    return-void
.end method

.method synthetic lambda$play$11$app-mahmoud-muezzin-ReciteScreen(Landroid/widget/TextView;Landroid/media/MediaPlayer;II)Z
    .locals 0

    .line 220
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string p3, "\u062a\u0639\u0630\u0631 \u0627\u0644\u062a\u0634\u063a\u064a\u0644. \u062a\u0623\u0643\u062f \u0645\u0646 \u0627\u0644\u0625\u0646\u062a\u0631\u0646\u062a"

    const/4 p4, 0x0

    invoke-static {p2, p3, p4}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p2

    invoke-virtual {p2}, Landroid/widget/Toast;->show()V

    sget-object p2, Lapp/mahmoud/muezzin/ReciteScreen;->curTitle:Ljava/lang/String;

    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/4 p1, 0x1

    return p1
.end method

.method synthetic lambda$surahs$6$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;Landroid/widget/TextView;Landroid/widget/SeekBar;Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 7

    .line 0
    move-object v0, p0

    move-object v1, p1

    move-object v2, p2

    move-object v3, p3

    move v4, p8

    move-object v5, p4

    move-object v6, p5

    .line 184
    invoke-virtual/range {v0 .. v6}, Lapp/mahmoud/muezzin/ReciteScreen;->play(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;ILandroid/widget/TextView;Landroid/widget/SeekBar;)V

    return-void
.end method

.method synthetic lambda$surahs$8$app-mahmoud-muezzin-ReciteScreen(Landroid/widget/SeekBar;[Ljava/lang/Runnable;)V
    .locals 2

    .line 193
    :try_start_0
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    if-eqz v0, :cond_0

    sget-boolean v1, Lapp/mahmoud/muezzin/ReciteScreen;->prepared:Z

    if-eqz v1, :cond_0

    invoke-virtual {v0}, Landroid/media/MediaPlayer;->getDuration()I

    move-result v0

    invoke-virtual {p1, v0}, Landroid/widget/SeekBar;->setMax(I)V

    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {v0}, Landroid/media/MediaPlayer;->getCurrentPosition()I

    move-result v0

    invoke-virtual {p1, v0}, Landroid/widget/SeekBar;->setProgress(I)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 194
    :catch_0
    :cond_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->h:Landroid/os/Handler;

    const/4 v0, 0x0

    aget-object p2, p2, v0

    const-wide/16 v0, 0x1f4

    invoke-virtual {p1, p2, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method loadReciters()V
    .locals 4

    const-string v0, "reciters.json"

    .line 41
    sget-object v1, Lapp/mahmoud/muezzin/ReciteScreen;->reciters:Lorg/json/JSONArray;

    if-eqz v1, :cond_0

    return-void

    .line 43
    :cond_0
    :try_start_0
    new-instance v1, Ljava/io/File;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v2}, Lapp/mahmoud/muezzin/MainActivity;->getFilesDir()Ljava/io/File;

    move-result-object v2

    invoke-direct {v1, v2, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 44
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v2

    if-eqz v2, :cond_1

    new-instance v0, Ljava/io/FileInputStream;

    invoke-direct {v0, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    goto :goto_0

    :cond_1
    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/MainActivity;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object v0

    .line 45
    :goto_0
    invoke-virtual {v0}, Ljava/io/InputStream;->readAllBytes()[B

    move-result-object v1

    invoke-virtual {v0}, Ljava/io/InputStream;->close()V

    .line 46
    new-instance v0, Lorg/json/JSONObject;

    new-instance v2, Ljava/lang/String;

    const-string v3, "UTF-8"

    invoke-direct {v2, v1, v3}, Ljava/lang/String;-><init>([BLjava/lang/String;)V

    invoke-direct {v0, v2}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    const-string v1, "reciters"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->reciters:Lorg/json/JSONArray;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 47
    :catch_0
    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->reciters:Lorg/json/JSONArray;

    .line 48
    :goto_1
    new-instance v0, Ljava/lang/Thread;

    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda11;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;)V

    invoke-direct {v0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    .line 56
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method local(Lorg/json/JSONObject;Lorg/json/JSONObject;I)Ljava/io/File;
    .locals 3

    .line 138
    new-instance v0, Ljava/io/File;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v2, 0x0

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->getExternalFilesDir(Ljava/lang/String;)Ljava/io/File;

    move-result-object v1

    const-string v2, "rec"

    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 139
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 140
    new-instance v1, Ljava/io/File;

    const-string v2, "id"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result p1

    invoke-virtual {p2, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result p2

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p1, "_"

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string p1, ".mp3"

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v1, v0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    return-object v1
.end method

.method pickMoshaf(Lorg/json/JSONObject;)V
    .locals 7

    const-string v0, "moshaf"

    .line 129
    invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v0

    if-eqz v0, :cond_3

    .line 130
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v1

    if-nez v1, :cond_0

    goto :goto_1

    .line 131
    :cond_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v1

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-ne v1, v3, :cond_1

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v0

    invoke-virtual {p0, p1, v0}, Lapp/mahmoud/muezzin/ReciteScreen;->surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;

    move-result-object p1

    invoke-virtual {v1, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void

    .line 132
    :cond_1
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v1

    new-array v3, v1, [Ljava/lang/String;

    :goto_0
    const-string v4, "name"

    if-ge v2, v1, :cond_2

    .line 133
    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v5

    invoke-virtual {v5, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v5

    const-string v6, "surah_total"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v5

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, " ("

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v4, " \u0633\u0648\u0631\u0629)"

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    aput-object v4, v3, v2

    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 134
    :cond_2
    new-instance v1, Landroid/app/AlertDialog$Builder;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    invoke-virtual {p1, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    new-instance v2, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;

    invoke-direct {v2, p0, p1, v0}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONArray;)V

    invoke-virtual {v1, v3, v2}, Landroid/app/AlertDialog$Builder;->setItems([Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    :cond_3
    :goto_1
    return-void
.end method

.method play(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;ILandroid/widget/TextView;Landroid/widget/SeekBar;)V
    .locals 13
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lorg/json/JSONObject;",
            "Lorg/json/JSONObject;",
            "Ljava/util/ArrayList<",
            "Ljava/lang/Integer;",
            ">;I",
            "Landroid/widget/TextView;",
            "Landroid/widget/SeekBar;",
            ")V"
        }
    .end annotation

    move-object v8, p0

    move-object v4, p1

    move-object v5, p2

    move-object/from16 v9, p5

    .line 204
    invoke-virtual/range {p3 .. p4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Integer;

    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    move-result v0

    .line 206
    invoke-virtual {p0, p1, p2, v0}, Lapp/mahmoud/muezzin/ReciteScreen;->local(Lorg/json/JSONObject;Lorg/json/JSONObject;I)Ljava/io/File;

    move-result-object v1

    .line 207
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v2

    if-eqz v2, :cond_0

    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v1

    goto :goto_0

    :cond_0
    const-string v1, "server"

    .line 208
    invoke-virtual {p2, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    filled-new-array {v2}, [Ljava/lang/Object;

    move-result-object v2

    const-string v3, "%03d.mp3"

    invoke-static {v3, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    .line 209
    :goto_0
    sget-object v2, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v0, v2, v0

    const-string v2, "name"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v6, "\u0633\u0648\u0631\u0629 "

    invoke-direct {v3, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u00b7 "

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->curTitle:Ljava/lang/String;

    .line 210
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " (\u062c\u0627\u0631\u064d \u0627\u0644\u062a\u062d\u0645\u064a\u0644\u2026)"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/4 v10, 0x0

    .line 212
    :try_start_0
    invoke-static {}, Lapp/mahmoud/muezzin/ReciteScreen;->releasePlayer()V

    .line 213
    new-instance v0, Landroid/media/MediaPlayer;

    invoke-direct {v0}, Landroid/media/MediaPlayer;-><init>()V

    sput-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    .line 214
    new-instance v2, Landroid/media/AudioAttributes$Builder;

    invoke-direct {v2}, Landroid/media/AudioAttributes$Builder;-><init>()V

    const/4 v3, 0x1

    invoke-virtual {v2, v3}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v2

    const/4 v6, 0x2

    invoke-virtual {v2, v6}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v2

    invoke-virtual {v2}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/media/MediaPlayer;->setAudioAttributes(Landroid/media/AudioAttributes;)V

    .line 215
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    iget-object v2, v8, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v0, v2, v3}, Landroid/media/MediaPlayer;->setWakeMode(Landroid/content/Context;I)V

    .line 216
    sput-boolean v10, Lapp/mahmoud/muezzin/ReciteScreen;->prepared:Z

    .line 217
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {v0, v1}, Landroid/media/MediaPlayer;->setDataSource(Ljava/lang/String;)V

    .line 218
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda12;

    invoke-direct {v1, v9}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda12;-><init>(Landroid/widget/TextView;)V

    invoke-virtual {v0, v1}, Landroid/media/MediaPlayer;->setOnPreparedListener(Landroid/media/MediaPlayer$OnPreparedListener;)V

    .line 219
    sget-object v11, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    new-instance v12, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;

    move-object v0, v12

    move-object v1, p0

    move/from16 v2, p4

    move-object/from16 v3, p3

    move-object v4, p1

    move-object v5, p2

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    invoke-direct/range {v0 .. v7}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;ILjava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;Landroid/widget/TextView;Landroid/widget/SeekBar;)V

    invoke-virtual {v11, v12}, Landroid/media/MediaPlayer;->setOnCompletionListener(Landroid/media/MediaPlayer$OnCompletionListener;)V

    .line 220
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda14;

    invoke-direct {v1, p0, v9}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda14;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Landroid/widget/TextView;)V

    invoke-virtual {v0, v1}, Landroid/media/MediaPlayer;->setOnErrorListener(Landroid/media/MediaPlayer$OnErrorListener;)V

    .line 221
    sget-object v0, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {v0}, Landroid/media/MediaPlayer;->prepareAsync()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 222
    :catch_0
    iget-object v0, v8, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u062a\u0639\u0630\u0631 \u0627\u0644\u062a\u0634\u063a\u064a\u0644"

    invoke-static {v0, v1, v10}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :goto_1
    return-void
.end method

.method surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;
    .locals 16

    move-object/from16 v7, p0

    move-object/from16 v2, p1

    move-object/from16 v3, p2

    const/4 v8, 0x0

    .line 144
    :try_start_0
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1

    .line 145
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    const-string v0, "surah_list"

    .line 146
    invoke-virtual {v3, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, ","

    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    array-length v1, v0

    move v5, v8

    :goto_0
    if-ge v5, v1, :cond_0

    aget-object v6, v0, v5

    :try_start_1
    invoke-virtual {v6}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v6

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    :catch_0
    add-int/lit8 v5, v5, 0x1

    goto :goto_0

    .line 147
    :cond_0
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v9

    .line 148
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "name"

    invoke-virtual {v2, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-static {v0, v5}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 149
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const/high16 v5, 0x41500000    # 13.0f

    const v6, -0x91898e

    invoke-static {v0, v1, v5, v6, v8}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 150
    new-instance v10, Landroid/widget/ListView;

    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v10, v0}, Landroid/widget/ListView;-><init>(Landroid/content/Context;)V

    .line 151
    invoke-virtual {v10, v8}, Landroid/widget/ListView;->setDividerHeight(I)V

    const/4 v0, -0x1

    const/high16 v1, 0x3f800000    # 1.0f

    .line 152
    invoke-static {v0, v8, v1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v9, v10, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 154
    iget-object v5, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v5

    .line 155
    invoke-static {v0, v8, v8, v8}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v6

    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v6, 0xc

    .line 156
    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    const/16 v12, 0x8

    invoke-static {v12}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v13

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v12}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v12

    invoke-virtual {v5, v11, v13, v6, v12}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 157
    iget-object v6, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v11, Lapp/mahmoud/muezzin/ReciteScreen;->curTitle:Ljava/lang/String;

    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    move-result v11

    if-eqz v11, :cond_1

    const-string v11, "\u0627\u062e\u062a\u0631 \u0633\u0648\u0631\u0629 \u0644\u0644\u062a\u0634\u063a\u064a\u0644"

    goto :goto_1

    :cond_1
    sget-object v11, Lapp/mahmoud/muezzin/ReciteScreen;->curTitle:Ljava/lang/String;

    :goto_1
    const/high16 v12, 0x41600000    # 14.0f

    const v13, -0xe0dbdf

    const/4 v14, 0x1

    invoke-static {v6, v11, v12, v13, v14}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    .line 158
    new-instance v11, Landroid/widget/SeekBar;

    iget-object v12, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v11, v12}, Landroid/widget/SeekBar;-><init>(Landroid/content/Context;)V

    .line 159
    iget-object v12, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v13, "\u23ef"

    const v15, -0xf0a5b6

    invoke-static {v12, v13, v15, v0}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v12

    .line 160
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 161
    new-instance v13, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v15, 0x3c

    invoke-static {v15}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v15

    const/4 v14, -0x2

    invoke-direct {v13, v15, v14}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v12, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 162
    invoke-static {v8, v14, v1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v0, v11, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 163
    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v5, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 164
    invoke-virtual {v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 165
    new-instance v0, Lapp/mahmoud/muezzin/ReciteScreen$3;

    invoke-direct {v0, v7, v4, v2, v3}, Lapp/mahmoud/muezzin/ReciteScreen$3;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;)V

    .line 183
    invoke-virtual {v10, v0}, Landroid/widget/ListView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 184
    new-instance v13, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;

    move-object v0, v13

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    move-object/from16 v3, p2

    move-object v5, v6

    move-object v6, v11

    invoke-direct/range {v0 .. v6}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;Landroid/widget/TextView;Landroid/widget/SeekBar;)V

    invoke-virtual {v10, v13}, Landroid/widget/ListView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    .line 185
    new-instance v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda6;

    invoke-direct {v0}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda6;-><init>()V

    invoke-virtual {v12, v0}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 186
    new-instance v0, Lapp/mahmoud/muezzin/ReciteScreen$4;

    invoke-direct {v0, v7}, Lapp/mahmoud/muezzin/ReciteScreen$4;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;)V

    invoke-virtual {v11, v0}, Landroid/widget/SeekBar;->setOnSeekBarChangeListener(Landroid/widget/SeekBar$OnSeekBarChangeListener;)V

    const/4 v0, 0x1

    new-array v0, v0, [Ljava/lang/Runnable;

    .line 192
    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda7;

    invoke-direct {v1, v7, v11, v0}, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;Landroid/widget/SeekBar;[Ljava/lang/Runnable;)V

    aput-object v1, v0, v8

    .line 196
    new-instance v1, Lapp/mahmoud/muezzin/ReciteScreen$5;

    invoke-direct {v1, v7, v0}, Lapp/mahmoud/muezzin/ReciteScreen$5;-><init>(Lapp/mahmoud/muezzin/ReciteScreen;[Ljava/lang/Runnable;)V

    invoke-virtual {v9, v1}, Landroid/widget/LinearLayout;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    return-object v9

    .line 144
    :catch_1
    iget-object v0, v7, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v1, 0x41700000    # 15.0f

    const v2, -0x4cd9e2

    const-string v3, "\u062a\u0639\u0630\u0631 \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0628\u064a\u0627\u0646\u0627\u062a"

    invoke-static {v0, v3, v1, v2, v8}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    return-object v0
.end method
