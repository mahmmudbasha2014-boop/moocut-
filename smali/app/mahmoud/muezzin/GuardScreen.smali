.class public Lapp/mahmoud/muezzin/GuardScreen;
.super Ljava/lang/Object;
.source "GuardScreen.java"


# static fields
.field static current:Lapp/mahmoud/muezzin/GuardScreen;


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field banner:Landroid/widget/TextView;

.field list:Landroid/widget/LinearLayout;

.field missing:I

.field final s:Lapp/mahmoud/muezzin/Store;

.field sub:Landroid/widget/TextView;

.field unknown:I


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 1

    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    .line 28
    iput v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    iput v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    .line 32
    iput-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    sput-object p0, Lapp/mahmoud/muezzin/GuardScreen;->current:Lapp/mahmoud/muezzin/GuardScreen;

    return-void
.end method

.method static openMiuiAutostart(Landroid/app/Activity;)Z
    .locals 3

    .line 205
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    const-string v1, "com.miui.securitycenter"

    const-string v2, "com.miui.permcenter.autostart.AutoStartManagementActivity"

    .line 206
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 207
    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 p0, 0x1

    return p0

    :catch_0
    const/4 p0, 0x0

    return p0
.end method

.method static openMiuiBattery(Landroid/app/Activity;)Z
    .locals 3

    .line 214
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    const-string v1, "com.miui.powerkeeper"

    const-string v2, "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"

    .line 215
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v1, "package_name"

    .line 216
    invoke-virtual {p0}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string v1, "package_label"

    const-string v2, "\u0635\u0644\u0627\u0648\u062a\u064a"

    .line 217
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 218
    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 p0, 0x1

    return p0

    :catch_0
    const/4 p0, 0x0

    return p0
.end method

.method static refreshIfShown()V
    .locals 2

    .line 36
    sget-object v0, Lapp/mahmoud/muezzin/GuardScreen;->current:Lapp/mahmoud/muezzin/GuardScreen;

    if-eqz v0, :cond_0

    .line 37
    iget-object v1, v0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    if-eqz v1, :cond_0

    :try_start_0
    invoke-virtual {v0}, Lapp/mahmoud/muezzin/GuardScreen;->redraw()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    :cond_0
    return-void
.end method


