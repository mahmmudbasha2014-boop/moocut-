.class public Lapp/mahmoud/muezzin/DiagnoseScreen;
.super Ljava/lang/Object;
.source "DiagnoseScreen.java"


# static fields
.field static current:Lapp/mahmoud/muezzin/DiagnoseScreen;


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field checks:Landroid/widget/LinearLayout;

.field final h:Landroid/os/Handler;

.field lastRunning:Z

.field logView:Landroid/widget/TextView;

.field final s:Lapp/mahmoud/muezzin/Store;

.field status:Landroid/widget/TextView;

.field testAt:J

.field testLine:Landroid/widget/TextView;

.field final tickRun:Ljava/lang/Runnable;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 28
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    const-wide/16 v0, 0x0

    .line 31
    iput-wide v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    .line 32
    sget-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    iput-boolean v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->lastRunning:Z

    .line 113
    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$1;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$1;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->tickRun:Ljava/lang/Runnable;

    .line 36
    iput-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    sput-object p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->current:Lapp/mahmoud/muezzin/DiagnoseScreen;

    return-void
.end method

.method static isMiui()Z
    .locals 5

    .line 45
    sget-object v0, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v0

    .line 46
    sget-object v1, Landroid/os/Build;->BRAND:Ljava/lang/String;

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v1

    const-string v2, "xiaomi"

    .line 47
    invoke-virtual {v0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :cond_1

    const-string v3, "redmi"

    invoke-virtual {v0, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_1

    const-string v4, "poco"

    invoke-virtual {v0, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    invoke-virtual {v1, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    invoke-virtual {v1, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    goto :goto_1

    :cond_1
    :goto_0
    const/4 v0, 0x1

    :goto_1
    return v0
.end method

.method static synthetic lambda$row$24(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 411
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method static refreshIfShown()V
    .locals 2

    .line 40
    sget-object v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->current:Lapp/mahmoud/muezzin/DiagnoseScreen;

    if-eqz v0, :cond_0

    .line 41
    iget-object v1, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->checks:Landroid/widget/LinearLayout;

    if-eqz v1, :cond_0

    :try_start_0
    invoke-virtual {v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->redraw()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    :cond_0
    return-void
.end method


# virtual methods
.method appDetails()V
    .locals 6

    const-string v0, "package:"

    .line 416
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.APPLICATION_DETAILS_SETTINGS"

    iget-object v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v2, v3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method bucketName(I)Ljava/lang/String;
    .locals 2

    const/16 v0, 0xa

    if-ne p1, v0, :cond_0

    const-string p1, "\u0646\u0634\u0637"

    return-object p1

    :cond_0
    const/16 v0, 0x14

    if-ne p1, v0, :cond_1

    const-string p1, "\u0634\u063a\u0651\u0627\u0644"

    return-object p1

    :cond_1
    const/16 v0, 0x1e

    if-ne p1, v0, :cond_2

    const-string p1, "\u0645\u062a\u0643\u0631\u0631"

    return-object p1

    :cond_2
    const/16 v0, 0x28

    if-ne p1, v0, :cond_3

    const-string p1, "\u0646\u0627\u062f\u0631"

    return-object p1

    :cond_3
    const/16 v0, 0x2d

    if-ne p1, v0, :cond_4

    const-string p1, "\u0645\u0642\u064a\u0651\u062f \u2717 \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0634 \u0647\u064a\u0634\u063a\u0651\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    return-object p1

    .line 56
    :cond_4
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\u063a\u064a\u0631 \u0645\u0639\u0631\u0648\u0641 ("

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, ")"

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method build()Landroid/view/View;
    .locals 15

    .line 60
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 61
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u062a\u0634\u062e\u064a\u0635"

    const-string v3, "\u062d\u0627\u0644\u0629 \u0643\u0644 \u062a\u0635\u0631\u064a\u062d \u00b7 \u0627\u0636\u063a\u0637 \u0639\u0644\u0649 \u0627\u0644\u0633\u0637\u0631 \u064a\u0641\u062a\u062d \u0634\u0627\u0634\u062a\u0647"

    invoke-static {v1, v2, v3}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 62
    new-instance v1, Landroid/widget/ScrollView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 63
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/4 v3, 0x6

    .line 64
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v4, 0x18

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/4 v5, 0x0

    invoke-virtual {v2, v5, v3, v5, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 65
    invoke-virtual {v1, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v4, -0x1

    .line 66
    invoke-static {v4, v5, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v0, v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 68
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 69
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, "\u0627\u0644\u062d\u0627\u0644\u0629 \u0627\u0644\u0622\u0646"

    const/high16 v7, 0x41700000    # 15.0f

    const v8, -0xe0dbdf

    const/4 v9, 0x1

    invoke-static {v3, v6, v7, v8, v9}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 70
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, ""

    const/high16 v7, 0x41400000    # 12.0f

    invoke-static {v3, v6, v7, v8, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    iput-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->status:Landroid/widget/TextView;

    const/16 v10, 0x8

    .line 71
    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-virtual {v3, v5, v11, v5, v5}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 72
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->status:Landroid/widget/TextView;

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 73
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v11, "\ud83d\udccb \u0627\u0646\u0633\u062e \u0627\u0644\u062a\u0642\u0631\u064a\u0631 \u0643\u0627\u0645\u0644"

    const v12, -0xe58098

    invoke-static {v3, v11, v12, v4}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 74
    new-instance v11, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda24;

    invoke-direct {v11, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda24;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v11}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 75
    new-instance v11, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v12, -0x2

    invoke-direct {v11, v4, v12}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v13, 0xa

    invoke-static {v11, v5, v13, v5, v5}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v11

    invoke-virtual {v1, v3, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 76
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 78
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u0627\u0644\u062a\u0635\u0627\u0631\u064a\u062d \u0648\u0627\u0644\u0625\u0639\u062f\u0627\u062f\u0627\u062a"

    invoke-static {v1, v3}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 79
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    iput-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->checks:Landroid/widget/LinearLayout;

    .line 80
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 82
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u0627\u062e\u062a\u0628\u0627\u0631 \u062d\u0642\u064a\u0642\u064a"

    invoke-static {v1, v3}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 83
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 84
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v11, "\u0628\u0639\u062f \u0627\u0644\u0636\u063a\u0637: \u0647\u064a\u062a\u0638\u0628\u0637 \u0645\u0646\u0628\u0647 \u062d\u0642\u064a\u0642\u064a \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629\u060c \u0648\u0627\u0642\u0641\u0644 \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0627\u0637\u0644\u0639 \u0645\u0646 \u0627\u0644\u062a\u0637\u0628\u064a\u0642. \u0644\u0648 \u0631\u062c\u0639 \u0647\u0646\u0627 \u0648\u0647\u062a\u0644\u0627\u0642\u064a \u00ab\u0648\u0635\u0644 \u0628\u0639\u062f \u2026\u00bb \u064a\u0628\u0642\u0649 \u0627\u0644\u0645\u0633\u0627\u0631 \u0633\u0644\u064a\u0645."

    const v14, -0x91898e

    invoke-static {v3, v11, v7, v14, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 85
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v11, "\u23f1 \u0627\u0636\u0628\u0637 \u0645\u0646\u0628\u0647 \u0627\u062e\u062a\u0628\u0627\u0631 \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629"

    const v14, -0xf0a5b6

    invoke-static {v3, v11, v14, v4}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 86
    new-instance v11, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda25;

    invoke-direct {v11, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda25;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v11}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 93
    new-instance v11, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v11, v4, v12}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v11, v5, v13, v5, v5}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v11

    invoke-virtual {v1, v3, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 94
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3, v6, v7, v8, v9}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    iput-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    .line 95
    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-virtual {v3, v5, v6, v5, v5}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 96
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 97
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 99
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u0622\u062e\u0631 \u0627\u0644\u0623\u062d\u062f\u0627\u062b"

    invoke-static {v1, v3}, Lapp/mahmoud/muezzin/Ui;->section(Landroid/content/Context;Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 100
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 101
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v6, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v6}, Lapp/mahmoud/muezzin/Store;->logText()Ljava/lang/String;

    move-result-object v6

    const/high16 v7, 0x41300000    # 11.0f

    invoke-static {v3, v6, v7, v8, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    iput-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->logView:Landroid/widget/TextView;

    .line 102
    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 103
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, "\u062a\u062d\u062f\u064a\u062b"

    const v7, -0x365dd9

    invoke-static {v3, v6, v7, v4}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 104
    new-instance v6, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda26;

    invoke-direct {v6, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda26;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 105
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v6, v4, v12}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v6, v5, v10, v5, v5}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v1, v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 106
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 108
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->redraw()V

    .line 109
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->tickRun:Ljava/lang/Runnable;

    invoke-virtual {v1, v2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-object v0
.end method

.method synthetic lambda$build$0$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 0

    .line 74
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Report;->copy(Landroid/content/Context;)V

    return-void
.end method

.method synthetic lambda$build$1$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 4

    .line 87
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const-wide/32 v2, 0xea60

    add-long/2addr v0, v2

    iput-wide v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    .line 88
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->scheduleTest(Landroid/content/Context;J)Z

    move-result p1

    .line 89
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-eqz p1, :cond_0

    const-string v1, "\u0627\u062a\u0638\u0628\u0637"

    goto :goto_0

    :cond_0
    const-string v1, "\u0641\u0634\u0644"

    :goto_0
    const-string v2, "\u062a\u0634\u062e\u064a\u0635: \u0627\u062e\u062a\u0628\u0627\u0631 \u0645\u0646\u0628\u0647 "

    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v0, v1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 90
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-eqz p1, :cond_1

    const-string p1, "\u0627\u062a\u0638\u0628\u0637. \u0627\u0642\u0641\u0644 \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0627\u0633\u062a\u0646\u0649"

    goto :goto_1

    :cond_1
    const-string p1, "\u0641\u0634\u0644 \u0627\u0644\u0636\u0628\u0637 \u2014 \u0634\u0648\u0641 \u0627\u0644\u0633\u062c\u0644"

    :goto_1
    const/4 v1, 0x1

    invoke-static {v0, p1, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 91
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->tick()V

    return-void
.end method

.method synthetic lambda$build$2$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 1

    .line 104
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->logView:Landroid/widget/TextView;

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->logText()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->redraw()V

    return-void
.end method

.method synthetic lambda$nextStep$15$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 3

    .line 315
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x21

    if-lt p1, v0, :cond_0

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "android.permission.POST_NOTIFICATIONS"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x2

    invoke-virtual {p1, v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->requestPermissions([Ljava/lang/String;I)V

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x9c4

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x1388

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    goto :goto_0

    .line 316
    :cond_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->openNotif()V

    :goto_0
    return-void
.end method

.method synthetic lambda$nextStep$16$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 0

    .line 323
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->openNotif()V

    return-void
.end method

.method synthetic lambda$nextStep$17$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 5

    .line 0
    const-string p1, "package:"

    .line 330
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"

    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p1

    invoke-direct {v1, v2, p1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 331
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method synthetic lambda$nextStep$18$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 5

    .line 0
    const-string p1, "package:"

    .line 339
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/GuardScreen;->openMiuiBattery(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    if-nez v0, :cond_1

    .line 341
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p1

    invoke-direct {v1, v2, p1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 342
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :cond_1
    :goto_1
    return-void
.end method

.method synthetic lambda$nextStep$19$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 0

    .line 350
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result p1

    if-eqz p1, :cond_0

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/GuardScreen;->openMiuiBattery(Landroid/app/Activity;)Z

    move-result p1

    if-nez p1, :cond_1

    :cond_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :cond_1
    return-void
.end method

.method synthetic lambda$nextStep$20$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 3

    .line 357
    :try_start_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 358
    :catchall_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "\u0623\u0639\u062f\u062a \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    const/4 v1, 0x0

    invoke-static {p1, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 359
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x708

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$nextStep$21$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 3

    .line 367
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/Store;->setKeepAlive(Z)V

    .line 368
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V

    .line 369
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x708

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$nextStep$22$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 3

    .line 376
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Jobs;->kick(Landroid/content/Context;)V

    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x708

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$nextStep$23$app-mahmoud-muezzin-DiagnoseScreen(Landroid/view/View;)V
    .locals 0

    .line 384
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/GuardScreen;->openMiuiAutostart(Landroid/app/Activity;)Z

    move-result p1

    if-nez p1, :cond_0

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :cond_0
    return-void
.end method

.method synthetic lambda$redraw$10$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 3

    .line 251
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.BATTERY_SAVER_SETTINGS"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method synthetic lambda$redraw$11$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 6

    .line 0
    const-string v0, "package:"

    .line 262
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.APPLICATION_DETAILS_SETTINGS"

    iget-object v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v2, v3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 263
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$12$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 4

    .line 268
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/Store;->setKeepAlive(Z)V

    .line 269
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V

    .line 270
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0634\u063a\u0651\u0644\u062a\u0647\u0627. \u0644\u0648 \u0644\u0633\u0647 \u0645\u0634 \u0634\u063a\u0627\u0644\u0629\u060c \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0627\u0646\u0639 \u0627\u0644\u062e\u062f\u0645\u0627\u062a \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    invoke-static {v0, v2, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 271
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v2, 0x5dc

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$redraw$13$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 4

    .line 275
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Jobs;->kick(Landroid/content/Context;)V

    .line 276
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0627\u062a\u0633\u062c\u0644\u062a"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 277
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v2, 0x5dc

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$redraw$14$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 3

    .line 281
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0627\u0641\u062a\u062d \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0627\u0644\u0623\u062e\u064a\u0631\u0629\u060c \u0627\u0636\u063a\u0637 \u0645\u0637\u0648\u0651\u0644\u0627\u064b \u0639\u0644\u0649 \u0628\u0637\u0627\u0642\u0629 \u0635\u0644\u0627\u0648\u062a\u064a \u0648\u0627\u062e\u062a\u0631 \u0627\u0644\u0642\u0641\u0644"

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$redraw$3$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 2

    .line 188
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Lapp/mahmoud/muezzin/GuardScreen;

    invoke-direct {v1, v0}, Lapp/mahmoud/muezzin/GuardScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/GuardScreen;->build()Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$redraw$4$app-mahmoud-muezzin-DiagnoseScreen(Z)V
    .locals 3

    .line 0
    if-nez p1, :cond_0

    .line 194
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x21

    if-lt p1, v0, :cond_0

    .line 195
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "android.permission.POST_NOTIFICATIONS"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x2

    invoke-virtual {p1, v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->requestPermissions([Ljava/lang/String;I)V

    .line 196
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x9c4

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 197
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v1, 0x1388

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    goto :goto_0

    .line 200
    :cond_0
    :try_start_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.APP_NOTIFICATION_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v1, "android.provider.extra.APP_PACKAGE"

    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v2}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 201
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$5$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 4

    .line 206
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.APP_NOTIFICATION_SETTINGS"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v2, "android.provider.extra.APP_PACKAGE"

    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v1

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 207
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$6$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 6

    .line 0
    const-string v0, "package:"

    .line 212
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v2, 0x1f

    if-lt v1, v2, :cond_0

    .line 213
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"

    iget-object v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v2, v3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 214
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    goto :goto_0

    .line 215
    :cond_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0645\u062f\u0639\u0648\u0645 \u062a\u0644\u0642\u0627\u0626\u064a\u0627\u064b \u0639\u0644\u0649 \u0646\u0633\u062e\u062a\u0643"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$7$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 6

    .line 0
    const-string v0, "package:"

    .line 220
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    iget-object v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v2, v3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 221
    :catch_0
    :try_start_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$8$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 1

    .line 227
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->openMiuiBattery()V

    goto :goto_0

    :cond_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$9$app-mahmoud-muezzin-DiagnoseScreen()V
    .locals 4

    .line 233
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 234
    :catchall_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0623\u0639\u062f\u062a \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 235
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->h:Landroid/os/Handler;

    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-wide/16 v2, 0x5dc

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method nextStep()V
    .locals 15

    .line 286
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 287
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0627\u0644\u062e\u0637\u0648\u0629 \u0627\u0644\u062c\u0627\u064a\u0629"

    const/high16 v3, 0x41400000    # 12.0f

    const v4, -0x365dd9

    const/4 v5, 0x1

    invoke-static {v1, v2, v3, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 288
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 289
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v2, 0x41900000    # 18.0f

    const v4, -0xe0dbdf

    const-string v6, ""

    invoke-static {v1, v6, v2, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    const/4 v2, 0x6

    .line 290
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v4, 0x0

    invoke-virtual {v1, v4, v2, v4, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 291
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 292
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v7, -0x91898e

    invoke-static {v2, v6, v3, v7, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    const/4 v3, 0x4

    .line 293
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v2, v4, v3, v4, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 294
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 295
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v7, -0xe58098

    const/4 v8, -0x1

    invoke-static {v3, v6, v7, v8}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    const/16 v6, 0x8

    .line 296
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 297
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v7, -0x2

    invoke-direct {v6, v8, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v7, 0xa

    invoke-static {v6, v4, v7, v4, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v0, v3, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 299
    iget-object v6, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v6}, Lapp/mahmoud/muezzin/Report;->notifPermission(Landroid/content/Context;)Z

    move-result v6

    .line 300
    iget-object v7, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v7}, Lapp/mahmoud/muezzin/Report;->notifications(Landroid/content/Context;)Z

    move-result v7

    .line 301
    iget-object v8, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v8}, Lapp/mahmoud/muezzin/Report;->exactAlarms(Landroid/content/Context;)Z

    move-result v8

    .line 302
    iget-object v9, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v9}, Lapp/mahmoud/muezzin/Report;->batteryFree(Landroid/content/Context;)Z

    move-result v9

    .line 303
    iget-object v10, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v10}, Lapp/mahmoud/muezzin/Report;->bgRestricted(Landroid/content/Context;)Z

    move-result v10

    .line 304
    iget-object v11, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v11}, Lapp/mahmoud/muezzin/Report;->alarmHeld(Landroid/content/Context;)Z

    move-result v11

    .line 305
    sget-boolean v12, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    .line 306
    iget-object v13, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v13}, Lapp/mahmoud/muezzin/Jobs;->isScheduled(Landroid/content/Context;)Z

    move-result v13

    .line 307
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v14

    if-eqz v14, :cond_0

    iget-object v14, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v14}, Lapp/mahmoud/muezzin/Report;->miuiAutostart(Landroid/content/Context;)Ljava/lang/Boolean;

    move-result-object v14

    goto :goto_0

    :cond_0
    sget-object v14, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    :goto_0
    if-nez v6, :cond_1

    const-string v5, "\u0627\u0633\u0645\u062d \u0628\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    .line 310
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0645\u0646 \u063a\u064a\u0631 \u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a \u0645\u0641\u064a\u0634 \u062a\u0646\u0628\u064a\u0647 \u0644\u0644\u0635\u0644\u0627\u0629 \u062e\u0627\u0644\u0635. \u062f\u064a \u0623\u0647\u0645 \u062e\u0637\u0648\u0629."

    .line 311
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0633\u0645\u062d \u062f\u0644\u0648\u0642\u062a\u064a"

    .line 312
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 313
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 314
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda0;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_1
    if-nez v7, :cond_2

    const-string v5, "\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a \u0645\u0642\u0641\u0648\u0644\u0629 \u0645\u0646 \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    .line 319
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0636\u063a\u0637 \u0648\u0627\u0641\u062a\u062d \u0625\u0634\u0639\u0627\u0631\u0627\u062a \u0635\u0644\u0627\u0648\u062a\u064a \u0648\u062e\u0644\u0651\u064a\u0647\u0627 \u0645\u0633\u0645\u0648\u062d\u0629."

    .line 320
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    .line 321
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 322
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 323
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda1;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_2
    if-nez v8, :cond_3

    const-string v5, "\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629 \u0645\u0642\u0641\u0648\u0644\u0629"

    .line 325
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0645\u0646 \u063a\u064a\u0631\u0647\u0627 \u0627\u0644\u0645\u0646\u0628\u0647 \u0645\u0645\u0643\u0646 \u064a\u062a\u0623\u062e\u0631 \u0623\u0648 \u064a\u0636\u064a\u0639. \u0627\u0644\u0646\u0638\u0627\u0645 \u0647\u064a\u0633\u0623\u0644\u0643 \u062a\u0633\u0645\u062d."

    .line 326
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0633\u0645\u062d \u0628\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629"

    .line 327
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 328
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 329
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda2;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_3
    if-nez v9, :cond_4

    const-string v5, "\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u062a\u0642\u064a\u0651\u062f \u0645\u0646 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629"

    .line 334
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u062e\u0644\u0651\u064a\u0647 \u00ab\u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f\u00bb \u0639\u0634\u0627\u0646 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u064a\u0642\u0641\u0644\u0648\u0634 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629."

    .line 335
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629"

    .line 336
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 337
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 338
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda3;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_4
    if-eqz v10, :cond_5

    const-string v5, "\u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0627\u0646\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u064a\u0634\u062a\u063a\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    .line 346
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0641\u062a\u062d \u0635\u0641\u062d\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0648\u0641\u0643\u0651 \u00ab\u062a\u0642\u064a\u064a\u062f \u0627\u0644\u0627\u0633\u062a\u062e\u062f\u0627\u0645 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629\u00bb."

    .line 347
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0641\u062a\u062d \u0635\u0641\u062d\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    .line 348
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 349
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 350
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda4;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_5
    if-nez v11, :cond_6

    const-string v5, "\u0627\u0644\u0645\u0646\u0628\u0647 \u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645"

    .line 352
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0636\u063a\u0637 \u0627\u0644\u0632\u0631 \u064a\u0633\u062c\u0651\u0644\u0647 \u0645\u0646 \u062c\u062f\u064a\u062f \u2014 \u0644\u0648 \u0631\u062c\u0639 \u0623\u062d\u0645\u0631 \u062a\u0627\u0646\u064a\u060c \u062f\u0647 \u0647\u0648 \u0627\u0644\u062e\u0644\u0644."

    .line 353
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0633\u062c\u0651\u0644 \u0627\u0644\u0645\u0646\u0628\u0647 \u062a\u0627\u0646\u064a"

    .line 354
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 355
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 356
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda5;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_2

    :cond_6
    if-nez v12, :cond_7

    const-string v5, "\u0627\u0644\u062e\u062f\u0645\u0629 \u0627\u0644\u062f\u0627\u0626\u0645\u0629 \u0648\u0627\u0642\u0641\u0629"

    .line 362
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0645\u0646 \u063a\u064a\u0631\u0647\u0627 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u064a\u062a \u0644\u062d\u062f \u0645\u0627 \u062a\u0641\u062a\u062d\u0647. \u0634\u063a\u0651\u0644\u0647\u0627 \u0645\u0646 \u0647\u0646\u0627."

    .line 363
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0634\u063a\u0651\u0644\u0647\u0627"

    .line 364
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 365
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 366
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda6;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto :goto_2

    :cond_7
    if-nez v13, :cond_8

    const-string v5, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 \u0645\u0634 \u0645\u0633\u062c\u0651\u0644\u0629"

    .line 372
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0647\u064a \u0627\u0644\u0644\u064a \u0628\u062a\u0631\u062c\u0651\u0639 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0644\u0648 \u0627\u0644\u0646\u0638\u0627\u0645 \u0648\u0642\u0641 \u0627\u0644\u062a\u0637\u0628\u064a\u0642. \u0633\u062c\u0651\u0644\u0647\u0627."

    .line 373
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0633\u062c\u0651\u0644\u0647\u0627"

    .line 374
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 375
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 376
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda7;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto :goto_2

    .line 377
    :cond_8
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v6

    if-eqz v6, :cond_a

    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    if-eq v14, v6, :cond_a

    const-string v5, "\u062e\u0637\u0648\u0629 \u0623\u062e\u064a\u0631\u0629 \u0639\u0644\u0649 \u0634\u0627\u0648\u0645\u064a: \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a"

    .line 378
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-nez v14, :cond_9

    const-string v1, "\u0645\u0634 \u0645\u0642\u0631\u0648\u0621 \u0628\u0631\u0645\u062c\u064a\u064b\u0627 \u2014 \u0627\u0641\u062a\u062d \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0641\u0639\u0651\u0644 \u0635\u0644\u0627\u0648\u062a\u064a \u0628\u0625\u064a\u062f\u0643. \u0645\u0646 \u063a\u064a\u0631\u0647\u0627 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0634 \u0628\u064a\u0631\u062c\u0651\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u0639\u062f \u0645\u0627 \u064a\u0642\u0641\u0644\u0647."

    goto :goto_1

    :cond_9
    const-string v1, "\u0645\u0642\u0641\u0648\u0644 \u2014 \u0641\u0639\u0651\u0644\u0647 \u0644\u0635\u0644\u0627\u0648\u062a\u064a \u0639\u0634\u0627\u0646 \u0627\u0644\u0646\u0638\u0627\u0645 \u064a\u0631\u062c\u0651\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u0639\u062f \u0645\u0627 \u064a\u0642\u0641\u0644\u0647."

    .line 379
    :goto_1
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0634\u0627\u0648\u0645\u064a"

    .line 382
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 383
    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 384
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda8;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda8;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto :goto_2

    :cond_a
    const-string v3, "\u0643\u0644 \u062d\u0627\u062c\u0629 \u0645\u0638\u0628\u0648\u0637\u0629 \u2713"

    .line 386
    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string v1, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u062d\u0645\u064a. \u0644\u0648 \u062d\u0635\u0644 \u0625\u0646 \u0623\u0630\u0627\u0646 \u0645\u0627 \u0631\u0646\u0651\u0634\u060c \u0627\u0628\u0639\u062a \u0627\u0644\u062a\u0642\u0631\u064a\u0631 \u0627\u0644\u0644\u064a \u062a\u062d\u062a."

    .line 387
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const/16 v1, 0x14

    const v2, -0x442335

    const v3, -0x150a10

    .line 388
    invoke-static {v3, v1, v2, v5}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 390
    :goto_2
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->checks:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method openAutostart()V
    .locals 3

    .line 421
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    const-string v1, "com.miui.securitycenter"

    const-string v2, "com.miui.permcenter.autostart.AutoStartManagementActivity"

    .line 422
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 423
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 424
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0641\u0639\u0651\u0644 \u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a \u0645\u0646 \u0647\u0646\u0627"

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method openMiuiBattery()V
    .locals 6

    const-string v0, "package:"

    .line 429
    :try_start_0
    new-instance v1, Landroid/content/Intent;

    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    const-string v2, "com.miui.powerkeeper"

    const-string v3, "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"

    .line 430
    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, "package_name"

    .line 431
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v2, "package_label"

    const-string v3, "\u0635\u0644\u0627\u0648\u062a\u064a"

    .line 432
    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 433
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v2, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 435
    :catch_0
    :try_start_1
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.APPLICATION_DETAILS_SETTINGS"

    iget-object v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v2, v3, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 437
    :catch_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629 \u2190 \u0635\u0644\u0627\u0648\u062a\u064a \u2190 \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method openNotif()V
    .locals 4

    .line 395
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.APP_NOTIFICATION_SETTINGS"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v2, "android.provider.extra.APP_PACKAGE"

    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v1

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 396
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->appDetails()V

    :goto_0
    return-void
.end method

.method redraw()V
    .locals 8

    .line 180
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->checks:Landroid/widget/LinearLayout;

    if-nez v0, :cond_0

    return-void

    .line 181
    :cond_0
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 182
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->nextStep()V

    .line 183
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "notification"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/NotificationManager;

    .line 184
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "power"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/PowerManager;

    .line 185
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "alarm"

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/AlarmManager;

    .line 187
    new-instance v2, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda10;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v3, "\u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 (\u0643\u0644 \u0627\u0644\u062e\u0637\u0648\u0627\u062a \u0641\u064a \u0634\u0627\u0634\u0629 \u0648\u0627\u062d\u062f\u0629)"

    const/4 v4, 0x0

    const-string v5, "\u0627\u0641\u062a\u062d\u0647\u0627 \u0644\u0648 \u0623\u064a \u0623\u0630\u0627\u0646 \u0645\u0627 \u0631\u0646\u0651\u0634: \u0643\u0644 \u0628\u0637\u0627\u0642\u0629 \u062a\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f\u0647\u0627"

    invoke-virtual {p0, v3, v4, v5, v2}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 190
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Report;->notifications(Landroid/content/Context;)Z

    move-result v2

    .line 191
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Report;->notifPermission(Landroid/content/Context;)Z

    move-result v3

    .line 192
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    if-eqz v3, :cond_1

    const-string v6, "\u0645\u0645\u0646\u0648\u062d"

    goto :goto_0

    :cond_1
    const-string v6, "\u0645\u0631\u0641\u0648\u0636 \u2014 \u0627\u0636\u063a\u0637 \u0648\u0627\u0633\u0645\u062d\u060c \u0645\u0646 \u063a\u064a\u0631\u0647 \u0645\u0641\u064a\u0634 \u062a\u0646\u0628\u064a\u0647 \u0644\u0644\u0635\u0644\u0627\u0629"

    .line 193
    :goto_0
    new-instance v7, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;

    invoke-direct {v7, p0, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;Z)V

    const-string v3, "\u0625\u0630\u0646 \u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a (POST_NOTIFICATIONS)"

    .line 192
    invoke-virtual {p0, v3, v5, v6, v7}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 204
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda16;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda16;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v5, "\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a \u0645\u0641\u062a\u0648\u062d\u0629"

    const-string v6, "\u0644\u0627\u0632\u0645 \u062a\u0643\u0648\u0646 \u0645\u0633\u0645\u0648\u062d\u0629\u060c \u0648\u0645\u0646\u0647\u0627 \u0628\u064a\u0637\u0644\u0639 \u062a\u0646\u0628\u064a\u0647 \u0627\u0644\u0635\u0644\u0627\u0629"

    invoke-virtual {p0, v5, v2, v6, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 210
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1f

    const/4 v5, 0x0

    const/4 v6, 0x1

    if-lt v2, v3, :cond_3

    invoke-virtual {v1}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v1

    if-eqz v1, :cond_2

    goto :goto_1

    :cond_2
    move v1, v5

    goto :goto_2

    :cond_3
    :goto_1
    move v1, v6

    .line 211
    :goto_2
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    if-eqz v1, :cond_4

    const-string v1, "\u0645\u0633\u0645\u0648\u062d\u0629"

    goto :goto_3

    :cond_4
    const-string v1, "\u0645\u0642\u0641\u0648\u0644\u0629 \u2014 \u0643\u0644 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0628\u062a\u0628\u0642\u0649 \u063a\u064a\u0631 \u062f\u0642\u064a\u0642\u0629 \u0648\u0645\u0645\u0643\u0646 \u062a\u062a\u0623\u062e\u0631 \u0623\u0648 \u062a\u0636\u064a\u0639"

    :goto_3
    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda17;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda17;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v7, "\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629 (Exact alarms)"

    invoke-virtual {p0, v7, v2, v1, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 218
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/os/PowerManager;->isIgnoringBatteryOptimizations(Ljava/lang/String;)Z

    move-result v1

    .line 219
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    if-eqz v1, :cond_5

    const-string v1, "\u0645\u0633\u062a\u062b\u0646\u0649"

    goto :goto_4

    :cond_5
    const-string v1, "\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u062a\u0642\u064a\u0651\u062f \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0628\u064a\u0648\u0642\u0641 \u0634\u063a\u0644\u0647 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    :goto_4
    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda18;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda18;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v7, "\u0627\u0633\u062a\u062b\u0646\u0627\u0621 \u0645\u0646 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629"

    invoke-virtual {p0, v7, v2, v1, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 224
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Report;->bgRestricted(Landroid/content/Context;)Z

    move-result v1

    xor-int/lit8 v2, v1, 0x1

    .line 225
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    if-eqz v1, :cond_6

    const-string v1, "\u0645\u0642\u064a\u0651\u062f \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0628\u064a\u0645\u0646\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u064a\u0634\u062a\u063a\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629 (\u0645\u0646\u0641\u0635\u0644 \u0639\u0646 \u0627\u0633\u062a\u062b\u0646\u0627\u0621 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629)"

    goto :goto_5

    :cond_6
    const-string v1, "\u0645\u0634 \u0645\u0642\u064a\u0651\u062f"

    .line 226
    :goto_5
    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda19;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda19;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v7, "\u062a\u0634\u063a\u064a\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629 \u0645\u0642\u064a\u0651\u062f"

    .line 225
    invoke-virtual {p0, v7, v2, v1, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 230
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Report;->alarmHeld(Landroid/content/Context;)Z

    move-result v1

    .line 231
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    if-eqz v1, :cond_7

    const-string v1, "\u0645\u0633\u062c\u0651\u0644 \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0634\u0627\u064a\u0644 \u0645\u0646\u0628\u0647 \u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u0642\u0627\u062f\u0645\u0629"

    goto :goto_6

    :cond_7
    const-string v1, "\u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u2014 \u0627\u0636\u063a\u0637 \u0644\u0625\u0639\u0627\u062f\u0629 \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    .line 232
    :goto_6
    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda20;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda20;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v7, "\u0627\u0644\u0645\u0646\u0628\u0647 \u0627\u0644\u0642\u0627\u062f\u0645 \u0645\u0633\u062c\u0651\u0644 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645"

    .line 231
    invoke-virtual {p0, v7, v2, v1, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 238
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v1

    if-eqz v1, :cond_a

    .line 239
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Report;->miuiAutostart(Landroid/content/Context;)Ljava/lang/Boolean;

    move-result-object v1

    if-nez v1, :cond_8

    const-string v2, "\u0645\u0634 \u0645\u0642\u0631\u0648\u0621 \u0628\u0631\u0645\u062c\u064a\u064b\u0627 \u0639\u0644\u0649 \u0634\u0627\u0648\u0645\u064a \u2014 \u0641\u0639\u0651\u0644\u0647 \u0628\u0625\u064a\u062f\u0643 \u0645\u0646 \u0627\u0644\u0625\u0639\u062f\u0627\u062f \u0627\u0644\u0644\u064a \u0647\u064a\u0642\u062a\u062d"

    goto :goto_7

    .line 243
    :cond_8
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_9

    const-string v2, "\u0645\u0641\u0639\u0651\u0644 (\u0645\u0642\u0631\u0648\u0621 \u0645\u0646 \u0627\u0644\u0646\u0638\u0627\u0645)"

    goto :goto_7

    :cond_9
    const-string v2, "\u0645\u0642\u0641\u0648\u0644 \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0634 \u0628\u064a\u0631\u062c\u0651\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u0639\u062f \u0645\u0627 \u064a\u0642\u062a\u0644\u0647"

    :goto_7
    new-instance v3, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda21;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda21;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v7, "\u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a (Autostart)"

    .line 240
    invoke-virtual {p0, v7, v1, v2, v3}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 245
    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda22;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda22;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v2, "\u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629 \u2190 \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    const-string v3, "MIUI \u2190 \u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629 \u2190 \u0635\u0644\u0627\u0648\u062a\u064a \u2190 \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    invoke-virtual {p0, v2, v4, v3, v1}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 249
    :cond_a
    :try_start_0
    invoke-virtual {v0}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_8

    :catchall_0
    move v0, v5

    :goto_8
    xor-int/lit8 v1, v0, 0x1

    .line 250
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    if-eqz v0, :cond_b

    const-string v0, "\u0645\u0641\u0639\u0651\u0644 \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0628\u064a\u0642\u064a\u0651\u062f \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a\u060c \u0648\u0635\u0648\u062a \u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0634 \u0645\u0636\u0645\u0648\u0646"

    goto :goto_9

    :cond_b
    const-string v0, "\u0645\u0642\u0641\u0648\u0644"

    :goto_9
    new-instance v2, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda23;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda23;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v3, "\u0648\u0636\u0639 \u062a\u0648\u0641\u064a\u0631 \u0627\u0644\u0637\u0627\u0642\u0629 \u0627\u0644\u0622\u0646"

    invoke-virtual {p0, v3, v1, v0, v2}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 256
    :try_start_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "usagestats"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/usage/UsageStatsManager;

    .line 257
    invoke-virtual {v0}, Landroid/app/usage/UsageStatsManager;->getAppStandbyBucket()I

    move-result v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    goto :goto_a

    :catchall_1
    const/4 v0, -0x1

    :goto_a
    if-lez v0, :cond_d

    const/16 v1, 0x2d

    if-eq v0, v1, :cond_c

    move v5, v6

    .line 261
    :cond_c
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->bucketName(I)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda11;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v3, "\u062d\u0632\u0645\u0629 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645"

    invoke-virtual {p0, v3, v1, v0, v2}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 267
    :cond_d
    sget-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v0

    sget-boolean v1, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    if-eqz v1, :cond_e

    const-string v1, "\u0634\u063a\u0627\u0644\u0629"

    goto :goto_b

    :cond_e
    const-string v1, "\u0645\u0634 \u0634\u063a\u0627\u0644\u0629 \u2014 \u0634\u063a\u0651\u0644\u0647\u0627 \u0645\u0646 \u0647\u0646\u0627"

    :goto_b
    new-instance v2, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda12;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda12;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v3, "\u0627\u0644\u062e\u062f\u0645\u0629 \u0627\u0644\u0623\u0645\u0627\u0645\u064a\u0629 (\u0625\u0634\u0639\u0627\u0631 \u062f\u0627\u0626\u0645)"

    invoke-virtual {p0, v3, v0, v1, v2}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 274
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Jobs;->isScheduled(Landroid/content/Context;)Z

    move-result v0

    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda13;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda13;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v2, "\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 (\u0648\u0638\u064a\u0641\u0629 \u0643\u0644 \u0661\u0665 \u062f\u0642\u064a\u0642\u0629)"

    const-string v3, "\u0647\u064a \u0627\u0644\u0644\u064a \u0628\u062a\u0631\u062c\u0651\u0639 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0628\u0639\u062f \u0645\u0627 \u0627\u0644\u0646\u0638\u0627\u0645 \u064a\u0648\u0642\u0641 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    invoke-virtual {p0, v2, v0, v3, v1}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 280
    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda14;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda14;-><init>(Lapp/mahmoud/muezzin/DiagnoseScreen;)V

    const-string v1, "\u0646\u0635\u064a\u062d\u0629 \u0623\u062e\u064a\u0631\u0629"

    const-string v2, "\u0627\u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0641\u064a \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0627\u0644\u0623\u062e\u064a\u0631\u0629 (\ud83d\udd12) \u0639\u0634\u0627\u0646 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u064a\u0642\u0641\u0644\u0647\u0648\u0634"

    invoke-virtual {p0, v1, v4, v2, v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    return-void
.end method

.method row(Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 7

    .line 400
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 401
    iget-object v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    if-nez p2, :cond_0

    const-string v2, "\u203a"

    goto :goto_0

    .line 402
    :cond_0
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_1

    const-string v2, "\u2713"

    goto :goto_0

    :cond_1
    const-string v2, "\u2717"

    .line 403
    :goto_0
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v4, 0x41600000    # 14.0f

    const v5, -0xe0dbdf

    const/4 v6, 0x1

    invoke-static {v3, p1, v4, v5, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    .line 404
    iget-object v3, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v4, -0x91898e

    if-nez p2, :cond_2

    move p2, v4

    goto :goto_1

    :cond_2
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    if-eqz p2, :cond_3

    const p2, -0xe494b1

    goto :goto_1

    :cond_3
    const p2, -0x4cd9e2

    :goto_1
    const/high16 v5, 0x41800000    # 16.0f

    invoke-static {v3, v2, v5, p2, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p2

    const/4 v2, -0x2

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v5, 0x0

    .line 405
    invoke-static {v5, v2, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v1, p1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 406
    invoke-virtual {v1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 407
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 408
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 p2, 0x41300000    # 11.0f

    invoke-static {p1, p3, p2, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    const/4 p2, 0x4

    .line 409
    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p2

    invoke-virtual {p1, v5, p2, v5, v5}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 410
    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 411
    new-instance p1, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda27;

    invoke-direct {p1, p4}, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda27;-><init>(Ljava/lang/Runnable;)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 412
    iget-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->checks:Landroid/widget/LinearLayout;

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method summary()Ljava/lang/String;
    .locals 19

    move-object/from16 v0, p0

    const-string v1, "\u2014"

    const-string v2, "\u0645\u0633\u062c\u0651\u0644 \u2713 "

    const-string v3, "\u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u2717 (\u0623\u0642\u0631\u0628 \u0645\u0646\u0628\u0647 \u0641\u064a \u0627\u0644\u0646\u0638\u0627\u0645 "

    .line 142
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0627\u0644\u0642\u0627\u062f\u0645: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 143
    iget-object v5, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Scheduler;->nextAdhan(Landroid/content/Context;)J

    move-result-wide v5

    const-wide/16 v7, 0x0

    cmp-long v9, v5, v7

    const/4 v10, 0x0

    if-nez v9, :cond_0

    const-string v11, "\u0644\u0627 \u064a\u0648\u062c\u062f"

    goto :goto_0

    .line 144
    :cond_0
    sget-object v11, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    sget-object v12, Lapp/mahmoud/muezzin/Scheduler;->lastNext:[I

    aget v12, v12, v10

    aget-object v11, v11, v12

    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v12

    new-instance v13, Ljava/lang/StringBuilder;

    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v13, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v11, " "

    invoke-virtual {v13, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    :goto_0
    invoke-virtual {v4, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v11, "\n\u0627\u0644\u0645\u0646\u0628\u0647 \u0627\u0644\u0642\u0627\u062f\u0645 \u0645\u0633\u062c\u0651\u0644 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645: "

    invoke-virtual {v4, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    iget-object v11, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v12, "alarm"

    invoke-virtual {v11, v12}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/app/AlarmManager;

    .line 146
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v13, 0x1f

    const/4 v14, 0x1

    if-lt v12, v13, :cond_2

    invoke-virtual {v11}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v12

    if-eqz v12, :cond_1

    goto :goto_1

    :cond_1
    move v12, v10

    goto :goto_2

    :cond_2
    :goto_1
    move v12, v14

    :goto_2
    const-string v13, "\u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u2717"

    .line 151
    :try_start_0
    invoke-virtual {v11}, Landroid/app/AlarmManager;->getNextAlarmClock()Landroid/app/AlarmManager$AlarmClockInfo;

    move-result-object v11

    if-eqz v11, :cond_3

    if-lez v9, :cond_3

    .line 152
    invoke-virtual {v11}, Landroid/app/AlarmManager$AlarmClockInfo;->getTriggerTime()J

    move-result-wide v15

    sub-long/2addr v15, v5

    invoke-static/range {v15 .. v16}, Ljava/lang/Math;->abs(J)J

    move-result-wide v15

    const-wide/32 v17, 0x2bf20

    cmp-long v9, v15, v17

    if-gez v9, :cond_3

    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v3

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    goto :goto_3

    :cond_3
    if-eqz v11, :cond_4

    .line 153
    invoke-virtual {v11}, Landroid/app/AlarmManager$AlarmClockInfo;->getTriggerTime()J

    move-result-wide v5

    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v2

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, ")"

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :goto_3
    move-object v13, v2

    .line 155
    :catchall_0
    :cond_4
    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, "\n"

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    :try_start_1
    iget-object v3, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Scheduler;->nextSlot(Landroid/content/Context;)[I

    move-result-object v3

    if-eqz v3, :cond_6

    .line 159
    iget-object v5, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    aget v6, v3, v10

    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v5

    sget-object v6, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v3, v3, v14

    aget v3, v6, v3

    aget-wide v9, v5, v3

    .line 160
    iget-object v3, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v3, v9, v10}, Lapp/mahmoud/muezzin/Store;->alarmType(J)Ljava/lang/String;

    move-result-object v3

    const-string v5, "\u0646\u0648\u0639 \u0645\u0646\u0628\u0647 \u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u0642\u0627\u062f\u0645\u0629: "

    .line 161
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v5

    if-eqz v5, :cond_5

    move-object v3, v1

    :cond_5
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "\u0646\u0633\u062e \u0627\u0644\u0645\u0646\u0628\u0647 \u0627\u0644\u0645\u0633\u062c\u0651\u0644\u0629 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645: "

    .line 162
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object v3, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Scheduler;->heldCount(Landroid/content/Context;)I

    move-result v3

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "/\u0663\n"

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    :cond_6
    const-string v3, "\u0625\u0630\u0646 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629: "

    .line 165
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v12, :cond_7

    const-string v3, "\u0645\u0648\u062c\u0648\u062f \u2713"

    goto :goto_4

    :cond_7
    const-string v3, "\u0646\u0627\u0642\u0635 \u2717"

    :goto_4
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "\n\u0622\u062e\u0631 \u0625\u0639\u0627\u062f\u0629 \u062c\u062f\u0648\u0644\u0629: "

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    new-instance v3, Ljava/text/SimpleDateFormat;

    const-string v5, "d/M HH:mm:ss"

    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v3, v5, v6}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 167
    iget-object v5, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Store;->lastSetWall(Landroid/content/Context;)J

    move-result-wide v5

    cmp-long v9, v5, v7

    if-nez v9, :cond_8

    iget-object v5, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Store;->lastSetAt(Landroid/content/Context;)J

    move-result-wide v5

    .line 168
    :cond_8
    iget-object v9, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v9}, Lapp/mahmoud/muezzin/Store;->lastFiredWall(Landroid/content/Context;)J

    move-result-wide v9

    iget-object v11, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v11}, Lapp/mahmoud/muezzin/Store;->lastRearmWall(Landroid/content/Context;)J

    move-result-wide v11

    cmp-long v13, v11, v7

    if-nez v13, :cond_9

    move-object v7, v1

    goto :goto_5

    .line 169
    :cond_9
    iget-object v14, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v14}, Lapp/mahmoud/muezzin/Store;->lastRearmWhy(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v14

    new-instance v15, Ljava/util/Date;

    invoke-direct {v15, v11, v12}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v3, v15}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v15

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v7, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v8, " \u00b7 "

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    :goto_5
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v7, "\n\u0622\u062e\u0631 \u0645\u0646\u0628\u0647 \u0627\u062a\u062d\u0637: "

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-wide/16 v7, 0x0

    cmp-long v14, v5, v7

    if-nez v14, :cond_a

    move-object v5, v1

    goto :goto_6

    .line 170
    :cond_a
    new-instance v14, Ljava/util/Date;

    invoke-direct {v14, v5, v6}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v3, v14}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v5

    :goto_6
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, "\n\u0622\u062e\u0631 \u0645\u0646\u0628\u0647 \u0648\u0635\u0644: "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    cmp-long v5, v9, v7

    if-nez v5, :cond_b

    goto :goto_7

    .line 171
    :cond_b
    new-instance v1, Ljava/util/Date;

    invoke-direct {v1, v9, v10}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v3, v1}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v1

    :goto_7
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-lez v13, :cond_c

    .line 172
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    sub-long/2addr v1, v11

    const-wide/32 v5, 0x16e360

    cmp-long v1, v1, v5

    if-lez v1, :cond_c

    const-string v1, "\u26a0 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u0642\u0627\u0644\u0647 "

    .line 173
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    sub-long/2addr v1, v11

    const-wide/32 v5, 0xea60

    div-long/2addr v1, v5

    long-to-int v1, v1

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, " \u062f\u0642\u064a\u0642\u0629 \u0645\u0646 \u063a\u064a\u0631 \u0623\u064a \u062a\u0634\u063a\u064a\u0644 \u2014 \u064a\u0639\u0646\u064a \u0643\u0627\u0646 \u0645\u0648\u0642\u0648\u0641\n"

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_c
    const-string v1, "\u0627\u0644\u062e\u062f\u0645\u0629 \u0627\u0644\u0623\u0645\u0627\u0645\u064a\u0629: "

    .line 174
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    sget-boolean v1, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    if-eqz v1, :cond_d

    const-string v1, "\u0634\u063a\u0627\u0644\u0629 \u2713"

    goto :goto_8

    :cond_d
    const-string v1, "\u0645\u0634 \u0634\u063a\u0627\u0644\u0629 \u2717"

    :goto_8
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "\n\u0634\u0628\u0643\u0629 \u0627\u0644\u0623\u0645\u0627\u0646 (\u0648\u0638\u064a\u0641\u0629 \u0643\u0644 \u0661\u0665 \u062f): "

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 175
    iget-object v1, v0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Jobs;->isScheduled(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_e

    const-string v1, "\u0645\u0633\u062c\u0651\u0644\u0629 \u2713"

    goto :goto_9

    :cond_e
    const-string v1, "\u0645\u0634 \u0645\u0633\u062c\u0651\u0644\u0629 \u2717"

    :goto_9
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    return-object v1
.end method

.method tick()V
    .locals 12

    .line 121
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Store;->lastFiredWall(Landroid/content/Context;)J

    move-result-wide v0

    .line 122
    iget-wide v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    const-wide/16 v4, 0x0

    cmp-long v6, v2, v4

    if-lez v6, :cond_3

    cmp-long v6, v0, v2

    const-string v7, " \u062b\u0627\u0646\u064a\u0629"

    const-wide/16 v8, 0x3e8

    if-ltz v6, :cond_0

    sub-long/2addr v0, v2

    .line 124
    div-long/2addr v0, v8

    invoke-static {v4, v5, v0, v1}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    .line 125
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    long-to-int v0, v0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "\u0648\u0635\u0644 \u2713 \u0628\u0639\u062f "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 126
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    const v1, -0xe494b1

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    .line 127
    iput-wide v4, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    goto :goto_1

    .line 128
    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    iget-wide v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testAt:J

    sub-long/2addr v0, v2

    const-wide/32 v10, 0x493e0

    cmp-long v0, v0, v10

    if-lez v0, :cond_1

    .line 129
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    const-string v1, "\u0645\u0627 \u0648\u0635\u0644\u0634 \u0628\u0639\u062f \u0665 \u062f\u0642\u0627\u064a\u0642 \u2717 \u2014 \u0627\u0644\u0645\u0646\u0628\u0647 \u0628\u064a\u0636\u064a\u0639"

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 130
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    const v1, -0x4cd9e2

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    goto :goto_1

    :cond_1
    const-wide/32 v0, 0xea60

    add-long/2addr v2, v0

    .line 132
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    sub-long/2addr v2, v0

    div-long/2addr v2, v8

    invoke-static {v4, v5, v2, v3}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    .line 133
    iget-object v2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    cmp-long v3, v0, v4

    if-lez v3, :cond_2

    long-to-int v0, v0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "\u0645\u0633\u062a\u0646\u064a\u2026 \u0628\u0627\u0642\u064a "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_0

    :cond_2
    const-string v0, "\u0627\u0644\u0648\u0642\u062a \u0639\u062f\u0651\u0649\u060c \u0645\u0633\u062a\u0646\u064a \u0648\u0635\u0648\u0644 \u0627\u0644\u0645\u0646\u0628\u0647\u2026"

    :goto_0
    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 134
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->testLine:Landroid/widget/TextView;

    const v1, -0xe0dbdf

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    .line 137
    :cond_3
    :goto_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->status:Landroid/widget/TextView;

    if-eqz v0, :cond_4

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->summary()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 138
    :cond_4
    sget-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    iget-boolean v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->lastRunning:Z

    if-eq v0, v1, :cond_5

    sget-boolean v0, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    iput-boolean v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen;->lastRunning:Z

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->redraw()V

    :cond_5
    return-void
.end method
