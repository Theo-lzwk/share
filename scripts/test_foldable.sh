#!/bin/sh
set -eu
project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$project_dir/decoded/share_full"
test -s classes4.dex
rg -Fq 'android.window.PROPERTY_ACTIVITY_EMBEDDING_SPLITS_ENABLED' AndroidManifest.xml
rg -Fq 'ui.adaptive.HomeLayout' res/layout/b5.xml
for name in b6 b7; do
    rg -Fq 'ui.adaptive.DetailLayout' "res/layout/$name.xml"
done
for id in pv aeq content zq; do
    rg -Fq "android:id=\"@id/$id\"" res/layout/b7.xml
done
rg -Fq 'GalleryLayout' res/layout/f6.xml
resize=$(sed -n '/^\.method public onSizeChanged(IIII)V/,/^\.end method/p' smali/com/davemorrissey/labs/subscaleview/SubsamplingScaleImageView.smali)
for symbol in '->pendingScale:' '->viewToSourceCoord(FF)' '->sPendingCenter:'; do
    printf '%s\n' "$resize" | rg -Fq -- "$symbol"
done
rg -Fq 'Embedding;->install' smali/com/hengye/share/module/base/BaseApplication.smali
rg -Fq 'android:title="折叠屏与大屏"' res/xml/g.xml
fold_page=res/xml/fold_settings.xml
fold_fragment=smali_classes3/com/hengye/share/ui/adaptive/FoldSettingsFragment.smali
rg -Fq 'android:key="fold_split_mode"' "$fold_page"
rg -Fq 'SplitPreference;->select' "$fold_fragment"
rg -Fq 'DetailLayout$CommentTabs;' smali/com/hengye/share/module/statusdetail/StatusDetail2Activity.smali
rg -Fq 'DetailLayout;->openComments' smali/Nh.1.smali
rg -Fq 'AdaptiveWindow.useRail' "$project_dir/adaptive/HomeLayout.java"
for bar in FloatingNavigationBarDelegate FloatingStatusActionBarDelegate; do
    rg -Fq 'AdaptiveWindow;->bottomInset' "smali_classes3/com/hengye/share/ui/widget/third/$bar.smali"
done
home="$project_dir/adaptive/HomeLayout.java"
glass="$project_dir/adaptive/GlassCapsule.java"
for key in nav_style glass_effect; do
    rg -Fq "android:key=\"$key\"" "$fold_page"
    rg -Fq "\"$key\"" "$project_dir/adaptive/SplitPreference.java"
    rg -Fq "\"$key\"" "$home"
done
rg -Fq 'GlassCapsule;->apply' smali_classes3/com/hengye/share/ui/widget/third/FloatingNavigationBarDelegate.smali
rg -Fq 'RenderEffect.createBlurEffect' "$glass"
rg -Fq 'AdaptiveWindow.dp(this,20)' "$project_dir/adaptive/NavigationRow.java"
for icon in home mail local_fire_department search edit menu right_panel_close right_panel_open; do
    for variant in "" "_filled"; do
        icon_file="res/drawable/fold_ic_${icon}${variant}.xml"
        rg -Fq 'android:viewportHeight="960"' "$icon_file"
        rg -Fq 'android:translateY="960"' "$icon_file"
        rg -Fq 'android:pathData="M' "$icon_file"
    done
done
rg -Fq 'fold_ic_right_panel_close' "$project_dir/adaptive/DetailControls.java"
test ! -e res/drawable/fold_panel_close.xml
rg -Fq 'new NavItem[4]' "$home"
if rg -q '菜单|发布' "$home" "$project_dir/adaptive/NavItem.java"; then
    echo 'Rail should contain only the four icon destinations' >&2
    exit 1
fi
rg -Fq 'app:rc="aa2|mx|abt"' res/layout/ah.xml
rg -Fq 'TopBar;->install' smali/com/hengye/share/module/status/StatusActivity.smali
rg -Fq -- '->messageReminder:Z' smali/com/hengye/share/ui/widget/third/CustomBottomBar.smali
media=smali/com/hengye/share/ui/widget/image
viewer=smali/com/davemorrissey/labs/subscaleview/SubsamplingScaleImageView
test -s "$project_dir/adaptive/MediaSizes.java"
rg -Fq 'FeedMedia;->single' "$media/StatusSingleImageView.smali"
rg -Fq 'useFeedMeasure()V' 'smali/Gg$O00000oO.2.smali'
rg -Fq 'FeedMedia;->single' smali/com/hengye/share/sina/view/ResizeImageView.smali
for card in smali/lr.1.smali smali_classes2/pr.2.smali; do
    rg -Fq -- '->feedWidth:I' "$card"
    rg -Fq -- '->isLong(II)Z' "$card"
done
rg -Fq 'FeedMedia;->measureGrid' "$media/GridGalleryView.smali"
for hook in fitScale longImageScale configureGallery 'MediaSizes;->maximum'; do
    rg -Fq "$hook" "$viewer.smali"
done
rg -Fq 'configureGallery' 'smali/gm$O000000o.smali'
rg -Fq 'toggleControls' "$viewer"'$2.smali'
rg -Fq 'FeedMedia;->insetControls' smali/com/hengye/share/module/media/MediaPlayerActivity.smali
rg -Fq 'FeedMedia;->videoSpec' smali/com/hengye/appbase/ui/widget/viewgroup/RatioFrameLayout.smali
rg -Fq '.super LooOoO0o;' smali/ooOoOOO.104.smali
rg -Fq 'AdaptiveWindow$BubbleSize;->bind' smali/ooOoO0o.53.smali
rg -Fq 'parent.addOnLayoutChangeListener(resize)' "$project_dir/adaptive/AdaptiveWindow.java"
login="$project_dir/adaptive/LoginCard.java"
rg -Fq 'LoginCard.install(a, decor)' "$project_dir/adaptive/AdaptiveWindow.java"
rg -Fq 'return 480;' "$login"
rg -Fq 'case SSO + "WeiboWebAuthorizeActivity": return 600;' "$login"
rg -Fq 'SOFT_INPUT_MASK_ADJUST' "$login"
# Hash the reviewed C baseline, including inner classes, independent of checkout line endings.
export LC_ALL=C
baseline=7ad7f4211f9416bf6fd884d07098432fbca88650db3afba4a9015d782af4616b
pages='sso/ThirdPartyLoginActivity sso/WeiboWebAuthorizeActivity sso/WeiboVerifiedCodeActivity sso/WeiboSafetyVerifyActivity sso/WeiboSmsVerifyActivity accountmanage/AccountManageActivity'
for page in $pages; do
    rg -Fq "${page##*/}\"" "$login"
    test -s "smali/com/hengye/share/module/$page.smali"
done
actual=$(for page in $pages; do
    for file in smali/com/hengye/share/module/"$page"*.smali; do
        printf '%s\n' "$file"
        tr -d '\r' < "$file"
    done
done | sha256sum)
test "${actual%% *}" = "$baseline" || { echo 'Login Activity smali differs from the reviewed baseline' >&2; exit 1; }
adaptive="$project_dir/adaptive"
rg -Fq 'int w = size[0], h = size[1], sw = size[2]' "$adaptive/AdaptiveWindow.java"
test "$(rg -c 'smallestScreenWidthDp' "$adaptive/AdaptiveWindow.java")" = 1
rg -Fq 'cfgSw=" + c.smallestScreenWidthDp' "$adaptive/AdaptiveWindow.java"
if rg -q 'smallestScreenWidthDp|screenWidthDp|screenHeightDp' "$adaptive" -g '*.java' -g '!AdaptiveWindow.java'; then exit 1; fi
for src in SplitPreference DetailLayout Embedding; do
    rg -Fq 'AdaptiveWindow.canSplit(' "$adaptive/$src.java"
done
rg -Fq 'SplitPreference.ratio(' "$adaptive/DetailLayout.java"
rg -Fq 'Orientation;->install(Landroid/app/Activity;)V' smali/oOo0OOoO.19.smali
rg -Fq 'postResize(content, resize)' "$adaptive/AdaptiveWindow.java"
rg -Fq 'postResize(root, resize)' "$adaptive/AdaptiveWindow.java"
rg -Fq 'host.post(resize)' "$adaptive/AdaptiveWindow.java"
rg -Fq 'addOnGlobalLayoutListener(card::schedule)' "$login"
rg -Fq 'content.post(resize)' "$login"
# B1: the old helper creates acw, pads the Coordinator and overlays acx. Only home bypasses it.
status_activity=smali/com/hengye/share/module/status/StatusActivity.smali
rg -Fq 'HomeLayout;->edgeToEdge(Landroid/app/Activity;Landroid/view/ViewGroup;)V' "$status_activity"
if rg -Fq 'LoOoo00O0;->O000000o(Landroid/app/Activity;Landroid/view/ViewGroup;II)V' "$status_activity"; then exit 1; fi
rg -Fq 'android:fitsSystemWindows="false"' res/layout/b4.xml
rg -Fq 'app:oi="@null"' res/layout/b4.xml
rg -Fq 'ui.adaptive.HomeFeed' res/layout/b5.xml
rg -Fq 'setClipToPadding(false)' "$adaptive/HomeFeed.java"
clip_line=$(rg -n -F 'clipShape(c,clip,' "$glass" | cut -d: -f1)
blur_line=$(rg -n -F 'if (sampled) backdrop.draw(c)' "$glass" | cut -d: -f1)
test "$clip_line" -lt "$blur_line"
rg -Fq 'c.clipPath(path)' "$glass"
rg -Fq 'GlassCapsule.clipShape' "$adaptive/NavigationRow.java"
rg -Fq 'updateTopBarGlass(status, feed, glass && !degraded, surface, dark, getDrawingTime())' "$home"
rg -Fq 'headerGlass.configureTop(backdrop, blurEnabled, surface)' "$home"
rg -Fq 'background.configure(bar,capsule,glass && !degraded,surface)' "$home"
rg -Fq 'if (lastFrame == frame) return' "$glass"
rg -Fq 'child.setTranslationY(extra)' "$adaptive/HomeFeed.java"
rg -Fq 'railAvatar.setOnClickListener(v -> tabs.openDrawer())' "$home"
rg -Fq 'rail ? home.railAvatar : drawer' "$adaptive/TopBar.java"
rg -Fq 'nav.addView(header,' "$adaptive/DrawerStyle.java"
rg -Fq 'outline.setRoundRect(-radius' "$adaptive/DrawerStyle.java"
if rg -q 'android:scrollbars="(vertical|horizontal)|name="android:scrollbars">(vertical|horizontal)' res; then exit 1; fi
rg -Fq 'addOnGlobalLayoutListener(() -> hideScrollbars(decor))' "$adaptive/AdaptiveWindow.java"
for web in smali/com/hengye/share/ui/widget/ShareWebView.smali smali/OooOoO0.26.smali smali_classes2/Hia.smali; do
    # Every platform constructor must initialize its receiver before the presentation hook.
    awk '/invoke-direct .*Landroid\/webkit\/WebView;-><init>/ {
        calls++
        receiver=$0
        sub(/^.*\{/, "", receiver)
        sub(/,.*/, "", receiver)
        do { if (getline <= 0) exit 1 } while ($0 ~ /^[[:space:]]*$/)
        if (!index($0,"invoke-static {" receiver "}, Lcom/hengye/share/ui/adaptive/AdaptiveWindow;->hideScrollbar(Landroid/view/View;)V")) exit 1
    } END { if (!calls) exit 1 }' "$web"
done
# C: all decoded definitions of the Material scrollable minimum, including qualifiers.
g8=$(rg --no-ignore '<dimen name="g8">' res/values* -g '*.xml')
test -n "$g8"
if printf '%s\n' "$g8" | rg -v 'name="g8">72(\.0)?(dip|dp)</dimen>'; then exit 1; fi
for detail in StatusDetailActivity StatusDetail2Activity; do
    page="smali/com/hengye/share/module/statusdetail/$detail.smali"
    rg -Fq 'DetailLayout;->installMenu' "$page"
    if rg -Fq 'SplitPreference;->addMenu' "$page"; then exit 1; fi
done
for hook in SHOW_AS_ACTION_ALWAYS fold_ic_right_panel_open SplitPreference.cycle setContentDescription; do
    rg -Fq "$hook" "$adaptive/DetailControls.java"
done
if rg -q '(TextView|Button|View) commentCount|setOnClickListener|new (Button|ImageButton)|dp\(24\).*GONE' "$adaptive/DetailLayout.java"; then exit 1; fi
test ! -e "$adaptive/SplitHandle.java"
if rg -q 'SplitHandle|handle\.' "$adaptive/DetailLayout.java"; then exit 1; fi
rg -Fq '"messages".equals(tag)' "$adaptive/Embedding.java"
for hook in getSplitRuleTag getParentWindowMetrics setClearTop; do rg -Fq "$hook" "$adaptive/Embedding.java"; done
if rg -q 'SplitPreference|"off"' "$adaptive/Embedding.java"; then exit 1; fi
rg -Fq 'SettingsPlaceholderActivity" android:exported="false"' AndroidManifest.xml
rg -q 'StatusPublishActivity".*android:theme="@style/FoldPublishTheme"' AndroidManifest.xml
rg -Fq 'name="android:windowIsTranslucent">true' res/values/styles.xml
rg -Fq '0x33000000' smali/com/hengye/share/module/publish/StatusPublishActivity.smali
rg -Fq 'LoOoOo000;->O00000Oo(Landroid/content/Context;)' "$fold_fragment"
rg -Fq 'SettingsSelection;->select(Landroid/app/Activity;Ljava/lang/CharSequence;)V' smali/Xb.1.smali
rg -Fq 'activity.setTranslucent(quick)' "$adaptive/PublishWindow.java"
publish=smali/com/hengye/share/module/publish/StatusPublishActivity.smali
test "$(rg -Fc 'PublishWindow;->configure(Landroid/app/Activity;Z)V' "$publish")" = 2
if rg -Fq 'Ldta;->' "$publish"; then exit 1; fi
# R02 D: frame the actual feed cells and keep the independent SSIV scale path.
rg -Fq 'MediaFrame;->divider' smali/Ag.1.smali
card_branch=$(sed -n '/^    :cond_3$/,/^    :goto_0$/p' smali/Ag.1.smali)
for hook in 'iget-boolean p1, p2, LTg;->O0000O0o:Z' 'if-nez p1, :cond_4' 'LAg;->cardDivider'; do
    printf '%s\n' "$card_branch" | rg -Fq -- "$hook"
done
card_branch=$(sed -n '/^.method public static cardDivider(/,/^.end method/p' smali/Ag.1.smali)
for hook in 'MediaFrame;->plainDivider(Landroid/view/View;)V' 'LoOoOooO;->O00O0Oo:I' \
        'getIntrinsicHeight()I' 'mul-double v1, v1, v5' 'setBackground(Landroid/graphics/drawable/Drawable;)V'; do
    printf '%s\n' "$card_branch" | rg -Fq -- "$hook"
done
rg -Fq 'dividers.remove(line)' "$adaptive/MediaFrame.java"
rg -Fq 'context.getPackageName() + "_preferences"' "$adaptive/GalleryLayout.java"
rg -Fq 'getBoolean("click_photo_back", true)' "$adaptive/GalleryLayout.java"
# Hash the reviewed SSIV sources, including all inner classes, with normalized line endings.
ssiv_hash=$(cat "$viewer"*.smali | tr -d '\r' | sha256sum)
test "${ssiv_hash%% *}" = 30a0462352e9c2229a783ef94efe242d094c2ce4dff6651308504a1d999ea85e
for c in 0xffe6e1e5 0xff2b2930 0x1fffffff 0x1f000000; do rg -Fq "$c" "$adaptive/MediaFrame.java"; done
for v in GridGalleryView StatusSingleImageView FeedRatio FeedCard FeedImage FeedThumbnail; do
    rg -Fq 'MediaFrame;->finish' "$media/$v.smali"
done
rg -Fq 'PhotoZoom;->configure' smali/Em.smali
rg -Fq 'scaleAt(FFF)V' smali/com/hengye/share/ui/widget/third/CustomPhotoView.smali
rg -Fq '(long)ih >= 3L * iw || (double)ih * w >= 2.0 * h * iw' "$adaptive/MediaSizes.java"
rg -Fq 'Math.max(2, 3 * initial)' "$adaptive/MediaSizes.java"
for hook in 'CORNER_BUTTONS = true' 'Gravity.RIGHT' 'glass.capture(pager,button' 'info.height + bottom'; do
    rg -Fq "$hook" "$adaptive/GalleryLayout.java"
done
launch=$(sed -n '/^\.method public startActivityForResult(/,/^\.end method/p' smali/oOo0OOoO.19.smali)
for hook in 'iget-boolean v0, p0, LoOo0OOoO;->O0000ooO:Z' \
        'iput-boolean v0, p0, LoOo0OOoO;->O0000ooO:Z' \
        'Embedding;->allowLaunch(Landroid/app/Activity;Z)Z'; do
    printf '%s\n' "$launch" | rg -Fq -- "$hook"
done
attach=$(sed -n '/^\.method public O000000o(Landroid\/content\/Context;)Landroid\/content\/Context;/,/^\.end method/p' smali/O000oo0.3.smali)
if printf '%s\n' "$attach" | rg -q -- '->(orientation|screenWidthDp|screenHeightDp|smallestScreenWidthDp):'; then exit 1; fi
layout_bits=$(printf '%s\n' "$attach" | tr -d '\r' | sed -n '/^    :cond_e$/,/^    :cond_13$/p' | rg 'and-int')
if printf '%s\n' "$layout_bits" | rg -qv '0x(c0|300)$'; then exit 1; fi
for kept in '->setLocales(' '->fontScale:F' '->densityDpi:I' '->uiMode:I'; do
    printf '%s\n' "$attach" | rg -Fq -- "$kept"
done
language=smali_classes2/oooooOo.3.smali
if rg -Fq -- '->setTo(' "$language"; then exit 1; fi
rg -Fq 'LoOoOO000;->O000000o(Landroid/content/res/Configuration;Ljava/util/Locale;)V' "$language"
rg -Fq 'Configuration c = a.getResources().getConfiguration()' "$adaptive/AdaptiveWindow.java"
for hook in 'syncRootBackground();' 'state.newDrawable(themedRoot.getResources()' \
        'bounds.right != width || bounds.bottom != height' 'homeBackground.setBounds(0, 0, width, height)'; do
    rg -Fq "$hook" "$home"
done
# R03 B: preference defaults, child routing and per-pane theme/dimensions.
rg -q 'key="fast_scroll_indicator"[^>]*defaultValue="false"' res/xml/k.xml
fast=$(sed -n '/^\.method public static O000oOO0()Z/,/^\.end method/p' smali/_b.1.smali)
for part in 'const/4 v0, 0x0' 'const-string v1, "fast_scroll_indicator"' 'invoke-static {v1, v0}, LoOoOO000;->O000000o(Ljava/lang/String;Ljava/lang/Boolean;)'; do
    printf '%s\n' "$fast" | rg -Fq "$part"
done
if rg -q 'CustomPreferenceCategory android:title="折叠屏与大屏"|key="(fold_split_mode|nav_style|glass_effect)"' res/xml/g.xml; then exit 1; fi
sed -n '/android:title="@string\/awq"/,/<\/com.*CustomPreferenceCategory>/p' res/xml/g.xml |
    tail -2 | rg -q 'fold_display_settings.*分栏比例、底栏样式、玻璃效果'
rg -Fq 'const-class v0, Lcom/hengye/share/ui/adaptive/FoldSettingsFragment;' smali/Xb.1.smali
rg -Fq '"fold_settings"' "$fold_fragment"
rg -Fq 'Resources;->getIdentifier' "$fold_fragment"
rg -Fq 'SplitPreference$ChoiceDialog;' "$fold_fragment"
rg -Fq 'limitSettingsWidth(activity, dialog.getWindow())' "$adaptive/ChoicePopup.java"
rg -Fq 'settingsLimit(decor.getWidth(), available, windowPx)' "$adaptive/ChoicePopup.java"
rg -Fq 'window.setLayout(original, window.getAttributes().height)' "$adaptive/ChoicePopup.java"
theme=smali/oOoOooO.86.smali
rg -Fq 'SettingsPlaceholderActivity;->palette(III)V' "$theme"
for hook in 'palette(int theme, int surface, int text)' 'getIdentifier("actionBarSize"' \
        'BarColors.paintPlaceholder(toolbar,surface)' 'BarColors.status(this,surface)' 'content.setFitsSystemWindows(true)'; do
    rg -Fq "$hook" "$adaptive/SettingsPlaceholderActivity.java"
done
rg -Fq 'BarColors;->palette(III)V' "$theme"
for entry in smali/Je.1.smali smali_classes2/sk.2.smali; do
    rg -Fq -- '->applyManualTheme(LO000oO0O;Ljava/lang/String;)V' "$entry"
done
test "$(rg -Fc -- '->applyManualTheme(LO000oO0O;Ljava/lang/String;)V' smali/Kk.smali)" = 3
rg -Fq -- '->manualModeChange(Landroid/content/Context;Z)V' smali/oOoooooo.61.smali
sed -n '/^.method public static manualModeChange/,/^\.end method/p' "$theme" | rg -Fq 'LoOoOO000;->O0000ooO()V'
for hook in 'auto_night_mode_follow_system' 'prefs.edit().putBoolean(FOLLOW_SYSTEM, false)' '已关闭“夜间模式跟随系统”'; do
    rg -Fq "$hook" "$adaptive/ManualTheme.java"
done
test "$(rg -Fc -- '->refreshFollowSwitch()V' smali_classes2/rc.1.smali)" = 2
if rg -q 'SettingsPlaceholderActivity".*android:theme=' AndroidManifest.xml; then exit 1; fi
for hook in 'setBackgroundDrawable(new ColorDrawable(surface))' 'hint.setBackgroundColor(surface)'; do
    rg -Fq "$hook" "$adaptive/SettingsPlaceholderActivity.java"
done
rg -Fq 'android:layout_height="?actionBarSize"' res/layout/rg.xml
rg -Fq '<dimen name="q_">56.0dip</dimen>' res/values/dimens.xml
rg -Fq '<dimen name="q_">64.0dip</dimen>' res/values-sw600dp/dimens.xml
rg -Fq 'if (settingBar) refreshSettingsBar(a)' "$adaptive/AdaptiveWindow.java"
# R03 C: duplicate a_r IDs are legal. All entry points must search by type.
detail_src="$adaptive/DetailLayout.java"
for method in key openComments installMenu; do
    sed -n "/public static .* $method(/,/^    }/p" "$detail_src" | rg -Fq 'findDetail('
done
rg -Fq 'root instanceof DetailLayout' "$detail_src"
rg -Fq 'findDetail(parent.getChildAt(i))' "$detail_src"
if rg -Fq '"a_r"' "$detail_src"; then exit 1; fi

# Only the detail header and its single-page equivalent opt into this style.
test "$(rg --no-ignore -l 'ui.adaptive.DetailTabStrip' res -g '*.xml' | wc -l)" -eq 2
for layout in b7 ba; do
    row=$(rg 'DetailTabStrip.*@id/aeq' "res/layout/$layout.xml")
    for attr in 'a1n="aa8"' 'a1a="start"' 'a1m="0dp"' 'a1r="0dp"' 'a1q="0dp"' 'a1h="false"'; do
        printf '%s\n' "$row" | rg -Fq "$attr"
    done
done
for layout in b5 ac an; do rg -q 'CommonTabLayout.*@id/aeq' "res/layout/$layout.xml"; done
tab_style="$adaptive/DetailTabStyle.java"
for name in se qj rf; do rg -Fq "getIdentifier(\"$name\", \"drawable\"" "$tab_style"; done
for hook in 'cellEdge(width,count,inset,i+1)' 'getIdentifier("eo", "dimen"' 'countMode(available,' 'dp(label, 18)' 'dp(label, 6)' 'label.getCurrentTextColor()'; do
    rg -Fq "$hook" "$tab_style"
done
tab_strip=smali_classes3/com/hengye/share/ui/adaptive/DetailTabStrip.smali
rg -Fq 'DetailTabStyle;->prepare(Landroid/widget/HorizontalScrollView;I)V' "$tab_strip"
rg -Fq 'DetailTabStyle;->indicator(Landroid/view/View;)Landroid/graphics/RectF;' smali/oO0o0O00.2.smali
rg -Fq 'openComments(Landroid/view/View;I)Z' smali/kg.3.smali
rg -Fq '!layout.collapsed && commentCount == 0' "$detail_src"
rg -Fq 'post(applyActionBounds)' "$detail_src"
rg -Fq 'if (actionBoundsMatch(lp)) return;' "$detail_src"
rg -Fq '.method public getTabMaxWidth()I' "$tab_strip"
drawer="$adaptive/DrawerStyle.java"
drawer_bind=$(sed -n '/^    private boolean bind() {/,/^    }/p' "$drawer")
printf '%s\n' "$drawer_bind" | rg -q '^\s*nav\.setOnTouchListener\(\(v, event\) -> true\);'
if rg -q 'nav\.setClickable\(\s*true\s*\)' "$drawer"; then exit 1; fi
rg -Fq 'drawerBackground = new DrawerSurface()' "$drawer"
rg -Fq 'public int getOpacity() { return PixelFormat.TRANSLUCENT; }' "$drawer"
rg -Fq 'nav.setLayerType(View.LAYER_TYPE_HARDWARE, null)' "$drawer"
rg -Fq 'outline.setRoundRect(-radius,0,v.getWidth(),v.getHeight(),radius)' "$drawer"
rg -Fq 'nav.setClipToOutline(true)' "$drawer"
if rg -q 'setCornerRadi(us|i)' "$drawer"; then exit 1; fi
if rg -Fq 'navigation.setBackgroundColor' "$drawer"; then exit 1; fi
test "$(rg -Fc 'LQe;->bindDivider(Ltg;I)V' smali/Qe.1.smali)" = 2
bind=$(sed -n '/^.method private bindDivider(Ltg;I)V/,/^\.end method/p' smali/Qe.1.smali)
for hook in 'L_b;->O00O0oo0()Z' 'LAg;->cardDivider' 'MediaFrame;->divider'; do
    printf '%s\n' "$bind" | rg -Fq -- "$hook"
done
popup=smali/ooo0o0.15.smali
rg -Fq 'GroupMenu;->show(Landroid/widget/PopupWindow;Landroid/view/View;)I' "$popup"
if rg -Fq -- '->setWidth(I)V' "$popup"; then exit 1; fi
for hook in 'AdaptiveWindow.window(anchor)' 'column.getLocationInWindow' 'setOutsideTouchable(true)' \
        'popup.showAsDropDown' 'home.menuBackdrop()' 'canvas.clipPath(path)'; do
    rg -Fq "$hook" "$adaptive/GroupMenu.java"
done
menu="$adaptive/GroupMenu.java"
card_ctor=$(sed -n '/Card(HomeLayout home) {/,/^        }/p' "$menu")
printf '%s\n' "$card_ctor" | rg -Fq 'GlassCapsule.apply(this,dark())'
menu_draw=$(sed -n '/public void draw(Canvas canvas)/,/^        }/p' "$menu")
if printf '%s\n' "$menu_draw" | rg -q 'GlassCapsule.apply|configure(Top|Menu)|setBackground|setClipToOutline|invalidateOutline|setElevation'; then exit 1; fi
rg -Fq 'setDefaultFocusHighlightEnabled(false)' "$menu"
rg -Fq 'fallbackAlpha = enabled ? 217 : 255' "$glass"
rg -Fq 'columns(width / grid.getResources().getDisplayMetrics().density)' "$menu"
test "$(rg -Fc 'invoke-static {v1, v0}, Looo0o0;->updateGridColumns' "$popup")" = 2
sed -n '/^\.method private static updateGridColumns(/,/^\.end method/p' "$popup" | awk '
    /instance-of .*GridLayoutManager;/ {guard=NR}
    /if-eqz v1, :done/ {branch=NR}
    /check-cast .*GridLayoutManager;/ {cast=NR}
    /GroupMenu;->gridColumns\(Landroid\/view\/View;I\)I/ {calc=NR}
    /GridLayoutManager;->O0000o00\(I\)V/ {setter=NR}
    /^    :done/ {skip=NR}
    END {exit !(guard && guard<branch && branch<cast && cast<calc && calc<setter && setter<skip)}'
