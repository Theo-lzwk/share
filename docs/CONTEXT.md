# Project Context

## R02 C 组（rc.5）

- Material 的 g8 在默认及 sw600dp 均为 72dp。两个详情页的 onCreateOptionsMenu 接入 DetailControls，比例偏好仅控制详情。DetailLayout 在测量时按正文列定位 zq。
- settings、settings-placeholder 和 messages 按当前父窗口判定，宽窗固定均分。设置子页嵌入时只关闭自己；左栏也过滤无目标实例的返回广播。切换设置项时替换右栏。
- 快速评论使用 FoldPublishTheme、20% 黑色遮罩并保留 behind；完整发布使用不透明背景。折叠往返的任务栈、标签与胶囊位置、OnePlus 黑屏原版对照仍待真机验证。

## Baseline And Deliverable

- Original APK: `original/Share.apk`
- Original SHA-256: `53db7765823b1589c1cbe5994463161f49589c8ccc566e9121423163e47509e7`
- Package: `com.hengye.share`
- Version: `3.9.6` (`versionCode 925`)
- SDK metadata: `minSdk 21`, `targetSdk 29`
- Current APK: `output/release/Share_floating_navigation_ui_fixed.apk`
- Previous foldable test APK: `output/release/Share-3.9.6-foldable.1-rc.1.apk` (versioning rules: `docs/VERSIONING.md`)
- Current SHA-256: `f423fa85e1038bcea48531db8714180b05199989611d079f63bbf8912a1094ef`
- Signing certificate SHA-256: `4abaeb3cd7a99ac96985806f1a5f1f2f096504ebd20c834d68fc862d9b5bbe75`

The current APK is installed on the connected test device. It uses the local signing key in `signing/`; future update APKs must reuse this exact key. Credentials are recorded in `signing/Share_floating_navigation_签名说明.md`.

Repository layout and agent rules: `AGENTS.md` (local only, ignored by git). Current task instructions: the highest-numbered `review/R{NN}/` folder (`R{NN}_{topic}.md`; local only, ignored by git).

The main-page search transition is also patched to avoid a brief black frame on Android 16 while preserving the original search screen and back-stack behavior.

The quick-comment editor now converts its window to translucent on Android 16 without calling the removed `Activity.getActivityOptions()` API, so the underlying status detail remains visible above the editor.

## Requested Scope

The primary patch is the legacy main-page bottom navigation, plus narrowly scoped cold-start splash, search-transition, HotSearch inset, theme-synchronization, and hot-page cleanup fixes. Preserve the original ViewPager, pages, publish behavior, login, account storage, request signing, network layer, native libraries, and business data. Do not introduce Compose or replace the original client identity.

Final behavior:

- Floating `186x56dp` opaque capsule with three fixed `62x52dp` tabs.
- Titles are `微博`, `消息`, and `热门`.
- Only the selected tab displays its 20dp icon; icon and title are horizontally centered.
- One `62x52dp` indicator moves between tabs; selection animation remains independent from ViewPager transitions.
- Individual tabs have transparent backgrounds, so the moving indicator is the only click/selection animation.
- The capsule is white when the body theme is light and `#34474E` when the body theme is dark, including live theme changes.
- Downward content browsing accumulates 24dp before hiding the bar; any reverse user gesture restores it immediately.
- Programmatic/non-touch scrolling does not change the bar state.
- IME visibility remains an independent hide condition.
- The capsule and original publish FAB avoid the gesture navigation region, with a 24dp fallback when the legacy target receives zero system inset.
- The system navigation background remains transparent; Android chooses a dark gesture indicator on a light background.
- Cold starts use a dedicated splash that follows system mode: white with dark system-bar icons in light mode, black with light system-bar icons in dark mode, without a second circular icon background or an overlay on the first content frame.
- The “热门 > 发现” first page keeps Weibo hot-search terms and removes the following people/live shortcut row and image recommendation card.
- Both status-detail layout modes use a full-width floating `48dp` action capsule for comment, like, and repost controls, preserving the original action-row content height while adding 16dp side margins, an 88%-opaque theme surface, and the same 24dp user-scroll threshold. The capsule uses the navigation inset for safe positioning, while comment content draws through that inset behind the retained gesture indicator.
- Search result pages use the same `FloatingStatusActionBar` capsule for the dynamically-created discussion / share / shortcut bar. The `rh` template is edge-to-edge with a 48dp height, 16dp horizontal margins, and a 32dp bottom fallback; SearchActivity preserves only the top system inset so the bar is positioned above the gesture indicator.

## Important Patch Locations

- `decoded/share_full/res/layout/b5.xml`: capsule dimensions, centered placement, and base margins.
- `decoded/share_full/AndroidManifest.xml`: assigns the launcher target a dedicated cold-start theme while keeping `StatusActivity` on the normal application theme.
- `decoded/share_full/res/values/styles.xml` and `res/values-v31/styles.xml`: legacy launch background and explicit Android 12+ splash background/icon policy.
- `decoded/share_full/smali/com/hengye/share/ui/widget/third/CustomBottomBar.smali`: binary-compatible `LPC` subclass, delayed item binding, and live theme checks.
- `decoded/share_full/smali/com/hengye/share/ui/widget/behavior/BottomNavigationBehavior.smali`: nested-scroll bridge into the delegate.
- `decoded/share_full/smali_classes3/com/hengye/share/ui/widget/third/FloatingNavigationBarDelegate.smali`: capsule styling, item layout, selection animation, insets, scroll state, and effective body-theme resolution.
- `decoded/share_full/smali_classes3/com/hengye/share/ui/widget/third/FloatingNavigationBarDelegate$ThemeRefreshRunnable.smali`: deferred theme refresh after legacy widget configuration handling.
- `decoded/share_full/smali_classes3/com/hengye/share/ui/widget/third/ImeAwareNavigationBarController.smali`: show/hide animation and combined IME/scroll visibility.
- `decoded/share_full/res/layout/b6.xml` and `b7.xml`: floating status action bar overlay and dynamic bottom safety spacer for both detail modes.
- `decoded/share_full/smali_classes3/com/hengye/share/ui/widget/third/FloatingStatusActionBarDelegate.smali`: status action capsule styling, theme checks, navigation/IME insets, spacer sizing, scroll visibility, and delegation to the same transparent-navigation helper used by the main page.
- `decoded/share_full/smali/com/hengye/share/module/statusdetail/StatusDetailActivity.smali`: mirrors the main page's null Window background and reapplies transparent navigation after creation and configuration changes.
- `decoded/share_full/res/values/styles.xml`: transient translucent theme used while the search window enters.
- `decoded/share_full/smali/com/hengye/share/module/search/SearchActivity.smali`: schedules restoration to an opaque window after the system transition.
- `decoded/share_full/res/layout/rh.xml` and `decoded/share_full/smali/ooO00ooo.22.smali`: search result discussion bar capsule template, fixed height, margins, and capsule-specific nested-scroll behavior.
- `decoded/share_full/smali/ooO0OO00.8.smali`: search result bottom content reservation for the 48dp bar plus spacing.
- `decoded/share_full/smali/com/hengye/share/module/search/SearchOpaqueRunnable.smali`: restores normal opaque Activity behavior after 400ms.
- `decoded/share_full/smali/com/hengye/share/module/search/HotSearchActivity.smali`: disables root/child `fitsSystemWindows`, installs the HotSearch inset policy, reapplies transparent gesture navigation, and disables the Android navigation-bar contrast scrim.
- `decoded/share_full/smali/com/hengye/share/module/search/HotSearchNavigationInsetsListener.smali`: preserves top/side system insets while intentionally consuming a zero bottom inset so the page draws behind gesture navigation.
- `decoded/share_full/smali/ooO0OO00.8.smali`: filters exactly two promotional modules from the initial `231619` hot-discovery response before RecyclerView submission.
- `decoded/share_full/smali_classes2/dta.1.smali`: invokes `Activity.convertToTranslucent()` with a null `ActivityOptions` argument so quick-comment overlays remain compatible with Android 16.

The other files in the same `smali_classes3/.../third/` directory are required synthetic classes and listeners. Keep them together when rebuilding.

## Diagnosed Compatibility Issues

1. `BottomNavigationBehavior` supplies scroll direction as `-1/1`; treating the third argument as nested-scroll type caused every real gesture to be ignored.
2. The active theme resolves `?a3a` to translucent `#33FFFFFF`; the delegate now preserves its RGB while forcing an opaque surface.
3. Legacy tabs are created after the first attach callback; item binding is delayed after window focus so all three children exist.
4. The old tab XML applies top gravity to icons and bottom gravity to titles; the delegate overrides both to center vertically.
5. On the API 36 test device, both navigation-bar and stable insets were reported as zero to this targetSdk 29 app; a 24dp gesture-region fallback is applied and shared with the publish FAB.
6. Android 16 hides the previous Activity surface during its forced top-right search transition, exposing the black task background. The search window now starts translucent and is converted back to opaque after the transition so return navigation remains unchanged.
7. Live theme changes update the legacy widget after its normal configuration callback and can restore its old inner backgrounds. The delegate reads the theme manager's effective body background color, reapplies its owned capsule background, and clears the two legacy inner backgrounds before drawing.
8. `StatusActivity` handles `uiMode` without recreation. Its theme manager can rewrite the navigation bar to an opaque color, so both configuration changes and theme events now reapply the transparent navigation-bar policy.
9. The theme manager field `O0000Oo0` means transparent theme, not dark mode. Theme IDs and View/global `uiMode` values can also disagree with the body during a live change. The delegate therefore derives light/dark state from `O000O0OO`, the effective `theme_background_color` used by the body.
10. `HotSearchActivity` and its CoordinatorLayout both used `fitsSystemWindows=true`, which stopped the page 78px above the bottom of the API 36 test device. A transparent navigation bar therefore exposed the darker window/root background as a separate strip. The Activity now preserves only top/side insets, consumes a zero bottom inset so content draws behind gesture navigation, and also disables the API 29+ contrast scrim.
11. The hot-discovery response mixes the wanted Weibo hot-search grid with two promotional RecyclerView items. Filtering only container `231619` during initial/refresh delivery removes those items without changing other CardList screens or paginated results.
12. The launcher target and main Activity shared the legacy `k6` theme. Android 12+ combined its adaptive-icon launch animation with the old `@drawable/co` starting window, producing a circular icon plate and a dimmed first content frame. A dedicated launch theme now supplies a white background with dark system-bar icons in light mode and a black background with light system-bar icons in dark mode, plus the unmasked Share foreground resource and a transparent icon background before handing off to `StatusActivity`.
13. Android 16 removed the hidden `Activity.getActivityOptions()` method while retaining `convertToTranslucent(TranslucentConversionListener, ActivityOptions)`. The legacy helper swallowed the reflection failure before conversion, leaving the quick-comment Activity opaque; it now passes a null options argument directly to the retained method.
14. The status action controller calls `setBackgroundColor()` on its root during binding. The dedicated floating View intentionally ignores that rectangular background write and owns its rounded drawable, while preserving all child IDs and listeners used by the controller.
15. HyperOS can produce different gesture-navigation surfaces when a detail page combines the legacy main-page helper with modern `Window` edge-to-edge APIs. The status-detail flow now mirrors the homepage exactly: clear the Window background before `super.onCreate()`, turn off only the detail Activity's `activity_base` root `fitsSystemWindows`, then use only `O0O0O0o()` for the transparent navigation color and legacy decor flags.

## Verification Status

Verified on a Xiaomi `24129PN74C`, Android 16 / API 36, 1200x2670, 520dpi, gesture navigation mode:

- Main, message, and hot tab selection visuals.
- Android 16 cold starts captured frame-by-frame: light mode shows a solid white splash with dark system-bar icons, dark mode shows a solid black splash with light system-bar icons, and both transition directly to the matching body without a circular icon plate or overlay.
- Exactly one selected icon and one moving indicator, with no per-tab ripple underneath it.
- Static checks ensure the capsule reads the effective body background and does not independently read system night mode, stale View configuration, fixed theme IDs, or the transparent-theme flag.
- Light cold start, live light -> dark -> light switching, and dark cold start verified on the connected Xiaomi `24129PN74C`; body and capsule remained synchronized throughout.
- Capsule and publish FAB placement above the gesture indicator.
- Transparent system navigation area.
- Down-scroll hide and reverse-scroll restore.
- Status-detail action capsule layout, down-scroll hide, reverse-scroll restore, and preserved quick-comment launch behavior.
- Original page-specific publish FAB visibility.
- Main-page search opens without black frames and returns to the timeline normally.
- Quick-comment editor keeps the underlying status detail and comment list visible above the editor on Android 16.
- Weibo hot-search background extends behind gesture navigation in light and dark cold starts, and a live `uiMode` change does not reintroduce the bottom strip.
- Hot discovery keeps “更多热搜” while the people/live shortcuts and image recommendation card are absent from both the screenshot and accessibility hierarchy.
- APK zip alignment and v1/v2/v3 signatures.
- Original native libraries match the baseline APK byte-for-byte.

Still pending: three-button navigation, IME open/close, rotation, larger font scales, and TalkBack verification.

## 折叠屏验证记录

2026-11-21，三星 SM-F971B，Android 17。ADB 在内屏横向读取到 2448×1848 px、420dpi，系统配置为 w933dp × h704dp、sw704dp。采样时显示级的底部 navigationBars 和 tappableElement 帧为空，左右 systemGestures 各为 78px。此项记录只代表当时的显示状态，应用窗口实际收到的 inset、任务栏展开与常驻仍待实测。

使用与补丁相同的 Jetpack WindowManager 实现，以独立包名、targetSdk 29 注册主页和占位页。在三星内屏和 Android 17 模拟器的 933dp 窗口上，SplitController 均报告 AVAILABLE，占位页成功启动，主 Activity 报告 embedded=true、宽 466dp。三星上的临时程序已移除。

正式包使用仓库现有证书。三星手机上既有 Share 的证书不同，系统拒绝覆盖安装。Android 17 x86_64 模拟器上，仓库悬浮导航基线和折叠屏测试包均在 ARM 转译的 native 启动阶段发生 SIGSEGV。完整 Share 的业务页面、连续开合时的草稿/列表锚点/图片索引、任务栏与系统导航组合、一加 12 的回归检查仍待可安装该证书的 ARM 设备验证。

rc.1 实现使用 WindowManager 1.3.0，主页窗格提供拖动和双击的比例把手，详情菜单提供专注视图切换。三栏大平板、悬停姿态、双向拖放等 P3 项目仍为可选增强。
### R01 A 组 · rc.2（2026-11-21）

窗口监听现由 BaseApplication 安装，每个 Activity 使用自身的 WindowMetrics 和最小宽度；日志标签为 ShareFold。首页、信息流和设置分屏以及占位页已移除。私信继续使用 Embedding。详情页由同一窗口内的正文、评论视图切换布局，可从设置首页或详情菜单调整比例。图库沿用原实例并按旧窗口中心保留长图缩放。

rc.2 的验收范围为静态回归、dex 构建及未签名打包。Fold 8 和 OnePlus 12 的页面交互、连续开合以及 OEM 的封面屏续用策略均待真机。本轮交付报告（本地 `review/R01/reports/Share-3.9.6-foldable.1-rc.2.report.md`，不进仓库）

### R01 B 组 · rc.3（2026-11-21）

首页沿用 rc.2 的 sw600 分界。窄窗口按设备和设置使用玻璃胶囊或 X 通栏，宽窗口使用图标 Rail。两种底栏继续使用原滚动及输入法显隐控制器，正文主题色取自 O000O0OO。顶栏使用原分组标题、菜单和抽屉头像。玻璃效果与底栏样式保存在 adaptive_window。

本轮完成源码和构建验证。此前小米设备的实测记录对应旧版。rc.3 的滑动帧率、实时主题切换、未读圆点、任务栏避让和 F1–F6、P1–P2 交互仍待设备验收。rc.3 交付报告（本地 `review/R01/reports/Share-3.9.6-foldable.1-rc.3.report.md`，不进仓库）

### R01 C 组 · rc.4（2026-11-22）

信息流使用实际容器宽度和当前窗口高度排图；普通手机也使用新尺寸。图库的最小缩放为整图适配，长图另有铺宽默认值。开合时按新窗口重算默认缩放，并复用旧窗口中心对应的原图坐标。视频卡片收到实际视频尺寸后更新比例，播放页沿用现有配置变化声明。私信气泡在附着期间监听会话容器的布局变化。

以上为实现及静态检查记录。Fold 8 的连续开合、OnePlus 12 的手势和视觉回归仍待设备验证，具体窗口和动作见 rc.4 交付报告（本地 `review/R01/reports/Share-3.9.6-foldable.1-rc.4.report.md`，不进仓库）。

### R01 D 组 · rc.4（2026-11-22）

六个登录及账号页面复用 AdaptiveWindow 回调，在页面内容创建后由 LoginCard 调整布局。最小宽度 ≥600dp 或横向窗口宽度 ≥600dp 时，授权页限宽 600dp，其余页面限宽 480dp。原生表单可在键盘上方滚动，窄窗恢复原有布局。静态回归覆盖窗口边界和登录页 smali 基线。Fold 8 的内屏横屏、内屏竖屏和外屏各一次完整登录仍待真机。rc.4 验收步骤（本地 `review/R01/reports/Share-3.9.6-foldable.1-rc.4.report.md`，不进仓库）

### R02 A 组 · rc.5（2026-11-22）

首页导航使用 Activity 当前 WindowMetrics 的宽高，短边达到 600dp 时使用 Rail。配置变化同步计算并在 post 中复查，Decor 尺寸变化及观察视图附着也触发计算。ShareFold 的 sw 是当前窗口短边，cfgSw 是配置值，dsw 是最大显示窗口短边。Embedding 按系统传入的父任务窗口计算。

AdaptiveWindow.canSplit 要求宽 ≥840dp、高 ≥480dp，扣除 12dp 分隔区后较窄一栏 ≥360dp。详情用设置中的比例，私信固定 50:50；关闭仅影响详情。设置分栏留待 C4 接入，当前设置内容按自身宽度居中至 640dp。

基类按显示屏短边重算屏幕方向。达到 600dp 时请求 UNSPECIFIED；小屏按存储的 1（竖屏）、2（传感器横屏）、0（跟随系统）处理。未保存时按铰链传感器能力选默认值；半透明及浮动窗口跳过方向请求。改设置会刷新存活且启用了基类方向策略的 Activity。以上为源码、静态测试及构建记录；设备验收见 rc.5 报告（本地 `review/R02/reports/Share-3.9.6-foldable.1-rc.5.report.md`，不进仓库）。

### R02 B 组 · rc.5（2026-11-22）

首页 StatusActivity.O00O0OO() 由 HomeLayout.edgeToEdge 接管。原抽屉专用 StatusBarUtil 会加 acw、修改正文顶部 padding，再在 android.R.id.content 上加 acx；与 R01 的正文顶部 margin 叠加。首页现在由 AppBar 消费一次实际顶部 inset。玻璃层和正文共用同一坐标系，顶部玻璃在内容列两侧延伸至 Rail 边缘；显示、折叠和反向滚动沿用 AppBar 和列表原有联动。BlurMonitor 统一控制上下两处采样，主题表面色仍来自 tabs.surfaceColor()。

头像展示位与四个 Rail 导航项独立。DrawerStyle 固定现有资料块，保留账号切换、菜单及原点击对象；夜间底色跟随正文表面。布局、Activity 视图树和 WebView 分别关闭系统滚动条。此记录为离线实现与构建结果；实际像素、触控、帧率及一加手势区与主题切换的验收方法见 rc.5 B 组报告（本地 `review/R02/reports/Share-3.9.6-foldable.1-rc.5.report.md`，不进仓库）。

