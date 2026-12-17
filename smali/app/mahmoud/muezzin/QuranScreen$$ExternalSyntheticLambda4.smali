.class public final synthetic Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/widget/TextView$OnEditorActionListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/QuranScreen;

.field public final synthetic f$1:Landroid/widget/EditText;

.field public final synthetic f$2:Landroid/widget/ListView;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/QuranScreen;Landroid/widget/EditText;Landroid/widget/ListView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$1:Landroid/widget/EditText;

    iput-object p3, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$2:Landroid/widget/ListView;

    return-void
.end method


# virtual methods
.method public final onEditorAction(Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z
    .locals 6

    iget-object v0, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/QuranScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$1:Landroid/widget/EditText;

    iget-object v2, p0, Lapp/mahmoud/muezzin/QuranScreen$$ExternalSyntheticLambda4;->f$2:Landroid/widget/ListView;

    move-object v3, p1

    move v4, p2

    move-object v5, p3

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/QuranScreen;->lambda$list$4$app-mahmoud-muezzin-QuranScreen(Landroid/widget/EditText;Landroid/widget/ListView;Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z

    move-result p1

    return p1
.end method
