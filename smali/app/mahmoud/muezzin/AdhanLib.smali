.class public Lapp/mahmoud/muezzin/AdhanLib;
.super Ljava/lang/Object;
.source "AdhanLib.java"


# static fields
.field public static final LIST:[[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 11

    const-string v0, "minshawi"

    const-string v1, "\u0645\u062d\u0645\u062f \u0635\u062f\u064a\u0642 \u0627\u0644\u0645\u0646\u0634\u0627\u0648\u064a"

    const-string v2, "\u0623\u0630\u0627\u0646 \u0643\u0627\u0645\u0644 \u2014 \u062a\u0633\u062c\u064a\u0644 \u062a\u0627\u0631\u064a\u062e\u064a"

    const-string v3, "Internet Archive"

    .line 5
    filled-new-array {v0, v1, v2, v3}, [Ljava/lang/String;

    move-result-object v4

    const-string v0, "\u0623\u0630\u0627\u0646 \u0627\u0644\u0642\u0627\u0647\u0631\u0629 \u0627\u0644\u0643\u0627\u0645\u0644"

    const-string v1, "islamweb / Internet Archive"

    const-string v2, "husary"

    const-string v5, "\u0645\u062d\u0645\u0648\u062f \u062e\u0644\u064a\u0644 \u0627\u0644\u062d\u0635\u0631\u064a"

    filled-new-array {v2, v5, v0, v1}, [Ljava/lang/String;

    move-result-object v5

    const-string v0, "Internet Archive (\u0623\u0631\u0634\u064a\u0641 \u0627\u0644\u0623\u0630\u0627\u0646)"

    const-string v1, "abdulbasit"

    const-string v2, "\u0639\u0628\u062f \u0627\u0644\u0628\u0627\u0633\u0637 \u0639\u0628\u062f \u0627\u0644\u0635\u0645\u062f"

    const-string v6, "\u0623\u0630\u0627\u0646 \u0643\u0627\u0645\u0644"

    filled-new-array {v1, v2, v6, v0}, [Ljava/lang/String;

    move-result-object v0

    const-string v1, "\u0627\u0644\u062d\u0631\u0645 \u0627\u0644\u0645\u0643\u064a \u2014 \u0627\u0644\u0634\u064a\u062e \u064a\u0648\u0646\u0633 \u062e\u0648\u062c\u0647"

    const-string v2, "\u0623\u0630\u0627\u0646 \u0645\u0646 \u0627\u0644\u0645\u0633\u062c\u062f \u0627\u0644\u062d\u0631\u0627\u0645"

    const-string v7, "haram"

    filled-new-array {v7, v1, v2, v3}, [Ljava/lang/String;

    move-result-object v7

    const-string v1, "\u0623\u0630\u0627\u0646 \u0645\u0646 \u0627\u0644\u0645\u0633\u062c\u062f \u0627\u0644\u0646\u0628\u0648\u064a"

    const-string v2, "Internet Archive (Muadhins of Masjid Nabawi)"

    const-string v3, "madinah"

    const-string v8, "\u0627\u0644\u0645\u0633\u062c\u062f \u0627\u0644\u0646\u0628\u0648\u064a \u2014 \u0627\u0644\u0634\u064a\u062e \u0633\u0627\u0645\u064a \u062f\u064a\u0648\u0644\u064a"

    filled-new-array {v3, v8, v1, v2}, [Ljava/lang/String;

    move-result-object v8

    const-string v1, "qatami"

    const-string v2, "\u0646\u0627\u0635\u0631 \u0627\u0644\u0642\u0637\u0627\u0645\u064a"

    const-string v3, "Public Domain Mark 1.0, Internet Archive (adhan.notifications)"

    filled-new-array {v1, v2, v6, v3}, [Ljava/lang/String;

    move-result-object v9

    const-string v1, "slimane"

    const-string v2, "\u0645\u062e\u062a\u0627\u0631 \u062d\u0627\u062c \u0633\u0644\u064a\u0645\u0627\u0646\u064a"

    filled-new-array {v1, v2, v6, v3}, [Ljava/lang/String;

    move-result-object v10

    move-object v6, v0

    filled-new-array/range {v4 .. v10}, [[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static exists(Ljava/lang/String;)Z
    .locals 5

    .line 21
    sget-object v0, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    array-length v1, v0

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    if-ge v3, v1, :cond_1

    aget-object v4, v0, v3

    aget-object v4, v4, v2

    invoke-virtual {v4, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_1
    return v2
.end method

.method public static name(Ljava/lang/String;)Ljava/lang/String;
    .locals 7

    .line 16
    sget-object v0, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    array-length v1, v0

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    const/4 v4, 0x1

    if-ge v3, v1, :cond_1

    aget-object v5, v0, v3

    aget-object v6, v5, v2

    invoke-virtual {v6, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_0

    aget-object p0, v5, v4

    return-object p0

    :cond_0
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Lapp/mahmoud/muezzin/AdhanLib;->LIST:[[Ljava/lang/String;

    aget-object p0, p0, v2

    aget-object p0, p0, v4

    return-object p0
.end method
