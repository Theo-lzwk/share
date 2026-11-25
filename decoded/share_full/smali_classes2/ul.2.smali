.class public Lul;
.super Ljava/lang/Object;

# interfaces
.implements Lnl;


# direct methods
.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public O000000o()V
    .locals 0

    return-void
.end method

.method public O000000o(IZ)V
    .locals 0

    if-eqz p2, :cond_0

    invoke-static {p1}, Lo0o0OoO;->O0000OoO(I)Ljava/lang/String;

    move-result-object p1

    const/4 p2, 0x0

    invoke-static {p1, p2, p2}, LDz;->O000000o(Ljava/lang/CharSequence;II)V

    goto :goto_0

    :cond_0
    invoke-virtual {p0}, Lul;->O00000Oo()V

    :goto_0
    return-void
.end method

.method public O000000o(LoOoO0000;)V
    .locals 0

    return-void
.end method

.method public O000000o(Lyl;Z)V
    .locals 7

    const/4 v0, 0x0

    new-array v1, v0, [Ljava/lang/Object;

    invoke-virtual {p1}, Lyl;->O000000o()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_3

    invoke-static {}, LoOo0Oo0O;->O000Oo00()LoOo0Oo0O;

    move-result-object p2

    if-nez p2, :cond_0

    return-void

    :cond_0
    const-string v1, "billing_service_enable"

    invoke-static {v1, v0}, LGz;->O000000o(Ljava/lang/String;Z)Z

    move-result v1

    if-eqz v1, :cond_1

    const-string v1, "\u524d\u5f80Google Play"

    goto :goto_0

    :cond_1
    const v1, 0x7f1207ac

    invoke-static {v1}, Lo0o0OoO;->O0000OOo(I)Ljava/lang/String;

    move-result-object v1

    :goto_0
    invoke-virtual {p1}, Lyl;->O00000Oo()Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x1

    if-eqz v2, :cond_2

    invoke-virtual {p1}, Lyl;->O00000Oo()Ljava/lang/String;

    move-result-object v2

    goto :goto_1

    :cond_2
    const v2, 0x7f1207aa

    const/4 v4, 0x2

    new-array v4, v4, [Ljava/lang/Object;

    const-string v5, "3.9.6"

    aput-object v5, v4, v0

    invoke-virtual {p1}, Lyl;->O00000o()Ljava/lang/String;

    move-result-object v5

    aput-object v5, v4, v3

    invoke-static {v2, v4}, Lo0o0OoO;->O000000o(I[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    :goto_1
    invoke-static {p2}, LoOoOo000;->O00000Oo(Landroid/content/Context;)LoOoOo000;

    move-result-object v4

    invoke-virtual {v4, v3}, LoOoOo000;->O000000o(Z)LoOoOo000;

    const v5, 0x7f120804

    new-array v3, v3, [Ljava/lang/Object;

    invoke-virtual {p1}, Lyl;->O00000o()Ljava/lang/String;

    move-result-object v6

    aput-object v6, v3, v0

    invoke-virtual {p2, v5, v3}, Landroid/app/Activity;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    iget-object v3, v4, LoOoOo000;->O00000o:LoO0OOOOo;

    invoke-virtual {v3, p2}, LoO0OOOOo;->O00000Oo(Ljava/lang/CharSequence;)LoO0OOOOo;

    iget-object p2, v4, LoOoOo000;->O00000o:LoO0OOOOo;

    invoke-virtual {p2, v2}, LoO0OOOOo;->O000000o(Ljava/lang/CharSequence;)LoO0OOOOo;

    new-instance p2, Lql;

    invoke-direct {p2, p0}, Lql;-><init>(Lul;)V

    invoke-virtual {v4, v1, p2}, LoOoOo000;->O00000o0(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)LoOoOo000;

    const p2, 0x7f1207a6

    new-instance v1, Lpl;

    invoke-direct {v1, p0, p1}, Lpl;-><init>(Lul;Lyl;)V

    invoke-virtual {v4, p2, v1}, LoOoOo000;->O000000o(ILandroid/content/DialogInterface$OnClickListener;)LoOoOo000;

    const p2, 0x7f1207ab

    new-instance v1, Lol;

    invoke-direct {v1, p0, p1}, Lol;-><init>(Lul;Lyl;)V

    invoke-virtual {v4, p2, v1}, LoOoOo000;->O00000Oo(ILandroid/content/DialogInterface$OnClickListener;)LoOoOo000;

    invoke-virtual {v4, v0}, LoOoOo000;->O000000o(Z)LoOoOo000;

    invoke-virtual {v4}, LoOoOo000;->O00000o0()V

    goto :goto_2

    :cond_3
    if-eqz p2, :cond_4

    const p1, 0x7f12076c

    invoke-static {p1}, LDz;->O00000Oo(I)V

    goto :goto_2

    :cond_4
    invoke-virtual {p0}, Lul;->O00000Oo()V

    :goto_2
    return-void
.end method

.method public final O00000Oo()V
    .locals 5

    const/4 v0, 0x1

    const-string v1, "showUserGuide1.0"

    invoke-static {v1, v0}, LGz;->O000000o(Ljava/lang/String;Z)Z

    move-result v0

    const-string v2, "versionCode"

    const/16 v3, 0x39d

    const/4 v4, 0x0

    if-eqz v0, :cond_0

    invoke-static {v1, v4}, LGz;->O00000Oo(Ljava/lang/String;Z)V

    invoke-static {v2, v3}, LGz;->O00000o0(Ljava/lang/String;I)V

    goto :goto_0

    :cond_0
    invoke-static {v2, v4}, LGz;->O00000Oo(Ljava/lang/String;I)I

    move-result v0

    if-ge v0, v3, :cond_1

    invoke-static {v2, v3}, LGz;->O00000o0(Ljava/lang/String;I)V

    :cond_1
    :goto_0
    return-void
.end method
