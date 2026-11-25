.class public Lcom/hengye/share/ui/widget/third/CustomPhotoView;
.super LaDa;
.implements Lcom/hengye/share/ui/adaptive/PhotoZoom$Controls;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    const/4 v0, 0x0

    const/4 v1, 0x0

    invoke-direct {p0, p1, v1, v0}, LaDa;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    invoke-direct {p0, p1, p2, v0}, LaDa;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, LaDa;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public fitCenter()V
    .locals 1
    sget-object v0, LdDa;->O00000o:LdDa;
    invoke-virtual {p0, v0}, LaDa;->setCustomScaleType(LdDa;)V
    return-void
.end method

.method public scaleAt(FFF)V
    .locals 2
    iget-object v0, p0, LaDa;->O0000OOo:LcDa;
    const/4 v1, 0x0
    invoke-virtual {v0, p1, p2, p3, v1}, LcDa;->O000000o(FFFZ)V
    return-void
.end method
