.class public LooOoO0o;
.super LooOoO00O;


# instance fields
.field public O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

.field private bubbleSize:Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;


# direct methods
.method public constructor <init>(Landroid/view/View;LooOoOOo0;ZILMA;)V
    .locals 0

    invoke-direct {p0, p1, p2, p3, p5}, LooOoO00O;-><init>(Landroid/view/View;LooOoOOo0;ZLMA;)V

    const p1, 0x7f0a0328

    invoke-virtual {p0, p1}, LoOoO0OoO;->O00000o0(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Lcom/hengye/share/ui/widget/image/BubbleImageView;

    iput-object p1, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    iget-object p1, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    invoke-virtual {p1, p5}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setImageBuilder(LMA;)V

    iget-object p1, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    invoke-virtual {p0, p1}, LoOoO0OoO;->O000000o(Landroid/view/View;)V

    iget-object p1, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    invoke-virtual {p0, p1}, LoOoO0OoO;->O00000Oo(Landroid/view/View;)V

    iget-object p2, p0, Landroidx/recyclerview/widget/RecyclerView$O0000oo;->O00000Oo:Landroid/view/View;
    new-instance p5, Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;
    invoke-direct {p5, p2, p1, p4}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;-><init>(Landroid/view/View;Landroid/widget/ImageView;I)V
    iput-object p5, p0, LooOoO0o;->bubbleSize:Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;

    iget-object p1, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    if-eqz p3, :cond_0

    const p2, 0x7f080065

    goto :goto_0

    :cond_0
    const p2, 0x7f080062

    :goto_0
    invoke-virtual {p1, p2}, Lcom/hengye/share/ui/widget/image/BubbleImageView;->setBubbleResId(I)V

    return-void
.end method


# virtual methods
.method public O000000o(Landroid/content/Context;Ljava/lang/Object;I)V
    .locals 2

    check-cast p2, Loo0000O0;

    invoke-super {p0, p1, p2, p3}, LooOoO00O;->O000000o(Landroid/content/Context;Loo0000O0;I)V

    invoke-virtual {p2}, Loo0000O0;->O0000Ooo()Loo0000oO;

    move-result-object p1

    iget p1, p1, Loo0000oO;->O0000Oo0:I

    invoke-virtual {p2}, Loo0000O0;->O0000Ooo()Loo0000oO;

    move-result-object p3

    iget p3, p3, Loo0000oO;->O0000Oo:I

    iget-object v0, p0, LooOoO0o;->bubbleSize:Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;
    invoke-virtual {v0, p1, p3}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow$BubbleSize;->bind(II)V

    invoke-virtual {p0, p2}, LooOoO0o;->O000000o(Loo0000O0;)V

    return-void
.end method

.method public O000000o(Loo0000O0;)V
    .locals 1

    iget-object v0, p0, LooOoO0o;->O000O0Oo:Lcom/hengye/share/ui/widget/image/BubbleImageView;

    invoke-virtual {p1}, Loo0000O0;->O0000Ooo()Loo0000oO;

    move-result-object p1

    invoke-virtual {p1}, Loo0000oO;->O00000o0()LiB;

    move-result-object p1

    invoke-virtual {v0, p1}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setGlideUrl(LiB;)V

    return-void
.end method

.method public O0000oo0()V
    .locals 0

    return-void
.end method
