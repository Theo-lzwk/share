.class public Lcom/hengye/share/module/media/MediaPlayerActivity;
.super LooO00000;

# interfaces
.implements Landroid/view/View$OnClickListener;
.implements LoOooo00O$O000000o;
.implements Lcom/hengye/share/ui/adaptive/PlayerChrome$Host;
.implements Lcom/hengye/share/ui/adaptive/PlayerMoreSheet$Host;


# instance fields
.field public O000O0Oo:Loo00O;

.field public O000O0o:Z

.field public O000O0o0:Loo00oOoO;

.field public O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

.field public O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

.field public O000OO:Landroid/widget/TextView;

.field public O000OO00:Landroid/view/View;

.field public O000OO0o:Landroid/view/View;

.field public O000OOOo:Landroid/view/View;

.field public O000OOo:Landroid/view/View;

.field public O000OOo0:Landroid/view/View;

.field public O000OOoO:Landroid/view/View;

.field public O000OOoo:Z

.field public O000Oo0:LoOooOO00;

.field public O000Oo00:Ljava/lang/Runnable;

.field public O000Oo0O:LoOooO$O00000Oo;

.field public O00oOoOo:Ljava/lang/String;

.field public playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

.field public videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

.field public moreSheet:Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

.field public splitDetailPending:Z

.field public detailLaunchedFromCapsule:Z

.field public resumeAfterReturn:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    invoke-direct {p0}, LooO00000;-><init>()V

    invoke-static {}, Lo0o0OoO;->O0000O0o()Ljava/util/ArrayList;

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o:Z

    new-instance v0, LoooO0O0o;

    invoke-direct {v0, p0}, LoooO0O0o;-><init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo00:Ljava/lang/Runnable;

    new-instance v0, LoooO0O;

    invoke-direct {v0, p0}, LoooO0O;-><init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo0:LoOooOO00;

    new-instance v0, LoooOOo0O;

    invoke-direct {v0, p0}, LoooOOo0O;-><init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo0O:LoOooO$O00000Oo;

    return-void
.end method

.method public static O000000o(Landroid/content/Context;Loo00O;Ljava/lang/String;Loo00oOoO;)Landroid/content/Intent;
    .locals 2

    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcom/hengye/share/module/media/MediaPlayerActivity;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    new-instance p0, Landroid/os/Bundle;

    invoke-direct {p0}, Landroid/os/Bundle;-><init>()V

    const-string v1, "statusId"

    invoke-virtual {p0, v1, p2}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const-string p2, "status"

    invoke-virtual {p0, p2, p1}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    const-string p1, "url"

    invoke-virtual {p0, p1, p3}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    const-string p1, "bundle"

    invoke-virtual {v0, p1, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Bundle;)Landroid/content/Intent;

    return-object v0
.end method

.method public static synthetic O000000o(Lcom/hengye/share/module/media/MediaPlayerActivity;)V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000oo0O()V

    return-void
.end method

.method public static synthetic O000000o(Lcom/hengye/share/module/media/MediaPlayerActivity;F)V
    .locals 0

    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000000o(F)V

    return-void
.end method

.method public static synthetic O000000o(Lcom/hengye/share/module/media/MediaPlayerActivity;II)V
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getPaddingTop()I

    move-result v1

    iget-object p0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    move-result p0

    invoke-virtual {v0, p1, v1, p2, p0}, Landroid/view/View;->setPadding(IIII)V

    return-void
.end method

.method public static synthetic O000000o(Lcom/hengye/share/module/media/MediaPlayerActivity;Z)V
    .locals 0

    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000Oo0(Z)V

    return-void
.end method

.method public static synthetic O00000Oo(Lcom/hengye/share/module/media/MediaPlayerActivity;)Lcom/hengye/share/module/video/view/ShareMediaPlayerView;
    .locals 0

    iget-object p0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    return-object p0
.end method

.method public static synthetic O00000Oo(Lcom/hengye/share/module/media/MediaPlayerActivity;Z)V
    .locals 0

    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000OOo(Z)V

    return-void
.end method

.method public static synthetic O00000o0(Lcom/hengye/share/module/media/MediaPlayerActivity;)Landroid/view/View;
    .locals 0

    iget-object p0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    return-object p0
.end method


# virtual methods
.method public final O000000o(F)V
    .locals 1
    iget-object p1,p0,Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;
    const/4 v0,0
    invoke-virtual {p1,v0}, Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;->setResizeMode(I)V
    return-void
.end method

.method public O00000o0(I)V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_legacy

    return-void

    :cond_legacy
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    invoke-virtual {v0, p1}, Landroid/view/View;->setVisibility(I)V

    if-nez p1, :cond_0

    const/4 p1, 0x1

    goto :goto_0

    :cond_0
    const/4 p1, 0x0

    :goto_0
    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000Oo0(Z)V

    return-void
.end method

