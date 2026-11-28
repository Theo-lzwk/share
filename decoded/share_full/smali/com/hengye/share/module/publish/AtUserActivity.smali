.class public Lcom/hengye/share/module/publish/AtUserActivity;
.super LooO0000O;

# interfaces
.implements Lcom/hengye/share/ui/widget/SearchView$O000000o;


# instance fields
.field public O000O0Oo:Landroid/view/View;


# direct methods
.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, LooO0000O;-><init>()V

    return-void
.end method

.method public static O000000o(Landroid/content/Context;)Landroid/content/Intent;
    .locals 2

    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcom/hengye/share/module/publish/AtUserActivity;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-static {}, LGz;->O0000o0()Ljava/lang/String;

    move-result-object p0

    const-string v1, "uid"

    invoke-virtual {v0, v1, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const-string p0, "viewMode"

    const/4 v1, 0x1

    invoke-virtual {v0, p0, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    return-object v0
.end method

.method public static O000000o(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;
    .locals 1

    const/4 v0, 0x0

    invoke-static {p0, p1, v0}, Lcom/hengye/share/module/publish/AtUserActivity;->O000000o(Landroid/content/Context;Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    move-result-object p0

    return-object p0
.end method

.method public static O000000o(Landroid/content/Context;Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;
    .locals 2

    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcom/hengye/share/module/publish/AtUserActivity;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string p0, "uid"

    invoke-virtual {v0, p0, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    new-instance p0, Landroid/os/Bundle;

    invoke-direct {p0}, Landroid/os/Bundle;-><init>()V

    const-string p1, "sendContent"

    invoke-virtual {p0, p1, p2}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    const-string p1, "bundle"

    invoke-virtual {v0, p1, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Bundle;)Landroid/content/Intent;

    return-object v0
.end method


# virtual methods
.method public O0000OOo()Landroid/view/View;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/publish/AtUserActivity;->O000O0Oo:Landroid/view/View;

    if-nez v0, :cond_0

    const v0, 0x7f0a0210

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/publish/AtUserActivity;->O000O0Oo:Landroid/view/View;

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/publish/AtUserActivity;->O000O0Oo:Landroid/view/View;

    return-object v0
.end method

.method public O000oo0O()LoOo00;
    .locals 4

    new-instance v0, LSm;

    invoke-direct {v0}, LSm;-><init>()V

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v1

    if-eqz v1, :cond_2

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v2

    invoke-virtual {v2}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    move-result-object v2

    if-nez v2, :cond_0

    new-instance v2, Landroid/os/Bundle;

    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

    :cond_0
    invoke-virtual {v1}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object v3

    if-eqz v3, :cond_1

    invoke-virtual {v1}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object v1

    const-string v3, "uri"

    invoke-virtual {v2, v3, v1}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    :cond_1
    invoke-virtual {v0, v2}, LoOo00;->O0000o00(Landroid/os/Bundle;)V

    :cond_2
    return-object v0
.end method

.method public O000Oo0o()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->handleActivityBack(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, LooO0000O;->O000Oo0o()V

    return-void
.end method

.method public O000o0O()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->interceptCloseTransition(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, LooO0000O;->O000o0O()V

    return-void
.end method

.method public O000oOo()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->applyActivityStatusBar(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, LooO0000O;->O000oOo()V

    return-void
.end method

.method public O000oOo0()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->shouldUseActivitySheet(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, LooO0000O;->O000oOo0()V

    return-void
.end method

.method public O00O0Oo()Z
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->shouldUseActivitySheet(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x0

    return v0

    :cond_0
    invoke-super {p0}, LooO0000O;->O00O0Oo()Z

    move-result v0

    return v0
.end method

.method public finish()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->interceptFinish(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, LooO0000O;->finish()V

    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    invoke-super {p0, p1}, LooO0000O;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->onActivityConfigChanged(Landroid/app/Activity;)V

    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .locals 0

    invoke-super {p0, p1}, LooO0000O;->onCreate(Landroid/os/Bundle;)V

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->installActivity(Landroid/app/Activity;)V

    return-void
.end method

.method public onDestroy()V
    .locals 0

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->onActivityDestroy(Landroid/app/Activity;)V

    invoke-super {p0}, LooO0000O;->onDestroy()V

    return-void
.end method

.method public onResume()V
    .locals 0

    invoke-super {p0}, LooO0000O;->onResume()V

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/PublishSheet;->onActivityResume(Landroid/app/Activity;)V

    return-void
.end method
