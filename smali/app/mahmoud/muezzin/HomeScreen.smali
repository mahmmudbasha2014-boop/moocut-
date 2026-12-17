.class public Lapp/mahmoud/muezzin/HomeScreen;
.super Ljava/lang/Object;
.source "HomeScreen.java"


# static fields
.field static final AR_D:[Ljava/lang/String;

.field static final AR_M:[Ljava/lang/String;

.field static final H_M:[Ljava/lang/String;

.field static final WALL:[[I


# instance fields
.field final a:Lapp/mahmoud/muezzin/MainActivity;

.field dayKey:I

.field greg:Landroid/widget/TextView;

.field h:Landroid/os/Handler;

.field heroName:Landroid/widget/TextView;

.field hijri:Landroid/widget/TextView;

.field khatmaCard:Landroid/widget/LinearLayout;

.field loc:Landroid/widget/TextView;

.field nextTime:Landroid/widget/TextView;

.field ring:Lapp/mahmoud/muezzin/RingView;

.field final s:Lapp/mahmoud/muezzin/Store;

.field status:Landroid/widget/TextView;

.field sun:Landroid/widget/TextView;

.field tick:Ljava/lang/Runnable;

.field tileName:[Landroid/widget/TextView;

.field tileTime:[Landroid/widget/TextView;

.field tiles:[Landroid/widget/LinearLayout;

.field today:[J

.field tomorrow:[J

.field verseCard:Landroid/widget/LinearLayout;

.field wall:I

.field wallImg:Landroid/widget/ImageView;

.field yesterdayIsha:J


# direct methods
.method static constructor <clinit>()V
    .locals 13

    const-string v0, "\u064a\u0646\u0627\u064a\u0631"

    const-string v1, "\u0641\u0628\u0631\u0627\u064a\u0631"

    const-string v2, "\u0645\u0627\u0631\u0633"

    const-string v3, "\u0623\u0628\u0631\u064a\u0644"

    const-string v4, "\u0645\u0627\u064a\u0648"

    const-string v5, "\u064a\u0648\u0646\u064a\u0648"

    const-string v6, "\u064a\u0648\u0644\u064a\u0648"

    const-string v7, "\u0623\u063a\u0633\u0637\u0633"

    const-string v8, "\u0633\u0628\u062a\u0645\u0628\u0631"

    const-string v9, "\u0623\u0643\u062a\u0648\u0628\u0631"

    const-string v10, "\u0646\u0648\u0641\u0645\u0628\u0631"

    const-string v11, "\u062f\u064a\u0633\u0645\u0628\u0631"

    .line 44
    filled-new-array/range {v0 .. v11}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/HomeScreen;->AR_M:[Ljava/lang/String;

    const-string v1, "\u0627\u0644\u0623\u062d\u062f"

    const-string v2, "\u0627\u0644\u0627\u062b\u0646\u064a\u0646"

    const-string v3, "\u0627\u0644\u062b\u0644\u0627\u062b\u0627\u0621"

    const-string v4, "\u0627\u0644\u0623\u0631\u0628\u0639\u0627\u0621"

    const-string v5, "\u0627\u0644\u062e\u0645\u064a\u0633"

    const-string v6, "\u0627\u0644\u062c\u0645\u0639\u0629"

    const-string v7, "\u0627\u0644\u0633\u0628\u062a"

    .line 45
    filled-new-array/range {v1 .. v7}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/HomeScreen;->AR_D:[Ljava/lang/String;

    const-string v1, "\u0645\u062d\u0631\u0645"

    const-string v2, "\u0635\u0641\u0631"

    const-string v3, "\u0631\u0628\u064a\u0639 \u0627\u0644\u0623\u0648\u0644"

    const-string v4, "\u0631\u0628\u064a\u0639 \u0627\u0644\u0622\u062e\u0631"

    const-string v5, "\u062c\u0645\u0627\u062f\u0649 \u0627\u0644\u0623\u0648\u0644\u0649"

    const-string v6, "\u062c\u0645\u0627\u062f\u0649 \u0627\u0644\u0622\u062e\u0631\u0629"

    const-string v7, "\u0631\u062c\u0628"

    const-string v8, "\u0634\u0639\u0628\u0627\u0646"

    const-string v9, "\u0631\u0645\u0636\u0627\u0646"

    const-string v10, "\u0634\u0648\u0627\u0644"

    const-string v11, "\u0630\u0648 \u0627\u0644\u0642\u0639\u062f\u0629"

    const-string v12, "\u0630\u0648 \u0627\u0644\u062d\u062c\u0629"

    .line 46
    filled-new-array/range {v1 .. v12}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/HomeScreen;->H_M:[Ljava/lang/String;

    const/16 v0, 0xd

    const/16 v1, 0x1c

    .line 47
    filled-new-array {v0, v1}, [I

    move-result-object v2

    const/4 v0, 0x5

    const/16 v1, 0x5e

    filled-new-array {v1, v0}, [I

    move-result-object v3

    const/4 v0, 0x6

    filled-new-array {v1, v0}, [I

    move-result-object v4

    const/16 v0, 0x98

    const/4 v1, 0x2

    filled-new-array {v1, v0}, [I

    move-result-object v5

    const/16 v0, 0x41

    const/4 v6, 0x3

    filled-new-array {v0, v6}, [I

    move-result-object v0

    const/16 v7, 0x8b

    filled-new-array {v6, v7}, [I

    move-result-object v7

    const/16 v6, 0xba

    filled-new-array {v1, v6}, [I

    move-result-object v8

    const/16 v1, 0x14

    const/16 v6, 0x2e

    filled-new-array {v1, v6}, [I

    move-result-object v9

    const/16 v1, 0x27

    const/16 v6, 0x35

    filled-new-array {v1, v6}, [I

    move-result-object v10

    move-object v6, v0

    filled-new-array/range {v2 .. v10}, [[I

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/HomeScreen;->WALL:[[I

    return-void
.end method

.method constructor <init>(Lapp/mahmoud/muezzin/MainActivity;)V
    .locals 2

    .line 50
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x5

    new-array v1, v0, [Landroid/widget/LinearLayout;

    .line 36
    iput-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->tiles:[Landroid/widget/LinearLayout;

    new-array v1, v0, [Landroid/widget/TextView;

    .line 37
    iput-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->tileName:[Landroid/widget/TextView;

    new-array v0, v0, [Landroid/widget/TextView;

    iput-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->tileTime:[Landroid/widget/TextView;

    const/4 v0, -0x1

    .line 39
    iput v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->dayKey:I

    .line 40
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->h:Landroid/os/Handler;

    const/4 v0, 0x0

    .line 43
    iput v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->wall:I

    .line 50
    iput-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p1}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    return-void
.end method

.method static fmt(J)Ljava/lang/String;
    .locals 2

    .line 53
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/16 p0, 0xb

    .line 54
    invoke-virtual {v0, p0}, Ljava/util/Calendar;->get(I)I

    move-result p0

    const/16 p1, 0xc

    invoke-virtual {v0, p1}, Ljava/util/Calendar;->get(I)I

    move-result v0

    if-lt p0, p1, :cond_0

    const-string v1, "\u0645"

    goto :goto_0

    :cond_0
    const-string v1, "\u0635"

    .line 56
    :goto_0
    rem-int/2addr p0, p1

    if-nez p0, :cond_1

    goto :goto_1

    :cond_1
    move p1, p0

    .line 57
    :goto_1
    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->ar2(I)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p0, ":"

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p0, " "

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method


# virtual methods
.method build()Landroid/view/View;
    .locals 4

    .line 61
    new-instance v0, Landroid/widget/ScrollView;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v0, v1}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 62
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const/16 v2, 0x12

    .line 63
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v1, v3, v3, v3, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 64
    invoke-virtual {v0, v1}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 66
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/RepairBanner;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object v2

    if-eqz v2, :cond_0

    .line 67
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 68
    :cond_0
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->hero()Landroid/view/View;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 69
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->tilesRow()Landroid/view/View;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 70
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->statusStrip()Landroid/view/View;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 72
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    iput-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 73
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 74
    invoke-virtual {p0, v2}, Lapp/mahmoud/muezzin/HomeScreen;->fillHadith(Landroid/widget/LinearLayout;)V

    .line 75
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->wallpaperCard()Landroid/view/View;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 76
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    iput-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->khatmaCard:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 78
    new-instance v1, Lapp/mahmoud/muezzin/HomeScreen$1;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/HomeScreen$1;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v0, v1}, Landroid/widget/ScrollView;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    return-object v0
.end method

.method dailyIndex(II)I
    .locals 5

    .line 236
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    const/4 v1, 0x1

    .line 237
    invoke-virtual {v0, v1}, Ljava/util/Calendar;->get(I)I

    move-result v1

    int-to-long v1, v1

    const-wide/16 v3, 0x190

    mul-long/2addr v1, v3

    const/4 v3, 0x6

    invoke-virtual {v0, v3}, Ljava/util/Calendar;->get(I)I

    move-result v0

    int-to-long v3, v0

    add-long/2addr v1, v3

    const-wide v3, 0x9e3779b1L

    mul-long/2addr v1, v3

    int-to-long v3, p2

    add-long/2addr v1, v3

    int-to-long v3, p1

    .line 238
    rem-long/2addr v1, v3

    add-long/2addr v1, v3

    long-to-int p2, v1

    rem-int/2addr p2, p1

    return p2
.end method

.method drawStatus()V
    .locals 6

    .line 214
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    if-nez v0, :cond_0

    return-void

    :cond_0
    const/4 v0, 0x0

    .line 217
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "notification"

    invoke-virtual {v1, v2}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/NotificationManager;

    invoke-virtual {v1}, Landroid/app/NotificationManager;->areNotificationsEnabled()Z

    move-result v1

    .line 218
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1f

    const/4 v4, 0x1

    if-lt v2, v3, :cond_2

    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "alarm"

    invoke-virtual {v2, v3}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/app/AlarmManager;

    invoke-virtual {v2}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result v2

    if-eqz v2, :cond_1

    goto :goto_0

    :cond_1
    move v2, v0

    goto :goto_1

    :cond_2
    :goto_0
    move v2, v4

    .line 219
    :goto_1
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v5, "power"

    invoke-virtual {v3, v5}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/os/PowerManager;

    iget-object v5, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v5}, Lapp/mahmoud/muezzin/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Landroid/os/PowerManager;->isIgnoringBatteryOptimizations(Ljava/lang/String;)Z

    move-result v0

    xor-int/2addr v1, v4

    if-nez v2, :cond_3

    add-int/lit8 v1, v1, 0x1

    :cond_3
    if-nez v0, :cond_4

    add-int/lit8 v1, v1, 0x1

    :cond_4
    move v0, v1

    .line 223
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/Store;->keepAlive()Z

    move-result v1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    if-nez v1, :cond_5

    add-int/lit8 v0, v0, 0x1

    :catch_0
    :cond_5
    if-nez v0, :cond_6

    .line 226
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    const-string v1, "\u2713 \u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0645\u0643\u062a\u0645\u0644\u0629 \u00b7 \u0627\u0644\u062a\u0646\u0628\u064a\u0647\u0627\u062a \u0648\u0627\u0644\u0645\u0646\u0628\u0647\u0627\u062a \u062a\u0639\u0645\u0644"

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 227
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    const v1, -0xe494b1

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    goto :goto_2

    .line 229
    :cond_6
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "\u26a0 \u062d\u0645\u0627\u064a\u0629 \u0627\u0644\u0623\u0630\u0627\u0646 \u0646\u0627\u0642\u0635\u0629 ("

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ") \u00b7 \u0627\u0636\u063a\u0637 \u0644\u0644\u062a\u0641\u0639\u064a\u0644"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 230
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    const v1, -0x75a600

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    :goto_2
    return-void
.end method

.method fillHadith(Landroid/widget/LinearLayout;)V
    .locals 9

    .line 277
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u0627\u0644\u0623\u0631\u0628\u0639\u0648\u0646 \u0627\u0644\u0646\u0648\u0648\u064a\u0629"

    const-string v2, ""

    const-string v3, "nawawi"

    invoke-static {v0, v3, v1, v2}, Lapp/mahmoud/muezzin/Data;->book(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lapp/mahmoud/muezzin/Data$Book;

    move-result-object v0

    .line 278
    iget-object v1, v0, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v1

    const/4 v2, 0x3

    invoke-virtual {p0, v1, v2}, Lapp/mahmoud/muezzin/HomeScreen;->dailyIndex(II)I

    move-result v1

    .line 279
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    .line 280
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v4, -0x365dd9

    const/4 v5, 0x1

    const-string v6, "\ud83d\udcdc \u062d\u062f\u064a\u062b \u0627\u0644\u064a\u0648\u0645"

    const/high16 v7, 0x41500000    # 13.0f

    invoke-static {v3, v6, v7, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    const/high16 v4, 0x3f800000    # 1.0f

    const/4 v5, 0x0

    const/4 v6, -0x2

    invoke-static {v5, v6, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v2, v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 281
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v4, v0, Lapp/mahmoud/muezzin/Data$Book;->nums:Ljava/util/List;

    invoke-interface {v4, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "\u0627\u0644\u0623\u0631\u0628\u0639\u0648\u0646 \u0627\u0644\u0646\u0648\u0648\u064a\u0629 \u00b7 "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    const/high16 v7, 0x41400000    # 12.0f

    const v8, -0x91898e

    invoke-static {v3, v4, v7, v8, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 282
    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 283
    iget-object v2, v0, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    .line 284
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v3

    const/16 v4, 0x1a4

    if-le v3, v4, :cond_0

    invoke-virtual {v2, v5, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, "\u2026"

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    .line 285
    :cond_0
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v4, -0xe0dbdf

    sget-object v7, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const/high16 v8, 0x41980000    # 19.0f

    invoke-static {v3, v2, v8, v4, v7}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    const/16 v3, 0x8

    .line 286
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/4 v7, 0x6

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v2, v5, v4, v5, v7}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 287
    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 289
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\u0627\u0644\u062d\u062f\u064a\u062b \u0643\u0627\u0645\u0644\u0627\u064b"

    const v7, -0xf0a5b6

    const/4 v8, -0x1

    invoke-static {v2, v4, v7, v8}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 290
    new-instance v4, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda9;

    invoke-direct {v4, p0, v0, v1}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda9;-><init>(Lapp/mahmoud/muezzin/HomeScreen;Lapp/mahmoud/muezzin/Data$Book;I)V

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 291
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v0, v8, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v0, v5, v3, v5, v5}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v0

    invoke-virtual {p1, v2, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method fillKhatma()V
    .locals 13

    .line 369
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->khatmaCard:Landroid/widget/LinearLayout;

    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 370
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 v0, 0x1

    const/4 v1, 0x0

    move v2, v0

    move v3, v1

    :goto_0
    const/16 v4, 0x72

    if-gt v2, v4, :cond_1

    .line 372
    iget-object v4, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v4, v2}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result v4

    if-eqz v4, :cond_0

    sget-object v4, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v4, v4, v2

    add-int/2addr v3, v4

    :cond_0
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    :cond_1
    const/high16 v2, 0x42c80000    # 100.0f

    int-to-float v4, v3

    mul-float/2addr v4, v2

    .line 373
    sget v2, Lapp/mahmoud/muezzin/Data;->total:I

    int-to-float v2, v2

    div-float/2addr v4, v2

    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    move-result v2

    .line 374
    iget-object v4, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v4

    .line 375
    iget-object v5, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v6, "\ud83c\udf19 \u062e\u062a\u0645\u0629 \u0627\u0644\u0642\u0631\u0622\u0646"

    const/high16 v7, 0x41500000    # 13.0f

    const v8, -0x365dd9

    invoke-static {v5, v6, v7, v8, v0}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    const/4 v5, -0x2

    const/high16 v6, 0x3f800000    # 1.0f

    invoke-static {v1, v5, v6}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v4, v0, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 376
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v2

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v7

    new-instance v9, Ljava/lang/StringBuilder;

    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, "\u066a \u00b7 "

    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, " \u0622\u064a\u0629"

    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const/high16 v7, 0x41400000    # 12.0f

    const v9, -0x91898e

    invoke-static {v0, v2, v7, v9, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v4, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 377
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->khatmaCard:Landroid/widget/LinearLayout;

    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 378
    new-instance v0, Landroid/widget/ProgressBar;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v4, 0x0

    const v7, 0x1010078

    invoke-direct {v0, v2, v4, v7}, Landroid/widget/ProgressBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 379
    sget v2, Lapp/mahmoud/muezzin/Data;->total:I

    invoke-virtual {v0, v2}, Landroid/widget/ProgressBar;->setMax(I)V

    invoke-virtual {v0, v3}, Landroid/widget/ProgressBar;->setProgress(I)V

    .line 380
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->khatmaCard:Landroid/widget/LinearLayout;

    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v4, 0xa

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    const/4 v9, -0x1

    invoke-direct {v3, v9, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v3, v1, v4, v1, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v2, v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 381
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v0}, Lapp/mahmoud/muezzin/Store;->lastSurah()I

    move-result v0

    .line 382
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const v3, -0xf0a5b6

    const/4 v4, 0x4

    if-lez v0, :cond_2

    .line 384
    iget-object v7, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v10, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v10, v10, v0

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "\u062a\u0627\u0628\u0639 \u0627\u0644\u0642\u0631\u0627\u0621\u0629: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    invoke-static {v7, v10, v3, v9}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 385
    new-instance v7, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda1;

    invoke-direct {v7, p0, v0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda1;-><init>(Lapp/mahmoud/muezzin/HomeScreen;I)V

    invoke-virtual {v3, v7}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 386
    invoke-static {v1, v5, v6}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v0

    invoke-static {v0, v1, v1, v4, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v0

    invoke-virtual {v2, v3, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_1

    .line 388
    :cond_2
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u0627\u0628\u062f\u0623 \u0627\u0644\u0642\u0631\u0627\u0621\u0629"

    invoke-static {v0, v7, v3, v9}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v0

    .line 389
    new-instance v3, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda2;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda2;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 390
    invoke-static {v1, v5, v6}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-static {v3, v1, v1, v4, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v2, v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 392
    :goto_1
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u062e\u062a\u0645\u0629 \u062c\u062f\u064a\u062f\u0629"

    invoke-static {v0, v3, v8, v9}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v0

    .line 393
    new-instance v3, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda3;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 395
    invoke-static {v1, v5, v6}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-static {v3, v4, v1, v1, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v2, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 396
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->khatmaCard:Landroid/widget/LinearLayout;

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :catch_0
    return-void
.end method

.method fillVerse()V
    .locals 10

    .line 242
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    const v0, -0x91898e

    const/4 v1, 0x0

    .line 244
    :try_start_0
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V

    .line 245
    sget v2, Lapp/mahmoud/muezzin/Data;->total:I

    const/4 v3, 0x7

    invoke-virtual {p0, v2, v3}, Lapp/mahmoud/muezzin/HomeScreen;->dailyIndex(II)I

    move-result v2

    const/4 v3, 0x1

    move v4, v1

    move v5, v3

    move v6, v5

    :goto_0
    add-int/lit8 v7, v4, 0x1

    .line 249
    sget v8, Lapp/mahmoud/muezzin/Data;->total:I

    if-ge v4, v8, :cond_3

    move v8, v1

    move v4, v3

    :goto_1
    const/16 v9, 0x72

    if-gt v4, v9, :cond_1

    .line 252
    sget-object v9, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v9, v9, v4

    add-int/2addr v9, v8

    if-ge v2, v9, :cond_0

    sub-int v5, v2, v8

    add-int/2addr v5, v3

    move v6, v5

    move v5, v4

    goto :goto_2

    .line 253
    :cond_0
    sget-object v9, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v9, v9, v4

    add-int/2addr v8, v9

    add-int/lit8 v4, v4, 0x1

    goto :goto_1

    .line 255
    :cond_1
    :goto_2
    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/Data;->ayah(II)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v4

    const/16 v8, 0x96

    if-ge v4, v8, :cond_2

    goto :goto_3

    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 256
    sget v4, Lapp/mahmoud/muezzin/Data;->total:I

    rem-int/2addr v2, v4

    move v4, v7

    goto :goto_0

    .line 259
    :cond_3
    :goto_3
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    .line 260
    iget-object v4, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\ud83d\udcd6 \u0622\u064a\u0629 \u0627\u0644\u064a\u0648\u0645"

    const/high16 v8, 0x41500000    # 13.0f

    const v9, -0x365dd9

    invoke-static {v4, v7, v8, v9, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    const/high16 v4, 0x3f800000    # 1.0f

    const/4 v7, -0x2

    .line 261
    invoke-static {v1, v7, v4}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v2, v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 262
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v4, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v4, v4, v5

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    const-string v9, "\u0633\u0648\u0631\u0629 "

    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    const/high16 v8, 0x41400000    # 12.0f

    invoke-static {v3, v4, v8, v0, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 263
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    invoke-virtual {v3, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 264
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5, v6}, Lapp/mahmoud/muezzin/Data;->ayah(II)Ljava/lang/String;

    move-result-object v3

    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v4

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, " \ufd3f"

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v3, "\ufd3e"

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    sget-object v4, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    const/high16 v8, 0x41c00000    # 24.0f

    const v9, -0xe0dbdf

    invoke-static {v2, v3, v8, v9, v4}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    const/16 v3, 0x8

    .line 265
    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/4 v8, 0x6

    invoke-static {v8}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-virtual {v2, v1, v4, v1, v8}, Landroid/widget/TextView;->setPadding(IIII)V

    const/16 v4, 0x11

    .line 266
    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setGravity(I)V

    .line 267
    iget-object v4, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 268
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\u0642\u0631\u0627\u0621\u0629 \u0648\u062a\u062f\u0628\u0651\u0631"

    const v8, -0xf0a5b6

    const/4 v9, -0x1

    invoke-static {v2, v4, v8, v9}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 269
    new-instance v4, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda11;

    invoke-direct {v4, p0, v5, v6}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda11;-><init>(Lapp/mahmoud/muezzin/HomeScreen;II)V

    invoke-virtual {v2, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 270
    iget-object v4, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v5, v9, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-static {v5, v1, v3, v1, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v4, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_4

    .line 272
    :catch_0
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->verseCard:Landroid/widget/LinearLayout;

    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v4, "\u062c\u0627\u0631\u064d \u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0635\u062d\u0641\u2026"

    const/high16 v5, 0x41600000    # 14.0f

    invoke-static {v3, v4, v5, v0, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v2, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :goto_4
    return-void
.end method

.method hero()Landroid/view/View;
    .locals 16

    move-object/from16 v0, p0

    .line 86
    iget-object v1, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const v2, -0xfbdfe4

    const/16 v3, 0x1a

    const/4 v4, 0x0

    .line 87
    invoke-static {v2, v3, v4, v4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v2, 0x12

    .line 88
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v5, 0x10

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v1, v3, v6, v2, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 89
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x1

    const/4 v5, -0x2

    invoke-direct {v2, v3, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v6, 0xc

    const/4 v7, 0x6

    invoke-static {v2, v6, v6, v6, v7}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 90
    invoke-static {v1, v7}, Lapp/mahmoud/muezzin/Ui;->shadow(Landroid/view/View;I)V

    .line 92
    iget-object v2, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    .line 93
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v7, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v7}, Lapp/mahmoud/muezzin/Store;->city()Ljava/lang/String;

    move-result-object v7

    new-instance v8, Ljava/lang/StringBuilder;

    const-string v9, "\ud83d\udccd "

    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    const v8, 0x22ffffff

    const/high16 v9, 0x41300000    # 11.0f

    invoke-static {v6, v7, v8, v3, v9}, Lapp/mahmoud/muezzin/Ui;->pill(Landroid/content/Context;Ljava/lang/String;IIF)Landroid/widget/TextView;

    move-result-object v6

    iput-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->loc:Landroid/widget/TextView;

    .line 94
    new-instance v7, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda7;

    invoke-direct {v7, v0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda7;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v6, v7}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 95
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, ""

    const v8, -0x563844

    invoke-static {v6, v7, v9, v8, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    iput-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->hijri:Landroid/widget/TextView;

    const v10, 0x800005

    .line 96
    invoke-virtual {v6, v10}, Landroid/widget/TextView;->setGravity(I)V

    .line 97
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->loc:Landroid/widget/TextView;

    invoke-virtual {v2, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 98
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->hijri:Landroid/widget/TextView;

    const/high16 v10, 0x3f800000    # 1.0f

    invoke-static {v4, v5, v10}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v11

    invoke-virtual {v2, v6, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 99
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 101
    iget-object v2, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v2

    const/16 v6, 0xa

    .line 102
    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v11

    invoke-virtual {v2, v4, v11, v4, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 103
    new-instance v11, Lapp/mahmoud/muezzin/RingView;

    iget-object v12, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v11, v12}, Lapp/mahmoud/muezzin/RingView;-><init>(Landroid/content/Context;)V

    iput-object v11, v0, Lapp/mahmoud/muezzin/HomeScreen;->ring:Lapp/mahmoud/muezzin/RingView;

    const/4 v12, 0x0

    .line 104
    invoke-static {v5, v5, v12}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v12

    invoke-virtual {v2, v11, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 105
    iget-object v11, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v11}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v11

    .line 106
    invoke-static {v6}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-virtual {v11, v6, v4, v4, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 107
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v12, "\u0627\u0644\u0635\u0644\u0627\u0629 \u0627\u0644\u0642\u0627\u062f\u0645\u0629"

    const/high16 v13, 0x41400000    # 12.0f

    invoke-static {v6, v12, v13, v8, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    .line 108
    iget-object v12, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v14, -0xc2d86

    sget-object v15, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/high16 v10, 0x41d80000    # 27.0f

    invoke-static {v12, v7, v10, v14, v15}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v10

    iput-object v10, v0, Lapp/mahmoud/muezzin/HomeScreen;->heroName:Landroid/widget/TextView;

    .line 109
    iget-object v10, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v12, 0x41a80000    # 21.0f

    const/4 v14, 0x1

    invoke-static {v10, v7, v12, v3, v14}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v10

    iput-object v10, v0, Lapp/mahmoud/muezzin/HomeScreen;->nextTime:Landroid/widget/TextView;

    .line 110
    iget-object v10, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v10, v7, v9, v8, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v8

    iput-object v8, v0, Lapp/mahmoud/muezzin/HomeScreen;->greg:Landroid/widget/TextView;

    .line 111
    iget-object v8, v0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const v9, -0x23161d

    invoke-static {v8, v7, v13, v9, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v7

    iput-object v7, v0, Lapp/mahmoud/muezzin/HomeScreen;->sun:Landroid/widget/TextView;

    .line 112
    invoke-virtual {v11, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 113
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->heroName:Landroid/widget/TextView;

    invoke-virtual {v11, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 114
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->nextTime:Landroid/widget/TextView;

    invoke-virtual {v11, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 115
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->greg:Landroid/widget/TextView;

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v3, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v3, 0x8

    invoke-static {v7, v4, v3, v4, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v11, v6, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 116
    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->sun:Landroid/widget/TextView;

    invoke-virtual {v11, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 v3, 0x3f800000    # 1.0f

    .line 117
    invoke-static {v4, v5, v3}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v2, v11, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 118
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v1
.end method

.method synthetic lambda$fillHadith$4$app-mahmoud-muezzin-HomeScreen(Lapp/mahmoud/muezzin/Data$Book;ILandroid/view/View;)V
    .locals 2

    .line 290
    iget-object p3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/HadithScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v0, v1}, Lapp/mahmoud/muezzin/HadithScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0, p1, p2}, Lapp/mahmoud/muezzin/HadithScreen;->detail(Lapp/mahmoud/muezzin/Data$Book;I)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p3, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$fillKhatma$10$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 2

    .line 393
    new-instance p1, Landroid/app/AlertDialog$Builder;

    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, v0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v0, "\u062a\u0628\u062f\u0623 \u062e\u062a\u0645\u0629 \u062c\u062f\u064a\u062f\u0629 \u0648\u062a\u062a\u0635\u0641\u0651\u0631 \u0639\u0644\u0627\u0645\u0627\u062a \u0627\u0644\u0642\u0631\u0627\u0621\u0629\u061f"

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    new-instance v0, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda10;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda10;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    const-string v1, "\u0646\u0639\u0645"

    .line 394
    invoke-virtual {p1, v1, v0}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "\u0644\u0627"

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method synthetic lambda$fillKhatma$7$app-mahmoud-muezzin-HomeScreen(ILandroid/view/View;)V
    .locals 2

    .line 385
    iget-object p2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen;

    invoke-direct {v0, p2}, Lapp/mahmoud/muezzin/QuranScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/Store;->lastAyah()I

    move-result v1

    invoke-virtual {v0, p1, v1}, Lapp/mahmoud/muezzin/QuranScreen;->reader(II)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p2, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$fillKhatma$8$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 1

    .line 389
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->showTab(I)V

    return-void
.end method

.method synthetic lambda$fillKhatma$9$app-mahmoud-muezzin-HomeScreen(Landroid/content/DialogInterface;I)V
    .locals 0

    .line 394
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {p1}, Lapp/mahmoud/muezzin/Store;->resetKhatma()V

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->fillKhatma()V

    return-void
.end method

.method synthetic lambda$fillVerse$3$app-mahmoud-muezzin-HomeScreen(IILandroid/view/View;)V
    .locals 1

    .line 269
    iget-object p3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/QuranScreen;

    invoke-direct {v0, p3}, Lapp/mahmoud/muezzin/QuranScreen;-><init>(Lapp/mahmoud/muezzin/MainActivity;)V

    invoke-virtual {v0, p1, p2}, Lapp/mahmoud/muezzin/QuranScreen;->reader(II)Landroid/view/View;

    move-result-object p1

    invoke-virtual {p3, p1}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$hero$0$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 1

    .line 94
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    new-instance v0, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda6;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda6;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-static {p1, v0}, Lapp/mahmoud/muezzin/SettingsUi;->pickCity(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V

    return-void
.end method

.method synthetic lambda$statusStrip$2$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 1

    .line 155
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/SettingsUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$tilesRow$1$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 1

    .line 139
    iget-object p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/SettingsUi;->build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {p1, v0}, Lapp/mahmoud/muezzin/MainActivity;->push(Landroid/view/View;)V

    return-void
.end method

.method synthetic lambda$wallpaperCard$5$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 1

    .line 304
    iget p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wall:I

    add-int/lit8 p1, p1, 0x1

    sget-object v0, Lapp/mahmoud/muezzin/HomeScreen;->WALL:[[I

    array-length v0, v0

    rem-int/2addr p1, v0

    iput p1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wall:I

    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->showWall()V

    return-void
.end method

.method synthetic lambda$wallpaperCard$6$app-mahmoud-muezzin-HomeScreen(Landroid/view/View;)V
    .locals 0

    .line 306
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->shareWall()V

    return-void
.end method

.method makeWall(III)Landroid/graphics/Bitmap;
    .locals 24

    move/from16 v0, p2

    move-object/from16 v1, p0

    move/from16 v2, p3

    .line 318
    iget-object v3, v1, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Data;->loadQuran(Landroid/content/Context;)V

    .line 319
    sget-object v3, Lapp/mahmoud/muezzin/HomeScreen;->WALL:[[I

    aget-object v3, v3, p1

    const/4 v4, 0x0

    .line 320
    aget v5, v3, v4

    const/4 v6, 0x1

    aget v7, v3, v6

    invoke-static {v5, v7}, Lapp/mahmoud/muezzin/Data;->ayah(II)Ljava/lang/String;

    move-result-object v5

    aget v7, v3, v6

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v7

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, " \ufd3f"

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, "\ufd3e"

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    .line 321
    sget-object v7, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget v3, v3, v4

    aget-object v3, v7, v3

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "\u0633\u0648\u0631\u0629 "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    const v7, -0xfbdfe4

    const v8, -0xe58098

    .line 322
    filled-new-array {v7, v8}, [I

    move-result-object v9

    const v7, -0xf4d5c3

    const v8, -0xe08574

    filled-new-array {v7, v8}, [I

    move-result-object v10

    const v7, -0xf9d4da

    const v8, -0x7395e4

    filled-new-array {v7, v8}, [I

    move-result-object v11

    const v7, -0xf4c2ca

    const v8, -0xd16181

    filled-new-array {v7, v8}, [I

    move-result-object v12

    const v7, -0xefd7c1

    const v8, -0xf0a5b6

    filled-new-array {v7, v8}, [I

    move-result-object v13

    const v7, -0xe5e5ee

    const v8, -0x4675e4

    filled-new-array {v7, v8}, [I

    move-result-object v14

    filled-new-array/range {v9 .. v14}, [[I

    move-result-object v7

    .line 323
    rem-int/lit8 v8, p1, 0x6

    aget-object v7, v7, v8

    .line 324
    sget-object v8, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v0, v2, v8}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v8

    .line 325
    new-instance v15, Landroid/graphics/Canvas;

    invoke-direct {v15, v8}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 326
    new-instance v14, Landroid/graphics/Paint;

    invoke-direct {v14, v6}, Landroid/graphics/Paint;-><init>(I)V

    .line 327
    new-instance v9, Landroid/graphics/LinearGradient;

    const/16 v17, 0x0

    const/16 v18, 0x0

    int-to-float v0, v0

    int-to-float v13, v2

    aget v21, v7, v4

    aget v22, v7, v6

    sget-object v23, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    move-object/from16 v16, v9

    move/from16 v19, v0

    move/from16 v20, v13

    invoke-direct/range {v16 .. v23}, Landroid/graphics/LinearGradient;-><init>(FFFFIILandroid/graphics/Shader$TileMode;)V

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    const/4 v10, 0x0

    const/4 v11, 0x0

    move-object v9, v15

    move v12, v0

    move v7, v13

    move-object/from16 p1, v14

    .line 328
    invoke-virtual/range {v9 .. v14}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    const/4 v9, 0x0

    .line 329
    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 330
    sget-object v9, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    const/high16 v9, 0x43b40000    # 360.0f

    div-float v9, v0, v9

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    const v9, 0x22ffffff

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setColor(I)V

    const/high16 v9, 0x40a00000    # 5.0f

    div-float v13, v0, v9

    const/4 v12, 0x0

    move v11, v12

    :goto_0
    add-float v9, v7, v13

    cmpg-float v9, v11, v9

    if-gez v9, :cond_1

    move v10, v12

    :goto_1
    add-float v9, v0, v13

    cmpg-float v9, v10, v9

    if-gez v9, :cond_0

    .line 334
    invoke-virtual {v15}, Landroid/graphics/Canvas;->save()I

    invoke-virtual {v15, v10, v11}, Landroid/graphics/Canvas;->translate(FF)V

    neg-float v9, v13

    const/high16 v16, 0x40400000    # 3.0f

    div-float v17, v9, v16

    div-float v16, v13, v16

    move-object v9, v15

    move/from16 v18, v10

    move/from16 v10, v17

    move/from16 v19, v11

    move/from16 v11, v17

    move/from16 v12, v16

    move/from16 v20, v13

    move/from16 v13, v16

    move-object/from16 p1, v14

    .line 335
    invoke-virtual/range {v9 .. v14}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    const/high16 v9, 0x42340000    # 45.0f

    .line 336
    invoke-virtual {v15, v9}, Landroid/graphics/Canvas;->rotate(F)V

    move-object v9, v15

    invoke-virtual/range {v9 .. v14}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 337
    invoke-virtual {v15}, Landroid/graphics/Canvas;->restore()V

    add-float v10, v18, v20

    move/from16 v11, v19

    move/from16 v13, v20

    const/4 v12, 0x0

    goto :goto_1

    :cond_0
    move/from16 v19, v11

    move/from16 v20, v13

    move-object/from16 p1, v14

    add-float v11, v19, v20

    const/4 v12, 0x0

    goto :goto_0

    :cond_1
    move-object/from16 p1, v14

    .line 339
    sget-object v9, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    const/high16 v9, 0x42f00000    # 120.0f

    div-float v9, v0, v9

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    const v9, -0x33365dd9

    invoke-virtual {v14, v9}, Landroid/graphics/Paint;->setColor(I)V

    const v9, 0x3d4ccccd    # 0.05f

    mul-float v11, v0, v9

    const v9, 0x3f733333    # 0.95f

    mul-float v12, v0, v9

    sub-float v13, v7, v11

    move-object v9, v15

    move v10, v11

    .line 340
    invoke-virtual/range {v9 .. v14}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 341
    new-instance v9, Landroid/text/TextPaint;

    invoke-direct {v9, v6}, Landroid/text/TextPaint;-><init>(I)V

    .line 342
    sget-object v10, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    invoke-virtual {v9, v10}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    const/4 v10, -0x1

    invoke-virtual {v9, v10}, Landroid/text/TextPaint;->setColor(I)V

    const/high16 v10, 0x41500000    # 13.0f

    div-float v10, v0, v10

    invoke-virtual {v9, v10}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 343
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v10

    const v11, 0x3f47ae14    # 0.78f

    mul-float/2addr v11, v0

    float-to-int v11, v11

    invoke-static {v5, v4, v10, v9, v11}, Landroid/text/StaticLayout$Builder;->obtain(Ljava/lang/CharSequence;IILandroid/text/TextPaint;I)Landroid/text/StaticLayout$Builder;

    move-result-object v4

    sget-object v5, Landroid/text/Layout$Alignment;->ALIGN_CENTER:Landroid/text/Layout$Alignment;

    .line 344
    invoke-virtual {v4, v5}, Landroid/text/StaticLayout$Builder;->setAlignment(Landroid/text/Layout$Alignment;)Landroid/text/StaticLayout$Builder;

    move-result-object v4

    const/high16 v5, 0x3fc00000    # 1.5f

    const/4 v9, 0x0

    invoke-virtual {v4, v9, v5}, Landroid/text/StaticLayout$Builder;->setLineSpacing(FF)Landroid/text/StaticLayout$Builder;

    move-result-object v4

    invoke-virtual {v4}, Landroid/text/StaticLayout$Builder;->build()Landroid/text/StaticLayout;

    move-result-object v4

    .line 345
    invoke-virtual {v15}, Landroid/graphics/Canvas;->save()I

    const v5, 0x3de147ae    # 0.11f

    mul-float/2addr v5, v0

    invoke-virtual {v4}, Landroid/text/StaticLayout;->getHeight()I

    move-result v9

    sub-int/2addr v2, v9

    int-to-float v2, v2

    const/high16 v9, 0x40000000    # 2.0f

    div-float/2addr v2, v9

    const v10, 0x3cf5c28f    # 0.03f

    mul-float/2addr v10, v0

    sub-float/2addr v2, v10

    invoke-virtual {v15, v5, v2}, Landroid/graphics/Canvas;->translate(FF)V

    invoke-virtual {v4, v15}, Landroid/text/StaticLayout;->draw(Landroid/graphics/Canvas;)V

    invoke-virtual {v15}, Landroid/graphics/Canvas;->restore()V

    .line 346
    new-instance v2, Landroid/text/TextPaint;

    invoke-direct {v2, v6}, Landroid/text/TextPaint;-><init>(I)V

    .line 347
    sget-object v4, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    const v4, -0x163b96

    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setColor(I)V

    const/high16 v4, 0x41900000    # 18.0f

    div-float v4, v0, v4

    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setTextSize(F)V

    sget-object v4, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    div-float v4, v0, v9

    const v5, 0x3df5c28f    # 0.12f

    mul-float/2addr v0, v5

    sub-float v13, v7, v0

    .line 348
    invoke-virtual {v15, v3, v4, v13, v2}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    return-object v8
.end method

.method refreshAll()V
    .locals 1

    const/4 v0, -0x1

    .line 166
    iput v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->dayKey:I

    .line 167
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->update()V

    .line 168
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->fillVerse()V

    .line 169
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->fillKhatma()V

    return-void
.end method

.method shareWall()V
    .locals 8

    const-string v0, "image/png"

    const-string v1, "muezzin_"

    .line 354
    :try_start_0
    iget v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->wall:I

    const/16 v3, 0x438

    const/16 v4, 0x546

    invoke-virtual {p0, v2, v3, v4}, Lapp/mahmoud/muezzin/HomeScreen;->makeWall(III)Landroid/graphics/Bitmap;

    move-result-object v2

    .line 355
    new-instance v3, Landroid/content/ContentValues;

    invoke-direct {v3}, Landroid/content/ContentValues;-><init>()V

    const-string v4, "_display_name"

    .line 356
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v5

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v7, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v1, ".png"

    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v4, v1}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "mime_type"

    .line 357
    invoke-virtual {v3, v1, v0}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "relative_path"

    const-string v4, "Pictures/Muezzin"

    .line 358
    invoke-virtual {v3, v1, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 359
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v1}, Lapp/mahmoud/muezzin/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v1

    sget-object v4, Landroid/provider/MediaStore$Images$Media;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;

    invoke-virtual {v1, v4, v3}, Landroid/content/ContentResolver;->insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;

    move-result-object v1

    .line 360
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v3

    invoke-virtual {v3, v1}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;)Ljava/io/OutputStream;

    move-result-object v3

    .line 361
    sget-object v4, Landroid/graphics/Bitmap$CompressFormat;->PNG:Landroid/graphics/Bitmap$CompressFormat;

    const/16 v5, 0x64

    invoke-virtual {v2, v4, v5, v3}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z

    .line 362
    invoke-virtual {v3}, Ljava/io/OutputStream;->close()V

    .line 363
    new-instance v2, Landroid/content/Intent;

    const-string v3, "android.intent.action.SEND"

    invoke-direct {v2, v3}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    const-string v2, "android.intent.extra.STREAM"

    invoke-virtual {v0, v2, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    move-result-object v0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    move-result-object v0

    .line 364
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\u0645\u0634\u0627\u0631\u0643\u0629 \u0627\u0644\u062e\u0644\u0641\u064a\u0629"

    invoke-static {v0, v2}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v1, v0}, Lapp/mahmoud/muezzin/MainActivity;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 365
    :catch_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v1, "\u062a\u0639\u0630\u0631 \u062d\u0641\u0638 \u0627\u0644\u0635\u0648\u0631\u0629"

    const/4 v2, 0x0

    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :goto_0
    return-void
.end method

.method showWall()V
    .locals 4

    .line 314
    :try_start_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->wallImg:Landroid/widget/ImageView;

    iget v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wall:I

    const/16 v2, 0x21c

    const/16 v3, 0x2a3

    invoke-virtual {p0, v1, v2, v3}, Lapp/mahmoud/muezzin/HomeScreen;->makeWall(III)Landroid/graphics/Bitmap;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method startTick()V
    .locals 2

    .line 160
    new-instance v0, Lapp/mahmoud/muezzin/HomeScreen$2;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/HomeScreen$2;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    iput-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->tick:Ljava/lang/Runnable;

    .line 161
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->h:Landroid/os/Handler;

    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 162
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->h:Landroid/os/Handler;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->tick:Ljava/lang/Runnable;

    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method statusStrip()Landroid/view/View;
    .locals 8

    .line 147
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/4 v1, -0x1

    const/16 v2, 0x10

    const v3, -0x12192a

    const/4 v4, 0x1

    .line 148
    invoke-static {v1, v2, v3, v4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v2, 0xe

    .line 149
    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/16 v5, 0xb

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v0, v3, v6, v2, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 150
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x2

    invoke-direct {v2, v1, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v1, 0xc

    const/4 v5, 0x6

    invoke-static {v2, v1, v5, v1, v5}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 151
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, ""

    const/high16 v5, 0x41400000    # 12.0f

    const v6, -0xe0dbdf

    const/4 v7, 0x0

    invoke-static {v1, v2, v5, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    iput-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->status:Landroid/widget/TextView;

    const/high16 v2, 0x3f800000    # 1.0f

    .line 152
    invoke-static {v7, v3, v2}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 153
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v2, 0x41a00000    # 20.0f

    const v3, -0x91898e

    const-string v5, "\u2039"

    invoke-static {v1, v5, v2, v3, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    .line 154
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 155
    new-instance v1, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda0;

    invoke-direct {v1, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-object v0
.end method

.method tilesRow()Landroid/view/View;
    .locals 12

    .line 123
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0x9

    .line 124
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/4 v3, 0x4

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    const/4 v4, 0x2

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {v0, v2, v3, v1, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/4 v1, 0x0

    move v2, v1

    :goto_0
    const/4 v3, 0x5

    if-ge v2, v3, :cond_0

    .line 127
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v3

    const/4 v5, 0x1

    .line 128
    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 129
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v6

    const/16 v7, 0xa

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v8

    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v9

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v3, v6, v8, v9, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/16 v6, 0x10

    const v7, -0x12192a

    const/4 v8, -0x1

    .line 130
    invoke-static {v8, v6, v7, v5}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v6

    invoke-virtual {v3, v6}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 131
    invoke-static {v3, v5}, Lapp/mahmoud/muezzin/Ui;->shadow(Landroid/view/View;I)V

    .line 132
    iget-object v6, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v7, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v7, v7, v2

    const/high16 v8, 0x41300000    # 11.0f

    const v9, -0x91898e

    invoke-static {v6, v7, v8, v9, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v6

    const/16 v7, 0x11

    .line 133
    invoke-virtual {v6, v7}, Landroid/widget/TextView;->setGravity(I)V

    .line 134
    iget-object v8, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v9, 0x41600000    # 14.0f

    const v10, -0xe0dbdf

    const-string v11, ""

    invoke-static {v8, v11, v9, v10, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v5

    .line 135
    invoke-virtual {v5, v7}, Landroid/widget/TextView;->setGravity(I)V

    .line 136
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v7

    invoke-virtual {v5, v1, v7, v1, v1}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 137
    invoke-virtual {v3, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 138
    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 139
    new-instance v7, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda8;

    invoke-direct {v7, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda8;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v3, v7}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 140
    iget-object v7, p0, Lapp/mahmoud/muezzin/HomeScreen;->tiles:[Landroid/widget/LinearLayout;

    aput-object v3, v7, v2

    iget-object v7, p0, Lapp/mahmoud/muezzin/HomeScreen;->tileName:[Landroid/widget/TextView;

    aput-object v6, v7, v2

    iget-object v6, p0, Lapp/mahmoud/muezzin/HomeScreen;->tileTime:[Landroid/widget/TextView;

    aput-object v5, v6, v2

    const/4 v5, -0x2

    const/high16 v6, 0x3f800000    # 1.0f

    .line 141
    invoke-static {v1, v5, v6}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    const/4 v6, 0x3

    invoke-static {v5, v6, v1, v6, v1}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v0, v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v2, v2, 0x1

    goto/16 :goto_0

    :cond_0
    return-object v0
.end method

.method update()V
    .locals 17

    move-object/from16 v0, p0

    .line 173
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v1

    const/4 v2, 0x1

    .line 174
    invoke-virtual {v1, v2}, Ljava/util/Calendar;->get(I)I

    move-result v3

    mul-int/lit16 v3, v3, 0x3e8

    const/4 v4, 0x6

    invoke-virtual {v1, v4}, Ljava/util/Calendar;->get(I)I

    move-result v4

    add-int/2addr v3, v4

    .line 175
    iget v4, v0, Lapp/mahmoud/muezzin/HomeScreen;->dayKey:I

    const/4 v5, -0x1

    const/4 v6, 0x5

    const/4 v7, 0x0

    if-eq v3, v4, :cond_1

    .line 176
    iput v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->dayKey:I

    .line 177
    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-static {v3, v7}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v3

    iput-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->today:[J

    .line 178
    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-static {v3, v2}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v3

    iput-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->tomorrow:[J

    .line 179
    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-static {v3, v5}, Lapp/mahmoud/muezzin/PrayerCalc;->dayMillis(Lapp/mahmoud/muezzin/Store;I)[J

    move-result-object v3

    .line 180
    aget-wide v8, v3, v6

    iput-wide v8, v0, Lapp/mahmoud/muezzin/HomeScreen;->yesterdayIsha:J

    .line 181
    invoke-static {}, Ljava/time/LocalDate;->now()Ljava/time/LocalDate;

    move-result-object v3

    iget-object v4, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v4}, Lapp/mahmoud/muezzin/Store;->hijriAdj()I

    move-result v4

    int-to-long v8, v4

    invoke-virtual {v3, v8, v9}, Ljava/time/LocalDate;->plusDays(J)Ljava/time/LocalDate;

    move-result-object v3

    .line 182
    invoke-static {v3}, Ljava/time/chrono/HijrahDate;->from(Ljava/time/temporal/TemporalAccessor;)Ljava/time/chrono/HijrahDate;

    move-result-object v3

    .line 183
    iget-object v4, v0, Lapp/mahmoud/muezzin/HomeScreen;->hijri:Landroid/widget/TextView;

    sget-object v8, Ljava/time/temporal/ChronoField;->DAY_OF_MONTH:Ljava/time/temporal/ChronoField;

    invoke-virtual {v3, v8}, Ljava/time/chrono/HijrahDate;->get(Ljava/time/temporal/TemporalField;)I

    move-result v8

    sget-object v9, Lapp/mahmoud/muezzin/HomeScreen;->H_M:[Ljava/lang/String;

    sget-object v10, Ljava/time/temporal/ChronoField;->MONTH_OF_YEAR:Ljava/time/temporal/ChronoField;

    invoke-virtual {v3, v10}, Ljava/time/chrono/HijrahDate;->get(Ljava/time/temporal/TemporalField;)I

    move-result v10

    sub-int/2addr v10, v2

    aget-object v9, v9, v10

    sget-object v10, Ljava/time/temporal/ChronoField;->YEAR:Ljava/time/temporal/ChronoField;

    invoke-virtual {v3, v10}, Ljava/time/chrono/HijrahDate;->get(Ljava/time/temporal/TemporalField;)I

    move-result v3

    new-instance v10, Ljava/lang/StringBuilder;

    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v8, " "

    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v3, " \u0647\u0640"

    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 184
    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->greg:Landroid/widget/TextView;

    sget-object v4, Lapp/mahmoud/muezzin/HomeScreen;->AR_D:[Ljava/lang/String;

    const/4 v9, 0x7

    invoke-virtual {v1, v9}, Ljava/util/Calendar;->get(I)I

    move-result v9

    sub-int/2addr v9, v2

    aget-object v4, v4, v9

    invoke-virtual {v1, v6}, Ljava/util/Calendar;->get(I)I

    move-result v9

    sget-object v10, Lapp/mahmoud/muezzin/HomeScreen;->AR_M:[Ljava/lang/String;

    const/4 v11, 0x2

    invoke-virtual {v1, v11}, Ljava/util/Calendar;->get(I)I

    move-result v11

    aget-object v10, v10, v11

    invoke-virtual {v1, v2}, Ljava/util/Calendar;->get(I)I

    move-result v1

    new-instance v11, Ljava/lang/StringBuilder;

    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v11, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\u060c "

    invoke-virtual {v11, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 185
    iget-object v1, v0, Lapp/mahmoud/muezzin/HomeScreen;->loc:Landroid/widget/TextView;

    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v3}, Lapp/mahmoud/muezzin/Store;->city()Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v8, "\ud83d\udccd "

    invoke-direct {v4, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 186
    iget-object v1, v0, Lapp/mahmoud/muezzin/HomeScreen;->sun:Landroid/widget/TextView;

    iget-object v3, v0, Lapp/mahmoud/muezzin/HomeScreen;->today:[J

    aget-wide v8, v3, v2

    invoke-static {v8, v9}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v8, "\ud83c\udf05 \u0627\u0644\u0634\u0631\u0648\u0642  "

    invoke-direct {v4, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 187
    sget-object v1, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    move v3, v7

    :goto_0
    if-ge v3, v6, :cond_0

    .line 188
    iget-object v4, v0, Lapp/mahmoud/muezzin/HomeScreen;->tileTime:[Landroid/widget/TextView;

    aget-object v4, v4, v3

    iget-object v8, v0, Lapp/mahmoud/muezzin/HomeScreen;->today:[J

    aget v9, v1, v3

    aget-wide v9, v8, v9

    invoke-static {v9, v10}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    .line 189
    :cond_0
    invoke-virtual/range {p0 .. p0}, Lapp/mahmoud/muezzin/HomeScreen;->drawStatus()V

    .line 191
    :cond_1
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    .line 192
    iget-wide v8, v0, Lapp/mahmoud/muezzin/HomeScreen;->yesterdayIsha:J

    move v1, v7

    :goto_1
    if-ge v1, v6, :cond_3

    .line 194
    iget-object v12, v0, Lapp/mahmoud/muezzin/HomeScreen;->today:[J

    sget-object v13, Lapp/mahmoud/muezzin/Scheduler;->IDX:[I

    aget v13, v13, v1

    aget-wide v13, v12, v13

    cmp-long v12, v13, v3

    if-lez v12, :cond_2

    goto :goto_2

    :cond_2
    add-int/lit8 v1, v1, 0x1

    move-wide v8, v13

    goto :goto_1

    :cond_3
    move v1, v5

    const-wide/16 v13, 0x0

    :goto_2
    if-gez v1, :cond_4

    .line 198
    iget-object v1, v0, Lapp/mahmoud/muezzin/HomeScreen;->tomorrow:[J

    aget-wide v13, v1, v7

    iget-object v1, v0, Lapp/mahmoud/muezzin/HomeScreen;->today:[J

    aget-wide v8, v1, v6

    move v1, v7

    :cond_4
    move v12, v7

    :goto_3
    if-ge v12, v6, :cond_9

    if-ne v12, v1, :cond_5

    move v15, v2

    goto :goto_4

    :cond_5
    move v15, v7

    .line 201
    :goto_4
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->tiles:[Landroid/widget/LinearLayout;

    aget-object v6, v6, v12

    const/16 v10, 0x10

    if-eqz v15, :cond_6

    const v11, -0x365dd9

    invoke-static {v11, v10, v7, v7}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v10

    goto :goto_5

    :cond_6
    const v11, -0x12192a

    invoke-static {v5, v10, v11, v2}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v10

    :goto_5
    invoke-virtual {v6, v10}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 202
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->tileName:[Landroid/widget/TextView;

    aget-object v6, v6, v12

    if-eqz v15, :cond_7

    const v10, -0xb5c9f8

    goto :goto_6

    :cond_7
    const v10, -0x91898e

    :goto_6
    invoke-virtual {v6, v10}, Landroid/widget/TextView;->setTextColor(I)V

    .line 203
    iget-object v6, v0, Lapp/mahmoud/muezzin/HomeScreen;->tileTime:[Landroid/widget/TextView;

    aget-object v6, v6, v12

    if-eqz v15, :cond_8

    const v10, -0xd5e0fc

    goto :goto_7

    :cond_8
    const v10, -0xe0dbdf

    :goto_7
    invoke-virtual {v6, v10}, Landroid/widget/TextView;->setTextColor(I)V

    add-int/lit8 v12, v12, 0x1

    const/4 v6, 0x5

    goto :goto_3

    .line 205
    :cond_9
    iget-object v2, v0, Lapp/mahmoud/muezzin/HomeScreen;->heroName:Landroid/widget/TextView;

    sget-object v5, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v5, v5, v1

    invoke-virtual {v2, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 206
    iget-object v2, v0, Lapp/mahmoud/muezzin/HomeScreen;->nextTime:Landroid/widget/TextView;

    invoke-static {v13, v14}, Lapp/mahmoud/muezzin/HomeScreen;->fmt(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v2, v5}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    sub-long v5, v13, v3

    const-wide/16 v10, 0x3e8

    .line 208
    div-long/2addr v5, v10

    const-wide/16 v10, 0x0

    invoke-static {v10, v11, v5, v6}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v5

    .line 209
    iget-object v2, v0, Lapp/mahmoud/muezzin/HomeScreen;->ring:Lapp/mahmoud/muezzin/RingView;

    sget-object v7, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v1, v7, v1

    const-wide/16 v10, 0xe10

    div-long v10, v5, v10

    long-to-int v7, v10

    invoke-static {v7}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v7

    const-wide/16 v10, 0x3c

    div-long v15, v5, v10

    move-object v12, v1

    rem-long v0, v15, v10

    long-to-int v0, v0

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->ar2(I)Ljava/lang/String;

    move-result-object v0

    rem-long/2addr v5, v10

    long-to-int v1, v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->ar2(I)Ljava/lang/String;

    move-result-object v1

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v6, ":"

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sub-long/2addr v3, v8

    long-to-float v1, v3

    const-wide/16 v3, 0x1

    sub-long/2addr v13, v8

    .line 210
    invoke-static {v3, v4, v13, v14}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v3

    long-to-float v3, v3

    div-float/2addr v1, v3

    const/high16 v3, 0x3f800000    # 1.0f

    invoke-static {v3, v1}, Ljava/lang/Math;->min(FF)F

    move-result v1

    const/4 v3, 0x0

    invoke-static {v3, v1}, Ljava/lang/Math;->max(FF)F

    move-result v1

    .line 209
    invoke-virtual {v2, v12, v0, v1}, Lapp/mahmoud/muezzin/RingView;->set(Ljava/lang/String;Ljava/lang/String;F)V

    return-void
.end method

.method wallpaperCard()Landroid/view/View;
    .locals 9

    .line 295
    iget-object v0, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 296
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v2, "\ud83d\uddbc \u062e\u0644\u0641\u064a\u0627\u062a \u0625\u0633\u0644\u0627\u0645\u064a\u0629"

    const/high16 v3, 0x41500000    # 13.0f

    const v4, -0x365dd9

    const/4 v5, 0x1

    invoke-static {v1, v2, v3, v4, v5}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 297
    new-instance v1, Landroid/widget/ImageView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {v1, v2}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;)V

    iput-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wallImg:Landroid/widget/ImageView;

    .line 298
    invoke-virtual {v1, v5}, Landroid/widget/ImageView;->setAdjustViewBounds(Z)V

    .line 299
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wallImg:Landroid/widget/ImageView;

    sget-object v2, Landroid/widget/ImageView$ScaleType;->FIT_CENTER:Landroid/widget/ImageView$ScaleType;

    invoke-virtual {v1, v2}, Landroid/widget/ImageView;->setScaleType(Landroid/widget/ImageView$ScaleType;)V

    .line 300
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->wallImg:Landroid/widget/ImageView;

    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v3, 0x12c

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    const/4 v5, -0x1

    invoke-direct {v2, v5, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v3, 0x8

    const/4 v6, 0x0

    invoke-static {v2, v6, v3, v6, v3}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 301
    invoke-virtual {p0}, Lapp/mahmoud/muezzin/HomeScreen;->showWall()V

    .line 302
    iget-object v1, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 303
    iget-object v2, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v3, "\u0627\u0644\u0645\u0632\u064a\u062f"

    const v7, -0xf0a5b6

    invoke-static {v2, v3, v7, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    .line 304
    new-instance v3, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda4;

    invoke-direct {v3, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 305
    iget-object v3, p0, Lapp/mahmoud/muezzin/HomeScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v7, "\u0645\u0634\u0627\u0631\u0643\u0629"

    invoke-static {v3, v7, v4, v5}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v3

    .line 306
    new-instance v4, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda5;

    invoke-direct {v4, p0}, Lapp/mahmoud/muezzin/HomeScreen$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/HomeScreen;)V

    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/4 v4, -0x2

    const/high16 v5, 0x3f800000    # 1.0f

    .line 307
    invoke-static {v6, v4, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    const/4 v8, 0x4

    invoke-static {v7, v6, v6, v8, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v1, v2, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 308
    invoke-static {v6, v4, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-static {v2, v8, v6, v6, v6}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v1, v3, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 309
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method