### R02 D 组 · rc.5（2026-11-22）

Ag 绑定卡片时设置 m1 的 1px 分割线，MediaFrame 跟随原主题表面亮度更新线色和图片边框。信息流裁剪覆盖单图、网格每格、视频封面和链接预览的角标层。Em 的 CustomPhotoView 路径使用 FIT_CENTER 基准，PhotoZoom 将原图缩放比例换算为附加矩阵倍率。MediaSizes 和 SSIV 源码保留 rc.4 的长图路径。

GalleryLayout.CORNER_BUTTONS 控制试行布局；false 恢复 rc.4 控件位置。开启时缩略条位于按钮上方，面板显示实时页序和可用的微博正文。rc.5 已生成未签名包，正式路径待签名后可用。像素、手势、帧率及 A–C 设备复测见 交付报告（本地 `review/R02/reports/Share-3.9.6-foldable.1-rc.5.report.md`，不进仓库）。

### R03 A 组 · rc.6（2026-11-23）

Activity 附着时只保留应用有意覆盖的配置。AppCompat 差量保留语言、密度、字号、夜间模式及布局方向等字段，窗口宽、高、最小宽度、方向及 screenLayout 的 SIZE / LONG 位从当前窗口继承。手动语言包装器原先用 setTo 复制整份资源配置，现在只合入选定语言。ShareFold 的 cfgSw 直接读取 Activity 资源，sw 仍来自窗口。

分栏启动按 Activity 实例和 uptimeMillis 防抖，距上次放行满 300ms 可再次启动。单页仍以原锁决定放行。

原主题管理器把同一个背景 Drawable 交给多个页面根视图，设置栏和首页会争用其 bounds。首页绘制前为可复制的根背景保留独立实例，并在边界不符时按根视图实际宽高校正。此机制独立于 cfgSw；它与 rc.5 的 1224px 黑色分界吻合，实际像素及明暗主题仍待设备复核。

### R03 B 组 · rc.6

设置首页的 fold_display_settings 经过原来的分类启动和高亮路径打开 SettingChildActivity，承载 classes3.dex 中的 FoldSettingsFragment。它按名字加载 fold_settings.xml，从当前 Activity 弹出原版单选框。三项仍存于 adaptive_window。设置单选框保持原位置，超过宿主窗口可用宽度时才收窄。

原主题管理器在完成调色后，把当前主题、实际正文底色及次要文字色交给设置占位页。设置左右页都沿用 a7 → rg 的 CommonToolBar，actionBarSize 在常用主题下取 q_（默认 56dp、sw600dp 64dp）；窗口变化时重新解析实际主题属性，避免复用旧 LayoutParams 高度。

fast_scroll_indicator 的设置 XML 与运行时读取默认值均为 false；已保存值优先。上述为离线构建及静态验证结果。窗口顺序、真机动作与截图判据见本地 rc.6 报告 B 组。

### R03 C 组 · rc.6

详情窗口的外层 CoordinatorLayout 与内层 DetailLayout 可共用 a_r。菜单、快捷键和「展开评论」从当前内容树按类型查找，菜单初始化无需等待 attach。评论标签使用详情专用的 DetailTabStrip：b7 承载分栏和单页，ba 承载普通单页的列表内与吸顶副本。共有的 CommonTabLayout 和 g8 沿用原版及 R02 行为。

评论正文起点按条目资源 eo + s4 + ep 计算（默认 60dp）。第一枚图标与正文对齐；标签内部两侧各 12dp、图文间 6dp、相邻标签间 8dp。图标使用信息流的 se、qj、rf；原生文字和计数继续由 Ci / Ki 更新。F3、F5 三种分栏比例及 F1、P1 单页的截图、键盘和手势验收见 rc.6 报告。

### R03 D 组 · rc.6

DrawerStyle 持有右侧两角 16dp 的 GradientDrawable，绘制前同步颜色并检查背景实例。NavigationView 的轮廓同时裁剪抽屉头和列表。信息流普通行和局部刷新都经 Qe.bindDivider，根据当前分割线偏好选取 Ag 的原版 drawable 画法或 MediaFrame.divider 的 1px 细线；后继项类型仍决定 m1 的可见性。

首页标题在窄窗跟随头像右侧，在 Rail 模式对齐微博正文左沿。网格分组菜单从当前窗口和 appBar 的实测边界取位，卡片左侧留 12dp、宽度最多 400dp。GlassCapsule 跨窗口使用屏幕坐标采样 HomeFeed，沿用顶栏的玻璃开关和降级状态。窗口变形时关闭菜单，再次打开时重新量取。设备像素、交互与 ART 验收见本轮报告。

D1 将列宽计算集中在 FeedColumns。首页的 HomeFeed、分页器和列表占满安全内容区。首页和独立列表都在原有左右 padding 上叠加列边距。左右白边容得下 52dp 头像列时，行向 640dp 列左侧延伸一列。独立列表按当前窗口短边决定宽窄模式。图片继续从正文子项的 MeasureSpec 取宽。

FeedRow 保留行根背景的内缩，卡片模式左右各 12dp。以行内容区为基准，头像点击区从 16dp 开始，正文从 68dp 开始，右侧留 16dp。转发块只调整外边距，三个底部操作均分正文宽度。「更多」按竖点可见右沿对齐正文。Rail 标题取当前可见行的正文左沿，窄窗仍跟随顶栏头像。

kp 根使用 FeedRow，Qe、lq 和 ooOooOo0 在原 holder 构造完毕后启用它。原 Bg 构造时仍能在 zp 内找到 vj。随后将同一个 vj 和可选快捷按钮移至标题行，保留原监听。Ag 保存分割线风格、主题、明暗、底色及 drawable 资源，Qe 的完整和局部绑定共用缓存，按下一行类型更新可见性。真机验收矩阵见 rc.6 报告 D1 部分。

### R03 E 组 · rc.6

GalleryActivity 打开九宫格时遍历可见源图。GalleryLayout.remember 展开 LayerDrawable 至末层，忽略占位色及无 ConstantState 的图层，缓存最多 64 张独立的 96×96 像素预览。缺图显示序号，缩略条再次测量时按 StatusImageView.thumbnailKey 核对仍存活的源格，防止复用后串图。

信息流把与图片列表配对的微博传至图库入口，单图与九图共用已有的 kv 归属标签。GalleryActivity 将 getContent() 写入 img_caption；Yl 从参数中取正文并清理内部占位，旧 bm 参数可从 img_status 取回。转发内层取绑定该组图片的原微博。原图加载、普通图与长图的单击和缩放规则沿用 rc.5。

最终未签名 APK、FoldWindowChecks 和七个静态脚本已通过离线验证。灰格当时的实际 drawable 类型、补图时序、动态图表现和信息面板交互均待真机复测。

### R03 签名 · rc.6（2026-11-23）

Claude 逐组审核 A–E（B 组弹窗限宽、D1 卡片留白各返修一次），每组 dex 重建与 Codex 产物逐字节一致，每组和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。`output/release/Share-3.9.6-foldable.1-rc.6.apk` 已签名，v1 / v2 / v3 通过，APK SHA-256 `17a8671e496edb6e99035c94685cb8732d16de10019658f8079f7c862cc9a97e`，证书与 rc.1–rc.5 相同。本轮未连接 Fold 8，没有 Claude 真机初测；F1–F6、P1/P2 真机验收步骤见本地 rc.6 验收清单。


### R04 A 组 · rc.7（2026-11-23）

原版 Sy 会在复用行展开 ViewStub 时直接写 leftMargin / rightMargin。应用关闭 RTL 支持，FeedRow.horizontalMargins 必须同时核对实际生效的左右边距和 start / end，只在有差异时写回四值。此规则覆盖媒体、超话标签及装饰头里的正文子项。

kp.xml 的 acu 使用 QuoteBlock，信息流和两种详情布局共用。FeedRow 测量信息流行时按 acu 当前的左右 padding 抵扣外边距，使引用文字、计数及嵌套媒体对齐正文。详情沿用原位置。QuoteBlock 与 MediaFrame 共用 8dp 圆角，由 MediaFrame.palette 更新浅色 5%、深色 20% 的黑色叠层。A 组的复用、开合和交互仍待真机验收。

### R04 B 组 · rc.7

无背景的 ViewGroup 默认可在硬件绘制中跳过 draw()，只分发子项绘制。GroupMenu.Card 必须在绘制前安装玻璃背景，挂载和预绘制阶段按开关、降级及底色更新配置。16dp 裁剪覆盖卡片及子项。首次布局树显示焦点落在整个 Shell；只有该透明外壳关闭系统默认焦点高亮。

网格弹窗每次打开时用实际卡片宽度扣除网格水平内边距。两个 RecyclerView 分别检查 manager 类型，只对 GridLayoutManager 调用已核对的 O0000o00(I)V 设置 3–6 列。首次与再次打开的像素、四至五字标签及独立列表菜单行为待真机复测。

### R04 C 组 · rc.7

b7 与 ba 的详情标签替换 R03 C2 排法。视口左右各留 eo，按实际三项或四项等分，余数归末格，首图标与评论头像对齐。计数按格宽在原字号、小 2sp 和省略之间恢复或切换。a1h=false 配合详情专用文字行边界定位下划线。

不要在父布局测量中改兄弟视图参数。DetailLayout 测量时只记录 zq 最新宽度和两侧边距，合并投递后再用 setLayoutParams 触发父布局重排。评论栏收起时两个入口均展开并选中评论；已展开时，输入胶囊和零评论的正文按钮沿用原输入流程，已有评论的正文按钮切到右栏评论。

### R04 D 组 · rc.7

看图缩略条沿用九宫格的图片加载器。GalleryLayout 先取 thumbnail(key) 的独立位图，缺图时通过 Pages.loadThumbnail 把固定尺寸的 ImageView 交给 Yl.smali。Yl 读取 Pl.O0000O0o()，经信息流自动加载开关检查后使用 App 的 MA、aB 和 iB。adaptive 只依赖 Pages 接口。格子解绑时通过 Pages.clearThumbnail 清理视图目标。大图、SSIV 和缩放沿用原路径。

图片键晚到时由列表更新触发重新核对，每格仅在键变化时重新绑定。Yl 的翻页回调通知 GalleryLayout 更新白框并按最小距离滚动。两端 16dp 留白位于缩略条内，刘海安全区由 footer 处理。

### R04 E 组 · rc.7

用户选定手动切换深浅模式时关闭「夜间模式跟随系统」。只在手动入口跨模式且开关已开启时写入 com.hengye.share_preferences 的 auto_night_mode_follow_system、使原有缓存失效，并在主线程发短 Toast。自动时段、冷启动判断和同色系主题编辑沿用原行为。设置页监听偏好变更，恢复时再同步开关。

设置占位页使用 CommonToolBar 的 O0000Ooo() 实际背景色，单独着色状态栏，在其下按当前主题 actionBarSize 排顶栏。正文提示居于剩余区域。抽屉使用矩形纯色背景，封面、菜单和底色合成后，仅由 NavigationView 的右侧 16dp 轮廓裁剪。

### R04 签名 · rc.7（2026-11-23）

Claude 逐组审核 A–E（五组均一次通过），每组 dex 重建与 Codex 产物逐字节一致，新增 smali 引用逐条核对无缺失，每组和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。`output/release/Share-3.9.6-foldable.1-rc.7.apk` 已签名，v1 / v2 / v3 通过，APK SHA-256 `41b9cfd0bda17beda70b88bd6476ed6859e8b7fffc4d83e92f065b36691897fc`，证书与 rc.1–rc.6 相同。F1–F6、P1/P2 真机验收步骤见本地 rc.7 验收清单。

### R04 返修 · rc.8（2026-11-23）

抽屉背景必须对 DrawerLayout 报告非不透明：App 的 DrawerLayout（`smali/oOoOo0O0.10.smali` 的 `drawChild`）遇到 `getOpacity() == OPAQUE` 的抽屉背景，会把整个抽屉矩形从正文和遮罩里裁掉，圆角外就露出窗口底色。`DrawerStyle.DrawerSurface` 是只把 `getOpacity()` 改成 TRANSLUCENT 的纯色背景，圆角仍只靠一次轮廓裁剪。

转发块是 X 式引用框：底色同卡片、1dp 细描边（`MediaFrame.quoteColor`）、12dp 圆角（`QuoteBlock.RADIUS_DP`，媒体仍用 `MediaFrame.radius` 的 8dp）。信息流里 FeedRow 把外框放在正文视图边界上，块内对齐正文的几何不变；详情页 FeedRow 不安装，`QuoteBlock` 把外框（轮廓、描边、按压色）从视图两边各收进原内缩的一半（`frameInset`），不改布局和 padding。rc.8 由 Claude 直接修改（用户要求，Codex 额度用完）。

### R05 A 组 · rc.9（2026-11-24）

HomeLayout.BlurMonitor 用 BlurPolicy 判断帧耗时是否严格超过两倍 DEADLINE。120 个滑动帧中超过 12 帧明显掉帧算坏窗口，连续三个才降级，正常窗口清零。两次移动间隔超过 600ms 时丢弃半个窗口的样本，保留连续坏窗口数。每个完整窗口写 ShareFold 日志，降级持续到首页重建。

GlassCapsule 对首页顶栏、底部胶囊、分组卡片的已采样背景用 135/255；图库按钮独立保留浅 158、深 148。FloatingStatusActionBarDelegate.refreshTheme 通知 DetailLayout 在内容层上绘制输入胶囊的采样与阴影，分栏取左侧 reader，单页取列表容器。详情独立读取玻璃开关。StatusPublishActivity.onCreate 在 quick 面板 a1i 的圆角背景就绪后交给 PublishWindow 和 PanelBackdrop，PixelCopy 按当前面板位置复制下层详情窗口，RenderEffect 仅作用于背景快照。两处叠层均为深色 #1C2226、浅色 #F2F3F5、alpha 184。面板缺少可用快照时沿用原底色。


### R05 B 组 · rc.9

网格分组菜单顶边贴齐顶栏底线。GroupMenu.cardEdge 从左上沿两侧和底部画开放路径，两个下角半径为 16dp。Card 用开放路径描边，闭合轮廓用于裁剪标签、GlassCapsule 的菜单采样及 outline、CapsuleShadow 的菜单阴影。阴影从卡片顶边向下裁，Shell 再以顶栏底线裁剪整个绘制区。上角可点，下角的弧外区域按卡外处理。

ooo0o0.O000000o(Z)V 将原位移交给 GroupMenu.slide。Shell 用同一个 250ms 加速减速动画驱动卡片和阴影，按每帧位置重新采样。原遮罩监听恢复滚动位置、完成关闭。窗口尺寸变化仍由 Shell.refresh 调用原 dismiss()。

### R05 C 组 · rc.9

二级页顶栏底色唯一来源是主题解析的正文色 theme_background_color（Ry.O000O0OO），与首页 CustomBottomBar.surfaceColor() 同源。普通二级页读 BarColors.surface()，图标和 D2 的入口为 public static int BarColors.foreground()。设置占位栏沿用 actionBarSize。顶栏与首页 GlassCapsule 共用 0.5dp 底线和明暗描边色。状态栏图标按表面亮度选择，已打开的顶栏、标签和搜索行随主题分发刷新。

首页继续使用玻璃顶栏，看图页、选图器和外部浏览器保留原配色。个人与话题页仅在完全折叠时使用普通顶栏，展开时恢复封面背景和状态栏。搜索框与热门标题根据正文色提亮或加深。搜索仍从透明窗口进入，原 SearchOpaqueRunnable 延迟及键盘流程沿用。

### R05 D 组 · rc.9

详情分栏不再有 `SplitHandle` 拖动条，只保留 50:50 / 42:58 / 58:42 三档固定比例，`SplitPreference.normalizeMode` 将未知值回落为 `equal`。`AdaptiveWindow.canSplit` 仍保留 12dp 判定门槛（`SPLIT_THRESHOLD_GAP_DP`），布局分隔宽为 0（`SPLIT_LAYOUT_DIVIDER_PX`）。两栏交界处在 `DetailLayout.dispatchDraw` 中绘制 1px 细线（不占布局宽、不吃触摸，位于子视图之上、overlay 评论玻璃之下），取色复用 `MediaFrame.dividerColor()`，收起评论或单页时不画。

详情顶栏「分栏比例」「收起评论」按钮改用 `BarColors.foreground()`，与「分享」「⋮」同源并经 `BarColors.watch` 随主题刷新。全应用状态页「刷新试试」按钮（`or.xml`、`p0.xml`、`p3.xml` 的 `@id/h0` `CustomStyleButton`）经 `RetryButton.install` 统一着色：取色来自 `oOoOooO` 经 `BarColors.tabPalette` 分发的 `O000O0o0`（`theme_main_background_color`，评论标签条底色）与 `O000OOo0`（`android:textColorPrimary`，标签条选中文字色），保留原圆角、尺寸与按压 ripple，并随 `BarColors` 主题刷新。`DetailLayout.refreshBarPalette()` 在 `invalidate()` 前同步 `MediaFrame.palette(commentTabs.surfaceColor())`，保证仅打开详情页切深浅色时交界细线及时换色。

### R05 F 组 · rc.9

- **F1 临时耗时日志（rc.11 已整体删除）**：原 rc.9 新增并延至 rc.10 采样的临时诊断类 `adaptive/PerfLog.java` 已在 rc.11 F 组整体删除，同时移除全部 18 处调用点：`adaptive/TopBar.java`（3 处：`watchFirstFrame`、`drawerAvatarReady`、`topBarAvatarCopied`）、`StatusActivity.smali`（4 处：`userAvatarSet`、`homeCreate`、`userProfileCacheBranch`、`loadCachedProfileBeforeFetch` 中的 `userProfileBranch` 及仅供其传参的常量寄存器准备）、`hd.3.smali`（2 处：`userProfileReqOk`/`Fail`）、`ld.3.smali`（1 处：`userProfileReqStart`）、`Te.1.smali`（5 处：`homeFeedCacheSkipped`/`Hit`/`Miss`、`homeFeedNetDelivered`、`homeFeedReqStart`）、`Mf.1.smali`（1 处：`feedAvatar`）、`smali_classes2/pf.smali`（2 处：`homeFeedReqOk`/`Fail`）。`scripts/FoldWindowChecks.java` 与 `scripts/test_foldable.sh` 已改为断言 `PerfLog` 不存在且无残留引用；F2（`StatusActivity.loadCachedProfileBeforeFetch()`）、A1（`TopBar` 头像解包）与 A2（`Te.1` `pendingAutoRefresh`）行为保持不变。
- **F2 冷启动头像缓存优先**：`StatusActivity.onCreate` 的 `Gz.O0000oOo() == true` 分支在调用原版 `ld.O00000o0()` 前新增 `loadCachedProfileBeforeFetch()`，只读 `Gz.O00000oo()`，当缓存用户与头像 URL（`O0000OOo()`）非空时立即调用 `StatusActivity.O000000o(Loo00o0o;)V` 先显示缓存头像；缓存无头像 URL 时保持原行为。不写账号存储、不补填 `oo0O00o.O0000OoO`、不改网络请求。
- **F3（仅调查未改代码）**：首页信息流冷启动缓存链路（`StatusActivity` → `_b.O00Oo00o()` `start_refresh_status` → `Te` → `rf` → `ShareJsonDao`，含 `rf.O00000o0 = true` 主线程同步读最多 10 分片）与 Glide 缓存键（`iB.2.smali` 已剥离精确大小写 `Expires`/`ssig`）的详细结论和 R06 候选方案记于 rc.9 交付报告。

