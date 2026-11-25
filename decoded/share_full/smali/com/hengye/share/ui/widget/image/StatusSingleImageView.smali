.class public Lcom/hengye/share/ui/widget/image/StatusSingleImageView;
.super LLx;


.field private feedMeasure:Z

# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    const/4 v0, 0x0

    const/4 v1, 0x0

    invoke-direct {p0, p1, v1, v0}, Lcom/hengye/share/ui/widget/image/StatusSingleImageView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    invoke-direct {p0, p1, p2, v0}, Lcom/hengye/share/ui/widget/image/StatusSingleImageView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, LLx;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    invoke-virtual {p0}, Landroid/widget/ImageView;->isInEditMode()Z

    move-result p1

    if-eqz p1, :cond_0

    return-void

    :cond_0
    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Lcom/hengye/share/ui/widget/image/ShareImageView;->setMaxSize(Z)V

    return-void
.end method


# virtual methods
.method public onLayout(ZIIII)V
    .locals 0

    invoke-super/range {p0 .. p5}, Landroid/widget/ImageView;->onLayout(ZIIII)V

    return-void
.end method

.method public onMeasure(II)V
    .locals 3
    iget-boolean v0, p0, Lcom/hengye/share/ui/widget/image/StatusSingleImageView;->feedMeasure:Z
    if-nez v0, :feed
    invoke-super {p0, p1, p2}, Lcom/hengye/share/ui/widget/image/ShareImageView;->onMeasure(II)V
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredWidth()I
    move-result v1
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredHeight()I
    move-result v2
    invoke-static {p0, p1, v1, v2}, Lcom/hengye/share/ui/adaptive/FeedMedia;->constrainSingle(Landroid/widget/ImageView;III)[I
    move-result-object v0
    if-eqz v0, :done
    const/4 v1, 0x0
    aget v1, v0, v1
    const/4 v2, 0x1
    aget v2, v0, v2
    invoke-virtual {p0, v1, v2}, Landroid/view/View;->setMeasuredDimension(II)V
    :done
    return-void
    :feed
    const/4 v1, 0
    const/4 v2, 0
    invoke-virtual {p0}, Lcom/hengye/share/ui/widget/image/StatusImageView;->getImageUrl()Loo000o00;
    move-result-object v0
    if-eqz v0, :size
    iget-object v0, v0, Loo000o00;->O0000o00:Loo000o00$O000000o;
    if-eqz v0, :size
    iget v1, v0, Loo000o00$O000000o;->O000000o:I
    iget v2, v0, Loo000o00$O000000o;->O00000Oo:I
    :size
    invoke-static {p0,p1,v1,v2}, Lcom/hengye/share/ui/adaptive/FeedMedia;->single(Landroid/widget/ImageView;III)[I
    move-result-object v0
    const/4 v1, 0
    aget p1, v0, v1
    const/4 v1, 1
    aget p2, v0, v1
    invoke-virtual {p0,p1,p2}, Landroid/view/View;->setMeasuredDimension(II)V
    return-void
.end method

.method public useFeedMeasure()V
    .locals 1
    const/4 v0, 1
    iput-boolean v0, p0, Lcom/hengye/share/ui/widget/image/StatusSingleImageView;->feedMeasure:Z
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V
    return-void
.end method

.method public draw(Landroid/graphics/Canvas;)V
    .locals 1
    const/4 v0, 0x0
    invoke-static {p0, p1, v0}, Lcom/hengye/share/ui/adaptive/MediaFrame;->begin(Landroid/view/View;Landroid/graphics/Canvas;Z)V
    invoke-super {p0, p1}, LLx;->draw(Landroid/graphics/Canvas;)V
    invoke-static {p0, p1}, Lcom/hengye/share/ui/adaptive/MediaFrame;->finish(Landroid/view/View;Landroid/graphics/Canvas;)V
    return-void
.end method
