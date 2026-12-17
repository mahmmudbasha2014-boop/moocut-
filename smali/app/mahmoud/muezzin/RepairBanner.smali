.class public Lapp/mahmoud/muezzin/RepairBanner;
.super Ljava/lang/Object;
.source "RepairBanner.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;
    .locals 13

    .line 19
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 20
    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->repairPendingWall()J

    move-result-wide v1

    const-wide/16 v3, 0x0

    cmp-long v1, v1, v3

    if-gtz v1, :cond_0

    const/4 p0, 0x0

    return-object p0

    .line 21
    :cond_0
    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->clearRepairPending()V

    .line 23
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const v1, -0x85e0e6

    const/16 v2, 0x12

    const/4 v3, 0x0

    .line 24
    invoke-static {v1, v2, v3, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v4

    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const-string v4, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0643\u0627\u0646 \u0645\u0645\u0643\u0646 \u064a\u0641\u0648\u062a\u0643"

    const/high16 v5, 0x41700000    # 15.0f

    const/4 v6, -0x1

    const/4 v7, 0x1

    .line 26
    invoke-static {p0, v4, v5, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    .line 27
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 v4, 0x41400000    # 12.0f

    const v5, -0x9252a

    const-string v8, "\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0643\u0627\u0646 \u0645\u0642\u0641\u0648\u0644 \u0645\u0646 \u0627\u0644\u0646\u0638\u0627\u0645 \u0648\u0623\u0639\u062f\u0646\u0627 \u0636\u0628\u0637 \u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a."

    .line 28
    invoke-static {p0, v8, v4, v5, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    const/4 v5, 0x4

    .line 29
    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v4, v3, v5, v3, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 30
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 32
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v4

    const/16 v5, 0xa

    .line 33
    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v4, v3, v5, v3, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string v5, "\u0627\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0634\u0627\u0648\u0645\u064a"

    const/high16 v8, 0x41500000    # 13.0f

    .line 35
    invoke-static {p0, v5, v8, v1, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    const/16 v5, 0x11

    .line 36
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v9, 0xe

    .line 37
    invoke-static {v6, v9, v3, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 38
    invoke-static {v9}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v10, 0x9

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-static {v9}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v12

    invoke-virtual {v1, v3, v11, v9, v12}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 39
    new-instance v3, Lapp/mahmoud/muezzin/RepairBanner$$ExternalSyntheticLambda0;

    invoke-direct {v3, p0, v0}, Lapp/mahmoud/muezzin/RepairBanner$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/LinearLayout;)V

    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 49
    invoke-virtual {v4, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v1, "\u062a\u0645\u0627\u0645"

    .line 51
    invoke-static {p0, v1, v8, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p0

    .line 52
    invoke-virtual {p0, v5}, Landroid/widget/TextView;->setGravity(I)V

    .line 53
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {p0, v1, v3, v2, v5}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 54
    new-instance v1, Lapp/mahmoud/muezzin/RepairBanner$$ExternalSyntheticLambda1;

    invoke-direct {v1, v0}, Lapp/mahmoud/muezzin/RepairBanner$$ExternalSyntheticLambda1;-><init>(Landroid/widget/LinearLayout;)V

    invoke-virtual {p0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 55
    invoke-virtual {v4, p0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 57
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method static synthetic lambda$build$0(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/LinearLayout;Landroid/view/View;)V
    .locals 4

    const-string p2, "package:"

    .line 40
    invoke-static {p0}, Lapp/mahmoud/muezzin/GuardScreen;->openMiuiAutostart(Landroid/app/Activity;)Z

    move-result v0

    if-nez v0, :cond_0

    .line 41
    invoke-static {p0}, Lapp/mahmoud/muezzin/GuardScreen;->openMiuiBattery(Landroid/app/Activity;)Z

    move-result v0

    :cond_0
    if-nez v0, :cond_1

    .line 44
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.APPLICATION_DETAILS_SETTINGS"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p2

    invoke-direct {v0, v1, p2}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_1
    const/16 p0, 0x8

    .line 47
    invoke-virtual {p1, p0}, Landroid/widget/LinearLayout;->setVisibility(I)V

    return-void
.end method

.method static synthetic lambda$build$1(Landroid/widget/LinearLayout;Landroid/view/View;)V
    .locals 0

    const/16 p1, 0x8

    .line 54
    invoke-virtual {p0, p1}, Landroid/widget/LinearLayout;->setVisibility(I)V

    return-void
.end method
