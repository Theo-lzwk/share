.class public Lcom/hengye/share/ui/widget/third/CustomBottomBar;
.super LPC;
.implements Lcom/hengye/share/ui/adaptive/AdaptiveWindow$Tabs;


# instance fields
.field public messageReminder:Z
.field public O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    invoke-direct {p0, p1}, LPC;-><init>(Landroid/content/Context;)V

    new-instance v0, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-direct {v0, p0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;-><init>(Landroid/view/ViewGroup;)V

    iput-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->attach()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    invoke-direct {p0, p1, p2}, LPC;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    new-instance v0, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-direct {v0, p0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;-><init>(Landroid/view/ViewGroup;)V

    iput-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->attach()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    invoke-direct {p0, p1, p2, p3}, LPC;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    new-instance v0, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-direct {v0, p0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;-><init>(Landroid/view/ViewGroup;)V

    iput-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->attach()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 1

    invoke-direct {p0, p1, p2, p3, p4}, LPC;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    new-instance v0, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-direct {v0, p0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;-><init>(Landroid/view/ViewGroup;)V

    iput-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->attach()V

    return-void
.end method


# virtual methods
.method protected dispatchDraw(Landroid/graphics/Canvas;)V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->ensureThemeCurrent()V

    :cond_0
    invoke-super {p0, p1}, LPC;->dispatchDraw(Landroid/graphics/Canvas;)V

    return-void
.end method

.method protected onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 1

    invoke-super {p0, p1}, LPC;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onConfigurationChanged()V

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->scheduleThemeRefresh()V

    :cond_0
    return-void
.end method

.method protected onAttachedToWindow()V
    .locals 1

    invoke-super {p0}, LPC;->onAttachedToWindow()V

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onItemsChanged()V

    :cond_0
    return-void
.end method

.method public onWindowFocusChanged(Z)V
    .locals 1

    invoke-super {p0, p1}, LPC;->onWindowFocusChanged(Z)V

    if-eqz p1, :cond_0

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onItemsChanged()V

    :cond_0
    return-void
.end method

.method public O000000o(IZ)V
    .locals 1

    invoke-super {p0, p1, p2}, LPC;->O000000o(IZ)V

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0, p1, p2}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onSelectionChanged(IZ)V

    :cond_0
    return-void
.end method

.method public onClick(Landroid/view/View;)V
    .locals 2

    invoke-super {p0, p1}, LPC;->onClick(Landroid/view/View;)V

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {p0}, LPC;->getCurrentTabPosition()I

    move-result v1

    const/4 p1, 0x1

    invoke-virtual {v0, v1, p1}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onSelectionChanged(IZ)V

    :cond_0
    return-void
.end method

.method public setItems(I)V
    .locals 1

    invoke-super {p0, p1}, LPC;->setItems(I)V

    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->onItemsChanged()V

    :cond_0
    return-void
.end method

.method public tabView(I)Landroid/view/View;
    .locals 1
    iget-object v0, p0, LPC;->O0000oo:Landroid/view/ViewGroup;
    if-eqz v0, :no_tab
    invoke-virtual {p0, p1}, LPC;->O00000Oo(I)LWC;
    move-result-object v0
    return-object v0
    :no_tab
    const/4 v0, 0
    return-object v0
.end method

.method public iconResource(I)I
    .locals 1
    iget-object v0, p0, LPC;->O0000oo:Landroid/view/ViewGroup;
    if-eqz v0, :empty
    invoke-virtual {p0, p1}, LPC;->O00000Oo(I)LWC;
    move-result-object v0
    if-eqz v0, :empty
    invoke-virtual {v0}, LWC;->getIconResId()I
    move-result v0
    return v0
    :empty
    const/4 v0, 0
    return v0
.end method

.method public surfaceColor()I
    .locals 1
    sget-object v0, LRy;->O000o0:LRy;
    iget v0, v0, LoOoOooO;->O000O0OO:I
    return v0
.end method
.method public openDrawer()V
    .locals 3
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v0
    const v1, 0x7f0a01e7
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
    move-result-object v1
    check-cast v1, LoOoOo0O0;
    const v2, 0x7f0a04b3
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;
    move-result-object v0
    if-eqz v1, :done
    if-eqz v0, :done
    const/4 v2, 1
    invoke-virtual {v1, v0, v2}, LoOoOo0O0;->O00000Oo(Landroid/view/View;Z)V
    :done
    return-void
.end method

.method public openSettings()V
    .locals 2
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {v0}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow;->owner(Landroid/content/Context;)Landroid/app/Activity;
    move-result-object v0
    instance-of v1, v0, Lcom/hengye/share/module/status/StatusActivity;
    if-eqz v1, :done
    check-cast v0, Lcom/hengye/share/module/status/StatusActivity;
    invoke-virtual {v0}, Lcom/hengye/share/module/status/StatusActivity;->openSettingsFromRail()V
    :done
    return-void
.end method

.method public toggleNightMode()V
    .locals 2
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {v0}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow;->owner(Landroid/content/Context;)Landroid/app/Activity;
    move-result-object v0
    instance-of v1, v0, Lcom/hengye/share/module/status/StatusActivity;
    if-eqz v1, :done
    check-cast v0, Lcom/hengye/share/module/status/StatusActivity;
    invoke-virtual {v0}, Lcom/hengye/share/module/status/StatusActivity;->toggleNightModeFromRail()V
    :done
    return-void
.end method

.method public isNightMode()Z
    .locals 1
    sget-object v0, LRy;->O000o0:LRy;
    iget-boolean v0, v0, LoOoOooO;->O0000o0:Z
    return v0
.end method
.method public shortHidden(Z)V
    .locals 1
    iget-object v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->O000000o:Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;
    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/widget/third/FloatingNavigationBarDelegate;->setShortWindowHidden(Z)V
    return-void
.end method

.method public accentColor()I
    .locals 1
    invoke-static {}, Lcom/hengye/share/ui/adaptive/BarColors;->accent()I
    move-result v0
    return v0
.end method

.method public hasBadge(I)Z
    .locals 1
    const/4 v0, 1
    if-ne p1, v0, :legacy_badge
    iget-boolean v0, p0, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->messageReminder:Z
    if-eqz v0, :legacy_badge
    return v0
    :legacy_badge
    invoke-virtual {p0, p1}, Lcom/hengye/share/ui/widget/third/CustomBottomBar;->tabView(I)Landroid/view/View;
    move-result-object v0
    if-eqz v0, :none
    check-cast v0, LWC;
    iget-object v0, v0, LWC;->O00000o:LRC;
    if-eqz v0, :none
    iget v0, v0, LRC;->O000000o:I
    if-lez v0, :none
    const/4 v0, 1
    return v0
    :none
    const/4 v0, 0
    return v0
.end method

.method public installTooltip(Landroid/view/View;)V
    .locals 1
    invoke-virtual {p1}, Landroid/view/View;->getContentDescription()Ljava/lang/CharSequence;
    move-result-object v0
    invoke-static {p1, v0}, LO00000oO;->O000000o(Landroid/view/View;Ljava/lang/CharSequence;)V
    return-void
.end method
.method public useStatusCards()Z
    .locals 1
    invoke-static {}, L_b;->O00O0oOO()Z
    move-result v0
    return v0
.end method
