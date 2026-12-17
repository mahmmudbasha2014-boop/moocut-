.class Lapp/mahmoud/muezzin/ReciteScreen$3;
.super Landroid/widget/BaseAdapter;
.source "ReciteScreen.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/ReciteScreen;->surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field final synthetic val$m:Lorg/json/JSONObject;

.field final synthetic val$nums:Ljava/util/ArrayList;

.field final synthetic val$r:Lorg/json/JSONObject;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Ljava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;)V
    .locals 0

    .line 165
    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$nums:Ljava/util/ArrayList;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$r:Lorg/json/JSONObject;

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$m:Lorg/json/JSONObject;

    invoke-direct {p0}, Landroid/widget/BaseAdapter;-><init>()V

    return-void
.end method


# virtual methods
.method public getCount()I
    .locals 1

    .line 166
    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$nums:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v0

    return v0
.end method

.method public getItem(I)Ljava/lang/Object;
    .locals 0

    .line 167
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

    .line 170
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$nums:Ljava/util/ArrayList;

    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result v5

    .line 171
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p1, p1, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {p1}, Lapp/mahmoud/muezzin/Ui;->row(Landroid/content/Context;)Landroid/widget/LinearLayout;

    move-result-object p1

    const p2, -0x1f2535

    const/4 p3, 0x1

    const/4 v0, -0x1

    const/16 v1, 0x8

    .line 172
    invoke-static {v0, v1, p2, p3}, Lapp/mahmoud/muezzin/Ui;->round(IIII)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/16 p2, 0xc

    .line 173
    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p3

    const/16 v1, 0xa

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v2

    invoke-static {p2}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result p2

    invoke-static {v1}, Lapp/mahmoud/muezzin/Ui;->dp(I)I

    move-result v1

    invoke-virtual {p1, p3, v2, p2, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 174
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Ui;->arNum(I)Ljava/lang/String;

    move-result-object p3

    sget-object v1, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v1, v1, v5

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p3, "  \u0633\u0648\u0631\u0629 "

    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p3

    sget-object v1, Lapp/mahmoud/muezzin/Ui;->ruqaa:Landroid/graphics/Typeface;

    const/high16 v2, 0x41a00000    # 20.0f

    const v3, -0xe0dbdf

    invoke-static {p2, p3, v2, v3, v1}, Lapp/mahmoud/muezzin/Ui;->tvFont(Landroid/content/Context;Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p2

    const/4 p3, -0x2

    const/high16 v1, 0x3f800000    # 1.0f

    const/4 v2, 0x0

    .line 175
    invoke-static {v2, p3, v1}, Lapp/mahmoud/muezzin/Ui;->lp(IIF)Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p3

    invoke-virtual {p1, p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 176
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$r:Lorg/json/JSONObject;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$m:Lorg/json/JSONObject;

    invoke-virtual {p2, p3, v1, v5}, Lapp/mahmoud/muezzin/ReciteScreen;->local(Lorg/json/JSONObject;Lorg/json/JSONObject;I)Ljava/io/File;

    move-result-object p2

    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    move-result v2

    .line 177
    iget-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p2, p2, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    if-eqz v2, :cond_0

    const-string p3, "\u2713"

    goto :goto_0

    :cond_0
    const-string p3, "\u2b07"

    :goto_0
    if-eqz v2, :cond_1

    const v1, -0x365dd9

    goto :goto_1

    :cond_1
    const v1, -0x171d30

    :goto_1
    if-eqz v2, :cond_2

    goto :goto_2

    :cond_2
    move v0, v3

    :goto_2
    invoke-static {p2, p3, v1, v0}, Lapp/mahmoud/muezzin/Ui;->button(Landroid/content/Context;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p2

    .line 178
    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$r:Lorg/json/JSONObject;

    iget-object v4, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->val$m:Lorg/json/JSONObject;

    new-instance p3, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;

    move-object v0, p3

    move-object v1, p0

    invoke-direct/range {v0 .. v5}, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;-><init>(Lapp/mahmoud/muezzin/ReciteScreen$3;ZLorg/json/JSONObject;Lorg/json/JSONObject;I)V

    invoke-virtual {p2, p3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 179
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 180
    new-instance p2, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;

    iget-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object p3, p3, Lapp/mahmoud/muezzin/ReciteScreen;->a:Lapp/mahmoud/muezzin/MainActivity;

    invoke-direct {p2, p3, p1}, Lapp/mahmoud/muezzin/QuranScreen$FrameLayoutWrap;-><init>(Landroid/content/Context;Landroid/view/View;)V

    return-object p2
.end method

.method synthetic lambda$getView$0$app-mahmoud-muezzin-ReciteScreen$3(ZLorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/view/View;)V
    .locals 0

    .line 0
    if-nez p1, :cond_0

    .line 178
    iget-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    invoke-virtual {p1, p2, p3, p4, p0}, Lapp/mahmoud/muezzin/ReciteScreen;->download(Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V

    :cond_0
    return-void
.end method
