.class Lapp/mahmoud/muezzin/QuranScreen$1;
.super Landroid/widget/BaseAdapter;
.source "QuranScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/QuranScreen;->showSurahs(Landroid/widget/ListView;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/QuranScreen;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;)V
    .locals 0

    .line 74
    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    const/16 v0, 0x72

    return v0
.end method

.method public getItem(I)Ljava/lang/Object;
    .locals 0

    .line 76
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    return-object p1
.end method

.method public getItemId(I)J
    .locals 2

    int-to-long v0, p1

    return-wide v0
.end method

.method public getView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 6

    const/4 p2, 0x1

    add-int/2addr p1, p2

    .line 80
    iget-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p3

    const/16 v0, 0x8

    const v1, -0x1f2535

    const/4 v2, -0x1

    .line 81
    invoke-static {v2, v0, v1, p2}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {p3, v0}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v0, 0xc

    .line 82
    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-virtual {p3, v1, v3, v4, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 83
    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, v1, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v3

    const/high16 v4, 0x41600000    # 14.0f

    invoke-static {v1, v3, v4, v2, p2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p2

    const/16 v1, 0x11

    .line 84
    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setGravity(I)V

    .line 85
    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, v1, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v1, p1}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result v1

    if-eqz v1, :cond_0

    const v1, -0x365dd9

    goto :goto_0

    :cond_0
    const v1, -0xf0a5b6

    :goto_0
    const/16 v2, 0x14

    const/4 v3, 0x0

    invoke-static {v1, v2, v3, v3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 86
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/16 v2, 0x26

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v4

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-direct {v1, v4, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p3, p2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 87
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p2

    .line 88
    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    invoke-virtual {p2, v0, v3, v3, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 89
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v0, v0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v1, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v1, v1, p1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v4, "\u0633\u0648\u0631\u0629 "

    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const v2, -0xe0dbdf

    sget-object v4, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/high16 v5, 0x41b00000    # 22.0f

    invoke-static {v0, v1, v5, v2, v4}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {p2, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 90
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v0, v0, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v1, Lapp/mahmoud/muezzin/Data;->surahType:[Ljava/lang/String;

    aget-object v1, v1, p1

    sget-object v2, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    aget v2, v2, p1

    invoke-static {v2}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v2

    iget-object v4, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v4, v4, Lapp/mahmoud/muezzin/QuranScreen;->s:Lapp/mahmoud/muezzin/Store;

    invoke-virtual {v4, p1}, Lapp/mahmoud/muezzin/Store;->surahRead(I)Z

    move-result p1

    if-eqz p1, :cond_1

    const-string p1, " \u00b7 \u062a\u0645\u062a \u0627\u0644\u0642\u0631\u0627\u0621\u0629 \u2713"

    goto :goto_1

    :cond_1
    const-string p1, ""

    :goto_1
    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, " \u00b7 "

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, " \u0622\u064a\u0629"

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/high16 v1, 0x41400000    # 12.0f

    const v2, -0x91898e

    invoke-static {v0, p1, v1, v2, v3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 p1, -0x2

    const/high16 v0, 0x3f800000    # 1.0f

    .line 91
    invoke-static {v3, p1, v0}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p1

    invoke-virtual {p3, p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 92
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$1;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, p2, p3}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p1
.end method
