.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field public final synthetic f$1:Lorg/json/JSONObject;

.field public final synthetic f$2:Lorg/json/JSONObject;

.field public final synthetic f$3:I

.field public final synthetic f$4:Landroid/widget/BaseAdapter;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$1:Lorg/json/JSONObject;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$2:Lorg/json/JSONObject;

    iput p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$3:I

    iput-object p5, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$4:Landroid/widget/BaseAdapter;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$1:Lorg/json/JSONObject;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$2:Lorg/json/JSONObject;

    iget v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$3:I

    iget-object v4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda10;->f$4:Landroid/widget/BaseAdapter;

    invoke-virtual {v0, v1, v2, v3, v4}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$download$14$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONObject;ILandroid/widget/BaseAdapter;)V

    return-void
.end method