### R05 E 组 · rc.9

- **「Share高级版」只能隐藏不能从 XML 删除的原因（E2）**：设置首页父类 `Hl.O000000o(View,Bundle)`（`smali/Hl.smali` 约 71–86 行，`Xb.O00Oo00()` 返回 `true`）在视图创建后执行 `LooOOo00;->O000000o("Share_Advanced")`（委托 `PreferenceGroup.O00000o0`，遍历全部子项列表 `O000OOoO`，不检查可见性）；若从 `res/xml/g.xml` 删除导致返回 `null`，就会把防篡改标志 `iz.O00000o` 置为 `true`，使 `WSUtils.O000000o(String)` 请求签名直接返回假值 `"bnujkl"`，导致后续网络请求全部失败。因此 `g.xml` 完整保留 `Share_Advanced` 与 `@string/as3`（「分享」），仅在 `Xb.O000000o(Bundle,String)` 末尾对两项调用混淆后的 `setVisible(false)`（`Landroidx/preference/Preference;->O00000oo(Z)V`）。`Hl`、`iz`、`WSUtils`、`Lf`、`zA` 与 `_b.O000o00()` 均未改动。
- **四处主动弹窗与推广处理位置（E3）**：
  1. 启动自动检查更新：`smali/oo0OO0OO.17.smali` 的 `accept(Object)` 保留 `LoOoooOOo;->O000000o()V`，跳过创建 `Lxl` 及 `Lxl;->O00000o0()V`（`xl`/`wl`/`ul.O000000o(Lyl;Z)` 不写任何远程开关或 `billing_service_enable`，只服务更新弹窗并在无更新时转调 `ul.O00000Oo()`），改为直接调用 `new Lul().O00000Oo()`。
  2. 版本升级「支持一下」说明框：`smali_classes2/ul.2.smali` 的 `O00000Oo()` 保留 `versionCode` 写入 `925`（`0x39d`），删除 `LoOoOo000` 对话框及 `Ltl`。
  3. 首次使用 120 秒用户手册提示：同一 `ul.O00000Oo()` 保留 `showUserGuide1.0` 置 `false` 与 `versionCode` 写入 `925`，删除 `Handler.postDelayed(sl, 120000)`。
  4. 首页抽屉底部「开通高级版」推广条：`StatusActivity.smali` 的 `onCreate` 去掉 `_b.O000o00()` 分支及 `O00O0Oo`/`O000OoO`/`LKe`/`LLe` 初始化，改调私有方法 `removeDrawerPromo()`，将 `NavigationView`（`O000Oo0O`）padding 清零、移除 `@id/yo`（`0x7f0a03a9`）并置空 `O00O0Oo` / `O000OoO`（与原版已开通分支一致，不调 `_b.O000o00()`，保留 `DrawerStyle` 布局与圆角）。
- **内屏 Rail 头像位置与回退（E1）**：`HomeLayout.onMeasure` 在 `wide`（Rail）模式下由 `HomeLayout.railItemsBottom` 与 `HomeLayout.railAvatarTop` 计算 `railAvatar` 纵坐标：默认底边位于 `railHeight - bottomInset - 16dp`（`top = railHeight - bottomInset - 72dp`）；若 `top < itemsBottom + 8dp`，一级回退到最后一个按钮下方 `8dp`（`itemsBottom + 8dp`，需满足底边 `<= railHeight - bottomInset`）；仍放不下时二级回退到顶部 `inset`。外屏顶栏头像与 `TopBar` 复制逻辑不变。

### R05 G 组 · rc.9

- **关于页版本号来源与检查更新（G1）**：APK 内 `apktool.yml` 的 `versionName`（`3.9.6`）与 `versionCode`（`925`）保持不改；完整折叠屏构建版本存放在单行文本 `decoded/share_full/assets/foldable_version.txt`（由 `scripts/build_signed.sh` 在 `apktool.jar b` 前按 `SHARE_BUILD_VERSION` 自动写入 `<upstream_version>-<SHARE_BUILD_VERSION>`）。关于页 `smali/Mb.1.smali` 在 `O000000o(Bundle,String)` 中通过 `FoldVersion.label(Context)` 读取该文件首行作为 `version_code` 摘要（读不到或为空时回退 `PackageInfo.versionName`）；`download_update_auto` 用 `Preference.O00000oo(false)` 保持隐藏，`res/xml/h.xml` 其余 5 项删除，只显示「检查更新」与「版本号」。「检查更新」分支改为调用 `FoldVersion.openReleases(Context)`，以 `Intent.ACTION_VIEW` 打开 `https://github.com/Theo-lzwk/share/releases`（无可用浏览器时 Toast 提示，不发网络请求）。
- **去投屏与移除乐播 SDK（G2）**：从播放器顶栏布局 `res/layout/aj.xml`、`res/layout/gm.xml` 及 `MediaPlayerActivity`、`MediaPlayerDetailView`、`oooO0Ooo.51` 中移除投屏按钮 `@id/hm`（`0x7f0a0134`）入口，并将 `ShareMediaPlayerView.O000OO00()` 置为空方法；确认非投屏路径零引用后，已完整删除 `decoded/share_full/smali/com/hpplay/`（834 个 smali）、24 个投屏专用类（`bo.1`、`do.1`–`no.1`、`po.2`–`wo.2`、`vo$*`）、`o00OOO.8.smali` 两处合成 `hpplay` 日志辅助方法、`AndroidManifest.xml` 的 `:lelinkps` 服务/Activity 与 `CHANGE_WIFI_MULTICAST_STATE` 权限、`lib/arm64-v8a/libed25519.so` 以及专属资源 `drawable-xxhdpi/p3.png`、`layout/ef.xml`、`layout/lo.xml`（同步 `public.xml`）。内嵌/全屏播放与迷你窗 `@id/ff` 不受影响。
- **浏览历史提示、「更多」清理与两项卡片设置隐藏（G3–G5）**：`smali/O00O0000.smali` 的 `O00Oo0o0()` 保留 `showHistoryTip` 前 3 次自增计数及第 4 次起 `O00o0O0o()` 的 `status_history` 高级版门槛，仅去掉自动弹框调用，并将 `O00000oO(String)` 帮助文案末尾的「，普通用户可以免费查看3次」删去；`smali_classes2/sj.2.smali` 与 `pj.2.smali` 移除「和阿鸡一起发财」条目及点击/长按处理，删除不可达的 `rj.2.smali`、`qj.2.smali`（`res/layout/kc.xml` 供「更多」其余项共用保留，`zc.smali` 预览卡昵称「阿鸡」无关推广保留）；「微博样式」页 `res/xml/q.xml` 的 `show_status_card` 与 `show_status_card_divider` **只是隐藏**——在 `zc.O000000o(Bundle,String)` 末尾调用 `Preference.O00000oo(false)`，XML 定义、默认值及 `_b` / `Qe` / `Ag` / `Tg` / `StatusActivity` 等所有读取逻辑保持原样不改。

### R05 签名 · rc.9（2026-11-24）

A–C 组由 Codex、D–G 组由 Gemini（Antigravity CLI，沙箱只给 `adaptive/`、`decoded/`、`scripts/` 等目录写权限）实现，Claude 逐组审核通过：每组 dex 重建与执行方产物逐字节一致，E 组受保护文件与基线逐字节相同，G 组删除的 864 个文件逐项核对无残留引用，每组和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。`output/release/Share-3.9.6-foldable.1-rc.9.apk` 已签名，v1 / v2 / v3 通过，APK SHA-256 `f67d1bd327f19f52f88d2f78b85fe6888a3208bd7be7b59a60ecb12a65bc89a6`，证书与 rc.1–rc.8 相同。native 库从 19 个变为 18 个（`libed25519.so` 随投屏 SDK 删除），其余与原版逐字节相同。真机验收步骤见本地 rc.9 验收清单。

### R06 A 组 · rc.10（2026-11-24）

- **A1 侧栏头像解包与占位图识别（#24）**：`adaptive/TopBar.java` 新增 `unwrapAvatar` 循环解包 `LayerDrawable`（覆盖 Glide 交叉淡入 `TransitionDrawable`，深度上限 8 且防自引用），`loadPlaceholders`/`isPlaceholder` 覆盖 `if`/`ig`/`ih` 三种默认占位图（含 `ConstantState` 与同源 `Bitmap` 校验）及 `ColorDrawable`；登出后 `src` 归零触发侧栏回退默认占位图标不残留旧头像。`PerfLog` 埋点本轮保留至 rc.11 删除。
- **A2 首页冷启动缓存优先再顶部刷新（#25）**：`decoded/share_full/smali/Te.1.smali` 新增 `pendingAutoRefresh:Z` 字段与私有方法 `scheduleAutoRefresh()`，配合 `decoded/share_full/smali/Te$AutoRefresh.smali`（`Runnable`）。仅在 `savedInstanceState == null`、`!Gz.O0000oOO()`、`O000oOo == false`、`O000oOoO == false`（`StatusActivity` 冷启动分支，手动切分组与 `vj` 不触发）且 `rf.O00000o() == true` 时置标志并走本地缓存；缓存命中显示列表后清标志并通过 `PullToRefreshLayout.post` 推迟一帧（校验 `isAttachedToWindow()`）调用 `O0000oo(true)` 展示顶部圆圈并走 `Te.O00000oO()` 触发网络刷新与 `PerfLog.homeFeedReqStart()`；缓存未命中清标志走原全屏加载，不重复请求。
- **A3 评论区单图夹宽与自适应测量兜底（#26）**：`decoded/share_full/smali/hh$O00000o.smali` 在调用受保护的 `LLf;->O000000o` 前经 `FeedMedia.clampCommentImageWidth(View, int)` 夹紧宽度（沿父链取评论 `RecyclerView` 或 `DetailLayout.commentsWidth()`，首次未挂载绑定时回退查当前 Activity 的 `DetailLayout`）；`StatusSingleImageView.onMeasure()` 非 `feedMeasure` 分支调用 `FeedMedia.constrainSingle` / `fitWithin` 在超宽时等比缩小，适配切换分栏比例/折叠/旋转且不改动 `Lf.1`、`Sy` 或卡片大图 `Gg$O00000oo`。
- **A4 详情左栏滚动结构与胶囊白条修复（#27、#30）**：`adaptive/DetailLayout.java` 对左栏 `reader (ScrollView)` 开启 `setClipToPadding(false)` 与 `setFillViewport(true)`，并将水平留白 `side = split ? margin : gutter` 从 `reader` 移至 `article`（`reader` 仅留底部 `dp(80)`）；消除胶囊下方白/暗条及左栏留白/短内容底部 `inChild()` 死区，不额外添加触摸拦截（若单图区域真机仍拖不动由后续真机诊断确认）。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.10.report.md`（不进仓库）。

### R06 签名 · rc.10（2026-11-24）

A 组由 Gemini（Antigravity CLI）实现，Claude 一次审核通过：dex 重建与执行方产物逐字节一致，受保护文件（`Hl`、`Hl$O000000o`、`iz.1`、`WSUtils`、`Lf.1`、`smali_classes2/zA`）与基线逐字节相同，`check_refs` missing=0，未签名构建和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。`output/release/Share-3.9.6-foldable.1-rc.10.apk` 已签名，v1 / v2 / v3 通过，APK SHA-256 `2991aade8f3ccee5f1a089b9e16ab4d7450fc45e38a4567fa0345c5f39f6eb2f`，证书与 rc.1–rc.9 相同；native 库 18 个与 rc.9 相同。`PerfLog` 按 R06 第 2 节推迟到 rc.11 删除。真机验收步骤见本地 rc.10 验收清单。

### R06 rc.11 A 组

- **全屏播放器新控制层（`adaptive/PlayerChrome.java`）**：由 `MediaPlayerActivity.installPlayerChrome()` 调用 `PlayerChrome.install(Activity, ViewGroup, View, TextView, TextView, TextView, PlayerChrome$Host)` 挂载至 `@id/a7n`（位于 `@id/aq6` 锁屏 `ViewStub` 之前），运行时重挂原 `oOooo00O` 的 `DefaultTimeBar` 并监听 `@id/a3d`/`@id/a3e`/`@id/a3u` 文本同步 `0:12 / 0:43` 与倍速标签。所有磨砂按钮与胶囊样式集中在 `PlayerChrome.applySurface(View)`（当前深灰半透明 `#8816181C` + 1px `#33FFFFFF` 浅边占位），供 B 组 `VideoGlass` 单点替换；另暴露 `getSurfaceViews()`、`setHoldVisible(boolean)`、`setMoreClickListener(View.OnClickListener)` 给 B/C 组。
- **默认隐藏、单击切换与播完留末帧**：`res/layout/aj.xml` `@id/zy` 改为 `android:visibility="gone"`；`MediaPlayerActivity` 移除 `onCreate`/`O000oo0O` 的 2000ms `O000Oo00` 延迟与 `dispatchKeyEvent` 的 `LoOooo0O;->O0000o00()V`；`oOooo00O.15.smali` 新增 `externalChrome:Z` 字段（仅 `MediaPlayerActivity` 置 `true`），在 `O000000o(I)` 屏蔽旧底栏弹出、在 `O0000Oo()J` 保持进度更新；`ShareMediaPlayerView.O0000oo()`（`MediaPlayerTouchController` 单击回调，`MediaPlayerTouchController` 未改）在 `playerChrome != null` 时转调 `PlayerChrome.onSingleTap()`，否则保留原路径供悬浮窗与详情内嵌使用。`oooO0O.28.smali` 将播放状态转发给 `MediaPlayerActivity.onPlaybackStateChanged(I)`；`MediaPlayerActivity.O0000oOo()` 播完不再调 `O0000OOo(true)`（不弹 `r1.xml`）或 `O00000o0(0)`，仅置 `setReplayState(true)` 并通知 `PlayerChrome`，单击后点播放键或双击均可从头重播。
- **点赞、方向与保留接口**：`MediaPlayerActivity` 实现 `PlayerChrome$Host`，点赞复用 `Loo00O.O0000oOO` + `LPd.O000000o(ZLjava/lang/String;Z)LNla;` + `LooO000Oo(LoOo0Oo0O;)`，在 `onCreate`/`onDestroy` 注册/注销 `LQwa` 并通过 `onStatusLikeEvent(Loo00ooO)` 同步状态与失败回滚。移除 `onCreate` 强制 `O000OOo()` 横屏并在 `Orientation.install` 跳过 `MediaPlayerActivity`，隐藏 `@id/a3g` 旋转钮、禁用隐藏 `@id/a3y` 旧中心播放钮与 `@id/w8` 锁屏钮（保留 `ShareMediaPlayerView.O000O0oo()`、`O000O0oO()` 与 `rc.xml` 供 C 组接入更多菜单）。侧滑退出淡出通过 `ViewTreeObserver.OnPreDrawListener` 跟踪 `SwipeBackLayout` 滑动子视图位移实现，不改动 `bta`/`oOo0OoO`。父类 `oOo0Oo0O.onBackPressed()` 是 `final`，返回键改由 `dispatchKeyEvent` → `PlayerChrome.consumeBackKey` 处理。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.report.md`（不进仓库）。

### R06 rc.11 B 组

- **实时视频磨砂（`adaptive/VideoGlass.java`）**：`PlayerChrome.applySurface(View)` 单点委托 `VideoGlass.applySurface(View)` 为按钮与胶囊挂载 `FrostDrawable`；`MediaPlayerActivity.installPlayerChrome()` 调用 `VideoGlass.attach(Activity, ViewGroup, PlayerChrome)` 并在 `onChromeVisibilityChanged(Z)`、`onPlaybackStateChanged(I)`、`onResume()`、`onPause()`、`onStop()`、`onDestroy()` 转发状态。界面显示时以 `CAPTURE_FPS = 15`、`DOWNSAMPLE_DIVISOR = 8` 复用单张 `Bitmap` 从 `TextureView` 截帧，API 31+ 经隔离的 `GpuBlur`（`RenderNode` + `RenderEffect.createBlurEffect(..., TileMode.CLAMP)`）一次模糊后按窗口坐标（含旋转角）对齐共享绘制，叠加深色半透明与 1px 浅色描边；API < 31 走复用数组纯 Java 两遍盒式模糊；退回 `SurfaceView` 时走 `PixelCopy`（API 24+，带 generation 防并发），失败/不支持/关闭时回退 A 组 `#8816181C` 深色半透明。界面隐藏立即停止并经 `android.util.Log.d("ShareFold", "glass stop frames=<N> ms=<T>")` 记录单行统计（不用 `PerfLog`）；暂停态只截一次；`onStop`/`onDestroy` 停止并释放缓冲。
- **渲染模式单点开关与设置开关**：原版 `aj.xml` 与 `rm.xml` 已通过 `app:a0z="ag5"` 启用模式 2（`TextureView` `oOooo0o0`），`MediaPlayerActivity.onCreate` 与 `MediaPlayerService.onCreate` 现显式写入 `LoOooo0O;->O0000oO = VideoGlass.playerRenderMode()`（`VideoGlass.PLAYER_RENDER_MODE = RENDER_MODE_TEXTURE (2)`），在 `setPlayer()` 前生效、不重建解码器不断流且不影响列表小播放器；回退 `SurfaceView` 只需改 `PLAYER_RENDER_MODE = RENDER_MODE_SURFACE (1)` 并重编 `classes4.dex`。「折叠屏与大屏」设置页（`res/xml/fold_settings.xml` + `SplitPreference`）新增「播放器磨砂效果」，键值存于 `adaptive_window` 的 `player_glass_effect`（默认 `true`），通过偏好监听与 `onResume` 返回播放页立即生效。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.report.md`（不进仓库）。

### R06 rc.11 C 组

- **更多菜单与 Android 12+ 窗口模糊（`adaptive/PlayerMoreSheet.java`）**：`MediaPlayerActivity` 实现 `PlayerMoreSheet$Host`，`@id/g0`（`0x7f0a00f8`）与 `PlayerChrome`「更多」回调 `onMore()` 统一调用 `openMoreSheet()` 打开底部圆角磨砂弹窗（不再直接跳转详情，非微博视频不再隐藏 `@id/g0`），`onDetail()` 与菜单「查看微博详情」统一走 `openStatusDetail()`；`onDestroy()` 主动 `dismiss()` 防止泄漏。弹窗支持点外部、返回键、顶部下滑关闭及横竖屏/折叠动态限宽（横屏上限 400dp、竖屏上限 440dp）；API 31+ 通过隔离的 `BlurHelper` 调用 `Window.setBackgroundBlurRadius` 并监听 `WindowManager.addCrossWindowBlurEnabledListener`，系统关闭跨窗口模糊或用户关闭 `player_glass_effect` 时自动切回深色半透明（`#EB16191F`）。菜单打开期间调用 `PlayerChrome.setHoldVisible(true)` 且视频继续播，关闭后调用 `setHoldVisible(false)` 恢复 3 秒自动隐藏；`PlayerChrome.java` 零改动。
- **菜单功能与锁屏解锁适配**：全部接 App 已有方法——倍速五档（0.5/1.0/1.25/1.5/1.9f，经 `o0o0OoO.O00000Oo`、`oOooO.O000000o(F)` 与 `ShareMediaPlayerView.O000Oo0`，换视频回 1x）、画质（仅 `O00oOooo()` 多码率显示，调 `ShareMediaPlayerView.O00000o`）、静音（`toggleMute` + `PlayerChrome.refreshMute`）、保存视频（`ShareMediaPlayerView.O000O0oO`）、复制视频链接（`hz.O00000o0`）、悬浮窗（原 `@id/ff` 入口，不动 `oooO0Ooo.51` 高级版判断）、锁定屏幕（`ShareMediaPlayerView.O000O0oo`，通过原 `rc.xml` `@id/w6`/`@id/w7` → `LLn.O000000o()` 解锁）与查看微博详情（`StatusDetailActivity.O000000o` + `finish()`）。`decoded/share_full/smali/_n.smali` 在 `ShareMediaPlayerView.playerChrome != null` 时锁屏调用 `PlayerChrome.hide()`、解锁调用 `PlayerChrome.show()` 且始终保持旧侧边钮 `@id/w8` 为 `GONE`，避免解锁后回漏。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.report.md`（不进仓库）。

### R06 rc.11 D 组

- **悬浮窗重做（`adaptive/MiniPlayer.java`）**：`MediaPlayerService` 实现 `MiniPlayer$Host` 并在 `onCreate` 的 `WindowManager.addView` 前调用 `MiniPlayer.attach(...)`（同步设置 `PixelFormat.TRANSLUCENT`、`Gravity.TOP | Gravity.LEFT`、`14dp` 圆角 `ViewOutlineProvider` 裁剪、`ShareMediaPlayerView` 等比不裁切、`oOooo00O.externalChrome = true` 及隐藏旧 `rm.xml` 顶栏/25dp 黑条/旧触控层/旧播完遮罩，不改动 `rm.xml`、`MediaPlayerTouchController` 或 `oooO0Ooo.51` 的 `player_mini` 判断）。界面仅留左上「回到视频」与右上「关闭」两按钮，支持右下角拉动等比缩放（按钮隐藏时同样可拉）、按住直接拖动（超 `touchSlop` 才进入拖动/缩放，避免干扰双击；不自动吸边）、双击暂停/继续（播完双击重播）与单击 150ms 淡入淡出显隐（播放态 3 秒自动隐藏，暂停常显）。默认宽为屏幕短边 70%，最小 30%，最大 `屏宽 - 32dp`（竖片同步受屏高上下 16dp 约束），坐标与宽度记忆在 `adaptive_window` 的 `mini_player_x`、`mini_player_y`、`mini_player_width`；折叠/展开/旋转通过 `MediaPlayerService.onConfigurationChanged` 与 `DisplayManager.DisplayListener` 重新夹紧至新屏幕范围。`oooO0o0.29.smali` 将播放态转发给 `MiniPlayer.onPlaybackStateChanged(I)` 且不再回显旧 `@id/zz`。
- **第 28 项方向解锁与视频路由**：`MediaPlayerService` 3 处 `WindowManager.LayoutParams.screenOrientation` 赋值（`O000000o(MediaPlayerService)`、`O000000o(Configuration)`、`onDestroy`）、`onCreate` 中 `O000O0oo`/`O000O0oO` 初始值及 `oooO0o00.13.smali` 延迟 Runnable 全部改为 `ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED (-1)`，悬浮窗不再锁方向。`MediaPlayerService.O00000Oo(Context, Loo00O, String, Loo00oOoO)` 在 `O000000o == true` 时经 `MiniPlayer.isSameVideo`（优先 `statusId` 兼校验 `mediaId`/`objectId`，缺省按剥离查询参数的规范化视频 URL 兜底）分流：点同一视频调用 `returnToVideoFrom` 置 `O00oOooo = true` 保留静音态与 `IjkMediaPlayer` 无缝回到播放页续播；点别的视频调用 `closeForNewVideo` 同步释放旧解码器并立即移除浮窗后再正常打开播放页，避免异步 `onDestroy` 误清 `oOooOO0o` 新目标。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.report.md`（不进仓库）。

