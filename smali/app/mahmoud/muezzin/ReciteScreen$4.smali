.class Lapp/mahmoud/muezzin/ReciteScreen$4;
.super Ljava/lang/Object;
.source "ReciteScreen.java"

# interfaces
.implements Landroid/widget/SeekBar$OnSeekBarChangeListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lapp/mahmoud/muezzin/ReciteScreen;->surahs(Lorg/json/JSONObject;Lorg/json/JSONObject;)Landroid/view/View;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lapp/mahmoud/muezzin/ReciteScreen;


# direct methods
.method constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;)V
    .locals 0

    .line 186
    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$4;->this$0:Lapp/mahmoud/muezzin/ReciteScreen;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onProgressChanged(Landroid/widget/SeekBar;IZ)V
    .locals 0

    if-eqz p3, :cond_0

    .line 187
    sget-object p1, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    if-eqz p1, :cond_0

    sget-boolean p1, Lapp/mahmoud/muezzin/ReciteScreen;->prepared:Z

    if-eqz p1, :cond_0

    sget-object p1, Lapp/mahmoud/muezzin/ReciteScreen;->mp:Landroid/media/MediaPlayer;

    invoke-virtual {p1, p2}, Landroid/media/MediaPlayer;->seekTo(I)V

    :cond_0
    return-void
.end method

.method public onStartTrackingTouch(Landroid/widget/SeekBar;)V
    .locals 0

    return-void
.end method

.method public onStopTrackingTouch(Landroid/widget/SeekBar;)V
    .locals 0

    return-void
.end method
