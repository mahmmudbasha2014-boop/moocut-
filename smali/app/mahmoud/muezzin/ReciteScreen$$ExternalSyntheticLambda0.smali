.class public final synthetic Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Landroid/widget/EditText;

.field public final synthetic f$1:Ljava/util/ArrayList;

.field public final synthetic f$2:[Z

.field public final synthetic f$3:Landroid/widget/BaseAdapter;


# direct methods
.method public synthetic constructor <init>(Landroid/widget/EditText;Ljava/util/ArrayList;[ZLandroid/widget/BaseAdapter;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$0:Landroid/widget/EditText;

    iput-object p2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$1:Ljava/util/ArrayList;

    iput-object p3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$2:[Z

    iput-object p4, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$3:Landroid/widget/BaseAdapter;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    iget-object v0, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$0:Landroid/widget/EditText;

    iget-object v1, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$1:Ljava/util/ArrayList;

    iget-object v2, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$2:[Z

    iget-object v3, p0, Lapp/mahmoud/muezzin/ReciteScreen$$ExternalSyntheticLambda0;->f$3:Landroid/widget/BaseAdapter;

    invoke-static {v0, v1, v2, v3}, Lapp/mahmoud/muezzin/ReciteScreen;->lambda$build$1(Landroid/widget/EditText;Ljava/util/ArrayList;[ZLandroid/widget/BaseAdapter;)V

    return-void
.end method