### R06 rc.11 E 组

- **播放页 → 详情页 58:42 固定分栏（`adaptive/Embedding.java`）**：将 `media.MediaPlayerActivity` 移出 `alwaysExpand`（全仓所有视频入口均在全屏容器内，单独打开播放页仍 100% 全屏），新增 `player-detail` `SplitPairRule` 同时配对 `StatusDetailActivity` 与 `StatusDetail2Activity`，通过 `SplitPairFilter.secondaryActivityIntentAction = "com.hengye.share.PLAYER_DETAIL_SPLIT"` 保证仅「详情」胶囊触发；规则固定 `0.58f` + `LEFT_TO_RIGHT`、`minWidthDp = 870`、`minHeightDp = 480`、`maxAspectRatioInPortrait = ALWAYS_DISALLOW`、`clearTop = true`、`finishPrimaryWithSecondary = NEVER`、`finishSecondaryWithPrimary = ADJACENT`。`SplitAttributesCalculator` 经 `splitFractionForTag` 分派，`player-detail` 仅在 `canPlayerDetailSplit(w, h)`（`w > h && AdaptiveWindow.canSplit(w, h, 0.58f)`）时分栏、否则退回 `SPLIT_TYPE_EXPAND`，不读 `SplitPreference`；`settings` / `messages` / `settings-placeholder` 与其他详情入口完全不变。42% 右栏（Fold 8 约 `392dp`）由 `DetailLayout` 自动退回单列详情（正文 + 转发/评论/赞）并隐藏顶栏分栏按钮。
- **不断流播放、退路续播与窄左栏控制层（`MediaPlayerActivity.smali`、`AdaptiveWindow.java`、`PlayerChrome.java`）**：`MediaPlayerActivity.onDetail()` 改调 `openDetailFromCapsule()`（不 `finish()`，优先用缓存 `O000O0Oo` 构造秒开 Intent 或走 `Embedding.createStatusDetailIntent`，并打上 `ACTION_PLAYER_DETAIL_SPLIT`；更多菜单 `onViewStatusDetail()` 保持走原 `openStatusDetail()`）。`onPause()` 在分栏/悬浮窗期间仅保存进度不暂停（`O000O0o` 改至 `onResume()` 清理）；`onStop()` 对非悬浮窗播放安全暂停，仅在 `AdaptiveWindow.hasResumedActivity()` 为真（被应用内页面遮挡而非切后台/锁屏）时置 `resumeAfterReturn = true`；`onResume()` 在外屏/竖屏/直板机退路返回后自动续播（不打扰手动暂停或播完态）；`onWindowFocusChanged(true)` 重置 `oOo0OOoO.O0000ooO` 防连点锁；分栏态禁用左栏 `SwipeBackLayout` 与沉浸隐藏系统栏，并覆写 `onConfigurationChanged` 调用 `O000oo0O()`。`PlayerChrome` 新增 `useLandscapeLayout(w, h, embedded)`（分栏且 `widthDp >= 420dp` 保持 3.1 横屏布局）与 `useCompactLandscape(w)`（`< 600dp` 压缩边距/按钮/胶囊/进度条，适配 Fold 8 541dp 左栏），且分栏态右栏获焦不阻塞 3 秒自动隐藏与 `VideoGlass` 停帧。交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.report.md`（不进仓库）。

### R06 签名 · rc.11（2026-11-25）

A–E 组（视频播放器升级 + 第 28 项）和 F 组（删除 `PerfLog`）由 Gemini（Antigravity CLI）逐组实现，Claude 逐组审核全部通过、无返工：每组 dex 重建与执行方产物逐字节一致，受保护文件（`Hl`、`Hl$O000000o`、`iz.1`、`WSUtils`、`Lf.1`、`smali_classes2/zA`）始终不在改动列表中，`check_refs` missing=0，每组未签名构建都在 Android 37 模拟器上通过 ART 类校验（0 错误）。Claude 修了两处测试写法：`test_foldable.sh` 的版本文件断言不再写死 rc 号（rc.10 签名后版本文件已是 rc.10）；C 组新增的 `@id/g0` 断言 `sed` 范围改成截到标签行 `:cond_0`。`output/release/Share-3.9.6-foldable.1-rc.11.apk` 已签名，v1 / v2 / v3 通过，APK 32,185,444 字节，SHA-256 `133045b4a759f7b510213192a85fc5117877ca036856995fb9f06492a64b8e1a`，证书与 rc.1–rc.10 相同（`4abaeb3c…5bbe75`）；native 库 18 个与 rc.10 相同；正式包 ART 校验 0 错误。rc.10 没有单独装机，rc.11 验收清单已并入 rc.10 第 1–17 项。

### R06 签名 · rc.12（2026-11-25）

rc.11 真机上点视频就崩溃（R07 第 34 项）：A 组给 `MediaPlayerActivity` 加的 `onBackPressed()V` 重写了父类 `oOo0Oo0O` 的 `public final onBackPressed()V`，类加载时抛 `LinkageError`；ART `compile -m verify` 不报这种错误。rc.12 由 Gemini 续跑 A 组对话删掉该重写，返回键改由 `dispatchKeyEvent` → `PlayerChrome.consumeBackKey` 处理（只在竖屏正文展开时拦截），Claude 一次审核通过。审核流程新增 `review/tools/final_override_scan.py`（扫描全部 smali，凡重写 App 父类 `final` 方法即报错，签名前必须 `bad 0`）。`output/release/Share-3.9.6-foldable.1-rc.12.apk` 已签名，v1 / v2 / v3 通过，APK SHA-256 `c93ba25cebdc73a056ec688e38764aaa741d00546b52a11c0236fa4b25a362b6`，证书与 rc.1–rc.11 相同；正式包 ART 校验 0 错误；10:23 装到 Fold 8。

### R07 A 组 · rc.13

- **A1 详情评论胶囊毛玻璃采样修复（#32）**：`adaptive/GlassCapsule.java` 新增 4 参数 `capture(View source, View target, View overlayHost, long frame)` 与 `configureComment(View view, View host, boolean dark)`，采样尺寸沿用 `target`（`commentGlass`）自身宽高，屏幕位置取 `overlayHost.getLocationOnScreen` 叠加 `target.getX()/getY()`，可见性与硬件加速以宿主判断（不再对 overlay 子 View 调 `isShown()`），并在首次采样成功且 `!drawnWithBackdrop` 时触发 `invalidateSelf()`、`target.invalidate()` 与 `overlayHost.invalidate()` 保证重绘且避免 `onPreDraw` 无限重绘；`adaptive/DetailLayout.java` 传 `this` 作为 `overlayHost`，关闭「玻璃效果」回退路径不变。
- **A2 详情左栏 80dp 底部留白迁移（#33）**：`adaptive/DetailLayout.java` 将 `dp(80)` 底边从 `ScrollView (reader)` 移至 `LinearLayout (article)`（`reader.setPadding(0,0,0,0)`、`article.setPadding(side,0,side,dp(80))`），保留 `setClipToPadding(false)` 与 `setFillViewport(true)`，避免 AOSP `ScrollView.canScrollVertically(1)` 误判不可滚导致 `#tb` 与单图区域拖不动。
- **A3 分栏评论列表嵌套滚动与 `scrollUpChild` 同步（#35）**：`decoded/share_full/smali/com/hengye/share/module/statusdetail/StatusDetail2Activity.smali` 的 `O000000o(III)` 将 `RecyclerView.setNestedScrollingEnabled(Z)` 替换为 `DetailLayout.syncCommentNestedScroll(Activity, View, boolean)`；分栏态（`capable == true`）下始终保持评论页 `RecyclerView` 嵌套滚动开启，并通过 `DetailLayout.syncCommentsRefreshState` 在 `setSplit(true)`、`onLayout`、`updateGlass` 与 `dispatchTouchEvent(ACTION_DOWN)` 同步当前 `ViewPager`（`@id/apl`）可见页的 `RecyclerView` 到 `PullToRefreshLayout.setScrollUpChild(View)`（切换转发/评论/赞自动更新），退出分栏（`setSplit(false)`）时清零 `scrollUpChild` 恢复单栏原逻辑。
- **A4 主题根背景源头克隆（#40）**：核查全仓 `oOoOooO.O000o000` 与 `Sy.O0000ooO` 无原地修改后，`adaptive/AdaptiveWindow.java` 新增 `applyThemedBackground(View, Drawable)`，使用 `ConstantState.newDrawable(view.getResources(), view.getContext().getTheme()).mutate()` 为每个根 View 分配独立背景实例（无 `ConstantState` 时安全回退原对象）；`decoded/share_full/smali/oOoOooO.86.smali` 的 `O000000o(View)` 将 `View.setBackground` 替换为该调用，保留 R03 A 组的 `HomeLayout.syncRootBackground()` 不动。交付报告见本地 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.report.md`（不进仓库）。

### R07 B 组 · rc.13

- **B1 播放页/副栏登记表与行内自动播放抑制（#36）**：`adaptive/AdaptiveWindow.java` 在既有 `ActivityLifecycleCallbacks` 的 `onActivityCreated/Started/Stopped/Destroyed` 回调中驱动 `adaptive/Embedding.java` 登记表，按 `WeakReference<Activity>` 追踪两类状态：① 存活的 `MediaPlayerActivity` 及其 `started`（可见）态；② 由 `ACTION_PLAYER_DETAIL_SPLIT` 启动的 `StatusDetailActivity` / `StatusDetail2Activity` 副栏页面及在右栏中继续嵌入打开的二级页面。`Embedding` 公开 `hasAliveMediaPlayer()`、`hasVisibleMediaPlayer()`、`getActiveMediaPlayer()`、`hasAlivePlayerDetailSecondary()`、`isPlayerDetailSecondary(Activity)`、`getAlivePlayerDetailSecondaries()`、`registerPlayerDetailSplitListener(Runnable)` / `unregisterPlayerDetailSplitListener(Runnable)` 供 C 组复用。`decoded/share_full/smali/com/hengye/share/module/video/view/MediaPlayerItemView.smali` 的 `O0000oO()` 在悬浮窗检查后调用 `Embedding.suppressInlineAutoPlay(View)`，当存在可见播放页或位于副栏且播放页存活时直接返回不抢占全局单例 `oOooOO0o`；复核 `MediaPlayerItemView.onDetachedFromWindow` / `O0000o0O` 与 `oOooOO0o.24.smali:304-405` 确认未绑定时不会误杀左栏播放器；保留 `oOooO.22.smali` 的 `SurfaceTexture.release()` 不删。
- **B2 底部胶囊避让与磨砂擦边守卫（#37）**：`adaptive/PlayerChrome.java` 新增 `LAND_BOTTOM_PADDING_DP = 5`、`LAND_COMPACT_BOTTOM_PADDING_DP = 10` 及 `landscapeBottomPaddingDp(boolean)`，非紧凑横屏 `landBottom` 底边距由 `10dp` 调为 `5dp`（Fold 8 F3 16:9 视频 `y=[235, 1612]` 时右下角胶囊由 `y=[1601, 1696]` 下移 `13px` 至 `y=[1614, 1709]`，完整落入下方黑边）；`adaptive/VideoGlass.java` 的 `drawBackdropFor()` 新增 `MIN_BLUR_OVERLAP_RATIO = 0.20f`、`verticalOverlap` 与 `shouldSkipEdgeBlur`，胶囊与视频竖直重叠在 `(0, 20%)` 区间时跳过绘制模糊帧仅绘统一 `FROST_TINT` 与描边。交付报告见本地 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.report.md`（不进仓库）。

### R07 C 组 · rc.13

- **C1 播放器分栏状态、关闭右栏与右栏视频点击路由（#41）**：`adaptive/Embedding.java` 基于 B1 登记表新增 `isPlayerDetailSplitActive(Activity)`、`closePlayerDetailSplit(Activity)`（倒序关闭全部存活副栏及右栏内延伸嵌入式页面，跳过播放页并由 `FinishPrimaryWithSecondary = NEVER` 保证左栏不被连带关闭）、`bindMediaPlayerVideo(...)`、`isSameVideoIdentity(...)` 与 `handleVideoClickInSplitDetail(...)`（并在 `onActivityStopped` 中及时移除已 `isFinishing()` 的副栏并通知监听）；`MediaPlayerActivity.smali` 在 `onCreate` 绑定视频标识、`openDetailFromCapsule` 增加分栏防重守卫并实现 `PlayerChrome$Host` 的 `isDetailSplitActive()`/`onExitDetailSplit()`；`MediaPlayerService.smali` 的 `O00000Oo` 在 `:cond_not_floating` 入口拦截右栏视频点击（同视频关右栏回全屏续播，异视频关右栏与旧播放页后全屏起播新视频，不动悬浮窗分支与高级版判断）。
- **C2 圆形纯图标「详情 ↔ 全屏」按钮（#38、#41）**：`adaptive/PlayerChrome.java` 将横竖屏右下角「详情」胶囊改为圆形磨砂图标按钮（常规 `36dp`、紧凑横屏 `34dp`，经 `registerSurface` 接入 `VideoGlass`），图标非分栏采用 `PlayerMoreSheet` 同款分栏矩形（`contentDescription = "查看微博详情"`）、分栏切换为双向外展全屏箭头 `EXPAND_FULLSCREEN`（`contentDescription = "全屏观看"`，点击关右栏）；通过窗口尺寸变化、`MediaPlayerActivity.onResume` → `PlayerChrome.onResume`、`onWindowFocusChanged`、`show()` 及 `Embedding.registerPlayerDetailSplitListener` 实时刷新并在 `onDestroy` 注销。
- **C3 双指捏合/张开手势（#39）**：核查 `MediaPlayerActivity` 至 `android.app.Activity` 整条父类链 `dispatchTouchEvent(MotionEvent)` 均非 `final` 后，在 `MediaPlayerActivity.smali` 覆写 `dispatchTouchEvent` 前置分发给 `PlayerChrome.onActivityTouchEvent` 并实现 `isTouchLocked()`（检查 `ShareMediaPlayerView.getScreenLockHelper().O00000Oo` 可见性）；`PlayerChrome` 使用关闭 quick scale 的 `ScaleGestureDetector`，于 `ACTION_POINTER_DOWN` 即向下游补发单指合成 `ACTION_CANCEL` 并在 `onSingleTap()` 吸收 `MediaPlayerTouchController` 对 `ACTION_CANCEL` 误排的单击，捏合 ≤ `0.80` 且缩 ≥ `28dp` 触发 `onDetail()`（F3 分栏、F4/F1 普通详情），张开 ≥ `1.25` 且扩 ≥ `28dp` 在分栏态触发 `onExitDetailSplit()`（非分栏无动作），触发后冷却 `500ms` 并轻震，锁屏、竖屏正文展开、更多菜单打开、拖进度条时均不拦截不触发。交付报告见本地 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.report.md`（不进仓库）。

### R07 签名 · rc.13（2026-11-25）

- rc.13 = R07 的 A 组（详情页：#32、#33、#35、#40）+ B 组（播放器分栏稳定性：#36、#37）+ C 组（播放器交互：#41、#38、#39），各组的改动位置见上面三节。
- 2026-11-25 12:25 签名。APK 32,193,636 字节，SHA-256 `29bbd590a75fe7045cd24fd65d9978c36be97945268010e88f0d17e94170fde9`。证书 `4abaeb3c…5bbe75`，与以前相同。
- 检查结果：
  - 正式包在模拟器 API 37 上 ART 0 错误；`final_override_scan` `bad 0`；
  - native 库 18 个；
  - 包里的 `classes4.dex` 和构建产物一致；
  - 密码泄漏检查 0。
- 要记住的边界：
  1. `oOoOooO.O000000o(View)` 现在给每个根 View 设的是主题背景的**复制品**（`AdaptiveWindow.applyThemedBackground`），以后不能再依赖「所有页面共用同一个背景对象」。
  2. 播放页可见时，或者小播放器在播放器分栏的副栏里时，小播放器不会自动播放（`Embedding.suppressInlineAutoPlay`）。`oOooO` 里主动调用的 `SurfaceTexture.release()` 仍然保留（R07 ★Q2）。
  3. 右栏详情里点视频，由 `Embedding.handleVideoClickInSplitDetail` 接管：同一条视频就关掉右栏；另一条视频就关掉右栏和旧播放页，再全屏打开。

