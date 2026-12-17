.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda12;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnPreparedListener;


# instance fields
.field public final synthetic f$0:Landroid/widget/TextView;


# direct methods
.method public synthetic constructor <init>(Landroid/widget/TextView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda12;->f$0:Landroid/widget/TextView;

    return-void
.end method


# virtual methods
.method public final onPrepared(Landroid/media/MediaPlayer;)V
    .locals 1

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda12;->f$0:Landroid/widget/TextView;

    invoke-static {v0, p1}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$play$9(Landroid/widget/TextView;Landroid/media/MediaPlayer;)V

    return-void
.end method
