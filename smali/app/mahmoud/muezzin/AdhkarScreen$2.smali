.class Lapp/mahmoud/muezzin/AdhkarScreen$2;
.super Ljava/lang/Object;
.source "AdhkarScreen.java"

# interfaces
.implements Landroid/text/TextWatcher;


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

.field final synthetic val$ad:Landroid/widget/BaseAdapter;

.field final synthetic val$shown:Ljava/util/List;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/AdhkarScreen;Ljava/util/List;Landroid/widget/BaseAdapter;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 63
    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->this$0:Lapp/mahmoud/muezzin/AdhkarScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->val$shown:Ljava/util/List;

    iput-object p3, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->val$ad:Landroid/widget/BaseAdapter;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public afterTextChanged(Landroid/text/Editable;)V
    .locals 7

    .line 67
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    .line 68
    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->val$shown:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 69
    sget-object v0, Lapp/mahmoud/muezzin/Data;->adhkarCats:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_5

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    .line 70
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    const/4 v3, 0x1

    if-nez v2, :cond_2

    invoke-static {v1}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v2, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v2

    if-eqz v2, :cond_1

    goto :goto_1

    :cond_1
    const/4 v2, 0x0

    goto :goto_2

    :cond_2
    :goto_1
    move v2, v3

    :goto_2
    if-nez v2, :cond_4

    .line 71
    sget-object v4, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :cond_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_4

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lapp/mahmoud/muezzin/Data$Dhikr;

    iget-object v6, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;

    invoke-virtual {v6, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_3

    iget-object v5, v5, Lapp/mahmoud/muezzin/Data$Dhikr;->text:Ljava/lang/String;

    invoke-static {v5}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v5

    if-eqz v5, :cond_3

    goto :goto_3

    :cond_4
    move v3, v2

    :goto_3
    if-eqz v3, :cond_0

    .line 72
    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->val$shown:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 74
    :cond_5
    iget-object p1, p0, Lapp/mahmoud/muezzin/AdhkarScreen$2;->val$ad:Landroid/widget/BaseAdapter;

    invoke-virtual {p1}, Landroid/widget/BaseAdapter;->notifyDataSetChanged()V

    return-void
.end method

.method public beforeTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    return-void
.end method

.method public onTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    return-void
.end method
