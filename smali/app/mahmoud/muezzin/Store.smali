.class public Lapp/mahmoud/muezzin/Store;
.super Ljava/lang/Object;
.source "Store.java"


# static fields
.field public static final CITIES:[[Ljava/lang/String;

.field public static final PRAYERS:[Ljava/lang/String;


# instance fields
.field final p:Landroid/content/SharedPreferences;


# direct methods
.method static constructor <clinit>()V
    .locals 38

    const-string v0, "\u0627\u0644\u0645\u063a\u0631\u0628"

    const-string v1, "\u0627\u0644\u0639\u0634\u0627\u0621"

    const-string v2, "\u0627\u0644\u0641\u062c\u0631"

    const-string v3, "\u0627\u0644\u0638\u0647\u0631"

    const-string v4, "\u0627\u0644\u0639\u0635\u0631"

    .line 7
    filled-new-array {v2, v3, v4, v0, v1}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Store;->PRAYERS:[Ljava/lang/String;

    const-string v0, "30.9227"

    const-string v1, "30.1870"

    const-string v2, "\u0623\u0628\u0648 \u0627\u0644\u0645\u0637\u0627\u0645\u064a\u0631\u060c \u0627\u0644\u0628\u062d\u064a\u0631\u0629"

    .line 8
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v3

    const-string v0, "30.4700"

    const-string v1, "\u062f\u0645\u0646\u0647\u0648\u0631"

    const-string v2, "31.0409"

    filled-new-array {v1, v2, v0}, [Ljava/lang/String;

    move-result-object v4

    const-string v0, "31.2001"

    const-string v1, "29.9187"

    const-string v5, "\u0627\u0644\u0625\u0633\u0643\u0646\u062f\u0631\u064a\u0629"

    filled-new-array {v5, v0, v1}, [Ljava/lang/String;

    move-result-object v5

    const-string v0, "30.0444"

    const-string v1, "31.2357"

    const-string v6, "\u0627\u0644\u0642\u0627\u0647\u0631\u0629"

    filled-new-array {v6, v0, v1}, [Ljava/lang/String;

    move-result-object v6

    const-string v0, "30.0131"

    const-string v1, "31.2089"

    const-string v7, "\u0627\u0644\u062c\u064a\u0632\u0629"

    filled-new-array {v7, v0, v1}, [Ljava/lang/String;

    move-result-object v7

    const-string v0, "30.7865"

    const-string v1, "31.0004"

    const-string v8, "\u0637\u0646\u0637\u0627"

    filled-new-array {v8, v0, v1}, [Ljava/lang/String;

    move-result-object v8

    const-string v0, "\u0627\u0644\u0645\u0646\u0635\u0648\u0631\u0629"

    const-string v1, "31.3785"

    filled-new-array {v0, v2, v1}, [Ljava/lang/String;

    move-result-object v9

    const-string v0, "30.5877"

    const-string v1, "31.5020"

    const-string v2, "\u0627\u0644\u0632\u0642\u0627\u0632\u064a\u0642"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v10

    const-string v0, "31.2653"

    const-string v1, "32.3019"

    const-string v2, "\u0628\u0648\u0631\u0633\u0639\u064a\u062f"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v11

    const-string v0, "30.5965"

    const-string v1, "32.2715"

    const-string v2, "\u0627\u0644\u0625\u0633\u0645\u0627\u0639\u064a\u0644\u064a\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v12

    const-string v0, "29.9668"

    const-string v1, "32.5498"

    const-string v2, "\u0627\u0644\u0633\u0648\u064a\u0633"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v13

    const-string v0, "30.5594"

    const-string v1, "31.0116"

    const-string v2, "\u0634\u0628\u064a\u0646 \u0627\u0644\u0643\u0648\u0645"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v14

    const-string v0, "31.1107"

    const-string v1, "30.9388"

    const-string v2, "\u0643\u0641\u0631 \u0627\u0644\u0634\u064a\u062e"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v15

    const-string v0, "31.4165"

    const-string v1, "31.8133"

    const-string v2, "\u062f\u0645\u064a\u0627\u0637"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v16

    const-string v0, "30.4660"

    const-string v1, "31.1848"

    const-string v2, "\u0628\u0646\u0647\u0627"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v17

    const-string v0, "29.3084"

    const-string v1, "30.8428"

    const-string v2, "\u0627\u0644\u0641\u064a\u0648\u0645"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v18

    const-string v0, "29.0661"

    const-string v1, "31.0994"

    const-string v2, "\u0628\u0646\u064a \u0633\u0648\u064a\u0641"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v19

    const-string v0, "28.1099"

    const-string v1, "30.7503"

    const-string v2, "\u0627\u0644\u0645\u0646\u064a\u0627"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v20

    const-string v0, "27.1809"

    const-string v1, "31.1837"

    const-string v2, "\u0623\u0633\u064a\u0648\u0637"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v21

    const-string v0, "26.5591"

    const-string v1, "31.6957"

    const-string v2, "\u0633\u0648\u0647\u0627\u062c"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v22

    const-string v0, "26.1551"

    const-string v1, "32.7160"

    const-string v2, "\u0642\u0646\u0627"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v23

    const-string v0, "25.6872"

    const-string v1, "32.6396"

    const-string v2, "\u0627\u0644\u0623\u0642\u0635\u0631"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v24

    const-string v0, "24.0889"

    const-string v1, "32.8998"

    const-string v2, "\u0623\u0633\u0648\u0627\u0646"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v25

    const-string v0, "27.2579"

    const-string v1, "33.8116"

    const-string v2, "\u0627\u0644\u063a\u0631\u062f\u0642\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v26

    const-string v0, "27.9158"

    const-string v1, "34.3300"

    const-string v2, "\u0634\u0631\u0645 \u0627\u0644\u0634\u064a\u062e"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v27

    const-string v0, "31.3543"

    const-string v1, "27.2373"

    const-string v2, "\u0645\u0631\u0633\u0649 \u0645\u0637\u0631\u0648\u062d"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v28

    const-string v0, "21.3891"

    const-string v1, "39.8579"

    const-string v2, "\u0645\u0643\u0629 \u0627\u0644\u0645\u0643\u0631\u0645\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v29

    const-string v0, "24.4686"

    const-string v1, "39.6142"

    const-string v2, "\u0627\u0644\u0645\u062f\u064a\u0646\u0629 \u0627\u0644\u0645\u0646\u0648\u0631\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v30

    const-string v0, "24.7136"

    const-string v1, "46.6753"

    const-string v2, "\u0627\u0644\u0631\u064a\u0627\u0636"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v31

    const-string v0, "21.5433"

    const-string v1, "39.1728"

    const-string v2, "\u062c\u062f\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v32

    const-string v0, "25.2048"

    const-string v1, "55.2708"

    const-string v2, "\u062f\u0628\u064a"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v33

    const-string v0, "29.3759"

    const-string v1, "47.9774"

    const-string v2, "\u0627\u0644\u0643\u0648\u064a\u062a"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v34

    const-string v0, "25.2854"

    const-string v1, "51.5310"

    const-string v2, "\u0627\u0644\u062f\u0648\u062d\u0629"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v35

    const-string v0, "31.9454"

    const-string v1, "35.9284"

    const-string v2, "\u0639\u0645\u0651\u0627\u0646"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v36

    const-string v0, "51.5072"

    const-string v1, "-0.1276"

    const-string v2, "\u0644\u0646\u062f\u0646"

    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    move-result-object v37

    filled-new-array/range {v3 .. v37}, [[Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string v0, "muezzin"

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p1

    iput-object p1, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    return-void
.end method

.method public static lastFiredWall(Landroid/content/Context;)J
    .locals 3

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 94
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "lastFiredWall"

    const-wide/16 v1, 0x0

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public static lastRearmWall(Landroid/content/Context;)J
    .locals 3

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 101
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rearmWall"

    const-wide/16 v1, 0x0

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public static lastRearmWhy(Landroid/content/Context;)Ljava/lang/String;
    .locals 2

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 100
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rearmWhy"

    const-string v1, ""

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static lastSetAt(Landroid/content/Context;)J
    .locals 3

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 89
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "lastSetAt"

    const-wide/16 v1, 0x0

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public static lastSetWall(Landroid/content/Context;)J
    .locals 3

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 90
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "lastSetWall"

    const-wide/16 v1, 0x0

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public static declared-synchronized log(Landroid/content/Context;Ljava/lang/String;)V
    .locals 6

    const-class v0, Lapp/mahmoud/muezzin/Store;

    monitor-enter v0

    :try_start_0
    const-string v1, "muezzin"

    const/4 v2, 0x0

    .line 57
    invoke-virtual {p0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 58
    new-instance v1, Ljava/text/SimpleDateFormat;

    const-string v3, "d/M HH:mm:ss"

    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    invoke-direct {v1, v3, v4}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v3, Ljava/util/Date;

    invoke-direct {v3}, Ljava/util/Date;-><init>()V

    invoke-virtual {v1, v3}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v1

    const-string v3, "log"

    const-string v4, ""

    .line 59
    invoke-interface {p0, v3, v4}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    .line 60
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_0

    new-array v3, v2, [Ljava/lang/String;

    goto :goto_0

    :cond_0
    const-string v4, "\n"

    invoke-virtual {v3, v4}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v3

    .line 61
    :goto_0
    new-instance v4, Ljava/lang/StringBuilder;

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "  "

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v4, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 62
    :goto_1
    array-length p1, v3

    const/16 v1, 0x27

    invoke-static {p1, v1}, Ljava/lang/Math;->min(II)I

    move-result p1

    if-ge v2, p1, :cond_1

    const-string p1, "\n"

    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    aget-object p1, v3, v2

    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v2, v2, 0x1

    goto :goto_1

    .line 63
    :cond_1
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string p1, "log"

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-interface {p0, p1, v1}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    monitor-exit v0

    return-void

    :catchall_0
    move-exception p0

    monitor-exit v0

    throw p0
.end method

.method public static setLastFired(Landroid/content/Context;J)V
    .locals 2

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 92
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "lastFiredWall"

    invoke-interface {p0, v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public static setLastRearm(Landroid/content/Context;Ljava/lang/String;J)V
    .locals 2

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 97
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "rearmWhy"

    .line 98
    invoke-interface {p0, v0, p1}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string p1, "rearmWall"

    invoke-interface {p0, p1, p2, p3}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public static setLastSet(Landroid/content/Context;J)V
    .locals 2

    const-string v0, "muezzin"

    const/4 v1, 0x0

    .line 86
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "lastSetAt"

    .line 87
    invoke-interface {p0, v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string p1, "lastSetWall"

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-interface {p0, p1, v0, v1}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method


# virtual methods
.method public adhanId(I)Ljava/lang/String;
    .locals 3

    .line 44
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "adhan"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const-string v1, "minshawi"

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lapp/mahmoud/muezzin/AdhanLib;->exists(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    move-object v1, p1

    :cond_0
    return-object v1
.end method

.method public adj(I)I
    .locals 3

    .line 42
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "adj"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p1

    return p1
.end method

.method public alarmType(J)Ljava/lang/String;
    .locals 3

    .line 105
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "ty"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const-string p2, ""

    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method public asked(Ljava/lang/String;)Z
    .locals 3

    .line 54
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "asked_"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    return p1
.end method

.method public declared-synchronized attempts(J)I
    .locals 3

    const-string v0, "pa"

    monitor-enter p0

    .line 82
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 p2, 0x0

    invoke-interface {v1, p1, p2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return p1

    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public autoPromptWall()J
    .locals 4

    .line 119
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "autoAskWall"

    const-wide/16 v2, 0x0

    invoke-interface {v0, v1, v2, v3}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public autoPrompted()Z
    .locals 3

    .line 116
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "autoAsk29"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public catchUpSeen()Z
    .locals 3

    .line 128
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "catchSeen"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public city()Ljava/lang/String;
    .locals 3

    .line 33
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    sget-object v1, Lapp/mahmoud/muezzin/Store;->CITIES:[[Ljava/lang/String;

    const/4 v2, 0x0

    aget-object v1, v1, v2

    aget-object v1, v1, v2

    const-string v2, "city"

    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public declared-synchronized claim(J)Z
    .locals 3

    const-string v0, "pa"

    const-string v1, "pl"

    monitor-enter p0

    .line 71
    :try_start_0
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    .line 72
    iget-object p2, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const/4 v0, 0x0

    invoke-interface {p2, v1, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz p2, :cond_0

    monitor-exit p0

    return v0

    .line 73
    :cond_0
    :try_start_1
    iget-object p2, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p2

    const/4 v2, 0x1

    invoke-interface {p2, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p2

    iget-object v1, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v1, p1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    add-int/2addr v0, v2

    invoke-interface {p2, p1, v0}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 74
    monitor-exit p0

    return v2

    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public clearLog()V
    .locals 2

    .line 68
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "log"

    invoke-interface {v0, v1}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public clearRepairPending()V
    .locals 2

    .line 115
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "repairPending"

    invoke-interface {v0, v1}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public exactAskWall()J
    .locals 4

    .line 124
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "exactAsk"

    const-wide/16 v2, 0x0

    invoke-interface {v0, v1, v2, v3}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public guardDone(Ljava/lang/String;)Z
    .locals 3

    .line 110
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "g_"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    return p1
.end method

.method public guardSeen()Z
    .locals 3

    .line 108
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "guard27"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public guardTriedWall()J
    .locals 4

    .line 121
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "gTried"

    const-wide/16 v2, 0x0

    invoke-interface {v0, v1, v2, v3}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public hijriAdj()I
    .locals 3

    .line 134
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "hijriAdj"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public keepAlive()Z
    .locals 3

    .line 130
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "keep"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public lastAyah()I
    .locals 3

    .line 139
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "lastAyah"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public lastReport()Ljava/lang/String;
    .locals 3

    .line 67
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "lastReport"

    const-string v2, ""

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public lastSurah()I
    .locals 3

    .line 138
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "lastSurah"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public lat()D
    .locals 4

    .line 34
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-wide v1, 0x403eec36113404eaL    # 30.9227

    invoke-static {v1, v2}, Ljava/lang/Double;->doubleToLongBits(D)J

    move-result-wide v1

    const-string v3, "lat"

    invoke-interface {v0, v3, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Double;->longBitsToDouble(J)D

    move-result-wide v0

    return-wide v0
.end method

.method public lng()D
    .locals 4

    .line 35
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-wide v1, 0x403e2fdf3b645a1dL    # 30.187

    invoke-static {v1, v2}, Ljava/lang/Double;->doubleToLongBits(D)J

    move-result-wide v1

    const-string v3, "lng"

    invoke-interface {v0, v3, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Double;->longBitsToDouble(J)D

    move-result-wide v0

    return-wide v0
.end method

.method public logText()Ljava/lang/String;
    .locals 3

    .line 65
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "log"

    const-string v2, "(\u0644\u0627 \u064a\u0648\u062c\u062f \u0633\u062c\u0644 \u0628\u0639\u062f)"

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public markCatchUpSeen()V
    .locals 3

    .line 129
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "catchSeen"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public markGuardSeen()V
    .locals 3

    .line 109
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "guard27"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public declared-synchronized markPlayed(J)V
    .locals 3

    const-string v0, "pd"

    monitor-enter p0

    .line 80
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 p2, 0x1

    invoke-interface {v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public migrateAdhan()V
    .locals 5

    .line 48
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "adhan23"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    .line 49
    :cond_0
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    :goto_0
    const/4 v3, 0x5

    if-ge v2, v3, :cond_1

    .line 50
    new-instance v3, Ljava/lang/StringBuilder;

    const-string v4, "adhan"

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    const-string v4, "minshawi"

    invoke-interface {v0, v3, v4}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    :cond_1
    const/4 v2, 0x1

    .line 51
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    .line 52
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public mode(I)I
    .locals 3

    .line 40
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "mode"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p1

    return p1
.end method

.method public declared-synchronized played(J)Z
    .locals 3

    const-string v0, "pd"

    monitor-enter p0

    .line 78
    :try_start_0
    iget-object v1, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 p2, 0x0

    invoke-interface {v1, p1, p2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return p1

    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public pre()I
    .locals 3

    .line 132
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "pre"

    const/4 v2, 0x5

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public quranSize()I
    .locals 3

    .line 136
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "qsize"

    const/16 v2, 0x1a

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public repairPendingWall()J
    .locals 4

    .line 113
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "repairPending"

    const-wide/16 v2, 0x0

    invoke-interface {v0, v1, v2, v3}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    return-wide v0
.end method

.method public resetKhatma()V
    .locals 4

    .line 143
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const/4 v1, 0x1

    :goto_0
    const/16 v2, 0x72

    if-gt v1, v2, :cond_0

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "read"

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v0, v2}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_0
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAdhanId(ILjava/lang/String;)V
    .locals 3

    .line 45
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "adhan"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAdj(II)V
    .locals 3

    .line 43
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "adj"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAlarmType(JLjava/lang/String;)V
    .locals 3

    .line 104
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "ty"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {v0, p1, p3}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAsked(Ljava/lang/String;)V
    .locals 3

    .line 55
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "asked_"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x1

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAutoPromptWall(J)V
    .locals 2

    .line 120
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "autoAskWall"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setAutoPrompted()V
    .locals 3

    .line 117
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "autoAsk29"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setCity(Ljava/lang/String;DD)V
    .locals 2

    .line 37
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "city"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    const-string v0, "lat"

    invoke-static {p2, p3}, Ljava/lang/Double;->doubleToLongBits(D)J

    move-result-wide p2

    invoke-interface {p1, v0, p2, p3}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    const-string p2, "lng"

    invoke-static {p4, p5}, Ljava/lang/Double;->doubleToLongBits(D)J

    move-result-wide p3

    invoke-interface {p1, p2, p3, p4}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setExactAskWall(J)V
    .locals 2

    .line 125
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "exactAsk"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setGuardDone(Ljava/lang/String;)V
    .locals 3

    .line 111
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "g_"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x1

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setGuardTriedWall(J)V
    .locals 2

    .line 122
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "gTried"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setHijriAdj(I)V
    .locals 2

    .line 135
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "hijriAdj"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setKeepAlive(Z)V
    .locals 2

    .line 131
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "keep"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setLast(II)V
    .locals 2

    .line 140
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "lastSurah"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    const-string v0, "lastAyah"

    invoke-interface {p1, v0, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setLastReport(Ljava/lang/String;)V
    .locals 2

    .line 66
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "lastReport"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setMode(II)V
    .locals 3

    .line 41
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "mode"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setPre(I)V
    .locals 2

    .line 133
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "pre"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setQuranSize(I)V
    .locals 2

    .line 137
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "qsize"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setRepairPending(J)V
    .locals 2

    .line 114
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "repairPending"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setSurahRead(IZ)V
    .locals 3

    .line 142
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "read"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setTasbih(I)V
    .locals 2

    .line 145
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "tasbih"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public setTasbihTarget(I)V
    .locals 2

    .line 147
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "tasbihT"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public surahRead(I)Z
    .locals 3

    .line 141
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "read"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v1, 0x0

    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    return p1
.end method

.method public tasbih()I
    .locals 3

    .line 144
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "tasbih"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method

.method public tasbihTarget()I
    .locals 3

    .line 146
    iget-object v0, p0, Lapp/mahmoud/muezzin/Store;->p:Landroid/content/SharedPreferences;

    const-string v1, "tasbihT"

    const/16 v2, 0x21

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    return v0
.end method
