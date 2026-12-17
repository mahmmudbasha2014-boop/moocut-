.class public final synthetic Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/ViewTreeObserver$OnScrollChangedListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/QuranScreen;

.field public final synthetic f$1:Landroid/widget/TextView;

.field public final synthetic f$2:Landroid/widget/ScrollView;

.field public final synthetic f$3:I

.field public final synthetic f$4:[I


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/TextView;Landroid/widget/ScrollView;I[I)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$1:Landroid/widget/TextView;

    iput-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$2:Landroid/widget/ScrollView;

    iput p4, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$3:I

    iput-object p5, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$4:[I

    return-void
.end method


# virtual methods
.method public final onScrollChanged()V
    .locals 5

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$1:Landroid/widget/TextView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$2:Landroid/widget/ScrollView;

    iget v3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$3:I

    iget-object v4, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda9;->f$4:[I

    invoke-virtual {v0, v1, v2, v3, v4}, Lapp/mahmoud/muezzin/QuranScreen;->lambda$reader$11$app-mahmoud-muezzin-QuranScreen(Landroid/widget/TextView;Landroid/widget/ScrollView;I[I)V

    return-void
.end method
