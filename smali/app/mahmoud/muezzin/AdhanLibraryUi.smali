.class public Lapp/mahmoud/muezzin/AdhanLibraryUi;
.super Ljava/lang/Object;
.source "AdhanLibraryUi.java"


# static fields
.field static mp:Landroid/media/MediaPlayer; = null

.field static playing:Ljava/lang/String; = ""


# direct methods
.method static constructor <clinit>()V
    .locals 0

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static build(Lapp/mahmoud/muezzin/MainActivity;)Landroid/view/View;
    .locals 7

    .line 20
    new-instance v0, Lapp/mahmoud/muezzin/Store;

    invoke-direct {v0, p0}, Lapp/mahmoud/muezzin/Store;-><init>(Landroid/content/Context;)V

    .line 21
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v1

    const-string v2, "\u0645\u0643\u062a\u0628\u0629 \u0627\u0644\u0623\u0630\u0627\u0646"

    .line 22
    invoke-static {p0, v2}, Lapp/mahmoud/muezzin/Ui;->header(Landroid/content/Context;Ljava/lang/String;)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 23
    new-instance v2, Landroid/widget/ScrollView;

    invoke-direct {v2, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 24
    invoke-static {p0}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v3

    const/4 v4, 0x6

    .line 25
    invoke-static {v4}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    const/16 v5, 0x18

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    const/4 v6, 0x0

    invoke-virtual {v3, v6, v4, v6, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 26
    invoke-virtual {v2, v3}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    const/4 v4, -0x1

    const/high16 v5, 0x3f800000    # 1.0f

    .line 27
    invoke-static {v4, v6, v5}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v4

    invoke-virtual {v1, v2, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 28
    new-instance v2, Lapp/mahmoud/muezzin/AdhanLibraryUi$1;

    invoke-direct {v2}, Lapp/mahmoud/muezzin/AdhanLibraryUi$1;-><init>()V

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 32
    invoke-static {p0, v0, v3}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    return-object v1
.end method

.method static choose(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;[Ljava/lang/String;Landroid/widget/LinearLayout;)V
    .locals 8

    const/4 v0, 0x6

    new-array v1, v0, [Ljava/lang/String;

    new-array v3, v0, [Z

    const-string v0, "\u0643\u0644 \u0627\u0644\u0635\u0644\u0648\u0627\u062a"

    const/4 v2, 0x0

    aput-object v0, v1, v2

    const/4 v0, 0x1

    move v5, v0

    move v4, v2

    :goto_0
    const/4 v6, 0x5

    if-ge v4, v6, :cond_1

    add-int/lit8 v6, v4, 0x1

    .line 82
    sget-object v7, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v7, v7, v4

    aput-object v7, v1, v6

    invoke-virtual {p1, v4}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v4

    aget-object v7, p2, v2

    invoke-virtual {v4, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    aput-boolean v4, v3, v6

    if-nez v4, :cond_0

    move v5, v2

    :cond_0
    move v4, v6

    goto :goto_0

    :cond_1
    aput-boolean v5, v3, v2

    .line 84
    new-instance v2, Landroid/app/AlertDialog$Builder;

    invoke-direct {v2, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    aget-object v0, p2, v0

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "\u062a\u0639\u064a\u064a\u0646 \u00ab"

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\u00bb \u0644\u0640"

    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v2, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda0;

    invoke-direct {v2, v3}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda0;-><init>([Z)V

    .line 85
    invoke-virtual {v0, v1, v3, v2}, Landroid/app/AlertDialog$Builder;->setMultiChoiceItems([Ljava/lang/CharSequence;[ZLandroid/content/DialogInterface$OnMultiChoiceClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda1;

    move-object v2, v1

    move-object v4, p1

    move-object v5, p2

    move-object v6, p0

    move-object v7, p3

    invoke-direct/range {v2 .. v7}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda1;-><init>([ZLapp/mahmoud/muezzin/Store;[Ljava/lang/String;Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/LinearLayout;)V

    const-string p0, "\u062d\u0641\u0638"

    .line 90
    invoke-virtual {v0, p0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    const-string p1, "\u0625\u0644\u063a\u0627\u0621"

    const/4 p2, 0x0

    .line 94
    invoke-virtual {p0, p1, p2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p0

    invoke-virtual {p0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object p0

    .line 95
    invoke-virtual {p0}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method static synthetic lambda$choose$4([ZLandroid/content/DialogInterface;IZ)V
    .locals 2

    .line 86
    check-cast p1, Landroid/app/AlertDialog;

    invoke-virtual {p1}, Landroid/app/AlertDialog;->getListView()Landroid/widget/ListView;

    move-result-object p1

    if-nez p2, :cond_0

    const/4 v0, 0x1

    :goto_0
    const/4 v1, 0x6

    if-ge v0, v1, :cond_0

    .line 87
    aput-boolean p3, p0, v0

    invoke-virtual {p1, v0, p3}, Landroid/widget/ListView;->setItemChecked(IZ)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 88
    :cond_0
    aput-boolean p3, p0, p2

    return-void
.end method

.method static synthetic lambda$choose$5([ZLapp/mahmoud/muezzin/Store;[Ljava/lang/String;Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/LinearLayout;Landroid/content/DialogInterface;I)V
    .locals 2

    const/4 p5, 0x0

    move p6, p5

    :goto_0
    const/4 v0, 0x5

    if-ge p6, v0, :cond_1

    add-int/lit8 v0, p6, 0x1

    .line 91
    aget-boolean v1, p0, v0

    if-eqz v1, :cond_0

    aget-object v1, p2, p5

    invoke-virtual {p1, p6, v1}, Lapp/mahmoud/muezzin/Store;->setAdhanId(ILjava/lang/String;)V

    :cond_0
    move p6, v0

    goto :goto_0

    .line 92
    :cond_1
    invoke-static {p3, p1, p4}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    const-string p0, "\u062a\u0645 \u0627\u0644\u062d\u0641\u0638"

    .line 93
    invoke-static {p3, p0, p5}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method static synthetic lambda$render$0(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;Landroid/media/MediaPlayer;)V
    .locals 0

    .line 58
    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    return-void
.end method

.method static synthetic lambda$render$1(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;Landroid/media/MediaPlayer;II)Z
    .locals 0

    const-string p3, "\u062a\u0639\u0630\u0631 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0645\u0644\u0641"

    const/4 p4, 0x0

    .line 59
    invoke-static {p0, p3, p4}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p3

    invoke-virtual {p3}, Landroid/widget/Toast;->show()V

    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    invoke-static {p0, p1, p2}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    const/4 p0, 0x1

    return p0
.end method

.method static synthetic lambda$render$2([Ljava/lang/String;Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;Landroid/view/View;)V
    .locals 8

    const-string p4, "adhan/"

    .line 49
    sget-object v0, Lapp/mahmoud/muezzin/AdhanLibraryUi;->playing:Ljava/lang/String;

    const/4 v1, 0x0

    aget-object v2, p0, v1

    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    invoke-static {p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    return-void

    .line 50
    :cond_0
    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    const/4 v0, 0x1

    .line 52
    :try_start_0
    new-instance v2, Landroid/media/MediaPlayer;

    invoke-direct {v2}, Landroid/media/MediaPlayer;-><init>()V

    sput-object v2, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    .line 53
    new-instance v3, Landroid/media/AudioAttributes$Builder;

    invoke-direct {v3}, Landroid/media/AudioAttributes$Builder;-><init>()V

    invoke-virtual {v3, v0}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v3

    const/4 v4, 0x2

    invoke-virtual {v3, v4}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    move-result-object v3

    invoke-virtual {v3}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/media/MediaPlayer;->setAudioAttributes(Landroid/media/AudioAttributes;)V

    .line 54
    invoke-virtual {p1}, Lapp/mahmoud/muezzin/MainActivity;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v2

    aget-object v3, p0, v1

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p4, ".mp3"

    invoke-virtual {v4, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p4

    invoke-virtual {v2, p4}, Landroid/content/res/AssetManager;->openFd(Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;

    move-result-object p4

    .line 55
    sget-object v2, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p4}, Landroid/content/res/AssetFileDescriptor;->getFileDescriptor()Ljava/io/FileDescriptor;

    move-result-object v3

    invoke-virtual {p4}, Landroid/content/res/AssetFileDescriptor;->getStartOffset()J

    move-result-wide v4

    invoke-virtual {p4}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    move-result-wide v6

    invoke-virtual/range {v2 .. v7}, Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V

    .line 56
    invoke-virtual {p4}, Landroid/content/res/AssetFileDescriptor;->close()V

    .line 57
    sget-object p4, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p4}, Landroid/media/MediaPlayer;->prepare()V

    .line 58
    sget-object p4, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    new-instance v2, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;

    invoke-direct {v2, p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    invoke-virtual {p4, v2}, Landroid/media/MediaPlayer;->setOnCompletionListener(Landroid/media/MediaPlayer$OnCompletionListener;)V

    .line 59
    sget-object p4, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    new-instance v2, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;

    invoke-direct {v2, p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    invoke-virtual {p4, v2}, Landroid/media/MediaPlayer;->setOnErrorListener(Landroid/media/MediaPlayer$OnErrorListener;)V

    .line 60
    sget-object p4, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    const/high16 v2, 0x3f800000    # 1.0f

    invoke-virtual {p4, v2, v2}, Landroid/media/MediaPlayer;->setVolume(FF)V

    const-string p4, "audio"

    .line 61
    invoke-virtual {p1, p4}, Lapp/mahmoud/muezzin/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p4

    check-cast p4, Landroid/media/AudioManager;

    const/4 v2, 0x3

    .line 62
    invoke-virtual {p4, v2}, Landroid/media/AudioManager;->getStreamVolume(I)I

    move-result p4

    if-nez p4, :cond_1

    const-string p4, "\u0635\u0648\u062a \u0627\u0644\u0648\u0633\u0627\u0626\u0637 \u0639\u0644\u0649 \u0627\u0644\u0635\u0641\u0631\u060c \u0627\u0631\u0641\u0639\u0647 \u0645\u0646 \u0623\u0632\u0631\u0627\u0631 \u0627\u0644\u0635\u0648\u062a"

    invoke-static {p1, p4, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p4

    invoke-virtual {p4}, Landroid/widget/Toast;->show()V

    .line 63
    :cond_1
    sget-object p4, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p4}, Landroid/media/MediaPlayer;->start()V

    .line 64
    aget-object p0, p0, v1

    sput-object p0, Lapp/mahmoud/muezzin/AdhanLibraryUi;->playing:Ljava/lang/String;

    .line 65
    invoke-static {p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p0

    .line 66
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object p0

    new-instance p2, Ljava/lang/StringBuilder;

    const-string p3, "\u062a\u0639\u0630\u0631 \u062a\u0634\u063a\u064a\u0644 \u0627\u0644\u0645\u0639\u0627\u064a\u0646\u0629: "

    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-static {p1, p0, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    invoke-static {}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->stop()V

    :goto_0
    return-void
.end method

.method static synthetic lambda$render$3(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;[Ljava/lang/String;Landroid/widget/LinearLayout;Landroid/view/View;)V
    .locals 0

    .line 69
    invoke-static {p0, p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->choose(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;[Ljava/lang/String;Landroid/widget/LinearLayout;)V

    return-void
.end method

.method static render(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V
    .locals 16

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    .line 37
    invoke-virtual/range {p2 .. p2}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 38
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v3

    const-string v4, "\u0627\u0644\u0645\u0624\u0630\u0646 \u0627\u0644\u062d\u0627\u0644\u064a \u0644\u0643\u0644 \u0635\u0644\u0627\u0629"

    const/high16 v5, 0x41600000    # 14.0f

    const v6, -0x91898e

    const/4 v7, 0x1

    .line 39
    invoke-static {v0, v4, v5, v6, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v4, 0x0

    move v5, v4

    :goto_0
    const/4 v8, 0x5

    const v9, -0xe0dbdf

    if-ge v5, v8, :cond_0

    .line 40
    sget-object v8, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    aget-object v8, v8, v5

    invoke-virtual {v1, v5}, Lapp/mahmoud/muezzin/Store;->adhanId(I)Ljava/lang/String;

    move-result-object v10

    invoke-static {v10}, Lapp/mahmoud/muezzin/AdhanLib;->name(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    new-instance v11, Ljava/lang/StringBuilder;

    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v11, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v8, ": "

    invoke-virtual {v11, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    const/high16 v10, 0x41700000    # 15.0f

    invoke-static {v0, v8, v10, v9, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v8

    invoke-virtual {v3, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_0

    .line 41
    :cond_0
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 42
    sget-object v3, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    array-length v5, v3

    move v8, v4

    :goto_1
    if-ge v8, v5, :cond_2

    aget-object v10, v3, v8

    .line 43
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->card(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v11

    .line 44
    aget-object v12, v10, v7

    const/high16 v13, 0x41900000    # 18.0f

    const v14, -0xf0a5b6

    invoke-static {v0, v12, v13, v14, v7}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v12

    invoke-virtual {v11, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v12, 0x2

    .line 45
    aget-object v12, v10, v12

    const/high16 v13, 0x41400000    # 12.0f

    invoke-static {v0, v12, v13, v6, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v12

    invoke-virtual {v11, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 46
    invoke-static/range {p0 .. p0}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object v12

    .line 47
    sget-object v13, Lapp/mahmoud/muezzin/AdhanLibraryUi;->playing:Ljava/lang/String;

    aget-object v15, v10, v4

    invoke-virtual {v13, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-eqz v13, :cond_1

    const-string v13, "\u23f9 \u0625\u064a\u0642\u0627\u0641"

    goto :goto_2

    :cond_1
    const-string v13, "\u25b6 \u0645\u0639\u0627\u064a\u0646\u0629"

    :goto_2
    const v15, -0x171d30

    invoke-static {v0, v13, v15, v9}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v13

    .line 48
    new-instance v15, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda2;

    invoke-direct {v15, v10, v0, v1, v2}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda2;-><init>([Ljava/lang/String;Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V

    invoke-virtual {v13, v15}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-string v15, "\u062a\u0639\u064a\u064a\u0646"

    const/4 v6, -0x1

    .line 68
    invoke-static {v0, v15, v14, v6}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v14

    .line 69
    new-instance v15, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda3;

    invoke-direct {v15, v0, v1, v10, v2}, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda3;-><init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;[Ljava/lang/String;Landroid/widget/LinearLayout;)V

    invoke-virtual {v14, v15}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const/4 v10, -0x2

    const/high16 v15, 0x3f800000    # 1.0f

    .line 70
    invoke-static {v4, v10, v15}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    const/4 v9, 0x4

    invoke-static {v7, v4, v4, v9, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v12, v13, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 71
    invoke-static {v4, v10, v15}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-static {v7, v9, v4, v4, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v12, v14, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 72
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v6, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v6, 0x8

    invoke-static {v7, v4, v6, v4, v4}, Lapp/mahmoud/muezzin/Ui;->margins(Landroid/widget/LinearLayout$LayoutParams;IIII)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v11, v12, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 73
    invoke-virtual {v2, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v8, v8, 0x1

    const v6, -0x91898e

    const/4 v7, 0x1

    const v9, -0xe0dbdf

    goto/16 :goto_1

    :cond_2
    return-void
.end method

.method static stop()V
    .locals 1

    .line 17
    sget-object v0, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    if-eqz v0, :cond_0

    :try_start_0
    invoke-virtual {v0}, Landroid/media/MediaPlayer;->release()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    const/4 v0, 0x0

    sput-object v0, Lapp/mahmoud/muezzin/AdhanLibraryUi;->mp:Landroid/media/MediaPlayer;

    :cond_0
    const-string v0, ""

    sput-object v0, Lapp/mahmoud/muezzin/AdhanLibraryUi;->playing:Ljava/lang/String;

    return-void
.end method