### 4.0.0 正式版与签名轮换（2026-11-25）

- 4.0.0 = `3.9.6-foldable.1-rc.13` 的内容 + 新签名。代码和资源没有改，只有 `assets/foldable_version.txt` 变成 `4.0.0`。
- 新证书：`signing/Share_release.keystore`，别名 `share-release`，RSA 4096，CN=Share Foldable，证书 SHA-256 `963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899`。
- 轮换证明：`signing/Share_rotation.lineage`，由旧证书（`share-floating`，`4abaeb3c…5bbe75`）签发。旧证书保留 installed-data / shared-uid / permission / auth 权限，**rollback = false**。
- 4.0.0 的签名方式：旧证书签 v1 / v2，`--next-signer` 新证书签 v3，`--lineage` 加 `--rotation-min-sdk-version 28`。
- 要记住的边界：
  1. 4.0.1 起只用新 key 签名（用户 2026-11-25 决定），不带轮换证明。旧 key 和轮换证明只在重签 4.0.0 这种过渡版时用（`SHARE_SIGNING_LINEAGE`、`sign_and_verify.ps1 -Bridge`）。丢了新 key，已安装的版本就再也不能升级。
  2. 4.0.0 在 Android 9 及以上，用旧 API `GET_SIGNATURES` 读到的仍是最早的旧证书（系统为了兼容这样设计）。4.0.1 起不带轮换证明，升级后系统不再记录旧证书（模拟器实测 `past signatures` 变空），读到的就是新证书；4.0.1 真机验收时要确认登录等功能正常。
  3. APK 内的 `versionName` / `versionCode` 仍是 `3.9.6` / `925`。
- 签名结果：APK 32,197,732 字节，SHA-256 `ef39ef71acd984196030a118cebb484d134f64349b605dd8e7eec22f3df32377`。模拟器 API 37 上 rc.13 → 4.0.0 `install -r` 成功（`firstInstallTime` 不变），`dumpsys package` 里 `past signatures` 有新旧两层；随后 rc.13 覆盖安装被拒（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`）。

### R08 A 组 · 4.1.0-rc.1

- **默认主题「Share 蓝」与去壁纸取色（A1–A3）**：默认主题键名保持 `"elegant_purple"`（`style/jn`），列表显示名在 `decoded/share_full/smali/Kk.smali:607` 由「淡雅紫」改为「Share 蓝」；`colors.xml` 的 `ms`/`mt`/`mu` 与 `styles.xml` 的 `style/jn` 主色/强调色/激活色统一改为 `#ff1b92e2`、按压高亮 `colorControlHighlight` 设为 `#331b92e2`。`night_blue`（`style/ju`）强调色 `o1`/`ny` 及 `nx` 改为 `#ff1b92e2`；`res/values/colors.xml` 全部 21 处 `@android:color/system_accent*` 已清空（5 处强调色 `px`/`o0`/`nz`/`lv`/`n8` 改为 `#ff1b92e2`，7 处被误替的深底/禁用/水鸭青恢复固定值，9 处次级灰字/图标/深色白字恢复固定中性值；保留 `system_neutral1_*` 中性背景色）。浅色首页标题与顶栏图标经 `a3q = @color/px` 呈现 `#1b92e2`。
- **运行时强调色 `BarColors.accent()`（A4）**：`adaptive/BarColors.java` 新增 `DEFAULT_ACCENT = 0xff1b92e2`、`accent()`、`accent(int)`、`normalizeAccent`、`accentWithAlpha`、`onAccent`；`decoded/share_full/smali/oOoOooO.86.smali` 在保留 `BarColors.palette(III)` 前推送权威强调色 `this.O0000o`（而非深色主色 `O000OO0o`）。`SettingsSelection`（实现 `BarColors.Target`）、`PlayerMoreSheet` 开关开启轨道、`PlayerChrome` 竖屏展开链接及 `0x33` 点击高亮、`FloatingNavigationBarDelegate` 强调色、`CustomBottomBar.accentColor()` 均改读 `BarColors.accent()`；内屏 Rail 图标保持黑白 `ink`，`#ff8200` 与 `LIKE_PINK` 保持不变。
- **主题色块与发博 FAB 统一（A5 / #49）**：`decoded/share_full/smali/oOoOO000.4.smali` 的 `O0000o0O()` 将 `accent_color_theme` 默认值由 `0` 改为 `1`，14 个彩色浅色预设默认不再取撞色 `a2y`；`oOoOooO.86.smali` 的 `O00000oo()` 移除 `O0000o0O` 返回 `-1` 纯白分支，统一返回 `O0000o`，使「今夜白」「微博蓝」发博按钮呈 `#1b92e2` 清晰可见；`StatusActivity.O000oo()` 改用 `BarColors.onAccent(O00000oo())` 着色外屏 FAB 图标并在 `onThemeChange` 中实时刷新。
- **主题列表点击后底部黑条修复（A6 / #50）**：根因是 `ThemeListActivity.onThemeChange(LRy)` 调用 `p1.O00000o0(p0)` 写入不透明导航栏色并清除 `LAYOUT_HIDE_NAVIGATION | LAYOUT_STABLE` 后未像 `StatusActivity` 一样补调 `ooO00000.O0O0O0o()`，且旧版 `LoOoo00O0.O00000Oo` 会覆写状态栏与 `fitsSystemWindows`。已移除 `LoOoo00O0.O00000Oo` 分支，在 `p1.O00000o0(p0)` 后补调 `LooO00000;->O0O0O0o()V` 并在末尾调用 `BarColors.pageStatus(p0, BarColors.surface())`。交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。

### R08 B 组 · 4.1.0-rc.1

- **热门页分类栏下移、内屏列对齐与去重（B1 / #42）**：`res/layout/f8.xml` 根容器加 `android:tag="hot_category_root"`；`adaptive/HomeFeed.java`（实现 `BarColors.Target`）经 `isHotCategoryRoot(View)` 识别该容器并施加 `paddingTop = base[1] + extra`，对其子视图以 `extra = 0` 递归（内部 `ViewPager` 列表只加水平 `gutter`、`OOoo` 刷新圈不再下移 `extra`），顶栏展开/收起时分类栏分别贴紧「热门」标题栏与状态栏玻璃条且左右切 Tab 不跳动；内屏分类栏（含右侧编辑钮与 1dp 底线）对齐 640dp 内容列、背景用 `BarColors.surface()`，外屏照旧通栏。新增 `adaptive/HotCategories.java` 并在 `decoded/share_full/smali/ooo0oo0O.31.smali` 的 `O00000o0` 接入：`sanitizeLoaded` 在读出 `CSC%category` 后移除残留虚拟「发现」（`gid="-100"` / `containerid="231619"`）及头部重复「推荐」「热门」并回写修复缓存，`forSave` 在首次保存前剥离虚拟「发现」而不改内存列表。
- **内屏隐藏首页右上角搜索按钮（B2 / #43）**：`adaptive/TopBar.java` 新增 `showSearchMenu(int)` 与 `limitMenu(Activity, Menu, int, int)`，凡 `AdaptiveWindow.useRail(swDp)` 为真时统一隐藏微博、消息、热门三页顶栏 `@id/co`（`0x7f0a007d`），外屏保留；`StatusActivity.smali` 的 `onPreparePanel` 改调 4 参新签名；`adaptive/HomeLayout.java` 在 `wide` 翻转时 `post(invalidateMenu)` 调用 `activity.invalidateOptionsMenu()`。
- **搜索页悬浮磨砂胶囊与 640dp 内容列（B3 / #44）**：不改共用 `b0.xml`/`jn.xml` 结构与 `SearchView.smali`，新增 `adaptive/SearchLayout.java` 仅在 `SearchActivity` 运行时改造搜索栏为独立的 44dp 圆形磨砂返回按钮（`@id/w9`）+ 10dp 间距 + 44dp 全圆角磨砂胶囊（`@id/sp` 含 `@id/nf`/`@id/um`，修正 `sw600dp` 高度溢出并保留焦点父子关系），经 `GlassCapsule.configureSearch`（`commentTint` alpha 184，关闭玻璃开关回退实色 + 描边）与 `CapsuleShadow` 渲染，移除 `@id/i_` 底色/底线与 `CardView @id/i9` 底色/阴影；运行时以 `FrameLayout` 浮于 `@id/aam` 与 `@id/content` 之上，`Sa.1.smali`、`lb.3.smali` 及 `@id/content` 结果流列表统一加 `paddingTop = dp(60)` + `setClipToPadding(false)` 并随当前状态切换采样源，内屏经 `FeedColumns.gutter(..., 24dp, 640dp)` 对齐 640dp 内容列（外屏搜索栏与底部讨论胶囊左右 16dp）；`SearchColors.header` 改为透明底，结果页底部 `FloatingStatusActionBar` 同步对齐内容列；完整保留 `SearchOpaqueRunnable`、`applyContentEdgeToEdge()`、自动弹键盘与 `@id/aaf` 圆形展开动画。交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。

### R08 C 组 · 4.1.0-rc.1

- **移除官方表情包截断、合并日志与 `Cx` 单项查询补全（C1 / #45）**：删除 `decoded/share_full/smali/ooOoooo0.47.smali` 中 `packages.size() > 5` 只留最后 3 包的 `subList` 截断（不动 `LjA`/`gA`/`ooo0000.7` 的请求、签名与登录校验）；在 `decoded/share_full/smali/ooo0000.7.smali` 的 `O000000o(Loo0o0Oo0;Loo0o0Oo0;Z)`（`:cond_9`）与 `O000000o(Ljava/io/File;)`（投递 `LooOooooO` 后）接入 `EmoticonStore.logOfficialPacks` 与 `onOfficialMerged`，经主线程 300ms 防抖在合并进 `LCx.O0000OOo` 后输出一行 `ShareFold` 日志（包数、包 id 与 `O0000OOo` 条目数，不记账号信息）。`Cx.smali` 的 `O000000o(LCx$O00000Oo;)Ljava/lang/Object;` 补查 `LCx.O0000OOo`（`Lnx;->O000000o()`）并在末尾兜底调用 `EmoticonStore.path(String)`。
- **内置微博官方表情包 `EmoticonStore`（C2 / #45）**：新增 `adaptive/EmoticonStore.java`（`adaptive/r8.pro` 显式 `-keep`），只用 `context.getApplicationContext()` 与 `getFilesDir()`（不读受保护 `Liz.O00000Oo`），首次 `path(Context, String)` 时先返回 `null` 并启动单次后台线程解析 `assets/emoticon_extra/index.json`（不联网），未就绪或版本变更时将 1247 张 72×72 WebP 先复制到临时目录并写 `.ready` 标记再原子改名至 `<filesDir>/emoticon_extra/<version>/`，清理旧版本目录后经 `volatile HashMap<String, String>` 发布，异常仅打 `ShareFold` 日志不崩不重试；`Cx.O000000o(Context, Spannable, int, int)` 在 `:cond_4` 后对未命中项调用 `EmoticonStore.path(Context, String)`，复走 `LAx` → `Lox.O000000o` 本地 `FileInputStream` + `BitmapFactory` 解码链路。`Cx.O00000Oo` 与 `EmoticonPicker` 未改（内置包不进表情选择面板）。交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。

### R08 D1 组 · 4.1.0-rc.1

- D1 返工后，`SettingActivity.currentChildFragment()` 只在首次解析时按 tag 恢复实例，此后以字段为准。换页在同一事务执行 op 3 和 op 1；父类保存状态后另存当前子页类。列表原始底边距由 `SettingsSheet` 用弱键表记录，弹窗在父类 `onResume` 返回后恢复系统栏图标。
- **设置单 Activity 承载页（B2 方案，#46）**：`decoded/share_full/smali/com/hengye/share/module/setting/SettingActivity.smali` 父类改为 `SettingChildActivity`（天然兼容 `Tb` 文件夹选择回调与 `gc` 的 `SettingChildActivity` 强转及 `onActivityResult`，`Hl`/`Tb`/`gc` 零改动），实现 `SettingsSheet$Host` 在 smali 侧管理 `ROOT_CONTAINER_ID`（`Xb`，tag `"settings_root"`）与 `CHILD_CONTAINER_ID`（子 Fragment，tag `"settings_child"`）两个 Fragment 容器；原 `O000oo0O()V` 改名为 `closeSettingsActivity()V`、原 `O000oo0o()V` 改名为 `showSettingUpdateDialog()V` 并在 `onCreate` 照旧调用；有意将 `O000oo0O()V` 重写为空方法、`O000Ooo()I` 返回 `0` 以接管 `FragmentActivity.onCreate`；重写 `O000Oo0o()V`（不重写 `final onBackPressed()`）、`O000o00O()`、`O000oOO0()`、`O000o()`、`O00O0Oo()`（始终 `false` 禁用侧滑返回）、`O000oOo()`、`O000oOo0()`、`O00000o0(String)`、`O000ooO0()`（直接关闭整个设置承载页）与 `onConfigurationChanged`。`SettingChildActivity.O000ooO0()` 与 `SettingActivity.onSettingBackEvent` 均移除旧 `Embedding.isEmbedded` 分支。
- **三种显示方式与弹窗框架（`adaptive/SettingsSheet.java`）**：新增 `FoldSettingsTheme`（`styles.xml` + `AndroidManifest.xml` 挂给 `SettingActivity`，保留 `configChanges`）与 `adaptive/SettingsSheet.java`（`r8.pro` 显式 `-keep` `SettingsSheet` 与 `SettingsSheet$Host`，含退路开关 `sheetAllowed()` 默认 `true`）。按当前窗口尺寸在 `onCreate`、`onConfigurationChanged` 与 `AdaptiveWindow.Listener` 原地切换不重建：外屏（`sw < 600dp`）走 `setTranslucent(false)` 不透明整页 + 原版 `CommonToolBar` + 子页右滑进出动画；内屏两栏（`sw ≥ 600dp && w ≥ 840dp`）走透明底部 28dp 顶圆角弹窗（顶空横屏 1/6 / 竖屏 1/10 且 `≥ statusBar + 24dp`，左右各 24dp，最大宽 1200dp，40% 黑变暗层点外部关闭），左栏 38%（300–420dp）放 `Xb` + 1px 竖线 + 右栏默认 `Tb`；内屏单页（`sw ≥ 600dp && w < 840dp`）同弹窗单页，进子页不销毁 `Xb`，返回回 `Xb`。弹窗态 `O000oOO0()`/`O000o()` 返回 `false`，状态栏与导航栏保持透明、图标明暗跟随 `AdaptiveWindow.onActivityPaused` 记录的下层页面，标题由 `SettingsSheet` 绘制并经 `O00000o0(String)` 隔离左栏 `Xb` 与右栏子页标题。
- **配套清理与入口**：删除 `adaptive/Embedding.java` 的 `"settings"` 与 `"settings-placeholder"` 规则（保留 `"messages"`、`"player-detail"` 与 `SettingsPlaceholderActivity` 类）；`AdaptiveWindow` 的 `centerSettings(640dp)`/`refreshSettingsBar` 与 `BarColors.status(View)` 在弹窗模式跳过；`SettingsSelection` 改按 `SettingsSheet.isTwoPane` 与 `SettingsSheet.leftPaneRoot` 标左栏选中项（`BarColors.accent()`）；`Xb.1.smali` 的 `O00000o0` 调 `SettingsSheet.openChild`；`Fk.smali`（`Lrc`）与 `SharePersistentService.smali`（`Lmc`，保留 `PendingIntent` flag `0x8000000`）改调 `SettingsSheet.createIntent` 打开 `SettingActivity` 并带 extra `"fold_settings_initial_fragment"`。交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。
### R08 D2 组 · 4.1.0-rc.1

- `adaptive/SettingsSheet.java` 的首次布局驱动弹窗 260ms 减速滑入。点击「×」、遮罩、两栏返回、单页首页返回和达标下拉统一走 `dismiss()`，以 220ms 加速滑出后调用 `Host.finishHost()`。`gc` 经 `O000ooO0()` 直接结束承载页。
- `SettingActivity.onCreate()` 经 `SettingsSheet.install()` 设置弹窗的系统过渡。API 34 起用 `overrideActivityTransition`，切到整页时清除覆盖；旧版本在创建时及 `closeSettingsActivity()` 调用 `finish()` 后用 `overridePendingTransition(0, 0)`。
- `SheetRootLayout` 根据按下位置判断所在栏、标题行、把手或外层滚动容器。满足滚动顶部和方向条件后用卡片位移更新遮罩；超过高度 25% 或向下速度超过 1000dp/s 时关闭，否则 200ms 回弹。开合和转屏取消当前弹窗动效并保留正在看的页面。
- 顶部把手和 `FoldVersion.label(activity)` 页脚都从 `BarColors.secondary()` 刷新颜色。页脚位于两栏左侧或单页弹窗首页的列表下方，由它预留导航栏高度。外屏整页沿用 D1 的顶栏及子页右滑动效。

### R08 E 组 · 4.1.0-rc.1

- **D2 关闭途中配置变化修复（`adaptive/SettingsSheet.java`）**：`resetSheetMotion()` 在 `closing == true` 时不再清空 `closing`，改为取消动画后直接调 `finishDismiss()`（`finishRequested` 防止重复 `host.finishHost()`）；`onConfigurationChanged()`、`updateMode()` 与 `SheetRootLayout.onSizeChanged()` 均复用该路径，`dismiss()` 同步收起键盘并取消定位高亮。
- **设置搜索索引与 13 条隐藏规则（`adaptive/SettingsSearch.java`）**：首次输入时经 `Resources.getXml()` 读取首页 `g` 及 11 个子页 XML（`fold_settings` 经 `getIdentifier` 读取），收录带 `android:title` 的 `Preference` 与 `CustomPreferenceCategory`，按当前语言标签进程内缓存并打印耗时日志。`HIDDEN_RULE_SOURCES = 13` 与 7 个设置 Fragment smali 内的 13 处 `Preference.O00000oo(Z)V` / `PreferenceGroup.O00000oO(Preference)Z` 一一对应（`scripts/test_foldable.sh` 静态断言校验计数）；其中 `m/recently_visit` 经反射调用 `_b.O000oOoO()` 并在异常时按隐藏处理，同时监听 `hide_often_visit` 变化实时刷新结果。
- **搜索胶囊、软键盘留白与返回顺序（`adaptive/SettingsSheet.java` / `SettingsSearch.java`）**：复用单个 `search.capsule`（44dp 全圆角、`BarColors.raised()` 实底、`HeaderIconDrawable.SEARCH/CLEAR` 矢量图标），弹窗模式位于左栏/首页标题行（`× + 胶囊`），外屏整页保留原版 `CommonToolBar` 并在其下方独立成行（左右 16dp、上下各 8dp，进子页随首页隐藏）。`sheetCard` 设 `focusableInTouchMode` + `FOCUS_BEFORE_DESCENDANTS` 避免打开自动弹键盘；弹窗态设 `SOFT_INPUT_ADJUST_NOTHING` 并按 `WindowInsets.Type.ime()` 给结果列表加底部留白；返回键按「系统收键盘 → 单页/外屏先退子页回结果 → 清空搜索回原列表 → 关页」执行；开合/转屏保留搜索文字与结果并收起键盘，深浅色经 `refreshBarPalette()` 联动刷新。
- **结果点击定位与高亮（`adaptive/SettingsSearch.java` / `SettingsSheet.java`）**：点击首页分类清空搜索并定位首页列表，点击首页子页项只切页不滚，点击子页项/分类经 `navigateToChild()` 打开或复用子页（两栏保留左栏搜索并同步 `SettingsSelection`）。跨页切换时传入旧子页视图 `previousChild`，`locate()` 等待容器出现新子视图与 `RecyclerView` 就绪（超时 1000ms）后按 `android.R.id.title` 匹配并每帧 0.8 屏翻找（上限 30 步），滚至视口上方约 1/3（「微博样式」`zc` 识别外层 `NestedScrollView` 并调 `scrollTo`）；目标行 `ViewOverlay` 叠 `BarColors.accent()` 约 30% 透明度 900ms 淡出，行 detach 或内容变更时立即移除。未改任何设置页 smali 或 XML，交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。

