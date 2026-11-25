.class public LoooO0O;
.super LoOooOO00;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lcom/hengye/share/module/media/MediaPlayerActivity;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field public final synthetic O000000o:Lcom/hengye/share/module/media/MediaPlayerActivity;


# direct methods
.method public constructor <init>(Lcom/hengye/share/module/media/MediaPlayerActivity;)V
    .locals 0

    iput-object p1, p0, LoooO0O;->O000000o:Lcom/hengye/share/module/media/MediaPlayerActivity;

    invoke-direct {p0}, LoOooOO00;-><init>()V

    return-void
.end method


# virtual methods
.method public O000000o()V
    .locals 0

    return-void
.end method

.method public O000000o(Ljava/lang/Exception;)V
    .locals 0

    return-void
.end method

.method public O000000o(ZI)V
    .locals 2

    const/4 v0, 0x4

    if-ne p2, v0, :cond_0

    iget-object v1, p0, LoooO0O;->O000000o:Lcom/hengye/share/module/media/MediaPlayerActivity;

    const/4 v0, 0x0

    invoke-static {v1, v0}, Lcom/hengye/share/module/media/MediaPlayerActivity;->O00000Oo(Lcom/hengye/share/module/media/MediaPlayerActivity;Z)V

    :cond_0
    iget-object v1, p0, LoooO0O;->O000000o:Lcom/hengye/share/module/media/MediaPlayerActivity;

    invoke-virtual {v1, p2}, Lcom/hengye/share/module/media/MediaPlayerActivity;->onPlaybackStateChanged(I)V

    return-void
.end method
