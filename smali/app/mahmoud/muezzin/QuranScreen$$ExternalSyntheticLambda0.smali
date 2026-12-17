.class public final synthetic Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/widget/AdapterView$OnItemClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/QuranScreen;

.field public final synthetic f$1:Ljava/util/ArrayList;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;Ljava/util/ArrayList;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;->f$1:Ljava/util/ArrayList;

    return-void
.end method


# virtual methods
.method public final onItemClick(Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 7

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda0;->f$1:Ljava/util/ArrayList;

    move-object v2, p1

    move-object v3, p2

    move v4, p3

    move-wide v5, p4

    invoke-virtual/range {v0 .. v6}, Lapp/mahmoud/muezzin/QuranScreen;->lambda$showHits$6$app-mahmoud-muezzin-QuranScreen(Ljava/util/ArrayList;Landroid/widget/AdapterView;Landroid/view/View;IJ)V

    return-void
.end method
