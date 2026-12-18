# Changelog

## 4.1.1（2026-12-18）

在 4.1.0 基础上的热修复版本（对应 R14）：

- 修复：侧边栏展开时，点击头部空白区（头像上方与右侧）或菜单下方空白区会穿透到底层页面、触发顶栏分组标题弹出分组菜单的问题。`DrawerStyle.bind()` 现为 `NavigationView` 安装兜底 `OnTouchListener` 消费子控件未处理的触摸，同时保留头像/用户名/简介/切号按钮/菜单交互、父级左滑关闭与原有 TalkBack/焦点语义。
- 签名：只用新证书 `963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899` 签 v1 / v2 / v3，不带轮换证明。
- 升级：
  - 已装 4.0.0 或 4.1.0 的设备可以直接覆盖安装，登录和设置保留。
  - 还停在旧证书版本的设备，在 Android 9 及以上先装 4.0.0 再装 4.1.1；Android 8.1 及以下要卸载重装。
- 版本号：关于页「版本号」显示 `4.1.1`；APK 内的 `versionName` / `versionCode` 仍是上游的 `3.9.6` / `925`。
- 验证（监制复查）：2026-12-18 签名，APK 35,772,580 字节，SHA-256 `3c62c063c0548dda577c9819a4932832c04be06eeaf5b3811687961163d9b9ab`。v1 / v2 / v3 验证通过，只有新证书；独立重建 `classes4.dex`（876,724 字节）与 Codex 产物逐字节一致；全部 7 个静态回归脚本、`FoldWindowChecks`、`check_refs.py`（missing=0）与 `final_override_scan.py`（13,880 类，bad 0）均通过；native 库 18 个；密码泄漏检查 0；API 37 模拟器正式包 ART 校验 `install Success`、`compile -m verify -f Success`、`Verification error = 0`。

## 4.1.0（2026-11-29）

在 4.0.0 基础上继续打磨各个页面的正式版。App 内容和 `4.1.0-rc.7` 相同，汇总 rc.1–rc.7 的全部改动（对应反馈 R08–R13，见下面各节）。

- 要点：
  - 主题：主题色统一为 `#1b92e2`，不再从壁纸取色；标题文字跟随主题色；主题页精简。
  - 设置：内屏改成可下拉关闭的圆角底部弹窗，外屏全屏；新增设置搜索；勾选框改成开关，清理了用不到的设置项。
  - 首页和信息流：首帧排版不再跳动，外屏信息流更紧凑；内屏左侧栏有快捷按钮（夜间模式、设置、头像）；全局菜单统一成圆角玻璃样式，草稿箱有行内操作。
  - 热门、搜索、热搜：热门页分类栏下移并去重；搜索页用悬浮磨砂胶囊，热搜页用磨砂顶栏，内容限制在 640dp 的中间列；搜索结果分组显示，多 Tab 搜索结果页重新对齐。
  - 个人主页、关注、超话：磨砂顶栏和状态栏，封面上是圆底按钮，各 Tab、内屏关注页和超话主页对齐到中间列。
  - 发微博：内屏的选图、@、# 页面是圆角底部弹窗，外屏打开后展开到内屏也会变成弹窗；表情面板按宽度自适应，配图排成紧凑网格；开合屏时页面和键盘状态复位；能显示微博自定义表情。
  - 评论：快捷评论卡片跟着键盘升降，打开时藏起来源页的底部胶囊，磨砂背景在进出场、键盘升降和切表情时保持不变；内屏快捷评论用内联表情面板；独立的评论回复页用底部磨砂胶囊。
  - @ 选人：「在网络上搜索」移到输入框右侧；「历史记录」和字母名单的勾选同步。
  - 分享面板：全应用改成圆角底部弹窗，内屏居中显示。
- 签名：只用新证书 `963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899` 签 v1 / v2 / v3，不带轮换证明（4.0.1 起的规则，见 4.0.0 一节）。
- 升级：
  - 已装 4.0.0 或任一 4.1.0 rc 的设备可以直接覆盖安装，登录和设置保留。
  - 还停在旧证书版本（`3.9.6-foldable.1` rc、悬浮导航版）的设备，在 Android 9 及以上先装 4.0.0 再装 4.1.0；Android 8.1 及以下要卸载重装。
  - 原版 Share 或其他签名的版本，仍要先卸载。
- 版本号：关于页「版本号」显示 `4.1.0`；APK 内的 `versionName` / `versionCode` 仍是上游的 `3.9.6` / `925`。
- 验证（Claude）：2026-11-29 14:23 签名，APK 35,772,580 字节，SHA-256 `a431ba873c14c09a22915f809aa3d254e1c91cba116bda103cb9914f77181bd8`。v1 / v2 / v3 验证通过，只有新证书；包内 versionName / versionCode 仍是 `3.9.6` / `925`；native 库 18 个；包里的 `classes4.dex` 与构建一致；和 rc.7 逐个文件比对，3,870 个条目里只有 `assets/foldable_version.txt`（`4.1.0`）和三个签名文件不同；密码泄漏检查 0。rc.7 正式包的 ART 校验 0 错误，内容相同，没有重跑。rc.7 已移到 `output/release/archive/4.1.0/`。
- 已知问题：
  - 只在 Galaxy Z Fold 8 上做过真机验收，普通手机（OnePlus 12）没有单独验收。
  - F4 竖屏刚进详情时第一下滑动偏难（R07 ★Q1），本版没改。

## 4.1.0-rc.7（未发布）

- R13 D1（#102）快捷评论卡片缓存来源窗口的整张磨砂截图。卡片进出场、随键盘移动或切换表情时，背景按当前位置重画。截图失败最多重试两次，等待来源新帧满 250ms 时尝试截图。首截可在卡片挂载前发起，原底色已出现时才交叉淡入 150ms，来源窗口尺寸或显示屏变化时保留旧图并等待来源提交新帧。

## 4.1.0-rc.6（未发布）

- R13 A1（#101）修复 @ 选人时「历史记录」和 A–Z 名单勾选不同步。点名单行、点已选头像取消、空输入框按删除键或从搜索结果选人后，主名单会刷新对应的用户行。
- R13 B1（#100a）从正文页或评论楼层页打开快捷评论时，隐藏来源页的底部胶囊、玻璃和阴影，并刷新卡片的磨砂背景。返回来源页时按原有显隐状态恢复。
- R13 C1（#100b）在 Android 11 及以上的内外屏快捷评论、回复和转发中，卡片随键盘升降。键盘首次升起时若卡片仍在进场，剩余上滑会随键盘走完。

## 4.1.0-rc.5（未发布）

- R12 A1（#98）：@ 选人弹窗的已选头像条保留原始底部内边距，避免导航栏和键盘避让把头像截断。主名单与搜索结果继续避让键盘和导航栏。
- R12 A2（#96）：从发微博页在外屏打开选图、@ 或 #，展开后原页面直接变为内屏圆角弹窗，保留页面内容和选择。窗型切换时关闭已打开的相册下拉，再点相册标题即可按新位置打开。
- R12 B1（#97）：内屏快捷评论、回复和转发使用内联表情面板，输入框留在面板上方。展开完整页时若内联面板仍开着，先点表情收起内联面板，下次点按打开圆角弹窗。内屏快捷模式的内联面板在横竖屏切换时收起，并恢复编辑区和键盘状态。
- R12 C1（#99）：内屏左侧栏按抽屉默认顺序排列为「夜间模式 → 设置 → 头像」，矮窗滚动时夜间模式也排在设置上方。
- R12 预检返工 r1（#96、#98、#97）：窗口尺寸更新后补装选图、@ 和 # 弹窗，键盘高度稳定后挂载的 @ 搜索结果也获得底部避让，内屏快捷模式转屏会作废尚未到期的表情面板显示回调。

## 4.1.0-rc.4（未发布）

- R11 A 组（发微博页内外屏开合复位、内屏表情弹窗防空白、外屏表情图标尺寸修复与 `ShareFold` 诊断日志：#94、#95）：
  - A1（#94、#95）：新增 `adaptive/PublishFold.java`（`adaptive/r8.pro` 显式 `-keep`），严格限定仅对 `StatusPublishActivity` 生效（普通模式与快捷模式均按各自原值恢复，不改原版 `EmoticonPicker.O0000OOo()`，不影响私信/评论/弹幕）。在 `EmoticonPicker.smali` 的 `O000000o(View,int)`、`O00000o0(Z)`（写入 `softInputMode=3` 前）、`O000000o(ZZ)`（锁高前）、`O000000o()`、`O0000OOo()`、`O000000o(Z)` 与 `setVisibility` 接入薄调用点，记录锁定前的 `height`/`weight` 与窗口 `softInputMode`（同一次锁定只记首次，窗口模式与高度锁分别在 `O000000o()` 与 `O0000OOo()` 清除）；仅在内外屏切换（`AdaptiveWindow.useRail` 翻转，同屏转屏与 `uiMode` 变化维持原行为）时执行全量复位：立即关闭表情弹窗（不恢复键盘）、临时去父容器 `LayoutTransition` 隐藏内联面板并清 `translationX/Y` 与 `alpha`、按记录原值恢复锁高对象与 `softInputMode`、按新窗口重算 `minimumHeight`、收起键盘并 `requestApplyInsets()` + 重排，同时通过切换代次与 `removeCallbacks` 作废 80ms（`EmoticonSheet`）、100ms（`StatusPublishActivity.onActivityResult` 3 处与 `EmoticonPicker` 非锁定 `Ltx`）及 200ms（`O000O0Oo`/`Lsx`）过期回调；`EmoticonSheet.open()` 换父容器前移除原父 `LayoutTransition`、加入后清零位移与透明度（含首帧与 `dispatchDraw` 兜底）；全链路接入 `ShareFold` 日志（不打印用户内容）。
  - A2（#94）：更新 `adaptive/EmoticonLayout.java` 与 `EmoticonPicker$O000000o.smali`，保留格子 `MATCH_PARENT` 宽度（与 `GridView` 列槽一致）并在每次 `sync` 及 `isInLayout()` 延后重排中对所有已挂接格子执行 `forceLayout()` 与 `grid.forceLayout()`/`requestLayout()`，新增 `afterBindCell` 按 `GridView` 实宽校准水平 padding 并在 `measuredWidth` 偏差时强制重测，防止合屏复用沿用旧 11 列测量值；`EmoticonLayout` 缓存键新增 `density` 比对（`cacheMatches`），图标保持 30dp 与原有列数间距规则，并新增每轮 `sync` 一组的 `ShareFold` 诊断日志（`emo_onSizeChanged`/`emo_configureGrid`/`emo_bindCell`/`emo_preDraw`）。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（827,828 字节，SHA-256 `EF5564E3…002764E6`），`FoldWindowChecks`（含 A1/A2 新增单测）通过，`dexdump` 核验全部 26 处 smali 调用签名精确匹配，6 个受保护文件与高级版校验代码未变；已更新 `scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。
  - A 组返工 r1：`PublishFold` 补齐 `logState` 的 `SDK_INT >= 23` 门控、通过 `Window.setAttributes` 恢复原值含 0 的 `softInputMode` 并记录 `actualSoft`、改用列表取消全部 100ms `Ltx` 回调、在 `android.R.id.content` 挂单次常驻 `OnLayoutChangeListener` 并在销毁时摘除、统一经 `AdaptiveWindow.isClassName` 判定发博页；`PublishSheet.scheduleFirstFrameLog` 与 `EmoticonLayout.armPreDrawLog` 改为从注册时的 `ViewTreeObserver` 及 `onViewDetachedFromWindow` 摘除监听且在弹窗关闭后跳过重置/日志；同步加严 `scripts/test_foldable.sh` 断言；未改 smali，重建 `classes4.dex`（830,196 字节，SHA-256 `49668FEC…40CDC3FB`），`FoldWindowChecks` 通过。
- R11 B 组（多 Tab 搜索结果页顶距与中间列、个人主页封面「⋮」居中与收起磨砂延伸至状态栏：#88、#80、#81）：
  - B1（#88）：`adaptive/SearchLayout.java` 按资源 id `"do"` 识别 `ew.xml` 的 `AppBarLayout`，通过 padding 顶部让出 `barZoneHeightDp()`（60dp）、底色随 `BarColors.surface()` 同步深浅色，内屏按 `contentGutter`（640dp）收进整行 Tab 栏（含「+」按钮与可选头卡）、外屏全宽，保留 `ViewPager` 的 `appbar_scrolling_view_behavior`；新增 `hasResultAppBar` 放进共用 `applyListInsets` 与 `"OOoo"` 刷新指示器处理，使带 Tab 分支整体只让一次 60dp，普通单列表搜索结果与落地页维持 60dp 顶距；`onPreDraw` 接入 `FeedColumns.shouldCancelDraw` 避免动态插入首帧闪动。
  - B2（#80）：`adaptive/ProfileTopBar.java` 的 `CirclePlateDrawable.draw()` 新增 `circleCenterX` 分支，宿主为空文本且带左 compound drawable 的 `TextView`（`ActionMenuItemView`）时按图标实际几何中心绘制圆底与水波纹裁切，返回键 `ImageButton` 与收起淡出逻辑不变。
  - B3（#81）：`adaptive/ProfileTopBar.java` 为 `backdropView` 设置 `fitsSystemWindows(true)` 跳过 `oO0000o.onLayout` 下推，并将 `syncBackdropGeometry()` 平移量改为同父坐标系 `backdropTranslationY(toolbar.getBottom(), totalH, backdropView.getTop())`（API 30+ 状态栏高度同步含 `displayCutout`），使内外屏收起后有/无封面磨砂层顶边严格对齐窗口 `y = 0` 覆盖状态栏；保留 75% 淡入门控、关闭玻璃退回原版与各顶栏控件位置不变。
  - 离线验证：未改 smali 与布局 XML，重建 `decoded/share_full/classes4.dex`（831,976 字节，SHA-256 `752101CA…91C4E41`），`FoldWindowChecks`（含 B1–B3 新增纯函数单测）通过，6 个受保护文件与高级版校验代码未变；已更新 `scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。
  - B 组返工 r1：`SearchLayout.applyGeometry()` 改为返回 `boolean` 并交由 `onPreDraw()` 统一控制首帧取消与计数清零；`@id/do` 判定收紧为经 `AdaptiveWindow.isClass` 校验 `AppBarLayout` 且与 `@id/apl` 同级（列表须在 `@id/apl` 下）；`ProfileTopBar.CirclePlateDrawable.draw()` 仅按 `getBounds().width()` 计算图标宽（为 0 时走原算法）；同步对齐并补齐 `scripts/test_foldable.sh` 断言与 `FoldWindowChecks` 单测；未改 smali，重建 `classes4.dex`（832,332 字节，SHA-256 `4CB87FA0…C24AD715`），`FoldWindowChecks` 通过。
- R11 C 组（发微博页顶栏恢复返回箭头与头像左置、配图样式与列数内外屏统一：#91、#83）：
  - C1（#91）：不碰受保护文件 `Lf.1.smali`，在下游 Glide 目标 `decoded/share_full/smali_classes2/ow.2.smali` 既有的 `O000000o`（异步写头像）与 `O00000o0`（清理置 `null`）两方法插入调用点（零新增方法覆写、零反射），经 `TopBar.isPublishToolbar`（`AdaptiveWindow.isClassName`）仅对 `StatusPublishActivity` 拦截并改用 `Toolbar.setLogo(Drawable)`：最左侧保持标准返回箭头「←」（`round_arrow_back_24`，点击返回与加载前均不变），其右侧、标题左侧展示 30dp 彩色圆形头像（`TopBar.wrapPublishAvatar` + `stylePublishAvatarLogo`，6dp 右间距、不可点、切号同步刷新、清理时释放位图引用而不清空「←」）；更新 `BarColors.shouldTintNavIconForPage` 为 `!isBitmap` 并以 `TopBar.isAvatarDrawable || isBitmapDrawable` 与 `TopBar.unwrapPortrait` 保护头像免染色，使发微博页「←」在深浅色与主题切换下与其他二级页一致着色；其他页面（含 `O000oo00`）完全不受影响。
  - C2（#83）：`adaptive/PublishLayout.java` 移除 `isInnerMode` / `AdaptiveWindow.useRail` 内外屏样式与列数分支及旧样式回退状态，内外屏统一采用 8dp 圆角缩略图、22dp 半透明深色圆形白 ×（36dp 点按热区）、8dp 圆角虚线「+」框与 `max(3, ceil((width - 5dp) / 125dp))` 列数算法（F1 外屏约 4 列 ~110dp、快捷评论实际网格约 240dp 为 3 列约 73dp、F4 6 列 / F3 8 列不变），缓存键与自绘 Drawable 同步校验 `density`，开合即刻重排，拖拽/预览/编辑/删除/加图不变。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（832,652 字节，SHA-256 `A51D6ED2…2F31D8`），`FoldWindowChecks`（含 C1 与 C2 F1/F3/F4/300dp 纯函数单测）通过，`dexdump` 核验 `ow.2.smali` 与 `TopBar`/`BarColors`/`PublishLayout` 签名匹配，6 个受保护文件与高级版校验代码未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R11/reports/Share-4.1.0-rc.4.report.md`（不进仓库）。
  - C 组返工 r1：`ow.2.smali` 构造方法在 `FA.<init>` 之后调 `TopBar.onPublishAvatarRequest` 登记当前 Glide 请求并 `setLogo(null)`，两个回调只处理当前请求（旧请求直接返回、不回落 `setNavigationIcon`），修复切号后残留上一账号头像和旧请求乱序覆盖；`Portrait` 的等比居中裁切只给发微博头像用（抽屉等头像不变）；`test_foldable.sh` 改按分支检查跳转方向、`setLogo(null)` 实参和调用顺序，`FoldWindowChecks` 改走生产类名判断并补 240dp 快捷评论网格、请求切换顺序用例。重建 dex 833,380 字节，SHA-256 `1CF47C23…08F05E66`。

