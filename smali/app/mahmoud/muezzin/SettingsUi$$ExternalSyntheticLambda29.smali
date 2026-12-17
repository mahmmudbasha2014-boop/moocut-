.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Landroid/widget/EditText;

.field public final synthetic f$2:Landroid/widget/EditText;

.field public final synthetic f$3:Landroid/widget/EditText;

.field public final synthetic f$4:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$1:Landroid/widget/EditText;

    iput-object p3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$2:Landroid/widget/EditText;

    iput-object p4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$3:Landroid/widget/EditText;

    iput-object p5, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$4:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 7

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$1:Landroid/widget/EditText;

    iget-object v2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$2:Landroid/widget/EditText;

    iget-object v3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$3:Landroid/widget/EditText;

    iget-object v4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda29;->f$4:Ljava/lang/Runnable;

    move-object v5, p1

    move v6, p2

    invoke-static/range {v0 .. v6}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$manualCity$1(Lapp/mahmoud/muezzin/MainActivity;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/Runnable;Landroid/content/DialogInterface;I)V

    return-void
.end method
