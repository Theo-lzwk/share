.class public Lcom/hengye/share/ui/widget/image/FeedThumbnail;
.super Landroidx/cardview/widget/CardView;

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1
    invoke-direct {p0, p1, p2}, Landroidx/cardview/widget/CardView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    const/4 v0, 0x0
    invoke-virtual {p0, v0}, Landroid/view/View;->setWillNotDraw(Z)V
    return-void
.end method

.method public draw(Landroid/graphics/Canvas;)V
    .locals 1
    const/4 v0, 0x0
    invoke-static {p0, p1, v0}, Lcom/hengye/share/ui/adaptive/MediaFrame;->begin(Landroid/view/View;Landroid/graphics/Canvas;Z)V
    invoke-super {p0, p1}, Landroidx/cardview/widget/CardView;->draw(Landroid/graphics/Canvas;)V
    invoke-static {p0, p1}, Lcom/hengye/share/ui/adaptive/MediaFrame;->finish(Landroid/view/View;Landroid/graphics/Canvas;)V
    return-void
.end method
