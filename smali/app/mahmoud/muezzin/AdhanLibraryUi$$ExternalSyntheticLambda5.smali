.class public final synthetic Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnErrorListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$2:Landroid/widget/LinearLayout;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$1:Lapp/mahmoud/muezzin/Store;

    iput-object p3, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$2:Landroid/widget/LinearLayout;

    return-void
.end method


# virtual methods
.method public final onError(Landroid/media/MediaPlayer;II)Z
    .locals 6

    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$1:Lapp/mahmoud/muezzin/Store;

    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda5;->f$2:Landroid/widget/LinearLayout;

    move-object v3, p1

    move v4, p2

    move v5, p3

    invoke-static/range {v0 .. v5}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->lambda$render$1(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;Landroid/media/MediaPlayer;II)Z

    move-result p1

    return p1
.end method
