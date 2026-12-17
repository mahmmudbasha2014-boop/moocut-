.class public final synthetic Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/media/MediaPlayer$OnCompletionListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/MainActivity;

.field public final synthetic f$1:Lapp/mahmoud/muezzin/Store;

.field public final synthetic f$2:Landroid/widget/LinearLayout;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iput-object p2, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$1:Lapp/mahmoud/muezzin/Store;

    iput-object p3, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$2:Landroid/widget/LinearLayout;

    return-void
.end method


# virtual methods
.method public final onCompletion(Landroid/media/MediaPlayer;)V
    .locals 3

    iget-object v0, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$0:Lapp/mahmoud/muezzin/MainActivity;

    iget-object v1, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$1:Lapp/mahmoud/muezzin/Store;

    iget-object v2, p0, Lapp/mahmoud/muezzin/AdhanLibraryUi$$ExternalSyntheticLambda4;->f$2:Landroid/widget/LinearLayout;

    invoke-static {v0, v1, v2, p1}, Lapp/mahmoud/muezzin/AdhanLibraryUi;->lambda$render$0(Lapp/mahmoud/muezzin/MainActivity;Lapp/mahmoud/muezzin/Store;Landroid/widget/LinearLayout;Landroid/media/MediaPlayer;)V

    return-void
.end method
