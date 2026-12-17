.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen$3;

.field public final synthetic f$1:Z

.field public final synthetic f$2:Lorg/json/JSONObject;

.field public final synthetic f$3:Lorg/json/JSONObject;

.field public final synthetic f$4:I


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen$3;ZLorg/json/JSONObject;Lorg/json/JSONObject;I)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/ReciteScreen$3;

    iput-boolean p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$1:Z

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$2:Lorg/json/JSONObject;

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$3:Lorg/json/JSONObject;

    iput p5, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$4:I

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$0:Lapp/mahmoud/muezzin/ReciteScreen$3;

    iget-boolean v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$1:Z

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$2:Lorg/json/JSONObject;

    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$3:Lorg/json/JSONObject;

    iget v4, p0, Lapp/mahmoud/muezzin/ReciteScreen$3$$ExternalSyntheticLambda0;->f$4:I

    move-object v5, p1

    invoke-virtual/range {v0 .. v5}, Lapp/mahmoud/muezzin/ReciteScreen$3;->lambda$getView$0$app-mahmoud-muezzin-ReciteScreen$3(ZLorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/view/View;)V

    return-void
.end method
