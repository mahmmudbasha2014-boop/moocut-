.class public Lapp/mahmoud/muezzin/AdhanActivity;
.super Landroid/app/Activity;
.source "AdhanActivity.java"


# instance fields
.field final h:Landroid/os/Handler;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 20
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 21
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/AdhanActivity;->h:Landroid/os/Handler;

    return-void
.end method


# virtual methods
.method synthetic lambda$onCreate$0$app-mahmoud-muezzin-AdhanActivity(Landroid/view/View;)V
    .locals 1

    .line 89
    :try_start_0
    new-instance p1, Landroid/content/Intent;

    const-class v0, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {p1, p0, v0}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v0, "stop"

    invoke-virtual {p1, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/AdhanActivity;->startService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 90
    :catchall_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/AdhanActivity;->finish()V

    return-void
.end method

.method synthetic lambda$onCreate$1$app-mahmoud-muezzin-AdhanActivity()V
    .locals 0

    .line 96
    :try_start_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/AdhanActivity;->finish()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 16

    move-object/from16 v1, p0

    .line 24
    invoke-super/range {p0 .. p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 25
    :try_start_0
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->init(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :catchall_0
    const/4 v2, 0x1

    .line 27
    :try_start_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1b

    if-lt v0, v3, :cond_0

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/AdhanActivity;->setShowWhenLocked(Z)V

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/AdhanActivity;->setTurnScreenOn(Z)V

    .line 28
    :cond_0
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/AdhanActivity;->getWindow()Landroid/view/Window;

    move-result-object v0

    const v3, 0x680080

    invoke-virtual {v0, v3}, Landroid/view/Window;->addFlags(I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 34
    :catchall_1
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/AdhanActivity;->getIntent()Landroid/content/Intent;

    move-result-object v0

    const-string v3, "prayer"

    const/4 v4, 0x0

    if-nez v0, :cond_1

    move v5, v4

    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {v0, v3, v4}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    move-result v5

    :goto_0
    const-string v6, "time"

    const-wide/16 v7, 0x0

    if-nez v0, :cond_2

    move-wide v9, v7

    goto :goto_1

    .line 36
    :cond_2
    invoke-virtual {v0, v6, v7, v8}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J

    move-result-wide v9

    :goto_1
    const/4 v0, 0x4

    .line 37
    invoke-static {v0, v5}, Ljava/lang/Math;->min(II)I

    move-result v0

    invoke-static {v4, v0}, Ljava/lang/Math;->max(II)I

    move-result v5

    .line 38
    new-instance v11, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v11, v1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 39
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    invoke-static {v1, v12, v13}, Lapp/mahmoud/muezzin/Store;->setLastFired(Landroid/content/Context;J)V

    .line 40
    sget-object v0, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v0, v0, v5

    new-instance v12, Ljava/lang/StringBuilder;

    const-string v13, "\u0634\u0627\u0634\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0641\u062a\u062d\u062a: "

    invoke-direct {v12, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v12, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 42
    :try_start_2
    invoke-virtual {v11, v5}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v0

    if-nez v0, :cond_5

    .line 46
    invoke-virtual {v11, v9, v10}, Lapp/mahmoud/muezzin/Store;->played(J)Z

    move-result v0

    if-nez v0, :cond_4

    .line 47
    invoke-virtual {v11, v9, v10}, Lapp/mahmoud/muezzin/Store;->claim(J)Z

    move-result v0

    if-eqz v0, :cond_3

    :goto_2
    move v0, v2

    goto :goto_3

    :cond_3
    cmp-long v0, v9, v7

    if-lez v0, :cond_4

    .line 48
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    sub-long/2addr v12, v9

    const-wide/32 v14, 0xafc8

    cmp-long v0, v12, v14

    if-lez v0, :cond_4

    invoke-virtual {v11, v9, v10}, Lapp/mahmoud/muezzin/Store;->attempts(J)I

    move-result v0

    const/4 v12, 0x3

    if-ge v0, v12, :cond_4

    goto :goto_2

    :cond_4
    move v0, v4

    :goto_3
    if-eqz v0, :cond_7

    .line 51
    new-instance v0, Landroid/content/Intent;

    const-class v12, Lapp/mahmoud/muezzin/AdhanService;

    invoke-direct {v0, v1, v12}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 52
    invoke-virtual {v0, v3, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    move-result-object v0

    const-string v3, "file"

    invoke-virtual {v11, v5}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v0, v3, v12}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0, v6, v9, v10}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    move-result-object v0

    .line 51
    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/AdhanActivity;->startForegroundService(Landroid/content/Intent;)Landroid/content/ComponentName;

    goto :goto_5

    .line 54
    :cond_5
    invoke-virtual {v11, v5}, Lapp/mahmoud/muezzin/Store;->mode(I)I

    move-result v0

    if-ne v0, v2, :cond_7

    cmp-long v0, v9, v7

    if-gtz v0, :cond_6

    move-wide v12, v7

    goto :goto_4

    .line 55
    :cond_6
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    sub-long/2addr v12, v9

    const-wide/32 v14, 0xea60

    div-long/2addr v12, v14

    invoke-static {v7, v8, v12, v13}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v12

    :goto_4
    invoke-static {v1, v5, v12, v13}, Lapp/mahmoud/muezzin/AdhanReceiver;->alert(Landroid/content/Context;IJ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    goto :goto_5

    :catchall_2
    move-exception v0

    .line 58
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v6, "\u0634\u0627\u0634\u0629 \u0627\u0644\u0623\u0630\u0627\u0646: \u062a\u0639\u0630\u0651\u0631 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0635\u0648\u062a "

    invoke-direct {v3, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 59
    :try_start_3
    invoke-virtual {v11, v5}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/DirectPlayer;->play(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 62
    :catchall_3
    :cond_7
    :goto_5
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const v3, -0xf4c2ca

    .line 63
    sget-object v6, Landroid/graphics/drawable/GradientDrawable$Orientation;->TOP_BOTTOM:Landroid/graphics/drawable/GradientDrawable$Orientation;

    const v11, -0xfbdfe4

    invoke-static {v11, v3, v6}, Lapp/mahmoud/muezzin/Ui;->grad(IILandroid/graphics/drawable/GradientDrawable$Orientation;)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 64
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setGravity(I)V

    const/16 v3, 0x18

    .line 65
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    const/16 v12, 0x3c

    invoke-static {v12}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v12

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v13, 0x28

    invoke-static {v13}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v14

    invoke-virtual {v0, v6, v12, v3, v14}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/high16 v3, 0x41f00000    # 30.0f

    .line 67
    sget-object v6, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const-string v12, "\ufdfd"

    const v14, -0xc2d86

    invoke-static {v1, v12, v3, v14, v6}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    const/16 v6, 0x11

    .line 68
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setGravity(I)V

    .line 69
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const v3, -0x301924

    .line 70
    sget-object v12, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const-string v15, "\u062d\u0627\u0646 \u0627\u0644\u0622\u0646 \u0645\u0648\u0639\u062f \u0635\u0644\u0627\u0629"

    const/high16 v13, 0x41d00000    # 26.0f

    invoke-static {v1, v15, v13, v3, v12}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    .line 71
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v12, 0x12

    .line 72
    invoke-static {v12}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v12

    const/4 v13, 0x6

    invoke-static {v13}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v13

    invoke-virtual {v3, v4, v12, v4, v13}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 73
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 74
    sget-object v3, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v3, v3, v5

    const/high16 v5, 0x42600000    # 56.0f

    sget-object v12, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/4 v13, -0x1

    invoke-static {v1, v3, v5, v13, v12}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    .line 75
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setGravity(I)V

    .line 76
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    cmp-long v3, v9, v7

    if-lez v3, :cond_8

    goto :goto_6

    .line 77
    :cond_8
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v9

    :goto_6
    invoke-static {v9, v10}, Lapp/mahmoud/muezzin/AdhanReceiver;->clock(J)Ljava/lang/String;

    move-result-object v3

    const/high16 v5, 0x41b00000    # 22.0f

    invoke-static {v1, v3, v5, v14, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v2

    .line 78
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v3, 0xa

    .line 79
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v2, v4, v3, v4, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 80
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const v2, -0x624b54

    .line 81
    sget-object v3, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const-string v5, "\u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0635\u0644\u0627\u0629 \u00b7 \u062d\u064a\u0651 \u0639\u0644\u0649 \u0627\u0644\u0641\u0644\u0627\u062d"

    const/high16 v7, 0x41a00000    # 20.0f

    invoke-static {v1, v5, v7, v2, v3}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    .line 82
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v3, 0x16

    .line 83
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {v2, v4, v3, v4, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 84
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v2, "\u0625\u064a\u0642\u0627\u0641 \u0627\u0644\u0623\u0630\u0627\u0646"

    const v3, -0x365dd9

    .line 86
    invoke-static {v1, v2, v3, v11}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 87
    invoke-virtual {v2, v7}, Landroid/widget/TextView;->setTextSize(F)V

    .line 88
    new-instance v3, Lapp/mahmoud/muezzin/AdhanActivity$$ExternalSyntheticLambda0;

    invoke-direct {v3, v1}, Lapp/mahmoud/muezzin/AdhanActivity$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/AdhanActivity;)V

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 92
    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v5, 0x40

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-direct {v3, v13, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v5, 0x28

    invoke-static {v3, v4, v5, v4, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v0, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 93
    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/AdhanActivity;->setContentView(Landroid/view/View;)V

    .line 96
    iget-object v0, v1, Lapp/mahmoud/muezzin/AdhanActivity;->h:Landroid/os/Handler;

    new-instance v2, Lapp/mahmoud/muezzin/AdhanActivity$$ExternalSyntheticLambda1;

    invoke-direct {v2, v1}, Lapp/mahmoud/muezzin/AdhanActivity$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/AdhanActivity;)V

    const-wide/32 v3, 0x75300

    invoke-virtual {v0, v2, v3, v4}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method protected onDestroy()V
    .locals 2

    .line 99
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanActivity;->h:Landroid/os/Handler;

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V

    return-void
.end method
