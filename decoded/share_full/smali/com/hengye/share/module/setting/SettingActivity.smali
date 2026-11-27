.class public Lcom/hengye/share/module/setting/SettingActivity;
.super Lcom/hengye/share/module/setting/SettingChildActivity;

# interfaces
.implements Lcom/hengye/share/ui/adaptive/SettingsSheet$Host;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lcom/hengye/share/module/setting/SettingActivity$O000000o;
    }
.end annotation


# instance fields
.field private childClass:Ljava/lang/Class;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/lang/Class<",
            "*>;"
        }
    .end annotation
.end field

.field private childFragment:LoOo00;

.field private childStateLoaded:Z

.field private rootFragment:LXb;

.field private settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;


# direct methods
.method public constructor <init>()V
    .locals 0

    invoke-direct {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;-><init>()V

    return-void
.end method


# Read the restored tag once. After an asynchronous removal the field is authoritative.
.method private currentChildFragment()LoOo00;
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->childFragment:LoOo00;
    if-nez v0, :done

    iget-boolean v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childStateLoaded:Z
    if-nez v1, :done

    invoke-virtual {p0}, LOO0OOO;->O00oOooo()LOO0o0;
    move-result-object v0
    const-string v1, "settings_child"
    invoke-virtual {v0, v1}, LOO0o0;->O00000Oo(Ljava/lang/String;)LoOo00;
    move-result-object v0

    const/4 v1, 0x1
    iput-boolean v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childStateLoaded:Z
    if-eqz v0, :done

    iput-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->childFragment:LoOo00;
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v1
    iput-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childClass:Ljava/lang/Class;

    :done
    return-object v0
.end method


# virtual methods
.method public O00000o0(Ljava/lang/String;)V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    if-eqz v0, :cond_0

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->onFragmentTitle(Ljava/lang/String;)V

    return-void

    :cond_0
    invoke-super {p0, p1}, Lcom/hengye/share/module/setting/SettingChildActivity;->O00000o0(Ljava/lang/String;)V

    return-void
.end method

.method public O000Oo0o()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->handleBack()Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->closeSettingsActivity()V

    return-void
.end method

.method public O000Ooo()I
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public O000o()Z
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->shouldUseSheet(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x0

    return v0

    :cond_0
    invoke-super {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;->O000o()Z

    move-result v0

    return v0
.end method

.method public O000o00O()Ljava/lang/CharSequence;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->currentToolbarTitle()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_0
    invoke-virtual {p0}, Landroid/app/Activity;->getTitle()Ljava/lang/CharSequence;

    move-result-object v0

    return-object v0
.end method

.method public O000oOO0()Z
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->shouldUseSheet(Landroid/app/Activity;)Z

    move-result v0

    xor-int/lit8 v0, v0, 0x1

    return v0
.end method

.method public O000oOo()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->shouldUseSheet(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->applyTranslucentSystemBars(Landroid/app/Activity;)V

    return-void

    :cond_0
    invoke-super {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;->O000oOo()V

    return-void
.end method

.method public O000oOo0()V
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->shouldUseSheet(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-super {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;->O000oOo0()V

    return-void
.end method

.method public O000oo0O()V
    .locals 0

    return-void
.end method

.method public O000ooO0()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->closeSettingsActivity()V

    return-void
.end method

.method public O00O0Oo()Z
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public applyToolbarTitle(Ljava/lang/String;)V
    .locals 0

    invoke-super {p0, p1}, Lcom/hengye/share/module/setting/SettingChildActivity;->O00000o0(Ljava/lang/String;)V

    return-void
.end method

.method public bindOuterToolbar()V
    .locals 0

    invoke-virtual {p0}, LoOo0OOoO;->O000o00o()V

    return-void
.end method

.method public clearChildFragment()V
    .locals 2

    invoke-direct {p0}, Lcom/hengye/share/module/setting/SettingActivity;->currentChildFragment()LoOo00;
    move-result-object v1
    if-eqz v1, :done

    invoke-virtual {p0}, LOO0OOO;->O00oOooo()LOO0o0;
    move-result-object v0
    invoke-virtual {v0}, LOO0o0;->O000000o()LOO0oOOo;
    move-result-object v0
    invoke-virtual {v0, v1}, LOO0oOOo;->O00000o0(LoOo00;)LOO0oOOo;
    invoke-virtual {v0}, LOO0oOOo;->O00000Oo()I

    const/4 v1, 0x0
    iput-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childFragment:LoOo00;
    iput-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childClass:Ljava/lang/Class;

    :done
    return-void
.end method

.method public closeSettingsActivity()V
    .locals 0

    invoke-virtual {p0}, LoOo0OOoO;->finish()V

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->suppressLegacyCloseTransition(Landroid/app/Activity;)V

    return-void
.end method

.method public defaultChildClass()Ljava/lang/Class;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/lang/Class<",
            "*>;"
        }
    .end annotation

    const-class v0, LTb;

    return-object v0
.end method

.method public ensureRootFragment(I)V
    .locals 3

    invoke-virtual {p0}, LOO0OOO;->O00oOooo()LOO0o0;

    move-result-object v0

    const-string v1, "settings_root"

    invoke-virtual {v0, v1}, LOO0o0;->O00000Oo(Ljava/lang/String;)LoOo00;

    move-result-object v2

    instance-of v2, v2, LXb;

    if-eqz v2, :cond_0

    invoke-virtual {v0, v1}, LOO0o0;->O00000Oo(Ljava/lang/String;)LoOo00;

    move-result-object v0

    check-cast v0, LXb;

    iput-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->rootFragment:LXb;

    return-void

    :cond_0
    new-instance v2, LXb;

    invoke-direct {v2}, LXb;-><init>()V

    iput-object v2, p0, Lcom/hengye/share/module/setting/SettingActivity;->rootFragment:LXb;

    invoke-virtual {v0}, LOO0o0;->O000000o()LOO0oOOo;

    move-result-object v0

    invoke-virtual {v0, p1, v2, v1}, LOO0oOOo;->O000000o(ILoOo00;Ljava/lang/String;)LOO0oOOo;

    invoke-virtual {v0}, LOO0oOOo;->O00000Oo()I

    return-void
.end method

.method public finishHost()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->closeSettingsActivity()V

    return-void
.end method

.method public getChildTitle()Ljava/lang/String;
    .locals 2

    invoke-direct {p0}, Lcom/hengye/share/module/setting/SettingActivity;->currentChildFragment()LoOo00;
    move-result-object v0

    if-eqz v0, :cond_2

    :try_start_0
    instance-of v1, v0, LHl;

    if-eqz v1, :cond_1

    check-cast v0, LHl;

    invoke-virtual {v0}, LHl;->getTitle()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_1
    instance-of v1, v0, Lcom/hengye/share/module/util/FragmentActivity$O000000o;

    if-eqz v1, :cond_2

    check-cast v0, Lcom/hengye/share/module/util/FragmentActivity$O000000o;

    invoke-interface {v0}, Lcom/hengye/share/module/util/FragmentActivity$O000000o;->getTitle()Ljava/lang/String;

    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object v0

    :catch_0
    :cond_2
    const/4 v0, 0x0

    return-object v0
.end method

.method public getRootTitle()Ljava/lang/String;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->rootFragment:LXb;

    if-eqz v0, :cond_0

    :try_start_0
    invoke-virtual {v0}, LXb;->getTitle()Ljava/lang/String;

    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object v0

    :catch_0
    :cond_0
    const v0, 0x7f12080e

    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public hasChildFragment()Z
    .locals 1

    invoke-direct {p0}, Lcom/hengye/share/module/setting/SettingActivity;->currentChildFragment()LoOo00;
    move-result-object v0
    if-eqz v0, :empty

    const/4 v0, 0x1
    return v0

    :empty
    const/4 v0, 0x0
    return v0
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 1

    invoke-super {p0, p1}, Lcom/hengye/share/module/setting/SettingChildActivity;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->onConfigurationChanged()V

    :cond_0
    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .locals 1

    invoke-super {p0, p1}, Lcom/hengye/share/module/setting/SettingChildActivity;->onCreate(Landroid/os/Bundle;)V

    invoke-static {}, LQwa;->O000000o()LQwa;

    move-result-object v0

    invoke-virtual {v0, p0}, LQwa;->O00000Oo(Ljava/lang/Object;)V

    invoke-static {p0, p0, p1}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->install(Landroid/app/Activity;Lcom/hengye/share/ui/adaptive/SettingsSheet$Host;Landroid/os/Bundle;)Lcom/hengye/share/ui/adaptive/SettingsSheet;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->showSettingUpdateDialog()V

    return-void
.end method

.method public onDestroy()V
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->onDestroy()V

    const/4 v1, 0x0

    iput-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;

    :cond_0
    sget-object v0, LoOoOO000;->O00000o0:Ljava/util/HashMap;

    invoke-virtual {v0}, Ljava/util/HashMap;->clear()V

    invoke-super {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;->onDestroy()V

    invoke-static {}, LQwa;->O000000o()LQwa;

    move-result-object v0

    invoke-virtual {v0, p0}, LQwa;->O00000o0(Ljava/lang/Object;)V

    return-void
.end method

.method public onResume()V
    .locals 1

    invoke-super {p0}, Lcom/hengye/share/module/setting/SettingChildActivity;->onResume()V
    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->isSheetActive(Landroid/app/Activity;)Z
    move-result v0
    if-eqz v0, :done
    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->applyTranslucentSystemBars(Landroid/app/Activity;)V

    :done
    return-void
.end method

.method public onSaveInstanceState(Landroid/os/Bundle;)V
    .locals 2

    invoke-super {p0, p1}, Lcom/hengye/share/module/setting/SettingChildActivity;->onSaveInstanceState(Landroid/os/Bundle;)V

    iget-object v0, p0, Lcom/hengye/share/module/setting/SettingActivity;->settingsSheet:Lcom/hengye/share/ui/adaptive/SettingsSheet;
    if-eqz v0, :done
    iget-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childClass:Ljava/lang/Class;
    invoke-virtual {v0, p1, v1}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->saveNavigationState(Landroid/os/Bundle;Ljava/lang/Class;)V

    :done
    return-void
.end method

.method public initialChildClass()Ljava/lang/Class;
    .locals 3

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
    move-result-object v0
    const-class v1, Lrc;
    const-class v2, Lmc;
    invoke-static {v0, v1, v2}, Lcom/hengye/share/ui/adaptive/SettingsSheet;->initialFragmentClass(Landroid/content/Intent;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/Class;
    move-result-object v0
    return-object v0
.end method

.method public onSettingBackEvent(Lcom/hengye/share/module/setting/SettingActivity$O000000o;)V
    .locals 0
    .annotation runtime L_wa;
        threadMode = .enum Lorg/greenrobot/eventbus/ThreadMode;->MAIN:Lorg/greenrobot/eventbus/ThreadMode;
    .end annotation

    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->O000Oo0o()V

    return-void
.end method

.method public showChildFragment(ILjava/lang/Class;)Ljava/lang/String;
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(I",
            "Ljava/lang/Class<",
            "*>;)",
            "Ljava/lang/String;"
        }
    .end annotation

    if-eqz p2, :no_title

    invoke-direct {p0}, Lcom/hengye/share/module/setting/SettingActivity;->currentChildFragment()LoOo00;
    move-result-object v0
    if-eqz v0, :create

    iget-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childClass:Ljava/lang/Class;
    if-eq v1, p2, :title

    :create
    :try_start_0
    invoke-virtual {p2}, Ljava/lang/Class;->newInstance()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, LoOo00;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :no_title

    invoke-virtual {p0}, LOO0OOO;->O00oOooo()LOO0o0;
    move-result-object v2
    invoke-virtual {v2}, LOO0o0;->O000000o()LOO0oOOo;
    move-result-object v2
    if-eqz v0, :add
    invoke-virtual {v2, v0}, LOO0oOOo;->O00000o0(LoOo00;)LOO0oOOo;

    :add
    const-string v3, "settings_child"
    const/4 v0, 0x1
    invoke-virtual {v2, p1, v1, v3, v0}, LOO0oOOo;->O000000o(ILoOo00;Ljava/lang/String;I)V
    invoke-virtual {v2}, LOO0oOOo;->O00000Oo()I

    iput-object v1, p0, Lcom/hengye/share/module/setting/SettingActivity;->childFragment:LoOo00;
    iput-object p2, p0, Lcom/hengye/share/module/setting/SettingActivity;->childClass:Ljava/lang/Class;
    :title
    invoke-virtual {p0}, Lcom/hengye/share/module/setting/SettingActivity;->getChildTitle()Ljava/lang/String;
    move-result-object v0
    return-object v0

    :no_title
    const/4 v0, 0x0
    return-object v0
.end method

.method public showSettingUpdateDialog()V
    .locals 4

    const-string v0, "showSettingUpdateVersion"

    const/4 v1, 0x0

    invoke-static {v0, v1}, LGz;->O00000Oo(Ljava/lang/String;I)I

    move-result v2

    const/16 v3, 0x1f

    if-ne v2, v3, :cond_0

    return-void

    :cond_0
    invoke-static {v0, v3}, LGz;->O00000o0(Ljava/lang/String;I)V

    invoke-static {}, LGz;->O0000oO()Z

    move-result v0

    if-eqz v0, :cond_1

    return-void

    :cond_1
    invoke-static {p0}, LoOoOo000;->O00000Oo(Landroid/content/Context;)LoOoOo000;

    move-result-object v0

    invoke-virtual {v0, v1}, LoOoOo000;->O000000o(Z)LoOoOo000;

    const v2, 0x7f12013f

    invoke-virtual {v0, v2}, LoOoOo000;->O00000Oo(I)LoOoOo000;

    const-string v2, "\u65b0\u589e Share\u5b9e\u9a8c\u5ba4-\u65b0\u7248\u79c1\u4fe1\u6d88\u606f\n\u65b0\u589e \u9605\u8bfb\u4e60\u60ef-\u8bb0\u5f55\u70ed\u641c\u67e5\u770b\u5386\u53f2\n\u65b0\u589e \u9605\u8bfb\u4e60\u60ef-\u89c6\u9891\u64ad\u653e\u5f00\u542f\u4e13\u8f91\u6a21\u5f0f\n"

    iget-object v3, v0, LoOoOo000;->O00000o:LoO0OOOOo;

    invoke-virtual {v3, v2}, LoO0OOOOo;->O000000o(Ljava/lang/CharSequence;)LoO0OOOOo;

    const v2, 0x7f12013c

    const/4 v3, 0x0

    invoke-virtual {v0, v2, v3}, LoOoOo000;->O00000o0(ILandroid/content/DialogInterface$OnClickListener;)LoOoOo000;

    invoke-virtual {v0, v1}, LoOoOo000;->O000000o(Z)LoOoOo000;

    invoke-virtual {v0}, LoOoOo000;->O00000o0()V

    return-void
.end method
