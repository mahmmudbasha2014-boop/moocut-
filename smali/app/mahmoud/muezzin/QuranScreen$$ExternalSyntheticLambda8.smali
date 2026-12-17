.class public final synthetic Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:I

.field public final synthetic f$1:[I

.field public final synthetic f$2:Landroid/widget/TextView;

.field public final synthetic f$3:Landroid/widget/ScrollView;


# direct methods
.method public synthetic constructor <init>(I[ILandroid/widget/TextView;Landroid/widget/ScrollView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$0:I

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$1:[I

    iput-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$2:Landroid/widget/TextView;

    iput-object p4, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$3:Landroid/widget/ScrollView;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    iget v0, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$0:I

    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$1:[I

    iget-object v2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$2:Landroid/widget/TextView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda8;->f$3:Landroid/widget/ScrollView;

    invoke-static {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/QuranScreen;->lambda$reader$10(I[ILandroid/widget/TextView;Landroid/widget/ScrollView;)V

    return-void
.end method