- R11 D 组（#92、#93）
  - 选图页「全部 ▾」的文件夹下拉复用全局菜单的圆角玻璃或实色表面。点按与拖拽打开时均按当前相册名定位，优先放在右侧，靠近边缘时收窄或向内夹紧。
  - @ 选人页把「在网络上搜索」移到输入框右侧，输入非空时显示，点击沿用原有搜索。内屏横屏的 @ 弹窗左右各留 24dp，顶部留出状态栏和 16dp，键盘避让沿用原逻辑。
  - D 组返工 r1 在按下相册标题时准备定位并安排样式检查。长按本身不打开下拉，原地松手后同点按，拖出仍走转发。@ 搜索栏安装失败时回退到原有整行搜索入口。
- R11 E 组（#82、#90、#84、#86）
  - 外屏信息流卡片左右各留 4dp，卡片内各留 8dp，纯黑无卡片模式各留 12dp。40dp 头像贴齐 48dp 点按区域的左侧，正文、配图、转发框、底部操作栏和内联评论共用同一组边界。
  - 个人主页「微博」Tab 的「全部 ▾」行底部加一条随主题切换的 1dp 细线。外屏横跨筛选行，内屏沿中间列对齐。
  - 抽屉下箭头换成带 32dp 圆底的双人按钮。按钮沿用用户名的点击行为，展开时圆底加深。内外屏从抽屉打开设置后，返回首页时抽屉仍然展开。
- R11 F 组（#85、#89）
  - 独立评论回复页把右上角「回复评论」移到底部磨砂胶囊，滚动时自动显隐并避开手势条。内屏列表与胶囊对齐到最宽 640dp 的中间列，多选时隐藏胶囊。点按仍回复楼层主评论，并打开带背景磨砂的快捷回复浮层。
  - 全应用共用的分享面板采用设置页样式，顶部 28dp 圆角，带拖动把手和暗遮罩。内屏居中，宽度上限为 640dp，左右至少各留 24dp。外屏全宽，开合时重新计算尺寸。
  - F 组返工 r1 为评论回复页和多选模式的预绘制取消设定上限，防止开合、旋转或键盘动画中布局数据持续变化时页面停止绘制。
- R11 G 组（#87）
  - 超话主页信息行的外框对齐帖子卡片外缘，封面保持满宽。内屏横屏沿用头像列挂在正文列左侧的版式。
  - 在装入适配器前写入帖子列表原有的列边距。开合和转屏时在绘制前校准布局，连续取消最多两帧。
- R11 预检返工 r1（#88、#87、#94）
  - 搜索结果的「微博」Tab 由 `FeedColumns` 统一设置列表两侧 padding，避免内屏横屏滚动时反复重排。
  - 超话主页信息行的头像左边与帖子可见头像对齐，签到右边与帖子正文文字区右边对齐，覆盖卡片和纯黑主题。
  - 发微博页表情面板可见时只清理已经到点的 100ms 回调登记。内外屏切换仍会撤销尚在登记的回调。


## 4.1.0-rc.3（未发布）

- R10 A 组（个人主页「关于」页列宽修复、夜间模式漂移与过渡动画、外屏搜索图标颜色、左侧栏按钮间距：#74、#76、#77、#75）：
  - A1（#74）：在 `adaptive/AdaptiveWindow.java` 新增公共方法 `isClass(View, String)` / `isClassName(Class<?>, String)`，并将 `ProfileLayout`、`SettingsSheet`、`DetailLayout`、`HomeFeed`、`SettingsSearch`、`SettingsSelection` 全部 androidx 类名判断统一迁移至该方法，解决 R8 折叠 `ProfileLayout.isNestedScrollView` 与 `SettingsSheet.isScrollableList` 的 `"androidx.core.widget.NestedScrollView"` 比较导致个人主页「关于」页在内屏整屏宽的问题；在 `scripts/test_foldable.sh` 新增基于 `dexdump` 的 `classes4.dex` 反汇编断言（找不到 `dexdump` 即失败）。
  - A2（#76）：新增 `adaptive/FeedScroll.java`，将 `StatusActivity.oooOoO()` 保存的滚动偏移改为相对父列表 `paddingTop` 的 `item.getTop() - parent.getPaddingTop()`，并在 `Te.1.smali` 恢复调用与 `HomeFeed.insetLists` 联动补齐冷启动状态栏 inset 晚到时的二次 `scrollToPositionWithOffset`，消除每次切换夜间模式约 96dp 的列表漂移；新增 `adaptive/ThemeTransition.java`（配合 `StatusActivity.smali` 实现 `ThemeTransition$Host` 与 `BarColors.palette` 前置触发），切换开始前通过 `PixelCopy` 捕获含硬件模糊的当前窗口快照覆盖顶层，新信息流完成首帧布局绘制后以 180ms 淡出（含 120ms 捕获超时、1000ms 硬超时、连点清理不叠层与不泄漏位图），整页一步同步过渡；不改 `Je`、`ManualTheme` 与抽屉开关同步逻辑。
  - A3（#77）：`adaptive/BarColors.java` 新增 `toolbarInkReady` 标记与 `homeMenuInk()`（仅在收到 `oOoOooO` 推送的 `LoOoOooO.O0000oo0` 后返回有效色值，避免主题推送前误用强调色初值）；`adaptive/TopBar.java` 在 `limitMenu(Activity, Menu, int, int)` 末尾对所有可见菜单图标及顶栏溢出图标执行 `mutate()` + `setTint(ink)`，修复夜间模式内屏合到外屏重建菜单后首页搜索图标仍为深色的问题。
  - A4（#75）：`adaptive/HomeLayout.java` 将左侧栏「设置」「夜间模式」按钮尺寸调为 `48×42dp`、按钮间隙 `2dp`（中心距 56dp → 44dp）、与底部头像间距 `10dp`（头像位置不变），保留矮窗口三档逻辑并同步更新 `FoldWindowChecks`。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（728,084 字节，SHA-256 `53E84F72…BFE72A38`），`FoldWindowChecks`（含 A1–A4 新增单测）通过，`dexdump` 核验 `NestedScrollView` 判断未折叠及新增签名一致，6 个受保护文件未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
- R10 B 组（发微博页头像修复、响应式表情面板、内屏配图紧凑网格：#65、#70、#71）：
  - B1（#65）：在 `adaptive/BarColors.java` 新增 `isBitmapDrawable`、`shouldTintNavIconForPage` 与 `shouldTintToolbarIcon(View, Drawable)`，识别 `BitmapDrawable` 及其包装（`DrawableWrapper`/`LayerDrawable`/`DrawableContainer`/反射 `getWrappedDrawable`）并在命中位图时清除残留 tint/colorFilter，同时跳过 `StatusPublishActivity` 导航占位图染色；`CommonToolBar.smali` 仅在 `O00000o0(I)` 与 `O00000o(I)` 两处加条件跳转，右上角菜单图标、标题文字与其他页面返回箭头不变，受保护文件 `Lf.1.smali` 零改动。
  - B2（#70）：新增 `adaptive/EmoticonLayout.java`，按 `EmoticonPicker` 自身实测宽度计算列数与格宽（左右各 8dp、点按热区 ≥ 48dp、目标格宽 56dp、图标 30dp、外屏 475dp 为 8 列零裁切、内屏 640/704/933dp 为 11/12/16 列），同步更新已建各页 `GridView`、复用格子与底部分类栏按钮宽；`EmoticonPicker.smali` 在构造与 `onSizeChanged` 接入 `syncEmoticonLayout`，`EmoticonPicker$O00000Oo.smali` 与 `EmoticonPicker$O000000o.smali` 分别接入 `configureGrid` 与 `bindCell`。
  - B3（#71）：新增 `adaptive/PublishLayout.java`，在 `GridGalleryEditorView.smali`（构造、创建「+」格与 `onSizeChanged`）和 `GridGalleryEditorView$O000000o$O000000o.smali` 接入调用点；内屏（`sw ≥ 600dp` 且宽 ≥ 360dp）按实际宽度动态算列（F4 6 列 / F3 8 列，单格约 110dp，落在 96–120dp）、缩略图与纯 Java 绘制的「+」框统一 8dp 圆角、删除按钮改为右上角 22dp 半透明深色圆形白色 ×（36dp 点按热区）；外屏保持 3 列、原尺寸、直角与原删除按钮不变，开合实时切换，拖拽排序、预览、删除与加图逻辑不变。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（740,804 字节，SHA-256 `59161DE9…BB56352A`），`FoldWindowChecks`（含 B1–B3 新增单测）通过，`dexdump` 核验全部新增签名精确匹配，6 个受保护文件未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
- R10 C 组（个人主页磨砂顶栏与封面圆底按钮、全局圆角玻璃菜单、移除时间轴按钮、「全部」行间距：#63、#79、#68、#66、#64、#78）：
  - C1（#63）：新增 `adaptive/ProfileTopBar.java`（在 `adaptive/BarColors.java`、`adaptive/ProfileLayout.java` 与 `PersonalHomePageToolbarLayout.smali` 接入，严格限定 `.PersonalHomepageActivity`，`TopicHomePageActivity` 完全不受影响）。毛玻璃开启时按 `@id/us` 实际 Drawable 区分有封面图（单次降采样 + 3 遍盒式模糊缓存，兼容 `HARDWARE` 位图与 Glide 异步/淡入加载，叠灰色半透明遮罩与 0.5dp 底部细线）与无封面图（深色毛玻璃 + 细线），在收起最后 25% 平滑淡入满宽顶栏并保持用户名、`⋮` 与状态栏图标纯白（不走 `BarColors.titleColor`，屏蔽旧 `statusBarScrim` 与 `LLf.O000000o`）；毛玻璃关闭时退回原 `BarColors.cover` 浅/深色纯色顶栏，并支持在线切换玻璃开关与深浅色。
  - C2（#79）：`ProfileTopBar` 为封面态返回键与 `⋮` 按钮挂接 `CirclePlateDrawable`（38dp 半透明深色圆底 `#59000000` + 极细白边 `#40FFFFFF` + 白图标居中，保留水波纹、点击热区与无障碍描述），随按钮布局在内屏 640dp 列对齐、开合与转屏时同步移动零跑偏，收起时同步淡出。
  - C3（#68、#66）：新增 `adaptive/GlassMenuPopup.java`，仅在 `O00OooO0$O000000o.smali` 与 `O00OooO0$O00000oO.2.smali` 覆写非 `final` 的 `O00000o()Z`（不动 `O00o00OO.4.smali`），兼容 `StandardMenuPopup` 与 `CascadingMenuPopup`，为个人主页、发微博页、首页外屏溢出菜单、微博详情页等顶栏菜单提供 16dp 圆角、毛玻璃开半透明磨砂（API 31+ 经 `PixelCopy` + `RenderNode` 仅在圆角内单次模糊，无 `FLAG_BLUR_BEHIND`）/ 毛玻璃关实心圆角卡片、距右边缘约 8dp、圆角裁剪按压态，并直读实时 `BarColors` 动态着色文字与图标（不重建 Activity，不包装 `ListAdapter`）。
  - C4（#64）：核查全仓 `PersonalHomepageActivity;->O000oo0o` 6 处字段引用均判空安全（区分同名关注方法 `O000oo0o()V`）后，在 `PersonalHomepageActivity.smali` 跳过 `@id/ns` 时间轴 FAB 创建（保留 `oOo000O0`/`OOO000`/`res/menu/y.xml` 与首页发博 FAB 不动），内外屏均不再出现。
  - C5（#78）：`decoded/share_full/res/layout/gy.xml` 上下 padding 改为 `4.0dip` 并设 `minHeight="36.0dip"`；`adaptive/ProfileLayout.java` 新增 `adjustedWeiboListTopPadding`，在内外屏仅当个人主页微博列表含 `@id/px` 且 `paddingTop == @dimen/e9` 时清零 10dp 额外顶距（不影响纯黑 AMOLED 与其他 Tab）。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（764,692 字节，SHA-256 `AD24F3AE…F7FFAC48`），`FoldWindowChecks`（含 C1/C2/C3/C5 新增单测）通过，`dexdump` 核验全部新增签名及 `AdaptiveWindow.isClass` 未折叠，6 个受保护文件与 `O00o00OO.4.smali` 未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
- R10 D 组（外屏信息流紧凑边距、草稿箱行内操作与清空按钮、内屏关注页中间列：#62、#72、#73）：
  - D1（#62）：在 `adaptive/FeedColumns.java` 新增外屏/内屏两档密度常量与 `RowDensity`（仅窄窗口 `!AdaptiveWindow.useRail(swDp)` 生效，内屏、详情页与行距不变）：卡片左右 12dp → 6dp、卡片间距 12dp → 8dp（上下 6dp → 4dp）、卡片内左右 16dp → 12dp，头像上方与正文/配图/转发块/底部操作栏空白各减 2–3dp；`adaptive/QuoteBlock.java` 新增 `applyFeedPadding` 将外屏转发块水平内边距封顶 10dp 以对齐纯黑无卡片模式；`Sy.smali` 接入 `FeedColumns.resolveSyDimensions` / `cardInsetRect` / `measureSyStaticLayoutWidth` 摆脱静态缓存并在开合时刷新宽度，`adaptive/FeedRow.java` 实现 `AdaptiveWindow.Listener` 动态重包卡片 `InsetDrawable` 并在 `onMeasure` 按实测 `bounds.width` 重造 `ShareTextLayoutView` 的 `StaticLayout`，确保首页、个人主页「微博」、搜索、话题等外屏列表开合后不提前换行、不被裁。
  - D2（#72）：`adaptive/FeedRow.java` 新增草稿专用入口 `enableDraft`（仅 `ooOooOo0.45.smali` 调用，普通信息流 ★/`⋮` 不变），保留「重发」，将 `@id/v1` / `@id/vj` 换为纯 Java 绘制的单色线条 20dp 编辑铅笔与删除垃圾桶图标（40dp 点按热区，次要前景色随深浅色同步）；`ooOooO0o.44.smali` 拦截垃圾桶点击并复用 `StatusDraftActivity.O00000Oo` 弹出「删除这条草稿？」（「取消」「删除」）确认框（长按删除同步先确认，确认后走原删库/删条目逻辑）；`decoded/share_full/res/menu/w.xml` 去掉图标改为文字「清空」（原全清确认框不变，深浅色下由 `CommonToolBar` 正常着色）。
  - D3（#73）：新增 `adaptive/FollowingLayout.java`（在 `MyFriendActivity.smali` 的 `onCreate` 与 `onConfigurationChanged` 接入），复用 `FeedColumns.contentGutter`（最小 24dp、最宽 640dp）将内屏顶栏内容、Tab 栏（同步 `AppBarLayout` 通栏底色）与五个 Tab（关注的人、最新发博、经常访问、推荐、超话）收进同一中间列；使用 `AdaptiveWindow.isClass` 扫到每页第一层纵向 `RecyclerView` 即停止递归（不进横向头像条、避免双倍留白，并对 `FeedColumns.contains` 让位），外屏保持不变。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（779,660 字节，SHA-256 `3FEFF45D…8A68DF8`），`FoldWindowChecks`（含 D1–D3 新增单测）通过，`dexdump` 核验全部新增签名及 `AdaptiveWindow.isClass` 未被 R8 折叠，6 个受保护文件未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
  - D 组返工 r1：`adaptive/FeedRow.java` 中被顺手重排格式的旧代码还原为原文写法（逻辑未变，`git diff -w` 核对），dex 779,660 字节、SHA-256 `E4FD2CFB…098F39EA`；`scripts/test_foldable.sh` 第 375 行旧断言改为只核对 `Qe.1` / `lq.1` 调 `FeedRow.enable`（草稿工厂 `ooOooOo0.45` 按 D2 改用 `enableDraft`，由 D2 断言覆盖）。
