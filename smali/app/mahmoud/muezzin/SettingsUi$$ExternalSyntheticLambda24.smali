.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$1:I

.field public final synthetic f$2:Landroid/widget/TextView;

.field public final synthetic f$3:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$4:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$0:Lapp/mahmoud/muezzin/Store;

    iput p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$1:I

    iput-object p3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$2:Landroid/widget/TextView;

    iput-object p4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$3:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p5, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$4:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$0:Lapp/mahmoud/muezzin/Store;

    iget v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$1:I

    iget-object v2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$2:Landroid/widget/TextView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$3:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda24;->f$4:Ljava/lang/Runnable;

    move-object v5, p1

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$build$8(Lapp/mahmoud/muezzin/Store;ILandroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V

    return-void
.end method
