.class public LNh;
.super Ljava/lang/Object;

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic O000000o:Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;


# direct methods
.method public constructor <init>(Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;)V
    .locals 0

    iput-object p1, p0, LNh;->O000000o:Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onClick(Landroid/view/View;)V
    .locals 1

    invoke-static {p1}, Lcom/hengye/share/ui/adaptive/DetailLayout;->openComments(Landroid/view/View;)Z
    move-result v0
    if-eqz v0, :legacy
    return-void
    :legacy

    iget-object p1, p0, LNh;->O000000o:Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;

    invoke-static {p1}, Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;->O000000o(Lcom/hengye/share/module/statusdetail/StatusDetail2Activity;)V

    return-void
.end method
