.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field public final synthetic f$1:Landroid/widget/BaseAdapter;

.field public final synthetic f$2:I


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Landroid/widget/BaseAdapter;I)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$1:Landroid/widget/BaseAdapter;

    iput p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$2:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$1:Landroid/widget/BaseAdapter;

    iget v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda8;->f$2:I

    invoke-virtual {v0, v1, v2}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$download$12$app-mahmoud-muezzin-ReciteScreen(Landroid/widget/BaseAdapter;I)V

    return-void
.end method
