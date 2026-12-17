.class public final synthetic Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

.field public final synthetic f$1:Z


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/DiagnoseScreen;Z)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;->f$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    iput-boolean p2, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;->f$1:Z

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 2

    iget-object v0, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;->f$0:Lapp/mahmoud/muezzin/DiagnoseScreen;

    iget-boolean v1, p0, Lapp/mahmoud/muezzin/DiagnoseScreen$$ExternalSyntheticLambda15;->f$1:Z

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/DiagnoseScreen;->lambda$redraw$4$app-mahmoud-muezzin-DiagnoseScreen(Z)V

    return-void
.end method
