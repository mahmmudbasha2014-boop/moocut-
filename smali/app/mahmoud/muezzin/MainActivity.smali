.class public Lapp/mahmoud/muezzin/MainActivity;
.super Landroid/app/Activity;
.source "MainActivity.java"


# static fields
.field static final TAB_ICONS:[Ljava/lang/String;

.field static final TAB_NAMES:[Ljava/lang/String;


# instance fields
.field content:Landroid/widget/FrameLayout;

.field cur:I

.field dots:[Landroid/view/View;

.field stack:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Landroid/view/View;",
            ">;"
        }
    .end annotation
.end field

.field store:Lapp/mahmoud/muezzin/Store;

.field tabs:[Landroid/widget/TextView;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    const-string v0, "\u0627\u0644\u0631\u0626\u064a\u0633\u064a\u0629"

    const-string v1, "\u0627\u0644\u0645\u0635\u062d\u0641"

    const-string v2, "\u0627\u0644\u062a\u0644\u0627\u0648\u0627\u062a"

    const-string v3, "\u0627\u0644\u0623\u0630\u0643\u0627\u0631"

    const-string v4, "\u0627\u0644\u0623\u062d\u0627\u062f\u064a\u062b"

    const-string v5, "\u0627\u0644\u0645\u0632\u064a\u062f"

    .line 25
    filled-new-array/range {v0 .. v5}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/MainActivity;->TAB_NAMES:[Ljava/lang/String;

    const-string v1, "\ud83d\udd4c"

    const-string v2, "\ud83d\udcd6"

    const-string v3, "\ud83c\udfa7"

    const-string v4, "\ud83d\udcff"

    const-string v5, "\ud83d\udcdc"

    const-string v6, "\u2630"

    .line 26
    filled-new-array/range {v1 .. v6}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/MainActivity;->TAB_ICONS:[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 18
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 20
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    const/4 v0, 0x6

    new-array v1, v0, [Landroid/widget/TextView;

    .line 21
    iput-object v1, p0, Lapp/mahmoud/muezzin/MainActivity;->tabs:[Landroid/widget/TextView;

    new-array v0, v0, [Landroid/view/View;

    .line 22
    iput-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->dots:[Landroid/view/View;

    const/4 v0, 0x0

    .line 23
    iput v0, p0, Lapp/mahmoud/muezzin/MainActivity;->cur:I

    return-void
.end method


# virtual methods
.method askPerms()V
    .locals 7

    const-string v0, "batt"

    const-string v1, "package:"

    .line 103
    :try_start_0
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1f

    if-lt v2, v3, :cond_0

    const-string v2, "alarm"

    .line 104
    invoke-virtual {p0, v2}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/app/AlarmManager;

    .line 105
    iget-object v3, p0, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/Store;->exactAskWall()J

    move-result-wide v3

    .line 106
    invoke-virtual {v2}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v2

    if-nez v2, :cond_0

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v5

    sub-long/2addr v5, v3

    const-wide/32 v2, 0x1499700

    cmp-long v2, v5, v2

    if-lez v2, :cond_0

    .line 107
    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    invoke-virtual {v2, v3, v4}, Lapp/mahmoud/muezzin/Store;->setExactAskWall(J)V

    .line 108
    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.settings.REQUEST_SCHEDULE_EXACT_ALARM"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v4

    invoke-direct {v2, v3, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v2}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    :try_start_1
    const-string v2, "power"

    .line 113
    invoke-virtual {p0, v2}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/os/PowerManager;

    .line 114
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/os/PowerManager;->isIgnoringBatteryOptimizations(Ljava/lang/String;)Z

    move-result v2

    if-nez v2, :cond_1

    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v2, v0}, Lapp/mahmoud/muezzin/Store;->asked(Ljava/lang/String;)Z

    move-result v2

    if-nez v2, :cond_1

    .line 115
    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v2, v0}, Lapp/mahmoud/muezzin/Store;->setAsked(Ljava/lang/String;)V

    .line 116
    new-instance v0, Landroid/content/Intent;

    const-string v2, "android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v1

    invoke-direct {v0, v2, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :catch_1
    :cond_1
    return-void
.end method

.method synthetic lambda$onCreate$0$app-mahmoud-muezzin-MainActivity(ILandroid/view/View;)V
    .locals 0

    .line 58
    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->showTab(I)V

    return-void
.end method

.method synthetic lambda$onCreate$1$app-mahmoud-muezzin-MainActivity()V
    .locals 0

    .line 90
    :try_start_0
    invoke-static {p0}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method public onBackPressed()V
    .locals 4

    .line 162
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    const/4 v1, 0x1

    if-le v0, v1, :cond_0

    .line 163
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v2

    sub-int/2addr v2, v1

    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 164
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->content:Landroid/widget/FrameLayout;

    invoke-virtual {v0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 165
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->content:Landroid/widget/FrameLayout;

    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    move-result v3

    sub-int/2addr v3, v1

    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/view/View;

    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    const/4 v3, -0x1

    invoke-direct {v2, v3, v3}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v1, v2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_0

    .line 166
    :cond_0
    iget v0, p0, Lapp/mahmoud/muezzin/MainActivity;->cur:I

    if-eqz v0, :cond_1

    const/4 v0, 0x0

    invoke-virtual {p0, v0}, Lapp/mahmoud/muezzin/MainActivity;->showTab(I)V

    goto :goto_0

    .line 167
    :cond_1
    invoke-super {p0}, Landroid/app/Activity;->onBackPressed()V

    :goto_0
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 16

    move-object/from16 v1, p0

    const-string v2, "diag"

    .line 29
    invoke-super/range {p0 .. p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 30
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->init(Landroid/content/Context;)V

    .line 31
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, v1, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    .line 32
    :try_start_0
    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->migrateAdhan()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    :catchall_0
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    const/4 v3, 0x1

    invoke-virtual {v0, v3}, Landroid/view/View;->setLayoutDirection(I)V

    .line 34
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v0

    const v4, -0xfbdfe4

    invoke-virtual {v0, v4}, Landroid/view/Window;->setStatusBarColor(I)V

    .line 35
    :try_start_1
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0, v4}, Landroid/view/Window;->setNavigationBarColor(I)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 36
    :catch_0
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const v5, -0x90b12

    .line 37
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    .line 38
    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->setFitsSystemWindows(Z)V

    .line 39
    new-instance v5, Landroid/widget/FrameLayout;

    invoke-direct {v5, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    iput-object v5, v1, Lapp/mahmoud/muezzin/MainActivity;->content:Landroid/widget/FrameLayout;

    const/4 v6, -0x1

    const/4 v7, 0x0

    const/high16 v8, 0x3f800000    # 1.0f

    .line 40
    invoke-static {v6, v7, v8}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v9

    invoke-virtual {v0, v5, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 41
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v5

    const v9, -0xf4c2ca

    .line 42
    sget-object v10, Landroid/graphics/drawable/GradientDrawable$Orientation;->BOTTOM_TOP:Landroid/graphics/drawable/GradientDrawable$Orientation;

    invoke-static {v4, v9, v10}, Lapp/mahmoud/muezzin/Ui;->grad(IILandroid/graphics/drawable/GradientDrawable$Orientation;)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v4

    invoke-virtual {v5, v4}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/4 v4, 0x4

    .line 43
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v10

    invoke-virtual {v5, v7, v9, v7, v10}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    move v9, v7

    :goto_0
    const/4 v10, 0x6

    const/4 v11, -0x2

    if-ge v9, v10, :cond_0

    .line 46
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v10

    .line 47
    invoke-virtual {v10, v3}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 48
    sget-object v12, Lapp/mahmoud/muezzin/MainActivity;->TAB_ICONS:[Ljava/lang/String;

    aget-object v12, v12, v9

    const/high16 v13, 0x41880000    # 17.0f

    const v14, -0x624b54

    invoke-static {v1, v12, v13, v14, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v12

    const/16 v13, 0x11

    .line 49
    invoke-virtual {v12, v13}, Landroid/widget/TextView;->setGravity(I)V

    .line 50
    sget-object v15, Lapp/mahmoud/muezzin/MainActivity;->TAB_NAMES:[Ljava/lang/String;

    aget-object v15, v15, v9

    const/high16 v3, 0x41200000    # 10.0f

    invoke-static {v1, v15, v3, v14, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    .line 51
    invoke-virtual {v3, v13}, Landroid/widget/TextView;->setGravity(I)V

    .line 52
    new-instance v13, Landroid/view/View;

    invoke-direct {v13, v1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const v14, -0xc2d86

    const/4 v15, 0x3

    .line 53
    invoke-static {v14, v15, v7, v7}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v14

    invoke-virtual {v13, v14}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 54
    invoke-virtual {v13, v4}, Landroid/view/View;->setVisibility(I)V

    .line 55
    invoke-virtual {v10, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 56
    invoke-virtual {v10, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 57
    new-instance v12, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v14, 0x5

    invoke-static {v14}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v15

    invoke-static {v14}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v14

    invoke-direct {v12, v15, v14}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v10, v13, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 58
    new-instance v12, Lapp/mahmoud/muezzin/MainActivity$$ExternalSyntheticLambda0;

    invoke-direct {v12, v1, v9}, Lapp/mahmoud/muezzin/MainActivity$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/MainActivity;I)V

    invoke-virtual {v10, v12}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 59
    iget-object v12, v1, Lapp/mahmoud/muezzin/MainActivity;->tabs:[Landroid/widget/TextView;

    aput-object v3, v12, v9

    .line 60
    iget-object v3, v1, Lapp/mahmoud/muezzin/MainActivity;->dots:[Landroid/view/View;

    aput-object v13, v3, v9

    .line 61
    invoke-static {v7, v11, v8}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v5, v10, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v9, v9, 0x1

    const/4 v3, 0x1

    goto :goto_0

    :cond_0
    const/4 v3, 0x0

    .line 63
    invoke-static {v6, v11, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v0, v5, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 64
    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->setContentView(Landroid/view/View;)V

    .line 65
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x21

    if-lt v0, v3, :cond_1

    const-string v0, "android.permission.POST_NOTIFICATIONS"

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->checkSelfPermission(Ljava/lang/String;)I

    move-result v3

    if-eqz v3, :cond_1

    .line 66
    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v0

    const/4 v3, 0x1

    invoke-virtual {v1, v0, v3}, Lapp/mahmoud/muezzin/MainActivity;->requestPermissions([Ljava/lang/String;I)V

    .line 67
    :cond_1
    :try_start_2
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/PowerWatcher;->start(Landroid/content/Context;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 68
    :catchall_1
    :try_start_3
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Jobs;->schedule(Landroid/content/Context;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 69
    :catchall_2
    :try_start_4
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    goto :goto_1

    :catchall_3
    move-exception v0

    move-object v3, v0

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v4, "\u062e\u0637\u0623 \u0627\u0644\u062c\u062f\u0648\u0644\u0629 \u0639\u0646\u062f \u0627\u0644\u0641\u062a\u062d: "

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v1, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    .line 70
    :goto_1
    invoke-virtual {v1, v7}, Lapp/mahmoud/muezzin/MainActivity;->showTab(I)V

    .line 71
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->askPerms()V

    .line 73
    :try_start_5
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/MainActivity;->getIntent()Landroid/content/Intent;

    move-result-object v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    const-string v3, "screen"

    if-eqz v0, :cond_3

    .line 74
    :try_start_6
    invoke-virtual {v0, v2, v7}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    move-result v4

    if-nez v4, :cond_2

    invoke-virtual {v0, v3}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_3

    .line 75
    :cond_2
    new-instance v0, Lapp/mahmoud/muezzin/DiagnoseScreen;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/DiagnoseScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/DiagnoseScreen;->build()Landroid/view/View;

    move-result-object v0

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    :cond_3
    if-eqz v0, :cond_4

    const-string v2, "guard"

    .line 76
    invoke-virtual {v0, v3}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_4

    .line 77
    new-instance v0, Lapp/mahmoud/muezzin/GuardScreen;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/GuardScreen;->build()Landroid/view/View;

    move-result-object v0

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 78
    :cond_4
    iget-object v0, v1, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->guardSeen()Z

    move-result v0

    if-nez v0, :cond_5

    .line 80
    iget-object v0, v1, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->markGuardSeen()V

    .line 81
    new-instance v0, Lapp/mahmoud/muezzin/GuardScreen;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/GuardScreen;->build()Landroid/view/View;

    move-result-object v0

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    goto :goto_2

    .line 82
    :cond_5
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->isMiui()Z

    move-result v0

    if-eqz v0, :cond_6

    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Report;->miuiAutostart(Landroid/content/Context;)Ljava/lang/Boolean;

    move-result-object v0

    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    if-eq v0, v2, :cond_6

    .line 83
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    iget-object v0, v1, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->autoPromptWall()J

    move-result-wide v4

    sub-long/2addr v2, v4

    const-wide/32 v4, 0x240c8400

    cmp-long v0, v2, v4

    if-lez v0, :cond_6

    .line 86
    iget-object v0, v1, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-virtual {v0, v2, v3}, Lapp/mahmoud/muezzin/Store;->setAutoPromptWall(J)V

    .line 87
    new-instance v0, Lapp/mahmoud/muezzin/GuardScreen;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/GuardScreen;->build()Landroid/view/View;

    move-result-object v0

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 90
    :catchall_4
    :cond_6
    :goto_2
    new-instance v0, Ljava/lang/Thread;

    new-instance v2, Lapp/mahmoud/muezzin/MainActivity$$ExternalSyntheticLambda1;

    invoke-direct {v2, v1}, Lapp/mahmoud/muezzin/MainActivity$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-direct {v0, v2}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V

    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    return-void
.end method

.method protected onDestroy()V
    .locals 0

    .line 170
    invoke-static {}, Lapp/mahmoud/muezzin/ReciteScreen;->releasePlayer()V

    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V

    return-void
.end method

.method public onRequestPermissionsResult(I[Ljava/lang/String;[I)V
    .locals 1

    const-string v0, "\u0625\u0630\u0646 \u0627\u0644\u0625\u0634\u0639\u0627\u0631\u0627\u062a: "

    .line 94
    invoke-super {p0, p1, p2, p3}, Landroid/app/Activity;->onRequestPermissionsResult(I[Ljava/lang/String;[I)V

    .line 95
    :try_start_0
    array-length p1, p3

    if-lez p1, :cond_0

    const/4 p1, 0x0

    aget p1, p3, p1

    if-nez p1, :cond_0

    const-string p1, "\u0645\u0633\u0645\u0648\u062d"

    goto :goto_0

    :cond_0
    const-string p1, "\u0645\u0631\u0641\u0648\u0636"

    :goto_0
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    :catchall_0
    :try_start_1
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :catchall_1
    return-void
.end method

.method protected onResume()V
    .locals 6

    .line 122
    invoke-super {p0}, Landroid/app/Activity;->onResume()V

    .line 124
    :try_start_0
    invoke-static {}, Lapp/mahmoud/muezzin/GuardScreen;->refreshIfShown()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 125
    :catchall_0
    :try_start_1
    invoke-static {}, Lapp/mahmoud/muezzin/DiagnoseScreen;->refreshIfShown()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 126
    :catchall_1
    :try_start_2
    invoke-static {p0}, Lapp/mahmoud/muezzin/Scheduler;->scheduleAll(Landroid/content/Context;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    goto :goto_0

    :catchall_2
    move-exception v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u062e\u0637\u0623 \u0627\u0644\u062c\u062f\u0648\u0644\u0629: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p0, v0}, Lapp/mahmoud/muezzin/Store;->log(Landroid/content/Context;Ljava/lang/String;)V

    :goto_0
    const/16 v0, 0xa

    const/4 v1, 0x0

    .line 128
    :try_start_3
    invoke-static {p0, v0, v1}, Lapp/mahmoud/muezzin/Scheduler;->catchUp(Landroid/content/Context;IZ)I
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 132
    :catch_0
    :try_start_4
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    iget v0, p0, Lapp/mahmoud/muezzin/MainActivity;->cur:I

    if-nez v0, :cond_0

    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->store:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->repairPendingWall()J

    move-result-wide v2

    const-wide/16 v4, 0x0

    cmp-long v0, v2, v4

    if-lez v0, :cond_0

    invoke-virtual {p0, v1}, Lapp/mahmoud/muezzin/MainActivity;->showTab(I)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    :catchall_3
    :cond_0
    return-void
.end method

.method public push(Landroid/view/View;)V
    .locals 3

    .line 156
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 157
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->content:Landroid/widget/FrameLayout;

    invoke-virtual {v0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 158
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->content:Landroid/widget/FrameLayout;

    new-instance v1, Landroid/widget/FrameLayout$LayoutParams;

    const/4 v2, -0x1

    invoke-direct {v1, v2, v2}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, p1, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method public showTab(I)V
    .locals 5

    .line 137
    iput p1, p0, Lapp/mahmoud/muezzin/MainActivity;->cur:I

    const/4 v0, 0x0

    move v1, v0

    :goto_0
    const/4 v2, 0x6

    const/4 v3, 0x4

    if-ge v1, v2, :cond_2

    .line 139
    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->tabs:[Landroid/widget/TextView;

    aget-object v2, v2, v1

    if-ne v1, p1, :cond_0

    const v4, -0xc2d86

    goto :goto_1

    :cond_0
    const v4, -0x624b54

    :goto_1
    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setTextColor(I)V

    .line 140
    iget-object v2, p0, Lapp/mahmoud/muezzin/MainActivity;->dots:[Landroid/view/View;

    aget-object v2, v2, v1

    if-ne v1, p1, :cond_1

    move v3, v0

    :cond_1
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 142
    :cond_2
    iget-object v0, p0, Lapp/mahmoud/muezzin/MainActivity;->stack:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    if-eqz p1, :cond_7

    const/4 v0, 0x1

    if-eq p1, v0, :cond_6

    const/4 v0, 0x2

    if-eq p1, v0, :cond_5

    const/4 v0, 0x3

    if-eq p1, v0, :cond_4

    if-eq p1, v3, :cond_3

    .line 150
    new-instance p1, Lapp/mahmoud/muezzin/MoreScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/MoreScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/MoreScreen;->build()Landroid/view/View;

    move-result-object p1

    goto :goto_2

    .line 149
    :cond_3
    new-instance p1, Lapp/mahmoud/muezzin/HadithScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/HadithScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/HadithScreen;->list()Landroid/view/View;

    move-result-object p1

    goto :goto_2

    .line 148
    :cond_4
    new-instance p1, Lapp/mahmoud/muezzin/AdhkarScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/AdhkarScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/AdhkarScreen;->list()Landroid/view/View;

    move-result-object p1

    goto :goto_2

    .line 147
    :cond_5
    new-instance p1, Lapp/mahmoud/muezzin/ReciteScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/ReciteScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/ReciteScreen;->build()Landroid/view/View;

    move-result-object p1

    goto :goto_2

    .line 146
    :cond_6
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/QuranScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/QuranScreen;->list()Landroid/view/View;

    move-result-object p1

    goto :goto_2

    .line 145
    :cond_7
    new-instance p1, Lapp/mahmoud/muezzin/HomeScreen;

    invoke-direct {p1, p0}, Lapp/mahmoud/muezzin/HomeScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/HomeScreen;->build()Landroid/view/View;

    move-result-object p1

    .line 152
    :goto_2
    invoke-virtual {p0, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method
