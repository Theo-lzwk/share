.class public Lcom/hengye/share/ui/widget/image/FeedImage;
.super Lcom/hengye/share/ui/widget/image/StatusImageView;

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 0
    invoke-direct {p0, p1, p2}, Lcom/hengye/share/ui/widget/image/StatusImageView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    return-void
.end method

.method public draw(Landroid/graphics/Canvas;)V
    .locals 1
    const/4 v0, 0x0
    invoke-static {p0, p1, v0}, Lcom/hengye/share/ui/adaptive/MediaFrame;->begin(Landroid/view/View;Landroid/graphics/Canvas;Z)V
    invoke-super {p0, p1}, Lcom/hengye/share/ui/widget/image/StatusImageView;->draw(Landroid/graphics/Canvas;)V
    invoke-static {p0, p1}, Lcom/hengye/share/ui/adaptive/MediaFrame;->finish(Landroid/view/View;Landroid/graphics/Canvas;)V
    return-void
.end method
