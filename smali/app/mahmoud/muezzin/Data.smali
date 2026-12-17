.class public Lapp/mahmoud/muezzin/Data;
.super Ljava/lang/Object;
.source "Data.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lapp/mahmoud/muezzin/Data$Dhikr;,
        Lapp/mahmoud/muezzin/Data$Book;
    }
.end annotation


# static fields
.field public static adhkar:Ljava/util/List; = null
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lapp/mahmoud/muezzin/Data$Dhikr;",
            ">;"
        }
    .end annotation
.end field

.field public static adhkarCats:Ljava/util/List; = null
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field public static ayahs:[Ljava/util/List; = null
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "[",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field static final books:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lapp/mahmoud/muezzin/Data$Book;",
            ">;"
        }
    .end annotation
.end field

.field static quranLoaded:Z = false

.field public static surahCount:[I = null

.field public static surahName:[Ljava/lang/String; = null

.field public static surahType:[Ljava/lang/String; = null

.field public static total:I = 0x185c


# direct methods
.method static constructor <clinit>()V
    .locals 2

    const/16 v0, 0x73

    new-array v1, v0, [Ljava/lang/String;

    .line 11
    sput-object v1, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    new-array v1, v0, [I

    .line 12
    sput-object v1, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    new-array v0, v0, [Ljava/lang/String;

    .line 13
    sput-object v0, Lapp/mahmoud/muezzin/Data;->surahType:[Ljava/lang/String;

    .line 67
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    sput-object v0, Lapp/mahmoud/muezzin/Data;->adhkarCats:Ljava/util/List;

    .line 68
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    sput-object v0, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    .line 95
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, Lapp/mahmoud/muezzin/Data;->books:Ljava/util/Map;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static ayah(II)Ljava/lang/String;
    .locals 1

    .line 45
    sget-object v0, Lapp/mahmoud/muezzin/Data;->ayahs:[Ljava/util/List;

    aget-object p0, v0, p0

    add-int/lit8 p1, p1, -0x1

    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/String;

    return-object p0
.end method

.method public static declared-synchronized book(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lapp/mahmoud/muezzin/Data$Book;
    .locals 4

    const-string v0, "h_"

    const-class v1, Lapp/mahmoud/muezzin/Data;

    monitor-enter v1

    .line 98
    :try_start_0
    sget-object v2, Lapp/mahmoud/muezzin/Data;->books:Ljava/util/Map;

    invoke-interface {v2, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lapp/mahmoud/muezzin/Data$Book;

    if-eqz v2, :cond_0

    .line 99
    iget-boolean v3, v2, Lapp/mahmoud/muezzin/Data$Book;->loaded:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz v3, :cond_0

    monitor-exit v1

    return-object v2

    .line 100
    :cond_0
    :try_start_1
    new-instance v2, Lapp/mahmoud/muezzin/Data$Book;

    invoke-direct {v2}, Lapp/mahmoud/muezzin/Data$Book;-><init>()V

    iput-object p1, v2, Lapp/mahmoud/muezzin/Data$Book;->id:Ljava/lang/String;

    iput-object p2, v2, Lapp/mahmoud/muezzin/Data$Book;->title:Ljava/lang/String;

    iput-object p3, v2, Lapp/mahmoud/muezzin/Data$Book;->note:Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 102
    :try_start_2
    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p3, ".txt"

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p0, p2}, Lapp/mahmoud/muezzin/Data;->reader(Landroid/content/Context;Ljava/lang/String;)Ljava/io/BufferedReader;

    move-result-object p0

    .line 104
    :goto_0
    invoke-virtual {p0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object p2

    const/4 p3, 0x1

    if-eqz p2, :cond_2

    const-string v0, "\t"

    const/4 v3, -0x1

    .line 105
    invoke-virtual {p2, v0, v3}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    move-result-object p2

    .line 106
    array-length v0, p2

    const/4 v3, 0x2

    if-ge v0, v3, :cond_1

    goto :goto_0

    .line 107
    :cond_1
    iget-object v0, v2, Lapp/mahmoud/muezzin/Data$Book;->nums:Ljava/util/List;

    const/4 v3, 0x0

    aget-object v3, p2, v3

    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget-object v0, v2, Lapp/mahmoud/muezzin/Data$Book;->texts:Ljava/util/List;

    aget-object v3, p2, p3

    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget-object v0, v2, Lapp/mahmoud/muezzin/Data$Book;->stripped:Ljava/util/List;

    aget-object p2, p2, p3

    invoke-static {p2}, Lapp/mahmoud/muezzin/Data;->strip(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    invoke-interface {v0, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 109
    :cond_2
    invoke-virtual {p0}, Ljava/io/BufferedReader;->close()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 111
    :try_start_3
    iput-boolean p3, v2, Lapp/mahmoud/muezzin/Data$Book;->loaded:Z

    .line 112
    sget-object p0, Lapp/mahmoud/muezzin/Data;->books:Ljava/util/Map;

    invoke-interface {p0, p1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 113
    monitor-exit v1

    return-object v2

    :catch_0
    move-exception p0

    .line 110
    :try_start_4
    new-instance p1, Ljava/lang/RuntimeException;

    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    throw p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    :catchall_0
    move-exception p0

    monitor-exit v1

    throw p0
.end method

.method public static declared-synchronized loadAdhkar(Landroid/content/Context;)V
    .locals 6

    const-class v0, Lapp/mahmoud/muezzin/Data;

    monitor-enter v0

    .line 71
    :try_start_0
    sget-object v1, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-nez v1, :cond_0

    monitor-exit v0

    return-void

    :cond_0
    :try_start_1
    const-string v1, "azkar.tsv"

    .line 73
    invoke-static {p0, v1}, Lapp/mahmoud/muezzin/Data;->reader(Landroid/content/Context;Ljava/lang/String;)Ljava/io/BufferedReader;

    move-result-object p0

    .line 75
    :cond_1
    :goto_0
    invoke-virtual {p0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_3

    const-string v2, "\t"

    const/4 v3, -0x1

    .line 76
    invoke-virtual {v1, v2, v3}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    move-result-object v1

    .line 77
    array-length v2, v1

    const/4 v3, 0x5

    if-ge v2, v3, :cond_2

    goto :goto_0

    .line 78
    :cond_2
    new-instance v2, Lapp/mahmoud/muezzin/Data$Dhikr;

    invoke-direct {v2}, Lapp/mahmoud/muezzin/Data$Dhikr;-><init>()V

    const/4 v3, 0x0

    .line 79
    aget-object v3, v1, v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    iput-object v3, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    const/4 v3, 0x1

    .line 80
    :try_start_2
    aget-object v4, v1, v3

    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v4

    invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I

    move-result v4

    iput v4, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->count:I
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_1

    :catch_0
    :try_start_3
    iput v3, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->count:I

    :goto_1
    const/4 v3, 0x2

    .line 81
    aget-object v3, v1, v3

    const-string v4, "\\n"

    const-string v5, "\n"

    invoke-virtual {v3, v4, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    iput-object v3, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->text:Ljava/lang/String;

    const/4 v3, 0x3

    .line 82
    aget-object v3, v1, v3

    const-string v4, "\\n"

    const-string v5, "\n"

    invoke-virtual {v3, v4, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v3

    iput-object v3, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->desc:Ljava/lang/String;

    const/4 v3, 0x4

    .line 83
    aget-object v1, v1, v3

    const-string v3, "\\n"

    const-string v4, "\n"

    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    iput-object v1, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->ref:Ljava/lang/String;

    .line 84
    sget-object v1, Lapp/mahmoud/muezzin/Data;->adhkar:Ljava/util/List;

    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 85
    sget-object v1, Lapp/mahmoud/muezzin/Data;->adhkarCats:Ljava/util/List;

    iget-object v3, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;

    invoke-interface {v1, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_1

    sget-object v1, Lapp/mahmoud/muezzin/Data;->adhkarCats:Ljava/util/List;

    iget-object v2, v2, Lapp/mahmoud/muezzin/Data$Dhikr;->cat:Ljava/lang/String;

    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 87
    :cond_3
    invoke-virtual {p0}, Ljava/io/BufferedReader;->close()V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 89
    monitor-exit v0

    return-void

    :catch_1
    move-exception p0

    .line 88
    :try_start_4
    new-instance v1, Ljava/lang/RuntimeException;

    invoke-direct {v1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    throw v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    :catchall_0
    move-exception p0

    monitor-exit v0

    throw p0
.end method

.method public static declared-synchronized loadQuran(Landroid/content/Context;)V
    .locals 8

    const-class v0, Lapp/mahmoud/muezzin/Data;

    monitor-enter v0

    .line 20
    :try_start_0
    sget-boolean v1, Lapp/mahmoud/muezzin/Data;->quranLoaded:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz v1, :cond_0

    monitor-exit v0

    return-void

    :cond_0
    :try_start_1
    const-string v1, "surahs.txt"

    .line 22
    invoke-static {p0, v1}, Lapp/mahmoud/muezzin/Data;->reader(Landroid/content/Context;Ljava/lang/String;)Ljava/io/BufferedReader;

    move-result-object v1

    .line 24
    :goto_0
    invoke-virtual {v1}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x0

    const/4 v4, 0x1

    if-eqz v2, :cond_1

    const-string v5, "\\|"

    .line 25
    invoke-virtual {v2, v5}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v2

    .line 26
    aget-object v3, v2, v3

    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v3

    .line 27
    sget-object v5, Lapp/mahmoud/muezzin/Data;->surahName:[Ljava/lang/String;

    aget-object v4, v2, v4

    const-string v6, "\u0633\u064f\u0648\u0631\u064e\u0629\u064f "

    const-string v7, ""

    invoke-virtual {v4, v6, v7}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    const-string v6, "\u0633\u0648\u0631\u0629 "

    const-string v7, ""

    invoke-virtual {v4, v6, v7}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    aput-object v4, v5, v3

    .line 28
    sget-object v4, Lapp/mahmoud/muezzin/Data;->surahCount:[I

    const/4 v5, 0x2

    aget-object v5, v2, v5

    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v5

    aput v5, v4, v3

    .line 29
    sget-object v4, Lapp/mahmoud/muezzin/Data;->surahType:[Ljava/lang/String;

    const/4 v5, 0x3

    aget-object v2, v2, v5

    aput-object v2, v4, v3

    goto :goto_0

    .line 31
    :cond_1
    invoke-virtual {v1}, Ljava/io/BufferedReader;->close()V

    const/16 v1, 0x73

    new-array v1, v1, [Ljava/util/List;

    .line 32
    sput-object v1, Lapp/mahmoud/muezzin/Data;->ayahs:[Ljava/util/List;

    move v1, v4

    :goto_1
    const/16 v2, 0x72

    if-gt v1, v2, :cond_2

    .line 33
    sget-object v2, Lapp/mahmoud/muezzin/Data;->ayahs:[Ljava/util/List;

    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    aput-object v5, v2, v1

    add-int/lit8 v1, v1, 0x1

    goto :goto_1

    :cond_2
    const-string v1, "quran.txt"

    .line 34
    invoke-static {p0, v1}, Lapp/mahmoud/muezzin/Data;->reader(Landroid/content/Context;Ljava/lang/String;)Ljava/io/BufferedReader;

    move-result-object p0

    .line 35
    :goto_2
    invoke-virtual {p0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_3

    const/16 v2, 0x7c

    .line 36
    invoke-virtual {v1, v2}, Ljava/lang/String;->indexOf(I)I

    move-result v5

    add-int/lit8 v6, v5, 0x1

    invoke-virtual {v1, v2, v6}, Ljava/lang/String;->indexOf(II)I

    move-result v2

    .line 37
    invoke-virtual {v1, v3, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v5

    .line 38
    sget-object v6, Lapp/mahmoud/muezzin/Data;->ayahs:[Ljava/util/List;

    aget-object v5, v6, v5

    add-int/2addr v2, v4

    invoke-virtual {v1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    invoke-interface {v5, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 40
    :cond_3
    invoke-virtual {p0}, Ljava/io/BufferedReader;->close()V

    .line 41
    sput-boolean v4, Lapp/mahmoud/muezzin/Data;->quranLoaded:Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 43
    monitor-exit v0

    return-void

    :catch_0
    move-exception p0

    .line 42
    :try_start_2
    new-instance v1, Ljava/lang/RuntimeException;

    invoke-direct {v1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    :catchall_0
    move-exception p0

    monitor-exit v0

    throw p0
.end method

.method static reader(Landroid/content/Context;Ljava/lang/String;)Ljava/io/BufferedReader;
    .locals 2
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 48
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object p0

    invoke-virtual {p0, p1}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;

    move-result-object p0

    .line 49
    new-instance p1, Ljava/io/BufferedReader;

    new-instance v0, Ljava/io/InputStreamReader;

    const-string v1, "UTF-8"

    invoke-direct {v0, p0, v1}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    const/high16 p0, 0x10000

    invoke-direct {p1, v0, p0}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;I)V

    return-object p1
.end method

.method public static strip(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 54
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(I)V

    const/4 v1, 0x0

    .line 55
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v2

    if-ge v1, v2, :cond_7

    .line 56
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v2

    const/16 v3, 0x64b

    if-lt v2, v3, :cond_0

    const/16 v3, 0x65f

    if-le v2, v3, :cond_6

    :cond_0
    const/16 v3, 0x670

    if-eq v2, v3, :cond_6

    const/16 v3, 0x6d6

    if-lt v2, v3, :cond_1

    const/16 v3, 0x6ed

    if-le v2, v3, :cond_6

    :cond_1
    const/16 v3, 0x640

    if-eq v2, v3, :cond_6

    const/16 v3, 0x8d3

    if-ne v2, v3, :cond_2

    goto :goto_3

    :cond_2
    const/16 v3, 0x623

    if-eq v2, v3, :cond_4

    const/16 v3, 0x625

    if-eq v2, v3, :cond_4

    const/16 v3, 0x622

    if-eq v2, v3, :cond_4

    const/16 v3, 0x671

    if-ne v2, v3, :cond_3

    goto :goto_1

    :cond_3
    const/16 v3, 0x649

    if-ne v2, v3, :cond_5

    const/16 v2, 0x64a

    goto :goto_2

    :cond_4
    :goto_1
    const/16 v2, 0x627

    .line 60
    :cond_5
    :goto_2
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    :cond_6
    :goto_3
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 62
    :cond_7
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method