.method public O00000o0(Landroid/content/Intent;)V
    .locals 1

    const-string v0, "bundle"

    invoke-virtual {p1, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;

    move-result-object p1

    if-eqz p1, :cond_0

    const-string v0, "statusId"

    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    const-string v0, "status"

    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    move-result-object v0

    check-cast v0, Loo00O;

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    const-string v0, "url"

    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    move-result-object p1

    check-cast p1, Loo00oOoO;

    iput-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    :cond_0
    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    if-eqz p1, :cond_1

    invoke-virtual {p1}, Loo00oOoO;->O0000ooO()I

    :cond_1
    return-void
.end method

.method public final O0000OOo(Z)V
    .locals 4

    if-eqz p1, :cond_0

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->getScreenLockHelper()LLn;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->getScreenLockHelper()LLn;

    move-result-object v0

    invoke-virtual {v0}, LLn;->O000000o()V

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOo:Landroid/view/View;

    const/4 v1, 0x0

    const/16 v2, 0x8

    if-eqz p1, :cond_1

    const/4 v3, 0x0

    goto :goto_0

    :cond_1
    const/16 v3, 0x8

    :goto_0
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoO:Landroid/view/View;

    if-eqz p1, :cond_2

    const/16 v3, 0x8

    goto :goto_1

    :cond_2
    const/4 v3, 0x0

    :goto_1
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz p1, :cond_3

    const/16 v1, 0x8

    :cond_3
    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    return-void
.end method

.method public final O0000Oo0(Z)V
    .locals 2

    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->isEmbedded(Landroid/app/Activity;)Z

    move-result v1

    if-eqz v1, :cond_not_embedded

    invoke-virtual {v0}, Landroid/view/View;->getSystemUiVisibility()I

    move-result p1

    const/16 v1, -0x1003

    and-int/2addr p1, v1

    invoke-virtual {v0, p1}, Landroid/view/View;->setSystemUiVisibility(I)V

    return-void

    :cond_not_embedded
    invoke-virtual {v0}, Landroid/view/View;->getSystemUiVisibility()I

    move-result v1

    if-eqz p1, :cond_1

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O0000oO()Z

    move-result p1

    if-nez p1, :cond_1

    or-int/lit8 p1, v1, 0x0

    iget-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoo:Z

    if-eqz v1, :cond_0

    const/16 v1, -0x1003

    goto :goto_0

    :cond_0
    const/16 v1, -0x1001

    :goto_0
    and-int/2addr p1, v1

    goto :goto_2

    :cond_1
    iget-boolean p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoo:Z

    if-eqz p1, :cond_2

    const/16 p1, 0x1002

    goto :goto_1

    :cond_2
    const/16 p1, 0x1000

    :goto_1
    or-int/2addr p1, v1

    :goto_2
    invoke-virtual {v0, p1}, Landroid/view/View;->setSystemUiVisibility(I)V

    return-void
.end method

.method public O0000o0o()V
    .locals 0

    return-void
.end method

.method public O0000oOO()V
    .locals 0

    return-void
.end method

.method public O0000oOo()V
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    if-eqz v0, :cond_0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, LoOooo00O;->setReplayState(Z)V

    :cond_0
    const/4 v0, 0x6

    invoke-virtual {p0, v0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->onPlaybackStateChanged(I)V

    return-void
.end method

.method public O0000oo0()V
    .locals 0

    return-void
.end method

.method public O000Oo0o()V
    .locals 1

    :try_start_0
    iget-object v0, p0, LO000O0OO;->O00000oo:Landroidx/activity/OnBackPressedDispatcher;

    invoke-virtual {v0}, Landroidx/activity/OnBackPressedDispatcher;->O000000o()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method public O000Ooo()I
    .locals 1

    const v0, 0x7f0d002e

    return v0
.end method

.method public O000oO0()Z
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public O000oO00()Z
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public O000oO0o()Z
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public O000oOO0()Z
    .locals 1

    const/4 v0, 0x0

    return v0
.end method

.method public final O000oo0O()V
    .locals 4

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

    if-nez v0, :cond_0

    return-void

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O0000oO()Z

    move-result v0

    invoke-virtual {p0}, LoOo0OOoO;->O000o000()LoOo0OoOO;

    move-result-object v1

    if-eqz v1, :cond_1

    if-nez v0, :cond_disable_swipe

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->isEmbedded(Landroid/app/Activity;)Z

    move-result v2

    if-eqz v2, :cond_enable_swipe

    :cond_disable_swipe
    const/4 v2, 0x0

    goto :goto_swipe

    :cond_enable_swipe
    const/4 v2, 0x1

    :goto_swipe
    invoke-virtual {v1, v2}, LoOo0OoOO;->O000000o(Z)V

    :cond_1
    const/4 v1, 0x0

    if-eqz v0, :cond_2

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

    invoke-virtual {v2, v1}, Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;->setResizeMode(I)V

    goto :goto_0

    :cond_2
    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

    invoke-virtual {v2}, Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;->getAspectRatio()F

    move-result v2

    invoke-virtual {p0, v2}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000000o(F)V

    :goto_0
    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v2, :cond_bars_off

    invoke-virtual {v2}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->isShown()Z

    move-result v2

    goto :goto_bars

    :cond_bars_off
    const/4 v2, 0x0

    :goto_bars
    invoke-virtual {p0, v2}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000Oo0(Z)V

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO0o:Landroid/view/View;

    invoke-virtual {v2, v1}, Landroid/view/View;->setFitsSystemWindows(Z)V

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO0o:Landroid/view/View;

    invoke-virtual {v2, v1, v1, v1, v1}, Landroid/view/View;->setPadding(IIII)V

    return-void
.end method

.method public O00O0Oo()Z
    .locals 2

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1a

    if-eq v0, v1, :cond_0

    const/4 v0, 0x1

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    return v0
.end method

.method public dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_chrome_pass

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->consumeBackKey(Landroid/view/KeyEvent;)Z

    move-result v0

    if-eqz v0, :cond_chrome_pass

    const/4 v0, 0x1

    return v0

    :cond_chrome_pass
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-nez v0, :cond_0

    invoke-super {p0, p1}, LO000oO0O;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z

    move-result p1

    return p1

    :cond_0
    invoke-super {p0, p1}, LO000oO0O;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z

    move-result v0

    if-nez v0, :cond_2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0, p1}, LoOooo0O;->O000000o(Landroid/view/KeyEvent;)Z

    move-result p1

    if-eqz p1, :cond_1

    goto :goto_0

    :cond_1
    const/4 p1, 0x0

    goto :goto_1

    :cond_2
    :goto_0
    const/4 p1, 0x1

    :goto_1
    return p1
.end method

.method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_super

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->onActivityTouchEvent(Landroid/view/MotionEvent;)Z

    move-result v0

    if-eqz v0, :cond_super

    const/4 v0, 0x1

    return v0

    :cond_super
    invoke-super {p0, p1}, LooO00000;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    move-result v0

    return v0
.end method

.method public finish()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->getOriginalOrientation()I

    move-result v0

    invoke-virtual {p0, v0}, Landroid/app/Activity;->setRequestedOrientation(I)V

    :cond_0
    invoke-super {p0}, LoOo0OOoO;->finish()V

    return-void
.end method

.method public onClick(Landroid/view/View;)V
    .locals 3

    invoke-virtual {p1}, Landroid/view/View;->getId()I

    move-result p1

    const v0, 0x7f0a00f8

    if-ne p1, v0, :cond_0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->openMoreSheet()V

    goto/16 :goto_1

    :cond_0
    const v0, 0x7f0a00ed

    if-eq p1, v0, :cond_6

    const v0, 0x7f0a0315

    if-ne p1, v0, :cond_1

    goto :goto_0

    :cond_1
    const v0, 0x7f0a00fa

    if-ne p1, v0, :cond_2

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000O0oO()V

    goto :goto_1

    :cond_2
    :cond_3
    const v0, 0x7f0a00e3

    if-ne p1, v0, :cond_5

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object p1

    if-eqz p1, :cond_4

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object p1

    iget-boolean p1, p1, LoOooO;->O0000o00:Z

    sput-boolean p1, L_b;->O0000o:Z

    :cond_4
    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    const/4 v2, 0x1

    invoke-static {p0, p1, v0, v1, v2}, Lcom/hengye/share/module/media/MediaPlayerService;->O000000o(Landroid/content/Context;Loo00O;Ljava/lang/String;Loo00oOoO;Z)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p0, p1}, Landroid/app/Activity;->startService(Landroid/content/Intent;)Landroid/content/ComponentName;

    iput-boolean v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o:Z

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->finish()V

    goto :goto_1

    :cond_5
    const v0, 0x7f0a0345

    if-ne p1, v0, :cond_7

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object p1

    if-eqz p1, :cond_7

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object p1

    invoke-virtual {p1}, LoOooO;->O0000o0O()V

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, LoOooo0O;->O00000oo()V

    const/4 p1, 0x0

    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000OOo(Z)V

    goto :goto_1

    :cond_6
    :goto_0
    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->finish()V

    :cond_7
    :goto_1
    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .locals 4

    invoke-super {p0, p1}, LooO00000;->onCreate(Landroid/os/Bundle;)V

    sget-object p1, LRy;->O000o0:LRy;

    const/high16 v0, -0x1000000

    invoke-virtual {p1, p0, v0}, LoOoOooO;->O000000o(Landroid/app/Activity;I)V

    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p1

    invoke-virtual {p1, v0}, Landroid/view/Window;->setNavigationBarColor(I)V

    invoke-static {}, LoOoo0OOo;->O0000o0()Z

    move-result p1

    iput-boolean p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoo:Z

    const/4 p1, 0x1

    new-array v0, p1, [Ljava/lang/Object;

    iget-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoo:Z

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    const/4 v2, 0x0

    aput-object v1, v0, v2

    const v0, 0x7f0a04f5

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO0o:Landroid/view/View;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO0o:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v0, 0x7f0a04f6

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;
    invoke-static {}, Lcom/hengye/share/ui/adaptive/VideoGlass;->playerRenderMode()I
    move-result v1
    iput v1, v0, LoOooo0O;->O0000oO:I
    const/4 v1,0
    invoke-virtual {v0,v1}, LoOooo0O;->setAutoAdjustAspectRatio(Z)V
    invoke-virtual {v0,v1}, LoOooo0O;->setAspectRatio(I)V
    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;
    move-result-object v1
    invoke-static {v1}, Lcom/hengye/share/ui/adaptive/FeedMedia;->insetControls(Landroid/view/View;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const v1, 0x7f0a046c

    invoke-virtual {p0, v1}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v1, v2}, Landroid/view/View;->setEnabled(Z)V

    const/16 v3, 0x8

    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    invoke-virtual {v0, v1}, LoOooo0O;->setTogglePlayView(Landroid/view/View;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0, p0}, LoOooo0O;->setControllerActionListener(LoOooo00O$O000000o;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo0:LoOooOO00;

    invoke-virtual {v0, v1}, LoOooo0O;->O000000o(LoOooOOo0;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo0O:LoOooO$O00000Oo;

    invoke-virtual {v0, v1}, LoOooo0O;->setVideoListener(LoOooO$O00000Oo;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    new-instance v1, LoooO0O0;

    invoke-direct {v1, p0}, LoooO0O0;-><init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V

    invoke-virtual {v0, v1}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->setOnFullScreenChangeListener(Lcom/hengye/share/module/video/view/ShareMediaPlayerView$O000000o;)V

    invoke-virtual {p0}, LoOo0Oo0O;->O000OOoo()LoOo0OOOo;

    move-result-object v0

    new-instance v1, LoooO0O0O;

    invoke-direct {v1, p0}, LoooO0O0O;-><init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V

    invoke-virtual {v0, v1}, LoOo0OOOo;->O000000o(LoOo0OOOo$O000000o;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const v1, 0x7f0a0453

    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oo:Lcom/hengye/share/common/media/player/ui/RatioFrameLayout;

    const v0, 0x7f0a03d9

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoO:Landroid/view/View;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    const v1, 0x7f0a0464

    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v1, v0, v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000000o(Landroid/widget/TextView;Landroid/view/View;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    const v1, 0x7f0a0468

    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setVisibility(I)V

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v1, v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->setSpeedBtn(Landroid/widget/TextView;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOoO:Landroid/view/View;

    const v1, 0x7f0a034e

    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const v3, 0x7f0a07c5

    invoke-virtual {p0, v3}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/view/ViewStub;

    invoke-virtual {v1, v0, v3}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000000o(Landroid/view/View;Landroid/view/ViewStub;)V

    invoke-virtual {v0, v2}, Landroid/view/View;->setEnabled(Z)V

    const/16 v1, 0x8

    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    iget-object v3, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v3}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->getFullScreenHorizontalMargin()I

    move-result v3

    iput v3, v1, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    invoke-virtual {v0}, Landroid/view/View;->requestLayout()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const v1, 0x7f0a04f4

    invoke-virtual {p0, v1}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v1

    check-cast v1, Lcom/hengye/share/ui/widget/media/MediaPlayerTouchController;

    invoke-virtual {v0, v1}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->setMediaTouchController(Lcom/hengye/share/ui/widget/media/MediaPlayerTouchController;)V

    const v0, 0x7f0a0770

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/widget/TextView;

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO:Landroid/widget/TextView;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    if-eqz v0, :cond_0

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO:Landroid/widget/TextView;

    invoke-virtual {v0}, Loo00oOoO;->O00000oO()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    :cond_0
    const v0, 0x7f0a03d8

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    const v0, 0x7f0a00ed

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v1, 0x7f0a00f8

    invoke-virtual {p0, v1}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V
    const v0, 0x7f0a00fa

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v0, 0x7f0a00e3

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v0, 0x7f0a0345

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOOo:Landroid/view/View;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOOo:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v0, 0x7f0a0315

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOo0:Landroid/view/View;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOo0:Landroid/view/View;

    invoke-virtual {v0, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const v0, 0x7f0a03aa

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OOo:Landroid/view/View;

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000oo0O()V

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->bindSplitVideoIdentity()V

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->installPlayerChrome()V

    invoke-static {}, LQwa;->O000000o()LQwa;

    move-result-object p1

    invoke-virtual {p1, p0}, LQwa;->O00000Oo(Ljava/lang/Object;)V

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    if-nez p1, :cond_6

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    invoke-virtual {p1, v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000000o(Loo00oOoO;)V

    goto :goto_4

    :cond_6
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    invoke-virtual {v0, v1, p1, v2}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000000o(Loo00O;Ljava/lang/String;Loo00oOoO;)V

    iget-object p1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {p1}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O00oOoOo()V

    :goto_4
    return-void
.end method

.method public onDestroy()V
    .locals 3

    invoke-static {}, LQwa;->O000000o()LQwa;

    move-result-object v0

    invoke-virtual {v0, p0}, LQwa;->O00000o0(Ljava/lang/Object;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->moreSheet:Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

    const/4 v1, 0x0

    if-eqz v0, :cond_no_sheet

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;->dismiss()V

    iput-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->moreSheet:Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

    :cond_no_sheet
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_no_chrome

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->onDestroy()V

    iput-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    :cond_no_chrome
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v0, :cond_no_glass

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onDestroy()V

    iput-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    :cond_no_glass
    invoke-super {p0}, LooO00000;->onDestroy()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    iput-object v1, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    invoke-virtual {v0, v1}, LoOooo0O;->setControllerActionListener(LoOooo00O$O000000o;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000Oo0:LoOooOO00;

    invoke-virtual {v0, v2}, LoOooo0O;->O00000Oo(LoOooOOo0;)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0, v1}, LoOooo0O;->setVideoListener(LoOooO$O00000Oo;)V

    invoke-static {}, Lhz;->O00000oo()Z

    move-result v0

    sput-boolean v0, L_b;->O0000o:Z

    :cond_0
    invoke-static {}, LoOooOO0o;->O00000Oo()LoOooOO0o;

    move-result-object v0

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0, v2}, LoOooOO0o;->O000000o(LoOooo0O;)V

    iput-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    invoke-super {p0, p1}, LooO00000;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000oo0O()V

    return-void
.end method

.method public onPause()V
    .locals 2

    invoke-super {p0}, LooO00000;->onPause()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v0, :cond_vg_pause

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onPause()V

    :cond_vg_pause
    iget-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o:Z

    if-eqz v0, :cond_0

    return-void

    :cond_0
    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_pause_video

    iget-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->splitDetailPending:Z

    if-nez v0, :cond_keep_playing

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->isEmbedded(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_pause_video

    :cond_keep_playing
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_keep_done

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOOo()V

    :cond_keep_done
    return-void

    :cond_pause_video
    const/4 v1, 0x0

    iget-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->detailLaunchedFromCapsule:Z

    if-eqz v0, :cond_do_pause

    iput-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->detailLaunchedFromCapsule:Z

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isPlaying()Z

    move-result v0

    if-eqz v0, :cond_do_pause

    const/4 v0, 0x1

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->resumeAfterReturn:Z

    :cond_do_pause
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOOo()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, LoOooo0O;->getPlayerControl()LoOooOoO;

    move-result-object v0

    check-cast v0, LoOooo0O$O000000o;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, LoOooo0O$O000000o;->O00000oo()V

    :cond_1
    return-void
.end method

.method public onResume()V
    .locals 2

    invoke-super {p0}, LooO00000;->onResume()V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o:Z

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->splitDetailPending:Z

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->detailLaunchedFromCapsule:Z

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v1, :cond_vg_resume

    invoke-virtual {v1}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onResume()V

    :cond_vg_resume
    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v1, :cond_pc_resume

    invoke-virtual {v1}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->onResume()V

    :cond_pc_resume
    iget-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->resumeAfterReturn:Z

    if-eqz v1, :cond_resume_done

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->resumeAfterReturn:Z

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isCompleted()Z

    move-result v0

    if-nez v0, :cond_resume_done

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isPlaying()Z

    move-result v0

    if-nez v0, :cond_resume_done

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_resume_done

    invoke-virtual {v0}, LoOooo0O;->getPlayerControl()LoOooOoO;

    move-result-object v1

    check-cast v1, LoOooo0O$O000000o;

    if-eqz v1, :cond_resume_done

    invoke-virtual {v1}, LoOooo0O$O000000o;->O0000O0o()V

    invoke-virtual {v0}, LoOooo0O;->O00000oo()V

    :cond_resume_done
    return-void
.end method

.method public onStart()V
    .locals 0

    invoke-super {p0}, LoOo0Oo0O;->onStart()V

    return-void
.end method

.method public onStop()V
    .locals 2

    invoke-super {p0}, LoOo0Oo0O;->onStop()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v0, :cond_vg_stop

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onStop()V

    :cond_vg_stop
    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->splitDetailPending:Z

    iget-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o:Z

    if-eqz v1, :cond_check_stop_play

    return-void

    :cond_check_stop_play
    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isPlaying()Z

    move-result v1

    if-eqz v1, :cond_stop_done

    invoke-static {}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow;->hasResumedActivity()Z

    move-result v1

    if-eqz v1, :cond_stop_pause

    const/4 v1, 0x1

    iput-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->resumeAfterReturn:Z

    :cond_stop_pause
    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->detailLaunchedFromCapsule:Z

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_stop_done

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOOo()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    invoke-virtual {v0}, LoOooo0O;->getPlayerControl()LoOooOoO;

    move-result-object v0

    check-cast v0, LoOooo0O$O000000o;

    if-eqz v0, :cond_stop_done

    invoke-virtual {v0}, LoOooo0O$O000000o;->O00000oo()V

    :cond_stop_done
    return-void
.end method

.method public final installPlayerChrome()V
    .locals 9

    iget-object v7, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-nez v7, :cond_0

    return-void

    :cond_0
    invoke-virtual {v7}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v8

    if-nez v8, :cond_1

    return-void

    :cond_1
    invoke-virtual {v8}, LoOooo00O;->getFullScreenBtn()Landroid/widget/ImageView;

    move-result-object v0

    const/16 v1, 0x8

    if-eqz v0, :cond_2

    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    :cond_2
    const/4 v0, 0x1

    iput-boolean v0, v8, LoOooo00O;->externalChrome:Z

    invoke-virtual {v8}, LoOooo00O;->O00000o0()V

    invoke-virtual {v8, v1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO00:Landroid/view/View;

    if-eqz v0, :cond_3

    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    :cond_3
    move-object v0, p0

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000OO0o:Landroid/view/View;

    check-cast v1, Landroid/view/ViewGroup;

    invoke-virtual {v8}, LoOooo00O;->getTimeBar()Lcom/hengye/share/common/media/player/ui/DefaultTimeBar;

    move-result-object v2

    const v3, 0x7f0a0457

    invoke-virtual {v8, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/TextView;

    const v4, 0x7f0a0458

    invoke-virtual {v8, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Landroid/widget/TextView;

    const v5, 0x7f0a0468

    invoke-virtual {v8, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    move-object v6, p0

    invoke-static/range {v0 .. v6}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->install(Landroid/app/Activity;Landroid/view/ViewGroup;Landroid/view/View;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Lcom/hengye/share/ui/adaptive/PlayerChrome$Host;)Lcom/hengye/share/ui/adaptive/PlayerChrome;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    iput-object v0, v7, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    invoke-static {p0, v7, v0}, Lcom/hengye/share/ui/adaptive/VideoGlass;->attach(Landroid/app/Activity;Landroid/view/ViewGroup;Lcom/hengye/share/ui/adaptive/PlayerChrome;)Lcom/hengye/share/ui/adaptive/VideoGlass;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    const/4 v1, 0x0

    invoke-virtual {p0, v1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000Oo0(Z)V

    return-void
.end method

.method public onWindowFocusChanged(Z)V
    .locals 1

    invoke-super {p0, p1}, LooO00000;->onWindowFocusChanged(Z)V

    if-eqz p1, :cond_focus_chrome

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->splitDetailPending:Z

    invoke-virtual {p0}, LoOo0OOoO;->O000o0oo()V

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000oo0O()V

    :cond_focus_chrome
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_0

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->onWindowFocusChanged(Z)V

    :cond_0
    return-void
.end method

.method public onPlaybackStateChanged(I)V
    .locals 2

    const/4 v0, 0x6

    if-ne p1, v0, :cond_0

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    if-eqz v0, :cond_0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, LoOooo00O;->setReplayState(Z)V

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_1

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->onPlaybackStateChanged(I)V

    :cond_1
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v0, :cond_vg_state

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onPlaybackStateChanged(I)V

    :cond_vg_state
    return-void
.end method

.method public onStatusLikeEvent(Loo00ooO;)V
    .locals 3
    .annotation runtime L_wa;
        threadMode = .enum Lorg/greenrobot/eventbus/ThreadMode;->MAIN:Lorg/greenrobot/eventbus/ThreadMode;
    .end annotation

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_end

    if-eqz p1, :cond_end

    invoke-virtual {v0}, Loo00O;->O000O00o()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_end

    iget-object v2, p1, Loo00ooO;->O000000o:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_end

    iget-object v1, p1, Loo00ooO;->O00000o0:Ljava/lang/Throwable;

    if-eqz v1, :cond_ok

    invoke-virtual {v0}, Loo00O;->O000oO0()Z

    move-result v2

    iget-boolean p1, p1, Loo00ooO;->O00000Oo:Z

    if-ne v2, p1, :cond_toast

    xor-int/lit8 p1, p1, 0x1

    invoke-virtual {v0, p1}, Loo00O;->O0000oOO(Z)V

    :cond_toast
    invoke-static {v1}, LLf;->O00000Oo(Ljava/lang/Throwable;)V

    goto :goto_refresh

    :cond_ok
    invoke-virtual {v0}, Loo00O;->O000oO0()Z

    move-result v2

    iget-boolean p1, p1, Loo00ooO;->O00000Oo:Z

    if-eq v2, p1, :cond_refresh

    invoke-virtual {v0, p1}, Loo00O;->O0000oOO(Z)V

    :cond_refresh
    :goto_refresh
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_end

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->refreshLike()V

    :cond_end
    return-void
.end method

.method public isPlaying()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooO;->O0000OoO()Z

    move-result v0

    return v0

    :cond_0
    return v1
.end method

.method public isCompleted()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object v0

    if-eqz v0, :cond_0

    iget v0, v0, LoOooO;->O00000o0:I

    const/4 v1, 0x6

    if-ne v0, v1, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method public isMuted()Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-boolean v0, v0, LoOooO;->O0000o00:Z

    return v0

    :cond_0
    sget-boolean v0, LoOooo00O;->O000000o:Z

    return v0
.end method

.method public toggleMute()V
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-nez v0, :cond_0

    return-void

    :cond_0
    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isMuted()Z

    move-result v1

    xor-int/lit8 v1, v1, 0x1

    invoke-virtual {v0, v1}, LoOooo0O;->O00000o(Z)Z

    move-result v2

    if-eqz v2, :cond_1

    sput-boolean v1, LoOooo00O;->O000000o:Z

    if-nez v1, :cond_1

    const/4 v2, 0x0

    sput-boolean v2, L_b;->O0000o:Z

    :cond_1
    return-void
.end method

.method public isSpeedSupported()Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000Oo0O:Landroid/widget/TextView;

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method public speedText()Ljava/lang/String;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000Oo0O:Landroid/widget/TextView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_0
    const-string v0, "1x"

    return-object v0
.end method

.method public onSpeedClick()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000Oo0O:Landroid/widget/TextView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/view/View;->performClick()Z

    :cond_0
    return-void
.end method

.method public onPlayPauseOrReplay()V
    .locals 4

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-nez v0, :cond_0

    return-void

    :cond_0
    invoke-virtual {v0}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object v1

    if-eqz v1, :cond_2

    iget v2, v1, LoOooO;->O00000o0:I

    const/4 v3, 0x6

    if-ne v2, v3, :cond_2

    const-wide/16 v2, 0x0

    invoke-virtual {v1, v2, v3}, LoOooO;->O000000o(J)V

    invoke-virtual {v1}, LoOooO;->O0000o0O()V

    invoke-virtual {v0}, LoOooo0O;->O00000oo()V

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    if-eqz v0, :cond_1

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, LoOooo00O;->setReplayState(Z)V

    :cond_1
    return-void

    :cond_2
    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    if-eqz v0, :cond_3

    invoke-virtual {v0}, LoOooo00O;->O00000Oo()V

    :cond_3
    return-void
.end method

.method public onFloatWindow()V
    .locals 1

    const v0, 0x7f0a00e3

    invoke-virtual {p0, v0}, LO000oO0O;->findViewById(I)Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {p0, v0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->onClick(Landroid/view/View;)V

    :cond_0
    return-void
.end method

.method public onMore()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->openMoreSheet()V

    return-void
.end method

.method public onDetail()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->openDetailFromCapsule()V

    return-void
.end method

.method public isDetailSplitActive()Z
    .locals 1

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->isPlayerDetailSplitActive(Landroid/app/Activity;)Z

    move-result v0

    return v0
.end method

.method public onExitDetailSplit()V
    .locals 0

    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->closePlayerDetailSplit(Landroid/app/Activity;)V

    return-void
.end method

.method public isTouchLocked()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->getScreenLockHelper()LLn;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-object v0, v0, LLn;->O00000Oo:Landroid/view/ViewGroup;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/view/ViewGroup;->getVisibility()I

    move-result v0

    if-nez v0, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    return v1
.end method

.method public final bindSplitVideoIdentity()V
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    invoke-static {v0, v1}, Lcom/hengye/share/module/media/MediaPlayerService;->extractStatusId(Loo00O;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iget-object v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    invoke-static {v1}, Lcom/hengye/share/module/media/MediaPlayerService;->extractMediaKey(Loo00oOoO;)Ljava/lang/String;

    move-result-object v1

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    invoke-static {v2}, Lcom/hengye/share/module/media/MediaPlayerService;->extractVideoUrl(Loo00oOoO;)Ljava/lang/String;

    move-result-object v2

    invoke-static {p0, v0, v1, v2}, Lcom/hengye/share/ui/adaptive/Embedding;->bindMediaPlayerVideo(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    return-void
.end method

.method public onBack()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->finish()V

    return-void
.end method

.method public hasDetail()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    return v1

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Loo00oOoO;->O000O0Oo()Z

    move-result v0

    if-eqz v0, :cond_1

    return v1

    :cond_1
    const/4 v0, 0x1

    return v0
.end method

.method public hasLike()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return v1

    :cond_0
    invoke-virtual {v0}, Loo00O;->O000O00o()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_1

    return v1

    :cond_1
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    if-eqz v0, :cond_2

    invoke-virtual {v0}, Loo00oOoO;->O000O0Oo()Z

    move-result v0

    if-eqz v0, :cond_2

    return v1

    :cond_2
    const/4 v0, 0x1

    return v0
.end method

.method public isLiked()Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Loo00O;->O000oO0()Z

    move-result v0

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method public likeCount()I
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Loo00O;->O0000Oo()I

    move-result v0

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method public likeCountText()Ljava/lang/String;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Loo00O;->O00oOoOo()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_0
    const-string v0, ""

    return-object v0
.end method

.method public onLikeToggle()V
    .locals 4

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-nez v0, :cond_0

    return-void

    :cond_0
    invoke-virtual {v0}, Loo00O;->O000O00o()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-eqz v2, :cond_1

    return-void

    :cond_1
    invoke-virtual {v0}, Loo00O;->O000oO0()Z

    move-result v2

    xor-int/lit8 v2, v2, 0x1

    invoke-virtual {v0, v2}, Loo00O;->O0000oOO(Z)V

    const/4 v3, 0x0

    invoke-static {v2, v1, v3}, LPd;->O000000o(ZLjava/lang/String;Z)LNla;

    move-result-object v1

    new-instance v2, LooO000Oo;

    invoke-direct {v2, p0}, LooO000Oo;-><init>(LoOo0Oo0O;)V

    invoke-virtual {v1, v2}, LNla;->O000000o(LPla;)V

    return-void
.end method

.method public authorName()Ljava/lang/String;
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return-object v1

    :cond_0
    invoke-virtual {v0}, Loo00O;->O000o000()Loo00o0o;

    move-result-object v0

    if-nez v0, :cond_1

    return-object v1

    :cond_1
    invoke-virtual {v0}, Loo00o0o;->O000O0o0()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_2

    return-object v1

    :cond_2
    invoke-virtual {v0}, Loo00o0o;->O000O0OO()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_3

    return-object v1

    :cond_3
    invoke-virtual {v0}, Loo00o0o;->O000O0o()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public createAvatarView()Landroid/view/View;
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return-object v1

    :cond_0
    invoke-virtual {v0}, Loo00O;->O000o000()Loo00o0o;

    move-result-object v0

    if-nez v0, :cond_1

    return-object v1

    :cond_1
    invoke-virtual {v0}, Loo00o0o;->O0000OoO()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_2

    invoke-virtual {v0}, Loo00o0o;->O0000OoO()Ljava/lang/String;

    move-result-object v0

    goto :goto_url

    :cond_2
    invoke-virtual {v0}, Loo00o0o;->O0000OOo()Ljava/lang/String;

    move-result-object v0

    :goto_url
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-eqz v2, :cond_3

    return-object v1

    :cond_3
    new-instance v1, Lcom/hengye/share/ui/widget/image/AvatarImageView;

    invoke-direct {v1, p0}, Lcom/hengye/share/ui/widget/image/AvatarImageView;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x0

    invoke-virtual {v1, v2}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setNightShade(Z)V

    new-instance v2, LMA;

    invoke-direct {v2}, LMA;-><init>()V

    invoke-virtual {v2, p0}, LMA;->O000000o(Landroid/content/Context;)LMA;

    invoke-virtual {v1, v2}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setImageBuilder(LMA;)V

    invoke-virtual {v1, v0}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setUrl(Ljava/lang/String;)V

    return-object v1
.end method

.method public statusText(Landroid/widget/TextView;)Ljava/lang/CharSequence;
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_0

    if-eqz p1, :cond_0

    invoke-virtual {v0, p1}, Loo00O;->O000000o(Landroid/widget/TextView;)Landroid/text/Spanned;

    move-result-object v0

    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_0

    return-object v0

    :cond_0
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0o0:Loo00oOoO;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Loo00oOoO;->O00000oO()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_1
    const/4 v0, 0x0

    return-object v0
.end method

.method public publishTime()Ljava/lang/String;
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Loo00O;->O00oOooo()Ljava/lang/String;

    move-result-object v0

    return-object v0

    :cond_0
    const/4 v0, 0x0

    return-object v0
.end method

.method public syncProgress()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo0O;->getController()LoOooo00O;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, LoOooo00O;->O0000Oo()J

    :cond_0
    return-void
.end method

.method public onChromeVisibilityChanged(Z)V
    .locals 2

    invoke-virtual {p0, p1}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O0000Oo0(Z)V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->videoGlass:Lcom/hengye/share/ui/adaptive/VideoGlass;

    if-eqz v0, :cond_vg_vis

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isPlaying()Z

    move-result v1

    invoke-virtual {v0, p1, v1}, Lcom/hengye/share/ui/adaptive/VideoGlass;->onChromeVisibilityChanged(ZZ)V

    :cond_vg_vis
    return-void
.end method

.method public openMoreSheet()V
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->moreSheet:Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

    if-eqz v0, :cond_show

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;->isShowing()Z

    move-result v1

    if-eqz v1, :cond_show

    return-void

    :cond_show
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    invoke-static {p0, v0, p0}, Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;->show(Landroid/app/Activity;Lcom/hengye/share/ui/adaptive/PlayerChrome;Lcom/hengye/share/ui/adaptive/PlayerMoreSheet$Host;)Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

    move-result-object v0

    iput-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->moreSheet:Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;

    return-void
.end method

.method public openStatusDetail()V
    .locals 1

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->hasDetail()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    invoke-static {p0, v0}, Lcom/hengye/share/module/statusdetail/StatusDetailActivity;->O000000o(Landroid/content/Context;Ljava/lang/String;)V

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->finish()V

    :cond_0
    return-void
.end method

.method public openDetailFromCapsule()V
    .locals 4

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->hasDetail()Z

    move-result v0

    if-nez v0, :cond_has_detail

    return-void

    :cond_has_detail
    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->isPlayerDetailSplitActive(Landroid/app/Activity;)Z

    move-result v0

    if-eqz v0, :cond_not_split

    return-void

    :cond_not_split
    invoke-static {p0}, Lcom/hengye/share/ui/adaptive/Embedding;->shouldKeepPlayingForDetail(Landroid/app/Activity;)Z

    move-result v0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->splitDetailPending:Z

    const/4 v1, 0x1

    iput-boolean v1, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->detailLaunchedFromCapsule:Z

    if-nez v0, :cond_hide_chrome

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->isPlaying()Z

    move-result v0

    iput-boolean v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->resumeAfterReturn:Z

    goto :cond_build_intent

    :cond_hide_chrome
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_build_intent

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->isShown()Z

    move-result v1

    if-eqz v1, :cond_build_intent

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->hide()V

    :cond_build_intent
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0Oo:Loo00O;

    const/4 v1, 0x0

    if-eqz v0, :cond_by_id

    invoke-virtual {v0}, Loo00O;->O000O00o()Ljava/lang/String;

    move-result-object v2

    iget-object v3, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    if-eqz v3, :cond_by_id

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_by_id

    const/4 v2, 0x0

    invoke-static {p0, v1, v0, v2}, Lcom/hengye/share/module/statusdetail/StatusDetailActivity;->O000000o(Landroid/content/Context;Loo00OOo;Loo00O;Z)Landroid/content/Intent;

    move-result-object v0

    goto :goto_launch

    :cond_by_id
    invoke-static {p0}, Lcom/hengye/share/module/statusdetail/StatusDetailActivity;->O000oo0O(Landroid/content/Context;)Ljava/lang/Class;

    move-result-object v1

    iget-object v2, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00oOoOo:Ljava/lang/String;

    invoke-static {p0, v1, v2}, Lcom/hengye/share/ui/adaptive/Embedding;->createStatusDetailIntent(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    :goto_launch
    invoke-static {v0}, Lcom/hengye/share/ui/adaptive/Embedding;->markPlayerDetailSplit(Landroid/content/Intent;)Landroid/content/Intent;

    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method public final resolveVideoUrl()Ljava/lang/String;
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return-object v1

    :cond_0
    iget-object v1, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOo0:Ljava/lang/String;

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    return-object v1

    :cond_1
    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOo:Loo00oO0;

    if-eqz v0, :cond_2

    iget-object v0, v0, Loo00oO0;->O0000O0o:Ljava/lang/String;

    return-object v0

    :cond_2
    const/4 v0, 0x0

    return-object v0
.end method

.method public currentSpeedIndex()I
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    iget v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OoOO:I

    return v0

    :cond_0
    const/4 v0, 0x1

    return v0
.end method

.method public onSelectSpeed(I)V
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-nez v0, :cond_0

    return-void

    :cond_0
    invoke-static {p1}, Lo0o0OoO;->O00000Oo(I)F

    move-result v1

    iput p1, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OoOO:I

    iput v1, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OoOo:F

    invoke-virtual {v0}, LoOooo0O;->getPlayer()LoOooO;

    move-result-object v2

    if-eqz v2, :cond_1

    invoke-virtual {v2, v1}, LoOooO;->O000000o(F)V

    :cond_1
    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000Oo0()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_2

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->refreshSpeed()V

    :cond_2
    return-void
.end method

.method public isMuteSupported()Z
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    const/4 v0, 0x0

    return v0
.end method

.method public onToggleMute()V
    .locals 1

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->toggleMute()V

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/ui/adaptive/PlayerChrome;->refreshMute()V

    :cond_0
    return-void
.end method

.method public hasMultipleQualities()Z
    .locals 2

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOOo:Loo00oOoO;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Loo00oOoO;->O00oOooo()Z

    move-result v0

    return v0

    :cond_0
    return v1
.end method

.method public currentQualityLabel()Ljava/lang/String;
    .locals 3

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    const/4 v1, 0x0

    if-nez v0, :cond_0

    return-object v1

    :cond_0
    iget-object v0, v0, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000OOo:Loo00oO0;

    if-nez v0, :cond_1

    return-object v1

    :cond_1
    iget-object v1, v0, Loo00oO0;->O0000o0:Ljava/lang/String;

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_2

    return-object v1

    :cond_2
    iget-object v1, v0, Loo00oO0;->O0000o0o:Ljava/lang/String;

    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_3

    return-object v1

    :cond_3
    iget-object v0, v0, Loo00oO0;->O00000oo:Ljava/lang/String;

    return-object v0
.end method

.method public onQualityClick()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-static {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O00000o(Lcom/hengye/share/module/video/view/ShareMediaPlayerView;)V

    :cond_0
    return-void
.end method

.method public onSaveVideo()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000O0oO()V

    :cond_0
    return-void
.end method

.method public hasVideoUrl()Z
    .locals 1

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->resolveVideoUrl()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    xor-int/lit8 v0, v0, 0x1

    return v0
.end method

.method public onCopyVideoLink()V
    .locals 2

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->resolveVideoUrl()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_0

    invoke-static {v0}, Lhz;->O00000o0(Ljava/lang/String;)V

    :cond_0
    return-void
.end method

.method public onLockScreen()V
    .locals 1

    iget-object v0, p0, Lcom/hengye/share/module/media/MediaPlayerActivity;->O000O0oO:Lcom/hengye/share/module/video/view/ShareMediaPlayerView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/hengye/share/module/video/view/ShareMediaPlayerView;->O000O0oo()V

    :cond_0
    return-void
.end method

.method public onViewStatusDetail()V
    .locals 0

    invoke-virtual {p0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->openStatusDetail()V

    return-void
.end method
