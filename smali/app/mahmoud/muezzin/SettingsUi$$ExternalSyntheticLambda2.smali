.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Landroid/widget/TextView;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$2:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$0:Landroid/widget/TextView;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$1:Lapp/mahmoud/muezzin/Store;

    iput-object p3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$2:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$0:Landroid/widget/TextView;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$1:Lapp/mahmoud/muezzin/Store;

    iget-object v2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda2;->f$2:Ljava/lang/Runnable;

    invoke-static {v0, v1, v2}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$build$5(Landroid/widget/TextView;Lapp/mahmoud/muezzin/Store;Ljava/lang/Runnable;)V

    return-void
.end method
