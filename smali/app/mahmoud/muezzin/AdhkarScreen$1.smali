.class Lapp/mahmoud/muezzin/AdhkarScreen$1;
.super Landroid/widget/BaseAdapter;
.source "AdhkarScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/AdhkarScreen;->list()Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

.field final synthetic val$shown:Ljava/util/List;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/AdhkarScreen;Ljava/util/List;)V
    .locals 0

    .line 46
    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->val$shown:Ljava/util/List;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    .line 47
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->val$shown:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v0

    return v0
.end method

.method public getItem(I)Ljava/lang/Object;
    .locals 1

    .line 48
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->val$shown:Ljava/util/List;

    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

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

    .line 51
    iget-object p2, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->val$shown:Ljava/util/List;

    invoke-interface {p2, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/String;

    .line 52
    sget-object p2, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p2

    const/4 p3, 0x0

    move v0, p3

    :cond_0
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_1

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lapp/mahmoud/muezzin/Data$Dhikr;

    iget-object v1, v1, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;

    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_0

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 53
    :cond_1
    iget-object p2, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p2

    const/16 v1, 0x8

    const v2, -0x1f2535

    const/4 v3, -0x1

    const/4 v4, 0x1

    .line 54
    invoke-static {v3, v1, v2, v4}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {p2, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 v1, 0xe

    .line 55
    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    const/16 v3, 0xc

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v5

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-static {v3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-virtual {p2, v2, v5, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 56
    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iget-object v1, v1, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const/high16 v2, 0x41880000    # 17.0f

    const v3, -0xe0dbdf

    invoke-static {v1, p1, v2, v3, v4}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 57
    iget-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iget-object p1, p1, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v0}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, " \u0630\u0643\u0631"

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/high16 v1, 0x41400000    # 12.0f

    const v2, -0x91898e

    invoke-static {p1, v0, v1, v2, p3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 58
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p3, p0, Lapp/mahmoud/muezzin/AdhkarScreen$1;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/AdhkarScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, p3, p2}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p1
.end method