### R09 A 组 · 4.1.0-rc.2

- **A1 非首页信息流首帧居中（#61）**：`adaptive/FeedColumns.java` 移除 `OnLayoutChangeListener` 同步写 padding，改为在 `install()` / `onViewAttachedToWindow()` 按 `resolveWidth(listWidth, parentWidth, rootWidth, windowWidthPx)` 预写水平 padding，并由随 attach/detach 启停的 `ViewTreeObserver.OnPreDrawListener` 在 `needsPadding(...)` 命中时 `setPadding()` 并返回 `false` 取消旧帧重排（配合 `MAX_CONSECUTIVE_CANCELS = 2` 防死循环、`isUnderHomeFeed` 继续跳过首页 `HomeFeed`），避免 `View.layout()` 吞掉 `requestLayout()` 导致的首帧整屏宽或左闪。
- **A2 内屏设置弹窗子窗口 28dp 圆角（#57）**：`adaptive/SettingsSheet.java` 新增 `dialogCornerPx(Context, int)`，仅当宿主 Activity 处于 `SettingsSheet` 弹窗态（`isSheetActive == true`）时返回 `CORNER_RADIUS_DP`（28dp），其余返回原默认值；`decoded/share_full/smali/oOoOo000.5.smali` 仅替换 `O000000o()LO000o;` 约 614 行的圆角读取点，覆盖 `ListPreference`、`MultiSelectListPreference`、`FoldSettingsFragment`、语言、文件夹选择 `Lmx`、夜间时段主框 `LVw` 与侧栏封面选择框（不激活 `O00000o0()` 的 `ChoicePopup.place`；`LoOoOo00o` 加载框与 `Ljha` 表盘选择器不经过 `LoOoOo000`，本轮未改）。
- **A3 看图页默认收起缩略图条（#60）**：`adaptive/GalleryLayout.java` 的 `showThumbs` 初值改为 `false`，保留底部「缩略图」胶囊按钮切换并在同一次看图翻页、转屏、开合期间保持用户选择，单击图片行为不变。
- **A4 内屏左侧栏「设置」「夜间模式」图标（#54）**：`adaptive/HomeLayout.java` 在 `railAvatar` 正上方新增两个 48×48dp 纯 Java 矢量描边按钮（22dp 图标，日间月亮 / 夜间太阳双态，黑白 `ink` 随深浅色变化，带 `tabs.installTooltip` 长按提示与无障碍描述，外屏隐藏），并经 `railBottomLayout(...)` 与 `reparentRailActions(...)` 在矮窗口先压缩间距、再移入 `railScroll` 并避让 `railAvatar`。点击经 `AdaptiveWindow.Tabs` → `CustomBottomBar.smali` → `StatusActivity.openSettingsFromRail()` / `toggleNightModeFromRail()` 直接复用抽屉「设置」跳转与 `O000Oo00.toggle()`（同步抽屉开关状态与 `ManualTheme` 暂停跟随系统逻辑，`isNightMode()` 读取 `LRy.O000o0.O0000o0`）。交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。

### R09 B 组 · 4.1.0-rc.2

- **B1 主题页精简、老用户迁移与自定义强调色归零（#53）**：`decoded/share_full/smali/Kk.smali` 移除「自定义」「今夜白」「微博蓝」「夜间主题详细设置」四行并将末行底部间距标志 `v4` 改为 `1`（`@dimen/ru` 12dp），保留「透明」、全部样式/键名常量与两处 `_b.O000o00()` 校验代码；`decoded/share_full/smali/Ck$O000000o.smali` 将每行右侧「强调色」按钮 `@id/aib` 恒设为 `View.GONE`。`adaptive/ManualTheme.java` 新增 `DEFAULT_THEME = "elegant_purple"`、`isRemovedTheme`、`migrateTheme` 与 `resolveCustomAccent`（恒返回 `0`），由 `decoded/share_full/smali/oOoOO000.4.smali` 的 `O000000o()`（`theme_app`）与 `O00000oO()`（`last_theme_app`）在样式映射前迁移 `white`/`white_blue`/`custom` 并经 `O00000oo`/`O0000O0o` 同步写回缓存与偏好；`oOoOO000.O00000o0(String)` 经 `resolveCustomAccent` 恒返回 `0`，彻底屏蔽历史 `theme_custom_accent_night_color` 覆盖（`theme_custom_accent_color` 随 `custom` 迁移不再生效）。
- **B2 标题栏仅标题文字跟随主题色（#51）**：`decoded/share_full/smali/oOoOooO.86.smali` 停用 `:cond_e` 原版「整条顶栏涂色、前景变白、`O0000ooO = true`」逻辑（使所有 `O0000ooO` 读取点与开关关闭时一致），并在 `BarColors.palette(...)` 前推送 `BarColors.titleTheme(O0000oo0(), O0000o0o(), O0000o0o, O0000oo0)`。`adaptive/BarColors.java` 新增 `titleColor(int)`、`titleColor(View, int)`、`isTitleThemeActive()`、`readableTitle(int, int)`（WCAG 大字 ≥ 3.0:1 沿色相压暗，仅「小草绿」「少女粉」「伊藤橙」微调）与 `shouldTintTitleForPage(String, boolean)`：仅在开关开启且普通浅色主题下对首页标题与右侧箭头/图标（`adaptive/TopBar.java` 挂 `BarColors.Target` + `OnPreDrawListener`）、普通二级页 `CommonToolBar` 标题/副标题（`CommonToolBar.smali:O00000o0(I)` 仅改标题与副标题，不动返回键与 `O00000o` 菜单图标）以及话题页折叠态标题（`TopicHomePageToolbarLayout.smali` + `BarColors.cover`）生效。**个人主页暂不变色**：`PersonalHomePageToolbarLayout.smali` 零改动，`BarColors.shouldTintTitleForPage` 明确排除 `.PersonalHomepageActivity`（展开态与折叠态均保持原色）；设置弹窗 `SettingsSheet` 与其余非标题元素均不经过该出口。交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。

### R09 C 组 · 4.1.0-rc.2

- **C1 失效/冲突设置项隐藏与安全默认值（#56）**：不删任何 XML 节点，在 `Mb.1.smali`（`check_update`，经核查点击调 `FoldVersion.openReleases` 打开 GitHub Releases）、`mc.3.smali`（`remind_by_lights`）、`gc.3.smali`（`navigation_position`、`navigation_hide_on_scroll`、`flat_status_bar`、`navigation_theme_color`、`hide_hot_tab`）、`tc.1.smali`（`navigation_anim`）与 `zc.smali`（`show_status_space`）的 `O000000o(Bundle, String)` 中通过 `Preference.O00000oo(false)` 新增 9 条隐藏规则；同步固定 `_b.O000oo0()→false`、`O000OOo0()→2`、`O000ooo0()→true`、`O000ooOo()→false`、`O00OOo0()→false` 及 `oOoOO000.O0000oO()→true`、`O0000oO0()→true`（`remind_by_lights`、`http_dns`、`video_dns`、`hide_hot_search` 等读取与显示保持不动）；`SettingsSearch.HIDDEN_RULE_SOURCES` 由 `13` 更新为 `22`（跨 8 个 smali 源文件）。
- **C2 勾选框统一为开关与主题色着色（#52）**：`res/xml/i`、`l`、`o`、`p`、`q.xml` 全部 29 处 `CustomCheckBoxPreference` 替换为 `CustomSwitchPreference`，同步修正 `mc.3.smali`、`kc.3.smali`（`CustomSwitchPreference`）与 `tc.1.smali`（`TwoStatePreference`）；`fold_settings.xml` 的 `glass_effect`、`player_glass_effect` 改为 `CustomSwitchPreference`，`FoldSettingsFragment.smali` 将 `PreferenceManager` 的 SharedPreferences 名设为 `"adaptive_window"` 复用原布尔存储并在 `O00000o0` 跳过 `TwoStatePreference`；主题页底部两项（`Kk.smali`/`Gk.smali`）由 `CustomThemeCheckBox` 改为 `SwitchCompat`（保留点击整行 `toggle()`）。`adaptive/BarColors.java` 新增 `switchColors(int, boolean)` 与 `tintSwitch(View)`（开启滑块 `BarColors.accent()`、轨道 `0x4d` 透明，浅/深色关态中性灰），`CustomSwitchPreference.O000000o(LOOOoO00;)` 无条件调用并移除 `oOoOooO.O0000o00()` 门控，主题页两开关同步复用。
- **C3 设置搜索结果按页分组（#55）**：`adaptive/SettingsSearch.java` 新增 `Row` 与纯函数 `groupRows(List<Row>, List<String>)`，缓存设置首页 `groupOrder`；`Rows` 改为双 `viewType`（不可点击的强调色粗体分组头 + 仅显示二级分类副标题的结果行），空组不输出，首页页面名与首页分类名归入各自组而不建「设置首页」组，点击改为按 `rows.getItem(position)` 取对象。
- **C4 卡片风格与分割线固定值（备忘 #14）**：`_b.O00O0oOO()`（`show_status_card`）改为纯黑主题以外固定为卡片风格（不再读偏好）、`_b.O00O0oo0()`（`show_status_card_divider`）固定返回 `false`；确认全仓无绕过两方法的直接读值点，`q.xml` 节点与 `zc.smali` 隐藏规则不变。交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。

### R09 D 组 · 4.1.0-rc.2

- **共用抽取（`adaptive/FeedColumns.java`、`adaptive/HomeLayout.java`）**：`FeedColumns` 抽出 `MIN_GUTTER_DP = 24`、`MAX_COLUMN_DP = 640` 及 `contentGutter(int, boolean, float)` / `contentGutter(View, int, boolean)` 供 A1、D1、D2 共用（不改变 A1 行为）；`HomeLayout` 抽出包内静态方法 `clearToolbarSurface`、`isDarkSurface`、`updateTopBarGlass` 供首页与热搜页共用（不改变首页行为）。`adaptive/r8.pro` 显式 `-keep` `ProfileLayout` 与 `HotSearchLayout`。
- **D1 个人主页内屏对齐与全 6 Tab 适配（#58）**：新增 `adaptive/ProfileLayout.java`，仅在 `PersonalHomepageActivity.smali` 既有 `onCreate` / `onConfigurationChanged` 与 `PersonalHomePageToolbarLayout.smali` 头像 `setTranslationX` 前插入薄调用点（无新增覆写、不触碰标题色）。内屏（`AdaptiveWindow.useRail`）保持封面 `@id/us` 满宽，信息块 `@id/a1m` 与顶栏 `@id/agr` 按 `FeedColumns.contentGutter` 加水平 `padding`（保持折叠态顶栏满宽底色），`CommonTabLayout`（`@id/aeq`）改加左右 `MarginLayoutParams`（避开 `TabLayout.onMeasure` 忽略水平 padding 的限制，全宽背景由父 `AppBarLayout` 同步承接），展开/折叠态头像 `@id/u9` 经 `ProfileLayout.avatarTranslationX` 叠加 `gutter`（折叠小头像落入 `CommonToolBar` 左侧槽位紧邻标题）。递归扫描 `@id/content` 将全部 6 个 Tab（关于 `NestedScrollView`、相册 `O0oOOOO` 3 列网格并兜底异步 `setPadding`、文章 `O00ooo0O`、动态精选/视频 `ooO0OOo0`/`ooO0O0oO`）收进 640dp 列，先录 `FeedColumns.originalPadding` 并对 `FeedColumns.contains(rv)` 让位避免与微博 `O0OO0O0` 及含 `FeedRow` 卡片流双倍留白；`gutter`/简介/标签高度变化时暂置 `infoBlock.lp.height = WRAP_CONTENT` 并触发 `PersonalHomepageActivity.O00000o(this, true)`（`O0000Ooo(true)`）防换行截断；预写 + `OnPreDrawListener` 取消旧帧保障首帧与切 Tab 无闪动；外屏保持原貌。
- **D2 微博热搜页毛玻璃顶栏与内屏 640dp 列（#59）**：新增 `adaptive/HotSearchLayout.java`，在 `HotSearchActivity.smali` 既有 `onCreate` / `onConfigurationChanged` 中 `applyTransparentNavigationBar()` 之后接入薄调用点；`HotSearchNavigationInsetsListener.smali` 与 `applyTransparentNavigationBar()` 逐字不动。运行时钉住 `CommonToolBar`（清 `scrollFlags`）、清 `CommonViewPager` 的 `ScrollingViewBehavior` 并将 `CommonAppBarLayout` 提至 `ViewPager` 之前，在二者间插入全宽 `backdrop` 视图经 `HomeLayout.updateTopBarGlass`（`GlassCapsule.configureTop`）实时采样模糊 `ViewPager`（内外屏均生效；监听 `"glass_effect"` 与 `BarColors.Target`，关闭时退回实色 `BarColors.surface()`）；标题文字继续经 B2 `CommonToolBar.O00000o0` → `BarColors.titleColor` 着色。内屏将顶栏内容、分类 Tab 栏与热搜列表按 `FeedColumns.contentGutter` 收进 640dp 列（外屏全宽，含 `FeedColumns.contains` 避让）；各页列表加 `paddingTop = baseTop + topBarHeight`、`paddingBottom = baseBottom + AdaptiveWindow.bottomInset(...)`、`clipToPadding = false`，`OOoo` 下拉刷新圈设 `translationY = topBarHeight`。交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。

### R10 A 组 · 4.1.0-rc.3

- **A1 统一类名判断与「关于」页 R8 折叠修复（#74）**：`adaptive/AdaptiveWindow.java` 新增 `isClass(View, String)` 与 `isClassName(Class<?>, String)`，统一替换 `ProfileLayout`、`SettingsSheet`、`DetailLayout`、`HomeFeed`、`SettingsSearch`、`SettingsSelection` 中的 androidx 类名字符串比较，修复 `classes4.dex` 里 `ProfileLayout.isNestedScrollView` 与 `SettingsSheet.isScrollableList` 对 `"androidx.core.widget.NestedScrollView"` 比较被 R8 常量折叠为 `false` 的 bug；`scripts/build_adaptive_dex.ps1` 依赖打包保持不变，`scripts/test_foldable.sh` 新增基于 `dexdump` 的 dex 层反汇编断言。
- **A2 夜间切换信息流位置漂移与单步淡出过渡（#76）**：新增 `adaptive/FeedScroll.java` 与 `adaptive/ThemeTransition.java`（均在 `adaptive/r8.pro` 显式 `-keep`）。`StatusActivity.oooOoO()` 将保存偏移的 `View.getTop()` 改为 `FeedScroll.savedOffset(View)`（`item.getTop() - parent.getPaddingTop()`）；`Te.1.smali` 在 `LinearLayoutManager.O00000oo(II)` 后通知 `FeedScroll.onRestoreScheduled`，并与 `HomeFeed.insetLists` 的 `FeedScroll.onPaddingTopUpdated` 联动，在冷启动状态栏 inset 晚到导致 `paddingTop` 二次更新时于当次布局前补调 `scrollToPositionWithOffset`。`StatusActivity.smali` 实现 `ThemeTransition$Host` 并在 `onThemeChange(LRy)` 入口与返回前接入 `intercept` / `onThemeApplied`；前台首页底色变化时由 `BarColors.palette` 提前触发 `PixelCopy`（配 120ms 捕获上限与短暂 `PreDraw` 冻结防半切换帧），将含硬件模糊的旧窗口画面以非拦截 `OverlayView` 盖于 `decorView` 顶层，待新 `Te` 列表首帧布局绘制完成后 180ms 淡出（非微博 Tab 160ms 兜底、1000ms 硬超时、连点清理不叠层不泄漏）；不改 `Je`、`ManualTheme` 与抽屉开关同步。
- **A3 外屏首页重建菜单图标染色（#77）**：`adaptive/BarColors.java` 新增 `toolbarInkReady` 标记与 `homeMenuInk()`（仅在收到 `oOoOooO` 推送的 `LoOoOooO.O0000oo0` 后返回有效色值，推送前返回 `0` 避免误用 `DEFAULT_ACCENT`）；`adaptive/TopBar.java` 在 `limitMenu(Activity, Menu, int, int)` 末尾对所有可见 `MenuItem` 及 `ActionMenuView` 溢出按钮图标先 `mutate()` 再 `setTint(ink)`，确保夜间模式下内屏合到外屏后搜索、发微博与溢出图标与顶栏其他图标同色。
- **A4 左侧栏底部按钮间距收紧（#75）**：`adaptive/HomeLayout.java` 将「设置」「夜间模式」按钮尺寸调整为 `48×42dp`（`RAIL_ACTION_WIDTH_DP = 48`、`RAIL_ACTION_HEIGHT_DP = 42`）、按钮间隙 `2dp`（中心距 44dp）、与底部头像间距 `10dp`（`RAIL_ACTION_AVATAR_GAP_DP = 10`），头像位置不变并保留矮窗口三档避让逻辑，`FoldWindowChecks` 同步更新。交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R10 B 组 · 4.1.0-rc.3

- **B1 发微博页顶栏头像免染色（#65）**：`adaptive/BarColors.java` 新增 `isBitmapDrawable(Drawable)`、`shouldTintNavIconForPage(String, boolean)` 与 `shouldTintToolbarIcon(View, Drawable)`，识别 `BitmapDrawable` 及其包装（`DrawableWrapper`/`LayerDrawable`/`DrawableContainer`/反射 `getWrappedDrawable`）并清除残留 tint/colorFilter，同时跳过 `.StatusPublishActivity` 导航占位图染色。`decoded/share_full/smali/com/hengye/appbase/ui/widget/common/CommonToolBar.smali` 仅在 `O00000o0(I)`（`getNavigationIcon()`）与 `O00000o(I)`（直接子 `ImageView`）加条件跳转，右上角 `ActionMenuView` 菜单图标、标题文字与其他页面返回箭头不变，受保护文件 `Lf.1.smali` 零改动。
- **B2 表情面板按实际宽度重算（#70）**：新增 `adaptive/EmoticonLayout.java`（`adaptive/r8.pro` 显式 `-keep`），按 `EmoticonPicker` 自身实测宽度计算列数与格宽（`SIDE_PADDING_DP = 8`、`MIN_CELL_DP = 48`、`TARGET_CELL_DP = 56`、`MAX_CELL_HEIGHT_DP = 54`、`ICON_SIZE_DP = 30`、`VERTICAL_SPACING_DP = 2`，外屏 475dp 为 8 列、内屏 640/704/933dp 为 11/12/16 列，恒保证最右列不裁切）。`EmoticonPicker.smali` 在构造末尾与 `protected onSizeChanged(IIII)V`（父类链 `LinearLayout → ViewGroup → View` 非 `final`）调用 `syncEmoticonLayout`，刷新所有已创建 `GridView` 页、子格与底部分类栏按钮宽（`isInLayout()` 时补 `post` `requestLayout`）；`EmoticonPicker$O00000Oo.smali` 与 `EmoticonPicker$O000000o.smali` 分别接入 `configureGrid` 与 `bindCell`（含复用格更新 `AbsListView.LayoutParams(MATCH_PARENT, cellHeightPx)`）。
- **B3 内屏发微博配图紧凑圆角网格（#71）**：新增 `adaptive/PublishLayout.java`（`adaptive/r8.pro` 显式 `-keep`），在 `GridGalleryEditorView.smali`（构造、创建「+」格与 `public onSizeChanged(IIII)V`，父类链 `RecyclerView → ViewGroup → View` 非 `final`）与 `GridGalleryEditorView$O000000o$O000000o.smali` 接入调用点。内屏（`AdaptiveWindow.useRail(swDp)` 且宽 ≥ `360dp`）补 `5dp` 右内边距并按 `125dp` 格上限算列（F4 6 列 / F3 8 列，缩略图与「+」框边长约 `110dp`，落在 `96–120dp`），`@id/d4` 挂 `PaddedRoundRectOutline(8dp)` 裁切圆角、「+」框切为自适应深浅色的 `AddTileDrawable`（8dp 圆角虚线框）、`@id/d5` 删除钮切为 `36dp` 热区内的右上角 `22dp` 半透明深色圆形白色 ×（`CloseBadgeDrawable`）；外屏还原为 3 列、直角、`cellWidth / 4` 原删除钮与原 `@drawable/b5`，拖拽排序、预览、删除与加图逻辑不变。交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R10 C 组 · 4.1.0-rc.3

