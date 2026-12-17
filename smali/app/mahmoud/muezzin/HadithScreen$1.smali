.class Lapp/mahmoud/muezzin/HadithScreen$1;
.super Landroid/widget/BaseAdapter;
.source "HadithScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/HadithScreen;->show(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/HadithScreen;

.field final synthetic val$b:Lapp/mahmoud/muezzin/Data$Book;

.field final synthetic val$idx:Ljava/util/ArrayList;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/HadithScreen;Ljava/util/ArrayList;Lapp/mahmoud/muezzin/Data$Book;)V
    .locals 0

    .line 85
    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->this$0:Lapp/mahmoud/muezzin/HadithScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$idx:Ljava/util/ArrayList;

    iput-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$b:Lapp/mahmoud/muezzin/Data$Book;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    .line 86
    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$idx:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    return v0
.end method

.method public getItem(I)Ljava/lang/Object;
    .locals 0

    .line 87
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

    .line 90
    iget-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$idx:Ljava/util/ArrayList;

    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    .line 91
    iget-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->this$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->col(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p2

    const/4 p3, -0x1

    const/16 v0, 0x8

    const v1, -0x1f2535

    const/4 v2, 0x1

    .line 92
    invoke-static {p3, v0, v1, v2}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 p3, 0xc

    .line 93
    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    const/16 v1, 0xa

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {p2, v0, v3, p3, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 94
    iget-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->this$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$b:Lapp/mahmoud/muezzin/Data$Book;

    iget-object v0, v0, Lapp/mahmoud/muezzin/Data$Book;->nums:Ljava/util/List;

    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "\u062d\u062f\u064a\u062b \u0631\u0642\u0645 "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/high16 v1, 0x41400000    # 12.0f

    const v3, -0x7585c6

    invoke-static {p3, v0, v1, v3, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 95
    iget-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->this$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->val$b:Lapp/mahmoud/muezzin/Data$Book;

    iget-object v0, v0, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/String;

    const v0, -0xe0dbdf

    sget-object v1, Lapp/mahmoud/muezzin/Ui;->amiri:Landroid/graphics/Typeface;

    const/high16 v2, 0x41880000    # 17.0f

    invoke-static {p3, p1, v2, v0, v1}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const/4 p3, 0x3

    invoke-static {p1, p3}, Lapp/mahmoud/muezzin/Ui;->ellipsis(Landroid/widget/TextView;I)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 96
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$1;->this$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/HadithScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, p3, p2}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p1
.end method