- R10 E 组（内屏发微博页四按钮底部圆角弹窗：#67）：
  - 新增 `adaptive/PublishSheet.java`（并在 `adaptive/SettingsSheet.java` 放开共用常量与辅助方法可见性、于 `isSheetActive` 联动 `PublishSheet.isSheetActive`），仅在内屏（`sw ≥ 600dp`）且由 `StatusPublishActivity` 触发时将底部四按钮统一呈现为与设置弹窗同规格的底部 28dp 圆角弹窗（居中宽 `min(屏宽 - 48dp, 640dp)`、`36×4dp` 把手条、`0x66000000` 暗遮罩、260/220/200ms 动效、点遮罩/下拉/返回关闭）：
    - 图片（`MatisseActivity`）、`@`（`AtUserActivity`，含底栏按钮与正文输入 `@`）、`#`（`HotPageActivity`）：在 `AndroidManifest.xml` 挂 `@style/FoldSettingsTheme` 并在 `StatusPublishActivity` 通过 `fold_publish_sheet` Intent 标记（含 `startActivityForResult(Intent, int, Bundle)` 自动拦截 `MatisseActivity` `0xb`，不改 `Lka.smali` / `GridGalleryEditorView.smali`）严格隔离非发微博页入口；三页内屏弹出约 75% 高弹窗，保留原 `setResult`/`finish` 回调链路（光标插入与软键盘恢复不变），搜索框弹键盘走 `SOFT_INPUT_ADJUST_NOTHING` + 顶部 `statusBar + 24dp` 限位 + 列表底部 IME 留白不顶出屏外；Matisse 预览/拍照/裁剪子页与其他 11 处 `AtUserActivity` 入口保持全屏。
    - 表情（`@id/g4`，`EmoticonPicker`）：内屏在 `StatusPublishActivity` 同窗口 `android.R.id.content` 上挂载约 380dp 高的底部圆角浮层承载 `EmoticonPicker`（复用 B2 响应式网格按 640dp 宽度重排），保持 `StatusEditText` 焦点与光标支持连续点击多表情，关闭后归还 `EmoticonPicker` 至原容器并恢复输入框焦点与软键盘。
    - 外屏与开合：外屏四按钮完全保持原行为（三页不透明全屏、表情内联）；内屏弹窗开着时合到外屏自动退回全屏不透明或即时收起还原内联，展开回内屏正常。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（808,648 字节，SHA-256 `98AE6D0B…39E7E76`），`FoldWindowChecks`（含 E 组新增单测）通过，`dexdump` 核验全部 19 个新增签名与 `AdaptiveWindow.isClass` 精确匹配，6 个受保护文件未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
- R10 F 组（签名后预检修正：#67、#62、#73）：
  - F1（#67）：`adaptive/PublishSheet.java` 的 `handleActivityBack(Activity)` 在弹窗已进入关闭动画（`closing`）或收尾阶段（`finishBypass`）时直接返回 `true`，避免选图确认退出动画期间误按返回将 `RESULT_OK` 覆盖为 `RESULT_CANCELED`。
  - F2（#67）：`adaptive/PublishSheet.java` 表情返回监听动态代理新增 `handleProxyObjectMethod` 优先处理 `Object.class` 的 `equals`（引用相等）、`hashCode`（`System.identityHashCode`）与 `toString`，仅接口自身方法触发返回关闭；`unregisterBackHooks` 改按索引与 `==` 移除代理，杜绝残留或误删其他监听。
  - F3（#62）：`adaptive/FeedRow.java` 新增 `childContentWidth` 辅助并在 `onMeasure` 中统一为正文 `text`（核实正常态等于 `bounds.width`）、转发 `quoteText` 与内联评论子项（`kf.xml` `@style/k7` 左右各 5dp 内边距）扣除子项自身左右 margin 与左右 padding，修复内联评论文字宽度多算约 10dp 导致右端裁切的问题（不改行距）。
  - F4（#73）：`adaptive/FollowingLayout.java` 缓存 AppBar 原始背景（宽屏设为 `BarColors.surface()`，非宽屏恢复原背景而非置 `null`）与各列表原始 `clipToPadding`（仅 `gutter > 0` 时设 `false`，外屏恢复原值），多次开合后外屏与改动前完全一致。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（809,564 字节，SHA-256 `A10E5BBA…A9D51595`），`FoldWindowChecks`（含 F2/F3/F4 新增单测）通过，`dexdump` 核验新增签名一致，未改动任何 smali/Manifest/资源与受保护文件；已更新 `scripts/test_foldable.sh`、`CONTEXT.md` 与本地交付报告 `review/R10/reports/Share-4.1.0-rc.3.report.md`（不进仓库）。
- 签名与验证（Claude，2026-11-28 04:5x）：六组（A、B、C、D、E、F，D 含一次返工；F 是 04:25 第一次签名后 Codex 静态预检发现的 4 处修正，第一次签的包没有交付，已移到 `output/release/archive/Share-4.1.0-rc.3.pre-F_280a0431.apk`）都通过审核后在分支 `feature/settings-sheet` 上重签。APK 35,735,716 字节，SHA-256 `3083d97e…3a23f4cc`；只用新证书 `963a9107…` 签 v1 / v2 / v3，不带轮换证明；包内 versionName / versionCode 仍是 `3.9.6` / `925`；native 库 18 个；包里的 `classes4.dex` 与构建一致（809,564 字节）；7 个静态测试通过；`final_override_scan` 0 处；模拟器 API 37 上 ART 校验 0 错误；密码泄漏检查 0。11:47 覆盖安装到 Fold 8，哈希一致，冷启动进首页无崩溃。待真机验收。

## 4.1.0-rc.2（未发布）

- R09 A 组（信息流首帧排版、内屏设置弹窗圆角、看图缩略图默认收起、内屏左侧栏快捷图标：#61、#57、#60、#54）：
  - A1（#61）：`adaptive/FeedColumns.java` 移除 `OnLayoutChangeListener` 同步 `setPadding`（避免 `View.layout()` 吞掉 `requestLayout()`），改为安装/attach 预写水平 padding 并挂接随 attach/detach 启停的 `ViewTreeObserver.OnPreDrawListener`，发现 padding 变化时取消当前旧帧重排（含 `MAX_CONSECUTIVE_CANCELS = 2` 防循环守卫、`HomeFeed` 跳过保留与 `resolveWidth`/`needsPadding`/`shouldCancelDraw` 纯函数单测），确保个人主页等非首页信息流首帧即按内容列居中。
  - A2（#57）：`adaptive/SettingsSheet.java` 新增 `dialogCornerPx(Context, int)`，`decoded/share_full/smali/oOoOo000.5.smali` 在 `O000000o()LO000o;` 中接入该方法，使内屏 `SettingsSheet` 弹窗态下弹出的设置子窗口统一使用 `28dp` 圆角（外屏整页及非设置页保持原 8dp）；保留 `O00000o0()` 中 `ChoicePopup.place` 原样未激活，并完成语言、文件夹选择、加载进度框、夜间时段、侧栏封面 5 处弹窗入口核查。
  - A3（#60）：`adaptive/GalleryLayout.java` 将 `showThumbs` 初值改为 `false`，每次打开看图页默认收起底部缩略图条（底部无多余空白，保留「缩略图」按钮展开/收起并在同次看图翻页、转屏、开合中保持状态，单击图片行为不变）。
  - A4（#54）：在 `adaptive/HomeLayout.java` 内屏左侧栏头像正上方新增纯 Java 矢量绘制的「设置」「夜间模式」两个 48×48dp 按钮（22dp 图标、日间月亮/夜间太阳双态、黑白 `ink` 随深浅色同步、长按提示与无障碍描述，外屏隐藏）；经 `AdaptiveWindow.Tabs`、`CustomBottomBar.smali` 与 `StatusActivity.smali` 桥接直接复用原抽屉 `O000Oo00.toggle()` 与设置跳转，保证抽屉开关状态与 `ManualTheme` 跟随系统逻辑完全同步；新增 `railBottomLayout` 纯函数实现矮窗口「缩间距 → 移入 `railScroll` 并避让头像」三级防重叠。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（696,344 字节，SHA-256 `69C8A064…19938AEB`），`FoldWindowChecks`（含 A1/A2/A4 新增单测）通过，`dexdump` 核验新增签名一致，6 个受保护文件未变；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。
- R09 B 组（主题页精简与老用户迁移、标题文字跟随主题色：#53、#51）：
  - B1（#53）：`decoded/share_full/smali/Kk.smali` 移除「自定义」「今夜白」「微博蓝」「夜间主题详细设置」四行并调整底部末行间距为 `@dimen/ru`（保留「透明」及两处 `_b.O000o00()` 校验代码不动）；`Ck$O000000o.smali` 隐藏每行右侧「强调色」按钮 `@id/aib`；`adaptive/ManualTheme.java` 新增 `migrateTheme`/`resolveCustomAccent`，在 `oOoOO000.4.smali` 的 `theme_app` / `last_theme_app` 读取点将 `white`/`white_blue`/`custom` 迁移写回 `elegant_purple`（「Share 蓝」），并使历史 `theme_custom_accent_night_color` 恒返回 `0` 恢复各主题默认强调色。
  - B2（#51）：停用 `decoded/share_full/smali/oOoOooO.86.smali` 原版「整条顶栏涂主题色、前景变白、置 `O0000ooO = true`」分支并在 `BarColors.palette` 前推送 `BarColors.titleTheme(...)`；`adaptive/BarColors.java` 新增 `titleColor` 出口及 WCAG 大字 3.0:1 沿色相压暗对比度保护（仅「小草绿」「少女粉」「伊藤橙」触发微调），经 `TopBar.java`、`CommonToolBar.smali` 与 `TopicHomePageToolbarLayout.smali` 仅着色首页标题与下拉箭头、普通二级页标题/副标题、话题页折叠标题；个人主页（`PersonalHomepageActivity`）与 `PersonalHomePageToolbarLayout`、图标/菜单/Tab/状态栏/底栏/左栏/搜索胶囊/设置弹窗均保持开关关闭时的原样。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（699,056 字节，SHA-256 `B216CF33…6041FF1B`），`FoldWindowChecks`（含 B1/B2 新增单测）通过，`dexdump` 核验 12 个新增签名一致，6 个受保护文件未变；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。
- R09 C 组（设置清理、勾选框改开关与主题着色、搜索结果分组、卡片风格定值：#56、#52、#55 + 备忘 #14）：
  - C1（#56）：在对应设置 Fragment 的 `O000000o(Bundle, String)` 中通过 `Preference.O00000oo(false)` 隐藏 9 项失效或与折叠屏架构冲突的设置（不删 XML 节点）：`check_update`（`Mb.1.smali`）、`remind_by_lights`（`mc.3.smali`）、`navigation_position`/`navigation_hide_on_scroll`/`flat_status_bar`/`navigation_theme_color`/`hide_hot_tab`（`gc.3.smali`）、`navigation_anim`（`tc.1.smali`）与 `show_status_space`（`zc.smali`）；同步将冲突/失效项的读取方法固定返回安全默认值（`_b.O000oo0()→false`、`O000OOo0()→2`、`O000ooo0()→true`、`O000ooOo()→false`、`O00OOo0()→false`，`oOoOO000.O0000oO()→true`、`O0000oO0()→true`；保留 `remind_by_lights`、`http_dns`、`video_dns`、`hide_hot_search` 等读取逻辑不动）；`SettingsSearch.HIDDEN_RULE_SOURCES` 与 `visibility()` 规则及 `test_foldable.sh` 扫描列表同步更新为 22 条（8 个文件）。
  - C2（#52）：将 `i`/`l`/`o`/`p`/`q.xml` 全部 29 个 `CustomCheckBoxPreference` 统一替换为 `CustomSwitchPreference`，并同步修正 `mc.3.smali`、`kc.3.smali`（改 `CustomSwitchPreference`）与 `tc.1.smali`（改 `TwoStatePreference`）；将 `fold_settings.xml` 的「玻璃效果」「播放器磨砂效果」改为 `CustomSwitchPreference`，在 `FoldSettingsFragment.smali` 中将 `PreferenceManager` 指向 `"adaptive_window"` 复用原布尔键并在点击回调跳过 `TwoStatePreference`；主题页底部两项（`Kk.smali`/`Gk.smali`）改为与设置页一致的 `SwitchCompat`；`adaptive/BarColors.java` 新增 `switchColors` 与 `tintSwitch(View)`（开启滑块 `BarColors.accent()`、轨道 `0x4d` 透明、浅/深色关态中性灰），由 `CustomSwitchPreference` 无条件调用并与主题页两开关共用。
  - C3（#55）：改写 `adaptive/SettingsSearch.java`，新增 `Row` 与纯函数 `groupRows(List<Row>, List<String>)`，搜索结果按设置首页顺序分组并插入不可点击的强调色粗体分组头，空组不出现，首页页面名与首页分类名归入各自组而不生成「设置首页」组，每条副标题仅显示二级分类（无则隐藏），点击改为按 `rows.getItem(position)` 取对象。
  - C4（备忘 #14）：将 `_b.O00O0oOO()`（`show_status_card`）改为纯黑主题以外固定为卡片风格（不再读偏好）、`_b.O00O0oo0()`（`show_status_card_divider`）固定返回 `false`；确认全仓无其他直接按键名读取点，保留两项 XML 节点与 `zc.smali` 隐藏规则不变。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（703,276 字节，SHA-256 `6AF761D1…9951B73F`），`FoldWindowChecks`（含 C1–C3 新增单测）通过，`dexdump` 核验新增签名一致，8 文件隐藏调用与 22 条搜索规则精确对齐，6 个受保护文件未变；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。