rg -Fq 'titleLeft(toolbar,tabs) : drawer.getRight()' "$adaptive/TopBar.java"
if rg -Fq '(toolbar.getWidth()-title.getWidth())/2' "$adaptive/TopBar.java"; then exit 1; fi
# D1: the pager inherits the full stream width; horizontal gutters belong to the list.
rg -q 'CommonViewPager.*@id/apl.*android:layout_width="fill_parent"' res/layout/ga.xml
[ ! -e res/layout/ef.xml ]
rg -Fq 'stream.leftMargin = wide ? 0 : safeStart' "$home"
rg -Fq 'stream.rightMargin = safeEnd' "$home"
rg -Fq 'view.setPadding(left,base[1]+extra,right' "$adaptive/HomeFeed.java"
rg -Fq 'list.setClipToPadding(false)' "$adaptive/FeedColumns.java"
rg -Fq 'AVATAR = 40, AVATAR_COLUMN = 52, AVATAR_TARGET = 48' "$adaptive/FeedColumns.java"
rg -Fq 'MORE_ICON = 20, MORE_TARGET = 40' "$adaptive/FeedColumns.java"
rg -Fq 'ui.adaptive.FeedRow' res/layout/kp.xml
row="$adaptive/FeedRow.java"
# Card padding belongs to the background. A rebound outer flat row may clear stale horizontal padding.
if rg -vF 'setPadding(0, getPaddingTop(), 0, getPaddingBottom());' "$row" | \
        rg -q '(^|[^.[:alnum:]_])setPadding(Relative)?\(|this\.setPadding|horizontalPadding\(this|quote\.(getChildAt|setPadding)'; then exit 1; fi
rg -Fq '(child==quote && !compactOuter) || child==text || child instanceof TextView' "$row"
rg -Fq 'needsMargins(lp.getMarginStart(),lp.getMarginEnd(),lp.leftMargin,lp.rightMargin,start,end)' "$row"
rg -Fq 'lp.leftMargin=start' "$row"
rg -Fq 'lp.rightMargin=end' "$row"
rg -Fq 'ui.adaptive.QuoteBlock android:orientation="vertical" android:id="@id/acu"' res/layout/kp.xml
rg -Fq 'MediaFrame.attachQuote(this)' "$adaptive/QuoteBlock.java"
quote_src="$adaptive/QuoteBlock.java"
rg -Fq 'static final int RADIUS_DP = 12;' "$quote_src"
rg -Fq 'static float radius(View view) { return 8 *' "$adaptive/MediaFrame.java"
rg -Fq 'border.setStrokeWidth(Math.max(1,Math.round(density)))' "$quote_src"
rg -Fq 'canvas.drawRoundRect(edge,r-half,r-half,border)' "$quote_src"
rg -Fq 'public static int frameInset(int padding) { return Math.max(0,padding)/2; }' "$quote_src"
rg -Fq 'feedRow() ? 0 : frameInset(getPaddingLeft())' "$quote_src"
rg -Fq 'states.addState(StateSet.WILD_CARD,original)' "$quote_src"
rg -Fq 'return dark ? 0x29ffffff : 0x1f000000;' "$adaptive/MediaFrame.java"
if rg -Fq '0x0d000000' "$adaptive/MediaFrame.java"; then exit 1; fi
if rg -Fq 'MediaFrame.radius(' "$quote_src"; then exit 1; fi
rg -Fq 'boolean installed() { return header!=null; }' "$adaptive/FeedRow.java"
rg -Fq 'base[0]+(posts ? geometry.left : gutter)' "$adaptive/HomeFeed.java"
rg -Fq 'base[2]+(posts ? geometry.right : gutter)' "$adaptive/HomeFeed.java"
rg -Fq 'base[0]+geometry.left, right=base[2]+geometry.right' "$adaptive/FeedColumns.java"
rg -Fq 'more = named("vj")' "$adaptive/FeedRow.java"
rg -Fq 'moveAction(more,top)' "$adaptive/FeedRow.java"
rg -Fq 'header.addView(button,lp)' "$adaptive/FeedRow.java"
rg -Fq 'getIdentifier("abc_ic_menu_overflow_material"' "$adaptive/FeedRow.java"
# R10 D2: the draft factory (ooOooOo0.45) now uses FeedRow.enableDraft; that is asserted in the D2 block below.
for factory in smali/Qe.1.smali smali/lq.1.smali; do
    rg -Fq 'FeedRow;->enable(Landroid/view/View;)V' "$factory"
done
rg -Fq 'if-eq v1, v5, :divider_ready' smali/Qe.1.smali
# SSIV and its inner classes are hashed together above. Pin the reviewed media sizing rules too.
media_hash=$(tr -d '\r' < "$adaptive/MediaSizes.java" | sha256sum)
test "${media_hash%% *}" = 7ac4030af724ca34667c90a7ba72fd0fa27e33852f5df3f56f227e3686fb6023
# E: the clicked grid supplies live source keys and bounded, independent previews.
gallery="$adaptive/GalleryLayout.java"
entry=smali/com/hengye/share/module/util/image/GalleryActivity.smali
for hook in 'while (drawable instanceof LayerDrawable)' 'layers.getDrawable(last)' 'drawable instanceof ColorDrawable' \
        'drawable.getConstantState() == null' 'Thumbnails.ready.put(key,preview)' 'thumbnailKey()' 'else remember(image,key)' \
        'Bitmap bitmap = thumbnail(key)' 'pages.selectImage(index)' 'useBack && (photo || AdaptiveWindow.window(gallery)[2] < 600)'; do
    rg -Fq "$hook" "$gallery"
done
if rg -Fq 'if (strip.getChildCount() == count) return' "$gallery"; then exit 1; fi
for hook in 'boolean loadThumbnail(int index, ImageView target)' 'else loading=pages.loadThumbnail(index,image)' \
        'pages.clearThumbnail(image)' 'scroll.setPadding(dp(16),0,dp(16),0)' 'lp.leftMargin=i==0 ? 0 : dp(4)' \
        'scrollTarget(padding+item.getLeft()' 'scroll.smoothScrollTo(target,0)' 'counter.setShadowLayer(dp(1)' \
        'border.setStroke(dp(2),Color.WHITE)' 'android.text.TextUtils.equals(key,next)'; do
    rg -Fq "$hook" "$gallery"
done
for hook in '.method public loadThumbnail(ILandroid/widget/ImageView;)Z' '.method public clearThumbnail(Landroid/widget/ImageView;)V' \
        'L_b;->O00OOOo()Z' 'LMA;->O000000o(LoOo00;)LMA;' 'GalleryLayout;->pageChanged(Landroid/view/View;I)V'; do
    rg -Fq "$hook" smali/Yl.smali
done
rg -Fq 'GalleryLayout;->remember(Landroid/widget/ImageView;Ljava/lang/String;)V' "$entry"
rg -Fq 'thumbnailKey()Ljava/lang/String;' "$media/StatusImageView.smali"
test "$(rg -Fc '"img_caption"' "$entry")" = 2
rg -Fq 'GalleryLayout;->plainCaption(Ljava/lang/String;)Ljava/lang/String;' smali/Yl.smali
rg -Fq 'iget-object v0, p0, LYl;->galleryCaption:Ljava/lang/String;' smali/Yl.smali
if rg -Fq '.method public caption()' smali/bm.1.smali; then exit 1; fi
# R05 A: scroll windows, separate gallery tint, and panel-local blur.
rg -Fq 'duration - deadline > deadline' "$adaptive/BlurPolicy.java"
rg -Fq 'late > 12 ? previous + 1 : 0' "$adaptive/BlurPolicy.java"
rg -Fq 'now-lastMotion > 600) monitor.discardPartial()' "$home"
rg -Fq 'bad >= BlurPolicy.LIMIT' "$home"
rg -Fq 'galleryButton ? (dark ? 148 : 158) : 135' "$glass"
rg -Fq 'galleryButton = true' "$glass"
rg -Fq 'DetailLayout;->commentTheme(Landroid/view/View;Z)V' smali_classes3/com/hengye/share/ui/widget/third/FloatingStatusActionBarDelegate.smali
rg -Fq 'glass.capture(capable ? reader : comments' "$adaptive/DetailLayout.java"
rg -Fq 'PublishWindow;->panel(Landroid/app/Activity;Landroid/view/View;I)V' "$publish"
rg -Fq 'getBoolean("glass_effect",true)' "$adaptive/PanelBackdrop.java"
rg -Fq 'PixelCopy.request(source, area, image,' "$adaptive/PanelBackdrop.java"
if rg -q 'setBackgroundBlurRadius|FLAG_BLUR_BEHIND' "$adaptive/PublishWindow.java" "$adaptive/PanelBackdrop.java"; then exit 1; fi
# R05 B1: the menu shares a bottom-rounded contour and strokes only the open edge.
rg -Fq 'cardEdge(stroke,.5f,0,w-.5f,h-.5f,radius-.5f)' "$menu"
rg -Fq 'canvas.drawPath(stroke,border)' "$menu"
if rg -Fq 'stroke.close()' "$menu"; then exit 1; fi
rg -Fq 'outline.setConvexPath(menuShape)' "$glass"
rg -Fq 'if (menuShape != null) c.clipPath(menuShape)' "$glass"
rg -Fq 'c.clipRect(0,pad,getWidth(),getHeight())' "$adaptive/CapsuleShadow.java"
rg -Fq 'canvas.clipRect(0,card.getTop()' "$menu"
rg -Fq 'card.setTranslationY(slideOffset(' "$menu"
rg -Fq 'shadow.follow(card,true,card.dark())' "$menu"
rg -Fq 'AccelerateDecelerateInterpolator()' "$menu"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.** { *; }' "$adaptive/r8.pro"
animation=$(sed -n '/^\.method public final O000000o(Z)V/,/^\.end method/p' "$popup")
for needle in 'GroupMenu;->slide(Landroid/view/View;ZJ)V' 'const-wide/16 v2, 0xfa' 'new-instance v0, Looo0O00o;' 'new-instance v0, Looo0oo;'; do
    printf '%s\n' "$animation" | rg -Fq "$needle"
done
test "$(printf '%s\n' "$animation" | rg -Fc -- '->O00000o0:Landroid/view/View;')" = 2
test "$(printf '%s\n' "$animation" | rg -Fc -- '->O000000o(F)LO0oOo00;')" = 2
if printf '%s\n' "$animation" | rg -q 'setTranslationY|O00000o\(F\)'; then exit 1; fi
# R05 C: theme dispatch, scoped toolbar/tab colors and search transition.
barcolors="$adaptive/BarColors.java"
common=smali/com/hengye/appbase/ui/widget/common
search=smali/com/hengye/share/module/search
rg -Fq 'O000O0OO:I' smali/com/hengye/share/ui/widget/third/CustomBottomBar.smali
rg -Fq 'updateTopBarGlass(status, feed, glass && !degraded, surface, dark, getDrawingTime())' "$home"
rg -Fq 'headerGlass.configureTop(backdrop, blurEnabled, surface)' "$home"
rg -Fq 'BarColors.ruleWidth(density)' "$glass"
rg -Fq 'BarColors.ruleColor(dark)' "$glass"
rg -Fq 'page.endsWith(".GalleryActivity")' "$barcolors"
rg -Fq 'page.endsWith(".StatusActivity")' "$barcolors"
rg -Fq 'View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR' "$barcolors"
rg -Fq 'BarColors;->ordinary(Landroid/view/View;)Z' "$common/CommonToolBar.smali"
rg -Fq 'BarColors;->paintBar(Landroid/view/View;)V' "$common/CommonToolBar.smali"
rg -Fq 'BarColors;->secondary()I' "$common/CommonTabLayout.smali"
for page in PersonalHomePageToolbarLayout TopicHomePageToolbarLayout; do
    rg -Fq 'BarColors;->cover(Landroid/view/View;FI)V' "smali/com/hengye/share/ui/widget/toolbar/$page.smali"
done
rg -Fq 'BarColors;->background()Landroid/graphics/drawable/ColorDrawable;' "$search/SearchActivity.smali"
rg -Fq 'SearchLayout;->install(Landroid/app/Activity;)V' "$search/SearchActivity.smali"
rg -Fq 'SearchLayout;->refreshPalette(Landroid/app/Activity;)V' "$search/SearchActivity.smali"
if rg -Fq 'BarColors;->paintBar(Landroid/view/View;)V' "$search/SearchActivity.smali"; then exit 1; fi
rg -Fq 'SearchColors;->header' smali/Sa.1.smali
rg -Fq 'SearchColors;->row' smali/Ta.1.smali
rg -Fq 'const-wide/16 v2, 0x190' "$search/SearchActivity.smali"
rg -Fq 'convertFromTranslucent' "$search/SearchOpaqueRunnable.smali"
rg -A4 'name="search_activity"' res/values/styles.xml | rg -Fq 'android:windowIsTranslucent">true'
# R05 D: detail hairline without drag handle, toolbar foreground tint and retry button palette.
test ! -e "$adaptive/SplitHandle.java"
if rg -Fq 'SplitHandle' "$adaptive" -g '*.java'; then exit 1; fi
rg -Fq 'SPLIT_THRESHOLD_GAP_DP = 12' "$adaptive/AdaptiveWindow.java"
rg -Fq 'SPLIT_LAYOUT_DIVIDER_PX = 0' "$adaptive/AdaptiveWindow.java"
rg -Fq 'normalizeMode(' "$adaptive/SplitPreference.java"
rg -Fq 'MediaFrame.dividerColor()' "$detail_src"
rg -Fq 'dividerX(getWidth(), splitRatio, capable && !collapsed)' "$detail_src"
rg -Fq 'canvas.drawRect(x, getPaddingTop(), x + 1, getHeight(), dividerPaint)' "$detail_src"
rg -Fq 'implements AdaptiveWindow.Listener, BarColors.Target' "$detail_src"
sed -n '/@Override public void refreshBarPalette()/,/^    }/p' "$detail_src" | rg -Fq 'if (commentTabs != null) MediaFrame.palette(commentTabs.surfaceColor());'
rg -Fq 'BarColors.foreground()' "$adaptive/DetailControls.java"
rg -Fq 'implements BarColors.Target' "$adaptive/DetailControls.java"
if rg -Fq 'colorControlNormal' "$adaptive/DetailControls.java"; then exit 1; fi
rg -Fq 'BarColors;->tabPalette(II)V' "$theme"
rg -Fq 'RetryButton;->install(Landroid/widget/Button;)V' smali/com/hengye/appbase/ui/widget/theme/widget/CustomStyleButton.smali
for retry_layout in or p0 p3; do
    rg -q 'CustomStyleButton[^>]*android:id="@id/h0"' "res/layout/$retry_layout.xml"
done
rg -Fq 'BarColors.tabSurface()' "$adaptive/RetryButton.java"
rg -Fq 'BarColors.tabText()' "$adaptive/RetryButton.java"
rg -Fq 'BarColors.watch(this)' "$adaptive/RetryButton.java"
# R05 F / R06 rc.11 Group F: temporary PerfLog removed; cold-start avatar cache-first retained.
status_act=smali/com/hengye/share/module/status/StatusActivity.smali
test ! -e "$adaptive/PerfLog.java"
if rg -Fq 'PerfLog' "$adaptive" -g '*.java'; then exit 1; fi
if rg -Fq 'PerfLog' smali smali_classes2 smali_classes3; then exit 1; fi
if rg -Fq '"perf ' "$adaptive" -g '*.java'; then exit 1; fi
if rg -Fq '"perf ' smali smali_classes2 smali_classes3; then exit 1; fi
sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$status_act" | sed -n '/^    :cond_14$/,/^    :cond_15$/p' | rg -Fq 'loadCachedProfileBeforeFetch()V'
sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$status_act" | sed -n '/^    :cond_14$/,/^    :cond_15$/p' | rg -Fq 'Lld;->O00000o0()V'
sed -n '/^\.method private loadCachedProfileBeforeFetch()V/,/^\.end method/p' "$status_act" | rg -Fq 'LGz;->O00000oo()Loo00o0o;'
sed -n '/^\.method private loadCachedProfileBeforeFetch()V/,/^\.end method/p' "$status_act" | rg -Fq 'Loo00o0o;->O0000OOo()Ljava/lang/String;'
sed -n '/^\.method private loadCachedProfileBeforeFetch()V/,/^\.end method/p' "$status_act" | rg -Fq 'StatusActivity;->O000000o(Loo00o0o;)V'
if sed -n '/^\.method private loadCachedProfileBeforeFetch()V/,/^\.end method/p' "$status_act" | rg -q 'UserDao|O0000OoO|O00000o0\(Loo0O00o'; then exit 1; fi
# R05 E: hide two root settings entries safely, suppress startup popups/drawer promo, and place Rail avatar at bottom.
for setting_key in 'android:key="Share_Advanced"' 'android:key="@string/as3"' 'android:key="other_category"' 'android:key="Share_Lab"' 'android:key="@string/art"'; do
    rg -Fq "$setting_key" res/xml/g.xml
done
xb_prefs=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali/Xb.1.smali)
printf '%s\n' "$xb_prefs" | rg -Fq '"Share_Advanced"'
printf '%s\n' "$xb_prefs" | rg -Fq '0x7f12080f'
test "$(printf '%s\n' "$xb_prefs" | rg -Fc 'Landroidx/preference/Preference;->O00000oo(Z)V')" = 2
baseline_tree=bf1a60cfb187191bffcd97b52674689a56073dd0
for protected in 'smali/Hl.smali' 'smali/Hl$O000000o.smali' 'smali/iz.1.smali' 'smali/com/hengye/share/util/WSUtils.smali' 'smali/Lf.1.smali' 'smali_classes2/zA.smali'; do
    expected_sha=$(git -C "$project_dir" show "$baseline_tree:decoded/share_full/$protected" | tr -d '\r' | sha256sum)
    actual_sha=$(tr -d '\r' < "$protected" | sha256sum)
    test "${actual_sha%% *}" = "${expected_sha%% *}" || { echo "Protected file modified: $protected" >&2; exit 1; }
done
git -C "$project_dir" diff --quiet "$baseline_tree" -- \
    'decoded/share_full/smali/Hl.smali' \
    'decoded/share_full/smali/Hl$O000000o.smali' \
    'decoded/share_full/smali/iz.1.smali' \
    'decoded/share_full/smali/com/hengye/share/util/WSUtils.smali' \
    'decoded/share_full/smali/Lf.1.smali' \
    'decoded/share_full/smali_classes2/zA.smali'
oo_accept=$(sed -n '/^\.method public accept(Ljava\/lang\/Object;)V/,/^\.end method/p' smali/oo0OO0OO.17.smali)
printf '%s\n' "$oo_accept" | rg -Fq 'LoOoooOOo;->O000000o()V'
printf '%s\n' "$oo_accept" | rg -Fq 'Lul;->O00000Oo()V'
if printf '%s\n' "$oo_accept" | rg -q 'Lxl;|O00000o0\(\)'; then exit 1; fi
ul_guide=$(sed -n '/^\.method public final O00000Oo()V/,/^\.end method/p' smali_classes2/ul.2.smali)
for kept_pref in '"showUserGuide1.0"' '"versionCode"' '0x39d' 'LGz;->O00000Oo(Ljava/lang/String;Z)V' 'LGz;->O00000o0(Ljava/lang/String;I)V'; do
    printf '%s\n' "$ul_guide" | rg -Fq "$kept_pref"
done
if printf '%s\n' "$ul_guide" | rg -q 'postDelayed|Lsl;|Ltl;|LoOoOo000;'; then exit 1; fi
home_create=$(sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$status_act")
printf '%s\n' "$home_create" | rg -Fq 'removeDrawerPromo()V'
if printf '%s\n' "$home_create" | rg -q 'new-instance .*, LKe;|new-instance .*, LLe;'; then exit 1; fi
[ "$(printf '%s\n' "$home_create" | rg -c 'L_b;->O000o00\(\)Z')" = 1 ]
promo_rm=$(sed -n '/^\.method private removeDrawerPromo()V/,/^\.end method/p' "$status_act")
for promo_hook in '0x7f0a03a9' 'removeView(Landroid/view/View;)V' 'setPadding(IIII)V'; do
    printf '%s\n' "$promo_rm" | rg -Fq "$promo_hook"
done
if printf '%s\n' "$promo_rm" | rg -Fq 'L_b;->O000o00()Z'; then exit 1; fi
rg -Fq 'public static int railAvatarTop(' "$home"
rg -Fq 'public static int railItemsBottom(' "$home"
rg -Fq 'avatar.topMargin = wide ? railAvatarTop(' "$home"
test -s assets/foldable_version.txt
rg -q '^([0-9]+\.[0-9]+\.[0-9]+|3\.9\.6-foldable\.[0-9]+)(-rc\.[0-9]+)?$' assets/foldable_version.txt
rg -Fq 'foldable_version.txt' "$project_dir/scripts/build_signed.sh"
for kept_about in 'android:key="download_update_auto"' 'android:key="check_update"' 'android:key="version_code"'; do
    rg -Fq "$kept_about" res/xml/h.xml
done
if rg -q 'android:key="(rate|history_version|user_guide|donate_to_developer|user_and_privacy)"' res/xml/h.xml; then exit 1; fi
mb_create=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali/Mb.1.smali)
printf '%s\n' "$mb_create" | rg -Fq 'FoldVersion;->label(Landroid/content/Context;)Ljava/lang/String;'
printf '%s\n' "$mb_create" | rg -Fq '"download_update_auto"'
printf '%s\n' "$mb_create" | rg -Fq 'Landroidx/preference/Preference;->O00000oo(Z)V'
if printf '%s\n' "$mb_create" | rg -Fq 'Android 3.9.6'; then exit 1; fi
mb_click=$(sed -n '/^\.method public O00000o0(Landroidx\/preference\/Preference;)Z/,/^\.end method/p' smali/Mb.1.smali)
mb_check_update=$(printf '%s\n' "$mb_click" | sed -n '/0x7f120854/,/^    :cond_1/p')
printf '%s\n' "$mb_check_update" | rg -Fq 'FoldVersion;->openReleases(Landroid/content/Context;)V'
if printf '%s\n' "$mb_check_update" | rg -Fq 'Lhz;->O0000OOo()V'; then exit 1; fi
if rg -q '普通用户可以免费查看3次|\\u666e\\u901a\\u7528\\u6237\\u53ef\\u4ee5\\u514d\\u8d39\\u67e5\\u770b3\\u6b21' smali smali_classes2 smali_classes3 res; then exit 1; fi
hist_load=$(sed -n '/^\.method public O00Oo0o0()V/,/^\.end method/p' smali/O00O0000.smali)
printf '%s\n' "$hist_load" | rg -Fq '"showHistoryTip"'
printf '%s\n' "$hist_load" | rg -Fq 'LO00O0000;->O00o0O0o()V'
if printf '%s\n' "$hist_load" | rg -Fq 'LO00O0000;->O00000oO(Ljava/lang/String;)V'; then exit 1; fi
rg -Fq '"status_history"' smali/O00O0000.smali
if rg -q '一起发财|\\u4e00\\u8d77\\u53d1\\u8d22|528583626' smali smali_classes2 smali_classes3 res; then exit 1; fi
test ! -e smali_classes2/rj.2.smali
test ! -e smali_classes2/qj.2.smali
for card_key in 'android:key="show_status_card"' 'android:key="show_status_card_divider"'; do
    rg -Fq "$card_key" res/xml/q.xml
