.class public Low;
.super LFA;


# annotations
.annotation system Ldalvik/annotation/Signature;
    value = {
        "LFA<",
        "Landroid/graphics/drawable/Drawable;",
        ">;"
    }
.end annotation


# instance fields
.field public final synthetic O00000o:Lcom/hengye/appbase/ui/widget/common/CommonToolBar;


# direct methods
.method public constructor <init>(IILcom/hengye/appbase/ui/widget/common/CommonToolBar;)V
    .locals 1

    iput-object p3, p0, Low;->O00000o:Lcom/hengye/appbase/ui/widget/common/CommonToolBar;

    invoke-direct {p0, p1, p2}, LFA;-><init>(II)V

    invoke-static {p3, p0}, Lcom/hengye/share/ui/adaptive/TopBar;->onPublishAvatarRequest(Landroid/view/View;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :done

    const/4 v0, 0x0

    invoke-virtual {p3, v0}, Landroidx/appcompat/widget/Toolbar;->setLogo(Landroid/graphics/drawable/Drawable;)V

    :done
    return-void
.end method


# virtual methods
.method public O000000o(Ljava/lang/Object;Lo0OOOooO;)V
    .locals 1

    check-cast p1, Landroid/graphics/drawable/Drawable;

    iget-object p2, p0, Low;->O00000o:Lcom/hengye/appbase/ui/widget/common/CommonToolBar;

    invoke-static {p2}, Lcom/hengye/share/ui/adaptive/TopBar;->isPublishToolbar(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :original

    invoke-static {p2, p0}, Lcom/hengye/share/ui/adaptive/TopBar;->isCurrentPublishAvatarRequest(Landroid/view/View;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :stale

    invoke-static {p2, p1}, Lcom/hengye/share/ui/adaptive/TopBar;->wrapPublishAvatar(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    invoke-virtual {p2, v0}, Landroidx/appcompat/widget/Toolbar;->setLogo(Landroid/graphics/drawable/Drawable;)V

    invoke-static {p2}, Lcom/hengye/share/ui/adaptive/TopBar;->stylePublishAvatarLogo(Landroid/view/View;)V

    :stale
    return-void

    :original
    invoke-virtual {p2, p1}, Landroidx/appcompat/widget/Toolbar;->setNavigationIcon(Landroid/graphics/drawable/Drawable;)V

    return-void
.end method

.method public O00000o0(Landroid/graphics/drawable/Drawable;)V
    .locals 1

    iget-object p1, p0, Low;->O00000o:Lcom/hengye/appbase/ui/widget/common/CommonToolBar;

    invoke-static {p1}, Lcom/hengye/share/ui/adaptive/TopBar;->isPublishToolbar(Landroid/view/View;)Z

    move-result v0

    if-eqz v0, :original

    invoke-static {p1, p0}, Lcom/hengye/share/ui/adaptive/TopBar;->isCurrentPublishAvatarRequest(Landroid/view/View;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :stale

    const/4 v0, 0x0

    invoke-virtual {p1, v0}, Landroidx/appcompat/widget/Toolbar;->setLogo(Landroid/graphics/drawable/Drawable;)V

    :stale
    return-void

    :original
    const/4 v0, 0x0

    invoke-virtual {p1, v0}, Landroidx/appcompat/widget/Toolbar;->setNavigationIcon(Landroid/graphics/drawable/Drawable;)V

    return-void
.end method
