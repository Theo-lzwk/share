import com.hengye.share.ui.adaptive.AdaptiveWindow;
import com.hengye.share.ui.adaptive.BlurPolicy;
import com.hengye.share.ui.adaptive.BarColors;
import com.hengye.share.ui.adaptive.ChoicePopup;
import com.hengye.share.ui.adaptive.Embedding;
import com.hengye.share.ui.adaptive.EmoticonLayout;
import com.hengye.share.ui.adaptive.EmoticonStore;
import com.hengye.share.ui.adaptive.LoginCard;
import com.hengye.share.ui.adaptive.SplitPreference;
import com.hengye.share.ui.adaptive.MediaSizes;
import com.hengye.share.ui.adaptive.ManualTheme;
import com.hengye.share.ui.adaptive.GroupMenu;
import com.hengye.share.ui.adaptive.HomeFeed;
import com.hengye.share.ui.adaptive.HomeLayout;
import com.hengye.share.ui.adaptive.HotCategories;
import com.hengye.share.ui.adaptive.HotSearchLayout;
import com.hengye.share.ui.adaptive.GalleryLayout;
import com.hengye.share.ui.adaptive.FeedColumns;
import com.hengye.share.ui.adaptive.FeedMedia;
import com.hengye.share.ui.adaptive.FeedRow;
import com.hengye.share.ui.adaptive.FeedScroll;
import com.hengye.share.ui.adaptive.FollowingLayout;
import com.hengye.share.ui.adaptive.DetailLayout;
import com.hengye.share.ui.adaptive.DetailTabStyle;
import com.hengye.share.ui.adaptive.FoldVersion;
import com.hengye.share.ui.adaptive.GlassMenuPopup;
import com.hengye.share.ui.adaptive.ProfileLayout;
import com.hengye.share.ui.adaptive.ProfileTopBar;
import com.hengye.share.ui.adaptive.PublishLayout;
import com.hengye.share.ui.adaptive.PublishSheet;
import com.hengye.share.ui.adaptive.RetryButton;

import com.hengye.share.ui.adaptive.Orientation;
import com.hengye.share.ui.adaptive.PlayerChrome;
import com.hengye.share.ui.adaptive.PlayerMoreSheet;
import com.hengye.share.ui.adaptive.QuoteBlock;
import com.hengye.share.ui.adaptive.MediaFrame;
import com.hengye.share.ui.adaptive.MiniPlayer;
import com.hengye.share.ui.adaptive.SearchLayout;
import com.hengye.share.ui.adaptive.SettingsSheet;
import com.hengye.share.ui.adaptive.SettingsSearch;
import com.hengye.share.ui.adaptive.ThemeTransition;
import com.hengye.share.ui.adaptive.TopBar;
import com.hengye.share.ui.adaptive.VideoGlass;

public class FoldWindowChecks {
    private static void mode(int w, int h, AdaptiveWindow.Mode expected) {
        if (AdaptiveWindow.mode(w,h) != expected) throw new AssertionError(w+"x"+h);
    }
    private static void ratio(String name, int w, float expected) {
        if (Math.abs(SplitPreference.ratio(name,w,704)-expected) > .0001f)
            throw new AssertionError(name+" at "+w);
    }
    private static void check(boolean condition, String caseName) {
        if (!condition) throw new AssertionError(caseName);
    }

    private static void media() {
        for (int w : new int[]{411,475,640}) {
            for (int h : new int[]{411,704,905}) {
                int cap = (int)Math.round(Math.min(.7*h, 4.0*w/3));
                for (int ih : new int[]{40,50,100,150,299,300,1000}) {
                    double r = ih/100.0;
                    int[] size = MediaSizes.single(w,h,100,ih);
                    int expectedWidth = r>=3 ? Math.round(w*2f/3) :
                            r>1 ? Math.min(w,(int)Math.round(cap/r)) : w;
                    int expectedHeight = r>=3 ? cap : (int)Math.round(w*Math.max(.5,r));
                    if (r>1) expectedHeight=Math.min(expectedHeight,cap);
                    check(size[0]==expectedWidth && size[1]==expectedHeight,"single "+w+"/"+h+"/"+r);
                    float fit = Math.min(w/100f,(float)h/ih);
                    float initial = r>=3 || r>=2.0*h/w ? w/100f : fit;
                    check(Math.abs(MediaSizes.fit(w,h,100,ih)-fit)<.0001,"fit");
                    check(Math.abs(MediaSizes.initial(w,h,100,ih,640)-initial)<.0001,"initial");
                    check(MediaSizes.maximum(initial)==Math.max(2f,3*initial),"maximum");
                    check(MediaSizes.videoHeight(w,h,100f/ih)==(ih>100 ? cap : Math.round(w*ih/100f)),"video");
                }
            }
            for (int n : new int[]{2,3,4,5,9}) {
                int cols = n==2 || n==4 ? 2 : 3;
                check(MediaSizes.columns(n)==cols,"columns "+n);
                check(MediaSizes.cell(w,n,4,480)==((n>=5 ? Math.min(w,480) : w)-4*(cols-1))/cols,"cell");
            }
        }
        check(MediaSizes.initial(933,704,1000,3000,640)==.64f,"640dp gallery cap");
        check(MediaSizes.maximum(.1f)==2,"one-to-one zoom floor");
        check(MediaSizes.initial(0,704,100,300,640)==0,"unmeasured gallery");
    }

