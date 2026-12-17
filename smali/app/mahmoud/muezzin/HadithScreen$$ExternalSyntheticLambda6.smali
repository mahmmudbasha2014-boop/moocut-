.class public final synthetic Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/widget/AdapterView$OnItemClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/HadithScreen;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Data$Book;

.field public final synthetic f$2:Ljava/util/ArrayList;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/HadithScreen;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$1:Lapp/mahmoud/muezzin/Data$Book;

    iput-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$2:Ljava/util/ArrayList;

    return-void
.end method


# virtual methods
.method public final onItemClick(Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 8

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$1:Lapp/mahmoud/muezzin/Data$Book;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda6;->f$2:Ljava/util/ArrayList;

    move-object v3, p1

    move-object v4, p2

    move v5, p3

    move-wide v6, p4

    invoke-virtual/range {v0 .. v7}, Lapp/mahmoud/muezzin/HadithScreen;->lambda$show$6$app-mahmoud-muezzin-HadithScreen(Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;Landroid/widget/AdapterView;Landroid/view/View;IJ)V

    return-void
.end method