done
zc_prefs=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali_classes2/zc.smali)
printf '%s\n' "$zc_prefs" | rg -Fq '"show_status_card"'
printf '%s\n' "$zc_prefs" | rg -Fq '"show_status_card_divider"'
printf '%s\n' "$zc_prefs" | rg -Fq '"show_status_space"'
[ "$(printf '%s\n' "$zc_prefs" | rg -Fc 'Landroidx/preference/Preference;->O00000oo(Z)V')" = 3 ]
b_card=$(sed -n '/^\.method public static O00O0oOO()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_card" | rg -Fq '0x7f130180'
printf '%s\n' "$b_card" | rg -Fq 'if-eq '
if printf '%s\n' "$b_card" | rg -Fq 'show_status_card'; then exit 1; fi
if printf '%s\n' "$b_card" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
b_card_div=$(sed -n '/^\.method public static O00O0oo0()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_card_div" | rg -Fq 'const/4 v0, 0x0'
if printf '%s\n' "$b_card_div" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
rg -Fq 'invoke-static {}, L_b;->O00O0oo0()Z' smali/Qe.1.smali
test ! -d smali/com/hpplay
test ! -e smali_classes2/vo.2.smali
test ! -e lib/arm64-v8a/libed25519.so
if rg -q 'Lcom/hpplay/|com\.hpplay\.|CHANGE_WIFI_MULTICAST_STATE|@id/hm|0x7f0a0134' AndroidManifest.xml smali smali_classes2 smali_classes3 res/layout "$project_dir/adaptive"; then exit 1; fi
cast_entry=$(sed -n '/^\.method public O000OO00()V/,/^\.end method/p' smali/com/hengye/share/module/video/view/ShareMediaPlayerView.smali)
if printf '%s\n' "$cast_entry" | rg -q 'Lvo;|Lbo;'; then exit 1; fi
# R06 A: avatar TransitionDrawable unwrap, cold-start cache-then-refresh, comment image clamp, detail reader padding/clip.
rg -Fq 'LayerDrawable' "$adaptive/TopBar.java"
rg -Fq 'AVATAR_PLACEHOLDERS = {"if", "ig", "ih"}' "$adaptive/TopBar.java"
rg -Fq 'src instanceof ColorDrawable' "$adaptive/TopBar.java"
rg -Fq 'unwrapAvatar(avatar.getDrawable())' "$adaptive/TopBar.java"
rg -Fq 'isPlaceholder(src, placeholders)' "$adaptive/TopBar.java"
rg -Fq 'top == null || top == drawable' "$adaptive/TopBar.java"
rg -Fq '.field private pendingAutoRefresh:Z' smali/Te.1.smali
rg -Fq 'LTe;->O000oOoO:Z' smali/Te.1.smali
rg -Fq 'Lrf;->O00000o()Z' smali/Te.1.smali
rg -Fq 'LTe;->scheduleAutoRefresh()V' smali/Te.1.smali
rg -Fq 'Landroid/view/View;->post(Ljava/lang/Runnable;)Z' smali/Te.1.smali
test "$(rg -c 'iput-boolean .*, p0, LTe;->pendingAutoRefresh:Z' smali/Te.1.smali)" = 3
test -s 'smali/Te$AutoRefresh.smali'
rg -Fq 'LoOo0oOOO;->O0000oo(Z)V' 'smali/Te$AutoRefresh.smali'
rg -Fq 'isAttachedToWindow()Z' 'smali/Te$AutoRefresh.smali'
sed -n '/^\.method public O00000Oo(Loo00OOo;)V/,/^\.end method/p' 'smali/hh$O00000o.smali' | awk '
    /LSy;->O00000oO\(\)I/ {sy=NR}
    /FeedMedia;->clampCommentImageWidth\(Landroid\/view\/View;I\)I/ {clamp=NR}
    /LLf;->O000000o\(Loo000o00;Landroid\/widget\/ImageView;I\)V/ {lf=NR}
    END {exit !(sy && clamp && lf && sy < clamp && clamp < lf)}'
rg -Fq 'FeedMedia;->constrainSingle(Landroid/widget/ImageView;III)[I' "$media/StatusSingleImageView.smali"
for hook in 'public static int[] fitWithin(' 'public static int clampCommentImageWidth(' 'public static int[] constrainSingle('; do
    rg -Fq "$hook" "$adaptive/FeedMedia.java"
done
rg -Fq 'reader.setClipToPadding(false);' "$detail_src"
rg -Fq 'reader.setFillViewport(true);' "$detail_src"
rg -Fq 'reader.setPadding(0,0,0,0);' "$detail_src"
rg -Fq 'article.setPadding(side,0,side,dp(80));' "$detail_src"
# R06 rc.11 Group A: redesigned full-screen player chrome, hidden-by-default, completion stays on last frame.
player_act=smali/com/hengye/share/module/media/MediaPlayerActivity.smali
player_view=smali/com/hengye/share/module/video/view/ShareMediaPlayerView.smali
player_chrome="$adaptive/PlayerChrome.java"
test -s "$player_chrome"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.** { *; }' "$adaptive/r8.pro"
for hook in 'public static void applySurface(View view)' 'AUTO_HIDE_MS = 3000L' 'FADE_MS = 150L' \
        'public void setHoldVisible(boolean hold)' 'public void setMoreClickListener(' \
        'public void onSingleTap()' 'public boolean handleBackPressed()' \
        'public boolean consumeBackKey(KeyEvent event)'; do
    rg -Fq -- "$hook" "$player_chrome"
done
rg -Fq '"com.hengye.share.module.media.MediaPlayerActivity"' "$adaptive/Orientation.java"
rg -q 'android:id="@id/zy"[^>]*android:visibility="gone"|android:visibility="gone"[^>]*android:id="@id/zy"' res/layout/aj.xml
rg -Fq '.implements Lcom/hengye/share/ui/adaptive/PlayerChrome$Host;' "$player_act"
rg -Fq 'PlayerChrome;->install(Landroid/app/Activity;Landroid/view/ViewGroup;Landroid/view/View;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Lcom/hengye/share/ui/adaptive/PlayerChrome$Host;)Lcom/hengye/share/ui/adaptive/PlayerChrome;' "$player_act"
for call in 'PlayerChrome;->onPlaybackStateChanged(I)V' 'PlayerChrome;->refreshLike()V' \
        'PlayerChrome;->onWindowFocusChanged(Z)V' \
        'PlayerChrome;->onDestroy()V' 'LPd;->O000000o(ZLjava/lang/String;Z)LNla;' 'onStatusLikeEvent(Loo00ooO;)V'; do
    rg -Fq -- "$call" "$player_act"
done
if rg -Fq '.method public onBackPressed()V' "$player_act"; then exit 1; fi
mp_create=$(sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_create" | rg -Fq 'installPlayerChrome()V'
if printf '%s\n' "$mp_create" | rg -q 'O000Oo00|O000OOo\(\)V'; then exit 1; fi
mp_orient=$(sed -n '/^\.method public final O000oo0O()V/,/^\.end method/p' "$player_act")
if printf '%s\n' "$mp_orient" | rg -Fq 'O000Oo00'; then exit 1; fi
mp_keys=$(sed -n '/^\.method public dispatchKeyEvent(Landroid\/view\/KeyEvent;)Z/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_keys" | rg -Fq 'PlayerChrome;->consumeBackKey(Landroid/view/KeyEvent;)Z'
if printf '%s\n' "$mp_keys" | rg -Fq 'LoOooo0O;->O0000o00()V'; then exit 1; fi
mp_complete=$(sed -n '/^\.method public O0000oOo()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_complete" | rg -Fq 'setReplayState(Z)V'
printf '%s\n' "$mp_complete" | rg -Fq 'onPlaybackStateChanged(I)V'
if printf '%s\n' "$mp_complete" | rg -q 'O0000OOo\(Z\)V|O00000o0\(I\)V'; then exit 1; fi
mp_tap=$(sed -n '/^\.method public O0000oo()V/,/^\.end method/p' "$player_view")
printf '%s\n' "$mp_tap" | rg -Fq 'PlayerChrome;->onSingleTap()V'
printf '%s\n' "$mp_tap" | rg -Fq 'LoOooo0O;->O0000o0()V'
rg -Fq '.field public externalChrome:Z' smali/oOooo00O.15.smali
rg -Fq 'MediaPlayerActivity;->onPlaybackStateChanged(I)V' smali/oooO0O.28.smali
if rg -Fq 'PlayerChrome' smali/com/hengye/share/ui/widget/media/MediaPlayerTouchController.smali smali/com/hengye/share/module/media/MediaPlayerService.smali; then exit 1; fi
# R06 rc.11 Group B: live frosted video glass, TextureView render switch, and fold settings toggle.
video_glass="$adaptive/VideoGlass.java"
player_service=smali/com/hengye/share/module/media/MediaPlayerService.smali
test -s "$video_glass"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.** { *; }' "$adaptive/r8.pro"
for vg_const in 'CAPTURE_FPS = 15;' 'DOWNSAMPLE_DIVISOR = 8;' 'PREF_PLAYER_GLASS = "player_glass_effect";' \
        'PLAYER_RENDER_MODE = RENDER_MODE_TEXTURE;' 'glass stop frames=' 'android.util.Log'; do
    rg -Fq -- "$vg_const" "$video_glass"
done
if rg -Fq 'PerfLog' "$video_glass"; then exit 1; fi
rg -Fq 'VideoGlass.applySurface(view);' "$player_chrome"
rg -Fq 'android:key="player_glass_effect"' res/xml/fold_settings.xml
rg -Fq '播放器磨砂效果' res/xml/fold_settings.xml
rg -Fq 'VideoGlass.PREF_PLAYER_GLASS' "$adaptive/SplitPreference.java"
for vg_call in 'VideoGlass;->playerRenderMode()I' \
        'VideoGlass;->attach(Landroid/app/Activity;Landroid/view/ViewGroup;Lcom/hengye/share/ui/adaptive/PlayerChrome;)Lcom/hengye/share/ui/adaptive/VideoGlass;' \
        'VideoGlass;->onChromeVisibilityChanged(ZZ)V' 'VideoGlass;->onPlaybackStateChanged(I)V' \
        'VideoGlass;->onResume()V' 'VideoGlass;->onPause()V' 'VideoGlass;->onStop()V' 'VideoGlass;->onDestroy()V'; do
    rg -Fq -- "$vg_call" "$player_act"
done
rg -Fq 'LoOooo0O;->O0000oO:I' "$player_act"
rg -Fq 'VideoGlass;->playerRenderMode()I' "$player_service"
rg -Fq 'LoOooo0O;->O0000oO:I' "$player_service"
# R06 rc.11 Group C: frosted bottom-sheet more menu, Android 12+ cross-window blur, @id/g0 opens menu.
more_sheet="$adaptive/PlayerMoreSheet.java"
test -s "$more_sheet"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.** { *; }' "$adaptive/r8.pro"
for ms_api in 'setBackgroundBlurRadius(' 'isCrossWindowBlurEnabled()' \
        'addCrossWindowBlurEnabledListener(' 'removeCrossWindowBlurEnabledListener(' \
        'setHoldVisible(true)' 'setHoldVisible(false)'; do
    rg -Fq -- "$ms_api" "$more_sheet"
done
if rg -q '自动前进|添加到离线|不感兴趣|举报' "$more_sheet"; then exit 1; fi
rg -Fq '.implements Lcom/hengye/share/ui/adaptive/PlayerMoreSheet$Host;' "$player_act"
for ms_call in \
        'PlayerMoreSheet;->show(Landroid/app/Activity;Lcom/hengye/share/ui/adaptive/PlayerChrome;Lcom/hengye/share/ui/adaptive/PlayerMoreSheet$Host;)Lcom/hengye/share/ui/adaptive/PlayerMoreSheet;' \
        'PlayerMoreSheet;->isShowing()Z' \
        'PlayerMoreSheet;->dismiss()V' \
        'ShareMediaPlayerView;->O00000o(Lcom/hengye/share/module/video/view/ShareMediaPlayerView;)V' \
        'ShareMediaPlayerView;->O000O0oO()V' \
        'ShareMediaPlayerView;->O000O0oo()V' \
        'Lhz;->O00000o0(Ljava/lang/String;)V'; do
    rg -Fq -- "$ms_call" "$player_act"
done
mp_click=$(sed -n '/^\.method public onClick(Landroid\/view\/View;)V/,/^\.end method/p' "$player_act")
mp_g0=$(printf '%s\n' "$mp_click" | sed -n '/0x7f0a00f8/,/^ *:cond_0$/p')
printf '%s\n' "$mp_g0" | rg -Fq 'openMoreSheet()V'
if printf '%s\n' "$mp_g0" | rg -Fq 'StatusDetailActivity'; then exit 1; fi
mp_on_more=$(sed -n '/^\.method public onMore()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_on_more" | rg -Fq 'openMoreSheet()V'
mp_open_detail=$(sed -n '/^\.method public openStatusDetail()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_open_detail" | rg -Fq 'StatusDetailActivity;->O000000o(Landroid/content/Context;Ljava/lang/String;)V'
rg -Fq 'ShareMediaPlayerView;->playerChrome:Lcom/hengye/share/ui/adaptive/PlayerChrome;' smali/_n.smali
rg -Fq 'PlayerChrome;->hide()V' smali/_n.smali
rg -Fq 'PlayerChrome;->show()V' smali/_n.smali
if rg -Fq 'PlayerMoreSheet' smali/com/hengye/share/ui/widget/media/MediaPlayerTouchController.smali "$player_service" "$adaptive/Embedding.java"; then exit 1; fi
# R06 rc.11 Group D: redesigned floating mini player and #28 orientation/routing fixes.
mini_player="$adaptive/MiniPlayer.java"
test -s "$mini_player"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.** { *; }' "$adaptive/r8.pro"
for mp_tok in 'DEFAULT_WIDTH_RATIO = 0.70f;' 'MIN_WIDTH_RATIO = 0.30f;' 'MAX_HORIZONTAL_MARGIN_DP = 16;' \
        'PREF_X = "mini_player_x";' 'PREF_Y = "mini_player_y";' 'PREF_WIDTH = "mini_player_width";' \
        'SCREEN_ORIENTATION_UNSPECIFIED' 'PixelFormat.TRANSLUCENT' 'setClipToOutline(true)' \
        'public static boolean isSameVideo(' 'public static int[] clampSize(' 'public static int[] clampPosition(' \
        'public void onConfigurationChanged('; do
    rg -Fq -- "$mp_tok" "$mini_player"
done
rg -Fq '.implements Lcom/hengye/share/ui/adaptive/MiniPlayer$Host;' "$player_service"
for svc_call in \
        'MiniPlayer;->attach(Landroid/content/Context;Landroid/view/WindowManager;Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/WindowManager$LayoutParams;Lcom/hengye/share/ui/adaptive/MiniPlayer$Host;)Lcom/hengye/share/ui/adaptive/MiniPlayer;' \
        'MiniPlayer;->isSameVideo(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z' \
        'MiniPlayer;->onVideoSizeChanged(IIIII)V' \
        'MiniPlayer;->onConfigurationChanged(Landroid/content/res/Configuration;)V' \
        'MiniPlayer;->onPlaybackStateChanged(I)V' \
        'MiniPlayer;->onPlaybackCompleted()V' \
        'MiniPlayer;->syncHostViews()V' \
        'MiniPlayer;->detach()V'; do
    rg -Fq -- "$svc_call" "$player_service"
done
rg -Fq 'MiniPlayer;->onPlaybackStateChanged(I)V' smali/oooO0o0.29.smali
# Verify MediaPlayerService and oooO0o00 never assign a locked orientation (every screenOrientation write uses -0x1).
awk '
    /const\/4 [vp][0-9]+, -0x1/ { unspec=1; next }
    /^[[:space:]]*$/ { next }
    /Landroid\/view\/WindowManager\$LayoutParams;->screenOrientation:I/ {
        count++
        if (!unspec) bad=1
        unspec=0
        next
    }
    { unspec=0 }
    END { exit !(count == 3 && !bad) }
' "$player_service"
svc_create=$(sed -n '/^\.method public onCreate()V/,/^\.end method/p' "$player_service")
printf '%s\n' "$svc_create" | awk '
    /const\/4 v2, -0x1/ { unspec=1; next }
    /^[[:space:]]*$/ { next }
    /iput v2, p0, Lcom\/hengye\/share\/module\/media\/MediaPlayerService;->O000O0oo:I/ { if (unspec) ok1=1; next }
    /iput v2, p0, Lcom\/hengye\/share\/module\/media\/MediaPlayerService;->O000O0oO:I/ { if (unspec) ok2=1; next }
    { unspec=0 }
    END { exit !(ok1 && ok2) }
'
awk '
    /const\/4 v2, -0x1/ { unspec=1; next }
    /^[[:space:]]*$/ { next }
    /Landroid\/view\/WindowManager\$LayoutParams;->screenOrientation:I/ {
        count++
        if (!unspec) bad=1
        unspec=0
        next
    }
    { unspec=0 }
    END { exit !(count == 1 && !bad) }
' smali/oooO0o00.13.smali
if rg -Fq 'const/16 v2, 0xa' smali/oooO0o00.13.smali; then exit 1; fi
rg -Fq '"player_mini"' smali/oooO0Ooo.51.smali
rg -Fq 'L_b;->O000o00()Z' smali/oooO0Ooo.51.smali
if rg -Fq 'MiniPlayer' smali/com/hengye/share/ui/widget/media/MediaPlayerTouchController.smali "$player_chrome" "$more_sheet" "$adaptive/Embedding.java"; then exit 1; fi
# R06 rc.11 Group E: player -> detail 58:42 split rule, capsule-only trigger, narrow left-pane chrome, and playback continuity.
embed_src="$adaptive/Embedding.java"
for em_tok in \
        'PLAYER_DETAIL_TAG = "player-detail";' \
        'ACTION_PLAYER_DETAIL_SPLIT = "com.hengye.share.PLAYER_DETAIL_SPLIT";' \
        'PLAYER_DETAIL_RATIO = 0.58f;' \
        'PLAYER_DETAIL_MIN_WIDTH_DP = 870;' \
        'public static boolean canPlayerDetailSplit(int widthDp, int heightDp)' \
        'public static boolean shouldKeepPlayingForDetail(Activity activity)' \
        'public static float splitFractionForTag(String tag, int widthDp, int heightDp)' \
        'public static Intent markPlayerDetailSplit(Intent intent)' \
        'public static Intent createStatusDetailIntent(Context context, Class<?> targetClass, String statusId)' \
        'new SplitPairFilter(primary, component(app, MODULE + right), ACTION_PLAYER_DETAIL_SPLIT)' \
        '"statusdetail.StatusDetailActivity"' \
        '"statusdetail.StatusDetail2Activity"' \
        'LayoutDirection.LEFT_TO_RIGHT' \
        'EmbeddingAspectRatio.ALWAYS_DISALLOW' \
        'rules.add(playerDetailPair(app));'; do
    rg -Fq -- "$em_tok" "$embed_src"
done
always_expand_block=$(sed -n '/Set<ActivityFilter> full =/,/setAlwaysExpand(true)/p' "$embed_src")
if printf '%s\n' "$always_expand_block" | rg -Fq 'MediaPlayerActivity'; then exit 1; fi
rg -Fq '"directmessage.DirectMessageUsersActivity"' "$embed_src"
rg -Fq 'public static boolean hasResumedActivity()' "$adaptive/AdaptiveWindow.java"
for pc_tok in 'COMPACT_LANDSCAPE_MAX_DP = 600;' 'EMBEDDED_LANDSCAPE_MIN_DP = 420;' \
        'public static boolean useLandscapeLayout(' 'public static boolean useCompactLandscape(' \
        'applyCompactLandscape(' 'implements AdaptiveWindow.Listener'; do
    rg -Fq -- "$pc_tok" "$player_chrome"
done
mp_on_detail=$(sed -n '/^\.method public onDetail()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_on_detail" | rg -Fq 'openDetailFromCapsule()V'
mp_capsule_detail=$(sed -n '/^\.method public openDetailFromCapsule()V/,/^\.end method/p' "$player_act")
for cap_call in \
        'Embedding;->shouldKeepPlayingForDetail(Landroid/app/Activity;)Z' \
        'Embedding;->createStatusDetailIntent(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)Landroid/content/Intent;' \
        'Embedding;->markPlayerDetailSplit(Landroid/content/Intent;)Landroid/content/Intent;' \
        'StatusDetailActivity;->O000000o(Landroid/content/Context;Loo00OOo;Loo00O;Z)Landroid/content/Intent;' \
        'StatusDetailActivity;->O000oo0O(Landroid/content/Context;)Ljava/lang/Class;'; do
    printf '%s\n' "$mp_capsule_detail" | rg -Fq -- "$cap_call"
done
if printf '%s\n' "$mp_capsule_detail" | rg -Fq 'MediaPlayerActivity;->finish()V'; then exit 1; fi
if printf '%s\n' "$mp_open_detail" | rg -Fq 'markPlayerDetailSplit'; then exit 1; fi
mp_pause=$(sed -n '/^\.method public onPause()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_pause" | rg -Fq 'Embedding;->isEmbedded(Landroid/app/Activity;)Z'
printf '%s\n' "$mp_pause" | rg -Fq 'splitDetailPending:Z'
mp_stop=$(sed -n '/^\.method public onStop()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_stop" | rg -Fq 'AdaptiveWindow;->hasResumedActivity()Z'
printf '%s\n' "$mp_stop" | rg -Fq 'LoOooo0O$O000000o;->O00000oo()V'
mp_resume=$(sed -n '/^\.method public onResume()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_resume" | rg -Fq 'resumeAfterReturn:Z'
printf '%s\n' "$mp_resume" | rg -Fq 'LoOooo0O$O000000o;->O0000O0o()V'
mp_cfg=$(sed -n '/^\.method public onConfigurationChanged(Landroid\/content\/res\/Configuration;)V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_cfg" | rg -Fq 'O000oo0O()V'
if rg -Fq 'PLAYER_DETAIL_SPLIT' smali/com/hengye/share/ui/widget/media/MediaPlayerTouchController.smali "$player_service" "$video_glass" "$more_sheet" "$mini_player"; then exit 1; fi
# R07 rc.13 Group A: detail overlay glass, article 80dp padding, split comment refresh state, and cloned theme background.
rg -Fq 'void capture(View source, View target, View overlayHost, long frame)' "$glass"
rg -Fq 'View visibilityHost = overlayHost != null ? overlayHost : target;' "$glass"
rg -Fq '!visibilityHost.isShown() || target.getWidth() == 0 || target.getHeight() == 0' "$glass"
rg -Fq 'overlayHost.getLocationOnScreen(barPos);' "$glass"
rg -Fq 'target.invalidate();' "$glass"
if rg -Fq 'bar.isShown()' "$glass"; then exit 1; fi
rg -Fq 'glass.configureComment(commentGlass,this,night);' "$detail_src"
rg -Fq 'glass.capture(capable ? reader : comments,commentGlass,this,getDrawingTime());' "$detail_src"
if rg -Fq 'reader.setPadding(0,0,0,dp(80))' "$detail_src"; then exit 1; fi
rg -Fq 'public static void syncCommentNestedScroll(Activity activity, View list, boolean enabled)' "$detail_src"
rg -Fq 'setScrollUpChild' "$detail_src"
rg -Fq 'setCommentsScrollUpChild(null);' "$detail_src"
detail2_scroll=$(sed -n '/^\.method public O000000o(III)V/,/^\.end method/p' smali/com/hengye/share/module/statusdetail/StatusDetail2Activity.smali)
printf '%s\n' "$detail2_scroll" | rg -Fq 'DetailLayout;->syncCommentNestedScroll(Landroid/app/Activity;Landroid/view/View;Z)V'
if printf '%s\n' "$detail2_scroll" | rg -Fq 'RecyclerView;->setNestedScrollingEnabled(Z)V'; then exit 1; fi
rg -Fq 'public static void applyThemedBackground(View view, Drawable drawable)' "$adaptive/AdaptiveWindow.java"
rg -Fq 'state.newDrawable(view.getResources(), view.getContext().getTheme())' "$adaptive/AdaptiveWindow.java"
theme_bg=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;)V/,/^\.end method/p' "$theme")
printf '%s\n' "$theme_bg" | rg -Fq 'AdaptiveWindow;->applyThemedBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V'
if printf '%s\n' "$theme_bg" | rg -Fq 'Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V'; then exit 1; fi
# R07 rc.13 Group B: player-detail registry, inline auto-play suppression, bottom shift, and edge blur guard.
for b_embed in \
        'public static boolean suppressInlineAutoPlay(View view)' \
        'public static boolean hasAliveMediaPlayer()' \
        'public static boolean hasVisibleMediaPlayer()' \
        'public static Activity getActiveMediaPlayer()' \
        'public static boolean hasAlivePlayerDetailSecondary()' \
        'public static boolean isPlayerDetailSecondary(Activity activity)' \
        'public static List<Activity> getAlivePlayerDetailSecondaries()' \
        'public static void registerPlayerDetailSplitListener(Runnable listener)' \
        'public static void unregisterPlayerDetailSplitListener(Runnable listener)' \
        'static void onActivityCreated(Activity activity)' \
        'static void onActivityStarted(Activity activity)' \
        'static void onActivityStopped(Activity activity)' \
        'static void onActivityDestroyed(Activity activity)'; do
    rg -Fq -- "$b_embed" "$embed_src"
done
for b_aw in 'Embedding.onActivityCreated(a);' 'Embedding.onActivityStarted(a);' \
        'Embedding.onActivityStopped(a);' 'Embedding.onActivityDestroyed(a);'; do
    rg -Fq -- "$b_aw" "$adaptive/AdaptiveWindow.java"
done
item_auto=$(sed -n '/^\.method public O0000oO()V/,/^\.end method/p' smali/com/hengye/share/module/video/view/MediaPlayerItemView.smali)
printf '%s\n' "$item_auto" | rg -Fq 'Embedding;->suppressInlineAutoPlay(Landroid/view/View;)Z'
rg -Fq 'Landroid/graphics/SurfaceTexture;->release()V' smali/oOooO.22.smali
rg -Fq 'LAND_BOTTOM_PADDING_DP = 5;' "$player_chrome"
rg -Fq 'landscapeBottomPaddingDp(compactLandscape)' "$player_chrome"
rg -Fq 'MIN_BLUR_OVERLAP_RATIO = 0.20f;' "$video_glass"
rg -Fq 'shouldSkipEdgeBlur(videoTop, videoBottom, targetTop, targetBottom)' "$video_glass"
# R07 rc.13 Group C: split-detail close/video routing, circular detail/fullscreen button, and pinch/spread gestures.
for c_embed in \
        'public static boolean isPlayerDetailSplitActive(Activity player)' \
        'public static void closePlayerDetailSplit(Activity player)' \
        'public static void bindMediaPlayerVideo(' \
        'public static boolean isSameVideoIdentity(' \
        'public static boolean handleVideoClickInSplitDetail('; do
    rg -Fq -- "$c_embed" "$embed_src"
done
svc_open=$(sed -n '/^\.method public static O00000Oo(Landroid\/content\/Context;Loo00O;Ljava\/lang\/String;Loo00oOoO;)V/,/^\.end method/p' "$player_service")
printf '%s\n' "$svc_open" | rg -Fq 'Embedding;->handleVideoClickInSplitDetail(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z'
for c_chrome in \
        'DETAIL_BTN_SIZE_DP = 36;' \
        'DETAIL_BTN_COMPACT_SIZE_DP = 34;' \
        'createDetailCircleButton()' \
        'EXPAND_FULLSCREEN' \
        '"查看微博详情"' \
        '"全屏观看"' \
        'public void refreshDetailSplitButton()' \
        'Embedding.registerPlayerDetailSplitListener(splitStateListener);' \
        'Embedding.unregisterPlayerDetailSplitListener(splitStateListener);' \
        'PINCH_OPEN_DETAIL_SCALE = 0.80f;' \
        'PINCH_EXIT_SPLIT_SCALE = 1.25f;' \
        'PINCH_MIN_SPAN_DELTA_DP = 28;' \
        'PINCH_COOLDOWN_MS = 500L;' \
        'ScaleGestureDetector' \
        'setQuickScaleEnabled(false)' \
        'MotionEvent.ACTION_POINTER_DOWN' \
        'MotionEvent.ACTION_CANCEL' \
        'performHapticFeedback(' \
        'public boolean onActivityTouchEvent(MotionEvent ev)' \
        'public static boolean canAcceptPinchGesture('; do
    rg -Fq -- "$c_chrome" "$player_chrome"
done
if rg -q 'landDetailPill|portDetailPill|setText\("详情"\)' "$player_chrome"; then exit 1; fi
mp_touch=$(sed -n '/^\.method public dispatchTouchEvent(Landroid\/view\/MotionEvent;)Z/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_touch" | rg -Fq 'PlayerChrome;->onActivityTouchEvent(Landroid/view/MotionEvent;)Z'
printf '%s\n' "$mp_touch" | rg -Fq 'invoke-super {p0, p1}, LooO00000;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z'
for c_act in \
        'Embedding;->bindMediaPlayerVideo(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V' \
        'Embedding;->isPlayerDetailSplitActive(Landroid/app/Activity;)Z' \
        'Embedding;->closePlayerDetailSplit(Landroid/app/Activity;)V' \
        'PlayerChrome;->onResume()V' \
        '.method public isDetailSplitActive()Z' \
        '.method public onExitDetailSplit()V' \
        '.method public isTouchLocked()Z'; do
    rg -Fq -- "$c_act" "$player_act"
done
mp_capsule_detail=$(sed -n '/^\.method public openDetailFromCapsule()V/,/^\.end method/p' "$player_act")
printf '%s\n' "$mp_capsule_detail" | rg -Fq 'Embedding;->isPlayerDetailSplitActive(Landroid/app/Activity;)Z'
# R08 4.1.0-rc.1 Group A: #1b92e2 default/night_blue theme, no system_accent, BarColors.accent, FAB parity, ThemeListActivity nav bar.
jn_style=$(sed -n '/<style name="jn" parent="@style\/jc">/,/<\/style>/p' res/values/styles.xml)
for jn_item in 'colorPrimary">#ff1b92e2' 'colorAccent">#ff1b92e2' 'colorControlActivated">#ff1b92e2' 'colorControlHighlight">#331b92e2' 'a3l">#ff1b92e2' 'a3p">#ff1b92e2' 'a3t">#ff1b92e2'; do
    printf '%s\n' "$jn_style" | rg -Fq "$jn_item"
done
for blue_color in ms mt mu lv n8 nx ny nz o0 o1 px; do
    rg -Fq "<color name=\"$blue_color\">#ff1b92e2</color>" res/values/colors.xml
done
if rg -q 'system_accent' res/values/colors.xml; then exit 1; fi
rg -Fq 'const-string v4, "Share \u84dd"' smali/Kk.smali
if rg -Fq '\u6de1\u96c5\u7d2b' smali/Kk.smali; then exit 1; fi
for bc_accent in 'DEFAULT_ACCENT = 0xff1b92e2;' 'public static void accent(int color)' 'public static int accent()' 'public static int onAccent(int color)'; do
    rg -Fq -- "$bc_accent" "$adaptive/BarColors.java"
done
rg -Fq 'BarColors;->accent(I)V' "$theme"
rg -Fq 'implements BarColors.Target' "$adaptive/SettingsSelection.java"
rg -Fq 'BarColors.accent()' "$adaptive/SettingsSelection.java"
if rg -Fq 'android.R.attr.colorAccent' "$adaptive/SettingsSelection.java"; then exit 1; fi
rg -Fq 'BarColors.accent()' "$adaptive/PlayerMoreSheet.java"
if rg -Fq '0xFF3DA8FF' "$adaptive/PlayerMoreSheet.java"; then exit 1; fi
rg -Fq 'BarColors.accent()' "$player_chrome"
rg -Fq 'BarColors.accentWithAlpha(BarColors.accent(), 0x33)' "$player_chrome"
if rg -q 'DARK_LINK_COLOR|7CC4FF' "$player_chrome"; then exit 1; fi
rg -Fq 'BarColors;->accent()I' smali_classes3/com/hengye/share/ui/widget/third/FloatingNavigationBarDelegate.smali
if rg -Fq -- '-0xa69267' smali_classes3/com/hengye/share/ui/widget/third/FloatingNavigationBarDelegate.smali; then exit 1; fi
cbb_accent=$(sed -n '/^\.method public accentColor()I/,/^\.end method/p' smali/com/hengye/share/ui/widget/third/CustomBottomBar.smali)
printf '%s\n' "$cbb_accent" | rg -Fq 'BarColors;->accent()I'
o4_accent=$(sed -n '/^\.method public static O0000o0O()Z/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_accent" | rg -Fq 'const/4 v0, 0x1'
fab_color=$(sed -n '/^\.method public O00000oo()I/,/^\.end method/p' "$theme")
printf '%s\n' "$fab_color" | rg -Fq 'iget v0, p0, LoOoOooO;->O0000o:I'
if printf '%s\n' "$fab_color" | rg -Fq 'O0000o0O'; then exit 1; fi
fab_icon=$(sed -n '/^\.method public final O000oo()V/,/^\.end method/p' "$status_act")
printf '%s\n' "$fab_icon" | rg -Fq 'BarColors;->onAccent(I)I'
status_theme=$(sed -n '/^\.method public onThemeChange(LRy;)V/,/^\.end method/p' "$status_act")
printf '%s\n' "$status_theme" | rg -Fq 'StatusActivity;->O000oo()V'
theme_list_change=$(sed -n '/^\.method public onThemeChange(LRy;)V/,/^\.end method/p' smali/com/hengye/share/module/theme/ThemeListActivity.smali)
printf '%s\n' "$theme_list_change" | rg -Fq 'LooO00000;->O0O0O0o()V'
printf '%s\n' "$theme_list_change" | rg -Fq 'BarColors;->pageStatus(Landroid/app/Activity;I)V'
if printf '%s\n' "$theme_list_change" | rg -Fq 'LoOoo00O0;->O00000Oo'; then exit 1; fi
# R08 4.1.0-rc.1 Group B: hot category inset & dedup, hide top-right search in rail mode, floating glass SearchActivity.
rg -Fq 'android:tag="hot_category_root"' res/layout/f8.xml
for hf_b1 in 'HOT_CATEGORY_TAG = "hot_category_root"' 'isHotCategoryRoot(view)' 'insetLists(root.getChildAt(i), 0)' 'BarColors.surface()' 'implements BarColors.Target'; do
    rg -Fq -- "$hf_b1" "$adaptive/HomeFeed.java"
done
test -s "$adaptive/HotCategories.java"
for hc_b1 in 'DISCOVERY_GID = "-100"' 'DISCOVERY_CONTAINER_ID = "231619"' 'sanitizeLoaded(List<?> items)' 'forSave(List<?> items)'; do
    rg -Fq -- "$hc_b1" "$adaptive/HotCategories.java"
done
rg -Fq 'HotCategories;->sanitizeLoaded(Ljava/util/List;)Z' smali/ooo0oo0O.31.smali
rg -Fq 'HotCategories;->forSave(Ljava/util/List;)Ljava/util/ArrayList;' smali/ooo0oo0O.31.smali
rg -Fq 'AdaptiveWindow.useRail(swDp)' "$adaptive/TopBar.java"
rg -Fq 'limitMenu(Activity activity, Menu menu, int publish, int search)' "$adaptive/TopBar.java"
rg -Fq 'activity.invalidateOptionsMenu()' "$home"
rg -Fq 'TopBar;->limitMenu(Landroid/app/Activity;Landroid/view/Menu;II)V' "$status_act"
test -s "$adaptive/SearchLayout.java"
for sl_b3 in 'BAR_HEIGHT_DP = 44' 'BACK_GAP_DP = 10' 'COLUMN_CAP_DP = 640' 'FeedColumns.gutter(' 'configureSearch(' 'CapsuleShadow' 'clearCardViewSurface(' 'FloatingStatusActionBar'; do
    rg -Fq -- "$sl_b3" "$adaptive/SearchLayout.java"
done
if rg -Fq 'FeedColumns.install(' "$adaptive/SearchLayout.java"; then exit 1; fi
rg -Fq 'void configureSearch(View view, boolean enabled, boolean dark)' "$glass"
rg -Fq 'Color.TRANSPARENT' "$adaptive/SearchColors.java"
for sa_b3 in 'SearchLayout;->install(Landroid/app/Activity;)V' 'SearchLayout;->refreshPalette(Landroid/app/Activity;)V' 'SearchLayout;->onConfigurationChanged(Landroid/app/Activity;)V' 'SearchLayout;->onStateChanged(Landroid/app/Activity;)V'; do
    rg -Fq -- "$sa_b3" "$search/SearchActivity.smali"
done
rg -Fq 'SearchLayout;->bindList(Landroid/view/View;)V' smali/Sa.1.smali
rg -Fq 'SearchLayout;->bindList(Landroid/view/View;)V' smali/lb.3.smali
# R08 4.1.0-rc.1 Group C: Weibo custom emoticons (remove 3-pack truncation, official merge log, bundled emoticon_extra).
test -s "$adaptive/EmoticonStore.java"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.EmoticonStore { *; }' "$adaptive/r8.pro"
for es_tok in 'ASSET_DIR = "emoticon_extra"' 'STORAGE_DIR = "emoticon_extra"' 'public static String path(Context context, String phrase)' 'public static String path(String phrase)' 'public static void logOfficialPacks(' 'public static void onOfficialMerged(' 'volatile HashMap<String, String> resolvedPaths' 'getApplicationContext()' 'getFilesDir()'; do
    rg -Fq -- "$es_tok" "$adaptive/EmoticonStore.java"
done
if rg -Fq 'Liz;' "$adaptive/EmoticonStore.java"; then exit 1; fi
if rg -Fq 'subList' smali/ooOoooo0.47.smali; then exit 1; fi
rg -Fq 'EmoticonStore;->logOfficialPacks(Ljava/util/List;Ljava/util/Map;)V' smali/ooo0000.7.smali
rg -Fq 'EmoticonStore;->onOfficialMerged(Ljava/util/Map;)V' smali/ooo0000.7.smali
cx_lookup=$(sed -n '/^\.method public static O000000o(LCx\$O00000Oo;)Ljava\/lang\/Object;/,/^\.end method/p' smali/Cx.smali)
printf '%s\n' "$cx_lookup" | rg -Fq 'LCx;->O0000OOo:Ljava/util/LinkedHashMap;'
printf '%s\n' "$cx_lookup" | rg -Fq 'Lnx;->O000000o()Ljava/lang/Object;'
printf '%s\n' "$cx_lookup" | rg -Fq 'EmoticonStore;->path(Ljava/lang/String;)Ljava/lang/String;'
cx_span=$(sed -n '/^\.method public static O000000o(Landroid\/content\/Context;Landroid\/text\/Spannable;II)V/,/^\.end method/p' smali/Cx.smali)
printf '%s\n' "$cx_span" | rg -Fq 'EmoticonStore;->path(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;'
test -s assets/emoticon_extra/index.json
python -I -c '
import json, os
base = "assets/emoticon_extra"
data = json.load(open(os.path.join(base, "index.json"), encoding="utf-8"))
assert isinstance(data.get("version"), str) and data["version"], "missing version"
items = data.get("items")
assert isinstance(items, dict) and len(items) > 0, "empty items"
missing = [f for f in set(items.values()) if not os.path.isfile(os.path.join(base, f))]
assert not missing, f"missing emoticon files: {missing[:5]}"
long_phrases = [k for k in items if len(k) >= 15]
assert not long_phrases, f"phrase >= 15 chars: {long_phrases[:5]}"
'
# R08 4.1.0-rc.1 Group D1: single-Activity settings host (SettingActivity extends SettingChildActivity) and three display modes.
setting_act=smali/com/hengye/share/module/setting/SettingActivity.smali
setting_child=smali/com/hengye/share/module/setting/SettingChildActivity.smali
settings_sheet="$adaptive/SettingsSheet.java"
test -s "$settings_sheet"
rg -Fq '.super Lcom/hengye/share/module/setting/SettingChildActivity;' "$setting_act"
rg -Fq '.implements Lcom/hengye/share/ui/adaptive/SettingsSheet$Host;' "$setting_act"
if rg -Fq 'onBackPressed()' "$setting_act"; then exit 1; fi
if rg -Fq 'Embedding;->isEmbedded' "$setting_act" "$setting_child"; then exit 1; fi
sa_o000oo0o=$(sed -n '/^\.method public O000oo0O()V/,/^\.end method/p' "$setting_act")
test -n "$sa_o000oo0o"
if printf '%s\n' "$sa_o000oo0o" | rg -Fq 'finish()V'; then exit 1; fi
for sa_hook in \
        '.method public O00000o0(Ljava/lang/String;)V' \
        '.method public O000Oo0o()V' \
        '.method public O000Ooo()I' \
        '.method public O000o()Z' \
        '.method public O000o00O()Ljava/lang/CharSequence;' \
        '.method public O000oOO0()Z' \
        '.method public O000oOo()V' \
        '.method public O000oOo0()V' \
        '.method public O000ooO0()V' \
        '.method public O00O0Oo()Z' \
        '.method public closeSettingsActivity()V' \
        '.method public showSettingUpdateDialog()V' \
        '.method public onConfigurationChanged(Landroid/content/res/Configuration;)V' \
        'SettingsSheet;->install(Landroid/app/Activity;Lcom/hengye/share/ui/adaptive/SettingsSheet$Host;Landroid/os/Bundle;)Lcom/hengye/share/ui/adaptive/SettingsSheet;'; do
    rg -Fq -- "$sa_hook" "$setting_act"
done
if rg -q '"settings"|"settings-placeholder"|SettingsPlaceholderActivity' "$embed_src"; then exit 1; fi
rg -q 'SettingActivity".*android:theme="@style/FoldSettingsTheme"' AndroidManifest.xml
rg -A4 'name="FoldSettingsTheme"' res/values/styles.xml | rg -Fq 'android:windowIsTranslucent">true'
for entry_smali in smali/Fk.smali smali/com/hengye/share/service/SharePersistentService.smali; do
    rg -Fq 'SettingsSheet;->createIntent(Landroid/content/Context;Ljava/lang/Class;)Landroid/content/Intent;' "$entry_smali"
    if rg -Fq 'SettingChildActivity' "$entry_smali"; then exit 1; fi
done
rg -Fq 'const/high16 v2, 0x8000000' smali/com/hengye/share/service/SharePersistentService.smali
rg -Fq 'SettingsSheet;->openChild(Landroid/app/Activity;Ljava/lang/Class;Ljava/lang/CharSequence;)Z' smali/Xb.1.smali
rg -Fq 'SettingsSelection;->select(Landroid/app/Activity;Ljava/lang/CharSequence;)V' smali/Xb.1.smali
for ss_tok in \
        'public static boolean sheetAllowed()' \
        'public static int resolveMode(' \
        'public static Intent createIntent(' \
        'SETTING_ACTIVITY_CLASS = "com.hengye.share.module.setting.SettingActivity"' \
        'CORNER_RADIUS_DP = 28' \
        'MAX_WIDTH_DP = 1200' \
        'LEFT_PANE_MIN_DP = 300' \
        'LEFT_PANE_MAX_DP = 420' \
        'DIM_COLOR = 0x66000000'; do
    rg -Fq -- "$ss_tok" "$settings_sheet"
done
rg -Fq 'SettingsSheet.isTwoPane(activity)' "$adaptive/SettingsSelection.java"
rg -Fq 'SettingsSheet.leftPaneRoot(activity)' "$adaptive/SettingsSelection.java"
if rg -Fq 'Embedding.isEmbedded' "$adaptive/SettingsSelection.java"; then exit 1; fi
rg -Fq 'SettingsSheet.isSheetActive(activity)' "$adaptive/AdaptiveWindow.java"
rg -Fq 'SettingsSheet.isSheetActive(a)' "$adaptive/BarColors.java"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.SettingsSheet { *; }' "$adaptive/r8.pro"
rg -Fq -- '-keep interface com.hengye.share.ui.adaptive.SettingsSheet$Host { *; }' "$adaptive/r8.pro"
python -I - "$setting_act" "$settings_sheet" "$adaptive/SettingsSelection.java" <<'PY'
from pathlib import Path
import re
import sys

activity, sheet, selection = (Path(p).read_text(encoding="utf-8") for p in sys.argv[1:])

def method(name):
    return re.search(r"^\.method [^\n]* " + name + r"\([^\n]*\n(.*?)^\.end method",
                     activity, re.MULTILINE | re.DOTALL).group(1)

show = method("showChildFragment")
txn = re.search(r"move-result-object (v\d+)\s+if-eqz (v\d+), :add", show)
assert txn, "replacement needs a single transaction and an optional old child"
t, old = txn.groups()
remove = f"{{{t}, {old}}}, LOO0oOOo;->O00000o0(LoOo00;)LOO0oOOo;"
add = "LOO0oOOo;->O000000o(ILoOo00;Ljava/lang/String;I)V"
assert show.index(remove) < show.index(":add\n    const-string") < show.index(add)
assert re.search(r"const/4 (v\d+), 0x1\s+invoke-virtual \{" + t + r", [^}]+, \1\}, " + re.escape(add), show)
assert show.index(add) < show.index(f"{{{t}}}, LOO0oOOo;->O00000Oo()I") < show.index("iput-object")
current = method("currentChildFragment")
assert current.index("->childFragment:") < current.index("->childStateLoaded:") < current.index('"settings_child"')
assert "iput-boolean" in current and all("->currentChildFragment()" in method(name) for name in
    ("showChildFragment", "clearChildFragment", "hasChildFragment", "getChildTitle"))
assert "->O000Oo0o()V" in method("onSettingBackEvent")
save = method("onSaveInstanceState")
assert save.index("invoke-super") < save.index("->saveNavigationState(")
assert "savedInstanceState == null ? host.initialChildClass()" in sheet
assert "getSerializable(STATE_CHILD)" in sheet and "state.putSerializable(STATE_CHILD, childClass)" in sheet
assert "Lrc;" in method("initialChildClass") and "Lmc;" in method("initialChildClass")
assert "extra == themePage || extra == notificationPage" in sheet
assert "setTag(CHILD_CONTAINER_ID" not in sheet and "baseBottomPaddings.put(view, baseBottom)" in sheet
assert "APPEARANCE_LIGHT_NAVIGATION_BARS" in sheet and "mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR" in sheet
assert "vis &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR" in sheet
resume = method("onResume")
assert resume.index("invoke-super") < resume.index("->isSheetActive(") < resume.index("->applyTranslucentSystemBars(")
assert re.search(r"if \(hasBaseWrapper\) vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;\s+"
                 r"else vis \|= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;", sheet)
assert "removeOnPreDrawListener(selection.observer)" in selection
PY
# R08 4.1.0-rc.1 Group D2: sheet handle, drag dismissal, transitions, and version footer.
for ss_tok in \
        'HANDLE_WIDTH_DP = 36;' 'HANDLE_HEIGHT_DP = 4;' \
        'public void dismiss()' 'DISMISS_HEIGHT_FRACTION = 0.25f;' 'SHEET_ENTER_MS = 260L;' \
        'canScrollVertically(-1)' 'FoldVersion.label(activity)' \
        'overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0)' \
        'overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)' \
        'overridePendingTransition(0, 0)'; do
    rg -Fq -- "$ss_tok" "$settings_sheet"
done
sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$setting_act" |
    rg -Fq 'SettingsSheet;->install('
sed -n '/^\.method public closeSettingsActivity()V/,/^\.end method/p' "$setting_act" |
    rg -Fq 'SettingsSheet;->suppressLegacyCloseTransition(Landroid/app/Activity;)V'
sed -n '/^\.method public O000ooO0()V/,/^\.end method/p' "$setting_act" |
    rg -Fq -- '->closeSettingsActivity()V'
# R08 E: compare the original visibility call sites against the scoped XML rules.
settings_search="$adaptive/SettingsSearch.java"
test -s "$settings_search"
for token in '搜索设置' '没有找到相关设置' 'BarColors.raised()' 'BarColors.accent()' \
        'canScrollVertically(1)' 'res.getXml(id)' 'WindowInsets.Type.ime()' \
        'new SettingsSearch(' 'O000oOoO' 'scroll.scrollTo('; do
    rg -Fq -- "$token" "$settings_search" "$settings_sheet"
done
python -I - "$settings_search" "$settings_sheet" <<'PY'
import re
import sys
from pathlib import Path

search, sheet = (Path(p).read_text(encoding="utf-8") for p in sys.argv[1:])
sources = ("smali/Xb.1.smali", "smali/Mb.1.smali", "smali/gc.3.smali", "smali/nc.3.smali", "smali/mc.3.smali",
           "smali_classes2/tc.1.smali", "smali_classes2/vc.1.smali", "smali_classes2/zc.smali")
calls = re.compile(r"invoke-virtual [^\n]*Landroidx/preference/(?:Preference;->O00000oo\(Z\)V"
                   r"|PreferenceGroup;->O00000oO\(Landroidx/preference/Preference;\)Z)")
count = sum(len(calls.findall(Path(p).read_text(encoding="utf-8"))) for p in sources)
rules = set(re.findall(r'case "([^"]+/[^"]+)":', search))
constant = int(re.search(r"HIDDEN_RULE_SOURCES = (\d+);", search)[1])
assert count == constant == len(rules) == 22, (count, constant, rules)
reset = sheet.split("private void resetSheetMotion()", 1)[1].split("public void onFragmentTitle", 1)[0]
assert "closing = false" not in reset
assert re.search(r"cancelSheetAnimation\(\);\s*if \(closing\) \{\s*finishDismiss\(\);\s*return;", reset)
finish = sheet.split("private void finishDismiss()", 1)[1].split("private void applySheetOffset", 1)[0]
assert finish.index("finishRequested ||") < finish.index("finishRequested = true") < finish.index("host.finishHost()")
for callback in ("void onConfigurationChanged()", "void onSizeChanged("):
    assert "resetSheetMotion();" in sheet.split(callback, 1)[1].split("\n    }", 1)[0]
PY
# R09 4.1.0-rc.2 Group A: FeedColumns pre-draw first-frame layout, SettingsSheet dialog corners, collapsed gallery thumbs, and inner rail buttons.
feed_cols="$adaptive/FeedColumns.java"
for fc_a1 in \
        'ViewTreeObserver.OnPreDrawListener' \
        'View.OnAttachStateChangeListener' \
        'removeOnPreDrawListener(preDraw)' \
        'public static int resolveWidth(' \
        'public static boolean needsPadding(' \
        'public static boolean shouldCancelDraw(' \
        'if (p instanceof HomeFeed) return true;'; do
    rg -Fq -- "$fc_a1" "$feed_cols"
done
if rg -Fq 'addOnLayoutChangeListener' "$feed_cols"; then exit 1; fi
dialog_builder=smali/oOoOo000.5.smali
dialog_create=$(sed -n '/^\.method public O000000o()LO000o;/,/^\.end method/p' "$dialog_builder")
printf '%s\n' "$dialog_create" | rg -Fq 'SettingsSheet;->dialogCornerPx(Landroid/content/Context;I)I'
dialog_show=$(sed -n '/^\.method public O00000o0()V/,/^\.end method/p' "$dialog_builder")
printf '%s\n' "$dialog_show" | rg -Fq 'iget-object v1, p0, LoOoOo000;->O00000oO:LoOoOo000$O000000o;'
printf '%s\n' "$dialog_show" | rg -Fq 'ChoicePopup;->place(Landroid/app/Dialog;)V'
rg -Fq 'public static int dialogCornerPx(Context context, int defaultPx)' "$settings_sheet"
rg -Fq 'private boolean open, showThumbs = false, controlsVisible = true;' "$gallery"
for hl_a4 in \
        'RAIL_ACTION_WIDTH_DP = 48;' \
        'RAIL_ACTION_HEIGHT_DP = 42;' \
        'RAIL_ACTION_ICON_DP = 22;' \
        'RAIL_ACTION_GAP_DP = 2;' \
        'RAIL_ACTION_AVATAR_GAP_DP = 10;' \
        'RAIL_BOTTOM_GROUP_HEIGHT_DP =' \
        'public static RailBottomLayout railBottomLayout(' \
        'new RailActionButton(getContext(), RailActionButton.KIND_SETTINGS, "设置")' \
        'new RailActionButton(getContext(), RailActionButton.KIND_NIGHT, "夜间模式")' \
        'tabs.installTooltip(railSettings)' \
        'tabs.installTooltip(railNight)' \
        'tabs.openSettings()' \
        'tabs.toggleNightMode()' \
        'tabs.isNightMode()' \
        'reparentRailActions(moveToScroll)'; do
    rg -Fq -- "$hl_a4" "$home"
done
cbb_smali=smali/com/hengye/share/ui/widget/third/CustomBottomBar.smali
for cbb_a4 in \
        '.method public openSettings()V' \
        'StatusActivity;->openSettingsFromRail()V' \
        '.method public toggleNightMode()V' \
        'StatusActivity;->toggleNightModeFromRail()V' \
        '.method public isNightMode()Z'; do
    rg -Fq -- "$cbb_a4" "$cbb_smali"
done
sa_night=$(sed -n '/^\.method public toggleNightModeFromRail()V/,/^\.end method/p' "$status_act")
printf '%s\n' "$sa_night" | rg -Fq 'StatusActivity;->O000Oo00:Lcom/hengye/appbase/ui/widget/CustomSwitch;'
printf '%s\n' "$sa_night" | rg -Fq 'CustomSwitch;->toggle()V'
sa_settings=$(sed -n '/^\.method public openSettingsFromRail()V/,/^\.end method/p' "$status_act")
printf '%s\n' "$sa_settings" | rg -Fq 'const-class v0, Lcom/hengye/share/module/setting/SettingActivity;'
printf '%s\n' "$sa_settings" | rg -Fq 'LoOo0OOoO;->O000000o(Ljava/lang/Class;)V'
# R09 4.1.0-rc.2 Group B: theme list cleanup + migration (B1), title-only toolbar theme color (B2).
kk_init=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;Landroid\/os\/Bundle;)V/,/^\.end method/p' smali/Kk.smali)
printf '%s\n' "$kk_init" | rg -Fq 'const-string v3, "transparent"'
printf '%s\n' "$kk_init" | rg -Fq 'const-string v4, "Share \u84dd"'
for removed_row in '"custom"' '"\u81ea\u5b9a\u4e49"' '"white"' '"\u4eca\u591c\u767d"' '"white_blue"' '"\u5fae\u535a\u84dd"'; do
    if printf '%s\n' "$kk_init" | rg -Fq -- "$removed_row"; then exit 1; fi
done
kk_footer=$(sed -n '/^\.method public final O00o00Oo()V/,/^\.end method/p' smali/Kk.smali)
if printf '%s\n' "$kk_footer" | rg -Fq '\u591c\u95f4\u4e3b\u9898\u8be6\u7ec6\u8bbe\u7f6e'; then exit 1; fi
printf '%s\n' "$kk_footer" | rg -Fq '\u666e\u901a\u4e3b\u9898\u6807\u9898\u680f\u989c\u8272\u8ddf\u968f\u4e3b\u9898'
# Premium checks in Kk.smali remain intact.
test "$(rg -c -F 'invoke-static {}, L_b;->O000o00()Z' smali/Kk.smali)" -eq 2
ck_bind=$(sed -n '/^\.method public O000000o(Landroid\/content\/Context;Ljava\/lang\/Object;I)V/,/^\.end method/p' 'smali/Ck$O000000o.smali')
if printf '%s\n' "$ck_bind" | rg -Fq 'TextView;->setVisibility(I)V' && printf '%s\n' "$ck_bind" | rg -Fq 'iget-object p3, p0, LCk$O000000o;->O00oOooo:Landroid/widget/TextView;'; then exit 1; fi
test "$(printf '%s\n' "$ck_bind" | rg -c -F 'iget-object p1, p0, LCk$O000000o;->O00oOooo:Landroid/widget/TextView;')" -eq 2
o4_theme=$(sed -n '/^\.method public static O000000o()Ljava\/lang\/String;/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_theme" | rg -Fq 'ManualTheme;->migrateTheme(Ljava/lang/String;)Ljava/lang/String;'
printf '%s\n' "$o4_theme" | rg -Fq 'LoOoOO000;->O00000oo(Ljava/lang/String;)V'
o4_last=$(sed -n '/^\.method public static O00000oO()Ljava\/lang\/String;/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_last" | rg -Fq 'ManualTheme;->migrateTheme(Ljava/lang/String;)Ljava/lang/String;'
printf '%s\n' "$o4_last" | rg -Fq 'LoOoOO000;->O0000O0o(Ljava/lang/String;)V'
o4_custom_accent=$(sed -n '/^\.method public static O00000o0(Ljava\/lang\/String;)I/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_custom_accent" | rg -Fq 'ManualTheme;->resolveCustomAccent(Ljava/lang/String;I)I'
for mt_b1 in 'DEFAULT_THEME = "elegant_purple";' 'public static boolean isRemovedTheme(' 'public static String migrateTheme(' 'public static int resolveCustomAccent('; do
    rg -Fq -- "$mt_b1" "$adaptive/ManualTheme.java"
done
# B2: legacy full-bar tinting disabled, BarColors title outlet pushed and wired only to title text (PersonalHomepage excluded).
theme_apply=$(sed -n '/^\.method public final O000000o(LO000oO0O;I)V/,/^\.end method/p' "$theme")
if printf '%s\n' "$theme_apply" | rg -Fq 'iput p1, p0, LoOoOooO;->O0000oo0:I' && printf '%s\n' "$theme_apply" | rg -Fq 'iget p1, p0, LoOoOooO;->O00oOooO:I'; then exit 1; fi
printf '%s\n' "$theme_apply" | rg -Fq 'BarColors;->titleTheme(ZZII)V'
for bc_b2 in \
        'TITLE_MIN_CONTRAST = 3.0;' \
        'public static void titleTheme(boolean enabled, boolean ordinaryLight, int themeColor, int toolbarInk)' \
        'public static int readableTitle(int bg, int candidate)' \
        'public static int resolveTitleColor(boolean enabled, boolean ordinaryLight, int surface, int themeColor, int fallback)' \
        'public static int titleColor(int fallback)' \
        'public static int titleColor(View bar, int fallback)' \
        'page.endsWith(".PersonalHomepageActivity")' \
        'page.endsWith(".TopicHomePageActivity")'; do
    rg -Fq -- "$bc_b2" "$barcolors"
done
rg -Fq 'BarColors.titleColor(' "$adaptive/TopBar.java"
rg -Fq 'BarColors.isTitleThemeActive()' "$adaptive/TopBar.java"
ctb_ink=$(sed -n '/^\.method public O00000o0(I)V/,/^\.end method/p' "$common/CommonToolBar.smali")
printf '%s\n' "$ctb_ink" | rg -Fq 'BarColors;->titleColor(Landroid/view/View;I)I'
printf '%s\n' "$ctb_ink" | rg -Fq 'invoke-virtual {p0, v1}, Landroidx/appcompat/widget/Toolbar;->setTitleTextColor(I)V'
printf '%s\n' "$ctb_ink" | rg -Fq 'invoke-virtual {p0, p1}, Lcom/hengye/appbase/ui/widget/common/CommonToolBar;->O00000o(I)V'
ctb_icons=$(sed -n '/^\.method public O00000o(I)V/,/^\.end method/p' "$common/CommonToolBar.smali")
if printf '%s\n' "$ctb_icons" | rg -Fq 'titleColor'; then exit 1; fi
rg -Fq 'BarColors;->titleColor(I)I' smali/com/hengye/share/ui/widget/toolbar/TopicHomePageToolbarLayout.smali
if rg -Fq 'titleColor' smali/com/hengye/share/ui/widget/toolbar/PersonalHomePageToolbarLayout.smali; then exit 1; fi
if rg -Fq 'titleColor' "$settings_sheet"; then exit 1; fi
# R09 4.1.0-rc.2 Group C: settings cleanup (C1), switch unification + tinting (C2), grouped search (C3), fixed card/divider (C4).
# C1: newly hidden keys, fixed safe getters, and untouched DNS/lights getters.
printf '%s\n' "$mb_create" | rg -Fq '"check_update"'
mc_create=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali/mc.3.smali)
printf '%s\n' "$mc_create" | rg -Fq '"remind_by_lights"'
printf '%s\n' "$mc_create" | rg -Fq 'Landroidx/preference/Preference;->O00000oo(Z)V'
gc_create=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali/gc.3.smali)
for gc_hidden in '"navigation_position"' '"flat_status_bar"' '"navigation_theme_color"' '"hide_hot_tab"'; do
    printf '%s\n' "$gc_create" | rg -Fq -- "$gc_hidden"
done
[ "$(printf '%s\n' "$gc_create" | rg -Fc 'Landroidx/preference/Preference;->O00000oo(Z)V')" = 5 ]
tc_create=$(sed -n '/^\.method public O000000o(Landroid\/os\/Bundle;Ljava\/lang\/String;)V/,/^\.end method/p' smali_classes2/tc.1.smali)
printf '%s\n' "$tc_create" | rg -Fq '"navigation_anim"'
b_hide_hot=$(sed -n '/^\.method public static O000oo0()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_hide_hot" | rg -Fq 'const/4 v0, 0x0'
if printf '%s\n' "$b_hide_hot" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
b_nav_pos=$(sed -n '/^\.method public static O000OOo0()I/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_nav_pos" | rg -Fq 'const/4 v0, 0x2'
if printf '%s\n' "$b_nav_pos" | rg -Fq 'LoOoOO000;->O000000o'; then exit 1; fi
b_nav_scroll=$(sed -n '/^\.method public static O000ooo0()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_nav_scroll" | rg -Fq 'const/4 v0, 0x1'
if printf '%s\n' "$b_nav_scroll" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
b_nav_anim=$(sed -n '/^\.method public static O000ooOo()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_nav_anim" | rg -Fq 'const/4 v0, 0x0'
if printf '%s\n' "$b_nav_anim" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
b_space=$(sed -n '/^\.method public static O00OOo0()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_space" | rg -Fq 'const/4 v0, 0x0'
if printf '%s\n' "$b_space" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
o4_nav_color=$(sed -n '/^\.method public static O0000oO()Z/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_nav_color" | rg -Fq 'const/4 v0, 0x1'
if printf '%s\n' "$o4_nav_color" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
o4_flat_sb=$(sed -n '/^\.method public static O0000oO0()Z/,/^\.end method/p' smali/oOoOO000.4.smali)
printf '%s\n' "$o4_flat_sb" | rg -Fq 'const/4 v0, 0x1'
if printf '%s\n' "$o4_flat_sb" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
# Network DNS and lights getters remain untouched.
b_http_dns=$(sed -n '/^\.method public static O00OOoO()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_http_dns" | rg -Fq '"http_dns"'
printf '%s\n' "$b_http_dns" | rg -Fq 'Lo00OOO;->O000000o(ZLjava/lang/String;)Z'
b_video_dns=$(sed -n '/^\.method public static O00Ooo()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_video_dns" | rg -Fq '"video_dns"'
printf '%s\n' "$b_video_dns" | rg -Fq 'Lo00OOO;->O000000o(ZLjava/lang/String;)Z'
b_lights=$(sed -n '/^\.method public static oooOoO()Z/,/^\.end method/p' smali/_b.1.smali)
printf '%s\n' "$b_lights" | rg -Fq '"remind_by_lights"'
# C2: all setting checkboxes migrated to CustomSwitchPreference, no residual casts, unconditional theme tinting.
for pref_xml in res/xml/i.xml res/xml/l.xml res/xml/o.xml res/xml/p.xml res/xml/q.xml res/xml/fold_settings.xml; do
    if rg -Fq 'CustomCheckBoxPreference' "$pref_xml"; then exit 1; fi
done
rg -Fq 'CustomSwitchPreference android:title="玻璃效果" android:key="glass_effect"' res/xml/fold_settings.xml
rg -Fq 'CustomSwitchPreference android:title="播放器磨砂效果" android:key="player_glass_effect"' res/xml/fold_settings.xml
rg -Fq '"adaptive_window"' "$fold_fragment"
rg -Fq 'instance-of v0, p1, Landroidx/preference/TwoStatePreference;' "$fold_fragment"
for cast_smali in smali/mc.3.smali smali/kc.3.smali smali_classes2/tc.1.smali; do
    if rg -Fq 'CheckBoxPreference' "$cast_smali"; then exit 1; fi
done
rg -Fq 'Lcom/hengye/appbase/ui/widget/theme/preference/CustomSwitchPreference;->O000000o(Landroid/view/View$OnClickListener;)V' smali/mc.3.smali
rg -Fq 'Lmc;->O000000o(Lmc;)Lcom/hengye/appbase/ui/widget/theme/preference/CustomSwitchPreference;' smali/kc.3.smali
rg -Fq 'check-cast p1, Landroidx/preference/TwoStatePreference;' smali_classes2/tc.1.smali
csp_bind=$(sed -n '/^\.method public O000000o(LOOOoO00;)V/,/^\.end method/p' smali/com/hengye/appbase/ui/widget/theme/preference/CustomSwitchPreference.smali)
printf '%s\n' "$csp_bind" | rg -Fq 'BarColors;->tintSwitch(Landroid/view/View;)V'
if printf '%s\n' "$csp_bind" | rg -Fq 'LoOoOooO;->O0000o00()Z'; then exit 1; fi
rg -Fq 'public static void tintSwitch(View view)' "$barcolors"
rg -Fq 'public static int[] switchColors(int accentColor, boolean dark)' "$barcolors"
if rg -Fq 'CustomThemeCheckBox' smali/Kk.smali smali/Gk.smali; then exit 1; fi
rg -Fq 'new-instance p1, Landroidx/appcompat/widget/SwitchCompat;' smali/Kk.smali
rg -Fq 'BarColors;->tintSwitch(Landroid/view/View;)V' smali/Kk.smali
rg -Fq 'Landroidx/appcompat/widget/SwitchCompat;' smali/Gk.smali
# C3: grouped SettingsSearch rows and row-based item click handling.
for ss_c3 in \
        'public static List<Row> groupRows(' \
        'getViewTypeCount()' \
        'areAllItemsEnabled()' \
        'isEnabled(int position)' \
        'Row item = rows.getItem(position);' \
        'if (item == null || item.header || item.entry == null) return;'; do
    rg -Fq -- "$ss_c3" "$settings_search"
done
if rg -Fq 'found.get(position)' "$settings_search"; then exit 1; fi
# C4: card style fixed true outside AMOLED theme (0x7f130180), divider fixed false.
printf '%s\n' "$b_card" | rg -Fq 'LRy;->O000o0:LRy;'
printf '%s\n' "$b_card" | rg -Fq 'LoOoOooO;->O00000oo:I'
printf '%s\n' "$b_card" | rg -Fq '0x7f130180'
printf '%s\n' "$b_card" | rg -Fq 'if-eq '
if printf '%s\n' "$b_card" | rg -Fq 'show_status_card'; then exit 1; fi
if printf '%s\n' "$b_card" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
printf '%s\n' "$b_card_div" | rg -Fq 'const/4 v0, 0x0'
if printf '%s\n' "$b_card_div" | rg -Fq 'Lo00OOO;->O000000o'; then exit 1; fi
# R09 Group D: ProfileLayout inner-screen alignment (D1) and HotSearchLayout glass top bar (D2).
feed_columns="$project_dir/adaptive/FeedColumns.java"
profile_layout="$project_dir/adaptive/ProfileLayout.java"
hot_search_layout="$project_dir/adaptive/HotSearchLayout.java"
profile_activity=smali/com/hengye/share/module/profile/PersonalHomepageActivity.smali
profile_toolbar=smali/com/hengye/share/ui/widget/toolbar/PersonalHomePageToolbarLayout.smali
hot_search_activity=smali/com/hengye/share/module/search/HotSearchActivity.smali
hot_search_insets=smali/com/hengye/share/module/search/HotSearchNavigationInsetsListener.smali
# D1: shared FeedColumns gutter helper, ProfileLayout hooks, avatar collapse hook, and FeedColumns overlap guard.
rg -Fq 'public static final int MIN_GUTTER_DP = 24, MAX_COLUMN_DP = 640;' "$feed_columns"
rg -Fq 'public static int contentGutter(View view,int availablePx,boolean wide)' "$feed_columns"
rg -Fq 'FeedColumns.contentGutter(' "$profile_layout"
rg -Fq 'FeedColumns.contains(' "$profile_layout"
rg -Fq 'FeedColumns.originalPadding(' "$profile_layout"
rg -Fq 'ProfileLayout;->install(Landroid/app/Activity;)V' "$profile_activity"
rg -Fq 'ProfileLayout;->onConfigurationChanged(Landroid/app/Activity;)V' "$profile_activity"
rg -Fq 'ProfileLayout;->avatarTranslationX(Landroid/view/View;F)F' "$profile_toolbar"
rg -Fq 'class com.hengye.share.ui.adaptive.ProfileLayout' "$project_dir/adaptive/r8.pro"
# D2: shared glass top-bar helper, HotSearchLayout hooks, glass_effect switch, B2 titleColor, and untouched insets listener.
rg -Fq 'static void updateTopBarGlass(' "$home"
rg -Fq 'HomeLayout.updateTopBarGlass(' "$hot_search_layout"
rg -Fq 'FeedColumns.contentGutter(' "$hot_search_layout"
rg -Fq 'FeedColumns.contains(' "$hot_search_layout"
rg -Fq '"glass_effect"' "$hot_search_layout"
rg -Fq 'BarColors.surface()' "$hot_search_layout"
rg -Fq 'HotSearchLayout;->install(Landroid/app/Activity;)V' "$hot_search_activity"
rg -Fq 'HotSearchLayout;->onConfigurationChanged(Landroid/app/Activity;)V' "$hot_search_activity"
rg -Fq 'HotSearchActivity;->applyTransparentNavigationBar()V' "$hot_search_activity"
rg -Fq 'HotSearchNavigationInsetsListener' "$hot_search_activity"
rg -Fq 'consumeSystemWindowInsets()' "$hot_search_insets"
rg -Fq 'BarColors;->titleColor(Landroid/view/View;I)I' smali/com/hengye/appbase/ui/widget/common/CommonToolBar.smali
rg -Fq 'class com.hengye.share.ui.adaptive.HotSearchLayout' "$project_dir/adaptive/r8.pro"
# R10 4.1.0-rc.3 Group A: NestedScrollView R8 fix (A1), feed scroll offset & transition (A2), outer search icon tint (A3), rail action spacing (A4).
# A1: unified AdaptiveWindow.isClass helper and dex-level verification that NestedScrollView checks are not folded by R8.
rg -Fq 'public static boolean isClass(View view, String className)' "$adaptive/AdaptiveWindow.java"
for cls_file in ProfileLayout SettingsSheet DetailLayout HomeFeed SettingsSearch SettingsSelection; do
    rg -Fq 'AdaptiveWindow.isClass(' "$adaptive/$cls_file.java"
done
if rg -q '"androidx\.[^"]+"\.equals\(' "$adaptive" -g '*.java'; then
    echo 'Direct androidx class-name string equals comparison found in adaptive/' >&2
    exit 1
fi
dexdump_bin="${BUILD_TOOLS_DIR:-}/dexdump.exe"
if [ ! -f "$dexdump_bin" ]; then
    dexdump_bin="${BUILD_TOOLS_DIR:-}/dexdump"
fi
if [ ! -f "$dexdump_bin" ]; then
    echo "dexdump not found (BUILD_TOOLS_DIR=${BUILD_TOOLS_DIR:-unset})" >&2
    exit 1
fi
python -I - "$dexdump_bin" <<'PY'
import re, subprocess, sys

dump = subprocess.check_output([sys.argv[1], "-d", "classes4.dex"], text=True, encoding="utf-8", errors="replace")

def class_block(desc):
    m = re.search(r"Class descriptor\s*:\s*'" + re.escape(desc) + r"'(.*?)(?=\nClass #|\Z)", dump, re.S)
    assert m, f"Missing class in classes4.dex: {desc}"
    return m.group(1)

for cls in (
    "Lcom/hengye/share/ui/adaptive/ProfileLayout;",
    "Lcom/hengye/share/ui/adaptive/SettingsSheet;",
):
    blk = class_block(cls)
    assert '"androidx.core.widget.NestedScrollView"' in blk, f"NestedScrollView string folded out of {cls}"
    assert "Lcom/hengye/share/ui/adaptive/AdaptiveWindow;.isClass:(Landroid/view/View;Ljava/lang/String;)Z" in blk, (
        f"AdaptiveWindow.isClass call missing in {cls}"
    )

aw_blk = class_block("Lcom/hengye/share/ui/adaptive/AdaptiveWindow;")
assert "isClass:(Landroid/view/View;Ljava/lang/String;)Z" in aw_blk, "AdaptiveWindow.isClass missing in dex"
assert "Ljava/lang/Class;.getName:()Ljava/lang/String;" in aw_blk, "Class.getName() missing in AdaptiveWindow"
PY
# A2: FeedScroll relative offset save + delayed paddingTop restore + ThemeTransition PixelCopy cross-fade.
test -s "$adaptive/FeedScroll.java"
test -s "$adaptive/ThemeTransition.java"
for fs_tok in 'public static int savedOffset(View item)' 'public static int computeSavedOffset(' \
        'public static void onRestoreScheduled(' 'static void onPaddingTopUpdated('; do
    rg -Fq -- "$fs_tok" "$adaptive/FeedScroll.java"
done
for tt_tok in 'public interface Host' 'FADE_DURATION_MS = 180L;' 'MAX_OVERLAY_MS = 1000L;' \
        'PixelCopy.request(' 'public static boolean intercept(' 'public static void onThemeApplied('; do
    rg -Fq -- "$tt_tok" "$adaptive/ThemeTransition.java"
done
rg -Fq 'FeedScroll.onPaddingTopUpdated(' "$adaptive/HomeFeed.java"
rg -Fq 'ThemeTransition.prepareBeforeTheme();' "$barcolors"
rg -Fq '.implements Lcom/hengye/share/ui/adaptive/ThemeTransition$Host;' "$status_act"
test "$(rg -Fc '.method public applyThemeChange(Ljava/lang/Object;)V' "$status_act")" -eq 1
sa_save_scroll=$(sed -n '/^\.method public oooOoO()V/,/^\.end method/p' "$status_act")
printf '%s\n' "$sa_save_scroll" | rg -Fq 'FeedScroll;->savedOffset(Landroid/view/View;)I'
if printf '%s\n' "$sa_save_scroll" | rg -Fq 'Landroid/view/View;->getTop()I'; then exit 1; fi
sa_theme_cb=$(sed -n '/^\.method public onThemeChange(LRy;)V/,/^\.end method/p' "$status_act")
printf '%s\n' "$sa_theme_cb" | rg -Fq 'ThemeTransition;->intercept(Landroid/app/Activity;Ljava/lang/Object;)Z'
test "$(printf '%s\n' "$sa_theme_cb" | rg -Fc 'ThemeTransition;->onThemeApplied(Landroid/app/Activity;)V')" -eq 2
te_restore=$(sed -n '/^\.method public O000000o(Loo00o00;Ljava\/lang\/Throwable;)V/,/^\.end method/p' smali/Te.1.smali)
printf '%s\n' "$te_restore" | rg -Fq 'FeedScroll;->onRestoreScheduled(Landroid/view/View;Ljava/lang/Object;II)V'
for r8_a2 in 'class com.hengye.share.ui.adaptive.FeedScroll' 'class com.hengye.share.ui.adaptive.ThemeTransition' 'interface com.hengye.share.ui.adaptive.ThemeTransition$Host'; do
    rg -Fq -- "$r8_a2" "$adaptive/r8.pro"
done
# A3: TopBar tints visible home menu icons & overflow after menu rebuild using pushed toolbar ink (not initial accent).
rg -Fq 'public static int homeMenuInk()' "$barcolors"
rg -Fq 'toolbarInkReady = true;' "$barcolors"
for tb_a3 in 'tintHomeMenu(activity, menu);' 'BarColors.homeMenuInk()' 'icon.mutate()' 'copy.setTint(ink)'; do
    rg -Fq -- "$tb_a3" "$adaptive/TopBar.java"
done
# A4: HomeLayout tightened rail action button geometry (48x42dp, 2dp inner gap, 10dp avatar gap -> 44dp centers).
for hl_r10 in 'RAIL_ACTION_WIDTH_DP = 48;' 'RAIL_ACTION_HEIGHT_DP = 42;' 'RAIL_ACTION_GAP_DP = 2;' 'RAIL_ACTION_AVATAR_GAP_DP = 10;'; do
    rg -Fq -- "$hl_r10" "$home"
done
# R10 4.1.0-rc.3 Group B: publish avatar tint guard (B1), responsive EmoticonPicker (B2), inner-screen GridGalleryEditorView (B3).
# B1 (updated by R11 C1): CommonToolBar tint sites guard against bitmap/avatar drawables; StatusPublishActivity restores back arrow which is tinted like other secondary pages; Lf.1.smali untouched.
for bc_b1 in \
        'public static boolean isBitmapDrawable(Drawable drawable)' \
        'public static boolean shouldTintNavIconForPage(String page, boolean isBitmap)' \
        'public static boolean shouldTintToolbarIcon(View bar, Drawable drawable)' \
        'TopBar.isAvatarDrawable(drawable) || isBitmapDrawable(drawable)'; do
    rg -Fq -- "$bc_b1" "$barcolors"
done
ctb_o00000o=$(sed -n '/^\.method public O00000o(I)V/,/^\.end method/p' "$common/CommonToolBar.smali")
printf '%s\n' "$ctb_o00000o" | rg -Fq 'BarColors;->shouldTintToolbarIcon(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Z'
ctb_o00000o0=$(sed -n '/^\.method public O00000o0(I)V/,/^\.end method/p' "$common/CommonToolBar.smali")
printf '%s\n' "$ctb_o00000o0" | rg -Fq 'BarColors;->shouldTintToolbarIcon(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Z'
# B2: EmoticonLayout responsive width-driven grid + EmoticonPicker onSizeChanged/configureGrid/bindCell hooks.
emo_layout="$adaptive/EmoticonLayout.java"
emo_picker=smali/com/hengye/share/ui/widget/emoticon/EmoticonPicker.smali
emo_pager='smali/com/hengye/share/ui/widget/emoticon/EmoticonPicker$O00000Oo.smali'
emo_cell='smali/com/hengye/share/ui/widget/emoticon/EmoticonPicker$O000000o.smali'
test -s "$emo_layout"
for el_tok in 'SIDE_PADDING_DP = 8;' 'MIN_CELL_DP = 48;' 'ICON_SIZE_DP = 30;' \
        'public static Metrics compute(' 'public static int[] sync(' \
        'public static void configureGrid(' 'public static void bindCell('; do
    rg -Fq -- "$el_tok" "$emo_layout"
done
emo_size=$(sed -n '/^\.method protected onSizeChanged(IIII)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_size" | rg -Fq 'EmoticonPicker;->syncEmoticonLayout(I)V'
emo_sync=$(sed -n '/^\.method public syncEmoticonLayout(I)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_sync" | rg -Fq 'EmoticonLayout;->sync(Landroid/view/View;Landroid/view/ViewGroup;Landroid/view/ViewGroup;I)[I'
rg -Fq 'EmoticonLayout;->configureGrid(Landroid/view/View;Landroid/widget/GridView;)V' "$emo_pager"
rg -Fq 'EmoticonLayout;->bindCell(Landroid/view/View;Landroid/widget/ImageView;)V' "$emo_cell"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.EmoticonLayout { *; }' "$adaptive/r8.pro"
# B3: PublishLayout inner-screen responsive grid + 8dp corners + circular delete badge, outer screen keeps 3 cols.
pub_layout="$adaptive/PublishLayout.java"
gallery_editor=smali/com/hengye/share/ui/widget/image/GridGalleryEditorView.smali
gallery_vh='smali/com/hengye/share/ui/widget/image/GridGalleryEditorView$O000000o$O000000o.smali'
test -s "$pub_layout"
for pl_tok in 'OUTER_COLUMNS = 3;' 'INNER_MIN_TILE_DP = 96;' 'INNER_MAX_TILE_DP = 120;' \
        'INNER_CORNER_DP = 8;' 'INNER_DELETE_BADGE_DP = 22;' 'INNER_DELETE_TOUCH_DP = 36;' \
        'public static GridSpec computeGrid(' 'public static int[] syncGrid(' \
        'public static void stylePhotoItem(' 'public static void styleAddTile('; do
    rg -Fq -- "$pl_tok" "$pub_layout"
done
ge_size=$(sed -n '/^\.method public onSizeChanged(IIII)V/,/^\.end method/p' "$gallery_editor")
printf '%s\n' "$ge_size" | rg -Fq 'GridGalleryEditorView;->syncAdaptiveGrid(I)V'
ge_sync=$(sed -n '/^\.method public syncAdaptiveGrid(I)V/,/^\.end method/p' "$gallery_editor")
printf '%s\n' "$ge_sync" | rg -Fq 'PublishLayout;->syncGrid(Landroid/view/ViewGroup;Landroid/view/View;IZ)[I'
rg -Fq 'PublishLayout;->styleAddTile(Landroid/view/View;Landroid/view/View;)V' "$gallery_editor"
rg -Fq 'PublishLayout;->stylePhotoItem(Landroid/view/View;Landroid/view/View;Landroid/view/View;Z)V' "$gallery_vh"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.PublishLayout { *; }' "$adaptive/r8.pro"
# R10 4.1.0-rc.3 Group C: PersonalHomepage frosted top bar (C1), circular cover buttons (C2),
# ActionMenuPresenter glass popup (C3), timeline FAB removal (C4), Weibo filter spacing (C5).
profile_top_bar="$adaptive/ProfileTopBar.java"
glass_menu="$adaptive/GlassMenuPopup.java"
test -s "$profile_top_bar"
test -s "$glass_menu"
# C1/C2: ProfileTopBar modes, cached cover blur, fade-in, circular cover buttons, TopicHomePage untouched, no titleColor in PersonalHomePageToolbarLayout.
for ptb_tok in 'MODE_BLURRED_COVER = 1;' 'MODE_DARK_FROST = 2;' 'MODE_LEGACY_LIGHT = 3;' 'MODE_LEGACY_DARK = 4;' \
        'FADE_START_FRACTION = 0.75f;' 'CIRCLE_DIAMETER_DP = 38;' \
        'public static int resolveMode(' 'public static float frostedAlpha(' 'public static float circleAlpha(' \
        'public static int statusBarScrimColor(' 'public static boolean shouldUseLegacyScrim(' \
        'public static int moreIconColor(' 'AdaptiveWindow.isClass(child, "androidx.appcompat.widget.ActionMenuView")'; do
    rg -Fq -- "$ptb_tok" "$profile_top_bar"
done
rg -Fq 'ProfileTopBar.isPersonalHomepage(a)' "$barcolors"
rg -Fq 'ProfileTopBar.handleCover(bar, fraction, openInk)' "$barcolors"
rg -Fq 'ProfileTopBar;->statusBarScrimColor(Landroid/view/View;I)I' "$profile_toolbar"
rg -Fq 'ProfileTopBar;->shouldUseLegacyScrim(Landroid/view/View;)Z' "$profile_toolbar"
rg -Fq 'ProfileTopBar;->moreIconColor(Landroid/view/View;FI)I' "$profile_toolbar"
rg -Fq 'BarColors;->cover(Landroid/view/View;FI)V' "$profile_toolbar"
if rg -Fq 'ProfileTopBar' smali/com/hengye/share/ui/widget/toolbar/TopicHomePageToolbarLayout.smali; then exit 1; fi
if rg -Fq 'titleColor' "$profile_toolbar"; then exit 1; fi
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.ProfileTopBar { *; }' "$adaptive/r8.pro"
# C3: ActionMenuPresenter hooks are on its submenu and overflow helpers, never AppCompatPopupWindow (O00o00OO.4).
for gm_tok in 'CORNER_RADIUS_DP = 16;' 'EDGE_MARGIN_DP = 8;' \
        'public static int[] resolveColors(' 'public static int rightAlignedHorizontalOffset(' \
        'public static void beforeShow(Object helper)' 'public static void afterShow(Object helper)' \
        'BarColors.foreground()' 'BarColors.secondary()' 'setClipToOutline(true)'; do
    rg -Fq -- "$gm_tok" "$glass_menu"
done
for menu_helper in 'smali/O00OooO0$O000000o.smali' 'smali/O00OooO0$O00000oO.2.smali'; do
    mh_show=$(sed -n '/^\.method public O00000o()Z/,/^\.end method/p' "$menu_helper")
    printf '%s\n' "$mh_show" | rg -Fq 'GlassMenuPopup;->beforeShow(Ljava/lang/Object;)V'
    printf '%s\n' "$mh_show" | rg -Fq 'invoke-super {p0}, LO00Oo;->O00000o()Z'
    printf '%s\n' "$mh_show" | rg -Fq 'GlassMenuPopup;->afterShow(Ljava/lang/Object;)V'
done
if rg -Fq 'GlassMenuPopup' smali/O00o00OO.4.smali; then exit 1; fi
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.GlassMenuPopup { *; }' "$adaptive/r8.pro"
# C4: PersonalHomepageActivity skips timeline FAB creation; legacy helper classes and menu kept intact.
prof_bind=$(sed -n '/^\.method public final O00000Oo(Loo00o0o;)V/,/^\.end method/p' "$profile_activity")
if printf '%s\n' "$prof_bind" | rg -Fq 'new-instance v0, Lcom/hengye/share/ui/widget/fab/AnimatedFloatingActionButton;'; then exit 1; fi
if printf '%s\n' "$prof_bind" | rg -Fq '0x7f0a0218'; then exit 1; fi
test -s smali/oOo000O0.2.smali
test -s smali/OOO000.smali
test -s res/menu/y.xml
# C5: gy.xml uses 4dp top/bottom padding and >=36dp minHeight; ProfileLayout offsets @dimen/e9 only when filter header present.
rg -Fq 'android:paddingTop="4.0dip"' res/layout/gy.xml
rg -Fq 'android:paddingBottom="4.0dip"' res/layout/gy.xml
rg -Fq 'android:minHeight="36.0dip"' res/layout/gy.xml
rg -Fq 'public static int adjustedWeiboListTopPadding(' "$profile_layout"
rg -Fq 'AdaptiveWindow.id(coordinator, "px")' "$profile_layout"
# R10 4.1.0-rc.3 Group D: outer-screen compact feed (D1), draft icons/delete confirm/clear menu (D2), inner-screen following column (D3).
# D1: outer-screen compact density constants, FeedRow dynamic card inset & StaticLayout sync, Sy width/inset outlets.
for fc_d1 in \
        'INNER_BODY_INSET_DP = 16;' \
        'OUTER_BODY_INSET_DP = 8;' \
        'OUTER_FLAT_BODY_INSET_DP = 12;' \
        'INNER_CARD_INSET_H_DP = 12;' \
        'OUTER_CARD_INSET_H_DP = 4;' \
        'INNER_CARD_INSET_V_DP = 6;' \
        'OUTER_CARD_INSET_V_DP = 4;' \
        'public static boolean isCompactOuter(int swDp)' \
        'public static int[] resolveSyDimensions(' \
        'public static Rect cardInsetRect(' \
        'public static int measureSyStaticLayoutWidth('; do
    rg -Fq -- "$fc_d1" "$feed_columns"
done
rg -Fq 'void applyFeedPadding(boolean compactOuter)' "$adaptive/QuoteBlock.java"
for fr_d1 in 'implements AdaptiveWindow.Listener' 'syncCardInset(' 'syncShareTextLayout(' 'applyFeedPadding(compactOuter)'; do
    rg -Fq -- "$fr_d1" "$adaptive/FeedRow.java"
done
sy_ctx=$(sed -n '/^\.method public O000000o(Landroid\/content\/Context;)V/,/^\.end method/p' smali/Sy.smali)
printf '%s\n' "$sy_ctx" | rg -Fq 'FeedColumns;->resolveSyDimensions(Landroid/content/Context;II)[I'
sy_card=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;)V/,/^\.end method/p' smali/Sy.smali)
printf '%s\n' "$sy_card" | rg -Fq 'FeedColumns;->cardInsetRect(Landroid/view/View;Landroid/graphics/Rect;)Landroid/graphics/Rect;'
sy_layout=$(sed -n '/^\.method public O00000o0(Landroid\/text\/Spanned;Z)Landroid\/text\/StaticLayout;/,/^\.end method/p' smali/Sy.smali)
printf '%s\n' "$sy_layout" | rg -Fq 'FeedColumns;->measureSyStaticLayoutWidth(IIIFZ)I'
# D2: draft-only FeedRow.enableDraft, w.xml text-only "清空", single-item & long-press delete confirmation.
rg -Fq 'public static void enableDraft(View view)' "$adaptive/FeedRow.java"
rg -Fq 'DRAFT_ICON_DP = 20;' "$adaptive/FeedRow.java"
rg -Fq 'FeedRow;->enableDraft(Landroid/view/View;)V' smali/ooOooOo0.45.smali
if rg -Fq 'FeedRow;->enableDraft' smali/Qe.1.smali smali/lq.1.smali; then exit 1; fi
rg -Fq 'android:title="清空"' res/menu/w.xml
if rg -Fq 'android:icon' res/menu/w.xml; then exit 1; fi
draft_click=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;I)V/,/^\.end method/p' smali/ooOooO0o.44.smali)
printf '%s\n' "$draft_click" | rg -Fq '0x7f0a0335'
printf '%s\n' "$draft_click" | rg -Fq 'StatusDraftActivity;->O00000Oo(Lcom/hengye/share/module/draft/StatusDraftActivity;)Landroid/app/Dialog;'
draft_confirm=$(sed -n '/^\.method public static synthetic O00000Oo(Lcom\/hengye\/share\/module\/draft\/StatusDraftActivity;)Landroid\/app\/Dialog;/,/^\.end method/p' smali/com/hengye/share/module/draft/StatusDraftActivity.smali)
printf '%s\n' "$draft_confirm" | rg -Fq '\u5220\u9664\u8fd9\u6761\u8349\u7a3f\uff1f'
printf '%s\n' "$draft_confirm" | rg -Fq '\u53d6\u6d88'
printf '%s\n' "$draft_confirm" | rg -Fq '\u5220\u9664'
# D3: FollowingLayout reuses FeedColumns.contentGutter, uses AdaptiveWindow.isClass, hooked in MyFriendActivity.
following_layout="$adaptive/FollowingLayout.java"
my_friend_act=smali/com/hengye/share/module/profile/myfriend/MyFriendActivity.smali
test -s "$following_layout"
for fl_d3 in 'FeedColumns.contentGutter(' 'FeedColumns.contains(' 'FeedColumns.originalPadding(' \
        'AdaptiveWindow.isClass(view, AdaptiveWindow.CLASS_RECYCLER_VIEW)' \
        'public static void install(Activity activity)' \
        'public static void onConfigurationChanged(Activity activity)'; do
    rg -Fq -- "$fl_d3" "$following_layout"
done
mf_create=$(sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$my_friend_act")
printf '%s\n' "$mf_create" | rg -Fq 'FollowingLayout;->install(Landroid/app/Activity;)V'
mf_cfg=$(sed -n '/^\.method public onConfigurationChanged(Landroid\/content\/res\/Configuration;)V/,/^\.end method/p' "$my_friend_act")
printf '%s\n' "$mf_cfg" | rg -Fq 'FollowingLayout;->onConfigurationChanged(Landroid/app/Activity;)V'
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.FollowingLayout { *; }' "$adaptive/r8.pro"
# R10 4.1.0-rc.3 Group E (#67): inner-screen publish bottom rounded sheets (Matisse, @, #, emoticon).
publish_sheet="$adaptive/PublishSheet.java"
at_user_act=smali/com/hengye/share/module/publish/AtUserActivity.smali
hot_page_act=smali/com/hengye/share/module/hotpage/HotPageActivity.smali
matisse_act=smali_classes2/com/zhihu/matisse/ui/MatisseActivity.smali
test -s "$publish_sheet"
for ps_tok in \
        'EXTRA_FROM_PUBLISH = "fold_publish_sheet"' \
        'MAX_WIDTH_DP = 640;' \
        'CORNER_RADIUS_DP = SettingsSheet.CORNER_RADIUS_DP;' \
        'DIM_COLOR = SettingsSheet.DIM_COLOR;' \
        'ACTIVITY_HEIGHT_RATIO = 0.75f;' \
        'EMOTICON_HEIGHT_DP = 380;' \
        'public static boolean shouldUseSheet(int swDp, boolean fromPublish)' \
        'public static Intent tagPickerIntent(Activity host, Intent intent)' \
        'public static Intent createHotPageIntent(Activity host)' \
        'public static void installActivity(Activity activity)' \
        'public static boolean toggleEmoticon(Activity activity, View picker, EditText editText, boolean quick)' \
        'public static boolean handleActivityBack(Activity activity)' \
        'public static boolean interceptFinish(Activity activity)' \
        'SettingsSheet.isScrollableList(' \
        'SettingsSheet.shouldDismissDrag('; do
    rg -Fq -- "$ps_tok" "$publish_sheet"
done
if rg -q '"androidx\.[^"]*"\.equals' "$publish_sheet"; then exit 1; fi
sed -n '/^-keep class com\.hengye\.share\.ui\.adaptive\.PublishSheet {$/,/^}/p' "$adaptive/r8.pro" |
    rg -Fq 'public static boolean toggleEmoticon(android.app.Activity, android.view.View, android.widget.EditText, boolean);'
rg -Fq 'if (PublishSheet.isSheetActive(activity)) return true;' "$settings_sheet"
# Publish page launch hooks: @ button, typing @, # button, startActivityForResult (Matisse 0xb), emoticon toggle (outer fallback intact).
pub_at_typed=$(sed -n '/^\.method public static synthetic O000000o(Lcom\/hengye\/share\/module\/publish\/StatusPublishActivity;Z)V/,/^\.end method/p' "$publish")
printf '%s\n' "$pub_at_typed" | rg -Fq 'PublishSheet;->tagPickerIntent(Landroid/app/Activity;Landroid/content/Intent;)Landroid/content/Intent;'
pub_click=$(sed -n '/^\.method public onClick(Landroid\/view\/View;)V/,/^\.end method/p' "$publish")
printf '%s\n' "$pub_click" | rg -Fq 'PublishSheet;->tagPickerIntent(Landroid/app/Activity;Landroid/content/Intent;)Landroid/content/Intent;'
printf '%s\n' "$pub_click" | rg -Fq 'PublishSheet;->createHotPageIntent(Landroid/app/Activity;)Landroid/content/Intent;'
printf '%s\n' "$pub_click" | sed -n '/const v2, 0x7f0a00fc/,/^    :cond_2/p' | awk '
    /if-ne p1, v2, :cond_2/ { button = NR }
    /iget-boolean v4, p0, Lcom\/hengye\/share\/module\/publish\/StatusPublishActivity;->O000O0Oo:Z/ { quick = NR }
    /invoke-static \{p0, p1, v2, v4\}, Lcom\/hengye\/share\/ui\/adaptive\/PublishSheet;->toggleEmoticon\(Landroid\/app\/Activity;Landroid\/view\/View;Landroid\/widget\/EditText;Z\)Z/ { hook = NR }
    /move-result v2/ { handled = NR }
    /if-nez v2, :cond_emo_sheet_done/ { skip = NR }
    /EmoticonPicker;->O0000O0o\(\)V/ { original = NR }
    /^    :cond_emo_sheet_done/ { done = NR }
    END { exit !(button && button < quick && quick < hook && hook < handled && handled < skip && skip < original && original < done) }'
printf '%s\n' "$pub_click" | rg -Fq 'PublishSheet;->dismissEmoticonIfOpen(Landroid/app/Activity;)Z'
printf '%s\n' "$pub_click" | rg -Fq 'EmoticonPicker;->O000000o(Z)V'
pub_sar=$(sed -n '/^\.method public startActivityForResult(Landroid\/content\/Intent;ILandroid\/os\/Bundle;)V/,/^\.end method/p' "$publish")
printf '%s\n' "$pub_sar" | rg -Fq 'PublishSheet;->tagPickerIntent(Landroid/app/Activity;Landroid/content/Intent;I)V'
printf '%s\n' "$pub_sar" | rg -Fq 'PublishSheet;->suppressLegacyOpenTransition(Landroid/app/Activity;Landroid/content/Intent;)V'
pub_back=$(sed -n '/^\.method public O000Oo0o()V/,/^\.end method/p' "$publish")
printf '%s\n' "$pub_back" | rg -Fq 'PublishSheet;->handleEmoticonBack(Landroid/app/Activity;)Z'
rg -Fq 'PublishSheet;->onPublishConfigChanged(Landroid/app/Activity;)V' "$publish"
rg -Fq 'PublishSheet;->onPublishDestroy(Landroid/app/Activity;)V' "$publish"
if rg -Fq '.method public onBackPressed()V' "$publish"; then exit 1; fi
# AtUserActivity & HotPageActivity hooks (never override final LoOo0Oo0O.onBackPressed).
for sheet_act in "$at_user_act" "$hot_page_act"; do
    if rg -Fq '.method public onBackPressed()V' "$sheet_act"; then exit 1; fi
    for sa_e in \
            'PublishSheet;->installActivity(Landroid/app/Activity;)V' \
            'PublishSheet;->handleActivityBack(Landroid/app/Activity;)Z' \
            'PublishSheet;->interceptFinish(Landroid/app/Activity;)Z' \
            'PublishSheet;->interceptCloseTransition(Landroid/app/Activity;)Z' \
            'PublishSheet;->applyActivityStatusBar(Landroid/app/Activity;)Z' \
            'PublishSheet;->shouldUseActivitySheet(Landroid/app/Activity;)Z' \
            'PublishSheet;->onActivityResume(Landroid/app/Activity;)V' \
            'PublishSheet;->onActivityConfigChanged(Landroid/app/Activity;)V' \
            'PublishSheet;->onActivityDestroy(Landroid/app/Activity;)V'; do
        rg -Fq -- "$sa_e" "$sheet_act"
    done
done
# Other AtUserActivity callers must NOT tag fold_publish_sheet.
if rg -q 'PublishSheet|fold_publish_sheet' \
        smali/Bc.1.smali smali/Ec.1.smali smali/OOo0O.2.smali smali/Oo00oO.6.smali \
        smali/ew.1.smali smali/ooO0oOOO.40.smali smali/ooOO0.12.smali smali/ooOOOO0O.33.smali \
        smali_classes2/Jda.smali smali_classes2/ada.2.smali smali_classes2/aea.1.smali; then exit 1; fi
# MatisseActivity hooks; sub-pages remain full-screen without PublishSheet or FoldSettingsTheme.
for mat_e in \
        'PublishSheet;->installActivity(Landroid/app/Activity;)V' \
        'PublishSheet;->handleActivityBack(Landroid/app/Activity;)Z' \
        'PublishSheet;->interceptFinish(Landroid/app/Activity;)Z' \
        'PublishSheet;->afterSuperFinish(Landroid/app/Activity;)V' \
        'PublishSheet;->onActivityResume(Landroid/app/Activity;)V' \
        'PublishSheet;->onActivityConfigChanged(Landroid/app/Activity;)V' \
        'PublishSheet;->onActivityDestroy(Landroid/app/Activity;)V'; do
    rg -Fq -- "$mat_e" "$matisse_act"
done
if rg -q 'PublishSheet|fold_publish_sheet' smali_classes2/com/zhihu/matisse/internal/ui/AlbumPreviewActivity.smali smali_classes2/com/zhihu/matisse/internal/ui/SelectedPreviewActivity.smali; then exit 1; fi
rg -q 'MatisseActivity".*android:theme="@style/FoldSettingsTheme"' AndroidManifest.xml
rg -q 'AtUserActivity".*android:theme="@style/FoldSettingsTheme"' AndroidManifest.xml
rg -q 'HotPageActivity".*android:theme="@style/FoldSettingsTheme"' AndroidManifest.xml
if rg -q 'AlbumPreviewActivity".*FoldSettingsTheme|SelectedPreviewActivity".*FoldSettingsTheme|UCropActivity".*FoldSettingsTheme' AndroidManifest.xml; then exit 1; fi
# Protected files remain clean of PublishSheet hooks.
if rg -q 'PublishSheet|fold_publish_sheet' smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi
# R10 4.1.0-rc.3 Group F: pre-delivery fixes for Matisse back race (F1), emoticon back proxy (F2), inline comment width (F3), FollowingLayout outer restore (F4).
# F1: handleActivityBack returns early without overwriting result when sheet is closing or finishBypass.
ps_back=$(sed -n '/public static boolean handleActivityBack(/,/^    }/p' "$publish_sheet")
printf '%s\n' "$ps_back" | rg -Fq 'if (sheet.closing || sheet.finishBypass) return true;'
# F2: legacy back proxy handles Object.class methods (equals/hashCode/toString) and unregisters by identity.
for ps_f2 in \
        'm.getDeclaringClass() == Object.class' \
        'handleProxyObjectMethod(' \
        'System.identityHashCode(proxy)' \
        'legacyBackList.get(i) == legacyBackProxy'; do
    rg -Fq -- "$ps_f2" "$publish_sheet"
done
# F3: FeedRow deducts child margin & padding for body text, quoteText, and inline comment children.
for fr_f3 in \
        'public static int childContentWidth(' \
        'syncShareTextLayout(text, childContentWidth(contentWidth, text));' \
        'syncShareTextLayout(quoteText, childContentWidth(quoteAvail, quoteText));' \
        'syncShareTextLayout(commentChild, childContentWidth(commentAvail, commentChild));'; do
    rg -Fq -- "$fr_f3" "$adaptive/FeedRow.java"
done
# F4: FollowingLayout caches/restores original AppBar background and list clipToPadding on outer screen.
for fl_f4 in \
        'baseAppBarBackground' \
        'appBar.setBackground(baseAppBarBackground);' \
        'baseClipToPadding' \
        'public static boolean targetClipToPadding('; do
    rg -Fq -- "$fl_f4" "$following_layout"
done
if rg -Fq 'appBar.setBackground(null);' "$following_layout"; then exit 1; fi
# R11 4.1.0-rc.4 Group A: publish fold/unfold reset (A1, #94/#95) and EmoticonLayout stale measure fix (A2, #94).
publish_fold="$adaptive/PublishFold.java"
test -s "$publish_fold"
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.PublishFold { *; }' "$adaptive/r8.pro"
# A1: EmoticonPicker.O000000o(ZZ) records original LP before locking height; softInput recorded before mode=3; original O0000OOo kept intact and clears lock.
emo_lock_zz=$(sed -n '/^\.method public final O000000o(ZZ)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_lock_zz" | awk '
    /PublishFold;->beforePickerLock\(Landroid\/view\/View;Landroid\/app\/Activity;Landroid\/view\/View;\)V/ {hook=NR}
    /iput .*, Landroid\/widget\/LinearLayout\$LayoutParams;->height:I/ {lock_h=NR}
    END {exit !(hook && lock_h && hook < lock_h)}'
emo_show=$(sed -n '/^\.method public O00000o0(Z)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_show" | awk '
    /PublishFold;->beforePickerSoftInputLock\(Landroid\/view\/View;Landroid\/app\/Activity;\)V/ {hook=NR}
    /Landroid\/view\/Window;->setSoftInputMode\(I\)V/ {set_mode=NR}
    END {exit !(hook && set_mode && hook < set_mode)}'
printf '%s\n' "$emo_show" | rg -Fq 'PublishFold;->on100msPickerShowScheduled(Landroid/view/View;Landroid/app/Activity;Landroid/view/View;Ljava/lang/Runnable;)V'
emo_restore=$(sed -n '/^\.method public final O000000o()V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_restore" | rg -Fq 'PublishFold;->afterPickerRestoreSoftInput(Landroid/view/View;Landroid/app/Activity;)V'
emo_unlock=$(sed -n '/^\.method public O0000OOo()V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_unlock" | rg -Fq 'PublishFold;->afterPickerUnlock(Landroid/view/View;Landroid/app/Activity;)V'
if printf '%s\n' "$emo_unlock" | rg -Fq 'LayoutParams;->height:I'; then exit 1; fi
emo_hide_z=$(sed -n '/^\.method public O000000o(Z)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_hide_z" | rg -Fq 'PublishFold;->on200msUnlockScheduled(Landroid/view/View;Landroid/app/Activity;Landroid/view/View;Ljava/lang/Runnable;)V'
emo_bind_lock=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;I)V/,/^\.end method/p' "$emo_picker")
printf '%s\n' "$emo_bind_lock" | rg -Fq 'PublishFold;->onContainerLockBound(Landroid/view/View;Landroid/app/Activity;Landroid/view/View;I)V'
# A1: onPublishConfigChanged routes to the existing PublishFold screen-switch reset.
ps_cfg=$(sed -n '/public static void onPublishConfigChanged(/,/^    }/p' "$publish_sheet")
printf '%s\n' "$ps_cfg" | rg -Fq 'PublishFold.onPublishConfigChanged(activity);'
pf_switch=$(sed -n '/static void checkAndHandleScreenSwitch(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_switch" | awk '
    /shouldResetForScreenSwitch\(/ {gate=NR}
    /resetForScreenSwitch\(activity, state, nextUseRail\);/ {reset=NR}
    END {exit !(gate && reset && gate < reset)}'
pf_is_pub=$(sed -n '/public static boolean isPublishActivity(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_is_pub" | rg -Fq 'AdaptiveWindow.isClassName(activity.getClass(), STATUS_PUBLISH_ACTIVITY_CLASS)'
pf_reset=$(sed -n '/private static void resetForScreenSwitch(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_reset" | rg -Fq 'attrs.softInputMode = state.lock.origSoftInputMode;'
printf '%s\n' "$pf_reset" | rg -Fq 'window.setAttributes(attrs);'
printf '%s\n' "$pf_reset" | rg -Fq 'actualSoft=0x'
pf_log=$(sed -n '/static void logState(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_log" | awk '
    /Build\.VERSION\.SDK_INT >= 23/ {guard=NR}
    /decor\.getRootWindowInsets\(\)/ {call=NR}
    END {exit !(guard && call && guard < call)}'
pf_ensure=$(sed -n '/private static PublishState ensureState(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_ensure" | rg -Fq 'if (state.contentLayoutListener == null)'
printf '%s\n' "$pf_ensure" | rg -Fq 'content.addOnLayoutChangeListener(listener);'
printf '%s\n' "$pf_ensure" | rg -Fq 'checkAndHandleScreenSwitch(a, "layout");'
pf_destroy=$(sed -n '/public static void onPublishDestroy(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_destroy" | rg -Fq 'host.removeOnLayoutChangeListener(state.contentLayoutListener);'
for pf_tok in \
        'LOG_TAG = "ShareFold"' \
        'shouldResetForScreenSwitch(' \
        'AdaptiveWindow.useRail(swDp)' \
        'resetForScreenSwitch(' \
        'computeLockMinimumHeight(' \
        'resetPickerTransform(' \
        'picker.setTranslationX(0f);' \
        'picker.setTranslationY(0f);' \
        'picker.setAlpha(1f);' \
        'ArrayList<PendingCallback> pending100Shows' \
        'state.pending100Shows.clear();' \
        '"cfg_switch"' \
        '"reset_before"' \
        '"reset_after"' \
        '"activity_result"' \
        '"cb_100ms_result"' \
        '"cb_200ms"'; do
    rg -Fq -- "$pf_tok" "$publish_fold"
done
pf_scheduled=$(sed -n '/public static void on100msPickerShowScheduled(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_scheduled" | rg -Fq 'long now = SystemClock.uptimeMillis();'
printf '%s\n' "$pf_scheduled" | rg -Fq 'removeDuePickerShows(state, now - PICKER_SHOW_EXPIRY_MS);'
printf '%s\n' "$pf_scheduled" | rg -Fq 'new PendingCallback(editText, showRunnable, now + PICKER_SHOW_DELAY_MS)'
pf_visible=$(sed -n '/public static void onPickerVisibilityChanged(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_visible" | rg -Fq 'visibility == View.VISIBLE && removeDuePickerShows(state, SystemClock.uptimeMillis())'
if printf '%s\n' "$pf_visible" | rg -q 'pending100Shows[.]clear\('; then exit 1; fi
pf_prune=$(sed -n '/private static boolean removeDuePickerShows(/,/^    }/p' "$publish_fold")
printf '%s\n' "$pf_prune" | rg -Fq 'isPickerShowDue(state.pending100Shows.get(i).expectedUptime, cutoffUptime)'
printf '%s\n' "$pf_prune" | rg -Fq 'state.pending100Shows.remove(i);'
if printf '%s\n' "$pf_prune" | rg -q 'pending100Shows[.]clear\('; then exit 1; fi
sed -n '/private static void cancelPendingCallbacks(/,/^    }/p' "$publish_fold" |
    rg -Fq 'state.pending100Shows.clear();'
ps_open=$(sed -n '/void open(View pickerView, EditText targetEdit)/,/^        }/p' "$publish_sheet")
printf '%s\n' "$ps_open" | rg -Fq 'inlineParent.setLayoutTransition(null);'
printf '%s\n' "$ps_open" | rg -Fq 'PublishFold.resetPickerTransform(pickerView);'
ps_first=$(sed -n '/private void scheduleFirstFrameLog(/,/^        }/p' "$publish_sheet")
printf '%s\n' "$ps_first" | rg -Fq 'final ViewTreeObserver registeredVto = root.getViewTreeObserver();'
printf '%s\n' "$ps_first" | rg -Fq 'registeredVto.removeOnPreDrawListener(pd);'
printf '%s\n' "$ps_first" | rg -Fq 'onViewDetachedFromWindow('
printf '%s\n' "$ps_first" | rg -Fq '!open || host == null || targetPicker.getParent() != host'
rg -Fq '"emo_sheet_first_frame"' "$publish_sheet"
rg -Fq '"cb_80ms"' "$publish_sheet"
# A1: StatusPublishActivity adds only call sites in existing onActivityResult (no new method overrides; method count stays 78).
pub_ar=$(sed -n '/^\.method public onActivityResult(IILandroid\/content\/Intent;)V/,/^\.end method/p' "$publish")
printf '%s\n' "$pub_ar" | rg -Fq 'PublishFold;->onActivityResult(Landroid/app/Activity;II)V'
test "$(printf '%s\n' "$pub_ar" | rg -Fc 'PublishFold;->scheduleResultKeyboard(Landroid/app/Activity;Landroid/view/View;)V')" -eq 3
if rg -Fq '.method public onBackPressed()V' "$publish"; then exit 1; fi
test "$(rg -Fc '.method public onConfigurationChanged(Landroid/content/res/Configuration;)V' "$publish")" -eq 1
test "$(rg -c '^\.method ' "$publish")" -eq 78
# A2: EmoticonLayout forces child/grid relayout on sync, compares density in cache, detaches preDraw from saved observer, and logs ShareFold diagnostics.
el_sync=$(sed -n '/public static int\[\] sync(/,/^    }/p' "$emo_layout")
printf '%s\n' "$el_sync" | rg -Fq 'applyCell((ImageView) cell, m, grid, true);'
printf '%s\n' "$el_sync" | rg -Fq 'cell.forceLayout();'
printf '%s\n' "$el_sync" | rg -Fq 'grid.forceLayout();'
el_predraw=$(sed -n '/private static void armPreDrawLog(/,/^    }/p' "$emo_layout")
printf '%s\n' "$el_predraw" | rg -Fq 'final ViewTreeObserver registeredVto = grid.getViewTreeObserver();'
printf '%s\n' "$el_predraw" | rg -Fq 'registeredVto.removeOnPreDrawListener(pd);'
printf '%s\n' "$el_predraw" | rg -Fq 'onViewDetachedFromWindow('
for el_r11 in \
        'LOG_TAG = "ShareFold"' \
        'public final float density;' \
        'public static boolean cacheMatches(' \
        'Float.floatToIntBits(cached.density)' \
        'public static int effectiveColumnWidth(' \
        'cell.forceLayout();' \
        'grid.forceLayout();' \
        'forceRelayoutGrid(' \
        'public static void afterBindCell(' \
        '"emo_onSizeChanged"' \
        '"emo_configureGrid"' \
        '"emo_bindCell"' \
        '"emo_preDraw"'; do
    rg -Fq -- "$el_r11" "$emo_layout"
done
rg -Fq 'EmoticonLayout;->afterBindCell(Landroid/view/View;Landroid/view/ViewGroup;Landroid/widget/ImageView;IZ)V' "$emo_cell"
# Protected files and pro/premium checks remain intact.
if rg -q 'PublishFold|afterBindCell' smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi
test "$(rg -Fc 'L_b;->O000o00()Z' smali/Kk.smali)" -eq 2
test "$(rg -Fc 'L_b;->O000o00()Z' "$publish")" -ge 1
rg -Fq 'L_b;->O000o00()Z' smali/oooO0Ooo.51.smali
# R11 4.1.0-rc.4 Group B: multi-tab SearchLayout AppBarLayout @id/do (B1, #88), ProfileTopBar circle center (B2, #80) & backdrop status bar (B3, #81).
search_layout="$adaptive/SearchLayout.java"
for sl_r11 in \
        'APP_BAR_CLASS = "com.google.android.material.appbar.AppBarLayout"' \
        'AdaptiveWindow.id(resultContainer, "do")' \
        'AdaptiveWindow.id(resultContainer, "apl")' \
        'public static int listTopPadding(int baseTop, int barZonePx, boolean underAppBar)' \
        'public static float refreshIndicatorOffset(int barZonePx, boolean underAppBar)' \
        'public static int appBarTopPadding(int baseTop, int barZonePx)' \
        'public static int appBarHorizontalPadding(int baseSide, int gutterPx)' \
        'private boolean isResultAppBar(View view)' \
        'private boolean hasResultAppBar(View target)' \
        'private boolean applyAppBarLayout(View appBar, int width, boolean wide)' \
        'appBar.setBackgroundColor(surface);' \
        'syncResultAppBarPalette();'; do
    rg -Fq -- "$sl_r11" "$search_layout"
done
sl_geom=$(sed -n '/private boolean applyGeometry()/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_geom" | rg -Fq 'changed |= syncResultViews(width, wide);'
printf '%s\n' "$sl_geom" | rg -Fq 'return changed;'
if printf '%s\n' "$sl_geom" | rg -Fq 'consecutiveCancels = 0;'; then exit 1; fi
sl_predraw=$(sed -n '/private boolean onPreDraw()/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_predraw" | rg -Fq 'layoutChanged = applyGeometry();'
printf '%s\n' "$sl_predraw" | rg -Fq 'FeedColumns.shouldCancelDraw(layoutChanged, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)'
sl_is_appbar=$(sed -n '/private boolean isResultAppBar(/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_is_appbar" | rg -Fq 'AdaptiveWindow.isClass(view, APP_BAR_CLASS)'
printf '%s\n' "$sl_is_appbar" | rg -Fq 'sibling.getId() == pagerId'
sl_has_appbar=$(sed -n '/private boolean hasResultAppBar(/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_has_appbar" | rg -Fq 'child.getId() == pagerId'
printf '%s\n' "$sl_has_appbar" | rg -Fq 'AdaptiveWindow.isClass(sibling, APP_BAR_CLASS)'
sl_insets=$(sed -n '/private boolean applyListInsets(/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_insets" | rg -Fq 'boolean underAppBar = hasResultAppBar(list);'
printf '%s\n' "$sl_insets" | rg -Fq 'listTopPadding(base[1], dp(barZoneHeightDp()), underAppBar)'
# Capture the unmodified padding first and override the side values only for non-feed lists.
printf '%s\n' "$sl_insets" | awk '
    /FeedColumns.originalPadding\(list\)/ { base = NR }
    /int left = list.getPaddingLeft\(\);/ { left = NR }
    /int right = list.getPaddingRight\(\);/ { right = NR }
    /if \(!FeedColumns.contains\(list\)\) \{/ { guard = NR }
    /^        \}/ && guard && !end { end = NR }
    /left = base\[0\] \+ gutter;/ { setLeft = NR }
    /right = base\[2\] \+ gutter;/ { setRight = NR }
    /list.setPadding\(left, top, right, list.getPaddingBottom\(\)\);/ { write = NR }
    END { exit !(base && base < left && left < right && right < guard && guard < setLeft &&
        setLeft < setRight && setRight < end && end < write) }'
sl_scan=$(sed -n '/private boolean scanResultTree(/,/^    }/p' "$search_layout")
printf '%s\n' "$sl_scan" | rg -Fq 'isResultAppBar(view)'
printf '%s\n' "$sl_scan" | rg -Fq 'applyAppBarLayout(view, width, wide)'
printf '%s\n' "$sl_scan" | rg -Fq 'refreshIndicatorOffset(dp(barZoneHeightDp()), hasResultAppBar(view))'
# B2: CirclePlateDrawable centers on TextView left compound drawable bounds width only (no intrinsic fallback), without changing ImageButton back button.
for ptb_b2 in \
        'public static float circleCenterX(' \
        'if (host instanceof TextView)' \
        'tv.getCompoundDrawables()' \
        'circleCenterX(b.left, b.width(), pl, pr, hasCompoundIcon, iconWidth)'; do
    rg -Fq -- "$ptb_b2" "$profile_top_bar"
done
ptb_draw=$(sed -n '/@Override public void draw(Canvas canvas)/,/^        }/p' "$profile_top_bar")
printf '%s\n' "$ptb_draw" | rg -Fq 'compound[0].getBounds().width()'
if printf '%s\n' "$ptb_draw" | rg -Fq 'getIntrinsicWidth()'; then exit 1; fi
# B3: BackdropView sets fitsSystemWindows(true) and computes parent-coordinate translation without Math.max(0f, ...) clamp.
ptb_insert=$(sed -n '/private void insertBackdrop()/,/^    }/p' "$profile_top_bar")
printf '%s\n' "$ptb_insert" | rg -Fq 'backdropView.setFitsSystemWindows(true);'
ptb_geom=$(sed -n '/private void syncBackdropGeometry()/,/^    }/p' "$profile_top_bar")
printf '%s\n' "$ptb_geom" | rg -Fq 'backdropTranslationY(toolbar.getBottom(), totalH, backdropView.getTop())'
if printf '%s\n' "$ptb_geom" | rg -Fq 'Math.max(0f,'; then exit 1; fi
rg -Fq 'return (toolbarBottom - totalHeight) - backdropTop;' "$profile_top_bar"
rg -Fq 'WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()' "$profile_top_bar"
# Protected files remain clean of SearchLayout/ProfileTopBar references (baseline hashes are checked above).
if rg -q 'SearchLayout|ProfileTopBar' smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi
# R11 4.1.0-rc.4 Group C: publish toolbar back arrow + logo avatar (C1, #91) and unified publish photo grid (C2, #83).
ow_target=smali_classes2/ow.2.smali
# C1: Glide target ow.2 intercepts BOTH async avatar write (O000000o) and null clear (O00000o0) for StatusPublishActivity, keeping back arrow intact and leaving other pages unchanged.
test "$(rg -c '^\.method ' "$ow_target")" -eq 3
# C1 r1: constructor records the new target as the toolbar's current request and clears the old logo, only AFTER FA.<init> (this is initialised).
ow_init=$(sed -n '/^\.method public constructor <init>(IILcom\/hengye\/appbase\/ui\/widget\/common\/CommonToolBar;)V/,/^\.end method/p' "$ow_target")
printf '%s\n' "$ow_init" | awk '
    { sub(/\r$/, "") }
    /^    \.locals 1/ {locals=NR}
    /iput-object p3, p0, Low;->O00000o:Lcom\/hengye\/appbase\/ui\/widget\/common\/CommonToolBar;/ {field=NR}
    /invoke-direct \{p0, p1, p2\}, LFA;-><init>\(II\)V/ {super_init=NR}
    /TopBar;->/ {if (!super_init) early=1}
    /invoke-static \{p3, p0\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->onPublishAvatarRequest\(Landroid\/view\/View;Ljava\/lang\/Object;\)Z/ {req=NR}
    /if-(eq|ne)z/ {if (req && !first_if) first_if=NR}
    /if-eqz v0, :done/ {done_jump=NR}
    /if-nez/ {bad=1}
    /invoke-virtual \{p3, v0\}, Landroidx\/appcompat\/widget\/Toolbar;->setLogo\(Landroid\/graphics\/drawable\/Drawable;\)V/ {if (prev ~ /const\/4 v0, 0x0/) logo_null=NR}
    /setLogo\(/ {logos++}
    /^    :done/ {done=NR}
    done && !after_done && NR > done && NF {after_done=$1}
    NF {prev=$0}
    END {exit !(locals && field && !early && !bad && super_init > field && req > super_init && first_if == done_jump && done_jump > req && logo_null > done_jump && logos == 1 && done > logo_null && after_done == "return-void")}'
ow_ready=$(sed -n '/^\.method public O000000o(Ljava\/lang\/Object;Lo0OOOooO;)V/,/^\.end method/p' "$ow_target")
for ow_tok in \
        'TopBar;->isPublishToolbar(Landroid/view/View;)Z' \
        'TopBar;->isCurrentPublishAvatarRequest(Landroid/view/View;Ljava/lang/Object;)Z' \
        'TopBar;->wrapPublishAvatar(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;' \
        'Landroidx/appcompat/widget/Toolbar;->setLogo(Landroid/graphics/drawable/Drawable;)V' \
        'TopBar;->stylePublishAvatarLogo(Landroid/view/View;)V' \
        'Landroidx/appcompat/widget/Toolbar;->setNavigationIcon(Landroid/graphics/drawable/Drawable;)V'; do
    printf '%s\n' "$ow_ready" | rg -Fq -- "$ow_tok"
done
# C1 r1 ready branch order: isPublishToolbar -> if-eqz :original (never if-nez) -> current-request check -> if-eqz :stale -> wrap + setLogo;
# :stale returns immediately (no setNavigationIcon fallback); only :original keeps the original setNavigationIcon(p1).
printf '%s\n' "$ow_ready" | awk '
    { sub(/\r$/, "") }
    /if-nez/ {bad=1}
    /invoke-static \{p2\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->isPublishToolbar\(Landroid\/view\/View;\)Z/ {scope=NR}
    /if-(eq|ne)z/ {if (scope && !first_if) first_if=NR}
    /if-eqz v0, :original/ {orig_jump=NR}
    /invoke-static \{p2, p0\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->isCurrentPublishAvatarRequest\(Landroid\/view\/View;Ljava\/lang\/Object;\)Z/ {cur=NR}
    /if-eqz v0, :stale/ {stale_jump=NR}
    /invoke-static \{p2, p1\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->wrapPublishAvatar\(/ {wrap=NR}
    /invoke-virtual \{p2, v0\}, Landroidx\/appcompat\/widget\/Toolbar;->setLogo\(Landroid\/graphics\/drawable\/Drawable;\)V/ {logo=NR}
    /setLogo\(/ {logos++}
    /^    :stale/ {stale=NR}
    stale && !after_stale && NR > stale && NF {after_stale=$1}
    /^    :original/ {orig=NR}
    /invoke-virtual \{p2, p1\}, Landroidx\/appcompat\/widget\/Toolbar;->setNavigationIcon\(Landroid\/graphics\/drawable\/Drawable;\)V/ {nav=NR}
    /setNavigationIcon\(/ {navs++}
    END {exit !(!bad && scope && first_if == orig_jump && cur > orig_jump && stale_jump > cur && wrap > stale_jump && logo > wrap && logos == 1 && stale > logo && after_stale == "return-void" && orig > stale && nav > orig && navs == 1)}'
ow_clear=$(sed -n '/^\.method public O00000o0(Landroid\/graphics\/drawable\/Drawable;)V/,/^\.end method/p' "$ow_target")
for ow_clr_tok in \
        'TopBar;->isPublishToolbar(Landroid/view/View;)Z' \
        'TopBar;->isCurrentPublishAvatarRequest(Landroid/view/View;Ljava/lang/Object;)Z' \
        'Landroidx/appcompat/widget/Toolbar;->setLogo(Landroid/graphics/drawable/Drawable;)V' \
        'Landroidx/appcompat/widget/Toolbar;->setNavigationIcon(Landroid/graphics/drawable/Drawable;)V'; do
    printf '%s\n' "$ow_clear" | rg -Fq -- "$ow_clr_tok"
done
# C1 r1 clear branch: isPublishToolbar -> if-eqz :original -> current-request check -> if-eqz :stale -> setLogo(null from const/4 v0, 0x0);
# :stale returns immediately; only :original keeps setNavigationIcon(null).
printf '%s\n' "$ow_clear" | awk '
    { sub(/\r$/, "") }
    /if-nez/ {bad=1}
    /invoke-static \{p1\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->isPublishToolbar\(Landroid\/view\/View;\)Z/ {scope=NR}
    /if-(eq|ne)z/ {if (scope && !first_if) first_if=NR}
    /if-eqz v0, :original/ {orig_jump=NR}
    /invoke-static \{p1, p0\}, Lcom\/hengye\/share\/ui\/adaptive\/TopBar;->isCurrentPublishAvatarRequest\(Landroid\/view\/View;Ljava\/lang\/Object;\)Z/ {cur=NR}
    /if-eqz v0, :stale/ {stale_jump=NR}
    /invoke-virtual \{p1, v0\}, Landroidx\/appcompat\/widget\/Toolbar;->setLogo\(Landroid\/graphics\/drawable\/Drawable;\)V/ {if (prev ~ /const\/4 v0, 0x0/) logo_null=NR}
    /setLogo\(/ {logos++}
    /^    :stale/ {stale=NR}
    stale && !after_stale && NR > stale && NF {after_stale=$1}
    /^    :original/ {orig=NR}
    /invoke-virtual \{p1, v0\}, Landroidx\/appcompat\/widget\/Toolbar;->setNavigationIcon\(Landroid\/graphics\/drawable\/Drawable;\)V/ {if (prev ~ /const\/4 v0, 0x0/) nav=NR}
    /setNavigationIcon\(/ {navs++}
    NF {prev=$0}
    END {exit !(!bad && scope && first_if == orig_jump && cur > orig_jump && stale_jump > cur && logo_null > stale_jump && logos == 1 && stale > logo_null && after_stale == "return-void" && orig > stale && nav > orig && navs == 1)}'
for tb_c1 in \
        'STATUS_PUBLISH_ACTIVITY_CLASS = "com.hengye.share.module.publish.StatusPublishActivity"' \
        'PUBLISH_AVATAR_DP = 30;' \
        'return AdaptiveWindow.isClassName(type, STATUS_PUBLISH_ACTIVITY_CLASS);' \
        'return a != null && isPublishActivityType(a.getClass());' \
        'public static boolean isPublishToolbar(View toolbar)' \
        'public static boolean isAvatarDrawable(Drawable drawable)' \
        'public static Drawable wrapPublishAvatar(View toolbar, Drawable drawable)' \
        'public static void stylePublishAvatarLogo(View toolbar)' \
        'logo.setClickable(false);' \
        'WeakHashMap<Object, WeakReference<Object>> PUBLISH_AVATAR_REQUESTS' \
        'public static boolean onPublishAvatarRequest(View toolbar, Object target)' \
        'if (toolbar == null || target == null || !isPublishToolbar(toolbar)) return false;' \
        'public static boolean isCurrentPublishAvatarRequest(View toolbar, Object target)' \
        'return ref != null && ref.get() == target;'; do
    rg -Fq -- "$tb_c1" "$adaptive/TopBar.java"
done
# C1 r1: only wrapPublishAvatar creates center-crop Portraits; drawer/rail avatars keep the 2-arg (stretch) constructor.
tb_wrap=$(sed -n '/public static Drawable wrapPublishAvatar(/,/^    }/p' "$adaptive/TopBar.java")
printf '%s\n' "$tb_wrap" | rg -Fq 'return new Portrait(size, drawable, true);'
test "$(rg -c 'new Portrait\([^)]*, true\)' "$adaptive/TopBar.java")" -eq 1
rg -Fq 'target.setImageDrawable(new Portrait(size,src == null ? fallback : src));' "$adaptive/TopBar.java"
rg -Fq 'Portrait(int size,Drawable image) { this(size, image, false); }' "$adaptive/TopBar.java"
rg -Fq 'if (centerCrop && iw > 0 && ih > 0 && !b.isEmpty()) {' "$adaptive/TopBar.java"
# C1 r1: scope unit test goes through the production class-name walk (isPublishActivityType), not a string-only helper.
rg -Fq 'TopBar.isPublishActivityType(c1Publish)' "$project_dir/scripts/FoldWindowChecks.java"
if rg -q 'TopBar\.isPublishActivityClass' "$project_dir/scripts/FoldWindowChecks.java"; then exit 1; fi
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.TopBar { *; }' "$adaptive/r8.pro"
bc_nav=$(sed -n '/public static boolean shouldTintNavIconForPage(/,/^    }/p' "$barcolors")
printf '%s\n' "$bc_nav" | rg -Fq 'return !isBitmap;'
# C2: PublishLayout unifies style and sizing across inner and outer screens (no inner/outer branch or legacy revert state).
if rg -q 'AdaptiveWindow\.useRail|isInnerMode|ORIGINAL_DELETE|ORIGINAL_ADD_BG|spec\.inner' "$pub_layout"; then exit 1; fi
for pl_c2 in \
        'public static GridSpec computeGrid(int widthPx, float density)' \
        'Float.floatToIntBits(cached.density)' \
        'applyRoundedContainer(container, spec.cornerPx);' \
        'new CloseBadgeDrawable(safeD)' \
        'new AddTileDrawable(safeD)'; do
    rg -Fq -- "$pl_c2" "$pub_layout"
done
# Protected files and pro/premium checks remain intact for Group C (baseline hashes are checked above).
if rg -q 'isPublishToolbar|wrapPublishAvatar|stylePublishAvatarLogo|onPublishAvatarRequest|isCurrentPublishAvatarRequest|PublishLayout' smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi
test "$(rg -Fc 'L_b;->O000o00()Z' smali/Kk.smali)" -eq 2
test "$(rg -Fc 'L_b;->O000o00()Z' "$publish")" -ge 1
rg -Fq 'L_b;->O000o00()Z' smali/oooO0Ooo.51.smali

# R11 D1: Matisse initializes the shared list surface and prepares both openings.
nla_init=$(sed -n '/^\.method public constructor <init>(Landroid\/content\/Context;)V/,/^\.end method/p' smali_classes2/nla.1.smali)
printf '%s\n' "$nla_init" | rg -Fq 'GlassMenuPopup;->styleAlbumPopup(Landroid/widget/PopupWindow;Landroid/content/Context;)V'
mla_click=$(sed -n '/^\.method public onClick(Landroid\/view\/View;)V/,/^\.end method/p' smali_classes2/mla.1.smali)
printf '%s\n' "$mla_click" | awk '
    /GlassMenuPopup;->beforeAlbumShow\(/ {before = NR}
    /LO00o0oOo;->O00000o0\(\)V/ {show = NR}
    /GlassMenuPopup;->afterAlbumShow\(/ {after = NR}
    END {exit !(before && before < show && show < after)}'
awk '
    /LO00o0oOo;->O000000o\(Landroid\/view\/View;\)Landroid\/view\/View\$OnTouchListener;/ {original = NR}
    /GlassMenuPopup;->wrapAlbumDrag\(/ {wrap = NR}
    /TextView;->setOnTouchListener\(/ {if (wrap && !install) install = NR}
    END {exit !(original && original < wrap && wrap < install)}' \
    smali_classes2/com/zhihu/matisse/ui/MatisseActivity.smali
sed -n '/public static View.OnTouchListener wrapAlbumDrag(/,/^    }/p' "$glass_menu" | awk '
    /boolean down = action == MotionEvent.ACTION_DOWN/ {down = NR}
    /\(down \|\| action == MotionEvent.ACTION_MOVE\) && !popup.isShowing\(\)/ {prepare = NR}
    /beforeAlbumShow\(lpw, label\)/ {before = NR}
    /forwarding.onTouch\(label, event\)/ {forward = NR}
    /afterAlbumShow\(lpw, label\)/ {if (!after) after = NR}
    /label.postDelayed\(pendingLongPressStyle,/ {delayed = NR}
    /label.removeCallbacks\(pendingLongPressStyle\)/ {cancel = NR}
    END {exit !(down && down < cancel && cancel < prepare && prepare < before &&
        before < forward && forward < after && after < delayed)}'

# R11 D2: only Sm installs the button and keeps the existing text-state and LPm listener.
sm=smali/Sm.smali
sm_setup=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;Landroid\/os\/Bundle;)V/,/^\.end method/p' "$sm")
printf '%s\n' "$sm_setup" | awk '
    /Lan;->O00OoOO0\(\)V/ {setup = NR}
    /LPm;-><init>\(LSm;\)V/ {click = NR}
    /AtUserSearch;->install\(/ {install = NR}
    END {exit !(setup && setup < click && click < install)}'
test "$(rg -Fc 'Lcom/hengye/share/ui/adaptive/AtUserSearch;' "$sm")" -eq 1
sm_visibility='/^\.method public O0000oOo(Z)V/,/^\.end method/p'
sm_visibility_actual=$(sed -n "$sm_visibility" "$sm" | tr -d '\r')
# The restored method in the R11 D start tree is identical to the tracked rc.3 method.
sm_visibility_baseline=$(git -C "$project_dir" show "f0ae2d1c:decoded/share_full/$sm" | sed -n "$sm_visibility" | tr -d '\r')
test -n "$sm_visibility_baseline"
test "$sm_visibility_actual" = "$sm_visibility_baseline"
printf '%s\n' "$sm_visibility_actual" | rg -Fq '0x7f0d0139'
at_search_install=$(sed -n '/public static View install(/,/^    }/p' "$adaptive/AtUserSearch.java")
printf '%s\n' "$at_search_install" | rg -Fq 'row.button.setOnClickListener(networkSearch);'
printf '%s\n' "$at_search_install" | rg -Fq 'return null;'
printf '%s\n' "$at_search_install" | rg -Fq 'catch (RuntimeException ignored)'
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.AtUserSearch { *; }' "$adaptive/r8.pro"
for unchanged in smali_classes2/ada.2.smali smali/Pm.smali res/layout/gj.xml smali/O00o0oOo.13.smali; do
    git -C "$project_dir" diff --quiet "$baseline_tree" -- "decoded/share_full/$unchanged"
done
rg -Fq 'this.isAtUser = AdaptiveWindow.isClassName(activity.getClass(), AT_USER_ACTIVITY_CLASS);' "$publish_sheet"
rg -Fq 'return sheetMode && isAtUser && widthPx > heightPx;' "$publish_sheet"
rg -Fq 'pickerWidthPx(w, h, density, sheetMode, isAtUser)' "$publish_sheet"
rg -Fq 'pickerHeightPx(w, h, statusBarInsetPx, isMatisse ? 0 : imeInsetPx,' "$publish_sheet"
rg -Fq 'AT_LANDSCAPE_TOP_GAP_DP = 16;' "$publish_sheet"
rg -Fq 'sheetMode ? Math.max(navBarInsetPx, imeInsetPx) : 0' "$publish_sheet"
if rg -q 'AtUserSearch|beforeAlbumShow|afterAlbumShow|styleAlbumPopup|wrapAlbumDrag' smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi

# R11 E1: outer avatar left alignment applies to the photo and badge, inside the existing touch target.
rg -Fq 'return compactOuter ? 0 : (hit - photo) / 2;' "$feed_columns"
rg -Fq 'dp(rd.bodyInsetDp(card))' "$row"
rg -Fq 'if (compactOuter && !card && (getPaddingLeft() != 0 || getPaddingRight() != 0)) {' "$row"
rg -Fq 'FeedColumns.avatarOffset(hit, photoSize, compactOuter)' "$row"
rg -Fq 'avatar.getLayoutParams()).leftMargin = avatarOffset;' "$row"
rg -Fq 'avatarBadge.getLayoutParams()).leftMargin = avatarOffset;' "$row"
rg -Fq 'new TouchDelegate(new Rect(0,0,hit,hit),avatar)' "$row"

# R11 E2: only the personal-profile Weibo header installs the divider on its copy of gy.xml.
weibo_divider='ProfileLayout;->installWeiboFilterDivider(Landroid/view/View;)V'
test "$(rg -l -F "$weibo_divider" -g '*.smali' smali* | sed 's,\\,/,g')" = 'smali/O0OO0O0.smali'
weibo_header=$(sed -n '/^\.method public O000000o(Landroid\/view\/View;Landroid\/os\/Bundle;)V/,/^\.end method/p' smali/O0OO0O0.smali)
printf '%s\n' "$weibo_header" | awk '
    /0x7f0d011b/ {layout = NR}
    /LayoutInflater;->inflate\(/ {inflate = NR}
    /ProfileLayout;->installWeiboFilterDivider\(/ {divider = NR}
    /LoOoO0OOO;->O000000o\(Landroid\/view\/View;Z\)V/ {header = NR}
    END {exit !(layout && layout < inflate && inflate < divider && divider < header)}'
rg -Fq 'row.getOverlay().add(divider)' "$profile_layout"
rg -Fq 'MediaFrame.dividerColor(!BarColors.light(BarColors.surface()))' "$profile_layout"

# R11 E3: the cover tint path installs the group icon and both toggle branches set selection.
account_tint=$(sed -n '/^\.method public final O0000OoO(Z)V/,/^\.end method/p' "$status_activity")
printf '%s\n' "$account_tint" | rg -Fq 'DrawerStyle;->styleAccountButton(Landroid/widget/ImageView;Landroid/widget/TextView;I)V'
if printf '%s\n' "$account_tint" | rg -q '0x7f0801f3|setImageDrawable'; then exit 1; fi
account_toggle=$(sed -n '/^\.method public final O00O000o()V/,/^\.end method/p' "$status_activity")
test "$(printf '%s\n' "$account_toggle" | rg -Fc -- '->setSelected(Z)V')" -eq 2
printf '%s\n' "$account_toggle" | rg -Fq 'invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setSelected(Z)V'
printf '%s\n' "$account_toggle" | rg -Fq 'invoke-virtual {v0, v4}, Landroid/widget/ImageView;->setSelected(Z)V'
if printf '%s\n' "$account_toggle" | rg -q 'rotation\(F\)|0x43340000'; then exit 1; fi
rg -Fq 'ACCOUNT_GROUP_ICON = 0x7f0802e7;' "$drawer"
rg -Fq 'button.setOnClickListener(view -> username.callOnClick())' "$drawer"
rg -Fq 'public static void styleAccountButton(android.widget.ImageView, android.widget.TextView, int);' "$adaptive/r8.pro"

# R11 E4: only the drawer settings action skips the close call; keep the following action's close.
drawer_settings=$(sed -n '/const v1, 0x7f0a04b0/,/^[[:space:]]*:cond_5/p' "$status_activity")
printf '%s\n' "$drawer_settings" | rg -Fq 'Lcom/hengye/share/module/setting/SettingActivity;'
if printf '%s\n' "$drawer_settings" | rg -Fq -- '->O0000Oo0(Z)V'; then exit 1; fi
drawer_following=$(sed -n '/const v1, 0x7f0a04ab/,/^[[:space:]]*:cond_6/p' "$status_activity")
printf '%s\n' "$drawer_following" | rg -Fq -- '->O0000Oo0(Z)V'
for unchanged in \
        'smali/Hl.smali' 'smali/Hl$O000000o.smali' 'smali/iz.1.smali' \
        'smali/com/hengye/share/util/WSUtils.smali' 'smali/Lf.1.smali' 'smali_classes2/zA.smali' \
        'smali/Sy.smali' 'res/layout/gy.xml' 'res/layout/h8.xml' 'res/drawable-anydpi/rn.xml' \
        'res/drawable-xxxhdpi/mq.png' 'res/drawable-xxhdpi/mq.webp'; do
    git -C "$project_dir" diff --quiet f0ae2d1c -- "decoded/share_full/$unchanged"
done

# R11 F1: only the standalone floor installs the reply capsule, dispatching its original menu action.
floor_page=smali/com/hengye/share/module/statusdetail/StatusCommentFloorActivity.smali
floor_layout="$adaptive/CommentFloorLayout.java"
floor_install='CommentFloorLayout;->install(Landroid/app/Activity;Z)V'
test "$(rg -l -F "$floor_install" -g '*.smali' smali* | sed 's,\\,/,g')" = "$floor_page"
floor_create=$(sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$floor_page")
printf '%s\n' "$floor_create" | rg -Fq -- '->O000O0o:Z'
printf '%s\n' "$floor_create" | rg -Fq "$floor_install"
floor_menu=$(sed -n '/^\.method public O000OooO()I/,/^\.end method/p' "$floor_page" | sed '/^[[:space:]]*$/d')
test "$floor_menu" = '.method public O000OooO()I
    .locals 1
    const/4 v0, 0x0
    return v0
.end method'
rg -Fq 'activity.onOptionsItemSelected(reply)' "$floor_layout"
rg -Fq 'REPLY_ACTION = 0x7f0a0078' "$floor_layout"
floor_reply=$(sed -n '/^\.method public onOptionsItemSelected(Landroid\/view\/MenuItem;)Z/,/^\.end method/p' "$floor_page")
for part in '->O00oOoOo:Loo00OOo;' '->O000O0Oo:Loo00O;' 'Lph;-><init>' 'LLf;->O000000o'; do
    printf '%s\n' "$floor_reply" | rg -Fq -- "$part"
done
rg -Fq '"com.hengye.share.module.statusdetail.StatusCommentFloorActivity"' "$floor_layout"
sed -n '/static void rememberPrevious(/,/^    }/p' "$adaptive/PublishWindow.java" |
    rg -Fq 'AdaptiveWindow.isClassName(type, CommentFloorLayout.ACTIVITY_CLASS)'

# R11 F1 r1: both modes share the bounded pre-draw cancel decision.
floor_draw=$(sed -n '/^    private boolean onPreDraw() {/,/^    }/p' "$floor_layout")
test "$(printf '%s\n' "$floor_draw" | rg '\breturn\b')" = '        if (capsule == null) return allowDraw(changed);
        if (!allowDraw(changed)) return false;
        return true;'
floor_draw_guard=$(sed -n '/^    private boolean allowDraw(boolean changed) {/,/^    }/p' "$floor_layout")
test "$floor_draw_guard" = '    private boolean allowDraw(boolean changed) {
        if (FeedColumns.shouldCancelDraw(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)) {
            consecutiveCancels++;
            return false;
        }
        consecutiveCancels = 0;
        return true;
    }'

# R11 F2: wrap LEc's existing grid after adapter setup. The discussion route and protected files stay at baseline.
share_entry=$(sed -n '/^\.method public O000000o(Landroid\/view\/LayoutInflater;Landroid\/view\/ViewGroup;Landroid\/os\/Bundle;)Landroid\/view\/View;/,/^\.end method/p' smali/Ec.1.smali)
printf '%s\n' "$share_entry" | awk '
    /put-object p0, p2, LoOoO0OO0;->O0000o0O:/ { adapter = NR }
    /ShareSheet;->wrap\(Landroid\/view\/View;Landroid\/app\/Dialog;\)Landroid\/view\/View;/ { wrap = NR }
    /return-object p1/ { result = NR }
    END { exit !(adapter && adapter < wrap && wrap < result) }'
for entry in CommentFloorLayout ShareSheet; do
    rg -Fq -- "-keep class com.hengye.share.ui.adaptive.$entry { *; }" "$adaptive/r8.pro"
done
git -C "$project_dir" diff --quiet f0ae2d1c -- decoded/share_full/smali/ooO00ooo.22.smali decoded/share_full/res/menu/u.xml

# R11 G: install the topic header after inflation and prewrite each post list before its adapter.
topic_activity=smali/com/hengye/share/module/topic/TopicHomePageActivity.smali
topic_page=smali/ooO0Ooo0.18.smali
topic_layout="$adaptive/TopicLayout.java"
topic_header_entry='TopicLayout;->install(Landroid/app/Activity;Z)V'
topic_list_entry='TopicLayout;->installPosts(Landroid/view/ViewGroup;)V'
test "$(rg -l -F "$topic_header_entry" -g '*.smali' smali* | sed 's,\\,/,g')" = "$topic_activity"
test "$(rg -l -F "$topic_list_entry" -g '*.smali' smali* | sed 's,\\,/,g')" = "$topic_page"
sed -n '/^\.method public onCreate(Landroid\/os\/Bundle;)V/,/^\.end method/p' "$topic_activity" |
    awk '/TopicHomePageToolbarLayout;->setContentView/ { inflated = NR }
         /L_b;->O00O0oOO\(\)Z/ { card = NR }
         /TopicLayout;->install\(/ { installed = NR }
         END { exit !(inflated && inflated < card && card < installed) }'
sed -n '/^\.method public O000000o(Landroid\/view\/View;Landroid\/os\/Bundle;)V/,/^\.end method/p' "$topic_page" |
    awk '/->setPadding\(IIII\)V/ { padding = NR }
         /TopicLayout;->installPosts\(/ { installed = NR }
         /->O000000o\(LoOoO0OO0;Z\)V/ { adapter = NR }
         END { exit !(padding && padding < installed && installed < adapter) }'
for spec in \
        'AdaptiveWindow.id(decor, "a03")' \
        'AdaptiveWindow.isClassName(activity.getClass(), ACTIVITY_CLASS)' \
        'FeedColumns.contentGutter(row, available, AdaptiveWindow.useRail(shortSideDp))' \
        'postEdges(available, gutter, avatarColumn, columnCap, 0, 0, cardInset)' \
        'row.setLayoutParams(params)' 'layout.applyMargins();'; do
    rg -Fq "$spec" "$topic_layout"
done
rg -Fq -- '-keep class com.hengye.share.ui.adaptive.TopicLayout { *; }' "$adaptive/r8.pro"
git -C "$project_dir" show 9ce3265e:adaptive/FeedColumns.java | cmp - "$feed_cols"
# Only this information row adjusts the avatar and check-in margins to the post content.
for spec in 'row.findViewById(AdaptiveWindow.id(row, "xc"))' \
        'row.findViewById(AdaptiveWindow.id(row, "z_"))'; do
    rg -Fq "$spec" "$topic_layout"
done
topic_margins=$(sed -n '/private boolean applyMargins(/,/^    }/p' "$topic_layout")
printf '%s\n' "$topic_margins" | rg -Fq 'changed |= setChildMargin(avatar, true, insets[0]);'
printf '%s\n' "$topic_margins" | rg -Fq 'changed |= setChildMargin(checkIn, false, insets[1]);'
topic_child_margin=$(sed -n '/private static boolean setChildMargin(/,/^    }/p' "$topic_layout")
printf '%s\n' "$topic_child_margin" | rg -Fq 'if (start) params.setMarginStart(inset);'
printf '%s\n' "$topic_child_margin" | rg -Fq 'else params.setMarginEnd(inset);'
topic_child_insets=$(sed -n '/public static int\[\] childInsets(/,/^    }/p' "$topic_layout")
printf '%s\n' "$topic_child_insets" | rg -Fq 'rd.bodyInsetDp(card)'
printf '%s\n' "$topic_child_insets" | rg -Fq 'FeedColumns.avatarOffset(hit, photo, rd.compactOuter)'
printf '%s\n' "$topic_child_insets" | rg -Fq 'FeedColumns.rowBounds('
sed -n '/public static void installPosts(/,/^    }/p' "$topic_layout" |
    rg -Fq 'FeedColumns.install(list);'
topic_edges=$(sed -n '/public static int\[\] postEdges(/,/^    }/p' "$topic_layout")
printf '%s\n' "$topic_edges" | rg -Fq 'FeedColumns.measure(width, gutter, avatarColumn, columnCap)'
printf '%s\n' "$topic_edges" | rg -Fq 'baseLeft + geometry.left + cardInset, baseRight + geometry.right + cardInset'
rg -Fq 'applyPadding(list, columns, base);' "$feed_cols"
rg -Fq 'MAX_CONSECUTIVE_CANCELS = 2;' "$feed_cols"
for source in "$topic_layout" "$feed_cols"; do
    sed -n '/public void onViewAttachedToWindow(/,/^ *}/p' "$source" |
        rg -Fq 'addOnPreDrawListener(preDraw)'
    sed -n '/public void onViewDetachedFromWindow(/,/^ *}/p' "$source" |
        rg -q 'removePreDraw\(|detachObserver\('
    rg -Fq 'removeOnPreDrawListener(preDraw)' "$source"
done
sed -n '/private boolean onPreDraw() {/,/^    }/p' "$topic_layout" |
    awk '/boolean changed = applyMargins\(\)/ { applied = NR }
         /shouldCancelDraw\(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS\)/ { guard = NR }
         /consecutiveCancels\+\+/ { increment = NR }
         /return false/ { cancel = NR }
         /consecutiveCancels = 0/ { reset = NR }
         /return true/ { draw = NR }
         END { exit !(applied && applied < guard && guard < increment && increment < cancel && cancel < reset && reset < draw) }'
sed -n '/ViewTreeObserver.OnPreDrawListener preDraw =/,/^        };/p' "$feed_cols" |
    awk '/boolean changed = applyPadding\(/ { applied = NR }
         /shouldCancelDraw\(changed, columns.consecutiveCancels, MAX_CONSECUTIVE_CANCELS\)/ { guard = NR }
         /columns.consecutiveCancels\+\+/ { increment = NR }
         /return false/ { cancel = NR }
         /columns.consecutiveCancels = 0/ { reset = NR }
         /return true/ { draw = NR }
         END { exit !(applied && applied < guard && guard < increment && increment < cancel && cancel < reset && reset < draw) }'
sed -n '/protected void onMeasure(int w,int h)/,/^    }/p' "$row" |
    awk '/syncShareTextLayout\(text,/ { text = NR }
         /super.onMeasure\(/ { measure = NR }
         END { exit !(text && text < measure) }'
for file in "$topic_activity" "$topic_page"; do
    test "$(rg '^\.method ' "$file" | tr -d '\r')" = \
         "$(git -C "$project_dir" show "f0ae2d1c:decoded/share_full/$file" | rg '^\.method ' | tr -d '\r')"
done
git -C "$project_dir" diff --quiet f0ae2d1c -- \
    decoded/share_full/smali/Hl.smali 'decoded/share_full/smali/Hl$O000000o.smali' \
    decoded/share_full/smali/iz.1.smali decoded/share_full/smali/com/hengye/share/util/WSUtils.smali \
    decoded/share_full/smali/Lf.1.smali decoded/share_full/smali_classes2/zA.smali \
    decoded/share_full/res/layout/bh.xml decoded/share_full/res/layout/h_.xml \
    decoded/share_full/res/layout/gs.xml decoded/share_full/res/layout/et.xml
# R12 A1 (#98): the @ avatar strip skips bottom insets and restores any recorded padding.
rg -Fq 'AT_SELECTED_AVATARS_ID = 0x7f0a0536; // a9e' "$publish_sheet"
rg -Fq 'return isAtUser && viewId == AT_SELECTED_AVATARS_ID;' "$publish_sheet"
sed -n '/private void applyListBottomInset(/,/^        }/p' "$publish_sheet" | awk '
    /shouldSkipListBottomInset\(isAtUser, view.getId\(\)\)/ { skip = NR }
    /baseBottomPaddings.get\(view\)/ { base = NR }
    /if \(skip\) return;/ { untouched = NR }
    /baseBottom \+ \(skip \? 0 : bottomInsetPx\)/ { restore = NR }
    /!skip && view instanceof ViewGroup && bottomInsetPx > 0/ { clip = NR }
    /applyListBottomInset\(group.getChildAt\(i\), bottomInsetPx\)/ { recurse = NR }
    END { exit !(skip && skip < base && base < untouched && untouched < restore && restore < clip && clip < recurse) }'
# R12 A2 (#96): both callbacks can install a missing sheet without the opening animation.
for callback in onActivityConfigChanged onActivityResume; do
    callback_body=$(sed -n "/public static void $callback(/,/^    }/p" "$publish_sheet")
    printf '%s\n' "$callback_body" | rg -Fq 'ActivitySheet sheet = ACTIVITY_SHEETS.get(activity);'
    case "$callback" in
        onActivityConfigChanged) source=cfg ;;
        onActivityResume) source=resume ;;
    esac
    printf '%s\n' "$callback_body" | rg -Fq "else installActivitySheetOnCallback(activity, \"$source\");"
done
rg -Fq 'return !hasSheet && pickerTarget && !finishing && !destroyed && shouldUseSheet(swDp, fromPublish);' "$publish_sheet"
sed -n '/private static void installActivitySheetOnCallback(/,/^    }/p' "$publish_sheet" | awk '
    /ACTIVITY_SHEETS.containsKey\(activity\)/ { existing = NR }
    /isPickerTargetClass\(activity.getClass\(\)\)/ { picker = NR }
    /hasPublishExtra\(activity.getIntent\(\)\)/ { extra = NR }
    /shouldInstallActivitySheetOnCallback\(hasSheet, pickerTarget,/ { guard = NR }
    /activity.isFinishing\(\), activity.isDestroyed\(\), swDp, fromPublish\)\) return;/ { life = NR }
    /ACTIVITY_SHEETS.put\(activity, sheet\)/ { register = NR }
    /if \(sheet.init\(false\)\) \{/ { init = NR }
    /removeActivitySheetLayoutListener\(activity\)/ { remove = NR }
    /" src=" \+ source/ { logSource = NR }
    END { exit !(existing && picker && extra && existing < guard && picker < guard && extra < guard &&
                 guard < life && life < register && register < init && init < remove && remove < logSource) }'
sed -n '/boolean init(boolean animateOpening)/,/^        }/p' "$publish_sheet" | awk '
    /!animateOpening && isMatisse.*dismissAlbumPopup\(activity\)/ { album = NR }
    /content.removeView\(wrappedRoot\)/ { wrap = NR }
    /if \(sheetMode && animateOpening\)/ { animate = NR }
    /openingOnLayout = true/ { opening = NR }
    END { exit !(album && album < wrap && wrap < animate && animate < opening) }'
# R12 P1 (#96): only a marked target in the narrow-window branch can watch decor.
sed -n '/public static void installActivity(Activity activity)/,/^    }/p' "$publish_sheet" | awk '
    /if \(!shouldUseActivitySheet\(activity\)\) \{/ { narrow = NR }
    /if \(isPickerTargetClass\(activity.getClass\(\)\) && hasPublishExtra\(activity.getIntent\(\)\)\) \{/ { marked = NR }
    /watchActivitySheetLayout\(activity\)/ { watch = NR }
    /^            return;$/ { stop = NR }
    /if \(sheet.init\(true\)\) removeActivitySheetLayoutListener\(activity\)/ { remove = NR }
    END { exit !(narrow && narrow < marked && marked < watch && watch < stop && stop < remove) }'
test "$(rg -Fc 'watchActivitySheetLayout(activity);' "$publish_sheet")" -eq 1
sed -n '/private static void watchActivitySheetLayout(/,/^    }/p' "$publish_sheet" | awk '
    /ACTIVITY_SHEET_LAYOUT_LISTENERS.containsKey\(activity\)/ { guard = NR }
    /right - left == oldRight - oldLeft && bottom - top == oldBottom - oldTop\) return;/ { size = NR }
    /view.postOnAnimation\(/ { post = NR }
    /ACTIVITY_SHEET_LAYOUT_LISTENERS.containsKey\(target\)/ { registered = NR }
    /installActivitySheetOnCallback\(target, "layout"\)/ { install = NR }
    /ACTIVITY_SHEET_LAYOUT_LISTENERS.put\(activity, listener\)/ { track = NR }
    /decor.addOnLayoutChangeListener\(listener\)/ { add = NR }
    END { exit !(guard && guard < size && size < post && post < registered &&
                 registered < install && install < track && track < add) }'
sed -n '/private static void removeActivitySheetLayoutListener(/,/^    }/p' "$publish_sheet" | awk '
    /ACTIVITY_SHEET_LAYOUT_LISTENERS.remove\(activity\)/ { untrack = NR }
    /decor.removeOnLayoutChangeListener\(listener\)/ { remove = NR }
    END { exit !(untrack && untrack < remove) }'
sed -n '/public static void onActivityDestroy(/,/^    }/p' "$publish_sheet" |
    rg -Fq 'removeActivitySheetLayoutListener(activity);'
# R12 P2 (#98): stable insets also reach lists attached by a later layout.
sed -n '/OnGlobalLayoutListener keyboardLayout =/,/^        };/p' "$publish_sheet" | awk '
    /if \(destroyed \|\| !sheetMode \|\| sheetRoot == null\) return;/ { sheet = NR }
    /else if \(!isMatisse && Math.max\(navBarInsetPx, imeInsetPx\) > 0\)/ { inset = NR }
    /applyInsets\(\)/ && inset { apply = NR }
    /requestLayout\(\)/ && inset { layout = NR }
    END { exit !(sheet && sheet < inset && inset < apply && !layout) }'
sed -n '/private void applyListBottomInset(/,/^        }/p' "$publish_sheet" | awk '
    /if \(view.getPaddingBottom\(\) != target\) \{/ { changed = NR }
    /view.setPadding\(/ { padding = NR }
    END { exit !(changed && padding == changed + 1) }'
# R12 B1 (#97): an open inline picker or quick mode delegates to the original toggle.
ps_emo_action=$(sed -n '/public static EmoticonAction emoticonAction(/,/^    }/p' "$publish_sheet")
printf '%s\n' "$ps_emo_action" | rg -Fq 'if (inlineVisible) return EmoticonAction.CLOSE_INLINE;'
printf '%s\n' "$ps_emo_action" | rg -Fq 'if (quick || !innerScreen) return EmoticonAction.OPEN_INLINE;'
sed -n '/public static boolean toggleEmoticon(/,/^    }/p' "$publish_sheet" | awk '
    /isInlineEmoticonVisible\(picker\)/ { visible = NR }
    /emoticonAction\(innerScreen, quick, inlineVisible,/ { action = NR }
    /if \(action != EmoticonAction.OPEN_SHEET\) return false;/ { original = NR }
    /existing.open\(picker, editText\)/ { open = NR }
    END { exit !(visible && visible < action && action < original && original < open) }'
# R12 P3 (#97): inner-screen quick rotation resets visible and pending inline pickers.
printf '%s\n' "$pf_switch" | awk '
    /nextOrientation = Integer.compare\(size\[0\], size\[1\]\)/ { bounds = NR }
    /rotated = state.lastWindowOrientation \* nextOrientation < 0/ { rotated = NR }
    /shouldResetForQuickRotation\(/ { predicate = NR }
    /rotated, nextUseRail, isQuickPublish\(activity\)/ { quick = NR }
    /PublishSheet.isInlineEmoticonVisible\(resolvePicker\(activity, state\)\)/ { visible = NR }
    /hasPendingPickerShow\(state, SystemClock.uptimeMillis\(\)\)/ { pending = NR }
    /if \(!screenSwitch && !quickRotation\)/ { gate = NR }
    /^[[:space:]]+return;/ && gate { skip = NR }
    /state.switchGeneration\+\+/ { generation = NR }
    /resetForScreenSwitch\(activity, state, nextUseRail\)/ { reset = NR }
    END { exit !(bounds && bounds < rotated && rotated < predicate && predicate < quick &&
                 quick < visible && visible < pending && pending < gate && gate < skip &&
                 skip < generation && generation < reset) }'
sed -n '/private static boolean hasPendingPickerShow(/,/^    }/p' "$publish_fold" | awk '
    /for \(PendingCallback callback : state.pending100Shows\)/ { pending = NR }
    /if \(!isPickerShowDue\(callback.expectedUptime, now\)\) return true;/ { unexpired = NR }
    END { exit !(pending && pending < unexpired) }'
sed -n '/private static boolean isQuickPublish(/,/^    }/p' "$publish_fold" |
    rg -Fq 'getField("O000O0Oo").getBoolean(activity)'
# R12 C1 (#99): night precedes settings at first attachment, in scroll, and on return to the fixed rail.
sed -n '/railScroll = new ScrollView(/,/addView(railAvatar,/p' "$home" | awk '
    /addView\(railNight,/ { night = NR }
    /addView\(railSettings,/ { settings = NR }
    /addView\(railAvatar,/ { avatar = NR }
    END { exit !(night && night < settings && settings < avatar) }'
sed -n '/private void reparentRailActions(/,/^    }/p' "$home" | awk '
    /rail.addView\(railNight,/ { scrollNight = NR }
    /rail.addView\(railSettings,/ { scrollSettings = NR }
    /insertAt = indexOfChild\(railAvatar\)/ { fixed = NR }
    /addView\(railNight, insertAt,/ { fixedNight = NR }
    /addView\(railSettings, insertAt \+ 1,/ { fixedSettings = NR }
    END { exit !(scrollNight && scrollNight < scrollSettings && scrollSettings < fixed &&
                 fixed < fixedNight && fixedNight < fixedSettings) }'
# R13 A1 (#101): preserve Lan outside the new @ list refresh at the end of the shared toggle.
at_fragment=smali/an.1.smali
at_select=$(tr -d '\r' < "$at_fragment")
at_select_baseline=$(git -C "$project_dir" show "$baseline_tree:decoded/share_full/$at_fragment" | tr -d '\r')
test "$(printf '%s\n' "$at_select" | sed '/^    # R13 A1:/,/^    :fold_notify_done$/d')" = "$at_select_baseline"
printf '%s\n' "$at_select" | sed -n '/^\.method public O000000o(LTm;)V$/,/^\.end method$/p' | awk '
    /Lan;->O00OoOo0\(\)V/ { count = NR }
    /Lan;->O000oO:LooOOO0o0;/ { adapter = NR }
    /instance-of v1, v0, LOoOOO00;/ { type = NR }
    /if-eqz v1, :fold_notify_done/ { gate = NR }
    /Lan;->O000o0OO:Landroidx\/recyclerview\/widget\/RecyclerView;/ { list = NR }
    /invoke-virtual \{v0, p1, v1\}, LOoOOO00;->foldNotifyUser\(/ { call = NR }
    /^    :fold_notify_done$/ { done = NR }
    /return-void/ { stop = NR }
    END { exit !(count && count < adapter && adapter < type && type < gate &&
                 gate < list && list < call && call < done && stop == done + 1) }'
at_adapter=smali/OoOOO00.8.smali
at_refresh=$(tr -d '\r' < "$at_adapter" |
    sed -n '/^\.method public foldNotifyUser(Ljava\/lang\/Object;Landroidx\/recyclerview\/widget\/RecyclerView;)V$/,/^\.end method$/p')
printf '%s\n' "$at_refresh" | awk '
    /RecyclerView;->isComputingLayout\(\)Z/ { layout = NR }
    /LoOoO0Ooo;->O0000o0O\(I\)/ { row = NR }
    /instance-of .*LoOoooo0;/ { user = NR }
    /LoOoooo0;->O00000Oo:Loo00o0o;/ { model = NR }
    /LoOoooo0;->equals\(Ljava\/lang\/Object;\)Z/ { equals = NR }
    /if-nez v4, :advance/ { skip = NR }
    /LoOoO0OOO;->O00000o\(\)I/ { headers = NR }
    /RecyclerView\$O000000o;->O00000o\(I\)V/ { notify = NR }
    /^    :advance$/ { advance = NR }
    END { exit !(layout && layout < row && row < user && user < model && model < equals &&
                 equals < skip && skip < headers && headers < notify && notify < advance) }'
printf '%s\n' "$at_select" | sed -n '/^\.method public O000000o(LTm;I)V$/,/^\.end method$/p' |
    rg -Fq 'RecyclerView$O00000Oo;->O00000Oo(II)V'
rg -Fq 'RecyclerView$O000000o;->O00000o(I)V' smali/Wm.smali
git -C "$project_dir" diff --quiet 0719cdd9 -- decoded/share_full/smali/Wm.smali

# R13 B1 (#100a): suppress only for quick publish and refresh the backdrop after the source frame.
publish_window="$adaptive/PublishWindow.java"
sed -n '/public static void configure(/,/^    }/p' "$publish_window" |
    awk '/if \(quick\) \{/{ quick = NR } /suppressPrevious\(activity\);/{ suppress = NR }
         /else if/{ full = NR } END { exit !(quick && quick < suppress && suppress < full) }'
sed -n '/public void onActivityResumed(Activity a)/,/^            }/p' "$adaptive/AdaptiveWindow.java" |
    rg -Fq 'PublishWindow.onActivityResumed(a)'
sed -n '/public void onActivityDestroyed(Activity a)/,/^            }/p' "$adaptive/AdaptiveWindow.java" |
    rg -Fq 'PublishWindow.onActivityDestroyed(a)'
sed -n '/private boolean updateGlass()/,/^    }/p' "$adaptive/DetailLayout.java" |
    rg -A 1 -F 'if (suppressed)' | rg -Fq 'if (actions.getVisibility() == VISIBLE) actions.setVisibility(INVISIBLE)'
rg -Fq 'actions.setVisibility(originalActionVisibility)' "$adaptive/DetailLayout.java"
sed -n '/private boolean onPreDraw()/,/^    }/p' "$adaptive/CommentFloorLayout.java" |
    rg -Fq 'capsule.setVisibility(suppressed || scrollHidden ||'
rg -Fq 'registerFrameCommitCallback(' "$publish_window"
rg -Fq 'decor.postOnAnimation(refresh)' "$publish_window"
rg -Fq 'current.invalidateSource()' "$publish_window"
sed -n '/private void invalidateSource(Update reason)/,/^    }/p' "$adaptive/PanelBackdrop.java" |
    awk '/waitingForSourceFrame = false;/{ released = NR } /sourceRefresh = reason;/{ refresh = NR }
         /generation\+\+/{ invalidated = NR } /update\(\)/{ update = NR }
         END { exit !(released && released < refresh && refresh < invalidated && invalidated < update) }'
if rg -q 'PublishWindow;->(onActivityResumed|onActivityDestroyed|suppressPrevious)|setCapsuleSuppressed' \
    smali/Hl.smali 'smali/Hl$O000000o.smali' smali/iz.1.smali smali/com/hengye/share/util/WSUtils.smali \
    smali/Lf.1.smali smali_classes2/zA.smali; then exit 1; fi
# R13 C1 (#100b): exit hook stays directly after the original exit flag in O0000OOo(Z).
test "$(rg -Fc 'PublishWindow;->quickExit(Landroid/app/Activity;)V' "$publish")" -eq 1
sed -n '/^\.method public final O0000OOo(Z)V$/,/^\.end method/p' "$publish" |
    awk '/^    :cond_0$/{ exit_branch = NR }
         /iput-boolean v1, p0, .*->O00oOoOo:Z/{ exit_flag = NR }
         /invoke-static \{p0\}, .*PublishWindow;->quickExit\(Landroid\/app\/Activity;\)V/{ hook = NR }
         END { exit !(exit_branch && exit_flag == exit_branch + 1 && hook == exit_flag + 1) }'
quick_ime="$adaptive/QuickImeMotion.java"
rg -Fq 'extends WindowInsetsAnimation.Callback' "$quick_ime"
rg -Fq 'super(DISPATCH_MODE_CONTINUE_ON_SUBTREE)' "$quick_ime"
sed -n '/public static void panel(/,/^    }/p' "$publish_window" |
    awk '/if \(Build.VERSION.SDK_INT >= 30\) QuickImeMotion.install\(activity, panel\);/{ install = NR }
         /previous.get\(\)/{ source = NR }
         END { exit !(install && install < source) }'
sed -n '/public static void configure(/,/^    }/p' "$publish_window" |
    rg -Fq 'if (!quick && Build.VERSION.SDK_INT >= 30) QuickImeMotion.disable(activity);'
sed -n '/static void resetQuickIme(/,/^    }/p' "$publish_window" |
    rg -Fq 'if (Build.VERSION.SDK_INT >= 30) QuickImeMotion.reset(activity);'
sed -n '/public static void quickExit(/,/^    }/p' "$publish_window" |
    rg -Fq 'if (Build.VERSION.SDK_INT >= 30) QuickImeMotion.exit(activity);'
sed -n '/^-keep class com.hengye.share.ui.adaptive.PublishWindow {$/,/^}$/p' "$adaptive/r8.pro" |
    rg -Fq 'public static void quickExit(android.app.Activity);'
if rg -n '\.animate\(' "$quick_ime" "$publish_window" | rg -v '\.animate\(\)\.cancel\(\);'; then exit 1; fi
sed -n '/private static void resetForScreenSwitch(/,/^    }/p' "$publish_fold" |
    rg -Fq 'PublishWindow.resetQuickIme(activity);'
# R13 D1 (#102): capture the whole source decor and redraw its moving sample with one initial fade.
panel_backdrop="$adaptive/PanelBackdrop.java"
sed -n '/private void update()/,/^    }/p' "$panel_backdrop" |
    awk '/if \(closed \|\| waitingForSourceFrame\) return;/{ gate = NR }
         /decor.getWidth\(\), height = decor.getHeight\(\)/{ size = NR }
         /capture\(decor, width, height, display, update, generation\)/{ capture = NR }
         END { exit !(gate && gate < size && size < capture) }'
sed -n '/private void capture(/,/^    }/p' "$panel_backdrop" |
    awk '/decor.getLocationInWindow\(decorPosition\)/{ origin = NR }
         /new Rect\(left, top, left \+ width, top \+ height\)/{ area = NR }
         /Bitmap.createBitmap\(\(width \+ 3\) \/ 4, \(height \+ 3\) \/ 4,/{ bitmap = NR }
         /PixelCopy.request\(source, area, image,/{ copy = NR }
         END { exit !(origin && origin < area && area < bitmap && bitmap < copy) }'
pre_draw=$(sed -n '/public boolean onPreDraw()/,/^    }/p' "$panel_backdrop")
printf '%s\n' "$pre_draw" | rg -Fq 'update();'
if printf '%s\n' "$pre_draw" | rg -q 'restore\(|capture\('; then exit 1; fi
sed -n '/private void update()/,/^    }/p' "$panel_backdrop" |
    awk '/^[[:space:]]*if \(decor == null\)/{ unavailable = NR }
         /restore\(\)/{ if (!unavailable || redraw) exit 1 }
         /if \(moved\) panel.invalidate\(\);/{ redraw = NR }
         /if \(update == Update.NONE \|\| update == Update.REDRAW\) return;/{ skip = NR }
         /capture\(decor,/{ capture = NR }
         END { exit !(unavailable && unavailable < redraw && redraw < skip && skip < capture) }'
locate_backdrop=$(sed -n '/private View locateSource()/,/^    }/p' "$panel_backdrop")
for guard in 'getBoolean("glass_effect",true)' 'decor.isHardwareAccelerated()' 'decor.isAttachedToWindow()' 'decor.getDisplay()' 'FLAG_SECURE'; do
    printf '%s\n' "$locate_backdrop" | rg -Fq "$guard"
done
if printf '%s\n' "$locate_backdrop" |
    rg -q 'contains\(|region|getWidth\(\)|getHeight\(\)|getLocation|panel\.(getDisplay|isHardwareAccelerated|isAttachedToWindow)'; then exit 1; fi
if rg -q 'WindowInsets|Type.ime\(' "$panel_backdrop"; then exit 1; fi
sed -n '/public static void panel(/,/^    }/p' "$publish_window" |
    awk '/waitForSourceFrame = suppression != null && suppression.source.get\(\) == detail/{ gate = NR }
         /PanelBackdrop.install\(panel, detail.getWindow\(\), surface, waitForSourceFrame\)/{ install = NR }
         /if \(waitForSourceFrame && backdrop != null\)/{ wait = NR }
         /refreshAfterSourceFrame\(/{ refresh = NR }
         END { exit !(gate && gate < install && install < wait && wait < refresh) }'
rg -Fq 'if (!waitForSourceFrame) backdrop.update();' "$panel_backdrop"
rg -Fq 'FIRST_FADE_MS = 150' "$panel_backdrop"
rg -Fq 'fade.setCrossFadeEnabled(true);' "$panel_backdrop"
rg -Fq 'fade.startTransition(FIRST_FADE_MS);' "$panel_backdrop"
sed -n '/private void show(/,/^    }/p' "$panel_backdrop" |
    awk '/frost.snapshot = snapshot;/{ swap = NR } /if \(shouldFadeFirstSnapshot\(originalDrawn, shown\)\)/{ gate = NR }
         /fadeBackground\(panel, original, frost\)/{ panel = NR }
         /fadeBackground\(tools, originalTools,/{ tools = NR }
         /panel.setBackground\(frost\)/{ direct = NR }
         /shown = true;/{ shown = NR }
         END { exit !(swap && swap < gate && gate < panel && panel < tools && tools < direct && direct < shown) }'

# R13 D1 r1: bound next-frame retries and stop waiting if the source frame does not arrive.
rg -Fq 'MAX_CAPTURE_RETRIES = 2' "$panel_backdrop"
sed -n '/public static boolean canRetryCapture(/,/^    }/p' "$panel_backdrop" |
    rg -Fq 'failedCaptures > 0 && failedCaptures <= MAX_CAPTURE_RETRIES'
sed -n '/private void capture(/,/^    }/p' "$panel_backdrop" |
    awk '/PixelCopy.OnPixelCopyFinishedListener finished =/{ listener = NR }
         /if \(closed\) return;/{ closed = NR }
         /ticket != generation \|\| locateSource\(\) != decor/{ current = NR }
         /result == PixelCopy.SUCCESS/{ success = NR }
         /failedCaptures = 0;/{ reset = NR }
         /canRetryCapture\(\+\+failedCaptures\)/{ limit = NR }
         /retryDecor = decor;/{ retry = NR }
         /scheduleUpdate\(decor\);/{ redraw = NR }
         /PixelCopy.request\(source, area, image, finished, handler\)/{ copy = NR }
         /finished.onPixelCopyFinished\(PixelCopy.ERROR_SOURCE_INVALID\)/{ exception = NR }
         END { exit !(listener && listener < closed && closed < current && current < success &&
                      success < reset && reset < limit && limit < retry && retry < redraw &&
                      redraw < copy && copy < exception) }'
rg -Fq 'SOURCE_FRAME_TIMEOUT_MS = 250' "$panel_backdrop"
rg -Fq 'else backdrop.handler.postDelayed(backdrop.sourceFrameTimeout, SOURCE_FRAME_TIMEOUT_MS);' "$panel_backdrop"
rg -Fq 'if (waitingForSourceFrame) invalidateSource(Update.SOURCE_FRAME_TIMEOUT);' "$panel_backdrop"
sed -n '/private void invalidateSource(Update reason)/,/^    }/p' "$panel_backdrop" |
    rg -Fq 'handler.removeCallbacks(sourceFrameTimeout);'
sed -n '/void close()/,/^    }/p' "$panel_backdrop" |
    rg -Fq 'handler.removeCallbacks(sourceFrameTimeout);'

# R13 D1 r2: capture without the panel and wait for a source frame after geometry changes.
can_draw_backdrop=$(sed -n '/private boolean canDraw(/,/^    }/p' "$panel_backdrop")
for guard in 'panel.isHardwareAccelerated()' 'panel.isAttachedToWindow()' 'display.getDisplayId() == sourceDisplay.getDisplayId()'; do
    printf '%s\n' "$can_draw_backdrop" | rg -Fq "$guard"
done
printf '%s\n' "$pre_draw" |
    awk '/update\(\)/{ update = NR } /frost == null && canDraw\(source.peekDecorView\(\)\)\) originalDrawn = true;/{ mark = NR }
         END { exit !(update && update < mark) }'
sed -n '/private void capture(/,/^    }/p' "$panel_backdrop" |
    awk '/cachedSnapshot = new Snapshot\(image,/{ cache = NR }
         /if \(canDraw\(decor\)\) show\(cachedSnapshot\)/{ show = NR }
         END { exit !(cache && cache < show) }'
sed -n '/private void update()/,/^    }/p' "$panel_backdrop" |
    awk '/if \(!canDraw\(decor\)\)/{ drawable = NR }
         /frost == null && cachedSnapshot != null/{ queued = NR }
         /show\(cachedSnapshot\)/{ show = NR }
         /if \(waitsForSourceFrame\(update\)\)/{ wait = NR }
         /sourceWidth = width;/{ if (wait && !new_width) new_width = NR }
         /sourceHeight = height;/{ if (wait && !new_height) new_height = NR }
         /sourceDisplay = display;/{ if (wait && !new_display) new_display = NR }
         /frameWait.start\(\)/{ start = NR }
         /if \(frameWait.ready == Update.NONE\) return;/{ pending = NR }
         /update = frameWait.ready;/{ ready = NR }
         /capture\(decor,/{ capture = NR }
         END { exit !(drawable && drawable < queued && queued < show && show < wait &&
                      wait < new_width && new_width < new_height && new_height < new_display && new_display < start &&
                      start < pending && pending < ready && ready < capture) }'
sed -n '/private final class SourceFrameWait/,/^    }/p' "$panel_backdrop" |
    awk '/finish\(Update.SOURCE_GEOMETRY_TIMEOUT\)/{ timeout_reason = NR }
         /observer.registerFrameCommitCallback\(commit\)/{ register = NR }
         /handler.postDelayed\(timeout, SOURCE_FRAME_TIMEOUT_MS\)/{ timeout = NR }
         /decor.invalidate\(\)/{ redraw = NR }
         /decor.post\(\(\) -> finish\(reason\)\)/{ commit = NR }
         /if \(closed \|\| frameWait != this/{ guard = NR }
         /this.ready = ready;/{ ready = NR }
         /update\(\)/{ update = NR }
         /handler.removeCallbacks\(timeout\)/{ remove = NR }
         /observer.unregisterFrameCommitCallback\(commit\)/{ unregister = NR }
         END { exit !(timeout_reason && timeout_reason < register && register < timeout &&
                      timeout < redraw && redraw < commit && commit < guard && guard < ready &&
                      ready < update && update < remove && remove < unregister) }'
sed -n '/void close()/,/^    }/p' "$panel_backdrop" | rg -Fq 'cancelFrameWait();'

# R12 A–C and R13 B–D: compare protected files and premium checks against the source baseline.
git -C "$project_dir" diff --quiet 0719cdd9 -- \
    decoded/share_full/smali/Hl.smali 'decoded/share_full/smali/Hl$O000000o.smali' \
    decoded/share_full/smali/iz.1.smali decoded/share_full/smali/com/hengye/share/util/WSUtils.smali \
    decoded/share_full/smali/Lf.1.smali decoded/share_full/smali_classes2/zA.smali \
    decoded/share_full/smali/Kk.smali decoded/share_full/smali/oooO0Ooo.51.smali
echo 'Foldable layout and delegate integration checks passed'
