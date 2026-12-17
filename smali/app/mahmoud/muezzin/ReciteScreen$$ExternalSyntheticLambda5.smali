.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/widget/AdapterView$OnItemClickListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/ReciteScreen;

.field public final synthetic f$1:Lorg/json/JSONObject;

.field public final synthetic f$2:Lorg/json/JSONObject;

.field public final synthetic f$3:Ljava/util/ArrayList;

.field public final synthetic f$4:Landroid/widget/TextView;

.field public final synthetic f$5:Landroid/widget/SeekBar;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/ReciteScreen;Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;Landroid/widget/TextView;Landroid/widget/SeekBar;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$1:Lorg/json/JSONObject;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$2:Lorg/json/JSONObject;

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$3:Ljava/util/ArrayList;

    iput-object p5, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$4:Landroid/widget/TextView;

    iput-object p6, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$5:Landroid/widget/SeekBar;

    return-void
.end method


# virtual methods
.method public final onItemClick(Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 12

    move-object v0, p0

    iget-object v1, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$0:Lapp/mahmoud/muezzin/ReciteScreen;

    iget-object v2, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$1:Lorg/json/JSONObject;

    iget-object v3, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$2:Lorg/json/JSONObject;

    iget-object v4, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$3:Ljava/util/ArrayList;

    iget-object v5, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$4:Landroid/widget/TextView;

    iget-object v6, v0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda5;->f$5:Landroid/widget/SeekBar;

    move-object v7, p1

    move-object v8, p2

    move v9, p3

    move-wide/from16 v10, p4

    invoke-virtual/range {v1 .. v11}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$surahs$6$app-mahmoud-muezzin-ReciteScreen(Lorg/json/JSONObject;Lorg/json/JSONObject;Ljava/util/ArrayList;Landroid/widget/TextView;Landroid/widget/SeekBar;Landroid/widget/AdapterView;Landroid/view/View;IJ)V

    return-void
.end method
