.class public final synthetic Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/QuranScreen;

.field public final synthetic f$1:Landroid/widget/ListView;

.field public final synthetic f$2:Ljava/util/ArrayList;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/ListView;Ljava/util/ArrayList;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$1:Landroid/widget/ListView;

    iput-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$2:Ljava/util/ArrayList;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$1:Landroid/widget/ListView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda10;->f$2:Ljava/util/ArrayList;

    invoke-virtual {v0, v1, v2}, Lapp/mahmoud/muezzin/QuranScreen;->lambda$list$2$app-mahmoud-muezzin-QuranScreen(Landroid/widget/ListView;Ljava/util/ArrayList;)V

    return-void
.end method
