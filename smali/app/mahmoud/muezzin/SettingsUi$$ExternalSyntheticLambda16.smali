.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Store;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;->f$1:Lapp/mahmoud/muezzin/Store;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 2

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda16;->f$1:Lapp/mahmoud/muezzin/Store;

    invoke-static {v0, v1, p1}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$build$13(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/view/View;)V

    return-void
.end method
