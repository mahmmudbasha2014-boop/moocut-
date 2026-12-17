.class public final synthetic Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/AdhanService;

.field public final synthetic f$1:Landroid/media/MediaPlayer;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/AdhanService;Landroid/media/MediaPlayer;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;->f$0:Lapp/mahmoud/muezzin/AdhanService;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;->f$1:Landroid/media/MediaPlayer;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 2

    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;->f$0:Lapp/mahmoud/muezzin/AdhanService;

    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda2;->f$1:Landroid/media/MediaPlayer;

    invoke-virtual {v0, v1}, Lapp/mahmoud/muezzin/AdhanService;->lambda$play$2$app-mahmoud-muezzin-AdhanService(Landroid/media/MediaPlayer;)V

    return-void
.end method
