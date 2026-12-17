.class public final synthetic Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda1;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnErrorListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/AdhanService;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/AdhanService;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/AdhanService;

    return-void
.end method


# virtual methods
.method public final onError(Landroid/media/MediaPlayer;II)Z
    .locals 1

    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanService$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/AdhanService;

    invoke-virtual {v0, p1, p2, p3}, Lapp/mahmoud/muezzin/AdhanService;->lambda$play$1$app-mahmoud-muezzin-AdhanService(Landroid/media/MediaPlayer;II)Z

    move-result p1

    return p1
.end method
