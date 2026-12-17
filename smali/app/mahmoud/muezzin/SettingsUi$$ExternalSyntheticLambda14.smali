.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$1:Landroid/widget/TextView;

.field public final synthetic f$2:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$3:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$0:Lapp/mahmoud/muezzin/Store;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$1:Landroid/widget/TextView;

    iput-object p3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$2:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p4, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$3:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$0:Lapp/mahmoud/muezzin/Store;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$1:Landroid/widget/TextView;

    iget-object v2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$2:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v3, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda14;->f$3:Ljava/lang/Runnable;

    invoke-static {v0, v1, v2, v3, p1}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$build$26(Lapp/mahmoud/muezzin/Store;Landroid/widget/TextView;Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/view/View;)V

    return-void
.end method
