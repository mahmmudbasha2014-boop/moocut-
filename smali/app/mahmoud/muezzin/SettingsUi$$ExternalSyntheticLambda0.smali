.class public final synthetic Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;->f$1:Ljava/lang/Runnable;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 2

    iget-object v0, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/SettingsUi$$ExternalSyntheticLambda0;->f$1:Ljava/lang/Runnable;

    invoke-static {v0, v1, p1, p2}, Lapp/mahmoud/muezzin/SettingsUi;->lambda$pickCity$0(Lapp/mahmoud/muezzin/MainActivity;Ljava/lang/Runnable;Landroid/content/DialogInterface;I)V

    return-void
.end method