# virtual methods
.method build()Landroid/view/View;
    .locals 12

    .line 41
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 42
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646"

    const-string v3, "\u0643\u0644 \u0628\u0637\u0627\u0642\u0629 \u062a\u0641\u062a\u062d \u0625\u0639\u062f\u0627\u062f\u0647\u0627 \u00b7 \u0645\u0627 \u062a\u062a\u0641\u062a\u062d\u0634 \u063a\u064a\u0631 \u0644\u0645\u0627 \u062a\u0628\u0642\u0649 \u062e\u0636\u0631\u0627\u0621"

    invoke-static {v1, v2, v3}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 44
    new-instance v1, Landroid/widget/ScrollView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 45
    iget-object v2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/16 v3, 0xa

    .line 46
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0x1c

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/4 v6, 0x0

    invoke-virtual {v2, v6, v4, v6, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 47
    invoke-virtual {v1, v2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    const/high16 v4, 0x3f800000    # 1.0f

    const/4 v5, -0x1

    .line 48
    invoke-static {v5, v6, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v0, v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 50
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 51
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, ""

    const/high16 v8, 0x41b00000    # 22.0f

    const/4 v9, 0x1

    invoke-static {v4, v7, v8, v5, v9}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    iput-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->banner:Landroid/widget/TextView;

    const/16 v8, 0x11

    .line 52
    invoke-virtual {v4, v8}, Landroid/widget/TextView;->setGravity(I)V

    .line 53
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->banner:Landroid/widget/TextView;

    const/16 v10, 0xe

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-static {v10}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-virtual {v4, v6, v11, v6, v10}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 54
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->banner:Landroid/widget/TextView;

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 55
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v10, 0x41500000    # 13.0f

    const v11, -0x91898e

    invoke-static {v4, v7, v10, v11, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    iput-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->sub:Landroid/widget/TextView;

    .line 56
    invoke-virtual {v4, v8}, Landroid/widget/TextView;->setGravity(I)V

    .line 57
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->sub:Landroid/widget/TextView;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v4, v6, v7, v6, v6}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 58
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->sub:Landroid/widget/TextView;

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 59
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 60
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->stepsStrip()Landroid/view/View;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 62
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    iput-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    .line 63
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 65
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 66
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v7, 0x41700000    # 15.0f

    const v8, -0xe0dbdf

    const-string v10, "\u062c\u0631\u0651\u0628 \u062f\u0644\u0648\u0642\u062a\u064a"

    invoke-static {v4, v10, v7, v8, v9}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 67
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u0647\u064a\u0636\u0628\u0637 \u0645\u0646\u0628\u0647 \u062d\u0642\u064a\u0642\u064a \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629. \u0627\u0642\u0641\u0644 \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0627\u0633\u062a\u0646\u0649 \u0645\u0646 \u063a\u064a\u0631 \u0645\u0627 \u062a\u0641\u062a\u062d \u0627\u0644\u062a\u0637\u0628\u064a\u0642."

    const/high16 v8, 0x41400000    # 12.0f

    invoke-static {v4, v7, v8, v11, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 68
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u23f1 \u0627\u0636\u0628\u0637 \u0627\u062e\u062a\u0628\u0627\u0631 \u0628\u0639\u062f \u062f\u0642\u064a\u0642\u0629"

    const v8, -0xf0a5b6

    invoke-static {v4, v7, v8, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v4

    .line 69
    new-instance v7, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda11;

    invoke-direct {v7, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    invoke-virtual {v4, v7}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 73
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v8, -0x2

    invoke-direct {v7, v5, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v7, v6, v3, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v1, v4, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 74
    iget-object v3, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\ud83d\udccb \u0627\u0646\u0633\u062e \u0627\u0644\u062a\u0642\u0631\u064a\u0631"

    const v7, -0xe58098

    invoke-static {v3, v4, v7, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 75
    new-instance v4, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda12;

    invoke-direct {v4, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda12;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 76
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v4, v5, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v7, 0x8

    invoke-static {v4, v6, v7, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v1, v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 77
    iget-object v3, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\ud83d\udd0d \u0634\u0627\u0634\u0629 \u0627\u0644\u062a\u0634\u062e\u064a\u0635"

    const v9, -0x365dd9

    invoke-static {v3, v4, v9, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 78
    new-instance v4, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda13;

    invoke-direct {v4, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda13;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 79
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v4, v5, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v4, v6, v7, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v1, v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 80
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 82
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->redraw()V

    .line 85
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v2, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v3, 0x4b0

    invoke-virtual {v1, v2, v3, v4}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 86
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v2, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v2, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v3, 0xdac

    invoke-virtual {v1, v2, v3, v4}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    return-object v0
.end method

.method card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 7

    .line 253
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 254
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 255
    iget-object v2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v3, 0x41c00000    # 24.0f

    const v4, -0xe0dbdf

    const/4 v5, 0x0

    invoke-static {v2, p1, v3, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    .line 256
    invoke-virtual {v1, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 257
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p1

    const/16 v2, 0xa

    .line 258
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-virtual {p1, v2, v5, v5, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 259
    iget-object v2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v3, 0x41700000    # 15.0f

    const/4 v6, 0x1

    invoke-static {v2, p2, v3, v4, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 260
    iget-object p2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v2, 0x41300000    # 11.0f

    const v3, -0x91898e

    invoke-static {p2, p4, v2, v3, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 p2, -0x2

    const/high16 p4, 0x3f800000    # 1.0f

    .line 261
    invoke-static {v5, p2, p4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p2

    invoke-virtual {v1, p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    if-nez p3, :cond_0

    const-string p1, "\u203a"

    goto :goto_0

    .line 262
    :cond_0
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p1

    if-eqz p1, :cond_1

    const-string p1, "\u2713"

    goto :goto_0

    :cond_1
    const-string p1, "\u2717"

    .line 263
    :goto_0
    iget-object p2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-nez p3, :cond_2

    goto :goto_1

    :cond_2
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p4

    if-eqz p4, :cond_3

    const v3, -0xe494b1

    goto :goto_1

    :cond_3
    const v3, -0x4cd9e2

    :goto_1
    const/high16 p4, 0x41900000    # 18.0f

    invoke-static {p2, p1, p4, v3, v6}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v1, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 264
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    if-eqz p3, :cond_4

    .line 265
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p1

    if-nez p1, :cond_4

    iget p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    add-int/2addr p1, v6

    iput p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    .line 266
    :cond_4
    new-instance p1, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda0;

    invoke-direct {p1, p0, p5}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/GuardScreen;Ljava/lang/Runnable;)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 267
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method details()V
    .locals 6

    const-string v0, "package:"

    .line 310
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.APPLICATION_DETAILS_SETTINGS"

    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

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

.method synthetic lambda$build$0$app-mahmoud-muezzin-GuardScreen(Landroid/view/View;)V
    .locals 4

    .line 70
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const-wide/32 v2, 0xea60

    add-long/2addr v0, v2

    invoke-static {p1, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->scheduleTest(Landroid/content/Context;J)Z

    move-result p1

    .line 71
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-eqz p1, :cond_0

    const-string p1, "\u0627\u062a\u0638\u0628\u0637 \u2014 \u0627\u0642\u0641\u0644 \u0627\u0644\u0634\u0627\u0634\u0629 \u0648\u0627\u0633\u062a\u0646\u0649"

    goto :goto_0

    :cond_0
    const-string p1, "\u0641\u0634\u0644 \u0627\u0644\u0636\u0628\u0637"

    :goto_0
    const/4 v1, 0x1

    invoke-static {v0, p1, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$build$1$app-mahmoud-muezzin-GuardScreen(Landroid/view/View;)V
    .locals 0

    .line 75
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Report;->copy(Landroid/content/Context;)V

    return-void
.end method

.method synthetic lambda$build$2$app-mahmoud-muezzin-GuardScreen(Landroid/view/View;)V
    .locals 1

    .line 78
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/DiagnoseScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->build()Landroid/view/View;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$card$12$app-mahmoud-muezzin-GuardScreen(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 2

    .line 266
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance p2, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {p2, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v0, 0x320

    invoke-virtual {p1, p2, v0, v1}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$redraw$10$app-mahmoud-muezzin-GuardScreen(Landroid/view/View;)V
    .locals 2

    .line 181
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    const-string v0, "lock"

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/Store;->setGuardDone(Ljava/lang/String;)V

    .line 182
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "\u0645\u0646 \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u062a\u0637\u0628\u064a\u0642\u0627\u062a \u0627\u0644\u0623\u062e\u064a\u0631\u0629: \u0627\u0633\u062d\u0628 \u0628\u0637\u0627\u0642\u0629 \u0635\u0644\u0627\u0648\u062a\u064a \u0644\u062a\u062d\u062a \u0644\u062d\u062f \u0645\u0627 \u062a\u0638\u0647\u0631 \ud83d\udd12"

    const/4 v1, 0x1

    invoke-static {p1, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    .line 183
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->redraw()V

    return-void
.end method

.method synthetic lambda$redraw$11$app-mahmoud-muezzin-GuardScreen()V
    .locals 4

    .line 190
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/Store;->setKeepAlive(Z)V

    .line 191
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/KeepAliveService;->refresh(Landroid/content/Context;)V

    .line 192
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0634\u063a\u0651\u0644\u062a\u0647\u0627"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 193
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v1, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v2, 0x5dc

    invoke-virtual {v0, v1, v2, v3}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$redraw$3$app-mahmoud-muezzin-GuardScreen(Z)V
    .locals 3

    .line 0
    if-nez p1, :cond_1

    .line 110
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x21

    if-lt p1, v0, :cond_0

    .line 111
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "android.permission.POST_NOTIFICATIONS"

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x2

    invoke-virtual {p1, v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->requestPermissions([Ljava/lang/String;I)V

    .line 112
    :cond_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v1, 0x9c4

    invoke-virtual {p1, v0, v1, v2}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 113
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v1, 0x1388

    invoke-virtual {p1, v0, v1, v2}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void

    .line 117
    :cond_1
    :try_start_0
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.APP_NOTIFICATION_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v1, "android.provider.extra.APP_PACKAGE"

    iget-object v2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v2}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 118
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->details()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$4$app-mahmoud-muezzin-GuardScreen()V
    .locals 6

    .line 0
    const-string v0, "package:"

    .line 122
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"

    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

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

    .line 123
    :catch_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->details()V

    :goto_0
    return-void
.end method

.method synthetic lambda$redraw$5$app-mahmoud-muezzin-GuardScreen()V
    .locals 8

    .line 0
    const-string v0, "package:"

    .line 128
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v1

    const/4 v2, 0x1

    if-eqz v1, :cond_0

    const-string v1, "com.miui.powerkeeper"

    const-string v3, "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"

    invoke-virtual {p0, v1, v3, v2}, Lapp/mahmoud/muezzin/GuardScreen;->openClass(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v1

    goto :goto_0

    :cond_0
    const/4 v1, 0x0

    :goto_0
    if-nez v1, :cond_1

    .line 130
    :try_start_0
    iget-object v3, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v4, Landroid/content/Intent;

    const-string v5, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    iget-object v6, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v6}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v6

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    invoke-direct {v4, v5, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {v3, v4}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    :catch_0
    :cond_1
    move v2, v1

    :goto_1
    if-nez v2, :cond_2

    .line 133
    :try_start_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Landroid/content/Intent;

    const-string v2, "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"

    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    :cond_2
    return-void
.end method

.method synthetic lambda$redraw$6$app-mahmoud-muezzin-GuardScreen()V
    .locals 3

    .line 141
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"

    const/4 v1, 0x1

    const-string v2, "com.miui.powerkeeper"

    invoke-virtual {p0, v2, v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;->openClass(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v0

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    if-nez v0, :cond_1

    .line 142
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->details()V

    :cond_1
    return-void
.end method

.method synthetic lambda$redraw$7$app-mahmoud-muezzin-GuardScreen()V
    .locals 4

    .line 147
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 148
    :catchall_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0623\u0639\u062f\u062a \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 149
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    new-instance v1, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    const-wide/16 v2, 0x5dc

    invoke-virtual {v0, v1, v2, v3}, Landroid/widget/LinearLayout;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method synthetic lambda$redraw$8$app-mahmoud-muezzin-GuardScreen()V
    .locals 3

    .line 162
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0641\u0639\u0651\u0644 \u0635\u0644\u0627\u0648\u062a\u064a \u0641\u064a \u0627\u0644\u0642\u0627\u0626\u0645\u0629"

    const/4 v2, 0x1

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$redraw$9$app-mahmoud-muezzin-GuardScreen()V
    .locals 3

    .line 0
    const-string v0, "com.miui.permcenter.autostart.AutoStartManagementActivity"

    const/4 v1, 0x0

    const-string v2, "com.miui.securitycenter"

    .line 159
    invoke-virtual {p0, v2, v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;->openClass(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v0

    if-nez v0, :cond_0

    .line 160
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/GuardScreen;->details()V

    .line 161
    :cond_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    const-string v1, "auto"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/Store;->setGuardDone(Ljava/lang/String;)V

    .line 162
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v1, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda10;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->runOnUiThread(Ljava/lang/Runnable;)V

    return-void
.end method

.method lockArt()Landroid/view/View;
    .locals 11

    .line 272
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0xa

    .line 273
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v0, v3, v2, v3, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/16 v2, 0x11

    .line 274
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 275
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v4

    const v5, -0xc1223

    const/16 v6, 0xe

    const v7, -0x12192a

    const/4 v8, 0x1

    .line 276
    invoke-static {v5, v6, v7, v8}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 277
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/16 v7, 0x8

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v4, v5, v9, v10, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 278
    iget-object v5, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\ud83d\udd4c"

    const/high16 v9, 0x41b00000    # 22.0f

    const v10, -0xe0dbdf

    invoke-static {v5, v7, v9, v10, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v5

    .line 279
    invoke-virtual {v5, v2}, Landroid/widget/TextView;->setGravity(I)V

    .line 280
    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 281
    iget-object v5, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u0635\u0644\u0627\u0648\u062a\u064a"

    const/high16 v9, 0x41200000    # 10.0f

    invoke-static {v5, v7, v9, v10, v8}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v5

    .line 282
    invoke-virtual {v5, v2}, Landroid/widget/TextView;->setGravity(I)V

    .line 283
    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 284
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 285
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v5, -0x91898e

    const-string v7, "\u2190"

    const/high16 v9, 0x41a00000    # 20.0f

    invoke-static {v4, v7, v9, v5, v8}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    .line 286
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v4, v5, v3, v7, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 287
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 288
    iget-object v4, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v4

    const v5, -0x365dd9

    .line 289
    invoke-static {v5, v6, v3, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v5, 0xc

    .line 290
    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {v4, v6, v7, v5, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 291
    iget-object v1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v5, "\ud83d\udd12"

    const v6, -0xfbdfe4

    invoke-static {v1, v5, v9, v6, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 292
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setGravity(I)V

    .line 293
    invoke-virtual {v4, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 294
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method openClass(Ljava/lang/String;Ljava/lang/String;Z)Z
    .locals 1

    .line 300
    :try_start_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 301
    invoke-virtual {v0, p1, p2}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    if-eqz p3, :cond_0

    const-string p1, "package_name"

    .line 302
    iget-object p2, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p2}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object p2

    invoke-virtual {v0, p1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p1, "package_label"

    const-string p2, "\u0635\u0644\u0627\u0648\u062a\u064a"

    invoke-virtual {v0, p1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    :cond_0
    const/high16 p1, 0x10000000

    .line 303
    invoke-virtual {v0, p1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 304
    iget-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    const/4 p1, 0x1

    return p1

    :catchall_0
    const/4 p1, 0x0

    return p1
.end method

.method redraw()V
    .locals 16

    move-object/from16 v6, p0

    .line 91
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    if-nez v0, :cond_0

    return-void

    .line 92
    :cond_0
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    const/4 v7, 0x0

    .line 93
    iput v7, v6, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    iput v7, v6, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    .line 94
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "notification"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/NotificationManager;

    .line 95
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "power"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/PowerManager;

    .line 96
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "alarm"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    .line 98
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Report;->notifications(Landroid/content/Context;)Z

    move-result v0

    .line 99
    iget-object v1, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Report;->notifPermission(Landroid/content/Context;)Z

    move-result v1

    .line 100
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Report;->exactAlarms(Landroid/content/Context;)Z

    move-result v8

    .line 101
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Report;->batteryFree(Landroid/content/Context;)Z

    move-result v9

    .line 102
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Report;->bgRestricted(Landroid/content/Context;)Z

    move-result v10

    .line 103
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Report;->alarmHeld(Landroid/content/Context;)Z

    move-result v11

    .line 104
    sget-boolean v12, Lapp/mahmoud/muezzin/KeepAliveService;->running:Z

    const-string v2, "\ud83d\udd14"

    const-string v3, "\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    const/4 v13, 0x1

    if-eqz v0, :cond_1

    if-eqz v1, :cond_1

    move v4, v13

    goto :goto_0

    :cond_1
    move v4, v7

    .line 106
    :goto_0
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v4

    const-string v14, "\u0645\u0633\u0645\u0648\u062d\u0629"

    if-nez v1, :cond_2

    const-string v0, "\u0645\u0631\u0641\u0648\u0636 \u2014 \u0627\u0636\u063a\u0637 \u0648\u0627\u0633\u0645\u062d \u0628\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    :goto_1
    move-object v5, v0

    goto :goto_2

    :cond_2
    if-eqz v0, :cond_3

    move-object v5, v14

    goto :goto_2

    :cond_3
    const-string v0, "\u0645\u0642\u0641\u0648\u0644\u0629 \u2014 \u0645\u0646 \u063a\u064a\u0631\u0647\u0627 \u0645\u0641\u064a\u0634 \u062a\u0646\u0628\u064a\u0647 \u0644\u0644\u0635\u0644\u0627\u0629"

    goto :goto_1

    .line 108
    :goto_2
    new-instance v15, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;

    invoke-direct {v15, v6, v1}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/GuardScreen;Z)V

    move-object/from16 v0, p0

    move-object v1, v2

    move-object v2, v3

    move-object v3, v4

    move-object v4, v5

    move-object v5, v15

    .line 106
    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    const-string v1, "\u23f0"

    const-string v2, "\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u0627\u0644\u062f\u0642\u064a\u0642\u0629"

    .line 121
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    if-eqz v8, :cond_4

    move-object v4, v14

    goto :goto_3

    :cond_4
    const-string v0, "\u0645\u0642\u0641\u0648\u0644\u0629 \u2014 \u0627\u0644\u0645\u0646\u0628\u0647 \u064a\u0628\u0642\u0649 \u063a\u064a\u0631 \u062f\u0642\u064a\u0642 \u0648\u0645\u0645\u0643\u0646 \u064a\u062a\u0623\u062e\u0631"

    move-object v4, v0

    :goto_3
    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda2;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    const-string v1, "\ud83d\udd0b"

    const-string v2, "\u0627\u0644\u0628\u0637\u0627\u0631\u064a\u0629: \u0628\u062f\u0648\u0646 \u0642\u064a\u0648\u062f"

    .line 126
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    if-eqz v9, :cond_5

    const-string v0, "\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0645\u0633\u062a\u062b\u0646\u0649"

    goto :goto_4

    :cond_5
    const-string v0, "\u0645\u0642\u064a\u0651\u062f \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0628\u064a\u0648\u0642\u0641 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    :goto_4
    move-object v4, v0

    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda3;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    const-string v1, "\u26d4"

    const-string v2, "\u0645\u0634 \u0645\u0642\u064a\u0651\u062f \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    xor-int/lit8 v0, v10, 0x1

    .line 138
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    if-eqz v10, :cond_6

    const-string v0, "\u0645\u0642\u064a\u0651\u062f \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0628\u064a\u0645\u0646\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u064a\u0634\u062a\u063a\u0644 \u0641\u064a \u0627\u0644\u062e\u0644\u0641\u064a\u0629. \u0627\u0636\u063a\u0637 \u0648\u0634\u064a\u0644 \u0627\u0644\u062a\u0642\u064a\u064a\u062f"

    goto :goto_5

    :cond_6
    const-string v0, "\u0645\u0634 \u0645\u0642\u064a\u0651\u062f"

    :goto_5
    move-object v4, v0

    .line 139
    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda4;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    .line 138
    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    const-string v1, "\ud83d\udccc"

    const-string v2, "\u0627\u0644\u0645\u0646\u0628\u0647 \u0645\u0633\u062c\u0651\u0644 \u0639\u0646\u062f \u0627\u0644\u0646\u0638\u0627\u0645"

    .line 145
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    if-eqz v11, :cond_7

    const-string v0, "\u0645\u0633\u062c\u0651\u0644 \u2014 \u0627\u0644\u0646\u0638\u0627\u0645 \u0634\u0627\u064a\u0644 \u0645\u0646\u0628\u0647 \u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u0642\u0627\u062f\u0645\u0629"

    goto :goto_6

    :cond_7
    const-string v0, "\u0645\u0634 \u0645\u0633\u062c\u0651\u0644 \u2014 \u0627\u0636\u063a\u0637 \u0644\u0625\u0639\u0627\u062f\u0629 \u0627\u0644\u062c\u062f\u0648\u0644\u0629"

    :goto_6
    move-object v4, v0

    .line 146
    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda5;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    .line 145
    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 152
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v0

    const v8, -0xe494b1

    if-eqz v0, :cond_f

    .line 153
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Report;->miuiAutostart(Landroid/content/Context;)Ljava/lang/Boolean;

    move-result-object v0

    if-nez v0, :cond_9

    .line 154
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    const-string v1, "auto"

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/Store;->guardDone(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_8

    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    goto :goto_7

    :cond_8
    const/4 v0, 0x0

    :cond_9
    :goto_7
    move-object v3, v0

    const-string v1, "\ud83d\ude80"

    const-string v2, "\u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a"

    if-nez v3, :cond_a

    const-string v0, "\u0645\u0634 \u0645\u0642\u0631\u0648\u0621 \u0628\u0631\u0645\u062c\u064a\u064b\u0627 \u0639\u0644\u0649 \u0634\u0627\u0648\u0645\u064a \u2014 \u0627\u0636\u063a\u0637 \u0648\u0641\u0639\u0651\u0644 \u0635\u0644\u0627\u0648\u062a\u064a \u0628\u0625\u064a\u062f\u0643\u060c \u0645\u0646 \u063a\u064a\u0631\u0647 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0634 \u0628\u064a\u0631\u062c\u0651\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    :goto_8
    move-object v4, v0

    goto :goto_9

    .line 158
    :cond_a
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_b

    const-string v0, "\u0645\u0641\u0639\u0651\u0644 \u2713 (\u0645\u0642\u0631\u0648\u0621 \u0645\u0646 \u0627\u0644\u0646\u0638\u0627\u0645)"

    goto :goto_8

    :cond_b
    const-string v0, "\u0645\u0642\u0641\u0648\u0644 \u2014 \u0645\u0646 \u063a\u064a\u0631\u0647 \u0627\u0644\u0646\u0638\u0627\u0645 \u0645\u0634 \u0628\u064a\u0631\u062c\u0651\u0639 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0628\u0639\u062f \u0645\u0627 \u064a\u0642\u0641\u0644\u0647"

    goto :goto_8

    :goto_9
    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda6;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    .line 155
    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 166
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 167
    iget-object v1, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 168
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\ud83d\udd12"

    const/high16 v4, 0x41d00000    # 26.0f

    const v5, -0xe0dbdf

    invoke-static {v2, v3, v4, v5, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    .line 169
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 170
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/16 v3, 0xa

    .line 171
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v2, v3, v7, v7, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 172
    iget-object v3, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0641\u064a \u0642\u0627\u0626\u0645\u0629 \u0627\u0644\u0645\u0647\u0627\u0645"

    const/high16 v9, 0x41700000    # 15.0f

    invoke-static {v3, v4, v9, v5, v13}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 173
    iget-object v3, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v4, v6, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    const-string v5, "lock"

    invoke-virtual {v4, v5}, Lapp/mahmoud/muezzin/Store;->guardDone(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_c

    const-string v4, "\u062a\u0645"

    goto :goto_a

    :cond_c
    const-string v4, "\u0627\u0633\u062d\u0628 \u0628\u0637\u0627\u0642\u0629 \u0635\u0644\u0627\u0648\u062a\u064a \u0644\u062a\u062d\u062a \u0648\u0627\u0642\u0641\u0644\u0647\u0627"

    :goto_a
    const/high16 v9, 0x41300000    # 11.0f

    const v10, -0x91898e

    invoke-static {v3, v4, v9, v10, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    .line 174
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v3, -0x2

    const/high16 v4, 0x3f800000    # 1.0f

    .line 175
    invoke-static {v7, v3, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v1, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 176
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v3, v6, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v3, v5}, Lapp/mahmoud/muezzin/Store;->guardDone(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_d

    const-string v3, "\u2713"

    goto :goto_b

    :cond_d
    const-string v3, "\u203a"

    :goto_b
    iget-object v4, v6, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v4, v5}, Lapp/mahmoud/muezzin/Store;->guardDone(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_e

    move v10, v8

    :cond_e
    const/high16 v4, 0x41900000    # 18.0f

    invoke-static {v2, v3, v4, v10, v13}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    .line 177
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 178
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 179
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/GuardScreen;->lockArt()Landroid/view/View;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 180
    new-instance v1, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda7;

    invoke-direct {v1, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 185
    iget-object v1, v6, Lapp/mahmoud/muezzin/GuardScreen;->list:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 186
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0, v5}, Lapp/mahmoud/muezzin/Store;->guardDone(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_f

    iget v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    add-int/2addr v0, v13

    iput v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    :cond_f
    const-string v1, "\ud83d\udee1"

    const-string v2, "\u0627\u0644\u062e\u062f\u0645\u0629 \u0627\u0644\u062f\u0627\u0626\u0645\u0629"

    .line 189
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    if-eqz v12, :cond_10

    const-string v0, "\u0634\u063a\u0627\u0644\u0629"

    goto :goto_c

    :cond_10
    const-string v0, "\u0645\u0634 \u0634\u063a\u0627\u0644\u0629 \u2014 \u0634\u063a\u0651\u0644\u0647\u0627 \u0645\u0646 \u0647\u0646\u0627"

    :goto_c
    move-object v4, v0

    new-instance v5, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda8;

    invoke-direct {v5, v6}, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda8;-><init>(Lapp/mahmoud/muezzin/GuardScreen;)V

    move-object/from16 v0, p0

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/GuardScreen;->card(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 196
    iget v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    if-nez v0, :cond_11

    iget v1, v6, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    if-nez v1, :cond_11

    move v1, v13

    goto :goto_d

    :cond_11
    move v1, v7

    .line 197
    :goto_d
    iget-object v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->banner:Landroid/widget/TextView;

    if-eqz v1, :cond_12

    const-string v0, "\u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u062d\u0645\u064a \u2713"

    goto :goto_e

    :cond_12
    iget v3, v6, Lapp/mahmoud/muezzin/GuardScreen;->unknown:I

    add-int v4, v0, v3

    if-ne v4, v13, :cond_13

    const-string v0, "\u0646\u0627\u0642\u0635 \u062e\u0637\u0648\u0629 \u0648\u0627\u062d\u062f\u0629"

    goto :goto_e

    :cond_13
    add-int/2addr v0, v3

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v4, "\u0646\u0627\u0642\u0635 "

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u062e\u0637\u0648\u0627\u062a"

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_e
    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 198
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->banner:Landroid/widget/TextView;

    if-eqz v1, :cond_14

    goto :goto_f

    :cond_14
    iget v2, v6, Lapp/mahmoud/muezzin/GuardScreen;->missing:I

    if-lez v2, :cond_15

    const v8, -0x4cd9e2

    goto :goto_f

    :cond_15
    const v8, -0x4f85ea

    :goto_f
    const/16 v2, 0x12

    invoke-static {v8, v2, v7, v7}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 199
    iget-object v0, v6, Lapp/mahmoud/muezzin/GuardScreen;->sub:Landroid/widget/TextView;

    if-eqz v1, :cond_16

    const-string v1, "\u0643\u0644 \u0627\u0644\u0644\u064a \u0645\u062d\u062a\u0627\u062c\u0647 \u0627\u0644\u0623\u0630\u0627\u0646 \u0634\u063a\u0651\u0627\u0644. \u0644\u0648 \u062d\u0635\u0644 \u0625\u0646 \u0623\u0630\u0627\u0646 \u0645\u0627 \u0631\u0646\u0651\u0634\u060c \u0627\u0641\u062a\u062d \u0627\u0644\u062a\u0634\u062e\u064a\u0635 \u0648\u0627\u0628\u0639\u062a \u0635\u0648\u0631\u0629."

    goto :goto_10

    :cond_16
    const-string v1, "\u0627\u0636\u063a\u0637 \u0643\u0644 \u0628\u0637\u0627\u0642\u0629 \u0648\u062e\u0644\u0651\u064a\u0647\u0627 \u062e\u0636\u0631\u0627\u0621 \u2014 \u0628\u0636\u063a\u0637\u0629 \u0648\u0627\u062d\u062f\u0629."

    :goto_10
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method stepsStrip()Landroid/view/View;
    .locals 14

    .line 225
    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0xc

    .line 226
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v3, 0x6

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/4 v5, 0x2

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-virtual {v0, v2, v4, v1, v6}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string v1, "\ud83d\udd14"

    const-string v2, "\u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a"

    const-string v4, "\u0661"

    .line 227
    filled-new-array {v4, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    const-string v2, "\ud83d\ude80"

    const-string v4, "\u0627\u0644\u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u062a\u0644\u0642\u0627\u0626\u064a"

    const-string v6, "\u0662"

    filled-new-array {v6, v2, v4}, [Ljava/lang/String;

    move-result-object v2

    const-string v4, "\ud83d\udd12"

    const-string v6, "\u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642"

    const-string v7, "\u0663"

    filled-new-array {v7, v4, v6}, [Ljava/lang/String;

    move-result-object v4

    filled-new-array {v1, v2, v4}, [[Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    move v4, v2

    :goto_0
    const/4 v6, 0x3

    if-ge v4, v6, :cond_1

    .line 229
    iget-object v6, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v6

    const/16 v7, 0x10

    const v8, -0x12192a

    const/4 v9, -0x1

    const/4 v10, 0x1

    .line 230
    invoke-static {v9, v7, v8, v10}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v7

    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 231
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    const/16 v8, 0xa

    invoke-static {v8}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-static {v8}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-virtual {v6, v7, v9, v11, v8}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 232
    invoke-virtual {v6, v10}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 233
    iget-object v7, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    aget-object v8, v1, v4

    aget-object v8, v8, v2

    const/high16 v9, 0x41300000    # 11.0f

    const v11, -0x365dd9

    invoke-static {v7, v8, v9, v11, v10}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v7

    const/16 v8, 0x11

    .line 234
    invoke-virtual {v7, v8}, Landroid/widget/TextView;->setGravity(I)V

    .line 235
    iget-object v9, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    aget-object v11, v1, v4

    aget-object v10, v11, v10

    const/high16 v11, 0x41b00000    # 22.0f

    const v12, -0xe0dbdf

    invoke-static {v9, v10, v11, v12, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v9

    .line 236
    invoke-virtual {v9, v8}, Landroid/widget/TextView;->setGravity(I)V

    .line 237
    iget-object v10, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    aget-object v11, v1, v4

    aget-object v11, v11, v5

    const/high16 v12, 0x41200000    # 10.0f

    const v13, -0x91898e

    invoke-static {v10, v11, v12, v13, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v10

    .line 238
    invoke-virtual {v10, v8}, Landroid/widget/TextView;->setGravity(I)V

    .line 239
    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 240
    invoke-virtual {v6, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 241
    invoke-virtual {v6, v10}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v7, -0x2

    const/high16 v8, 0x3f800000    # 1.0f

    .line 242
    invoke-static {v2, v7, v8}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v0, v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    if-ge v4, v5, :cond_0

    .line 244
    iget-object v6, p0, Lapp/mahmoud/muezzin/GuardScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v7, 0x41600000    # 14.0f

    const v8, -0x655c61

    const-string v9, "\u2190"

    invoke-static {v6, v9, v7, v8, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    const/4 v7, 0x4

    .line 245
    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v6, v8, v2, v7, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 246
    invoke-virtual {v0, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_0
    add-int/lit8 v4, v4, 0x1

    goto/16 :goto_0

    :cond_1
    return-object v0
.end method