- **C1/C2 个人主页磨砂收起顶栏与封面圆底按钮（#63、#79）**：新增 `adaptive/ProfileTopBar.java`（`adaptive/r8.pro` 显式 `-keep`），在 `BarColors.cover` 仅对 `.PersonalHomepageActivity` 分流（`TopicHomePageActivity` 完全不受影响），并在 `PersonalHomePageToolbarLayout.smali` 接入 `statusBarScrimColor`、`shouldUseLegacyScrim` 与 `moreIconColor` 三处薄调用（不增覆写，零 `titleColor` 引用）。毛玻璃开启时在 `PersonalHomePageToolbarLayout` 内 `@id/a00` 后插入满宽 `BackdropView`（紧跟 `toolbar.getBottom() - (statusBarInset + toolbarHeight)`，收起最后 25% `frostedAlpha` 淡入）：通过解包 `@id/us` 实测 `Drawable`（含 Glide `TransitionDrawable`）区分有封面图（单次 `120×48` 降采样 + 3 遍盒式模糊缓存，兼容 `HARDWARE` 位图，叠 `#78181A1F` 与 `0.5dp` 细线）与无封面图（`#E01A1D23` 深色毛玻璃 + 细线），用户名、`⋮` 与状态栏图标均固定纯白并屏蔽旧 `statusBarScrim` / `LLf.O000000o`；毛玻璃关闭时退回原 `BarColors.cover` 浅/深色实底顶栏。展开态为返回键 `ImageButton` 与 `ActionMenuView`（经 `AdaptiveWindow.isClass` 识别）内 `⋮` 按钮挂接 `CirclePlateDrawable`（38dp `#59000000` 圆底 + `#40FFFFFF` 细白边，实现 `Drawable.Callback` 保留波纹与热区），随按钮布局同步跟踪内屏 `gutter`/开合/转屏，收起按 `1 - fraction` 同步淡出。
- **C3 顶栏溢出/子菜单圆角毛玻璃（#68、#66）**：新增 `adaptive/GlassMenuPopup.java`（`adaptive/r8.pro` 显式 `-keep`），仅在 `O00OooO0$O000000o.smali` 与 `O00OooO0$O00000oO.2.smali` 覆写非 `final` 的 `public O00000o()Z` 调用 `beforeShow`/`afterShow`（不动 `O00o00OO.4.smali`，不影响 `Spinner`）。同时兼容 `StandardMenuPopup`（`LO00OoOO`）与 `CascadingMenuPopup`（`LO00OOoo`），统一 16dp 圆角、10dp 柔和阴影、距右边缘 ≥ 8dp、`PopupBackgroundView.setClipToOutline(true)` 裁切按压态不溢角；毛玻璃开时 API 31+ 通过 `PixelCopy` + `RenderNode` 仅在圆角内做单次实时模糊（不用 `FLAG_BLUR_BEHIND`），毛玻璃关退回浅白/深灰实心圆角卡片；不包装 `ListAdapter`（保留 `LO00Oo00o` 强转），直接读取实时 `BarColors.foreground()/secondary()/accent()` 为菜单项文字、图标与分隔线着色，不重建 Activity 即可随深浅色切换。
- **C4 移除个人主页时间轴 FAB（#64）**：核查 `PersonalHomepageActivity;->O000oo0o` 全部 6 处字段引用（区分同名关注方法 `O000oo0o()V`）及下游 `OO0000O`、`O0OO00` 均已判空安全后，在 `PersonalHomepageActivity.smali` 的 `O00000Oo(Loo00o0o)` `:cond_4` 跳过 `@id/ns`（`0x7f0a0218`）FAB 创建（保留 `const v2, 0x7f0a0189` 与旧类 `oOo000O0.2`/`OOO000`/`res/menu/y.xml`），内外屏不再显示且不影响首页发博 FAB。
- **C5 个人主页「微博」Tab「全部」行紧凑间距（#78）**：`decoded/share_full/res/layout/gy.xml` 上下 padding 改为 `4.0dip` 并设 `android:minHeight="36.0dip"`；`adaptive/ProfileLayout.java` 新增 `adjustedWeiboListTopPadding`，在 `applyTabContainers` 中早于 `FeedColumns.contains` 跳过分支执行，仅当列表包含 `@id/px` 且 `paddingTop == @dimen/e9` 时清零 10dp 额外顶距，内外屏一致且不影响纯黑 AMOLED 与其他 Tab。交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R10 D 组 · 4.1.0-rc.3

- **D1 外屏信息流紧凑档与文字测量同步（#62）**：`adaptive/FeedColumns.java` 新增外屏/内屏两档密度常量、`isCompactOuter(swDp)`、`RowDensity`、`feedTextWidth`、`resolveSyDimensions`、`cardInsetRect` 与 `measureSyStaticLayoutWidth`（仅 `!AdaptiveWindow.useRail(swDp)` 生效，内屏、详情页与行距不变）：外屏卡片左右 12→6dp、上下 6→4dp（卡片间 12→8dp）、卡片内左右 16→12dp，头像上方与正文/配图/转发块/底部操作栏空白各减 2–3dp；`adaptive/QuoteBlock.java` 新增 `applyFeedPadding` 将外屏转发块水平内边距封顶 10dp 并同步缩紧上下内边距（兼容纯黑无卡片模式）；`decoded/share_full/smali/Sy.smali` 在 `O000000o(Context)`、`O000000o(View)` 与 `O00000o0(Spanned, Z)` 接入上述出口摆脱静态缓存；`adaptive/FeedRow.java` 实现 `AdaptiveWindow.Listener` 动态重包卡片 `InsetDrawable` 并在 `onMeasure` 按实测 `bounds.width` 重造 `ShareTextLayoutView` 的 `StaticLayout`，保障所有走 `FeedRow` 的外屏列表开合后即时重测、不提前换行、不被裁切。
- **D2 草稿箱行内操作与右上角「清空」（#72）**：`adaptive/FeedRow.java` 新增 `enableDraft(View)`（仅 `decoded/share_full/smali/ooOooOo0.45.smali` 调用，普通信息流仍走 `enable` 不变），保留「重发」`@id/hd`，将 `@id/v1` / `@id/vj` 替换为纯 Java 绘制的单色线条 20dp 铅笔（编辑）与垃圾桶（删除）图标（40dp 点按热区，次要前景色随深浅色同步）；`decoded/share_full/smali/ooOooO0o.44.smali` 拦截 `@id/vj`（`0x7f0a0335`）点击并走 `StatusDraftActivity.O00000Oo` 弹出「删除这条草稿？」（「取消」「删除」）确认框（长按 `ooOooo.55.smali` 同步复用同一确认框，确认后走原删库删条目逻辑并补判空）；`decoded/share_full/res/menu/w.xml` 移除 `@drawable/r6` 改为文字 `android:title="清空"`（未动 `strings.xml`/`public.xml`，原全清确认框不变，深浅色由 `CommonToolBar` 正常着色）。
- **D3 内屏「关注」页收进 640dp 中间列（#73）**：新增 `adaptive/FollowingLayout.java`（`adaptive/r8.pro` 显式 `-keep`，实现 `BarColors.Target`），在 `decoded/share_full/smali/com/hengye/share/module/profile/myfriend/MyFriendActivity.smali` 的 `onCreate` 与新增非 `final` 覆写 `onConfigurationChanged` 接入 `install`/`onConfigurationChanged`；复用 `FeedColumns.contentGutter`（最小 24dp、最宽 640dp）对齐顶栏内容、`CommonTabLayout`（同步 `CommonAppBarLayout` 通栏底色）与五个 Tab（关注的人、最新发博、经常访问、推荐、超话），经 `AdaptiveWindow.isClass` 命中每页第一层纵向 `RecyclerView` 即停止递归（不进横向头像条，对 `FeedColumns.contains` 让位），外屏保持原貌。交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R10 E 组 · 4.1.0-rc.3

- **内屏发微博页四按钮底部圆角弹窗（#67，`adaptive/PublishSheet.java`）**：复用 `adaptive/SettingsSheet.java` 的把手、圆角（28dp）、遮罩（`0x66000000`）、动效（260/220/200ms）与拖拽判停规则（仅放开包内可见并在 `SettingsSheet.isSheetActive` 联动 `PublishSheet.isSheetActive`，`SettingsSheet` 自身行为不变）；`adaptive/r8.pro` 显式 `-keep` `PublishSheet`。仅在 `sw ≥ 600dp` 且来自发微博页（Intent extra `"fold_publish_sheet"`）时启用，外屏与非发微博页入口保持 100% 原样。
- **三页 Activity 弹窗（`MatisseActivity` / `AtUserActivity` / `HotPageActivity`）**：`AndroidManifest.xml` 仅为这三页加 `android:theme="@style/FoldSettingsTheme"`（`AlbumPreviewActivity`、`SelectedPreviewActivity`、`UCropActivity` 不动）；`StatusPublishActivity.smali` 在 `@` 按钮、输入 `@`（`O000000o(StatusPublishActivity, Z)`）、`#` 按钮及新增非 `final` 覆写 `startActivityForResult(Intent, int, Bundle)` 中为白名单三类打标并处理低版本进场过渡（不动 `Lka.smali` / `GridGalleryEditorView.smali` 及其余 11 处 `AtUserActivity` 调用点）。三页接入 `installActivity`、`handleActivityBack`（`AtUserActivity`/`HotPageActivity` 覆写 `O000Oo0o`，绝不覆写 `final` 的 `LoOo0Oo0O.onBackPressed`；`MatisseActivity` 复用非 `final` 的 `onBackPressed`）、`interceptFinish`、`onActivityResume/ConfigChanged/Destroy`；弹窗宽 `min(屏宽 - 48dp, 640dp)`、高 75%，搜人/搜话题走 `SOFT_INPUT_ADJUST_NOTHING` + `top >= statusBar + 24dp` 限位 + 列表底部 IME 内边距防止键盘顶出屏外，确认结果沿用原 `setResult`/`finish` 回调链路；外屏冷启走 `restoreOpaqueActivity` 退回不透明原页，内屏合外屏原地退回全屏不透明保留选中状态。
- **同窗口表情底部圆角浮层（`EmoticonPicker`）**：`StatusPublishActivity.onClick` 在 `0x7f0a00fc` 调用 `PublishSheet.toggleEmoticon`（外屏回落原 `EmoticonPicker.O0000O0o()`）、`0x7f0a020d` 调用 `dismissEmoticonIfOpen`、`O000Oo0o` 调用 `handleEmoticonBack`、`onConfigurationChanged`/`onDestroy` 同步清理。内屏于 `android.R.id.content` 挂约 380dp 高的底部圆角浮层承载原 `EmoticonPicker`（B2 `onSizeChanged` 自动按弹窗宽重排），同窗口保焦点与光标支持连续点多表情，注册 API 33+ `OnBackInvokedCallback` + `LoOo0Oo0O` 返回监听代理 + 可见性兜底防空罩残留，关闭后归还 `EmoticonPicker` 并恢复 `StatusEditText` 焦点与软键盘；合到外屏立即无动画收起还原内联。交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R10 F 组 · 4.1.0-rc.3

- **F1 选图弹窗关闭动画返回保护（#67，`adaptive/PublishSheet.java`）**：`handleActivityBack(Activity)` 在 `sheet.closing || sheet.finishBypass` 时直接 `return true`，不改写 `MatisseActivity` 已设定的 `RESULT_OK` 结果也不重复 `dismiss()`。
- **F2 表情弹窗返回代理 `Object` 方法与引用移除（#67，`adaptive/PublishSheet.java`）**：`registerBackHooks` 的 `InvocationHandler` 优先判断 `m.getDeclaringClass() == Object.class` 并转发至 `handleProxyObjectMethod`（`equals` 判 `==`、`hashCode` 返回 `System.identityHashCode`、`toString` 返回固定标识），仅接口自身 `boolean` 方法走返回关闭；`unregisterBackHooks` 改倒序按 `==` 下标移除，防止列表残留、误删其他监听或 `hashCode` 空指针。
- **F3 信息流文字内容区宽度扣减（#62，`adaptive/FeedRow.java`）**：新增 `childContentWidth` 并在 `onMeasure` 对正文 `text`、转发 `quoteText` 及内联评论子项（`kf.xml` `@style/k7` 左右各 5dp 内边距）统一扣除各自左右 margin 与 padding，修复内联评论 `StaticLayout` 比实际内容区宽约 10dp 的右端裁切问题（核实 `text` 正常态等于 `bounds.width`、`quoteText` 无额外内边距时值不变，不改行距）。
- **F4 关注页外屏状态完整还原（#73，`adaptive/FollowingLayout.java`）**：首次安装缓存 AppBar 原始背景（宽屏用 `BarColors.surface()`，非宽屏恢复原背景而非清空为 `null`），并通过 `baseClipToPadding` 与 `targetClipToPadding(baseClip, gutter)` 仅在 `gutter > 0` 时关闭列表 `clipToPadding`、非宽屏恢复原值，确保多次开合后外屏完全不变。不改 smali、Manifest 与资源文件；交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。

### R11 A 组 · 4.1.0-rc.4

- **A1 发微博页内外屏开合复位与表情弹窗防空白（#94、#95，`adaptive/PublishFold.java`、`adaptive/PublishSheet.java`）**：新增 `PublishFold`（`adaptive/r8.pro` 显式 `-keep`），严格限定仅作用于 `StatusPublishActivity`（普通模式、快捷模式与快捷展开均按各自原值恢复，不改原版 `EmoticonPicker.O0000OOo()`，私信/评论/弹幕不变）。在 `EmoticonPicker.smali` 的 `O000000o(View,int)`、`O00000o0(Z)`（`setSoftInputMode(3)` 前）、`O000000o(ZZ)`（锁高前）、`O000000o()`、`O0000OOo()`、`O000000o(Z)` 与 `setVisibility` 插入薄调用点，并在 `StatusPublishActivity.smali` 已有 `onActivityResult` 中插入日志点与 3 处 `scheduleResultKeyboard`（无新增方法覆写）。同一次锁定仅首次记录锁定对象 `height`/`weight` 与窗口 `softInputMode`，分别由 `O000000o()` 清窗口锁、`O0000OOo()` 清高度锁；仅在 `AdaptiveWindow.useRail` 翻转（内外屏切换）时推进 `switchGeneration` 并复位：即刻无键盘恢复关闭 `EmoticonSheet`、取消 80ms/100ms（`onActivityResult` 与 `Ltx`）/200ms（`O000O0Oo`）过期回调、去父容器 `LayoutTransition` 隐藏内联面板并清 `translationX/Y` 与 `alpha`、恢复记录的 `height`/`weight`/`softInputMode`、按新窗口重算 `minimumHeight`、收键盘并 `requestApplyInsets()` + 重排；同屏转屏与 `uiMode` 变化维持原行为。`EmoticonSheet.open()` 移出前清原父 `LayoutTransition`，加入后清零位移与透明度（含首帧与 `PickerHostFrame.dispatchDraw` 兜底）。关键节点与回调均输出 `ShareFold` 日志（不含用户内容）。
- **A2 外屏表情图标缩小修复与诊断日志（#94，`adaptive/EmoticonLayout.java`、`EmoticonPicker$O000000o.smali`）**：保持格子 `MATCH_PARENT` 宽度（与 `GridView` 列槽一致）与 30dp 图标/原列数间距规则，在每次 `sync` 及 `isInLayout()` 延后回调中对所有已挂接格子执行 `cell.forceLayout()` 与 `grid.forceLayout()`/`requestLayout()`；`EmoticonPicker$O000000o.getView` 保留原 `bindCell` 并新增 `afterBindCell` 按父 `GridView` 实宽校准水平 padding 并在 `measuredWidth` 与当前列宽不一致时强制重测；`Metrics` 与 `cacheMatches` 同时比对 `widthPx` 与 `density`（内外屏复位时亦 `invalidate`）；按每轮 `sync` 一组输出 `ShareFold` 日志（`emo_onSizeChanged`/`emo_configureGrid`/`emo_bindCell`/`emo_preDraw`）。r1 返工补齐 `logState` API 23 门控、`Window.setAttributes` 恢复原 `softInputMode`、全量 100ms `Ltx` 回调列表取消、`android.R.id.content` 常驻尺寸监听、`AdaptiveWindow.isClassName` 页面判定及一次性 `OnPreDrawListener` 的保存 observer + detach 摘除。交付报告见本地 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。

### R11 B 组 · 4.1.0-rc.4

- **B1 多 Tab 搜索结果页 Tab 栏避让与防重复留白（#88，`adaptive/SearchLayout.java`）**：在 `setup()` 中按资源 id `"do"` 缓存 `appBarId`，在 `scanResultTree()` 命中 `ew.xml` 的 `AppBarLayout (@id/do)` 后由 `applyAppBarLayout()` 施加顶部 `barZoneHeightDp()`（60dp）与左右 `contentGutter`（内屏 640dp 中间列，外屏全宽，覆盖 `CommonTabLayout`、「+」按钮行与可选头卡）padding 并由 `applyAppBarSurface()` / `applyPalette()` 同步 `BarColors.surface()` 全宽底色，保留 `ViewPager` 的 `appbar_scrolling_view_behavior` 且不设 `translationY`。新增 `hasResultAppBar(View)` 放进共用的 `applyListInsets()`（`listTopPadding`）与 `"OOoo"` 刷新指示器处理（`refreshIndicatorOffset`），使带 Tab 分支整体只让一次 60dp，而无 Tab 的单列表结果与落地页 `@id/aam` 保持原有 60dp 顶距；`onPreDraw()` 接入 `FeedColumns.shouldCancelDraw` 避免动态插入首帧闪动。
- **B2 个人主页封面「⋮」圆底居中（#80，`adaptive/ProfileTopBar.java`）**：新增 `circleCenterX`，`CirclePlateDrawable.draw()` 对无文本且带左 `compoundDrawables[0]` 的 `TextView`（`ActionMenuItemView`）改按 `boundsLeft + paddingLeft + iconWidth * 0.5f` 计算圆心，解决 `ActionMenuItemView.onMeasure` 仅改写 `paddingLeft` 导致的圆底右偏；返回键 `ImageButton` 与收起淡出行为不变。
- **B3 个人主页收起磨砂延伸至状态栏（#81，`adaptive/ProfileTopBar.java`）**：`insertBackdrop()` 为 `backdropView` 设 `fitsSystemWindows(true)` 跳过 `oO0000o.onLayout()` 下推；`syncBackdropGeometry()` 改用同父坐标系公式 `backdropTranslationY(toolbar.getBottom(), totalH, backdropView.getTop())`（无 `Math.max(0f, ...)` 截断），`statusBarInset()` 在 API 30+ 同时取 `statusBars() | displayCutout()` 顶部 inset，使内外屏完全收起时有/无封面磨砂层顶边严格落于窗口 `y = 0`；75% 淡入门控、关闭玻璃退回原版及顶栏控件位置不变。r1 返工将 `SearchLayout.applyGeometry()` 改为返回 `boolean` 交由 `onPreDraw()` 统一拦首帧、收紧 `@id/do` 判定须经 `AdaptiveWindow.isClass` 为 `AppBarLayout` 且与 `@id/apl` 同级（列表须在 `@id/apl` 下），并使 `CirclePlateDrawable` 仅以 `getBounds().width()` 为准（0 时回退原算法）。本组未改 smali 与布局 XML，交付报告见本地 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。

