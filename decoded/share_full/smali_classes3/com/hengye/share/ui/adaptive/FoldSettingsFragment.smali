.class public final Lcom/hengye/share/ui/adaptive/FoldSettingsFragment;
.super LHl;
.implements Lcom/hengye/share/ui/adaptive/SplitPreference$ChoiceDialog;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, LHl;-><init>()V
    return-void
.end method

.method public O000000o(Landroid/os/Bundle;Ljava/lang/String;)V
    .locals 4
    iget-object v0, p0, LooOOo00;->O000OoOo:LOOOo0oO;
    if-eqz v0, :no_mgr
    const-string v1, "adaptive_window"
    iput-object v1, v0, LOOOo0oO;->O00000oo:Ljava/lang/String;
    const/4 v1, 0x0
    iput-object v1, v0, LOOOo0oO;->O00000o0:Landroid/content/SharedPreferences;
    :no_mgr
    invoke-virtual {p0}, LoOo00;->O000Oo0()LOO0OOO;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
    move-result-object v1
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v0
    const-string v2, "fold_settings"
    const-string v3, "xml"
    invoke-virtual {v1, v2, v3, v0}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
    move-result v0
    invoke-virtual {p0, v0}, LooOOo00;->O0000Ooo(I)V
    return-void
.end method

.method public getTitle()Ljava/lang/String;
    .locals 1
    const-string v0, "折叠屏与大屏"
    return-object v0
.end method

.method public O00000o0(Landroidx/preference/Preference;)Z
    .locals 2
    instance-of v0, p1, Landroidx/preference/TwoStatePreference;
    if-eqz v0, :dialog
    const/4 v0, 0x0
    return v0
    :dialog
    invoke-virtual {p1}, Landroidx/preference/Preference;->O0000OOo()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p0}, LoOo00;->O000Oo0()LOO0OOO;
    move-result-object v1
    invoke-static {v1, v0, p0}, Lcom/hengye/share/ui/adaptive/SplitPreference;->select(Landroid/app/Activity;Ljava/lang/String;Lcom/hengye/share/ui/adaptive/SplitPreference$ChoiceDialog;)Z
    move-result v0
    return v0
.end method

.method public choose(Ljava/lang/String;[Ljava/lang/CharSequence;ILandroid/content/DialogInterface$OnClickListener;)V
    .locals 2
    invoke-virtual {p0}, LoOo00;->O000Oo0()LOO0OOO;
    move-result-object v0
    invoke-static {v0}, LoOoOo000;->O00000Oo(Landroid/content/Context;)LoOoOo000;
    move-result-object v0
    iget-object v1, v0, LoOoOo000;->O00000o:LoO0OOOOo;
    invoke-virtual {v1, p1}, LoO0OOOOo;->O00000Oo(Ljava/lang/CharSequence;)LoO0OOOOo;
    invoke-virtual {v0, p2, p3, p4}, LoOoOo000;->O000000o([Ljava/lang/CharSequence;ILandroid/content/DialogInterface$OnClickListener;)LoOoOo000;
    invoke-virtual {v0}, LoOoOo000;->O00000o0()V
    return-void
.end method
