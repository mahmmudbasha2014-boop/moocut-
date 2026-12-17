.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field public final synthetic f$1:Lorg/json/JSONObject;

.field public final synthetic f$2:Lorg/json/JSONArray;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONArray;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$1:Lorg/json/JSONObject;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$2:Lorg/json/JSONArray;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 3

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$1:Lorg/json/JSONObject;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda4;->f$2:Lorg/json/JSONArray;

    invoke-virtual {v0, v1, v2, p1, p2}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$pickMoshaf$5$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONArray;Landroid/content/DialogInterface;I)V

    return-void
.end method
