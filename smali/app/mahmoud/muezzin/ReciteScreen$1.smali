.class Lapp/mahmoud/muezzin/ReciteScreen$1;
.super Landroid/widget/BaseAdapter;
.source "ReciteScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/ReciteScreen;->build()Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field final synthetic val$shown:Ljava/util/ArrayList;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/util/ArrayList;)V
    .locals 0

    .line 85
    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->val$shown:Ljava/util/ArrayList;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    .line 86
    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->val$shown:Ljava/util/ArrayList;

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
    .locals 5

    .line 90
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->val$shown:Ljava/util/ArrayList;

    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lorg/json/JSONObject;

    .line 91
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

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

    const/16 p3, 0xe

    .line 93
    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v0

    const/16 v1, 0xc

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v3

    invoke-static {p3}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {p2, v0, v3, p3, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 94
    iget-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    const-string v0, "name"

    invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const/high16 v3, 0x41900000    # 18.0f

    const v4, -0xe0dbdf

    invoke-static {p3, v1, v3, v4, v2}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p3

    invoke-virtual {p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string p3, "moshaf"

    .line 95
    invoke-virtual {p1, p3}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object p1

    const/4 p3, 0x0

    if-nez p1, :cond_0

    move v1, p3

    goto :goto_0

    .line 96
    :cond_0
    invoke-virtual {p1}, Lorg/json/JSONArray;->length()I

    move-result v1

    .line 97
    :goto_0
    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object v3, v3, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-le v1, v2, :cond_1

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p1

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, " \u0631\u0648\u0627\u064a\u0627\u062a/\u0645\u0635\u0627\u062d\u0641"

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    goto :goto_1

    :cond_1
    if-ne v1, v2, :cond_2

    invoke-virtual {p1, p3}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object p1

    invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    goto :goto_1

    :cond_2
    const-string p1, ""

    :goto_1
    const/high16 v0, 0x41400000    # 12.0f

    const v1, -0x91898e

    invoke-static {v3, p1, v0, v1, p3}, Lapp/mahmoud/muezzin/Ui;->tv(Landroid/content/Context;Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 98
    new-instance p1, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$1;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p1, p3, p2}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p1
.end method
