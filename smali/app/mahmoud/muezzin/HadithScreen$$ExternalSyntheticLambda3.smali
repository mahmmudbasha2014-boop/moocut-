.class public final synthetic Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/HadithScreen;

.field public final synthetic f$1:Landroid/widget/ListView;

.field public final synthetic f$2:Lapp/mahmoud/muezzin/Data$Book;

.field public final synthetic f$3:Ljava/util/ArrayList;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/HadithScreen;Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$1:Landroid/widget/ListView;

    iput-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$2:Lapp/mahmoud/muezzin/Data$Book;

    iput-object p4, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$3:Ljava/util/ArrayList;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$1:Landroid/widget/ListView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$2:Lapp/mahmoud/muezzin/Data$Book;

    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda3;->f$3:Ljava/util/ArrayList;

    invoke-virtual {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/HadithScreen;->lambda$book$3$app-mahmoud-muezzin-HadithScreen(Landroid/widget/ListView;Lapp/mahmoud/muezzin/Data$Book;Ljava/util/ArrayList;)V

    return-void
.end method