    public static void main(String[] args) {
        check(!BarColors.light(0xff232b2f) && BarColors.readable(0xff232b2f,0xffe5e7e8)==0xffe5e7e8,
                "dark secondary toolbar");
        check(BarColors.light(0xfffefbff) && BarColors.readable(0xfffefbff,0xff202124)==0xff202124,
                "light secondary toolbar");
        check(BarColors.readable(0xfffefbff,0xffffffff)==0xff000000 && BarColors.light(0xfffefbff),
                "white text from a colored toolbar on a light surface");
        check("equal".equals(SplitPreference.normalizeMode("equal"))
                && "detail_first".equals(SplitPreference.normalizeMode("detail_first"))
                && "list_first".equals(SplitPreference.normalizeMode("list_first"))
                && "off".equals(SplitPreference.normalizeMode("off")),
                "known split modes preserved");
        for (String unknown : new String[]{null, "", "0.55", "0.45", "0.62", "custom"}) {
            check("equal".equals(SplitPreference.normalizeMode(unknown)), "unknown split mode falls back to equal: " + unknown);
            ratio(unknown, 933, .5f);
        }
        check(DetailLayout.leftPaneWidth(2448, .5f, true) == 1224 && DetailLayout.dividerX(2448, .5f, true) == 1224,
                "detail split 50:50 hairline");
        check(DetailLayout.leftPaneWidth(2448, .42f, true) == 1028 && DetailLayout.dividerX(2448, .42f, true) == 1028,
                "detail split 42:58 hairline");
        check(DetailLayout.leftPaneWidth(2448, .58f, true) == 1420 && DetailLayout.dividerX(2448, .58f, true) == 1420,
                "detail split 58:42 hairline");
        check(DetailLayout.leftPaneWidth(2448, .5f, false) == 2448 && DetailLayout.dividerX(2448, .5f, false) == -1,
                "collapsed detail hides hairline");
        check(DetailLayout.leftPaneWidth(1248, 0f, false) == 1248 && DetailLayout.dividerX(1248, 0f, false) == -1,
                "single-pane detail hides hairline");
        check(DetailLayout.leftPaneWidth(1248, 0f, true) == 1248 && DetailLayout.dividerX(1248, 0f, true) == -1,
                "zero-ratio detail hides hairline");
        check(MediaFrame.dividerColor(false) == 0xffe6e1e5 && MediaFrame.dividerColor(true) == 0xff2b2930,
                "detail hairline uses MediaFrame divider colors");
        check(RetryButton.rippleColor(0xffe5e7e8) == 0x33ffffff && RetryButton.rippleColor(0xff000000) == 0x1f000000,
                "retry button ripple contrast");
        boolean perfLogRemoved = false;
        try {
            Class.forName("com.hengye.share.ui.adaptive.PerfLog");
        } catch (ClassNotFoundException expected) {
            perfLogRemoved = true;
        }
        check(perfLogRemoved, "PerfLog must be removed in rc.11");
        for (int topInset : new int[]{0, 24}) {
            for (int railH : new int[]{704, 600, 480}) {
                for (int bottomInset : new int[]{0, 24, 48}) {
                    int expectedTop = railH - bottomInset - HomeLayout.RAIL_AVATAR_BOTTOM_MARGIN_DP - HomeLayout.RAIL_AVATAR_HEIGHT_DP;
                    int itemsBottom = HomeLayout.railItemsBottom(railH, topInset + 8, bottomInset + 8, HomeLayout.RAIL_ITEMS_HEIGHT_DP);
                    int actualTop = HomeLayout.railAvatarTop(railH, topInset, bottomInset);
                    check(actualTop == expectedTop && actualTop >= itemsBottom + 8,
                            "rail avatar bottom position " + railH + "/" + topInset + "/" + bottomInset);
                }
            }
        }
        int fb1ItemsBottom = HomeLayout.railItemsBottom(430, 24 + 8, 24 + 8, HomeLayout.RAIL_ITEMS_HEIGHT_DP);
        int fb1Top = HomeLayout.railAvatarTop(430, 24, 24);
        check(fb1Top == fb1ItemsBottom + 8 && fb1Top + 56 <= 430 - 24,
                "rail avatar first fallback 8dp below last button");
        int fb1TaskbarItemsBottom = HomeLayout.railItemsBottom(440, 24 + 8, 48 + 8, HomeLayout.RAIL_ITEMS_HEIGHT_DP);
        int fb1TaskbarTop = HomeLayout.railAvatarTop(440, 24, 48);
        check(fb1TaskbarTop == fb1TaskbarItemsBottom + 8 && fb1TaskbarTop + 56 <= 440 - 48,
                "rail avatar first fallback with persistent taskbar");
        check(HomeLayout.railAvatarTop(400, 24, 24) == 24
                && HomeLayout.railAvatarTop(360, 24, 48) == 24,
                "rail avatar second fallback returns to top inset");
        for (int height : new int[]{0,120,500}) {
            check(GroupMenu.slideOffset(height,0f)==-height,"hidden menu bottom meets toolbar");
            check(GroupMenu.slideOffset(height,.5f)==-height/2f,"half-revealed menu");
            check(GroupMenu.slideOffset(height,1f)==0,"open menu at anchor");
        }
        check(GroupMenu.containsCard(0,0,100,64,16) && GroupMenu.containsCard(99,0,100,64,16),
                "menu top corners accept touches");
        check(!GroupMenu.containsCard(1,63,100,64,16) && !GroupMenu.containsCard(99,63,100,64,16),
                "menu bottom corners dismiss");
        check(GroupMenu.containsCard(50,63,100,64,16) && !GroupMenu.containsCard(50,-1,100,64,16),
                "menu bottom center and top gutter");
        check(!BlurPolicy.late(15,10) && !BlurPolicy.late(20,10) && BlurPolicy.late(21,10),"late boundary");
        check(BlurPolicy.streak(0,120,12)==0,"12 late frames");
        int two = BlurPolicy.streak(BlurPolicy.streak(0,120,13),120,13);
        check(two==2 && BlurPolicy.streak(two,120,13)==BlurPolicy.LIMIT,"three bad windows");
        check(BlurPolicy.streak(BlurPolicy.streak(two,120,12),120,13)==1,"good window resets streak");
        check(BlurPolicy.streak(BlurPolicy.streak(two,119,13),120,13)==BlurPolicy.LIMIT,"idle discards partial window");
        check(ManualTheme.shouldDisable(true, true), "manual switch while following system");
        check(!ManualTheme.shouldDisable(false, true), "manual switch with follow off");
        check(!ManualTheme.shouldDisable(true, false), "automatic switch while following system");
        check(!ManualTheme.shouldDisable(false, false), "automatic switch with follow off");
        check(QuoteBlock.frameInset(42)==21 && 42-QuoteBlock.frameInset(42)==21,"detail quote even inset");
        check(QuoteBlock.frameInset(43)==21 && 43-QuoteBlock.frameInset(43)==22,"detail quote odd inset");
        check(QuoteBlock.frameInset(0)==0 && QuoteBlock.frameInset(-4)==0,"detail quote without padding");
        check(MediaFrame.quoteColor(false)==0x1f000000 && MediaFrame.quoteColor(true)==0x29ffffff,"quote hairline colors");
        // 18 cells, 56dp wide with 4dp gaps, inside 16dp end gutters.
        check(GalleryLayout.scrollTarget(16,56,360,400,1108,16)==0,"first thumbnail");
        check(GalleryLayout.scrollTarget(1036,56,360,0,1108,16)==748,"last thumbnail");
        check(GalleryLayout.scrollTarget(556,56,360,0,1108,16)==268,"middle thumbnail to right");
        check(GalleryLayout.scrollTarget(556,56,360,600,1108,16)==540,"middle thumbnail to left");
        check(GalleryLayout.scrollTarget(556,56,360,300,1108,16)==300,"visible thumbnail");
        check(GalleryLayout.scrollTarget(136,56,360,20,208,16)==0,"short strip");
        for (int width : new int[]{360,387,460,534}) {
            for (int count : new int[]{3,4}) {
                int first=DetailTabStyle.cellEdge(width,count,16,0);
                check(first==16,"first icon aligns with avatar");
                int sum=0;
                for (int i=0; i<count; i++) {
                    int start=DetailTabStyle.cellEdge(width,count,16,i);
                    int cell=DetailTabStyle.cellEdge(width,count,16,i+1)-start;
                    check(start==first+sum && cell==(width-32)/count+(i==count-1?(width-32)%count:0),
                            "detail tab "+i+" of "+count+" at "+width);
                    sum+=cell;
                }
                check(sum+32==width,"detail tabs fit viewport");
            }
        }
        check(DetailTabStyle.countMode(80,80,74)==0,"full count fits");
        check(DetailTabStyle.countMode(74,80,74)==1,"reduce count only");
        check(DetailTabStyle.countMode(73,80,74)==2,"omit count only");
        check(FeedColumns.needsMargins(0,0,0,0,179,42),"first margin assignment");
        check(FeedColumns.needsMargins(179,42,28,28,179,42),"recycled physical margins");
        check(FeedColumns.needsMargins(179,42,179,28,179,42),"recycled right margin");
        check(!FeedColumns.needsMargins(179,42,179,42,179,42),"stable row skips writes");
        check(GalleryLayout.plainCaption(null)==null && GalleryLayout.plainCaption(" \u200b\ufffc ")==null,"absent caption");
        check("[哈哈] #话题#\n正文".equals(GalleryLayout.plainCaption(" [哈哈] \u200b#话题#\n正文\ufffc ")),"plain caption");
        // Window content after the Rail/safe insets. Last three columns are list padding and body width.
        int[][] feeds = {
            {475,0,0,0,423}, {751,0,0,0,699}, {849,104,52,105,640},
            {620,24,24,24,520}, {411,0,0,0,359}, {905,0,0,0,853},
            {744,52,0,52,640}, {742,51,51,51,588}
        };
        for (int[] c : feeds) {
            int gutter = FeedColumns.gutter(c[0],c[1]!=0,24,640);
            check(gutter==c[1],"feed gutter "+c[0]);
            FeedColumns.Geometry feed = FeedColumns.measure(c[0],gutter,52,640);
            check(feed.left==c[2] && feed.right==c[3] && feed.body==c[4],"feed columns "+c[0]);
            check(feed.outside==(c[1]>=52) && feed.body+52+feed.left+feed.right==c[0],
                    "avatar fits inside the touchable row "+c[0]);
        }
        // Window width, list left/right, card inset, visible avatar left, body left/right/width.
        for (int[] c : new int[][]{
                {411,0,0,0,20,68,395,327}, {411,0,0,12,32,80,383,303},
                {475,0,0,0,20,68,459,391}, {475,0,0,12,32,80,447,367},
                {849,52,105,0,72,120,728,608}, {849,52,105,12,84,132,716,584}}) {
            int origin=c[1]+c[3], content=c[0]-c[1]-c[2]-2*c[3];
            FeedColumns.RowBounds row=FeedColumns.rowBounds(content,16,52,48,40);
            check(origin+row.avatar==c[4] && row.avatar-4>=0 && row.avatar+40+4<=content,
                    "avatar and touch area inside card "+c[0]+"/"+c[3]);
            check(origin+row.start==c[5] && origin+row.end==c[6] && row.width==c[7],
                    "body edges "+c[0]+"/"+c[3]);
        }
        FeedColumns.install(null);
        for (int[] c : new int[][]{{280,3},{351,3},{352,4},{360,4},{387,4},{400,4},{440,5},{560,6},{700,6}}) {
            check(GroupMenu.columns(c[0])==c[1],"menu columns at "+c[0]+"dp");
        }
        for (int[] c : new int[][]{
                {475,0,475,12,400}, {933,188,640,200,400}, {704,108,572,120,400},
                {411,0,411,12,387}, {390,60,330,72,306}, {390,60,360,72,306}}) {
            int[] menu = GroupMenu.bounds(c[0],c[1],c[2],12,400);
            check(menu[0]==c[3] && menu[1]==c[4],"group menu in "+c[0]+"dp window");
        }
        check(ChoicePopup.settingsLimit(390, 411, 411) == 0, "P1 settings dialog fits");
        check(ChoicePopup.settingsLimit(443, 466, 466) == 0, "F3 settings dialog fits its pane");
        check(ChoicePopup.settingsLimit(466, 466, 466) == 0, "exact fit keeps original width");
        check(ChoicePopup.settingsLimit(700, 466, 466) == 466, "oversized dialog in F3 pane");
        check(ChoicePopup.settingsLimit(700, 466, 933) == 466, "host narrower than window");
        check(ChoicePopup.settingsLimit(700, 933, 466) == 466, "window narrower than host");
        check(Embedding.launchAllowed(true, false, null, 0), "first embedded launch at boot");
        for (int elapsed : new int[]{0, 299, 300, 501}) {
            for (boolean open : new boolean[]{true, false}) {
                check(Embedding.launchAllowed(true, open, 1000L, 1000L + elapsed) == (elapsed >= 300),
                        "embedded launch after " + elapsed);
                check(Embedding.launchAllowed(false, open, 1000L, 1000L + elapsed) == open,
                        "single pane launch lock " + open);
            }
        }
        media();
        String sso = "com.hengye.share.module.sso.";
        for (String page : new String[]{"ThirdPartyLoginActivity","WeiboVerifiedCodeActivity",
                "WeiboSafetyVerifyActivity","WeiboSmsVerifyActivity"})
            check(LoginCard.limitDp(sso+page)==480,page);
        check(LoginCard.limitDp(sso+"WeiboWebAuthorizeActivity")==600,"Web card");
        check(LoginCard.limitDp("com.hengye.share.module.accountmanage.AccountManageActivity")==480,"Accounts");
        check(LoginCard.limitDp(sso+"OtherActivity")==0,"Other activity");
        check(LoginCard.wide(704,933,600),"Wide portrait");
        check(LoginCard.wide(600,475,475),"Landscape threshold");
        check(!LoginCard.wide(599,475,475),"Narrow landscape");
        check(!LoginCard.wide(600,751,599),"Narrow portrait");
        if (AdaptiveWindow.useRail(599) || !AdaptiveWindow.useRail(600)) throw new AssertionError("sw boundary");
        mode(599,479,AdaptiveWindow.Mode.COMPACT_SHORT);
        mode(599,480,AdaptiveWindow.Mode.COMPACT);
        mode(600,479,AdaptiveWindow.Mode.MEDIUM);
        mode(839,933,AdaptiveWindow.Mode.MEDIUM);
        mode(840,479,AdaptiveWindow.Mode.EXPANDED_SHORT);
        mode(840,480,AdaptiveWindow.Mode.EXPANDED);
        mode(933,704,AdaptiveWindow.Mode.EXPANDED);
        mode(1199,900,AdaptiveWindow.Mode.EXPANDED);
        mode(1200,900,AdaptiveWindow.Mode.LARGE);
        ratio("equal",933,.5f);
        ratio("detail_first",959,.42f);
        ratio("list_first",959,.58f);
        ratio("detail_first",960,.42f);
        ratio("list_first",960,.58f);
        ratio("off",933,0);
        ratio("equal",679,0);
        ratio("equal",680,0);
        ratio("equal",839,0);
        ratio("equal",840,.5f);
        ratio("detail_first",869,0);
        ratio("detail_first",870,.42f);
        check(!AdaptiveWindow.canSplit(933,479,.5f) && AdaptiveWindow.canSplit(840,480,.5f),"height");
        for (int[] wh : new int[][]{{704,933},{933,704},{475,751},{751,475},{446,704},{704,446}}) {
            int w = wh[0], h = wh[1];
            int[] size = AdaptiveWindow.dimensions(w*2,h*2,2);
            check(size[0]==w && size[1]==h && size[2]==Math.min(w,h),"dimensions");
            check(AdaptiveWindow.useRail(size[2])==(w>=704 && h>=704),"rail "+w+"x"+h);
            for (float f : new float[]{.42f,.5f,.58f})
                check(AdaptiveWindow.canSplit(w,h,f)==(w==933),"split "+w+"x"+h+" "+f);
        }
        for (boolean fold : new boolean[]{false,true}) {
            for (String pref : new String[]{null,"0","1","2"}) {
                int expected = pref==null ? (fold ? -1 : 1) : "0".equals(pref) ? -1 : "2".equals(pref) ? 6 : 1;
                check(Orientation.request(pref,599,fold,false)==expected,"compact orientation");
                check(Orientation.request(pref,600,fold,false)==-1,"large orientation");
                check(Orientation.request(pref,599,fold,true)==-1,"translucent");
            }
        }
        for (int[] wh : new int[][]{{933,704},{704,933},{475,751}}) {
            int w=wh[0], h=wh[1], cap=w==475 ? w : 640;
            for (int[] image : new int[][]{{1000,1400},{1600,900},{1000,1000},{1000,4000}}) {
                int iw=image[0], ih=image[1];
                float fit=Math.min((float)w/iw,(float)h/ih);
                float start=ih==4000 ? (float)Math.min(w,cap)/iw/fit : 1;
                float[] levels=com.hengye.share.ui.adaptive.PhotoZoom.levels(w,h,iw,ih,cap);
                check(Math.abs(levels[0]-start)<.0001f,"PhotoView initial");
                check(Math.abs(levels[1]-Math.max(2,3*start*fit)/fit)<.0001f,"PhotoView max");
                check(Math.abs(levels[2]-(ih==4000 ? start : Math.min(2.5f,levels[1])))<.0001f,"PhotoView double tap");
            }
        }
        check("3.9.6-foldable.1-rc.9".equals(FoldVersion.parseLabel("3.9.6-foldable.1-rc.9", "3.9.6")),
                "foldable version from asset line");
        check("3.9.6-foldable.1-rc.9".equals(FoldVersion.parseLabel("  \ufeff3.9.6-foldable.1-rc.9 \r\n", "3.9.6")),
                "foldable version trims whitespace and BOM");
        check("3.9.6".equals(FoldVersion.parseLabel(null, "3.9.6"))
                && "3.9.6".equals(FoldVersion.parseLabel("   ", "3.9.6")),
                "missing or blank asset falls back to package versionName");
        check("3.9.6".equals(FoldVersion.parseLabel(null, null))
                && "3.9.6".equals(FoldVersion.parseLabel("", "  ")),
                "missing asset and package versionName falls back to 3.9.6");
        check("https://github.com/Theo-lzwk/share/releases".equals(FoldVersion.RELEASES_URL),
                "foldable releases URL");
        int[] unchanged = FeedMedia.fitWithin(800, 600, 1000);
        check(unchanged[0] == 800 && unchanged[1] == 600, "comment image within width unchanged");
        int[] exactFit = FeedMedia.fitWithin(1000, 600, 1000);
        check(exactFit[0] == 1000 && exactFit[1] == 600, "comment image exact width unchanged");
        int[] shrunk = FeedMedia.fitWithin(1200, 900, 800);
        check(shrunk[0] == 800 && shrunk[1] == 600, "comment image scales proportionally down");
        int[] tallShrunk = FeedMedia.fitWithin(1000, 2000, 600);
        check(tallShrunk[0] == 600 && tallShrunk[1] == 1200, "tall comment image preserves ratio");
        int[] thinShrunk = FeedMedia.fitWithin(1000, 1, 100);
        check(thinShrunk[0] == 100 && thinShrunk[1] == 1, "comment image height floor at 1px");
        check("0:12".equals(PlayerChrome.compactTime("00:12"))
                && "1:05".equals(PlayerChrome.compactTime("01:05"))
                && "12:34".equals(PlayerChrome.compactTime("12:34"))
                && "1:02:03".equals(PlayerChrome.compactTime("1:02:03"))
                && "0:00".equals(PlayerChrome.compactTime(null)),
                "player compact time formatting");
        check("1x".equals(PlayerChrome.formatSpeedLabel("倍速"))
                && "1x".equals(PlayerChrome.formatSpeedLabel("1.0x"))
                && "2x".equals(PlayerChrome.formatSpeedLabel("2.0x"))
                && "0.5x".equals(PlayerChrome.formatSpeedLabel("0.5x"))
                && "1.25x".equals(PlayerChrome.formatSpeedLabel("1.25x"))
                && "1.5x".equals(PlayerChrome.formatSpeedLabel("1.5X")),
                "player speed label formatting");
        check("赞".equals(PlayerChrome.formatLikeLabel(0, "0"))
                && "41".equals(PlayerChrome.formatLikeLabel(41, "41"))
                && "1.2万".equals(PlayerChrome.formatLikeLabel(12345, "1.2万"))
                && "7".equals(PlayerChrome.formatLikeLabel(7, "")),
                "player like count formatting");
        check(VideoGlass.CAPTURE_FPS == 15
                && VideoGlass.CAPTURE_INTERVAL_MS == 1000L / 15
                && VideoGlass.DOWNSAMPLE_DIVISOR == 8
                && VideoGlass.PLAYER_RENDER_MODE == VideoGlass.RENDER_MODE_TEXTURE
                && VideoGlass.playerRenderMode() == 2
                && "player_glass_effect".equals(VideoGlass.PREF_PLAYER_GLASS),
                "video glass constants and defaults");
        int[] landSample = VideoGlass.sampleSize(2448, 1377, VideoGlass.DOWNSAMPLE_DIVISOR);
        check(landSample[0] == 306 && landSample[1] == 173, "video glass 1/8 landscape sample size");
        int[] tinySample = VideoGlass.sampleSize(80, 60, VideoGlass.DOWNSAMPLE_DIVISOR);
        check(tinySample[0] == 16 && tinySample[1] == 16, "video glass minimum sample floor");
        int[] bigSample = VideoGlass.sampleSize(3840, 2160, VideoGlass.DOWNSAMPLE_DIVISOR);
        check(bigSample[0] == 360 && bigSample[1] == 270, "video glass sample ceiling cap");
        int[] zeroSample = VideoGlass.sampleSize(0, 1080, VideoGlass.DOWNSAMPLE_DIVISOR);
        check(zeroSample[0] == 0 && zeroSample[1] == 0, "video glass invalid dimensions");
        check(PlayerMoreSheet.SPEED_COUNT == 5
                && "0.5x".equals(PlayerMoreSheet.speedLabelForIndex(0))
                && "1x".equals(PlayerMoreSheet.speedLabelForIndex(1))
                && "1.25x".equals(PlayerMoreSheet.speedLabelForIndex(2))
                && "1.5x".equals(PlayerMoreSheet.speedLabelForIndex(3))
                && "2x".equals(PlayerMoreSheet.speedLabelForIndex(4))
                && PlayerMoreSheet.normalizeSpeedIndex(-1) == 1
                && PlayerMoreSheet.normalizeSpeedIndex(99) == 1,
                "player more sheet speed labels and bounds");
        check(PlayerMoreSheet.cardWidthPx(411 * 3, 892 * 3, 3f) == (411 - 24) * 3,
                "player more sheet phone portrait width");
        check(PlayerMoreSheet.cardWidthPx(892 * 3, 411 * 3, 3f) == 400 * 3,
                "player more sheet landscape width cap");
        check(PlayerMoreSheet.cardWidthPx(704 * 3, 933 * 3, 3f) == 440 * 3,
                "player more sheet unfolded portrait width cap");
        check(PlayerMoreSheet.cardWidthPx(933 * 3, 704 * 3, 3f) == 400 * 3,
                "player more sheet unfolded landscape width cap");
        check(PlayerMoreSheet.cardWidthPx(0, 1000, 3f) == 0,
                "player more sheet invalid width");
        check(Math.abs(MiniPlayer.DEFAULT_WIDTH_RATIO - 0.70f) < 0.0001f
                && Math.abs(MiniPlayer.MIN_WIDTH_RATIO - 0.30f) < 0.0001f
                && MiniPlayer.MAX_HORIZONTAL_MARGIN_DP == 16
                && "mini_player_x".equals(MiniPlayer.PREF_X)
                && "mini_player_y".equals(MiniPlayer.PREF_Y)
                && "mini_player_width".equals(MiniPlayer.PREF_WIDTH),
                "mini player constants and preference keys");
        // Phone portrait 1080x2400 @3x: short side 1080 -> default 756, min 324, max 1080-96=984.
        check(MiniPlayer.defaultWidthPx(1080, 2400, 3f) == 756
                && MiniPlayer.minWidthPx(1080, 2400) == 324
                && MiniPlayer.maxWidthPx(1080, 3f) == 984,
                "mini player phone portrait width limits");
        // Fold 8 unfolded landscape 2448x1848 @2.625x: short side 1848 -> default 1294, min 554, max 2448-84=2364.
        check(MiniPlayer.defaultWidthPx(2448, 1848, 2.625f) == Math.round(1848 * 0.70f)
                && MiniPlayer.minWidthPx(2448, 1848) == Math.round(1848 * 0.30f)
                && MiniPlayer.maxWidthPx(2448, 2.625f) == 2448 - Math.round(16 * 2.625f) * 2,
                "mini player unfolded landscape width limits");
        int[] miniLand = MiniPlayer.clampSize(756, 16f / 9f, 1080, 2400, 3f);
        check(miniLand[0] == 756 && miniLand[1] == 425, "mini player 16:9 default size");
        int[] miniSmall = MiniPlayer.clampSize(100, 16f / 9f, 1080, 2400, 3f);
        check(miniSmall[0] == 324 && miniSmall[1] == 182, "mini player min width clamp");
        int[] miniBig = MiniPlayer.clampSize(2000, 16f / 9f, 1080, 2400, 3f);
        check(miniBig[0] == 984 && miniBig[1] == 554, "mini player max width clamp");
        // Portrait 9:16 video on short landscape screen 2400x1080 @3x: height cap keeps window inside screen and keeps ratio.
        int[] miniTallOnLand = MiniPlayer.clampSize(756, 9f / 16f, 2400, 1080, 3f);
        check(miniTallOnLand[1] <= 1080 - 96 && Math.abs((float) miniTallOnLand[0] / miniTallOnLand[1] - 9f / 16f) < 0.02f,
                "mini player portrait video clamped to landscape height with ratio");
        int[] posClamp = MiniPlayer.clampPosition(-50, 3000, 756, 425, 1080, 2400);
        check(posClamp[0] == 0 && posClamp[1] == 2400 - 425, "mini player position clamped inside screen");
        check(MiniPlayer.projectedResizeWidth(640, 360, 0f, 0f, 16f / 9f) == 640
                && MiniPlayer.projectedResizeWidth(640, 360, 160f, 90f, 16f / 9f) == 800,
                "mini player proportional corner resize projection");
        check("https://f.video.weibocdn.com/a/b/clip.mp4".equals(
                MiniPlayer.normalizeUrl("https://f.video.weibocdn.com/a/b/clip.mp4?Expires=1700&ssig=abc#t=5")),
                "mini player url normalization strips query and fragment");
        check(MiniPlayer.isSameVideo("51001", "m1", "https://v/1.mp4?Expires=1", "51001", "m1", "https://v/1.mp4?Expires=2"),
                "mini player same video by statusId");
        check(!MiniPlayer.isSameVideo("51001", "m1", "https://v/1.mp4", "51002", "m2", "https://v/2.mp4"),
                "mini player different video by statusId");
        check(!MiniPlayer.isSameVideo("51001", "m1", "https://v/1.mp4", "51001", "m2", "https://v/2.mp4"),
                "mini player different mediaKey with same statusId");
        check(MiniPlayer.isSameVideo(null, null, "https://v/clip.mp4?Expires=1&ssig=a", "", null, "https://v/clip.mp4?Expires=9&ssig=b"),
                "mini player same video fallback by normalized url");
        check(!MiniPlayer.isSameVideo(null, null, "https://v/a.mp4", null, null, "https://v/b.mp4"),
                "mini player different video fallback by normalized url");
        // R06 rc.11 Group E: player -> detail 58:42 split rule, marked action only, and compact left-pane chrome.
        check("player-detail".equals(Embedding.PLAYER_DETAIL_TAG)
                && "com.hengye.share.PLAYER_DETAIL_SPLIT".equals(Embedding.ACTION_PLAYER_DETAIL_SPLIT)
                && Math.abs(Embedding.PLAYER_DETAIL_RATIO - 0.58f) < 0.0001f
                && Embedding.PLAYER_DETAIL_MIN_WIDTH_DP == 870,
                "player-detail embedding rule constants");
        check(Embedding.matchesPlayerDetailAction(Embedding.ACTION_PLAYER_DETAIL_SPLIT)
                && !Embedding.matchesPlayerDetailAction(null)
                && !Embedding.matchesPlayerDetailAction("")
                && !Embedding.matchesPlayerDetailAction("android.intent.action.VIEW")
                && !Embedding.matchesPlayerDetailAction("com.hengye.share.FULL_PUBLISH"),
                "player-detail split matches only marked intent action");
        check(Embedding.canPlayerDetailSplit(933, 704)
                && Math.abs(Embedding.splitFractionForTag(Embedding.PLAYER_DETAIL_TAG, 933, 704) - 0.58f) < 0.0001f,
                "Fold 8 inner landscape splits player-detail 58:42");
        check(Embedding.canPlayerDetailSplit(1200, 800)
                && Math.abs(Embedding.splitFractionForTag(Embedding.PLAYER_DETAIL_TAG, 1200, 800) - 0.58f) < 0.0001f,
                "tablet landscape splits player-detail 58:42");
        check(Embedding.canPlayerDetailSplit(870, 480)
                && Math.abs(Embedding.splitFractionForTag(Embedding.PLAYER_DETAIL_TAG, 870, 480) - 0.58f) < 0.0001f,
                "player-detail exact minimum split boundary");
        for (int[] noSplit : new int[][]{{869, 480}, {870, 479}, {870, 870}, {704, 933}, {900, 1200},
                {475, 751}, {751, 475}, {411, 892}, {892, 411}}) {
            check(!Embedding.canPlayerDetailSplit(noSplit[0], noSplit[1])
                    && Embedding.splitFractionForTag(Embedding.PLAYER_DETAIL_TAG, noSplit[0], noSplit[1]) == 0f,
                    "player-detail expands instead of splitting at " + noSplit[0] + "x" + noSplit[1]);
        }
        check(Math.abs(Embedding.splitFractionForTag("messages", 933, 704) - 0.5f) < 0.0001f
                && Embedding.splitFractionForTag("messages", 704, 933) == 0f,
                "existing split rule unchanged: messages");
        check(Embedding.splitFractionForTag("settings", 933, 704) < 0f
                && Embedding.splitFractionForTag("settings-placeholder", 933, 704) < 0f,
                "settings embedding tags removed in R08 D1");
        check(Embedding.splitFractionForTag("other", 933, 704) < 0f, "unknown split tag keeps defaults");
        check(PlayerChrome.COMPACT_LANDSCAPE_MAX_DP == 600
                && PlayerChrome.EMBEDDED_LANDSCAPE_MIN_DP == 420
                && PlayerChrome.useLandscapeLayout(933, 704, false)
                && !PlayerChrome.useCompactLandscape(933)
                && PlayerChrome.useLandscapeLayout(541, 704, true)
                && PlayerChrome.useCompactLandscape(541)
                && PlayerChrome.useLandscapeLayout(505, 480, true)
                && PlayerChrome.useCompactLandscape(505)
                && !PlayerChrome.useLandscapeLayout(704, 933, false)
                && !PlayerChrome.useLandscapeLayout(475, 751, false)
                && PlayerChrome.useLandscapeLayout(751, 475, false)
                && !PlayerChrome.useCompactLandscape(751)
                && !PlayerChrome.useLandscapeLayout(380, 704, true),
                "player chrome layout mode and compact left-pane thresholds");
        check(DetailLayout.activePagerChildIndex(0, 0, 1028, new int[]{0, 1028, 2056}, new int[]{1028, 2056, 3084}) == 0
                && DetailLayout.activePagerChildIndex(1028, 0, 1028, new int[]{0, 1028, 2056}, new int[]{1028, 2056, 3084}) == 1
                && DetailLayout.activePagerChildIndex(2056, 0, 1028, new int[]{0, 1028, 2056}, new int[]{1028, 2056, 3084}) == 2
                && DetailLayout.activePagerChildIndex(0, 0, 1028, new int[]{1028, 0, 2056}, new int[]{2056, 1028, 3084}) == 1
                && DetailLayout.activePagerChildIndex(1028, 0, 1028, new int[]{1028, 0, 2056}, new int[]{2056, 1028, 3084}) == 0
                && DetailLayout.activePagerChildIndex(2056, 0, 1028, new int[]{1028, 0, 2056}, new int[]{2056, 1028, 3084}) == 2
                && DetailLayout.activePagerChildIndex(0, 0, 1028, new int[]{0, 0}, new int[]{0, 0}) == -1
                && DetailLayout.activePagerChildIndex(0, 0, 1028, null, null) == -1,
                "detail split active pager child selection");
        // R07 rc.13 Group B: player-detail registry, inline auto-play guard, bottom padding shift, and edge blur guard.
        check(Embedding.isMediaPlayerClassName("com.hengye.share.module.media.MediaPlayerActivity")
                && !Embedding.isMediaPlayerClassName("com.hengye.share.module.statusdetail.StatusDetail2Activity")
                && !Embedding.isMediaPlayerClassName(null),
                "embedding media player class name match");
        check(Embedding.isStatusDetailClassName("com.hengye.share.module.statusdetail.StatusDetailActivity")
                && Embedding.isStatusDetailClassName("com.hengye.share.module.statusdetail.StatusDetail2Activity")
                && !Embedding.isStatusDetailClassName("com.hengye.share.module.media.MediaPlayerActivity")
                && !Embedding.isStatusDetailClassName(null),
                "embedding status detail class name match");
        check(Embedding.shouldSuppressInlineAutoPlay(true, true, true)
                && Embedding.shouldSuppressInlineAutoPlay(true, true, false)
                && Embedding.shouldSuppressInlineAutoPlay(true, false, false)
                && Embedding.shouldSuppressInlineAutoPlay(false, true, true)
                && !Embedding.shouldSuppressInlineAutoPlay(false, true, false)
                && !Embedding.shouldSuppressInlineAutoPlay(false, false, true)
                && !Embedding.shouldSuppressInlineAutoPlay(false, false, false),
                "inline auto-play suppression matrix");
        check(PlayerChrome.LAND_BOTTOM_PADDING_DP == 5
                && PlayerChrome.LAND_COMPACT_BOTTOM_PADDING_DP == 10
                && PlayerChrome.landscapeBottomPaddingDp(false) == 5
                && PlayerChrome.landscapeBottomPaddingDp(true) == 10,
                "player chrome non-compact landscape bottom shift");
        // Fold 8 F3 (2448x1848 @2.625x): 16:9 video is y=[235, 1612]; bottom capsules clear the video edge.
        int f3BottomPad = Math.round(PlayerChrome.landscapeBottomPaddingDp(false) * 2.625f);
        int f3CtrlH = Math.round(40 * 2.625f);
        int f3InfoGap = Math.round(8 * 2.625f);
        int f3PillH = Math.round(36 * 2.625f);
        int f3PillBottom = 1848 - f3BottomPad - f3CtrlH - f3InfoGap;
        int f3PillTop = f3PillBottom - f3PillH;
        check(f3PillTop == 1614 && f3PillBottom == 1709 && f3PillTop > 1612,
                "Fold 8 F3 16:9 bottom capsules sit completely below video edge");
        check(Math.abs(VideoGlass.MIN_BLUR_OVERLAP_RATIO - 0.20f) < 0.0001f
                && VideoGlass.verticalOverlap(235f, 1612f, 1614f, 1709f) == 0f
                && VideoGlass.verticalOverlap(235f, 1612f, 1602f, 1697f) == 10f
                && !VideoGlass.shouldSkipEdgeBlur(235f, 1612f, 1614f, 1709f)
                && VideoGlass.shouldSkipEdgeBlur(235f, 1612f, 1602f, 1697f)
                && VideoGlass.shouldSkipEdgeBlur(235f, 1612f, 1594f, 1689f)
                && !VideoGlass.shouldSkipEdgeBlur(235f, 1612f, 1593f, 1688f)
                && !VideoGlass.shouldSkipEdgeBlur(0f, 1848f, 1614f, 1709f)
                && VideoGlass.shouldSkipEdgeBlur(160f, 1688f, 70f, 175f)
                && !VideoGlass.shouldSkipEdgeBlur(235f, 1612f, 1600f, 1600f),
                "video glass edge blur overlap threshold");
        // R07 rc.13 Group C: split-detail control, circular detail/fullscreen button sizes, and pinch/spread thresholds.
        check(Embedding.isPlayerDetailSplitActiveState(true, true, true)
                && !Embedding.isPlayerDetailSplitActiveState(false, true, true)
                && !Embedding.isPlayerDetailSplitActiveState(true, false, true)
                && !Embedding.isPlayerDetailSplitActiveState(true, true, false)
                && !Embedding.isPlayerDetailSplitActiveState(false, false, false),
                "player-detail split active state matrix");
        check("https://f.video.weibocdn.com/a/b/clip.mp4".equals(
                Embedding.normalizeVideoUrl("https://f.video.weibocdn.com/a/b/clip.mp4?Expires=1700&ssig=abc#t=5"))
                && Embedding.normalizeVideoUrl(null) == null
                && Embedding.normalizeVideoUrl("   ") == null,
                "embedding video url normalization");
        check(Embedding.isSameVideoIdentity("51001", "m1", "https://v/1.mp4?Expires=1", "51001", "m1", "https://v/1.mp4?Expires=2")
                && Embedding.isSameVideoIdentity("51001", null, null, "51001", "m1", "https://v/1.mp4")
                && !Embedding.isSameVideoIdentity("51001", "m1", "https://v/1.mp4", "51002", "m2", "https://v/2.mp4")
                && !Embedding.isSameVideoIdentity("51001", "m1", "https://v/1.mp4", "51001", "m2", "https://v/2.mp4")
                && Embedding.isSameVideoIdentity(null, "m1", null, "", "m1", null)
                && !Embedding.isSameVideoIdentity(null, "m1", null, null, "m2", null)
                && Embedding.isSameVideoIdentity(null, null, "https://v/clip.mp4?Expires=1", null, null, "https://v/clip.mp4?Expires=9")
                && !Embedding.isSameVideoIdentity(null, null, "https://v/a.mp4", null, null, "https://v/b.mp4"),
                "embedding split detail video identity comparison");
        check(PlayerChrome.DETAIL_BTN_SIZE_DP == 36
                && PlayerChrome.DETAIL_BTN_COMPACT_SIZE_DP == 34
                && PlayerChrome.detailButtonSizeDp(false) == 36
                && PlayerChrome.detailButtonSizeDp(true) == 34,
                "player chrome circular detail button dimensions");
        check(Math.abs(PlayerChrome.PINCH_OPEN_DETAIL_SCALE - 0.80f) < 0.0001f
                && Math.abs(PlayerChrome.PINCH_EXIT_SPLIT_SCALE - 1.25f) < 0.0001f
                && PlayerChrome.PINCH_MIN_SPAN_DELTA_DP == 28
                && PlayerChrome.PINCH_COOLDOWN_MS == 500L,
                "player chrome pinch gesture constants");
        check(PlayerChrome.canAcceptPinchGesture(false, false, false, false)
                && !PlayerChrome.canAcceptPinchGesture(true, false, false, false)
                && !PlayerChrome.canAcceptPinchGesture(false, true, false, false)
                && !PlayerChrome.canAcceptPinchGesture(false, false, true, false)
                && !PlayerChrome.canAcceptPinchGesture(false, false, false, true),
                "player chrome pinch gesture guard states");
        check(PlayerChrome.isPinchCooldownElapsed(0L, 100L)
                && !PlayerChrome.isPinchCooldownElapsed(1000L, 1499L)
                && PlayerChrome.isPinchCooldownElapsed(1000L, 1500L)
                && PlayerChrome.isPinchCooldownElapsed(1000L, 1600L),
                "player chrome pinch gesture cooldown");
        float minDelta = PlayerChrome.PINCH_MIN_SPAN_DELTA_DP * 2.625f;
        check(PlayerChrome.evaluatePinchAction(0.80f, 300f, 220f, minDelta, false, true) == PlayerChrome.PINCH_ACTION_OPEN_DETAIL
                && PlayerChrome.evaluatePinchAction(0.80f, 300f, 250f, minDelta, false, true) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(0.81f, 300f, 200f, minDelta, false, true) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(0.70f, 300f, 200f, minDelta, false, false) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(1.30f, 200f, 300f, minDelta, false, true) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(0.70f, 300f, 200f, minDelta, true, true) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(1.25f, 200f, 280f, minDelta, true, true) == PlayerChrome.PINCH_ACTION_EXIT_SPLIT
                && PlayerChrome.evaluatePinchAction(1.25f, 200f, 250f, minDelta, true, true) == PlayerChrome.PINCH_ACTION_NONE
                && PlayerChrome.evaluatePinchAction(1.24f, 200f, 300f, minDelta, true, true) == PlayerChrome.PINCH_ACTION_NONE,
                "player chrome pinch and spread gesture action evaluation");
        // R08 4.1.0-rc.1 Group A: BarColors default accent (#1b92e2), alpha derivation, and on-accent contrast.
        check(BarColors.DEFAULT_ACCENT == 0xff1b92e2
                && BarColors.accent() == 0xff1b92e2
                && BarColors.normalizeAccent(0) == 0xff1b92e2
                && BarColors.normalizeAccent(0x001b92e2) == 0xff1b92e2
                && BarColors.normalizeAccent(0x802196f3) == 0xff2196f3
                && BarColors.accentWithAlpha(0xff1b92e2, 0x33) == 0x331b92e2
                && BarColors.accentWithAlpha(0xff1b92e2, 0x1f) == 0x1f1b92e2
                && BarColors.accentWithAlpha(0, 0x33) == 0x331b92e2
                && BarColors.onAccent(0xff1b92e2) == 0xffffffff
                && BarColors.onAccent(0xff2196f3) == 0xffffffff
                && BarColors.onAccent(0xfffb7299) == 0xffffffff
                && BarColors.onAccent(0xffffffff) == 0xff000000
                && BarColors.onAccent(0xffeefd54) == 0xff000000,
                "BarColors accent default, normalization, alpha highlight, and on-accent ink");
        // R08 4.1.0-rc.1 Group B: hot category dedup, rail search menu visibility, and SearchLayout geometry.
        check("hot_category_root".equals(HomeFeed.HOT_CATEGORY_TAG) && !HomeFeed.isHotCategoryRoot(null),
                "HomeFeed hot category root tag constant");
        HotCategories.Accessor<String[]> catAcc = new HotCategories.Accessor<String[]>() {
            @Override public String gid(String[] item) { return item[0]; }
            @Override public String containerId(String[] item) { return item[1]; }
            @Override public String title(String[] item) { return item[2]; }
        };
        check(HotCategories.isVirtualDiscovery("-100", "999")
                && HotCategories.isVirtualDiscovery("1", "231619")
                && !HotCategories.isVirtualDiscovery("102803", "102803")
                && HotCategories.isLeadingDefault("\u63a8\u8350")
                && HotCategories.isLeadingDefault("\u70ed\u95e8")
                && !HotCategories.isLeadingDefault("\u89c6\u9891"),
                "HotCategories virtual discovery and leading default predicates");
        java.util.ArrayList<String[]> cleanCats = new java.util.ArrayList<>();
        cleanCats.add(new String[]{"102803", "102803", "\u63a8\u8350"});
        cleanCats.add(new String[]{"231159", "231159", "\u89c6\u9891"});
        check(!HotCategories.sanitizeLoaded(cleanCats, catAcc) && cleanCats.size() == 2,
                "HotCategories clean cache unchanged");
        java.util.ArrayList<String[]> dirtyCats = new java.util.ArrayList<>();
        dirtyCats.add(new String[]{"-100", "231619", "\u53d1\u73b0"});
        dirtyCats.add(new String[]{"102803", "102803", "\u63a8\u8350"});
        dirtyCats.add(new String[]{"-100", "231619", "\u53d1\u73b0"});
        dirtyCats.add(new String[]{"102803", "102803", "\u63a8\u8350"});
        dirtyCats.add(new String[]{"102804", "102804", "\u70ed\u95e8"});
        dirtyCats.add(new String[]{"231159", "231159", "\u89c6\u9891"});
        check(HotCategories.sanitizeLoaded(dirtyCats, catAcc)
                && dirtyCats.size() == 2
                && "\u63a8\u8350".equals(dirtyCats.get(0)[2])
                && "\u89c6\u9891".equals(dirtyCats.get(1)[2]),
                "HotCategories repairs duplicated discovery and recommend/hot items");
        java.util.ArrayList<String[]> firstSave = new java.util.ArrayList<>();
        firstSave.add(new String[]{"-100", "231619", "\u53d1\u73b0"});
        firstSave.add(new String[]{"102803", "102803", "\u63a8\u8350"});
        firstSave.add(new String[]{"231159", "231159", "\u89c6\u9891"});
        java.util.ArrayList<String[]> toSave = HotCategories.forSave(firstSave, catAcc);
        check(firstSave.size() == 3
                && toSave.size() == 2
                && "\u63a8\u8350".equals(toSave.get(0)[2])
                && "\u89c6\u9891".equals(toSave.get(1)[2]),
                "HotCategories forSave strips virtual discovery without mutating live list");
        check(TopBar.showSearchMenu(475) && TopBar.showSearchMenu(599)
                && !TopBar.showSearchMenu(600) && !TopBar.showSearchMenu(704) && !TopBar.showSearchMenu(933),
                "TopBar hides search menu item whenever rail is shown");
        check(SearchLayout.barZoneHeightDp() == 60
                && SearchLayout.BAR_HEIGHT_DP == 44
                && SearchLayout.BACK_GAP_DP == 10
                && SearchLayout.OUTER_MARGIN_DP == 16
                && SearchLayout.COLUMN_CAP_DP == 640,
                "SearchLayout constants");
        // F1 outer 475dp (wide=false): 16dp outer margins, 0 content gutter.
        check(SearchLayout.contentGutter(475, false, 24, 640) == 0
                && SearchLayout.barHorizontalMargin(475, false, 16, 24, 640) == 16
                && SearchLayout.capsuleWidth(475, 16, 44, 10) == 389
                && SearchLayout.discussionBarMargin(475, false, 16, 24, 640) == 16,
                "SearchLayout outer screen F1 geometry");
        // F3 inner landscape 933dp (wide=true): 146dp symmetric gutter aligns search bar, lists, and discussion bar to 640dp column.
        check(SearchLayout.contentGutter(933, true, 24, 640) == 146
                && SearchLayout.barHorizontalMargin(933, true, 16, 24, 640) == 146
                && SearchLayout.capsuleWidth(933, 146, 44, 10) == 587
                && SearchLayout.discussionBarMargin(933, true, 16, 24, 640) == 146,
                "SearchLayout inner landscape F3 geometry");
        // F4 inner portrait 704dp (wide=true): 32dp symmetric gutter -> 640dp column.
        check(SearchLayout.contentGutter(704, true, 24, 640) == 32
                && SearchLayout.barHorizontalMargin(704, true, 16, 24, 640) == 32
                && SearchLayout.capsuleWidth(704, 32, 44, 10) == 586
                && SearchLayout.discussionBarMargin(704, true, 16, 24, 640) == 32,
                "SearchLayout inner portrait F4 geometry");
        // R08 4.1.0-rc.1 Group C: EmoticonStore index parsing, version dir checks, cleanup, and official log format.
        check(EmoticonStore.path(null) == null && EmoticonStore.path("[\u6d77\u738b]") == null,
                "EmoticonStore returns null before initialization");
        check(EmoticonStore.isValidVersion("3c229034ebfc")
                && EmoticonStore.isValidVersion("v1.2_3-rc1")
                && !EmoticonStore.isValidVersion(null)
                && !EmoticonStore.isValidVersion("")
                && !EmoticonStore.isValidVersion(".hidden")
                && !EmoticonStore.isValidVersion("../escape")
                && !EmoticonStore.isValidVersion("a/b"),
                "EmoticonStore version validation");
        check(EmoticonStore.isSafeFileName("e0364.webp")
                && !EmoticonStore.isSafeFileName(null)
                && !EmoticonStore.isSafeFileName("")
                && !EmoticonStore.isSafeFileName(".ready")
                && !EmoticonStore.isSafeFileName("../e0.webp")
                && !EmoticonStore.isSafeFileName("sub/e0.webp")
                && !EmoticonStore.isSafeFileName("sub\\e0.webp"),
                "EmoticonStore safe filename validation");
        check(EmoticonStore.shouldDeleteVersionEntry("oldver", "3c229034ebfc")
                && EmoticonStore.shouldDeleteVersionEntry(".tmp-123", "3c229034ebfc")
                && !EmoticonStore.shouldDeleteVersionEntry("3c229034ebfc", "3c229034ebfc")
                && !EmoticonStore.shouldDeleteVersionEntry("", "3c229034ebfc"),
                "EmoticonStore old version cleanup filter");
        String sampleIndex = "\ufeff{\"version\":\"3c229034ebfc\",\"size\":72,\"source\":\"weibo\",\"packs\":126,"
                + "\"extra\":[1,true,false,null,{\"nested\":\"ok\"}],"
                + "\"items\":{\"[\u6d77\u738b]\":\"e0364.webp\",\"[\\u6cea\\u5954]\":\"e0999.webp\",\"[222]\":\"e0364.webp\"}}";
        EmoticonStore.Index parsedIdx = EmoticonStore.parseIndex(sampleIndex);
        check(parsedIdx != null
                && "3c229034ebfc".equals(parsedIdx.version)
                && parsedIdx.items.size() == 3
                && "e0364.webp".equals(parsedIdx.items.get("[\u6d77\u738b]"))
                && "e0999.webp".equals(parsedIdx.items.get("[\u6cea\u5954]"))
                && "e0364.webp".equals(parsedIdx.items.get("[222]")),
                "EmoticonStore parses valid index.json with BOM, escapes, and extra fields");
        for (String badJson : new String[]{
                null, "", "{}", "{\"version\":\"abc\",\"items\":{}}",
                "{\"items\":{\"[a]\":\"e0.webp\"}}",
                "{\"version\":\"../bad\",\"items\":{\"[a]\":\"e0.webp\"}}",
                "{\"version\":\"abc\",\"items\":{\"[a]\":\"../e0.webp\"}}",
                "{\"version\":\"abc\",\"items\":{\"[a]\":\"e0.webp\"}} trailing"}) {
            check(EmoticonStore.parseIndex(badJson) == null, "EmoticonStore rejects invalid index: " + badJson);
        }
        check("official emoticon packs=3 ids=[p1,p2,p3] entries=120".equals(
                EmoticonStore.formatOfficialLog(3, java.util.Arrays.asList("p1", "p2", "p3"), 120))
                && "official emoticon packs=0 ids=[] entries=0".equals(
                EmoticonStore.formatOfficialLog(0, java.util.Collections.<String>emptyList(), 0)),
                "EmoticonStore official pack log formatting");
        try {
            java.io.File tmpBase = java.nio.file.Files.createTempDirectory("emoticon-store-check").toFile();
            try {
                java.io.File activeDir = new java.io.File(tmpBase, "3c229034ebfc");
                java.io.File oldDir = new java.io.File(tmpBase, "old000000001");
                java.io.File staleTmp = new java.io.File(tmpBase, ".tmp-old");
                check(activeDir.mkdirs() && oldDir.mkdirs() && staleTmp.mkdirs(), "create temp emoticon dirs");
                java.nio.file.Files.write(new java.io.File(activeDir, "e0364.webp").toPath(), new byte[]{1, 2, 3});
                java.nio.file.Files.write(new java.io.File(activeDir, "e0999.webp").toPath(), new byte[]{4, 5, 6});
                java.nio.file.Files.write(new java.io.File(oldDir, "e0001.webp").toPath(), new byte[]{7});
                java.util.List<String> expectedFiles = java.util.Arrays.asList("e0364.webp", "e0999.webp");
                check(!EmoticonStore.isVersionDirComplete(activeDir, expectedFiles),
                        "version dir without ready marker is incomplete");
                java.nio.file.Files.write(new java.io.File(activeDir, EmoticonStore.READY_MARKER).toPath(),
                        "3c229034ebfc".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                check(EmoticonStore.isVersionDirComplete(activeDir, expectedFiles),
                        "version dir with ready marker and all files is complete");
                check(!EmoticonStore.isVersionDirComplete(activeDir,
                        java.util.Arrays.asList("e0364.webp", "e0999.webp", "e1000.webp")),
                        "version dir missing an expected file is incomplete");
                java.util.HashMap<String, String> resolved = EmoticonStore.buildResolvedMap(activeDir, parsedIdx.items);
                check(resolved.size() == 3
                        && new java.io.File(activeDir, "e0364.webp").getAbsolutePath().equals(resolved.get("[\u6d77\u738b]")),
                        "EmoticonStore buildResolvedMap resolves absolute file paths");
                int cleaned = EmoticonStore.cleanupOtherVersions(tmpBase, "3c229034ebfc");
                check(cleaned == 2 && activeDir.isDirectory() && !oldDir.exists() && !staleTmp.exists(),
                        "EmoticonStore cleanupOtherVersions removes old and temp dirs only");
            } finally {
                java.io.File[] remain = tmpBase.listFiles();
                if (remain != null) {
                    for (java.io.File f : remain) {
                        java.io.File[] inner = f.listFiles();
                        if (inner != null) {
                            for (java.io.File c : inner) c.delete();
                        }
                        f.delete();
                    }
                }
                tmpBase.delete();
            }
        } catch (java.io.IOException e) {
            throw new AssertionError("EmoticonStore temp dir test failed", e);
        }
        check(SettingsSearch.HIDDEN_RULE_SOURCES == 22
                && SettingsSearch.matches("使用CustomTabs", "  tOmTa  ")
                && SettingsSearch.matches("开启振动", "振动")
                && !SettingsSearch.matches("通知", "   ") && !SettingsSearch.matches("通知", "")
                && !SettingsSearch.matches("通知", null) && !SettingsSearch.matches(null, "通知")
                && !SettingsSearch.matches("通知", "声音"), "Settings title matching");
        for (int sdk : new int[]{21, 25, 26, 28, 29, 37}) {
            check(SettingsSearch.isVisible("l", "notify_oreo", sdk, false) == (sdk >= 26)
                    && SettingsSearch.isVisible("l", "notify_open", sdk, false) == (sdk < 26)
                    && SettingsSearch.isVisible("l", "remind_by_vibration", sdk, false) == (sdk < 26)
                    && SettingsSearch.isVisible("p", "ringtone_notify_oreo", sdk, false) == (sdk >= 26)
                    && SettingsSearch.isVisible("p", "vibration_on", sdk, false) == (sdk < 26)
                    && SettingsSearch.isVisible("o", "webview_night", sdk, false) == (sdk >= 29)
                    && SettingsSearch.isVisible("o", "new_dm_2_mode", sdk, false), "Settings visibility at API " + sdk);
        }
        check(!SettingsSearch.isVisible("g", "Share_Advanced", 26, false)
                && !SettingsSearch.isVisible("g", "@string/as3", 26, false)
                && !SettingsSearch.isVisible("h", "download_update_auto", 26, false)
                && !SettingsSearch.isVisible("h", "check_update", 26, false)
                && !SettingsSearch.isVisible("k", "navigation_position", 26, false)
                && !SettingsSearch.isVisible("k", "navigation_hide_on_scroll", 26, false)
                && !SettingsSearch.isVisible("k", "flat_status_bar", 26, false)
                && !SettingsSearch.isVisible("k", "navigation_theme_color", 26, false)
                && !SettingsSearch.isVisible("k", "hide_hot_tab", 26, false)
                && !SettingsSearch.isVisible("l", "remind_by_lights", 26, false)
                && !SettingsSearch.isVisible("o", "navigation_anim", 26, false)
                && !SettingsSearch.isVisible("q", "show_status_card", 26, false)
                && !SettingsSearch.isVisible("q", "show_status_card_divider", 26, false)
                && !SettingsSearch.isVisible("q", "show_status_space", 26, false)
                && !SettingsSearch.isVisible("m", "recently_visit", 26, true)
                && SettingsSearch.isVisible("m", "recently_visit", 26, false)
                && SettingsSearch.isVisible("k", "hide_hot_search", 26, false)
                && SettingsSearch.isVisible("o", "http_dns", 26, false)
                && SettingsSearch.isVisible("o", "video_dns", 26, false)
                && SettingsSearch.isVisible("o", "status_translation", 26, false)
                && SettingsSearch.isVisible("i", "swipe_back", 26, false), "Settings hidden and kept keys");
        check("通知设置".equals(SettingsSearch.location("通知设置", ""))
                && "通知设置 · 提醒设置".equals(SettingsSearch.location("通知设置", "提醒设置"))
                && "其他".equals(SettingsSearch.location("", "其他")), "Settings search location");

        // R08 4.1.0-rc.1 Group D1: SettingsSheet display modes, fallback kill-switch, and sheet geometry.
        check(SettingsSheet.sheetAllowed()
                && SettingsSheet.SHEET_MIN_SW_DP == 600
                && SettingsSheet.TWO_PANE_MIN_WIDTH_DP == 840
                && SettingsSheet.TOP_GAP_LANDSCAPE_DIVISOR == 6
                && SettingsSheet.TOP_GAP_PORTRAIT_DIVISOR == 10
                && SettingsSheet.TOP_GAP_MIN_EXTRA_DP == 24
                && SettingsSheet.SIDE_MARGIN_DP == 24
                && SettingsSheet.MAX_WIDTH_DP == 1200
                && SettingsSheet.CORNER_RADIUS_DP == 28
                && Math.abs(SettingsSheet.LEFT_PANE_RATIO - 0.38f) < 0.0001f
                && SettingsSheet.LEFT_PANE_MIN_DP == 300
                && SettingsSheet.LEFT_PANE_MAX_DP == 420
                && SettingsSheet.DIM_COLOR == 0x66000000
                && "fold_settings_initial_fragment".equals(SettingsSheet.EXTRA_INITIAL_FRAGMENT)
                && "com.hengye.share.module.setting.SettingActivity".equals(SettingsSheet.SETTING_ACTIVITY_CLASS),
                "SettingsSheet constants and defaults");
        // Mode resolution across outer screens, inner single/two-pane, exact boundaries, and fallback switch.
        check(SettingsSheet.resolveMode(411, 892, 411, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(892, 411, 411, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(475, 751, 475, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(751, 475, 475, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(599, 840, 599, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(840, 599, 599, true) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(600, 900, 600, true) == SettingsSheet.MODE_SHEET_SINGLE_PANE
                && SettingsSheet.resolveMode(704, 933, 704, true) == SettingsSheet.MODE_SHEET_SINGLE_PANE
                && SettingsSheet.resolveMode(839, 933, 839, true) == SettingsSheet.MODE_SHEET_SINGLE_PANE
                && SettingsSheet.resolveMode(840, 600, 600, true) == SettingsSheet.MODE_SHEET_TWO_PANE
                && SettingsSheet.resolveMode(933, 704, 704, true) == SettingsSheet.MODE_SHEET_TWO_PANE
                && SettingsSheet.resolveMode(1200, 900, 900, true) == SettingsSheet.MODE_SHEET_TWO_PANE
                && SettingsSheet.resolveMode(933, 704, 704, false) == SettingsSheet.MODE_FULL_PAGE
                && SettingsSheet.resolveMode(704, 933, 704, false) == SettingsSheet.MODE_FULL_PAGE,
                "SettingsSheet display mode thresholds and fallback switch");
        // Top gap: landscape 1/6, portrait 1/10, both clamped to >= statusBarInset + 24dp.
        check(SettingsSheet.sheetTopGapPx(2448, 1848, 90, 2.625f) == 308
                && SettingsSheet.sheetTopGapPx(1848, 2448, 90, 2.625f) == 244
                && SettingsSheet.sheetTopGapPx(1848, 1200, 180, 2.625f) == 180 + Math.round(24 * 2.625f)
                && SettingsSheet.sheetTopGapPx(1200, 1600, 140, 2f) == 140 + 48
                && SettingsSheet.sheetTopGapPx(1200, 0, 90, 2f) == 0,
                "SettingsSheet top gap calculation and status bar floor");
        // Width and horizontal margins: 24dp each side, capped at 1200dp centered.
        check(SettingsSheet.sheetWidthPx(933 * 2, 2f) == (933 - 48) * 2
                && SettingsSheet.sheetSideMarginPx(933 * 2, 2f) == 24 * 2
                && SettingsSheet.sheetWidthPx(704 * 2, 2f) == (704 - 48) * 2
                && SettingsSheet.sheetSideMarginPx(704 * 2, 2f) == 24 * 2
                && SettingsSheet.sheetWidthPx(1400 * 2, 2f) == 1200 * 2
                && SettingsSheet.sheetSideMarginPx(1400 * 2, 2f) == 100 * 2
                && SettingsSheet.sheetWidthPx(0, 2f) == 0,
                "SettingsSheet width cap and horizontal margins");
        // Left pane width: 38% of sheet width clamped to [300dp, 420dp].
        check(SettingsSheet.leftPaneWidthPx(885 * 2, 2f) == Math.round(885 * 2 * 0.38f)
                && SettingsSheet.leftPaneWidthPx(750 * 2, 2f) == 300 * 2
                && SettingsSheet.leftPaneWidthPx(1200 * 2, 2f) == 420 * 2
                && SettingsSheet.leftPaneWidthPx(200 * 2, 2f) == 200 * 2
                && SettingsSheet.leftPaneWidthPx(0, 2f) == 0,
                "SettingsSheet two-pane left column width ratio and bounds");
        check(!SettingsSheet.shouldDismissDrag(99f, 400, 0f, 2f)
                && !SettingsSheet.shouldDismissDrag(100f, 400, 0f, 2f)
                && SettingsSheet.shouldDismissDrag(101f, 400, -2500f, 2f),
                "SettingsSheet dismisses after dragging more than 25% of card height");
        check(!SettingsSheet.shouldDismissDrag(30f, 400, 2000f, 2f)
                && SettingsSheet.shouldDismissDrag(30f, 400, 2001f, 2f)
                && SettingsSheet.shouldDismissDrag(30f, 400, 1001f, 1f)
                && !SettingsSheet.shouldDismissDrag(30f, 400, -2500f, 2f)
                && !SettingsSheet.shouldDismissDrag(30f, 0, 2500f, 2f),
                "SettingsSheet dismisses only for downward velocity above 1000dp/s or sufficient distance");
        check(SettingsSheet.dragScrimAlpha(-10f, 400) == 1f
                && SettingsSheet.dragScrimAlpha(0f, 400) == 1f
                && SettingsSheet.dragScrimAlpha(100f, 400) == 0.75f
                && SettingsSheet.dragScrimAlpha(200f, 400) == 0.5f
                && SettingsSheet.dragScrimAlpha(400f, 400) == 0f
                && SettingsSheet.dragScrimAlpha(450f, 400) == 0f
                && SettingsSheet.dragScrimAlpha(100f, 0) == 1f,
                "SettingsSheet scrim fades linearly and clamps to the alpha range");
        // R09 4.1.0-rc.2 Group A: FeedColumns first-frame width/relayout guards, SettingsSheet dialog corner radius, and rail bottom action layout.
        check(FeedColumns.MAX_CONSECUTIVE_CANCELS == 2
                && FeedColumns.resolveWidth(800, 900, 1000, 1200) == 800
                && FeedColumns.resolveWidth(0, 900, 1000, 1200) == 900
                && FeedColumns.resolveWidth(0, 0, 1000, 1200) == 1000
                && FeedColumns.resolveWidth(0, 0, 0, 1200) == 1200
                && FeedColumns.resolveWidth(0, 0, 0, -10) == 0,
                "FeedColumns width fallback precedence");
        check(FeedColumns.needsPadding(0, 0, 52, 105)
                && FeedColumns.needsPadding(52, 0, 52, 105)
                && FeedColumns.needsPadding(0, 105, 52, 105)
                && !FeedColumns.needsPadding(52, 105, 52, 105),
                "FeedColumns padding change deduplication");
        check(FeedColumns.shouldCancelDraw(true, 0, FeedColumns.MAX_CONSECUTIVE_CANCELS)
                && FeedColumns.shouldCancelDraw(true, 1, FeedColumns.MAX_CONSECUTIVE_CANCELS)
                && !FeedColumns.shouldCancelDraw(true, 2, FeedColumns.MAX_CONSECUTIVE_CANCELS)
                && !FeedColumns.shouldCancelDraw(false, 0, FeedColumns.MAX_CONSECUTIVE_CANCELS),
                "FeedColumns pre-draw cancel guard prevents infinite relayout loops");
        check(SettingsSheet.dialogCornerPx(true, 21, 2.625f) == Math.round(28 * 2.625f)
                && SettingsSheet.dialogCornerPx(true, 16, 2f) == 56
                && SettingsSheet.dialogCornerPx(false, 21, 2.625f) == 21
                && SettingsSheet.dialogCornerPx((android.content.Context) null, 21) == 21,
                "SettingsSheet dialog corner radius applies 28dp only when sheet is active");
        check(HomeLayout.RAIL_ACTION_WIDTH_DP == 48
                && HomeLayout.RAIL_ACTION_HEIGHT_DP == 42
                && HomeLayout.RAIL_ACTION_ICON_DP == 22
                && HomeLayout.RAIL_ACTION_GAP_DP == 2
                && HomeLayout.RAIL_ACTION_AVATAR_GAP_DP == 10
                && HomeLayout.RAIL_BOTTOM_GROUP_HEIGHT_DP == 152,
                "HomeLayout rail bottom action constants");
        // Fold 8 F4 (933dp), F3 (704dp), and F3 + taskbar (704dp, bottom=48dp): grouped 44dp centers above avatar with 10dp separation.
        for (int[] cfg : new int[][]{{933, 24, 24}, {704, 24, 24}, {704, 24, 48}, {704, 0, 24}}) {
            int railH = cfg[0], topI = cfg[1], botI = cfg[2];
            int itemsB = HomeLayout.railItemsBottom(railH, topI + 8, botI + 8, HomeLayout.RAIL_ITEMS_HEIGHT_DP);
            HomeLayout.RailBottomLayout bl = HomeLayout.railBottomLayout(railH, topI, botI);
            check(!bl.actionsInScroll
                    && bl.gap == HomeLayout.RAIL_ACTION_GAP_DP
                    && bl.avatarGap == HomeLayout.RAIL_ACTION_AVATAR_GAP_DP
                    && bl.avatarTop == HomeLayout.railAvatarTop(railH, topI, botI)
                    && bl.nightTop + HomeLayout.RAIL_ACTION_HEIGHT_DP + bl.avatarGap == bl.avatarTop
                    && bl.settingsTop + HomeLayout.RAIL_ACTION_HEIGHT_DP + bl.gap == bl.nightTop
                    && bl.nightTop - bl.settingsTop == 44
                    && bl.settingsTop >= itemsB + HomeLayout.RAIL_AVATAR_GAP_DP,
                    "rail bottom normal spacing " + railH + "/" + topI + "/" + botI);
        }
        // Tight window (620dp, top=24, bottom=24): shrinks gaps before moving actions into scroll.
        int tightItemsB = HomeLayout.railItemsBottom(620, 24 + 8, 24 + 8, HomeLayout.RAIL_ITEMS_HEIGHT_DP);
        HomeLayout.RailBottomLayout tight = HomeLayout.railBottomLayout(620, 24, 24);
        check(!tight.actionsInScroll
                && (tight.gap < HomeLayout.RAIL_ACTION_GAP_DP || tight.avatarGap < HomeLayout.RAIL_ACTION_AVATAR_GAP_DP)
                && tight.gap >= 0 && tight.avatarGap >= 0
                && tight.settingsTop >= tightItemsB
                && tight.settingsTop + HomeLayout.RAIL_ACTION_HEIGHT_DP + tight.gap == tight.nightTop
                && tight.nightTop + HomeLayout.RAIL_ACTION_HEIGHT_DP + tight.avatarGap == tight.avatarTop,
                "rail bottom shrinks gap without overlap in tight window");
        // Short split/tiny windows (560dp, 480dp, 400dp, 360dp): moves settings & night into railScroll.
        for (int[] cfg : new int[][]{{560, 24, 24}, {480, 24, 24}, {400, 24, 24}, {360, 24, 48}}) {
            HomeLayout.RailBottomLayout shortLayout = HomeLayout.railBottomLayout(cfg[0], cfg[1], cfg[2]);
            check(shortLayout.actionsInScroll
                    && shortLayout.avatarTop == HomeLayout.railAvatarTop(cfg[0], cfg[1], cfg[2]),
                    "rail bottom moves actions into scroll for short window " + cfg[0]);
        }
        // R09 4.1.0-rc.2 Group B: theme migration, custom accent suppression, title-only theme color, and profile exclusion.
        for (String removed : new String[]{"white", "white_blue", "custom"}) {
            check(ManualTheme.isRemovedTheme(removed)
                    && ManualTheme.DEFAULT_THEME.equals(ManualTheme.migrateTheme(removed)),
                    "removed theme migrates to Share blue: " + removed);
        }
        for (String kept : new String[]{null, "elegant_purple", "transparent", "pink", "green", "night", "night_blue", "amoled"}) {
            check(!ManualTheme.isRemovedTheme(kept) && ManualTheme.migrateTheme(kept) == kept,
                    "kept theme stays unchanged by reference: " + kept);
        }
        check(ManualTheme.resolveCustomAccent("night_blue", 0xffff4081) == 0
                && ManualTheme.resolveCustomAccent("pink", 0xff123456) == 0
                && ManualTheme.resolveCustomAccent(null, 0) == 0,
                "custom per-theme accent overrides always resolve to 0");
        // Title-only theme color: active only when switch is ON, ordinary light theme, and light surface.
        check(BarColors.resolveTitleColor(false, true, 0xffffffff, 0xff1b92e2, 0xff202124) == 0xff202124
                && BarColors.resolveTitleColor(true, false, 0xffffffff, 0xff1b92e2, 0xffe5e7e8) == 0xffe5e7e8
                && BarColors.resolveTitleColor(true, true, 0xff1b1b1b, 0xff1b92e2, 0xffe5e7e8) == 0xffe5e7e8
                && BarColors.resolveTitleColor(true, true, 0xffffffff, 0xff1b92e2, 0xff202124) == 0xff1b92e2,
                "BarColors.resolveTitleColor gate for switch/ordinaryLight/surface");
        // Verify contrast adjustment across all 14 light presets on white.
        int[] unchangedPresets = new int[]{
                0xff1b92e2, 0xff638ccc, 0xff607d8b, 0xffbe3144, 0xff2196f3,
                0xff009688, 0xffdb4437, 0xff3f51b5, 0xff673ab7, 0xff9c6d5c, 0xff000000
        };
        for (int c : unchangedPresets) {
            check(BarColors.readableTitle(0xffffffff, c) == c,
                    "sufficient-contrast preset keeps exact color " + Integer.toHexString(c));
        }
        int pinkOut = BarColors.readableTitle(0xffffffff, 0xfffb7299);
        int greenOut = BarColors.readableTitle(0xffffffff, 0xff50bba7);
        int orangeOut = BarColors.readableTitle(0xffffffff, 0xffff9800);
        check(pinkOut == 0xffe96a8e && greenOut == 0xff46a391 && orangeOut == 0xffd68000,
                "light presets darken along hue to >=3.0 contrast on white");
        // Page filter: PersonalHomepageActivity never tinted; TopicHomePageActivity only when collapsed; StatusActivity and ordinary pages tinted.
        check(!BarColors.shouldTintTitleForPage("com.hengye.share.module.profile.PersonalHomepageActivity", false)
                && !BarColors.shouldTintTitleForPage("com.hengye.share.module.profile.PersonalHomepageActivity", true),
                "PersonalHomepageActivity stays original in expanded and collapsed states");
        check(!BarColors.shouldTintTitleForPage("com.hengye.share.module.topic.TopicHomePageActivity", false)
                && BarColors.shouldTintTitleForPage("com.hengye.share.module.topic.TopicHomePageActivity", true),
                "TopicHomePageActivity tints only when collapsed");
        check(BarColors.shouldTintTitleForPage("com.hengye.share.module.status.StatusActivity", false)
                && BarColors.shouldTintTitleForPage("com.hengye.share.module.statusdetail.StatusDetail2Activity", false)
                && BarColors.shouldTintTitleForPage("com.hengye.share.module.theme.ThemeListActivity", false)
                && BarColors.shouldTintTitleForPage("com.hengye.share.module.setting.SettingActivity", false)
                && !BarColors.shouldTintTitleForPage("com.hengye.share.module.util.image.GalleryActivity", false)
                && !BarColors.shouldTintTitleForPage("com.hengye.share.module.sso.WeiboWebAuthorizeActivity", false)
                && !BarColors.shouldTintTitleForPage("com.hengye.share.module.accountmanage.AccountManageActivity", false)
                && !BarColors.shouldTintTitleForPage("com.yalantis.ucrop.UCropActivity", false),
                "BarColors title page filter matches specification");
        // R09 4.1.0-rc.2 Group C: theme switch tint colors and grouped SettingsSearch rows.
        int[] lightSw = BarColors.switchColors(0xfffb7299, false);
        check(lightSw[0] == 0xfffb7299
                && lightSw[1] == BarColors.SWITCH_THUMB_OFF_LIGHT
                && lightSw[2] == 0x4dfb7299
                && lightSw[3] == BarColors.SWITCH_TRACK_OFF_LIGHT,
                "BarColors switch colors in light mode");
        int[] darkSw = BarColors.switchColors(0xff1b92e2, true);
        check(darkSw[0] == 0xff1b92e2
                && darkSw[1] == BarColors.SWITCH_THUMB_OFF_DARK
                && darkSw[2] == 0x4d1b92e2
                && darkSw[3] == BarColors.SWITCH_TRACK_OFF_DARK,
                "BarColors switch colors in dark mode");
        int[] zeroSw = BarColors.switchColors(0, false);
        check(zeroSw[0] == BarColors.DEFAULT_ACCENT && zeroSw[2] == 0x4d1b92e2,
                "BarColors switch colors fallback to DEFAULT_ACCENT");
        java.util.List<String> order = java.util.Arrays.asList(
                "常规", "基本设置", "流量控制", "音效管理", "通知设置", "隐私设置",
                "样式", "阅读习惯", "微博样式", "布局样式", "折叠屏与大屏", "其他", "Share实验室", "关于");
        check(SettingsSearch.groupRows(java.util.Collections.<SettingsSearch.Row>emptyList(), order).isEmpty()
                && SettingsSearch.groupRows(null, order).isEmpty(),
                "SettingsSearch.groupRows empty input yields empty rows");
        java.util.List<SettingsSearch.Row> sampleMatches = java.util.Arrays.asList(
                SettingsSearch.Row.item("关于", "版本号", ""),
                SettingsSearch.Row.item("通知设置", "通知设置", ""),
                SettingsSearch.Row.item("其他", "其他", ""),
                SettingsSearch.Row.item("音效管理", "调整通知的振动和铃声", "铃声设置"),
                SettingsSearch.Row.item("通知设置", "开启应用常驻后台", ""),
                SettingsSearch.Row.item("通知设置", "特别关注微博提醒", "提醒设置"));
        java.util.List<SettingsSearch.Row> grouped = SettingsSearch.groupRows(sampleMatches, order);
        // Expected order: 音效管理 (1 item), 通知设置 (3 items incl. home item), 其他 (home category, 1 item), 关于 (1 item).
        // Empty groups (基本设置, 流量控制, 隐私设置, etc.) and "设置首页" must NOT appear.
        check(grouped.size() == 10
                && grouped.get(0).header && "音效管理".equals(grouped.get(0).title)
                && !grouped.get(1).header && "调整通知的振动和铃声".equals(grouped.get(1).title) && "铃声设置".equals(grouped.get(1).subtitle)
                && grouped.get(2).header && "通知设置".equals(grouped.get(2).title)
                && !grouped.get(3).header && "通知设置".equals(grouped.get(3).title) && "".equals(grouped.get(3).subtitle)
                && !grouped.get(4).header && "开启应用常驻后台".equals(grouped.get(4).title) && "".equals(grouped.get(4).subtitle)
                && !grouped.get(5).header && "特别关注微博提醒".equals(grouped.get(5).title) && "提醒设置".equals(grouped.get(5).subtitle)
                && grouped.get(6).header && "其他".equals(grouped.get(6).title)
                && !grouped.get(7).header && "其他".equals(grouped.get(7).title) && "".equals(grouped.get(7).subtitle)
                && grouped.get(8).header && "关于".equals(grouped.get(8).title)
                && !grouped.get(9).header && "版本号".equals(grouped.get(9).title) && "".equals(grouped.get(9).subtitle),
                "SettingsSearch.groupRows orders by home page, skips empty groups, and merges home items into own groups");
        for (SettingsSearch.Row r : grouped) {
            check(!"设置首页".equals(r.group) && !"设置首页".equals(r.title),
                    "SettingsSearch.groupRows never emits a synthetic home group");
        }
        // R09 4.1.0-rc.2 Group D: shared FeedColumns gutter helper, ProfileLayout (D1), and HotSearchLayout (D2).
        check(FeedColumns.MIN_GUTTER_DP == 24 && FeedColumns.MAX_COLUMN_DP == 640
                && FeedColumns.contentGutter(933, true, 1f) == 146
                && FeedColumns.contentGutter(704, true, 1f) == 32
                && FeedColumns.contentGutter(650, true, 1f) == 24
                && FeedColumns.contentGutter(475, false, 1f) == 0
                && FeedColumns.contentGutter(933 * 2, true, 2f) == 293
                && FeedColumns.contentGutter(475 * 2, false, 2f) == 0,
                "FeedColumns.contentGutter shared 24dp-min / 640dp-cap helper");
        // D1 ProfileLayout: reuses shared FeedColumns gutter, shifts expanded & collapsed avatar X, avoids FeedColumns double-padding, and triggers header height recalc.
        for (int[] sample : new int[][]{{933, 1}, {704, 1}, {650, 1}, {475, 0}}) {
            int w = sample[0];
            boolean wide = sample[1] == 1;
            int expected = FeedColumns.contentGutter(w, wide, 2.625f);
            check(ProfileLayout.contentGutter(w, wide, 2.625f) == expected
                    && HotSearchLayout.contentGutter(w, wide, 2.625f) == expected,
                    "ProfileLayout and HotSearchLayout share exact FeedColumns gutter for w=" + w);
        }
        check(ProfileLayout.avatarTranslationX(16f, 146) == 162f
                && ProfileLayout.avatarTranslationX(-12f, 146) == 134f
                && ProfileLayout.avatarTranslationX(-12f, 0) == -12f
                && ProfileLayout.avatarTranslationX(null, -12f) == -12f,
                "ProfileLayout shifts both expanded and collapsed avatar X by inner-screen gutter");
        check(!ProfileLayout.shouldApplyTabHorizontalPadding(true)
                && ProfileLayout.shouldApplyTabHorizontalPadding(false),
                "ProfileLayout skips horizontal padding on FeedColumns-managed tabs to avoid double-padding");
        check(!ProfileLayout.shouldRecalculateHeaderHeight(0, 146, 40, 60, 0, 0, 30, 30, 0)
                && ProfileLayout.shouldRecalculateHeaderHeight(0, 146, 40, 40, 0, 0, 30, 30, 180)
                && ProfileLayout.shouldRecalculateHeaderHeight(146, 146, 40, 60, 0, 0, 30, 30, 180)
                && ProfileLayout.shouldRecalculateHeaderHeight(146, 146, 60, 60, 0, 36, 30, 30, 180)
                && ProfileLayout.shouldRecalculateHeaderHeight(146, 146, 60, 60, 36, 36, 30, 48, 180)
                && !ProfileLayout.shouldRecalculateHeaderHeight(146, 146, 60, 60, 36, 36, 48, 48, 180),
                "ProfileLayout recalculates header height on gutter, bio, tags, or nickname height change");
        // D2 HotSearchLayout: top bar clearance, spinner offset, bottom nav inset, and glass-effect fallback.
        check(HotSearchLayout.resolveTopBarHeight(280, 260, 208) == 280
                && HotSearchLayout.resolveTopBarHeight(0, 260, 208) == 260
                && HotSearchLayout.resolveTopBarHeight(0, 0, 208) == 208
                && HotSearchLayout.resolveTopBarHeight(0, 0, -10) == 0,
                "HotSearchLayout top bar height fallback precedence");
        check(HotSearchLayout.listTopPadding(0, 260) == 260
                && HotSearchLayout.listTopPadding(16, 260) == 276
                && HotSearchLayout.listTopPadding(16, -5) == 16
                && HotSearchLayout.listBottomPadding(52, 63) == 115
                && HotSearchLayout.listBottomPadding(52, 0) == 52
                && HotSearchLayout.spinnerOffset(260) == 260f
                && HotSearchLayout.spinnerOffset(-10) == 0f,
                "HotSearchLayout list top/bottom insets and pull-to-refresh spinner offset");
        check(HotSearchLayout.useBlur(true, 31, true)
                && HotSearchLayout.useBlur(true, 35, true)
                && !HotSearchLayout.useBlur(false, 35, true)
                && !HotSearchLayout.useBlur(true, 30, true)
                && !HotSearchLayout.useBlur(true, 35, false),
                "HotSearchLayout respects glass_effect switch, API 31 floor, and hardware acceleration");
        // R10 4.1.0-rc.3 Group A: unified class-name helper (A1), feed scroll offset & theme transition guards (A2), home menu ink gate (A3).
        check(AdaptiveWindow.isClassName(String.class, "java.lang.String")
                && AdaptiveWindow.isClassName(String.class, "java.lang.Object")
                && !AdaptiveWindow.isClassName(String.class, "androidx.core.widget.NestedScrollView")
                && !AdaptiveWindow.isClassName(null, "java.lang.Object")
                && !AdaptiveWindow.isClassName(String.class, null)
                && !AdaptiveWindow.isClass(null, "androidx.core.widget.NestedScrollView"),
                "AdaptiveWindow.isClassName/isClass superclass chain checks");
        check(FeedScroll.computeSavedOffset(266, 266) == 0
                && FeedScroll.computeSavedOffset(140, 266) == -126
                && FeedScroll.computeSavedOffset(300, 0) == 300
                && FeedScroll.computeSavedOffset(0, 266) == -266
                && FeedScroll.savedOffset(null) == 0,
                "FeedScroll savedOffset subtracts parent paddingTop");
        check(FeedScroll.shouldReapplyRestore(26, 266, 100L, FeedScroll.RESTORE_SETTLE_WINDOW_MS)
                && !FeedScroll.shouldReapplyRestore(266, 266, 100L, FeedScroll.RESTORE_SETTLE_WINDOW_MS)
                && !FeedScroll.shouldReapplyRestore(26, 266, 601L, FeedScroll.RESTORE_SETTLE_WINDOW_MS)
                && !FeedScroll.shouldReapplyRestore(26, 266, -1L, FeedScroll.RESTORE_SETTLE_WINDOW_MS),
                "FeedScroll delayed restore reapply window");
        check(ThemeTransition.FADE_DURATION_MS >= 150L && ThemeTransition.FADE_DURATION_MS <= 200L
                && ThemeTransition.MAX_OVERLAY_MS > 0L && ThemeTransition.MAX_OVERLAY_MS <= 1000L
                && ThemeTransition.clampFadeDuration(100L) == 150L
                && ThemeTransition.clampFadeDuration(180L) == 180L
                && ThemeTransition.clampFadeDuration(300L) == 200L
                && ThemeTransition.canCapture(37, true, true, true, 1080, 2400, false)
                && !ThemeTransition.canCapture(25, true, true, true, 1080, 2400, false)
                && !ThemeTransition.canCapture(37, false, true, true, 1080, 2400, false)
                && !ThemeTransition.canCapture(37, true, false, true, 1080, 2400, false)
                && !ThemeTransition.canCapture(37, true, true, false, 1080, 2400, false)
                && !ThemeTransition.canCapture(37, true, true, true, 0, 2400, false)
                && !ThemeTransition.canCapture(37, true, true, true, 1080, 2400, true),
                "ThemeTransition capture preconditions and fade/timeout bounds");
        check(BarColors.homeMenuInk() == 0
                && BarColors.resolveHomeMenuInk(false, BarColors.DEFAULT_ACCENT) == 0
                && BarColors.resolveHomeMenuInk(true, 0xffffffff) == 0xffffffff
                && BarColors.resolveHomeMenuInk(true, 0xff202124) == 0xff202124,
                "BarColors.homeMenuInk stays unset before theme push and returns pushed ink afterwards");
        // R10 4.1.0-rc.3 Group B: publish avatar tint guard (B1), EmoticonLayout responsive grid (B2), PublishLayout inner grid (B3).
        check(!BarColors.shouldTintNavIconForPage("com.hengye.share.module.publish.StatusPublishActivity", false)
                && !BarColors.shouldTintNavIconForPage("com.hengye.share.module.publish.StatusPublishActivity", true)
                && !BarColors.shouldTintNavIconForPage("com.hengye.share.module.base.FragmentActivity", true)
                && BarColors.shouldTintNavIconForPage("com.hengye.share.module.setting.SettingActivity", false)
                && BarColors.shouldTintNavIconForPage("com.hengye.share.module.statusdetail.StatusDetail2Activity", false)
                && BarColors.shouldTintNavIconForPage(null, false)
                && !BarColors.isBitmapDrawable(null)
                && !BarColors.shouldTintToolbarIcon(null, null),
                "BarColors skips tinting bitmap avatars and StatusPublishActivity nav placeholder without affecting other pages");
        // B2 EmoticonLayout: responsive columns, >=48dp touch area, 28-32dp icon, 8dp side padding, no right-edge clipping.
        check(EmoticonLayout.SIDE_PADDING_DP == 8
                && EmoticonLayout.MIN_CELL_DP >= 48
                && EmoticonLayout.ICON_SIZE_DP >= 28 && EmoticonLayout.ICON_SIZE_DP <= 32,
                "EmoticonLayout spec constants");
        int[][] emoCases = {
                // {widthDp, expectedCols}
                {360, 6}, {411, 7}, {475, 8}, {640, 11}, {704, 12}, {933, 16}
        };
        for (float d : new float[]{1f, 2.625f, 3f}) {
            for (int[] tc : emoCases) {
                int wPx = Math.round(tc[0] * d);
                EmoticonLayout.Metrics m = EmoticonLayout.compute(wPx, d);
                int minCellPx = Math.round(EmoticonLayout.MIN_CELL_DP * d);
                check(m.columns == tc[1]
                        && m.cellWidthPx >= minCellPx
                        && m.cellHeightPx >= minCellPx
                        && m.columns * m.cellWidthPx + m.sidePadPx * 2 <= wPx
                        && m.iconSizePx == Math.round(EmoticonLayout.ICON_SIZE_DP * d)
                        && m.padHPx > 0 && m.padVPx > 0
                        && m.tabWidthPx >= Math.round(EmoticonLayout.TAB_MIN_WIDTH_DP * d)
                        && m.tabWidthPx <= Math.round(EmoticonLayout.TAB_MAX_WIDTH_DP * d),
                        "EmoticonLayout metrics w=" + tc[0] + " d=" + d);
            }
            EmoticonLayout.Metrics tiny = EmoticonLayout.compute(Math.round(60 * d), d);
            check(tiny.columns == 1 && tiny.cellHeightPx >= Math.round(EmoticonLayout.MIN_CELL_DP * d),
                    "EmoticonLayout tiny width fallback d=" + d);
        }
        // B3 PublishLayout: outer screen keeps 3 cols/square/original delete; inner screen uses 96-120dp rounded tiles + small circle delete.
        check(PublishLayout.OUTER_COLUMNS == 3
                && PublishLayout.INNER_MIN_TILE_DP == 96
                && PublishLayout.INNER_MAX_TILE_DP == 120
                && PublishLayout.INNER_CORNER_DP == 8
                && PublishLayout.INNER_DELETE_BADGE_DP >= 22 && PublishLayout.INNER_DELETE_BADGE_DP <= 24
                && PublishLayout.INNER_DELETE_TOUCH_DP >= 36,
                "PublishLayout spec constants");
        for (float d : new float[]{1f, 2.625f}) {
            // Outer screen (F1 475dp, grid ~465dp) and narrow split (466dp) and 300dp dialog stay outer 3-col square style.
            for (int[] outerCase : new int[][]{{465, 475}, {456, 466}, {280, 704}}) {
                int wPx = Math.round(outerCase[0] * d);
                PublishLayout.GridSpec g = PublishLayout.computeGrid(wPx, outerCase[1], d);
                check(!g.inner
                        && g.columns == 3
                        && g.cornerPx == 0
                        && g.endPaddingPx == 0
                        && g.cellWidthPx == wPx / 3
                        && g.deleteSizePx == g.cellWidthPx / 4,
                        "PublishLayout outer/narrow preserves 3 cols and square delete w=" + outerCase[0] + " sw=" + outerCase[1]);
            }
            // Inner screen (F4 694dp, F3 923dp, plus 590dp/640dp/750dp/1000dp) computes dynamic cols with 96-120dp tiles.
            int[][] innerCases = {
                    // {widthDp, swDp, expectedCols}
                    {590, 600, 5}, {640, 640, 6}, {694, 704, 6}, {750, 704, 6}, {923, 704, 8}, {1000, 704, 8}
            };
            for (int[] ic : innerCases) {
                int wPx = Math.round(ic[0] * d);
                PublishLayout.GridSpec g = PublishLayout.computeGrid(wPx, ic[1], d);
                float tileDp = g.tileSidePx / d;
                check(g.inner
                        && g.columns == ic[2]
                        && tileDp >= 95.5f && tileDp <= 120.5f
                        && g.cornerPx == Math.round(PublishLayout.INNER_CORNER_DP * d)
                        && g.deleteSizePx == Math.round(PublishLayout.INNER_DELETE_TOUCH_DP * d)
                        && g.deleteBadgePx == Math.round(PublishLayout.INNER_DELETE_BADGE_DP * d),
                        "PublishLayout inner grid w=" + ic[0] + " sw=" + ic[1] + " d=" + d + " tileDp=" + tileDp);
            }
        }
        // R10 4.1.0-rc.3 Group C: ProfileTopBar (C1/C2), GlassMenuPopup (C3), ProfileLayout filter spacing (C5).
        // C1: 4 collapse modes (glass ON + cover / no cover, glass OFF + light / dark), last-25% fade-in, white more icon when glass ON.
        check(ProfileTopBar.resolveMode(true, true, false) == ProfileTopBar.MODE_BLURRED_COVER
                && ProfileTopBar.resolveMode(true, true, true) == ProfileTopBar.MODE_BLURRED_COVER
                && ProfileTopBar.resolveMode(true, false, false) == ProfileTopBar.MODE_DARK_FROST
                && ProfileTopBar.resolveMode(true, false, true) == ProfileTopBar.MODE_DARK_FROST
                && ProfileTopBar.resolveMode(false, true, false) == ProfileTopBar.MODE_LEGACY_LIGHT
                && ProfileTopBar.resolveMode(false, false, false) == ProfileTopBar.MODE_LEGACY_LIGHT
                && ProfileTopBar.resolveMode(false, true, true) == ProfileTopBar.MODE_LEGACY_DARK
                && ProfileTopBar.resolveMode(false, false, true) == ProfileTopBar.MODE_LEGACY_DARK,
                "ProfileTopBar 4-case mode resolution");
        check(Math.abs(ProfileTopBar.FADE_START_FRACTION - 0.75f) < 0.0001f
                && ProfileTopBar.frostedAlpha(0f) == 0f
                && ProfileTopBar.frostedAlpha(0.5f) == 0f
                && ProfileTopBar.frostedAlpha(0.75f) == 0f
                && Math.abs(ProfileTopBar.frostedAlpha(0.875f) - 0.5f) < 0.0001f
                && ProfileTopBar.frostedAlpha(1f) == 1f
                && ProfileTopBar.frostedAlpha(1.2f) == 1f,
                "ProfileTopBar frosted top bar fades in smoothly over the last 25%");
        check(ProfileTopBar.resolveMoreIconColor(true, 0f, 0xff202124) == 0xffffffff
                && ProfileTopBar.resolveMoreIconColor(true, 0.5f, 0xff202124) == 0xffffffff
                && ProfileTopBar.resolveMoreIconColor(true, 1f, 0xff202124) == 0xffffffff
                && ProfileTopBar.resolveMoreIconColor(false, 0f, 0xff202124) == 0xffffffff
                && ProfileTopBar.resolveMoreIconColor(false, 1f, 0xff202124) == 0xff202124
                && ProfileTopBar.resolveMoreIconColor(false, 1f, 0xffe5e7e8) == 0xffe5e7e8
                && !ProfileTopBar.isCoverImageDrawable(null),
                "ProfileTopBar keeps more icon white when glass ON and interpolates when glass OFF");
        // C2: circular cover button plates (36-40dp, ~35% black fill, fade out on collapse).
        check(ProfileTopBar.CIRCLE_DIAMETER_DP >= 36 && ProfileTopBar.CIRCLE_DIAMETER_DP <= 40
                && ((ProfileTopBar.CIRCLE_FILL_COLOR >>> 24) & 0xff) >= 0x4d
                && ((ProfileTopBar.CIRCLE_FILL_COLOR >>> 24) & 0xff) <= 0x66
                && ProfileTopBar.circleAlpha(0f) == 1f
                && Math.abs(ProfileTopBar.circleAlpha(0.5f) - 0.5f) < 0.0001f
                && ProfileTopBar.circleAlpha(1f) == 0f
                && ProfileTopBar.circleAlpha(1.5f) == 0f,
                "ProfileTopBar C2 circular button plate spec and fade-out curve");
        // C3: GlassMenuPopup constants, glass/solid light/dark palette, and right-edge 8dp margin math.
        check(GlassMenuPopup.CORNER_RADIUS_DP == 16
                && GlassMenuPopup.EDGE_MARGIN_DP == 8
                && GlassMenuPopup.VERTICAL_PADDING_DP > 0,
                "GlassMenuPopup geometry constants");
        int[] lightGlass = GlassMenuPopup.resolveColors(true, false);
        int[] darkGlass = GlassMenuPopup.resolveColors(true, true);
        int[] lightSolid = GlassMenuPopup.resolveColors(false, false);
        int[] darkSolid = GlassMenuPopup.resolveColors(false, true);
        check(((lightGlass[0] >>> 24) & 0xff) < 0xff && ((lightGlass[1] >>> 24) & 0xff) < 0xff
                && ((darkGlass[0] >>> 24) & 0xff) < 0xff && ((darkGlass[1] >>> 24) & 0xff) < 0xff
                && lightSolid[0] == 0xffffffff && lightSolid[1] == 0xffffffff
                && ((darkSolid[0] >>> 24) & 0xff) == 0xff && darkSolid[0] != 0xffffffff,
                "GlassMenuPopup translucent glass ON vs opaque solid OFF palette");
        check(GlassMenuPopup.shouldRightAlign(980, 100, 0, 1080)
                && !GlassMenuPopup.shouldRightAlign(16, 100, 0, 1080)
                && GlassMenuPopup.rightAlignedHorizontalOffset(1080, 1080, 21) == -21
                && GlassMenuPopup.rightAlignedHorizontalOffset(1070, 1080, 21) == -11
                && GlassMenuPopup.rightAlignedHorizontalOffset(900, 1080, 21) == 0
                && GlassMenuPopup.leftAlignedHorizontalOffset(0, 0, 21) == 21
                && GlassMenuPopup.leftAlignedHorizontalOffset(40, 0, 21) == 0,
                "GlassMenuPopup horizontal alignment keeps >=8dp edge margin without shifting inner gutter anchors");
        // C5: PersonalHomepage Weibo tab list trims @dimen/e9 (10dp) paddingTop only when filter header is present and top == e9.
        check(ProfileLayout.adjustedWeiboListTopPadding(26, 26, true) == 0
                && ProfileLayout.adjustedWeiboListTopPadding(0, 26, true) == 0
                && ProfileLayout.adjustedWeiboListTopPadding(26, 26, false) == 26
                && ProfileLayout.adjustedWeiboListTopPadding(40, 26, true) == 40
                && ProfileLayout.adjustedWeiboListTopPadding(26, 0, true) == 26,
                "ProfileLayout offsets @dimen/e9 top padding only on Weibo tab with filter header and non-AMOLED card padding");
        // R10 4.1.0-rc.3 Group D: outer-screen compact feed (D1), draft icon spec (D2), FollowingLayout column (D3).
        // D1: outer-screen compact vs inner-screen density constants, feedTextWidth, and Sy StaticLayout width guard.
        check(!FeedColumns.isCompactOuter(0)
                && FeedColumns.isCompactOuter(360)
                && FeedColumns.isCompactOuter(475)
                && FeedColumns.isCompactOuter(599)
                && !FeedColumns.isCompactOuter(600)
                && !FeedColumns.isCompactOuter(704)
                && !FeedColumns.isCompactOuter(933),
                "FeedColumns.isCompactOuter matches narrow non-rail windows (<600dp)");
        FeedColumns.RowDensity outerRd = FeedColumns.rowDensity(475);
        FeedColumns.RowDensity innerRd = FeedColumns.rowDensity(704);
        check(outerRd.compactOuter
                && outerRd.cardInsetHDp == 6 && outerRd.cardInsetVDp == 4 && outerRd.bodyInsetDp == 12
                && outerRd.headerTopTrimDp >= 2 && outerRd.headerTopTrimDp <= 4
                && outerRd.bodyTopTrimDp >= 2 && outerRd.bodyTopTrimDp <= 4
                && outerRd.mediaTopTrimDp >= 2 && outerRd.mediaTopTrimDp <= 4
                && outerRd.quoteTopTrimDp >= 2 && outerRd.quoteTopTrimDp <= 4
                && outerRd.quotePadHCapDp <= outerRd.bodyInsetDp
                && outerRd.actionSpaceTrimDp >= 2 && outerRd.actionSpaceTrimDp <= 4
                && outerRd.actionPadVTrimDp >= 2 && outerRd.actionPadVTrimDp <= 4,
                "FeedColumns outer compact RowDensity values");
        check(!innerRd.compactOuter
                && innerRd.cardInsetHDp == 12 && innerRd.cardInsetVDp == 6 && innerRd.bodyInsetDp == 16
                && innerRd.headerTopTrimDp == 0 && innerRd.bodyTopTrimDp == 0
                && innerRd.mediaTopTrimDp == 0 && innerRd.quoteTopTrimDp == 0
                && innerRd.actionSpaceTrimDp == 0 && innerRd.actionPadVTrimDp == 0,
                "FeedColumns inner RowDensity keeps original margins unchanged");
        // Outer card width: 475dp screen - 2*6dp card inset = 463dp contentWidth; text width = 463 - 12 - 52 - 12 = 387dp.
        // Outer AMOLED (no card): 475dp contentWidth; text width = 475 - 12 - 52 - 12 = 399dp.
        // Inner 640dp column: 640 - 16 - 52 - 16 = 556dp.
        check(FeedColumns.feedTextWidth(463, true, 1f) == 387
                && FeedColumns.feedTextWidth(475, true, 1f) == 399
                && FeedColumns.feedTextWidth(640, false, 1f) == 556,
                "FeedColumns.feedTextWidth matches exact body column width for outer card/AMOLED and inner");
        check(FeedColumns.measureSyStaticLayoutWidth(443, 475, 475, 1f, false) == 443
                && FeedColumns.measureSyStaticLayoutWidth(901, 475, 475, 1f, false) == 451
                && FeedColumns.measureSyStaticLayoutWidth(0, 475, 475, 1f, true) == 451
                && FeedColumns.measureSyStaticLayoutWidth(901, 933, 704, 1f, false) == 901,
                "FeedColumns.measureSyStaticLayoutWidth clamps stale widths on outer and preserves inner");
        // D2: Draft action icon geometry (20-22dp icon, >=40dp touch target).
        check(FeedRow.DRAFT_ICON_DP >= 20 && FeedRow.DRAFT_ICON_DP <= 22
                && FeedRow.DRAFT_TOUCH_TARGET_DP >= 40,
                "FeedRow draft icon size and touch target spec");
        // D3: FollowingLayout shares FeedColumns 24dp-min / 640dp-cap gutter and guards double-padding & nested carousels.
        for (int[] sample : new int[][]{{933, 1}, {704, 1}, {650, 1}, {475, 0}}) {
            int w = sample[0];
            boolean wide = sample[1] == 1;
            check(FollowingLayout.contentGutter(w, wide, 2.625f) == FeedColumns.contentGutter(w, wide, 2.625f),
                    "FollowingLayout reuses exact FeedColumns.contentGutter for w=" + w);
        }
        check(FollowingLayout.shouldApplyTabListPadding(false)
                && !FollowingLayout.shouldApplyTabListPadding(true)
                && FollowingLayout.shouldDescendIntoView(false)
                && !FollowingLayout.shouldDescendIntoView(true),
                "FollowingLayout skips FeedColumns-managed lists and stops at first-layer vertical RecyclerView");
        // R10 4.1.0-rc.3 Group E (#67): inner-screen publish toolbar bottom rounded sheets.
        check("fold_publish_sheet".equals(PublishSheet.EXTRA_FROM_PUBLISH)
                && PublishSheet.SHEET_MIN_SW_DP == SettingsSheet.SHEET_MIN_SW_DP
                && PublishSheet.SIDE_MARGIN_DP == SettingsSheet.SIDE_MARGIN_DP
                && PublishSheet.MAX_WIDTH_DP == 640
                && PublishSheet.CORNER_RADIUS_DP == SettingsSheet.CORNER_RADIUS_DP
                && PublishSheet.DIM_COLOR == SettingsSheet.DIM_COLOR
                && Math.abs(PublishSheet.ACTIVITY_HEIGHT_RATIO - 0.75f) < 0.0001f
                && PublishSheet.EMOTICON_HEIGHT_DP >= 360
                && PublishSheet.EMOTICON_HEIGHT_DP <= 400,
                "PublishSheet reuses SettingsSheet visual spec and 640dp/75%/360-400dp sizing");
        check(PublishSheet.shouldUseSheet(600, true)
                && PublishSheet.shouldUseSheet(704, true)
                && PublishSheet.shouldUseSheet(933, true)
                && !PublishSheet.shouldUseSheet(599, true)
                && !PublishSheet.shouldUseSheet(475, true)
                && !PublishSheet.shouldUseSheet(704, false)
                && !PublishSheet.shouldUseSheet(933, false),
                "PublishSheet activates only on inner screen (sw>=600dp) when launched from publish");
        check(PublishSheet.isPickerTargetClass(PublishSheet.AT_USER_ACTIVITY_CLASS)
                && PublishSheet.isPickerTargetClass(PublishSheet.HOT_PAGE_ACTIVITY_CLASS)
                && PublishSheet.isPickerTargetClass(PublishSheet.MATISSE_ACTIVITY_CLASS)
                && !PublishSheet.isPickerTargetClass("com.zhihu.matisse.internal.ui.AlbumPreviewActivity")
                && !PublishSheet.isPickerTargetClass("com.zhihu.matisse.internal.ui.SelectedPreviewActivity")
                && !PublishSheet.isPickerTargetClass("com.yalantis.ucrop.UCropActivity")
                && !PublishSheet.isPickerTargetClass("com.hengye.share.module.publish.StatusPublishActivity")
                && !PublishSheet.isPickerTargetClass(null),
                "PublishSheet targets only MatisseActivity, AtUserActivity, and HotPageActivity");
        check(PublishSheet.sheetWidthPx(Math.round(933 * 2.625f), 2.625f) == Math.round(640 * 2.625f)
                && PublishSheet.sheetWidthPx(Math.round(704 * 2.625f), 2.625f) == Math.round(640 * 2.625f)
                && PublishSheet.sheetWidthPx(660 * 2, 2f) == (660 - 48) * 2
                && PublishSheet.sheetSideMarginPx(660 * 2, 2f) == 24 * 2
                && PublishSheet.sheetSideMarginPx(933 * 2, 2f) == (933 - 640)
                && PublishSheet.sheetWidthPx(0, 2f) == 0,
                "PublishSheet width clamps to min(screenW - 48dp, 640dp) centered");
        // Activity sheet height: 75% by default, expands within top>=statusBar+24dp when IME opens on short screens.
        int actPortrait = PublishSheet.activitySheetHeightPx(933 * 2, 60, 0, 2f);
        check(actPortrait == Math.round(933 * 2 * 0.75f) && 933 * 2 - actPortrait >= 60 + 24 * 2,
                "PublishSheet portrait activity height is 75%");
        int actLandIme = PublishSheet.activitySheetHeightPx(600 * 2, 60, 280 * 2, 2f);
        check(actLandIme > Math.round(600 * 2 * 0.75f) && 600 * 2 - actLandIme >= 60 + 24 * 2,
                "PublishSheet expands safely for IME without pushing top above statusBar+24dp");
        int actShortIme = PublishSheet.activitySheetHeightPx(300 * 2, 60, 250 * 2, 2f);
        check(actShortIme == 300 * 2 - (60 + 24 * 2),
                "PublishSheet clamps top gap strictly to statusBar+24dp on very short windows");
        int emoNormal = PublishSheet.emoticonSheetHeightPx(933 * 2, 60, 48, 2f);
        check(emoNormal == PublishSheet.EMOTICON_HEIGHT_DP * 2 + 48,
                "PublishSheet emoticon height is 380dp + navBar inset on normal inner screen");
        int emoShort = PublishSheet.emoticonSheetHeightPx(300 * 2, 60, 48, 2f);
        check(emoShort == 300 * 2 - (60 + 24 * 2),
                "PublishSheet emoticon height clamps within statusBar+24dp top gap on short screens");
        // R10 4.1.0-rc.3 Group F: pre-delivery fixes (F2 proxy Object methods, F3 childContentWidth, F4 clipToPadding).
        final int[] backCalls = {0};
        Runnable backProxy = (Runnable) java.lang.reflect.Proxy.newProxyInstance(
                Runnable.class.getClassLoader(), new Class<?>[]{Runnable.class}, (p, m, callArgs) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        return PublishSheet.handleProxyObjectMethod(p, m, callArgs);
                    }
                    backCalls[0]++;
                    return null;
                });
        check(backProxy.equals(backProxy)
                && !backProxy.equals(new Object())
                && !backProxy.equals(null)
                && backProxy.hashCode() == System.identityHashCode(backProxy)
                && "PublishSheet$EmoticonBackProxy".equals(backProxy.toString())
                && backCalls[0] == 0,
                "PublishSheet back proxy handles Object methods without invoking back callback");
        // F3: FeedRow.childContentWidth for body text, quoteText, and inline comments (@id/yu 3dp + @style/k7 5dp each).
        // Outer card (463dp contentWidth, 12dp inset, 52dp avatar col): bounds.width = 387dp.
        check(FeedRow.childContentWidth(463, 52, 0, 12, 12) == 387
                && FeedRow.childContentWidth(640, 52, 0, 16, 16) == 556
                && FeedRow.childContentWidth(463, 52, 0, 12, 16) == 383,
                "FeedRow.childContentWidth matches body text content width and handles padding overflow");
        // Quote text inside quote (outer quoteAvail = 387 - 2*10 = 367): 0 padding keeps 367; 4dp pad + 2dp margin -> 355.
        check(FeedRow.childContentWidth(367, 0, 0, 0, 0) == 367
                && FeedRow.childContentWidth(367, 2, 2, 4, 4) == 355,
                "FeedRow.childContentWidth deducts quoteText own padding and margin");
        // Inline comment (@id/yu padding=3dp -> commentAvail = 387 - 6 = 381; child @style/k7 padding=5dp -> 381 - 10 = 371).
        int outerCommentAvail = FeedRow.childContentWidth(463, 64, 12, 3, 3);
        int innerCommentAvail = FeedRow.childContentWidth(640, 68, 16, 3, 3);
        check(outerCommentAvail == 381
                && FeedRow.childContentWidth(outerCommentAvail, 0, 0, 5, 5) == 371
                && FeedRow.childContentWidth(outerCommentAvail, 2, 2, 5, 5) == 367
                && innerCommentAvail == 550
                && FeedRow.childContentWidth(innerCommentAvail, 0, 0, 5, 5) == 540
                && FeedRow.childContentWidth(8, 0, 0, 5, 5) == 1,
                "FeedRow.childContentWidth deducts inline comment child padding/margin and floors at 1px");
        // F4: FollowingLayout.targetClipToPadding only disables clipToPadding when gutter > 0 and restores original on outer.
        check(!FollowingLayout.targetClipToPadding(true, 24)
                && !FollowingLayout.targetClipToPadding(false, 24)
                && FollowingLayout.targetClipToPadding(true, 0)
                && !FollowingLayout.targetClipToPadding(false, 0),
                "FollowingLayout.targetClipToPadding preserves original clipToPadding when gutter is 0");
        System.out.println("Window and split boundaries passed");
    }
}