- R09 D 组（个人主页内屏全 Tab 对齐、微博热搜页毛玻璃顶栏与 640dp 内容列：#58、#59）：
  - 共用抽取：`adaptive/FeedColumns.java` 抽出 `MIN_GUTTER_DP = 24`、`MAX_COLUMN_DP = 640` 与共用方法 `contentGutter(...)`（A1 行为不变）；`adaptive/HomeLayout.java` 抽出 `clearToolbarSurface`、`isDarkSurface`、`updateTopBarGlass` 共用毛玻璃顶栏辅助方法（首页行为不变）。
  - D1（#58）：新增 `adaptive/ProfileLayout.java`，在 `PersonalHomepageActivity`（`onCreate`/`onConfigurationChanged`）与 `PersonalHomePageToolbarLayout`（头像位移处）接入薄调用点；内屏封面 `@id/us` 保持满宽，信息块 `@id/a1m`、顶栏 `@id/agr`、Tab 栏 `@id/aeq`（采用 `MarginLayoutParams` 避开 `TabLayout.onMeasure` 忽略水平 padding 的限制并由父 `AppBarLayout` 补满全宽背景）、展开与折叠态头像 `@id/u9` 以及「关于 / 微博 / 相册 / 精选 / 视频 / 文章」全部 6 个 Tab 统一收进 640dp 内容列（先录 `FeedColumns.originalPadding` 并对 `FeedColumns.contains` 让位防双倍留白；相册保持 3 列并由 `OnPreDrawListener` 兜底异步 `setPadding`；`gutter`/简介/标签高度变化时暂置 `WRAP_CONTENT` 并触发 `O0000Ooo(true)` 重算头高防截断）；预写 + `OnPreDrawListener` 取消旧帧保障首帧无闪动；外屏保持原貌。
  - D2（#59）：新增 `adaptive/HotSearchLayout.java`，在 `HotSearchActivity`（`onCreate`/`onConfigurationChanged`，位于 `applyTransparentNavigationBar()` 之后）接入薄调用点；内外屏启用首页同款毛玻璃顶栏（复用 `HomeLayout.updateTopBarGlass` + `GlassCapsule.configureTop` 采样 `CommonViewPager`，调整 Z 序并钉住顶栏使列表无缝从顶栏下滚过，监听 `"glass_effect"` 与 `BarColors.Target` 关闭时退回实色 `BarColors.surface()`，标题继续经 B2 `BarColors.titleColor` 着色），首项留顶距、`OOoo` 下拉圈同步下移、列表底部经 `AdaptiveWindow.bottomInset` 留出导航栏高度；内屏顶栏内容、分类 Tab 与列表收进 640dp 内容列（外屏全宽）；原样保留 `HotSearchNavigationInsetsListener` 与 `applyTransparentNavigationBar()`。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（716,396 字节，SHA-256 `F6C10618…988C7DFA`），`FoldWindowChecks`（含 D1/D2 新增单测）通过，`dexdump -c` 与新增签名核验通过，22 条新增 `test_foldable.sh` 断言及 `test_hot_search_navigation.sh` / `test_search_result_action_bar.sh` 核验通过，6 个受保护文件与 `HotSearchNavigationInsetsListener.smali` 未变；已更新 `adaptive/r8.pro`、`scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R09/reports/Share-4.1.0-rc.2.report.md`（不进仓库）。
  - D 组返工 r1：`scripts/test_foldable.sh` 第 128、443 行两条旧断言改为核对抽取后的 `updateTopBarGlass(...)` 与 `headerGlass.configureTop(backdrop, blurEnabled, surface)`；代码与 dex 未变。
- 签名与验证（Claude，2026-11-28 00:44）：四组（A、B、C、D，C、D 各含一次返工）都通过审核后在分支 `feature/settings-sheet` 上签名。APK 35,694,756 字节，SHA-256 `535b30cd…b496c2ca`；只用新证书 `963a9107…` 签 v1 / v2 / v3，不带轮换证明；包内 versionName / versionCode 仍是 `3.9.6` / `925`；native 库 18 个；包里的 `classes4.dex` 与构建一致；7 个静态测试通过；`final_override_scan` 0 处；模拟器 API 37 上 ART 校验 0 错误；密码泄漏检查 0。00:50 从 4.1.0-rc.1 覆盖安装到 Fold 8，哈希一致，冷启动和改过的几个页面都打开过、没有崩溃。待真机验收。

## 4.1.0-rc.1（未发布）

- R08 A 组（主题色 `#1b92e2`、去壁纸取色、色块与发博按钮一致、主题列表底栏黑条修复：#47、#49、#50）：
  - A1：默认主题 `elegant_purple`（`style/jn`）主色/强调色/链接色/控件激活色改为 `#1b92e2`、按压高亮改为 `#331b92e2`；`colors.xml` 的 `ms`/`mt`/`mu` 同步改为 `#ff1b92e2`；`Kk.smali` 主题列表显示名称由「淡雅紫」改为「Share 蓝」（保留键名 `"elegant_purple"` 不做数据迁移）。
  - A2–A3：`night_blue`（`style/ju`）强调色 `o1`/`ny` 与 `nx` 统一改为 `#ff1b92e2`；清理 `res/values/colors.xml` 全部 21 处 `@android:color/system_accent*` 引用（5 处强调色改为 `#ff1b92e2`，7 处误替的深底/禁用/水鸭青恢复固定值，9 处灰字/图标恢复固定中性灰与柔白），彻底脱离壁纸取色；首页「微博 / 消息 / 热门」标题与顶栏图标在浅色模式经 `@color/px` 呈现 `#1b92e2`、深色模式保持高对比柔白。
  - A4：`adaptive/BarColors.java` 新增 `DEFAULT_ACCENT = 0xff1b92e2`、`accent()`、`accent(int)`、`normalizeAccent`、`accentWithAlpha` 与 `onAccent`，由 `oOoOooO.86.smali` 在 `BarColors.palette(III)` 前推送 `O0000o`；将 `SettingsSelection`（接入 `BarColors.Target` 实时刷新）、`PlayerMoreSheet` 开关开启轨道、`PlayerChrome` 竖屏展开链接及 `0x33` 点击高亮、`FloatingNavigationBarDelegate` 强调色与 `CustomBottomBar.accentColor()` 迁移至 `BarColors.accent()`，保留 `#ff8200`、点赞红心与中性底色不变。
  - A5（#49）：`oOoOO000.4.smali` 的 `accent_color_theme` 默认值由 `false` 改为 `true`，使全部 14 个彩色浅色预设的主题色块与发博 FAB 颜色一致；`oOoOooO.86.smali` 的 `O00000oo()` 移除白底主题强制返回纯白的分支，使「今夜白」「微博蓝」的 FAB 变为 `#1b92e2` 不再隐身；`StatusActivity.O000oo()` 改用 `BarColors.onAccent(fabColor)` 着色外屏笔图标并在 `onThemeChange` 同步刷新。
  - A6（#50）：`ThemeListActivity.onThemeChange(LRy)` 在 `p1.O00000o0(p0)` 后补调 `LooO00000;->O0O0O0o()V` 恢复透明导航栏与 `LAYOUT_HIDE_NAVIGATION | LAYOUT_STABLE`，并移除旧版 `LoOoo00O0.O00000Oo` 覆写、改由 `BarColors.pageStatus(p0, BarColors.surface())` 同步状态栏，修复点击切换主题后底部出现黑条的问题。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（624,208 字节，SHA-256 `9CDE100A…8E7EB129`），`FoldWindowChecks`（含新增 `BarColors` 强调色与 `onAccent` 用例）通过，`dexdump` 核验新增方法签名一致，6 个受保护文件与基线逐字节一致；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。
- R08 B 组（热门页分类栏下移与去重、内屏隐藏右上角搜索、搜索页悬浮磨砂胶囊与 640dp 内容列：#42、#43、#44）：
  - B1（#42）：`res/layout/f8.xml` 根容器加 `android:tag="hot_category_root"`；`adaptive/HomeFeed.java` 识别该容器并施加 `paddingTop = extra`、对其子视图以 `extra = 0` 递归（内部列表仅加水平列边距、`OOoo` 下拉刷新圈不再下移 `extra`），顶栏展开/收起时分类栏分别紧贴「热门」标题栏与状态栏玻璃条且切 Tab 不跳动；内屏下分类栏（含编辑按钮与底线）对齐 640dp 内容列、背景统一用 `BarColors.surface()` 并随主题刷新，外屏维持通栏。新增 `adaptive/HotCategories.java` 并在 `ooo0oo0O.31.smali` 接入，首次保存前剥离虚拟「发现」（`gid="-100"` / `containerid="231619"`），读取 `CSC%category` 时自动清理残留「发现」与头部重复「推荐」「热门」并回写修复缓存。
  - B2（#43）：`adaptive/TopBar.java` 新增 `showSearchMenu(swDp)` 与 4 参 `limitMenu(Activity, Menu, int, int)`，按 `AdaptiveWindow.useRail` 在显示左侧 Rail 时隐藏微博、消息、热门三页右上角 `@id/co` 搜索按钮（外屏保留）；`StatusActivity.onPreparePanel` 切换至新签名；`adaptive/HomeLayout.java` 在 `wide` 翻转时 `post(invalidateOptionsMenu)` 及时刷新菜单。
  - B3（#44）：不改共用 `b0.xml`/`jn.xml` 结构与 `SearchView.smali`，新增 `adaptive/SearchLayout.java` 仅在 `SearchActivity` 运行时将搜索栏改造为悬浮的「44dp 圆形磨砂返回钮 + 10dp 间距 + 44dp 全圆角磨砂胶囊」（复用 `GlassCapsule.configureSearch` + `CapsuleShadow`，关闭玻璃效果自动回退实色胶囊 + 描边，清空 `@id/i_` 底色/底线与 `CardView @id/i9` 底色/阴影，修正 `@id/sp` 在 `sw600dp` 下高度溢出）；三状态列表（`Sa.1`、`lb.3`、`LooO0OO00`）均加顶部搜索栏留白、`setClipToPadding(false)` 并随 `@id/aam`/`@id/content` 切换采样源，内屏经 `FeedColumns.gutter(..., 24dp, 640dp)` 对齐 640dp 内容列（外屏搜索栏左右 16dp）；`SearchColors.header` 去掉「热门搜索　更多 >」灰底改透明底，结果页底部讨论胶囊内屏同步对齐内容列；保留 `SearchOpaqueRunnable`、`applyContentEdgeToEdge()`、自动弹键盘与圆形展开动画。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（636,532 字节，SHA-256 `70663D64…1CC091E3`），`FoldWindowChecks`（含 B1–B3 新增单测）通过，`dexdump` 核验全部新增签名精确匹配，6 个受保护文件与基线逐字节一致；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。
- R08 C 组（微博自定义表情显示：#45）：
  - C1：删除 `decoded/share_full/smali/ooOoooo0.47.smali` 中官方表情包超过 5 个时只保留最后 3 个的 `subList` 截断（不动请求、签名与登录判断）；在 `decoded/share_full/smali/ooo0000.7.smali` 接入 `EmoticonStore.logOfficialPacks` / `onOfficialMerged`，待 `LooOooooO` 合并进 `LCx.O0000OOo` 后在主线程防抖输出一行 `ShareFold` 日志（包数量、包 id 与 `O0000OOo` 条目数，不含账号信息）；顺手补齐 `Cx.O000000o(LCx$O00000Oo;)` 漏查的 `LCx.O0000OOo` 与内置兜底表。
  - C2：新增 `adaptive/EmoticonStore.java`（并在 `adaptive/r8.pro` 显式 `-keep`），只用 `getApplicationContext()` 与 `getFilesDir()` 后台读取 `assets/emoticon_extra/index.json`（1948 词条 / 1247 张 72×72 WebP），先复制到临时目录并写 `.ready` 标记再原子改名至 `<filesDir>/emoticon_extra/<version>/`、清理旧版本目录后经 `volatile` 表发布，异常仅打 `ShareFold` 日志不崩不死循环；在 `Cx.O000000o(Context, Spannable, int, int)` 作为最后一层接入 `EmoticonStore.path(Context, String)`，复走 `LAx` → `Lox` 本地 `FileInputStream` + `BitmapFactory` 解码链路，不联网、不加入 `EmoticonPicker`。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（647,708 字节，SHA-256 `72F52704…06468C44`），`FoldWindowChecks`（含 `EmoticonStore` 解析、完整性校验、旧版本清理与日志格式单测）通过，`dexdump` 核验新增签名精确匹配，`assets/emoticon_extra/index.json` 校验 1247 个图片文件完整无缺失，6 个受保护文件与基线逐字节一致；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。
- R08 D1 组（设置承载页与三种显示方式：#46）：
  - 承载页升级（B2 方案）：`SettingActivity.smali` 父类由 `LooO00000` 改为 `SettingChildActivity` 并实现 `SettingsSheet$Host`（零反射，`Tb`/`gc`/`Hl` 零改动）；原 `O000oo0O()V` 改名 `closeSettingsActivity()V`、`O000oo0o()V` 改名 `showSettingUpdateDialog()V` 并有意将 `O000oo0O()V` 重写为空方法，避免 `FragmentActivity.onCreate` 自行建 Fragment；仅重写非 `final` 的 `O000Oo0o()`（不碰 `final onBackPressed()`）、`O000Ooo()`、`O000o00O()`、`O000oOO0()`、`O000o()`、`O00O0Oo()`、`O000oOo()`、`O000oOo0()`、`O00000o0(String)`、`O000ooO0()` 与 `onConfigurationChanged`。
  - 三种显示方式与弹窗壳：新增 `FoldSettingsTheme`（`styles.xml` + `AndroidManifest.xml`）与 `adaptive/SettingsSheet.java`（含退路开关 `sheetAllowed()`），按当前窗口尺寸在 `onCreate` 与 `onConfigurationChanged` 原地切换不重建：外屏（`sw < 600dp`）为不透明整页 + 原 `CommonToolBar` + 子页右滑进出动画；内屏两栏（`sw ≥ 600dp` 且宽 `≥ 840dp`）为底部 28dp 顶圆角弹窗 + 40% 变暗层（点外部关闭），左栏 38%（300–420dp）放 `Xb` + 1px 竖线 + 右栏默认「基本设置」`Tb`；内屏单页（`sw ≥ 600dp` 且宽 `< 840dp`）为同款弹窗单页，返回回到 `Xb` 且不销毁 `Xb`。弹窗态状态栏与导航栏透明、图标明暗跟随下层页面，由 `SettingsSheet` 画轻量标题行并拦截 `Hl.O00O00oo()` 标题防左栏覆盖右栏。
  - 配套清理与入口统一：删除 `adaptive/Embedding.java` 的 `settings` 与 `settings-placeholder` 规则（保留 `SettingsPlaceholderActivity` 类）；`AdaptiveWindow` 的 `centerSettings`/`refreshSettingsBar` 与 `BarColors.status(View)` 在弹窗模式跳过；`SettingsSelection` 改按 `SettingsSheet.isTwoPane` 与左栏容器范围高亮选中项（颜色 `BarColors.accent()`）；`Xb.O00000o0` 改调 `SettingsSheet.openChild`；`Fk.smali`（`Lrc`）与 `SharePersistentService.smali`（`Lmc`，保留 `PendingIntent` flag）改调 `SettingsSheet.createIntent` 打开 `SettingActivity` 并直达初始子页。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（662,104 字节，SHA-256 `F6CC72B0…0646ABC6F`），`FoldWindowChecks`（含三种模式阈值与弹窗几何单测）通过，`dexdump` 与 `SmaliBuilder` 校验通过，6 个受保护文件与基线逐字节一致；已更新 `scripts/test_foldable.sh` 与 `CONTEXT.md`，交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。

  - D1 返工：连续切换子页时在同一事务内先移除旧页再添加新页；修复列表内边距引发的异常、从直达入口恢复后跳错页，以及开合时的顶栏间距和系统栏图标。返工后 dex 为 662,652 字节，SHA-256 `8BE13177…C1C3F067`。

