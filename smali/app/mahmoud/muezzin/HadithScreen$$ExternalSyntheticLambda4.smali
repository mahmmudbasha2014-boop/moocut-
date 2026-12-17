.class public final synthetic Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/HadithScreen;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Data$Book;

.field public final synthetic f$2:Ljava/lang/String;

.field public final synthetic f$3:Landroid/widget/ListView;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/HadithScreen;Lapp/mahmoud/muezzin/Data$Book;Ljava/lang/String;Landroid/widget/ListView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$1:Lapp/mahmoud/muezzin/Data$Book;

    iput-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$2:Ljava/lang/String;

    iput-object p4, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$3:Landroid/widget/ListView;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$1:Lapp/mahmoud/muezzin/Data$Book;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$2:Ljava/lang/String;

    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda4;->f$3:Landroid/widget/ListView;

    invoke-virtual {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/HadithScreen;->lambda$book$4$app-mahmoud-muezzin-HadithScreen(Lapp/mahmoud/muezzin/Data$Book;Ljava/lang/String;Landroid/widget/ListView;)V

    return-void
.end method
