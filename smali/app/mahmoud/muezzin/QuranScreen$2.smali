.class Lapp/mahmoud/muezzin/QuranScreen$2;
.super Landroid/widget/BaseAdapter;
.source "QuranScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/QuranScreen;->showHits(Landroid/widget/ListView;Ljava/util/ArrayList;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/QuranScreen;

.field final synthetic val$hits:Ljava/util/ArrayList;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;Ljava/util/ArrayList;)V
    .locals 0

    .line 108
    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->val$hits:Ljava/util/ArrayList;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    .line 109
    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->val$hits:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    return v0
.end method

.method public getItem(I)Ljava/lang/Object;
    .locals 0

    .line 110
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
    .locals 4

    .line 113
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->val$hits:Ljava/util/ArrayList;

    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;

    .line 114
    iget-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p2

    const p3, -0x1f2535

    const/4 v0, 0x1

    const/4 v1, -0x1

    const/16 v2, 0x8

    .line 115
    invoke-static {v1, v2, p3, v0}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 p3, 0xc

    .line 116
    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    const/16 v1, 0xa

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {p2, v0, v2, p3, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 117
    iget-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v0, p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;->text:Ljava/lang/String;

    iget v1, p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;->a:I

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \ufd3f"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\ufd3e"

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const v1, -0xe0dbdf

    sget-object v2, Lapp/mahmoud/muezzin/Ui;->quran:Landroid/graphics/Typeface;

    const/high16 v3, 0x41a00000    # 20.0f

    invoke-static {p3, v0, v3, v1, v2}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 118
    iget-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    sget-object v0, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    iget v1, p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;->s:I

    aget-object v0, v0, v1

    iget p1, p1, Lapp/mahmoud/muezzin/QuranScreen$Hit;->a:I

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\u0633\u0648\u0631\u0629 "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u00b7 \u0622\u064a\u0629 "

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const v0, -0x91898e

    const/4 v1, 0x0

    const/high16 v2, 0x41400000    # 12.0f

    invoke-static {p3, p1, v2, v0, v1}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 119
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$2;->this$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/QuranScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, p3, p2}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p1
.end method