- R08 D2 组（内屏设置弹窗细节：#46）：增加 36×4dp 拖动把手、弹窗滑入与滑出动画、列表顶部下拉关闭与回弹，以及避开导航栏的设置首页版本号。把手和版本号随深浅色刷新；开合或转屏时取消弹窗动效并保留当前子页。adaptive dex 已重建，离线检查通过，待审核和真机验收。
- R08 E 组（设置页搜索与 D2 退场途中配置变化修复：#48）：
  - 顺手修复 D2 遗留：`SettingsSheet.resetSheetMotion()` 在关闭动画进行中（`closing == true`）遇到开合/转屏/尺寸变化时不再取消关闭，直接经 `finishDismiss()`（`finishRequested` 守卫）结束页面且不重复 `finish`；`dismiss()` 同步收起键盘与取消定位高亮。
  - 新增 `adaptive/SettingsSearch.java`：运行时用 `Resources.getXml()` 解析全部 12 份设置 XML（含 `fold_settings` 与分类名），按当前语言缓存并记录首次耗时；严格同步 13 处原代码隐藏/移除规则（含反射调用 `_b.O000oOoO()` 且失败按隐藏处理、`SDK_INT` 26/29 分支与无条件隐藏项）。
  - 搜索框与交互：弹窗模式将左栏/首页标题行改为「× + 44dp 全圆角搜索胶囊」（`BarColors.raised()` 实底、`HeaderIconDrawable` 矢量放大镜与清除钮）；外屏整页保留原版 `CommonToolBar`，在其下方加独立一行胶囊并在进入子页时随首页隐藏；打开不自动弹键盘，弹窗态用 `SOFT_INPUT_ADJUST_NOTHING` + `WindowInsets.Type.ime()` 仅给结果列表加底部留白；实现去空格不区分大小写匹配、返回键分层清搜索、胶囊/列表顶部下拉关闭，以及开合/转屏保留搜索状态并收起键盘。
  - 点击定位与高亮：复用 `SettingsSheet.navigateToChild()` 打开或复用子页（两栏保留左栏搜索并同步 `SettingsSelection`），等待新子页视图就绪后按 `android.R.id.title` 翻屏定位至视口上方约 1/3（「微博样式」滚外层 `NestedScrollView`），叠 `BarColors.accent()` 约 30% 透明度 900ms 淡出并在行回收/切页时移除。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（689,816 字节，SHA-256 `A16FFBA7…4DDDF0EE`），`FoldWindowChecks` 与 `dexdump -c` 通过，更新 `scripts/test_foldable.sh`（含 13 处隐藏调用与规则表同步校验）与 `CONTEXT.md`，6 个受保护文件未变；交付报告见本地 `review/R08/reports/Share-4.1.0-rc.1.report.md`（不进仓库）。
- 签名与验证（Claude，2026-11-27 21:14）：六组（A、B、C、D1、D2、E）都通过审核后在分支 `feature/settings-sheet` 上签名。APK 35,678,372 字节，SHA-256 `b163999b…16bd292`；只用新证书 `963a9107…` 签 v1 / v2 / v3，不带轮换证明；包内 versionName / versionCode 仍是 `3.9.6` / `925`；native 库 18 个；包里的 `classes4.dex` 与构建一致；7 个静态测试通过；`final_override_scan` 0 处；模拟器 API 37 上 ART 校验 0 错误；密码泄漏检查 0。待真机验收。

## 4.0.0（2026-11-25）

折叠屏与大屏适配的第一个正式版。App 内容和 `3.9.6-foldable.1-rc.13` 相同，汇总 rc.2–rc.13 的全部改动（见下面各节）；这一版换了签名证书，项目版本号也改成独立的 `X.Y.Z`。

- 要点：
  - 首页：按窗口宽度切换导航（外屏玻璃胶囊或 X 式通栏，内屏左侧 Rail），信息流全宽，磨砂顶栏和底栏，网格分组菜单。
  - 信息流：头像独占 52dp 列，图片按栏宽排版，X 式转发引用框。
  - 详情页：内屏横屏正文和评论分栏（比例可调、可收起、1px 分界线），磨砂评论胶囊和发评论面板。
  - 图库：开合屏保留缩放中心，长图铺宽，缩略条。
  - 设置、私信：Activity Embedding 分栏；「折叠屏与大屏」设置分类；屏幕方向「跟随系统」；登录页适配宽窗口。
  - 视频播放器：新控制层（默认隐藏、圆形磨砂按钮）、更多菜单、悬浮窗、「详情」分栏（圆形按钮 / 全屏按钮、双指捏合）。
  - 精简：删除乐播投屏 SDK、启动检查更新和升级说明弹窗、高级版推广；关于页只留「检查更新」和「版本号」。
- 签名：
  - 换成新证书 `963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899`（RSA 4096，CN=Share Foldable）。
  - 旧证书 `4abaeb3c…5bbe75` 随上游仓库公开过，所以用 APK Signature Scheme v3 的签名轮换：旧证书签 v1 / v2，并签一份轮换证明（lineage），交给新证书签 v3（Android 9 及以上生效）。
  - 装过 rc.1–rc.13 的手机可以直接覆盖安装，登录和设置保留。装了 4.0.0 之后，在 Android 9 及以上，旧证书签的包不能再覆盖安装（轮换证明里旧证书没有 rollback 权限）。
  - 原版 Share 或其他签名的版本，仍要先卸载。
  - 之后的版本（用户 2026-11-25 决定）：4.0.1 起只用新证书签名，不带轮换证明，也不再需要旧证书。已装 4.0.0 的设备可以直接升级（模拟器实测，升级后系统不再记录旧证书）；还停在 rc 或上游旧版的设备，要先装 4.0.0，或者卸载重装。
- 版本号：
  - 项目版本从 `3.9.6-foldable.1-rc.N` 改为独立的 `X.Y.Z[-rc.N]`，下一个测试包是 `4.0.1-rc.1`（修正）或 `4.1.0-rc.1`（新功能）。规则见 `docs/VERSIONING.md`。
  - 关于页「版本号」显示 `4.0.0`；APK 内的 `versionName` / `versionCode` 仍是上游的 `3.9.6` / `925`，没有改。
- 脚本：`scripts/build_signed.sh` 默认只用新证书签名；设了 `SHARE_SIGNING_LINEAGE` 和 `SHARE_OLD_KEYSTORE_PASSWORD` 时，按 4.0.0 的方式新旧证书一起签（只用于重签过渡版）；`SHARE_BUILD_VERSION` 可以直接写完整版本号，例如 `4.0.1-rc.1`。
- 验证（Claude）：2026-11-25 签名，APK 32,197,732 字节，SHA-256 `ef39ef71…df32377`。v1 / v2 / v3 验证通过，v3 带轮换证明（旧 `4abaeb3c…` → 新 `963a9107…`，旧证书 rollback = false）；包内 versionName / versionCode 仍是 `3.9.6` / `925`；native 库 18 个；包里的 `classes4.dex` 与构建一致；7 个静态测试通过；`final_override_scan` 0 处；模拟器 API 37 上 ART 校验 0 错误；模拟器上先装 rc.13 再 `install -r` 4.0.0 成功（首次安装时间不变，是原地升级；系统记录了新旧两个证书），之后再装 rc.13 被拒绝（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`）；密码泄漏检查 0。真机：2026-11-25 17:33 在 Fold 8（Android 17）上从 rc.13 覆盖安装 4.0.0 成功，首次安装时间不变，系统记录了新旧两个证书，机上 `base.apk` 哈希一致；打开后直接进首页，登录保留，没有崩溃。
- 已知问题：
  - 只在 Galaxy Z Fold 8 上做过真机验收，普通手机（OnePlus 12）没有单独验收。
  - F4 竖屏刚进详情时第一下滑动偏难（R07 ★Q1），本版没改。

## 3.9.6-foldable.1-rc.13（2026-11-25）

- R07 A 组（详情页四项：第 32、33、35、40 项）：
  - A1（#32）：`adaptive/GlassCapsule.java` 新增支持 `ViewGroupOverlay` 宿主的 4 参数 `capture(source, target, overlayHost, frame)` 与 `configureComment(view, host, dark)`，采样尺寸仍取 `commentGlass` 自身宽高，屏幕坐标取宿主屏幕位置叠加 `commentGlass` 偏移，可见性以宿主判断并在首次采样成功后触发 `commentGlass` 重绘；修复详情页「说点什么吧」胶囊因 `overlay` 子视图 `isShown()` 恒假而退化为不透明底色的问题，关闭「玻璃效果」回退路径不变。
  - A2（#33）：`adaptive/DetailLayout.java` 将分栏左栏 80dp 底部留白从 `ScrollView (reader)` 移至 `LinearLayout (article)`（保留 `setClipToPadding(false)` 与 `setFillViewport(true)`），解决略长于视口的图文帖在 `#tb` 正文及单图区域拖不动并误触开图的问题。
  - A3（#35）：`StatusDetail2Activity.smali` 的 `O000000o(III)` 改为调用 `DetailLayout.syncCommentNestedScroll(Activity, View, boolean)`；分栏态下始终保持右栏评论 `RecyclerView` 嵌套滚动开启并同步设置 `PullToRefreshLayout.setScrollUpChild` 为当前 Tab 页的 `RecyclerView`（切换转发/评论/赞同步更新），退出分栏时清掉 `scrollUpChild` 恢复原逻辑；修复竖屏滑过后转横屏评论下滑即触发下拉刷新（竖屏起手手感按 R07 约定暂不改）。
  - A4（#40）：核查全仓 `oOoOooO.O000o000` 及 `Sy.O0000ooO` 无原地修改后，在 `adaptive/AdaptiveWindow.java` 新增 `applyThemedBackground(View, Drawable)` 通过 `ConstantState.newDrawable(...).mutate()` 为每个根 View 复制独立主题背景，并在 `decoded/share_full/smali/oOoOooO.86.smali` 的 `O000000o(View)` 替换原 `setBackground` 调用，从源头消除分栏切换改写共享背景 bounds 导致的详情页黑区。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（611,248 字节，SHA-256 `65230DE6…C716BCB0`），`FoldWindowChecks`（含新增 `DetailLayout.activePagerChildIndex` 用例）通过，`dexdump` 确认新增方法签名匹配，6 个受保护文件与基线逐字节一致；已更新 `scripts/test_foldable.sh` 断言与 `CONTEXT.md`，交付报告见本地 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.report.md`（不进仓库）。
- R07 B 组（播放器分栏稳定性：第 36、37 项）：
  - B1（#36）：在 `adaptive/Embedding.java` 建立由 `AdaptiveWindow` 既有 `ActivityLifecycleCallbacks`（`onActivityCreated/Started/Stopped/Destroyed`）驱动的播放页（存活与 started 可见态）及 `PLAYER_DETAIL_SPLIT` 副栏详情页（含右栏延伸嵌入栈与变化监听）登记表，并公开查询/监听接口供 C 组复用；在 `MediaPlayerItemView.smali` 的 `O0000oO()` 悬浮窗判断后接入 `Embedding.suppressInlineAutoPlay(View)`，在存在可见 `MediaPlayerActivity` 或处于 `PLAYER_DETAIL_SPLIT` 副栏且播放页存活时跳过行内视频自动播放，避免抢占全局单例 `oOooOO0o` 并破坏左栏 `SurfaceTexture`；复核副栏隐藏/销毁路径不误杀左栏播放器，按约定保留 `oOooO.22.smali` 的 `SurfaceTexture.release()` 不动。
  - B2（#37）：`adaptive/PlayerChrome.java` 将非紧凑横屏底边距由 `10dp` 调为 `5dp`（下移 `5dp = 13px`，紧凑横屏保持 `10dp`），使 Fold 8 F3 16:9 视频时右下角胶囊由 `y=[1601, 1696]` 移至 `y=[1614, 1709]`，完整落在视频底边 `y=1612` 下方黑边内；同时在 `adaptive/VideoGlass.java` 的 `drawBackdropFor()` 新增竖直重叠判定（`MIN_BLUR_OVERLAP_RATIO = 0.20f`），重叠在 `0` 到胶囊高度 `20%` 之间时跳过模糊帧仅绘统一 `FROST_TINT` 与描边，消除不同宽高比擦边硬线。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（616,008 字节，SHA-256 `F9914075…7650E947`），`FoldWindowChecks`（含新增 B1/B2 边界用例）通过，`dexdump` 确认新增签名精确匹配，6 个受保护文件与基线逐字节一致；已追加 `scripts/test_foldable.sh` 断言、`CONTEXT.md` 与本地 rc.13 交付报告 B 组。
- R07 C 组（播放器交互：第 41、38、39 项）：
  - C1（#41）：在 `adaptive/Embedding.java` 新增 `isPlayerDetailSplitActive(Activity)`、`closePlayerDetailSplit(Activity)`（倒序关闭右栏全部页面含右栏内延伸打开的二级页，左栏播放页受 `FinishPrimaryWithSecondary = NEVER` 保护不被连带关闭）、`bindMediaPlayerVideo(...)`、`isSameVideoIdentity(...)` 与 `handleVideoClickInSplitDetail(...)`；在 `MediaPlayerActivity.onCreate()` 绑定当前视频标识、`openDetailFromCapsule()` 增加分栏防重复叠开守卫，并在 `MediaPlayerService.O00000Oo` 入口拦截右栏详情里的视频点击（同一条视频关右栏回全屏续播，另一条视频关右栏和旧播放页后全屏打开新视频，不出现双播放页）。
  - C2（#38、#41）：`adaptive/PlayerChrome.java` 将横竖屏右下角「详情」文字胶囊改为圆形磨砂纯图标按钮（常规 36dp、紧凑横屏 34dp，接入 `registerSurface` 实时磨砂），非分栏复用 `PlayerMoreSheet` 同款分栏矩形图标（`contentDescription = "查看微博详情"`），分栏态切换为向外展开的全屏图标（`contentDescription = "全屏观看"`，点击关掉右栏）；在窗口宽度变化、`onResume`、焦点变化、`show()` 及副栏创建/停止/销毁监听中实时刷新。
  - C3（#39）：核查 `MediaPlayerActivity → ooO00000 → oOo0OOoO → oOo0Oo0O → O000oO0O → OO0OOO → O000O0OO → O0OOoOo → Activity` 全父类链非 `final` 后，在 `MediaPlayerActivity.smali` 新增 `dispatchTouchEvent(MotionEvent)` 覆写交由 `PlayerChrome.onActivityTouchEvent(MotionEvent)` 处理；通过关闭 quick scale 的 `ScaleGestureDetector` 识别双指捏合（≤ 0.80 且缩小 ≥ 28dp 打开详情：F3 进分栏，F4/F1 进普通详情页）与双指张开（≥ 1.25 且增大 ≥ 28dp：分栏回全屏，不分栏无动作），第二指按下即向下游补发一次合成 `ACTION_CANCEL` 并在 `onSingleTap()` 拦截原 `MediaPlayerTouchController` 对 `ACTION_CANCEL` 误排的单击回调；触发后冷却 500ms 并轻震，锁屏（`Ln.O00000Oo` 可见）、竖屏正文展开、更多菜单打开与拖进度条时不触发。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（623,456 字节，SHA-256 `C713FBC4…FE4868C96`），`FoldWindowChecks`（含新增 C1/C2/C3 用例）通过，`dexdump` 确认全部新增签名精确匹配，6 个受保护文件与基线逐字节一致；已追加 `scripts/test_foldable.sh` 断言、`CONTEXT.md` 与本地 rc.13 交付报告 C 组。

- 验证（Claude）：
  - A、B、C 三组都是一次审核通过，没有返工。B 组第一次启动时 agy 后台报错，0 步，重试后成功。
  - 每组都做了这些检查：dex 重建后和执行方产物逐字节一致；7 个静态测试、FoldWindowChecks 通过；`check_refs` missing=0；`final_override_scan` `bad 0`（C 组新增的 `dispatchTouchEvent` 重写，整条父类链都不是 final）；未签名构建在 Android 37 模拟器上通过 ART 类校验（0 错误）。
  - C 组在 `MediaPlayerService.smali` 新增 3 个只读的 static 方法，用来读取视频标识（混淆过的数据类只能在 smali 里读），审核接受。
