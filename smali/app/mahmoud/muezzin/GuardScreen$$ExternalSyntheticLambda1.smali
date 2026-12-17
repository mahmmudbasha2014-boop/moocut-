.class public final synthetic Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/GuardScreen;

.field public final synthetic f$1:Z


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/GuardScreen;Z)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/GuardScreen;

    iput-boolean p2, p0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;->f$1:Z

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 2

    iget-object v0, p0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/GuardScreen;

    iget-boolean v1, p0, Lapp/mahmoud/muezzin/GuardScreen$$ExternalSyntheticLambda1;->f$1:Z

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/GuardScreen;->lambda$redraw$3$app-mahmoud-muezzin-GuardScreen(Z)V

    return-void
.end method
