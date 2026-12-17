.class public final synthetic Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Landroid/widget/TextView$OnEditorActionListener;


# instance fields
.field public final synthetic f$0:Lapp/mahmoud/muezzin/HadithScreen;

.field public final synthetic f$1:[Lapp/mahmoud/muezzin/Data$Book;

.field public final synthetic f$2:Landroid/widget/EditText;

.field public final synthetic f$3:Landroid/widget/ListView;


# direct methods
.method public synthetic constructor <init>(Lapp/mahmoud/muezzin/HadithScreen;[Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/EditText;Landroid/widget/ListView;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iput-object p2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$1:[Lapp/mahmoud/muezzin/Data$Book;

    iput-object p3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$2:Landroid/widget/EditText;

    iput-object p4, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$3:Landroid/widget/ListView;

    return-void
.end method


# virtual methods
.method public final onEditorAction(Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z
    .locals 7

    iget-object v0, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$0:Lapp/mahmoud/muezzin/HadithScreen;

    iget-object v1, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$1:[Lapp/mahmoud/muezzin/Data$Book;

    iget-object v2, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$2:Landroid/widget/EditText;

    iget-object v3, p0, Lapp/mahmoud/muezzin/HadithScreen$$ExternalSyntheticLambda1;->f$3:Landroid/widget/ListView;

    move-object v4, p1

    move v5, p2

    move-object v6, p3

    invoke-virtual/range {v0 .. v6}, Lapp/mahmoud/muezzin/HadithScreen;->lambda$book$5$app-mahmoud-muezzin-HadithScreen([Lapp/mahmoud/muezzin/Data$Book;Landroid/widget/EditText;Landroid/widget/ListView;Landroid/widget/TextView;ILandroid/view/KeyEvent;)Z

    move-result p1

    return p1
.end method