- 签名：最终签名包也通过了 ART 类校验（0 错误）。
  - APK 32,193,636 字节，SHA-256 `29bbd590…4170fde9`。
  - 证书 SHA-256 `4abaeb3c…5bbe75`，与 rc.1–rc.12 相同，可以覆盖安装。
  - 验收清单见本地 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.验收清单.md`（不进仓库）。
- 真机：2026-11-25 12:43 装到 Fold 8，机上 `base.apk` 哈希一致；用户真机验收全部通过。

## 3.9.6-foldable.1-rc.12（2026-11-25）

- 修复真机点开视频播放器崩溃（用户反馈 #34，`java.lang.LinkageError: Method void com.hengye.share.module.media.MediaPlayerActivity.onBackPressed() overrides final method in class LoOo0Oo0O;`）：
  - 删除 `decoded/share_full/smali/com/hengye/share/module/media/MediaPlayerActivity.smali` 中 rc.11 A 组新增的 `.method public onBackPressed()V`，不再覆写父类 `oOo0Oo0O` 的 `final` 方法。
  - 在 `adaptive/PlayerChrome.java` 新增 `public boolean consumeBackKey(KeyEvent event)`（正文展开时拦截 `KEYCODE_BACK` 的 `ACTION_DOWN`/`ACTION_UP` 并于 `ACTION_UP` 收起正文，保留 `handleBackPressed()` 供竖屏左上角返回按钮复用），并在 `MediaPlayerActivity.dispatchKeyEvent(Landroid/view/KeyEvent;)Z` 开头接入该拦截；正文未展开时与 rc.10 返回行为完全一致，完整保留 rc.11 B–F 组改动。
  - 更新 `scripts/test_foldable.sh`（断言 `MediaPlayerActivity.smali` 不含 `.method public onBackPressed()V` 且 `dispatchKeyEvent` 调用 `PlayerChrome;->consumeBackKey(Landroid/view/KeyEvent;)Z`）、重编 `decoded/share_full/classes4.dex`（608,840 字节，SHA-256 `BE3603C9…5971340`，`Window and split boundaries passed`）并更新 `CONTEXT.md`；交付报告见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.12.report.md`（不进仓库）。

- 验证（Claude）：Gemini 续跑 A 组对话（`gemini-4-neon-medium`）返工，Claude 一次审核通过；dex 重建与执行方产物逐字节一致，7 个静态测试、FoldWindowChecks、`check_refs`（missing=0）通过；新增的 `review/tools/final_override_scan.py`（13,880 个类，`bad 0`）确认再没有重写父类 `final` 方法的地方；未签名构建和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。APK 32,185,444 字节；SHA-256 `c93ba25c…25a362b6`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.11 相同，可覆盖安装）。2026-11-25 10:23 装到 Fold 8（机上 `base.apk` 哈希一致）。验收清单见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.12.验收清单.md`（不进仓库）。

## 3.9.6-foldable.1-rc.11（2026-11-25）

- 对应方案：R06 rc.11 视频播放器升级方案（本地 `review/R06/R06_rc11_视频播放器升级方案.md`，不进仓库）：第 31 项视频播放器升级（A–E 组）+ 第 28 项悬浮窗锁方向（D 组）+ 删除临时耗时日志 `PerfLog`（F 组）。
- 验证（Claude）：A–F 组由 Gemini（Antigravity CLI）逐组实现，Claude 逐组审核全部通过、无返工；Claude 修正两处测试写法（版本文件断言不再写死 rc 号；C 组 `@id/g0` 断言的 `sed` 范围）。每组 dex 重建与执行方产物逐字节一致，受保护文件（`Hl`、`Hl$O000000o`、`iz`、`WSUtils`、`Lf`、`zA`）与基线逐字节相同；7 个静态测试、FoldWindowChecks、`check_refs`（missing=0）全部通过；每组未签名构建和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。包内版本 3.9.6（925）、`assets/foldable_version.txt` 为 `3.9.6-foldable.1-rc.11`；native 库 18 个与 rc.10 相同。APK 32,185,444 字节；SHA-256 `133045b4…a64b8e1a`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.10 相同，可覆盖安装）。rc.10 未单独装机，验收清单见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.验收清单.md`（不进仓库，已并入 rc.10 验收项）。
- R06 rc.11 F 组（删除 `PerfLog`）：
  - 整体删除 `adaptive/PerfLog.java`（原 F1 临时冷启动耗时日志）及全仓全部 18 处调用点：`adaptive/TopBar.java`（3 处）、`StatusActivity.smali`（4 处，含清理 `loadCachedProfileBeforeFetch` 仅用于日志传参的寄存器准备）、`hd.3.smali`（2 处）、`ld.3.smali`（1 处）、`Te.1.smali`（5 处）、`Mf.1.smali`（1 处）、`smali_classes2/pf.smali`（2 处）；完整保留 F2（`StatusActivity.loadCachedProfileBeforeFetch()`）、A1（`TopBar` 头像解包）与 A2（`Te.1` `pendingAutoRefresh`）逻辑，未触碰任何播放器与受保护文件。
  - 将 `scripts/FoldWindowChecks.java` 与 `scripts/test_foldable.sh` 中原要求 `PerfLog` 存在的断言改为断言 `adaptive/PerfLog.java` 不存在且 `adaptive/`、`smali*` 无 `PerfLog` / `"perf ` 引用；更新 `CONTEXT.md` F1 记录为「rc.11 已整体删除」。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（608,720 字节，SHA-256 `B6DB0E77…BD26AD40`），`FoldWindowChecks` 通过，`dexdump` 确认 `classes4.dex` 已无 `PerfLog` 类或引用，6 个受保护文件未改动。
- R06 rc.11 E 组（「详情」分栏）：
  - 在 `adaptive/Embedding.java` 新增 `player-detail` `SplitPairRule`（`MediaPlayerActivity` → `StatusDetailActivity` / `StatusDetail2Activity`），仅在内屏横屏且窗口够宽（`widthDp > heightDp && AdaptiveWindow.canSplit(w, h, 0.58f)`，`minWidthDp = 870`，`ALWAYS_DISALLOW` 竖屏）时以固定 58:42（`LEFT_TO_RIGHT`，不受用户分栏比例偏好影响）将视频放左栏、详情放右栏；通过 `SplitPairFilter` 专属 `secondaryActivityIntentAction`（`com.hengye.share.PLAYER_DETAIL_SPLIT`）限定只对「详情」胶囊生效，并将 `MediaPlayerActivity` 移出 `alwaysExpand`（独立打开仍 100% 全屏，原有 `messages` / `settings` / `settings-placeholder` 与其他详情入口行为保持与 rc.10 一致）。
  - `MediaPlayerActivity.onDetail()` 改走新增 `openDetailFromCapsule()`（不 `finish()`，优先复用缓存 `O000O0Oo` 微博对象秒开并打上分栏 action，进分栏前自动收起可见控制层；更多菜单「查看微博详情」继续走 `openStatusDetail()` 零改动）；改造 `onPause` / `onStop` / `onResume` / `onWindowFocusChanged` / `onConfigurationChanged` 与 `AdaptiveWindow.hasResumedActivity()`，保证分栏时左栏不断流、不暂停、不重建解码器，被应用内覆盖/折叠或按 Home 时安全暂停不漏音，外屏/竖屏/直板机退回全屏详情并返回后自动续播，返回全屏时重置启动防连点锁并禁用分栏态左栏侧滑与沉浸栏跳动。
  - `adaptive/PlayerChrome.java` 支持分栏窄左栏（如 Fold 8 的 `541×704dp`）：已分栏且 `widthDp >= 420dp` 时保持 3.1 横屏排布，`< 600dp` 自动切换紧凑尺寸（不挤不截断），并在右栏获焦时保持 3 秒自动隐藏与 `VideoGlass` 停帧。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（613,644 字节，SHA-256 `751139DE…A0ABC1F26`），`FoldWindowChecks`（含新增 `Embedding` 与 `PlayerChrome` 边界用例）通过，`dexdump` 核对签名一致，6 个受保护文件未改动；已补充 `scripts/test_foldable.sh` E 组断言。
- R06 rc.11 D 组（悬浮窗 + 第 28 项）：
  - 新增 `adaptive/MiniPlayer.java` 接入 `MediaPlayerService` 悬浮窗：仅保留左上「回到视频」（回到播放页不断流续播）与右上「关闭」两枚按钮（无 ±10 秒和中央播放键），配右下角等比缩放区（按钮隐藏时照常可拉）；实现单击显隐、双击暂停/继续（播完双击重播）、按住直接拖动（超 touch slop 才触发，不干扰双击、不自动吸边）与右下角投影等比缩放四种手势；启用 `PixelFormat.TRANSLUCENT` 与 14dp 圆角轮廓裁剪（TextureView 干净裁圆角）；默认宽为屏幕短边 70%、最小 30%、最大 `屏宽 - 32dp` 且受屏高与屏幕边界钳制，位置与大小记忆至 `adaptive_window`（`mini_player_x`、`mini_player_y`、`mini_player_width`），折叠/展开/旋转时经 `onConfigurationChanged` 与 `DisplayListener` 自动夹回新屏幕范围。
  - 第 28 项修复：移除 `MediaPlayerService` 全部 3 处 `screenOrientation` 硬编码（及 `onCreate` 初始值与延迟 Runnable `oooO0o00.13`），统一改为 `SCREEN_ORIENTATION_UNSPECIFIED (-1)`，开悬浮窗不再锁方向；重构 `MediaPlayerService.O00000Oo` 路由——悬浮窗开着时点别的视频同步释放旧解码器并关闭悬浮窗后正常打开播放页，点同一视频（按微博 `statusId` / `mediaId` / `objectId` / 规范化 URL 判定）直接回到播放页接着播；不动 `oooO0Ooo.51` 与 `player_mini` 高级版判断，不动 `MediaPlayerTouchController`。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（609,564 字节，SHA-256 `03605C3A…FB750D88C`），`FoldWindowChecks`（含新增 `MiniPlayer` 边界单测）通过，`dexdump` 核对签名一致，6 个受保护文件未改动；已补充 `scripts/test_foldable.sh` D 组断言。
- R06 rc.11 C 组（更多菜单）：
  - 新增 `adaptive/PlayerMoreSheet.java`：深色磨砂圆角底部弹出卡片（横屏限宽 400dp 居中、展开竖屏限宽 440dp、短屏内部滚动、旋转/折叠动态更新几何尺寸，支持点外部、返回键与下滑关闭）；Android 12+ 通过隔离的 `BlurHelper` 调用 `Window.setBackgroundBlurRadius` 并监听 `WindowManager.addCrossWindowBlurEnabledListener`，在系统关闭模糊（省电、三星「减少透明度和模糊」）、API < 31 或设置关闭「播放器磨砂效果」时自动退回深色半透明。
  - 「更多」按钮（`MediaPlayerActivity.onMore` 与 `@id/g0` `0x7f0a00f8`）统一改为打开 `PlayerMoreSheet`（不再直接跳转详情，非微博视频不再隐藏 `@id/g0`）；打开时通过 `PlayerChrome.setHoldVisible(true)` 保持控制层不自动隐藏且视频继续播放，关闭后恢复 3 秒自动隐藏计时。
  - 菜单按方案 3.4 接入 App 已有能力：倍速分段（0.5x / 1x / 1.25x / 1.5x / 2x 对应 0.5/1.0/1.25/1.5/1.9f，经 `o0o0OoO.O00000Oo`、`oOooO.O000000o(F)` 与 `ShareMediaPlayerView.O000Oo0`，换视频自动回 1x）、画质（仅 `O00oOooo()` 多码率时显示，调 `ShareMediaPlayerView.O00000o`）、静音（内核支持，调 `toggleMute` + `PlayerChrome.refreshMute`）、保存视频（`ShareMediaPlayerView.O000O0oO`）、复制视频链接（`hz.O00000o0`）、悬浮窗（原 `@id/ff` 逻辑，不动高级版开关判断）、锁定屏幕（`ShareMediaPlayerView.O000O0oo` 锁触摸与当前方向，经原 `rc.xml` 解锁按钮解锁，并修复 `_n.smali` 在 `playerChrome != null` 时同步显隐控制层且不回漏旧 `@id/w8` 按钮）、查看微博详情（`StatusDetailActivity.O000000o` + `finish()`）。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（595,164 字节，SHA-256 `27FE538B…D8D2C97`），`FoldWindowChecks`（含新增 `PlayerMoreSheet` 用例）通过，`dexdump` 核对签名一致，6 个受保护文件未改动，`PlayerChrome.java` 与 `public.xml` 零改动；已补充 `scripts/test_foldable.sh` C 组断言。
- R06 rc.11 B 组（磨砂）：
  - 新增 `adaptive/VideoGlass.java`：全屏播放页界面显示期间以 `CAPTURE_FPS = 15` 从 `TextureView` 复用单张约 1/8 缩略 `Bitmap` 截帧（零每帧分配），API 31+ 通过隔离的 `RenderNode + RenderEffect` 模糊一次后按窗口坐标对齐绘制到所有磨砂按钮与胶囊下层（API < 31 回退复用缓冲纯 Java 盒式模糊），叠加深色半透明与 1px 浅色描边；仅在界面显示时截帧、隐藏立即停止并向 `ShareFold` 输出单行 `glass stop frames=<N> ms=<T>`、暂停时只截一次、进后台与销毁时停止并释放；退回 `SurfaceView` 时走 `PixelCopy`（API 24+），失败或不支持时退回 A 组深色半透明。
  - 渲染模式单点开关：`VideoGlass.PLAYER_RENDER_MODE = RENDER_MODE_TEXTURE (2)` 显式接入 `MediaPlayerActivity` 与 `MediaPlayerService` 的 `LoOooo0O;->O0000oO`（在 `setPlayer` 前写入、不断流且不影响列表小播放器；回退只需改一处常量为 `RENDER_MODE_SURFACE`）。
  - `PlayerChrome.applySurface(View)` 单点委托给 `VideoGlass.applySurface(View)`，不改布局与控件；「折叠屏与大屏」设置页（`res/xml/fold_settings.xml` + `SplitPreference`）新增「播放器磨砂效果」（`adaptive_window` 键 `player_glass_effect`，默认开），关闭后返回播放页立即切回固定深色半透明。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（575,796 字节，SHA-256 `DE983823…97E71DE1`），`FoldWindowChecks`（含新增 `VideoGlass` 用例）通过，`dexdump` 核对签名一致，6 个受保护文件未改动；已补充 `scripts/test_foldable.sh` B 组断言。
- R06 rc.11 A 组（控制界面重做 + 默认隐藏）：
  - 新增 `adaptive/PlayerChrome.java` 接管全屏播放页控制层，集中 `applySurface(View)` 占位暗灰半透明样式与 1px 浅边（留给 B 组统一替换真磨砂），并预留 `setHoldVisible` / `setMoreClickListener` 给 C 组。
  - 按窗口实测宽高自适应切换横屏（左上圆形返回、右上单枚胶囊 `[倍速 静音 悬浮窗 更多]`、左下头像作者与单行正文、右下 `[点赞] [详情]` 双胶囊、底部播放键+进度条+`已播 / 总长`）与竖屏（左上返回、右上更多、底部头像作者+2 行正文+双胶囊+通栏进度条+底行操作），并实现竖屏点击正文展开半透明暗幕全文（支持原版 `@`/`#话题#`/链接跳转与返回键/空白收起）。
  - 打开视频默认全部隐藏（`@id/zy` 默认 `gone`、移除 2000ms `O000Oo00` 延迟与 `dispatchKeyEvent` 强弹、`oOooo00O.externalChrome` 隔离旧底栏），仅单击视频（经原 `MediaPlayerTouchController` → `ShareMediaPlayerView.O0000oo()`）150ms 淡入淡出切换；播放态 3 秒自动隐藏，暂停/拖动/展开全文/弹窗失焦不自动隐藏；播放结束停在最后一帧不自动弹 `r1.xml`，单击后点播放键可从头重播。
  - 接入原版点赞链路（`Loo00O.O0000oOO` + `LPd.O000000o` + `Loo00ooO` EventBus 同步与失败回滚）；去掉全屏旋转按钮 `@id/a3g` 与 `onCreate` 强制横屏，并在 `Orientation.install` 跳过 `MediaPlayerActivity` 使其跟随手机方向；隐藏主画面锁屏按钮 `@id/w8` 与下载按钮 `@id/g2`（保留底层方法待 C 组接入更多菜单）；侧滑退出时跟随滑动位移平滑淡出。
  - 离线验证：重建 `decoded/share_full/classes4.dex`（564,112 字节，SHA-256 `B4C4F517…BE3477`），`FoldWindowChecks`（含新增 `PlayerChrome` 格式化用例）通过，`dexdump` 核对签名一致，6 个受保护文件与基线逐字节一致；已补充 `scripts/test_foldable.sh` 静态断言。

## 3.9.6-foldable.1-rc.10（2026-11-24）