### R11 C 组 · 4.1.0-rc.4

- **C1 发微博页返回箭头恢复与头像移至标题左侧（#91，`adaptive/TopBar.java`、`adaptive/BarColors.java`、`decoded/share_full/smali_classes2/ow.2.smali`、`adaptive/r8.pro`）**：受保护文件 `Lf.1.smali` 零改动；`Lf.1.smali:1985` 本就先设 `0x7f0802c8`（`round_arrow_back_24`），在下游 Glide 目标 `ow.2.smali` 既有的 `O000000o`（异步头像回写）与 `O00000o0`（清理置 `null`）两方法插入调用点（零新增覆写、零反射）。经 `TopBar.isPublishToolbar`（`AdaptiveWindow.isClassName` 匹配 `com.hengye.share.module.publish.StatusPublishActivity`）仅拦截发微博页：异步回调调用 `TopBar.wrapPublishAvatar`（清 tint + 30dp 圆形 center-crop `Portrait`）→ `Toolbar.setLogo(Drawable)` → `TopBar.stylePublishAvatarLogo`（30×30dp、6dp `marginEnd`、`clickable=false`、`focusable=false`），清理回调仅 `Toolbar.setLogo(null)` 释放位图而不动返回箭头「←」；非发微博页（含 `O000oo00`）走 `:original` 原分支不变。`BarColors.shouldTintNavIconForPage` 改为 `!isBitmap`（使发微博页「←」与其他二级页同色着色），`shouldTintToolbarIcon` 以 `TopBar.isAvatarDrawable || isBitmapDrawable` 及零反射 `TopBar.unwrapPortrait` 保证圆形头像免染色；切号走同一链路自动刷新，快捷发博展开后同步生效。
- **C2 发微博配图样式与列数内外屏统一（#83，`adaptive/PublishLayout.java`）**：移除 `isInnerMode`、`AdaptiveWindow.useRail` 及 `spec.inner` / 旧样式回退分支，内外屏统一使用 8dp 圆角缩略图、`CloseBadgeDrawable`（22dp 圆 ×、36dp 热区）、`AddTileDrawable`（8dp 圆角虚线「+」框）、右侧 `5dp` 补齐与 `max(3, ceil((width - 5dp) / 125dp))` 列数算法（F1 外屏约 4 列 ~110dp，快捷评论 `f1.xml` 外层 300dp、实际网格约 240dp 为 3 列约 73dp（96dp 下限在窄弹窗做不到），F4 6 列 / F3 8 列不变，0 宽回退 3 列）；`GridSpec` 缓存键与两处自绘 Drawable 同步校验 `density`，开合后经 `GridGalleryEditorView.onSizeChanged → syncAdaptiveGrid` 立即重排，拖拽/预览/编辑/删除/加图不变。交付报告见本地 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。
- **C 组返工 r1（#91 切号头像同步、`Portrait` 裁切范围）**：`ow.2.smali` 构造方法在 `invoke-direct LFA;-><init>(II)V` 之后调 `TopBar.onPublishAvatarRequest(View, Object)Z`（仅发微博页返回 true，并把该 target 记为 toolbar 的当前请求，`WeakHashMap<Object, WeakReference<Object>>`），返回 true 时 smali 里 `setLogo(null)` 清掉旧账号头像（`adaptive/` 编译 classpath 无 `androidx.appcompat`，不用反射）；`O000000o` / `O00000o0` 在 `isPublishToolbar` 后再判 `TopBar.isCurrentPublishAvatarRequest`，不是当前请求就直接 `return-void`，不能回落 `setNavigationIcon`。作用域判断统一走 `TopBar.isPublishActivityType(Class)`（`AdaptiveWindow.isClassName`）。`Portrait` 只有 `wrapPublishAvatar` 创建的实例（`centerCrop = true`）做等比居中裁切，抽屉 / 侧栏头像保持 `image.setBounds(getBounds())`。

### R11 D 组 · 4.1.0-rc.4

- **D1 Matisse 文件夹下拉（#92）**。`nla.1.smali` 初始化 `GlassMenuPopup` 的共用圆角表面，`mla.1.smali` 在点击显示前后接入定位和裁切，`MatisseActivity.smali` 在原拖拽转发监听外加同样的处理。每次按 `@id/ab6` 的实测右边缘加 8dp，结合选图内容区和可见窗口计算宽高。右侧保留至少 12dp，空间不足时收窄。长相册名需要夹紧且有水平重叠时，下拉放到标题下方。相册项继续使用 Matisse 主题颜色和原适配器。
- **D2 @ 选人搜索与横屏尺寸（#93）**。`Sm.smali` 初始化时调用 `AtUserSearch` 就地重排已选头像、搜索输入框与 `LPm` 按钮。按钮沿用非空查询的显隐规则，输入框占据余宽，共用的 `gj.xml` 和 `ada.2.smali` 保留原实现。`PublishSheet` 仅在内屏横屏的 `AtUserActivity` 底部弹窗应用左右各 24dp、顶部状态栏加 16dp 的尺寸，并继续使用 R10 的 IME 列表避让。竖屏内屏、外屏及 #、选图入口沿用各自的尺寸规则。
- **D 组返工 r1**。相册下拉在按下时预先定位并安排样式检查。按原版行为，长按本身不打开，原地松手后同点按，拖出走转发。`AtUserSearch.install` 先校验视图层级，安装中出错时恢复原布局并返回 `null`，由恢复到 rc.3 基线的 `Sm.O0000oOo(Z)` 懒加载整行网络搜索入口。

### R11 E 组 · 4.1.0-rc.4

- **E1 外屏信息流（#82）**。`FeedColumns` 的外屏卡片水平内缩为 4dp，`FeedRow` 按实际背景采用 8dp 卡片内距或 12dp 无卡片内距。40dp 头像与徽标贴齐 48dp 点按区左侧，两种模式的头像左沿和正文右沿距行边缘均约 12dp。外屏转发框的外沿与正文对齐。`FeedRow.onMeasure` 将 `Sy` 生成的正文、转发文字和内联评论 `StaticLayout` 按各自实测内容宽度重建。
- **E2 个人主页筛选行（#90）**。`O0OO0O0` 加载「微博」Tab 的 `@id/px` 后调用 `ProfileLayout.installWeiboFilterDivider`。1dp 细线复用 `MediaFrame.dividerColor` 并随 `BarColors` 调色更新，外屏覆盖整行，内屏对齐最大 640dp 的中间一列。细线绘制在 overlay，R10 C5 的间距继续由原布局与 `adjustedWeiboListTopPadding` 控制。
- **E3 / E4 抽屉（#84、#86）**。`StatusActivity.O0000OoO(Z)` 把用户名文字色传给 `DrawerStyle.styleAccountButton`。按钮使用 `@drawable/rn`、32dp 圆底和 40dp 点按区，点按转交用户名原监听。`O00O000o()` 同步选中态表示账号列表展开，从抽屉打开设置后的保留行为限定在 `O000000o(MenuItem)` 的设置分支。真机验收步骤见 R11 交付报告。

### R11 F 组 · 4.1.0-rc.4

- **F1 评论楼层回复（#85）**。`StatusCommentFloorActivity.onCreate` 传现有多选标志给 `CommentFloorLayout`，`O000OooO()` 返回 0。48dp 胶囊复用原铅笔和「回复评论」资源，经 `GlassCapsule` 采样同层列表容器，结合 `CapsuleShadow` 与手势条 inset。关闭玻璃效果时用详情页的半透明配色。胶囊以未挂载菜单的 `@id/cj` 派发原 `onOptionsItemSelected`，由现有判空、`LLf` 和 `Lph` 打开楼层主评论的快捷回复。`PublishWindow.rememberPrevious` 将楼层页加入背景模糊来源。视频内嵌楼层由 `VideoDetailActivity` 直接承载 `Bh`。
- **F2 全局分享面板（#89）**。`Ec.1.smali` 在原网格完成绑定后用 `ShareSheet` 包装，借用 `SettingsSheet` 的圆角轮廓、拖动把手与遮罩色。Material `BottomSheetBehavior` 继续处理拖动与关闭。`ShareSheet` 重测内屏 `min(窗口宽 − 48dp, 640dp)` 居中宽度和外屏满宽。Q15「讨论」继续打开完整发微博页，Q16「问智搜」沿用服务端菜单与原路由。真机验收步骤见 R11 交付报告。
- **F 组返工 r1**。`CommentFloorLayout.onPreDraw()` 在普通和多选模式统一使用 `FeedColumns` 的连续取消上限，达到上限时放行当前帧并重置计数。

### R11 G 组 · 4.1.0-rc.4

- **G1 超话信息行（#87）**。现有 `TopicHomePageActivity.onCreate` 调用 `TopicLayout.install`，用 `FeedColumns.measure` 的原有列几何与当前卡片背景内缩分别定位 `@id/a03` 的左右边缘。F1、F3、F4 名义留白为 4/4、106/159、44/44dp；F3 沿用向正文左侧展开的头像列。信息行根据内容容器实测位置分别补偿横向 inset，封面维持满宽。
- **G2 超话帖子首帧（#87）**。`ooO0Ooo0.18.smali` 在原底部 padding 写入后、安装适配器前调用 `TopicLayout.installPosts`，按 Activity 限定提前调用原 `FeedColumns.install`，帖子列沿用既有几何。attach 时预写，预绘制校准时最多连续取消两帧，detach 时移除监听。正文等继续由 `FeedRow.onMeasure` 按实际可用宽度重测。F1、F3、F4 几何已通过离线测试，真机验收见 R11 交付报告。

### R11 预检返工 r1 · 4.1.0-rc.4

- **搜索结果列表（#88）**。`SearchLayout.applyListInsets` 与 `FeedColumns.install` 共用首次记录的原始 padding。已安装 `FeedColumns` 的列表保留其左右 padding，`SearchLayout` 继续处理原有顶距和 `clipToPadding`。其他搜索列表仍用对称 gutter。
- **超话信息行（#87）**。`TopicLayout.childInsets` 在 `@id/a03` 按卡片或无卡片帖子外框定位后，使用 `FeedColumns.RowDensity` 和 `rowBounds` 定位 `@id/xc` 的头像左沿和 `@id/z_` 的正文右侧对齐线。预绘制读取帖子适配器使用的主题判定，并用当前窗口尺寸校准，首帧预写和连续取消上限为两帧。
- **延迟显示表情面板（#94）**。`PublishFold` 记录每条 100ms 回调的预期执行时间，面板可见时只清理已到期条目。新增登记时清理到期已满一秒的旧条目。内外屏切换时仍取消全部在册条目。

### R12 A 组 · 4.1.0-rc.5

- **A1 @ 已选头像条（#98）**。`adaptive/PublishSheet.java` 的 `ActivitySheet.applyListBottomInset()` 按 `isAtUser` 和 `@id/a9e` 排除头像条。若已有原始底部 padding 记录则恢复，主名单和搜索结果仍沿用递归避让。`AtUserSearch.SearchRow` 和原布局回退共用同一资源 ID。
- **A2 外屏打开后展开（#96）**。`PublishSheet.onActivityConfigChanged()` 和 `onActivityResume()` 在 `ACTIVITY_SHEETS` 无实例时检查目标页、`fold_publish_sheet`、短边 ≥ 600dp 和 Activity 生命周期。`ActivitySheet.init(false)` 原地包装现有根视图，复用窗口和卡片样式，跳过滑入动画。之后由 `updateMode()` 处理开合。`GlassMenuPopup.dismissAlbumPopup()` 在选图页变更窗型时调用原下拉的关闭方法，重开后用现有定位规则。补装成功时记录一行 `ShareFold` 日志。

### R12 B 组 · 4.1.0-rc.5

- **B1 快捷模式表情面板（#97）**。`StatusPublishActivity.onClick()` 的 `@id/g4` 分支读取实时 `O000O0Oo`，向 `PublishSheet.toggleEmoticon(Activity, View, EditText, boolean)` 传入快捷状态。圆角弹窗开着时优先关闭。内联面板可见、快捷模式或外屏时均交给原版 `EmoticonPicker.O0000O0o()`。内屏完整页在内联面板收起后使用圆角弹窗。`ShareFold` 每次点击记录快捷状态、窗型、内联可见性和动作。
- **复位条件**。`PublishFold.checkAndHandleScreenSwitch()` 保留 R11 的内外屏切换复位，并在内屏横竖方向翻转、实时快捷状态为真、内联面板可见时复用同一路径。转屏判定取现有窗口测量值，快捷状态取 Activity 的字段，展开完整页后字段清零。复位关闭表情面板、恢复原锁高和窗口输入模式、收键盘并作废旧回调。

### R12 C 组 · 4.1.0-rc.5

- **C1 内屏左侧栏顺序（#99）**。`adaptive/HomeLayout.java` 的 `railBottomLayout()` 在标准和压缩布局中把原有上槽给夜间模式、下槽给设置。首次添加和 `reparentRailActions()` 的滚动回退、返回固定区都先添加夜间模式，再添加设置。头像沿用现有定位，按钮沿用 R09 的点击入口和提示、R10 的尺寸和间距。侧栏采用抽屉默认顺序，抽屉自定义排序仍由抽屉管理。
- **预检返工 r1**。A2 增加 decor 尺寸变化后的下一帧补装，补装或销毁时摘除监听，日志以 `src=cfg/resume/layout` 标明来源。A1 的 `keyboardLayout` 在弹窗已有底部避让时重新遍历列表，覆盖异步挂载的 @ 搜索结果。B1 同屏转屏复位也适用于 `pending100Shows` 中尚未到预期执行时间的回调。

### R13 A 组 · 4.1.0-rc.6

- **A1 @ 选人勾选同步（#101）**。名单点选、已选头像取消、空输入框按删除键及搜索结果选人共用 `Lan.O000000o(LTm;)V`。该方法更新选择与「确定(N)」后，仅在主适配器为 `OoOOO00` 时调用 `foldNotifyUser`。新方法按 `Om` 的取行逻辑遍历当前数据，复用行对象的 UID 判等，并按适配器页头数将数据索引换算为通知位置。主名单 `Lan.O000o0OO` 正在计算布局时跳过新增通知。每次处理记录一行 `ShareFold` 日志，包含匹配数、`post=false` 及布局状态。F1、F3、F4 和外屏打开后展开补装弹窗共用选择链。

### R13 B 组 · 4.1.0-rc.6

- **B1 快捷评论背景胶囊（#100a）**。快捷分支的 `PublishWindow.configure()` 只抑制刚暂停、仍存活且同任务的正文或评论楼层实例。抑制状态按快捷页登记，来源另存弱引用。来源 resume 时恢复，快捷页销毁时兜底恢复，来源销毁时清除旧登记。打开 @、#、选图或展开完整页时保留抑制。
- **绘制与采样**。`DetailLayout` 暂存 `@id/zq` 的可见性、隐藏胶囊并摘掉玻璃和阴影，恢复时直接写回暂存值。`CommentFloorLayout` 在原有滚动和 IME 条件上加抑制标记。来源窗口提交下一帧后，`PanelBackdrop.invalidateSource()` 让旧的 PixelCopy 请求失效并触发重新采样。`ShareFold` 分别记录一次抑制和恢复，附来源类名、同任务及原可见性。

### R13 C 组 · 4.1.0-rc.6

- **C1 快捷卡片随键盘升降（#100b）**。API 30+ 的 `PublishWindow.panel()` 在 `android.R.id.content` 安装 `QuickImeMotion`，覆盖从首页信息流打开的快捷模式。回调用 `@id/a1i` 的布局前后位置差补偿 IME 动画，首次有效显示键盘时若原版上滑仍在进行，将剩余位移合并到键盘动画。内联表情切换锁高时，布局差在 1 像素以内且没有剩余位移，卡片位置保持稳定。
- **动画状态**。只有最新 IME 动画可以写位移，完成或取消时清零。`StatusPublishActivity.O0000OOo(Z)` 的退场分支先置退出标记再调 `PublishWindow.quickExit()`，此后原版退场及监听 `N` 负责关闭页面。展开完整页时移除回调并清位移，既有 `PublishFold` 屏幕复位也作废进行中的 IME 动画。`ShareFold` 的 `quick_ime` 输出记录方向、路径、布局差、剩余位移、窗口输入模式和时长。

### R13 D 组 · 4.1.0-rc.7

- **D1 快捷评论卡片磨砂（#102）**。`PanelBackdrop` 用 PixelCopy 缓存来源 decor 的完整区域，位图宽高各缩至约 1/4。绘制时用来源 decor 与卡片的屏幕坐标差平移截图，随后按原尺寸比例放大，在卡片的 12dp 顶部圆角内绘制并叠色。卡片移动只触发重画。
- **采样与生命周期**。无胶囊抑制时安装即尝试首截，有抑制时等待来源提交新帧。显式失效触发重截，成功后替换缓存。玻璃开关、硬件加速、来源窗口和显示屏状态及 `FLAG_SECURE` 决定是否恢复原背景。关闭时解绑监听和背景，位图随绘制及复制引用释放。每次复制在 `ShareFold` 下记录一行 `quick_backdrop capture`。失败后最多在后续帧重试两次，来源新帧等待上限为 250ms。首截可在卡片挂载前发起，卡片已经用原底色绘制时才对首张图和工具栏叠色做 150ms 交叉淡入，来源尺寸或显示屏变化则保留旧图并在来源提交新帧后重截。

### R14 A 组 · 4.1.1

`DrawerStyle.bind()` 将资料头移出菜单后，在 `NavigationView` 上用 `OnTouchListener` 消费子控件未处理的触摸，防止头部和菜单下方的空白区点穿到 `HomeLayout`。保留父层横滑拦截，不给抽屉背景设置可点击属性。

### R14 签名 · 4.1.1（2026-12-18）

Codex `gpt-6.3-astra`（`medium`）实施，监制复查一次通过：仅改动 `adaptive/DrawerStyle.java`、`classes4.dex`、`scripts/test_foldable.sh`、`docs/CHANGELOG.md`、`docs/CONTEXT.md`，独立重建 `classes4.dex`（876,724 字节，SHA-256 `49E0D0B3…13F89479`）与 Codex 产物逐字节一致，7 个静态脚本、`FoldWindowChecks`、`check_refs.py`（missing=0）、`final_override_scan.py`（bad 0）全部通过。`output/release/Share-4.1.1.apk` 已签名（35,772,580 字节，SHA-256 `3c62c063c0548dda577c9819a4932832c04be06eeaf5b3811687961163d9b9ab`，v1 / v2 / v3 单新证书 `963a9107…`），native 库 18 个，密码泄漏检查 0，API 37 模拟器正式包 ART 校验 0 错误。
