.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic f$0:[Z

.field public final synthetic f$1:Landroid/widget/TextView;

.field public final synthetic f$2:Landroid/widget/TextView;

.field public final synthetic f$3:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$0:[Z

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$1:Landroid/widget/TextView;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$2:Landroid/widget/TextView;

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$3:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$0:[Z

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$1:Landroid/widget/TextView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$2:Landroid/widget/TextView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda1;->f$3:Ljava/lang/Runnable;

    invoke-static {v0, v1, v2, v3, p1}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$build$2([ZLandroid/widget/TextView;Landroid/widget/TextView;Ljava/lang/Runnable;Landroid/view/View;)V

    return-void
.end method