- 对应反馈：R06 A 组（第 24–27、30 项，本地 `review/R06/R06_fold-fixes.md`，不进仓库）；第 28、31 项视频播放器留待 rc.11，`PerfLog` 临时耗时日志保留至 rc.10 验收后在 rc.11 删除。
- R06 A1（第 24 项）：`TopBar` 读取抽屉头像时先解包 `LayerDrawable` / `TransitionDrawable` 末层（含防自引用保护），并识别 `if`/`ig`/`ih` 全部三种占位图与 `ColorDrawable`；修复冷启动交叉淡入停在第 0 帧导致侧栏头像发白，登出后正确回退占位图标不残留旧头像。
- R06 A2（第 25 项）：首页信息流 `Te` 新增 `pendingAutoRefresh` 标志；开启「打开应用后自动刷新」且冷启动时（仅冷启动分支，手动切分组不变），对支持缓存的分组先展示本地缓存，命中后通过 `PullToRefreshLayout.post`（`Te$AutoRefresh`）推迟一帧触发顶部下拉刷新并记录 `feed_req_start`；缓存未命中时清标志走原全屏加载，不重复请求。
- R06 A3（第 26 项）：评论单图 `hh$O00000o` 在传宽给受保护的 `Lf.O000000o` 前调用 `FeedMedia.clampCommentImageWidth` 夹紧到评论列表可用宽度；`StatusSingleImageView.onMeasure` 非 feed 测量模式追加 `FeedMedia.constrainSingle` / `fitWithin` 等比缩小兜底，适配 42:58 / 50:50 / 58:42 切换及折叠旋转而不修改 `Lf.1` 或全局 `Sy`。
- R06 A4（第 27、30 项）：`DetailLayout` 左栏 `reader (ScrollView)` 开启 `setClipToPadding(false)` 与 `setFillViewport(true)`，并将左右留白从 `reader` 移至 `article`（`reader` 仅保留底部 80dp）；消除「说点什么吧」胶囊下方白/暗条及左栏左右留白/短内容底部触控死区，视觉排版与 rc.9 一致。
- 离线验证：重建 `decoded/share_full/classes4.dex`（SHA-256 `004E62C3…C7050B7`），`FoldWindowChecks`（含新增 `FeedMedia.fitWithin` 用例）通过，`dexdump` 核对新增方法签名一致，6 个受保护文件与基线逐字节一致；已补充 `scripts/test_foldable.sh` 断言。
- 验证（Claude）：A 组由 Gemini（Antigravity CLI）实现，Claude 一次审核通过、无返工；dex 重建与执行方产物逐字节一致，受保护文件（`Hl`、`Hl$O000000o`、`iz`、`WSUtils`、`Lf`、`zA`）与基线逐字节相同；7 个静态测试、FoldWindowChecks、`check_refs`（missing=0）全部通过；未签名构建和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。包内版本 3.9.6（925）、`assets/foldable_version.txt` 为 `3.9.6-foldable.1-rc.10`；native 库 18 个与 rc.9 相同。APK 32,148,580 字节；SHA-256 `2991aade…f39f6eb2f`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.9 相同，可覆盖安装）。验收清单见本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.10.验收清单.md`（不进仓库）。

## 3.9.6-foldable.1-rc.9（2026-11-24）

- R05 A 组，第 12 项。首页每 120 个滑动帧记录一次明显掉帧数，连续三个窗口各超过 12 帧才关闭模糊。顶栏、底部胶囊和分组卡片采样成功时的叠层统一为 135/255。
- 第 14 项。详情输入胶囊按所在栏采样，快捷评论面板裁取详情窗口快照并在原圆角内模糊。两处跟随「玻璃效果」设置。
- R05 B 组，第 13 项。网格分组菜单的两个上角贴齐顶栏，左右及底边保留描边，下角为 16dp 圆角。开关菜单时，玻璃、标签和阴影在 250ms 内一起滑动，顶栏上方裁去阴影。
- R05 C1，第 16 项。详情、设置、消息、搜索、全屏发布和折叠后的个人及话题页顶栏跟随正文底色。状态栏图标随亮度切换，设置占位页使用同一条底线。
- R05 C2，第 17 项。搜索框和热门标题行随正文底色略微加深或提亮，热搜词和历史记录使用正文前景色。
- R05 D 组，第 15 项。删除详情分栏拖动条，两栏交界改为 1px 细线（复用信息流分割线色，收起与单页不画），未知比例值回落 `equal`。详情顶栏分栏按钮改用二级页顶栏前景色；全应用「刷新试试」按钮改用评论标签条底色与选中文字色并保留按压 ripple。已补齐 `DetailLayout.refreshBarPalette` 在重绘细线前同步 `MediaFrame.palette`。
- R05 F 组，第 19 项。新增临时冷启动耗时日志 `PerfLog`（`ShareFold: perf <事件> +<毫秒>`，仅记录脱敏 URL 摘要，**R06 删除**）；首页 `StatusActivity.onCreate` 进入 `Gz.O0000oOo()` 补拉分支时，若本地缓存存在头像 URL 则先只读展示缓存头像，同时保留原网络拉取。首页信息流冷启动与图片缓存键完成静态调查并记录在交付报告（F3 未改代码）。
- R05 E 组，第 18、20、21 项。设置首页保留 `g.xml` 定义，在创建 Preference 后将「Share高级版」和「分享」设为不可见（不影响防篡改检查）；跳过启动自动检查更新 `xl` 流程、去掉升级说明弹窗和首次 120 秒用户手册延迟弹窗（保留 `showUserGuide1.0` 与 `versionCode` 写入），并移除首页抽屉底部「开通高级版」推广条且清零抽屉底部内边距；内屏 Rail 头像移至左栏底部安全区上方 16dp，矮窗口按「按钮下 8dp → 回到顶部」两级回退，外屏不变。
- R05 G 组，第 22、23 项。关于页精简为仅显示「检查更新」（浏览器打开本项目 GitHub Releases 页）和「版本号」（从打包写入的 `assets/foldable_version.txt` 读取完整构建版本如 `3.9.6-foldable.1-rc.9`，缺失时回退 `versionName`），「自动下载更新」保持隐藏；移除视频播放器投屏入口并整体删除乐播投屏 SDK（`com/hpplay/`、24 个投屏专用类、`:lelinkps` 组件、`CHANGE_WIFI_MULTICAST_STATE` 权限、`libed25519.so` 及 3 个专属资源）；去掉浏览历史前 3 次自动弹窗及帮助说明里的免费次数文字（保留次数统计与高级版门槛）；删除「更多」页「和阿鸡一起发财」及红包口令处理类；隐藏「微博样式」页的「微博使用卡片风格」与「使用卡片风格的分割线」（保留 XML 与读取逻辑，用户当前设置照常生效）。
- 验证（Claude）：A–C 组由 Codex、D–G 组由 Gemini（Antigravity CLI）实现，Claude 逐组审核通过；每组 dex 重建与执行方产物逐字节一致，E 组受保护文件（`Hl`、`iz`、`WSUtils`、`Lf`、`zA`）与基线逐字节相同；7 个静态测试和 FoldWindowChecks 全部通过；每组和最终签名包都在 Android 37 模拟器上通过 ART 类校验（0 错误）。包内版本 3.9.6（925）、`assets/foldable_version.txt` 为 `3.9.6-foldable.1-rc.9`；native 库 18 个与原版一致（`libed25519.so` 随投屏 SDK 删除）。APK 32,144,484 字节，比 rc.8 小 475,334 字节；SHA-256 `f67d1bd3…65bc89a6`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.8 相同，可覆盖安装）。验收清单见本地 `review/R05/reports/Share-3.9.6-foldable.1-rc.9.验收清单.md`（不进仓库）。
- 待真机验收：磨砂与发评论面板、菜单开关、三种主题下的顶栏、搜索转场、详情细线与配色、设置防篡改回归、冷启动无弹窗、Rail 底部头像、关于页与去投屏、浏览历史和「更多」、开合屏及冷启动日志。
- 已知问题：rc.9 带有临时冷启动计时日志（logcat 标签 `ShareFold`，不含账号、完整网址或参数值），R06 删除；「Share高级版」「分享」和两项卡片设置是隐藏而不是删除。

## 3.9.6-foldable.1-rc.8（2026-11-23）

rc.7 的返修包，其余内容和 rc.7 相同。

- R04 F1（rc.7 初测 E2 回退）：抽屉背景改为向 DrawerLayout 报告「半透明」，DrawerLayout 不再把抽屉矩形从正文和遮罩里裁掉，右侧圆角外重新显示遮罩色。圆角仍只由一次轮廓裁剪完成。
- R04 F2（反馈 10）：转发块改为 X 式引用框：底色和卡片相同，1dp 细描边（浅色 12% 黑、深色 16% 白），圆角 12dp（图片仍是 8dp），按压色保留。信息流块内文字和媒体仍对齐正文边线；详情页外框左右各收进原内缩的一半，块内文字位置不变，描边不贴屏幕边和分隔条。
- 验证（Claude）：本次由 Claude 直接修改（用户要求，Codex 额度用完）；dex 重建逐字节一致，没有改 smali；全部静态测试和 FoldWindowChecks 通过；Android 37 模拟器 ART 类校验 0 错误；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `7c60d3b9…fc36347`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.7 相同，可覆盖安装）。未做真机初测，由用户直接验收。验收清单见本地 `review/R04/reports/Share-3.9.6-foldable.1-rc.8.验收清单.md`（不进仓库）。
- 已知问题：同 rc.7；转发块描边框比正文边线左右各宽约 10dp（为保持块内文字和正文对齐），和 X 的「框对齐正文、内容缩进」不同。

## 3.9.6-foldable.1-rc.7（2026-11-23）

- R04 A1（反馈 6、8）：信息流行复用或折叠切换后重新测量时，会校正九宫格、单图、视频、链接卡片和超话标签被原版绑定代码改写的左右边距。
- R04 A2（反馈 2）：信息流转发块按实际内边距向两侧扩展，引用文字、计数和媒体对齐正文。信息流和详情页共用随主题明暗变化的圆角引用背景。
- R04 B1（反馈 3、初测 1）：分组卡片在首次绘制前安装玻璃背景，透明外壳关闭默认焦点高亮。
- R04 B2（反馈 4）：默认分组和我的分组每次打开时按实际网格宽度排为 3–6 列，400dp 卡片通常为四列，保留原胶囊字号和单行省略。
- R04 C2（反馈 5、初测 2）：评论栏展开时，「说点什么吧」进入原评论输入流程；收起时展开并选中评论。比例或窗口变化后，胶囊在测量之外更新宽度和左右边距。
- R04 C1（反馈 1、初测 3）：分栏和单页吸顶标签按实际个数等分，首图标对齐评论头像，文字下划线跟随实际文字；窄格先缩小计数，再省去计数。
- R04 D1（反馈 7、观察 6）：看图缩略条优先显示九宫格缓存，缺图时按信息流图片设置原位补图。当前张加白框，首次打开直接定位，翻页时按需平滑滚动。两端各留 16dp，底部计数增加黑色阴影。
- R04 E3（反馈 9）：手动跨深浅模式时关闭已开启的「夜间模式跟随系统」，并给出一次短提示。同色系换色及自动切换保留原设置。
- R04 E1、E2（初测 4、观察 5）：设置占位页使用子页顶栏的实际颜色和高度，提示居中于下方。抽屉封面与背景合成后统一裁剪右侧两个圆角。
- 验证（Claude）：A–E 逐组审核一次通过；每组 dex 重建逐字节一致，新增 smali 引用逐条核对无缺失，每组和最终签名包都在 Android 37 模拟器上做 ART 类校验（0 错误）；长图规则（`MediaSizes`、SSIV smali）未改动；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `41b9cfd0…91897fc`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.6 相同，可覆盖安装）。验收清单见本地 `review/R04/reports/Share-3.9.6-foldable.1-rc.7.验收清单.md`（不进仓库）。
- 已知问题：「更改布局」切换出的列表式分组菜单仍是原版样式；比例或窗口变化后评论胶囊晚一帧更新宽度；B1 首次灰色矩形的归因（默认焦点高亮）和 E2 亮边的归因（浅色底混入）是推断，待真机确认。全部改动待 F1–F6、P1/P2 真机验收。签名和审核记录见 rc.7 报告（本地 `review/R04/reports/Share-3.9.6-foldable.1-rc.7.report.md`，不进仓库）。

## 3.9.6-foldable.1-rc.6（2026-11-23）

- 对应反馈：R03 的 #1–#10 和 rc.5 真机初测 1–6。#2 按用户决定保留原拖柄手感。
- R03 A2：Activity 的资源配置随窗口调整。AppCompat 差量不再固定窗口尺寸，手动语言包装器只向覆盖配置写入选定语言。
- R03 A1：设置和私信分栏按启动方 Activity 防连点。两次启动间隔达到 300ms 即可再次打开右栏，单页沿用原锁。
- R03 A3：首页使用独立的根背景，并在绘制前按实际根视图边界校正，处理退出设置后右半屏露黑。深浅主题与折叠往返待真机验收。
- R03 B 组：「开启快速拖动」默认关闭，保留已有选择。「显示设置」末尾新增「折叠屏与大屏」分类，分栏时在右栏打开；分栏比例、底栏样式、玻璃效果继续使用原版单选框。设置占位页跟随应用主题，设置顶栏随所在窗口重新取高。
- B 组验证：FoldWindowChecks、七个静态脚本及未签名打包通过。双栏交互、弹窗边界、主题切换和覆盖安装仍待设备验收。
- R03 C 组：详情菜单、Esc / C 和操作胶囊按视图类型找到当前详情布局。分栏与单页的转发、评论、赞标签从评论正文左边线排起，图标跟随文字颜色，标签和下划线随计数宽度调整。
- R03 D3、D2、D4：抽屉右侧两角改用随主题更新的 16dp 圆角背景。信息流绑定时按当前设置恢复原版卡片分割线或主题细线。首页标题靠左，网格分组菜单按当前内容栏定位，使用圆角玻璃、胶囊阴影和不透明回退，窗口变形时关闭。
- R03 D1：微博头像独占 52dp 列。首页和独立列表保留原有边距，卡片保留左右各 12dp 内缩，正文与媒体右侧再留 16dp。转发块保留内部留白，三个底部操作等宽。「更多」竖点右沿对齐正文右沿，Rail 分组标题对齐正文左沿。宽窗边距充足时，头像列向 640dp 列外延伸。重复绑定仅在分割线设置或主题变化后重设线条样式。
- R03 E 组：九宫格打开图库时取淡入动画的最终图片层生成缩略图。未加载的格子显示序号，下次刷新时按原图键补图。图片信息显示本组图片所属微博的正文，转发配图显示原微博正文；没有正文时仅显示张数和原图片操作。
- 验证：已重建 adaptive dex，FoldWindowChecks 和全部七个静态回归脚本通过。未签名 APK 强制打包通过，包内 dex 与重建产物一致，包内版本 3.9.6（925）。
- 验证（Claude）：A–E 逐组审核通过（B 组设置弹窗限宽返修一次；D1 返修一次，恢复被清零的卡片内缩与正文左右留白）；每组 dex 重建逐字节一致，新增 smali 引用逐条核对无缺失，每组和最终签名包都在 Android 37 模拟器上做 ART 类校验（0 错误）；长图规则（`MediaSizes`、SSIV smali）未改动；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `17a8671e…2cc9a97e`，证书 SHA-256 `4abaeb3c…5bbe75`（与 rc.1–rc.5 相同，可覆盖安装）。本轮未连接 Fold 8，没有 Claude 真机初测；验收清单见 rc.6 验收清单（本地 `review/R03/reports/Share-3.9.6-foldable.1-rc.6.验收清单.md`，不进仓库）。
- 已知问题：「更改布局」切换出的列表式分组菜单仍是原版样式；窄窗口正文比 rc.5 窄 52dp（头像独占一列）；只有信息流单图、九宫格入口进入图库时信息面板带正文；源图已回收且没有缓存时缩略格保留序号。全部改动待 F1–F6、P1/P2 真机验收，重点是折叠后的资源配置、首页半黑、信息流白边手势与各类卡片对齐、图库逐格补图。签名和审核记录见 rc.6 报告（本地 `review/R03/reports/Share-3.9.6-foldable.1-rc.6.report.md`，不进仓库）。
- 仓库（不影响 APK）：目录调整（2026-11-23）：每轮修正的过程材料改为按轮次放在本地 `review/R{NN}/`（真机反馈、本轮总结、Codex 修改指示、交付报告和验收清单、Codex 日志、审核构建输出、真机 logcat 与截图），Claude 的审核脚本放在 `review/tools/`。`review/` 整个目录加入 `.gitignore`，不进 GitHub。原 `docs/feedback/`、`docs/images/bugs/`、`output/instructions/`、`output/logs/` 以及 `output/release/` 里的报告已移入；`output/release/` 只放 APK。AGENTS.md、VERSIONING、CODEX_WORKFLOW、README、CONTEXT 里的路径同步更新，指向 `review/` 的链接改为文字说明。
- 仓库（不影响 APK）：`signing/`（keystore 与签名说明）加入 `.gitignore` 并移出暂存，只保存在本机；下一次提交会把旧的 `artifacts/` 签名文件从仓库当前版本中删除（Git 历史里仍有，见 R03 总结）。

## 3.9.6-foldable.1-rc.5（2026-11-22）

- 对应反馈：R02，见 修改指示（本地 `review/R02/R02_fold-polish.md`，不进仓库）。
- 修复：按当前窗口切换导航、重排详情和编辑框。宽窗标签最小宽度恢复为 72dp，详情操作栏随正文居中；设置分栏子页关闭时保留左栏。快速评论使用半透明窗口和 20% 遮罩。信息流分割线、媒体圆角与细框跟随主题。普通图库图片可缩回整图。
- 变更：屏幕方向增加「跟随系统」。首页上下玻璃栏、Rail 头像与抽屉随窗口更新。详情比例在顶栏循环切换，收起和展开共用一个按钮；三个设置弹窗复用原版主题，宽窗设置和私信固定均分。图库右下角「图片信息」「缩略图」玻璃按钮为 **试行（#18）**，多图缩略条在按钮上方。
- 设置兼容：普通分割线使用 1px 主题色，开启「使用卡片风格的分割线」时恢复原版图案和高度。「点击图片返回」默认开启，普通图单击返回，长图窄窗返回、宽窗切换控件；关闭时两种图片均可单击切换控件。
- 验证：FoldWindowChecks、全部七项静态回归和未签名打包。待测设备为 Galaxy Z Fold 8（Android 17，F1–F6）和 OnePlus 12（Android 16，P1/P2）。
- 验证（Claude）：A–D 四组逐组审核通过（D 组返修一次，恢复两项被绕过的原版设置）；每组 dex 重建逐字节一致，新增 smali 引用逐条核对无缺失；签名包内全部 dex 与 Android 37 模拟器 ART 类校验（0 错误）的构建逐个相同；长图规则（`MediaSizes`、SSIV smali）未改动；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `d39de0ca…ea20a988d`，证书 SHA-256 `4abaeb3c…5bbe75`。Fold 8 内屏横屏初测：设置左栏只能打开一次（#14，原版防连点锁在分栏下不复位）、详情顶栏比例 / 收起图标没有出现（`a_r` id 重名）、卡片模式下分割线仍看不见（#16）、设置占位页纯黑、缩略图条只有占位色、信息面板没有正文，详见报告「Claude 真机初测」；验收清单见 rc.5 验收清单（本地 `review/R02/reports/Share-3.9.6-foldable.1-rc.5.验收清单.md`，不进仓库）。
- 已知问题：厂商窗口日志、图库手势、边框像素与滑动帧率待实测；热门页重复标签的原版表现待对照。签名和设备记录见 rc.5 报告（本地 `review/R02/reports/Share-3.9.6-foldable.1-rc.5.report.md`，不进仓库）。

## 3.9.6-foldable.1-rc.4（2026-11-22）

- R01 C 组。各尺寸窗口均按信息流容器宽度排图，普通手机也使用新尺寸表。单张竖图完整显示，长图从顶部预览，多图按张数分两列或三列。
- 图库区分整图最小缩放与长图默认铺宽。开合后重新计算缩放，保留当前页及原图阅读中心。内屏单击切换控件，外屏与手机单击关闭。
- 视频卡片按窗口高度约束竖片，播放页居中完整显示并为控件避让系统栏。私信图片气泡随会话容器改宽。
- D1 为六个登录及账号页面适配宽窗口。表单最大 480dp，网页授权页最大 600dp，原生表单居中，键盘弹出后可滚动。
- FoldWindowChecks 和七项静态回归通过。签名与真机验收待完成，Fold 8 需在内屏横屏、内屏竖屏和外屏各完成一次登录。rc.4 交付报告（本地 `review/R01/reports/Share-3.9.6-foldable.1-rc.4.report.md`，不进仓库）
- 验证（Claude）：dex 重建逐字节一致；Android 37 模拟器 ART 类校验 0 错误；新增 smali 引用逐条核对无缺失；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `04566403…e15d7eab`，证书 SHA-256 `4abaeb3c…5bbe75`。尚未真机验证。
- 已知问题：sina 卡片页的图片不再按焦点裁剪，长图解码尺寸变大；图库单击关闭比原来晚约 0.3 秒；登录表单在开合时会被重新挂载，输入焦点待真机确认。

## 3.9.6-foldable.1-rc.3（2026-11-21）

- R01 A+B。Fold 外屏默认使用玻璃胶囊，普通手机默认使用 X 通栏。设置首页可切换底栏样式和玻璃效果。
- 首页顶栏复用抽屉头像和分组菜单。内屏 Rail 使用微博、消息、热门、搜索四个图标，发布入口位于内容区右下角。
- 验证范围为静态回归、窗口边界和未签名打包。Fold 8、OnePlus 12 的交互与滑动帧率待真机验收。
- 审核修复：首页消息提醒挂钩读取了类型不一致的寄存器，会被 ART 校验器拒绝，导致首页无法打开。已改为直接比较资源 ID，并在 Android 37 模拟器上用 `cmd package compile -m verify -f` 确认校验错误为 0（rc.1、rc.2 同样为 0）。
- 验证：dex 重建逐字节一致；7 项静态检查和 FoldWindowChecks 通过；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `f34fa3ec…fd32b6d2`，证书 SHA-256 `4abaeb3c…5bbe75`。尚未真机验证。
- 已知问题：原 App 控制顶栏是否随滚动隐藏的设置不再生效（现在固定为滚动隐藏）；dex 因 Kotlin 协程增大一倍，冷启动影响待测。

## 3.9.6-foldable.1-rc.2（2026-11-21）

- 本版只含 R01 A 组。首页按最小宽度切换导航，开合和旋转时重新测量页面，图库保留缩放中心。
- 首页使用全宽信息流。宽窗口中的正文与评论可调整比例、收起和再次展开。设置首页新增「折叠屏与大屏 → 分栏比例」。
- 设置及子页改为全窗口显示，保留私信分屏。连续开合、设置返回和手机端回归待真机验证。
- 构建：`scripts/build_signed.sh` 兼容 Windows 的 Git Bash（自动使用 `apksigner.bat`），签名密码改为通过 `env:` 传给 apksigner，不再出现在命令行上。
- 验证：静态检查 7 项和 FoldWindowChecks 通过；包内版本 3.9.6（925）、native 库与原版一致；APK SHA-256 `b8ccfc91…7dce00a512`，证书 SHA-256 `4abaeb3c…5bbe75`。尚未真机验证。
- 已知问题：Fold 8 外屏打开详情页时固定使用 b7 样式，可能和原 App 的"详情页样式"设置不一致；B–D 组（导航外观、图片视频、登录页）留到 rc.3。

## 2026-11-21 仓库整理（不影响 APK）

- 目录调整：设计文档、版本规则、真机反馈和图片移到 `docs/`；APK 与验收清单移到 `output/release/`；给 Codex 的修改指示放在 `output/instructions/`；keystore 与签名说明移到 `signing/`；README 截图移到 `docs/images/readme/`。
- 新增 `AGENTS.md`（编码代理入口说明）、`docs/VERSIONING.md`（版本号与产物命名规则）、`review/R01/R01_fold-debug.md`（R01 真机反馈的修改指示）。
- `scripts/build_signed.sh` 改为从 `signing/` 读取 keystore，按 `SHARE_BUILD_VERSION` 输出 `output/release/Share-<版本>.apk`，同名文件存在时拒绝覆盖。
- 首个折叠屏测试包 `artifacts/Share_foldable.apk` 按新规则更名为 `output/release/Share-3.9.6-foldable.1-rc.1.apk`，内容未变。

## 2026-08-09

- 热搜结果页“和当前人数一起讨论”底栏复用正文评论页的悬浮胶囊：48dp 高、24dp 圆角、88% 主题表面、左右 16dp 边距，并保留原讨论 / 分享 / 快捷操作。
- 热搜结果页内容改为 edge-to-edge，仅保留顶部系统 inset；胶囊使用 24dp 手势区兜底加 8dp 间距，避免覆盖系统手势横线，底部列表占位同步为 56dp。
- 新增 `scripts/test_search_result_action_bar.sh`，覆盖布局组件、边距、高度、滚动行为、列表占位和 SearchActivity inset 生命周期。
- 验证：全部 `scripts/test_*.sh` 静态回归通过；临时签名 APK 已安装到 Xiaomi `24129PN74C` Android 16 实测样式和反向滚动恢复。正式 Build Tools 对齐 / v2-v3 签名产物待后续重建。

## 2026-08-09

- 将正文页悬浮评论 / 点赞 / 转发栏从 56dp 调整为原操作栏的 48dp 内容高度，圆角同步调整为 24dp。
- 恢复评论操作栏的透底效果：浅色与深色胶囊背景均使用 88% 不透明度，不再显示为实心色块。
- 修复 Android 16 评论页底部手势“小白条”区域不透明：正文窗口严格复用主页的透明导航初始化，不再额外调用 `setDecorFitsSystemWindows`、重复设置导航栏颜色或关闭系统对比度遮罩，避免 HyperOS 对两页应用不同的导航区域底色。
- 评论列表底部 padding 不再消耗 78px 导航 inset，使评论内容实际绘制到保留的系统手势横线后方；navigation inset 仍用于悬浮栏安全定位。
- 评论详情继续保留标题栏所需的 `activity_base` 容器，但关闭其外层 `CoordinatorLayout` 与 `layout_root` 的 `fitsSystemWindows`，恢复原顶部 inset 并只舍弃底部 inset，让 RecyclerView 的测量高度与主页一样延伸到屏幕底部。
- 修正上述 smali 分支的布尔寄存器初始化，避免根视图查找分支触发 Android Verifier 启动拒绝。
- 在关闭 fits 前读取标题栏容器的实际 `top`，再把该动态顶部 inset 应用到 `layout_root`，避免标题栏移入状态栏下方且不写死设备尺寸。
- 补齐根视图缺失分支下的 padding 寄存器默认值，确保 Android Verifier 在所有布局分支都能通过。
- 评论详情 Activity 复用主页的 Window 初始化顺序：在 `super.onCreate()` 前清空 Window 背景，并在创建及配置变化后重应用透明导航策略，避免主题窗口底板重新覆盖沉浸区域。
- 显隐位移和评论列表底部动态占位同步使用 48dp，避免视觉高度与交互计算不一致。
- 验证：`scripts/test_status_action_bar.sh` 已覆盖“只复用主页助手且不包含额外 Window API”的回归约束；其余构建、签名及 Xiaomi `24129PN74C` Android 16 / 520dpi 实机对比将在本次重建后复验。

## 2026-08-08

- 将微博正文两种布局的评论 / 点赞 / 转发操作栏改为全宽悬浮胶囊：左右 16dp、高 56dp、圆角 28dp，并按手势导航 inset + 8dp 放置；旧系统或零 inset 使用 24dp 兜底。
- 正文悬浮栏复用主底栏的有效正文背景色判断和显隐动画；向下浏览累计 24dp 后隐藏，反向手势立即恢复，键盘状态独立控制显示，动态占位确保最后一条评论不被遮挡。
- 新增 `scripts/test_status_action_bar.sh`，约束两种正文布局、原操作控件 ID、主题来源、滚动桥和 IME 控制器接入。
- 验证：全部静态回归脚本；apktool 重建；zipalign；apksigner v1/v2/v3；Xiaomi `24129PN74C` Android 16 / API 36 实测悬浮外观、滚动隐藏、反向恢复、评论编辑器透明转换及返回状态。

## 2026-08-04

- 修复 Android 16 评论编辑器上方黑屏：不再反射调用系统已移除的 `Activity.getActivityOptions()`，改为向仍可用的 `convertToTranslucent()` 传入空 `ActivityOptions`，恢复下层微博详情窗口的可见性。
- 验证：Xiaomi `24129PN74C` Android 16 / API 36 实测评论页 `StatusPublishActivity` 不再遮挡父窗口，编辑器上方正常显示微博正文与评论列表；APK 已重新构建、对齐并通过 v1/v2/v3 签名校验。
- 修复 Android 12+ 冷启动动画和遮罩：启动入口改用独立 `share_launch` 主题；浅色模式使用纯白背景和深色系统栏图标，深色模式使用纯黑背景和浅色系统栏图标；两种模式均保留 Share 前景图标和透明图标底板，避免系统再次套用圆形自适应图标背景，也不再把启动遮罩带入正文首帧。
- 新增 `scripts/test_cold_start_theme.sh`，约束启动入口与正文主题分离、Android 12+ Splash 背景和图标资源，以及正文 `StatusActivity` 继续使用 `k6`。
- 验证：`scripts/test_cold_start_theme.sh`；全部现有回归脚本；apktool 重建；zipalign；apksigner v1/v2/v3 校验通过；Xiaomi `24129PN74C` Android 16 逐帧确认浅色模式白底深色系统栏图标、深色模式黑底浅色系统栏图标，下一帧均直接进入对应正文，无圆形底板和遮罩残留。
- 修复悬浮底栏与正文主题不同步：底栏根据主题管理器实际应用到正文的 `theme_background_color` 判断明暗，不再独立读取系统夜间模式、滞后的 View 配置、固定主题 ID 或透明主题标志。
- 更新 `scripts/test_theme_detection.sh` 回归检查，约束正文背景色状态源和 RGB 明度判断，并禁止重新引入相互独立的系统主题信号。
- 验证：`scripts/test_theme_detection.sh`；apktool 重建；zipalign；apksigner v1/v2/v3 校验通过，证书 SHA-256 与原 keystore 一致；Xiaomi `24129PN74C` 已完成浅色冷启动、运行中浅色 -> 深色 -> 浅色切换、深色冷启动，正文与底栏始终同步。
- 修复微博热搜页底部手势区域的独立色带：移除页面根布局和 CoordinatorLayout 对底部系统 inset 的占用，仅保留左、上、右 inset 作为页面 padding，使正文背景延伸到手势条后方；同时在 API 29+ 关闭系统导航栏对比度遮罩。
- 新增 `scripts/test_hot_search_navigation.sh`，检查根布局关闭 `fitsSystemWindows`、自定义 inset 监听器只保留顶部/侧边 padding、首次进入及在线配置变化均重新应用透明导航策略。
- 验证：`scripts/test_hot_search_navigation.sh`；apktool 重建；zipalign；apksigner v1/v2/v3 校验通过；Xiaomi `24129PN74C` 已验证微博热搜页浅色进入、运行中切换 `uiMode` 及深色冷启动，正文背景均连续延伸到手势区域。
- 精简主界面“热门 > 发现”首屏：仅对容器 `231619` 的首屏/刷新数据移除“热门人物 / 热点直播”入口和紧随其后的大图推荐卡，不影响微博热搜、其他 CardList 页面或后续分页。
- 新增 `scripts/test_hot_page_cleanup.sh`，约束容器范围、首屏调用时机和恰好两个条目的移除行为。
- 验证：`scripts/test_hot_page_cleanup.sh`；apktool 重建；zipalign；apksigner v1/v2/v3 校验通过；Xiaomi `24129PN74C` 冷启动后视图层级仅保留“更多热搜”，不再包含红框内四段入口文案或大图卡片。
