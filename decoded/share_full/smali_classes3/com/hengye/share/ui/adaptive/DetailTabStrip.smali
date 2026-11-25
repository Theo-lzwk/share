.class public final Lcom/hengye/share/ui/adaptive/DetailTabStrip;
.super Lcom/hengye/appbase/ui/widget/common/CommonTabLayout;

.field private final style:Lcom/hengye/share/ui/adaptive/DetailTabStyle;

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1
    invoke-direct {p0, p1, p2}, Lcom/hengye/appbase/ui/widget/common/CommonTabLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    new-instance v0, Lcom/hengye/share/ui/adaptive/DetailTabStyle;
    invoke-direct {v0, p1}, Lcom/hengye/share/ui/adaptive/DetailTabStyle;-><init>(Landroid/content/Context;)V
    iput-object v0, p0, Lcom/hengye/share/ui/adaptive/DetailTabStrip;->style:Lcom/hengye/share/ui/adaptive/DetailTabStyle;
    return-void
.end method

.method public onMeasure(II)V
    .locals 1
    iget-object v0, p0, Lcom/hengye/share/ui/adaptive/DetailTabStrip;->style:Lcom/hengye/share/ui/adaptive/DetailTabStyle;
    invoke-virtual {v0, p0, p1}, Lcom/hengye/share/ui/adaptive/DetailTabStyle;->prepare(Landroid/widget/HorizontalScrollView;I)V
    invoke-super {p0, p1, p2}, LoO0o0O0o;->onMeasure(II)V
    return-void
.end method

# The detail strip supplies exact cell widths at measurement time.
.method public getTabMaxWidth()I
    .locals 1
    const/4 v0, 0x0
    return v0
.end method
