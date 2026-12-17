.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnCompletionListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field public final synthetic f$1:I

.field public final synthetic f$2:Ljava/util/ArrayList;

.field public final synthetic f$3:Lorg/json/JSONObject;

.field public final synthetic f$4:Lorg/json/JSONObject;

.field public final synthetic f$5:Landroid/widget/TextView;

.field public final synthetic f$6:Landroid/widget/SeekBar;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;ILjava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;Landroid/widget/TextView;Landroid/widget/SeekBar;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$1:I

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$2:Ljava/util/ArrayList;

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$3:Lorg/json/JSONObject;

    iput-object p5, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$4:Lorg/json/JSONObject;

    iput-object p6, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$5:Landroid/widget/TextView;

    iput-object p7, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$6:Landroid/widget/SeekBar;

    return-void
.end method


# virtual methods
.method public final onCompletion(Landroid/media/MediaPlayer;)V
    .locals 8

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$1:I

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$2:Ljava/util/ArrayList;

    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$3:Lorg/json/JSONObject;

    iget-object v4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$4:Lorg/json/JSONObject;

    iget-object v5, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$5:Landroid/widget/TextView;

    iget-object v6, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda13;->f$6:Landroid/widget/SeekBar;

    move-object v7, p1

    invoke-virtual/range {v0 .. v7}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$play$10$app-mahmoud-muezzin-ReciteScreen(ILjava/util/ArrayList;Lorg/json/JSONObject;Lorg/json/JSONObject;Landroid/widget/TextView;Landroid/widget/SeekBar;Landroid/media/MediaPlayer;)V

    return-void
.end method
