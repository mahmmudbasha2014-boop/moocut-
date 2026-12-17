.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$2:Landroid/widget/TextView;

.field public final synthetic f$3:Landroid/widget/TextView;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$1:Lapp/mahmoud/muezzin/Store;

    iput-object p3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$2:Landroid/widget/TextView;

    iput-object p4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$3:Landroid/widget/TextView;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$1:Lapp/mahmoud/muezzin/Store;

    iget-object v2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$2:Landroid/widget/TextView;

    iget-object v3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda15;->f$3:Landroid/widget/TextView;

    invoke-static {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$build$2(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Landroid/widget/TextView;)V

    return-void
.end method
