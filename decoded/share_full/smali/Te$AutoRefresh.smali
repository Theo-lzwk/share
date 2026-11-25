.class final LTe$AutoRefresh;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;


# instance fields
.field private final fragment:LTe;


# direct methods
.method constructor <init>(LTe;)V
    .locals 0

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, LTe$AutoRefresh;->fragment:LTe;

    return-void
.end method


# virtual methods
.method public run()V
    .locals 2

    iget-object v0, p0, LTe$AutoRefresh;->fragment:LTe;

    iget-object v1, v0, LTe;->O000oOO:Lrf;

    if-eqz v1, :cond_0

    invoke-virtual {v0}, LoOo0oOOO;->O00o00OO()Lcom/hengye/appbase/ui/widget/pulltorefresh/PullToRefreshLayout;

    move-result-object v1

    if-eqz v1, :cond_0

    invoke-virtual {v1}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :cond_0

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, LoOo0oOOO;->O0000oo(Z)V

    :cond_0
    return-void
.end method
