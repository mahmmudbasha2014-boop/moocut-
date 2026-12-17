.class public final synthetic Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda1;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnErrorListener;


# instance fields
.field public final synthetic f$0:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda1;->f$0:Landroid/content/Context;

    return-void
.end method


# virtual methods
.method public final onError(Landroid/media/MediaPlayer;II)Z
    .locals 1

    iget-object v0, p0, Lapp/mahmoud/muezzin/DirectPlayer$$ExternalSyntheticLambda1;->f$0:Landroid/content/Context;

    invoke-static {v0, p1, p2, p3}, Lapp/mahmoud/muezzin/DirectPlayer;->lambda$play$1(Landroid/content/Context;Landroid/media/MediaPlayer;II)Z

    move-result p1

    return p1
.end method
