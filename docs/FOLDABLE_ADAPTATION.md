# Share 折叠屏适配指导（Galaxy Z Fold8 优先）

| 项目 | 内容 |
| --- | --- |
| 文档状态 | v0.4 设计稿；本阶段只定方案，不改代码 |
| 日期 | 2026-11-21 |
| 适用基线 | Share 3.9.6（versionCode 925）+ `v3.9.6-floating-navigation.3` 补丁 |
| 主适配机型 | Samsung Galaxy Z Fold8（外屏 10:16 / 内屏 4:3 宽屏），One UI 9.0 |
| 常规手机基线 | OnePlus 12，ColorOS 16.0.10 |
| 顺带覆盖 | Fold8 Ultra、Fold7 等近方形内屏、Pixel Fold 类宽内屏、国产折叠屏、Flip、平板、分屏和小窗 |
| 前置阅读 | [README](../README.md)、[CONTEXT](../CONTEXT.md)、[CHANGELOG](../CHANGELOG.md)、[版本规则](VERSIONING.md) |
| 真机反馈覆盖 | 2026-11-21 的 R01 反馈改写了部分规则（外屏横持改用胶囊、Rail 只显示图标、首页不再分屏、比例改为"正文 : 评论"、新增两种底栏外观等），以 [R01 修改指示](../review/R01/R01_fold-debug.md) 第 2 节为准 |

**修订记录**

| 版本 | 内容 |
| --- | --- |
| v0.1 | 初稿：三种显示模式、图片查看器、架构、路线图、测试与风险 |
| v0.2 | 新增 §3.5 Apple iPhone Duo 规范；更正 §3.2 中关于折叠 iPhone 的错误说法 |
| v0.3 | ① 分栏比例改为"详情优先 / 列表优先"两种模式，由用户选择；② 内屏横屏和竖屏的导航都放在左侧（参照 X），原因是三星内屏底部要留给任务栏和手势；新增 §3.6 三星官方说法；③ Fold8 不支持 Flex 模式（悬停），姿态设计降为可选；④ 测试机改为 Fold8（One UI 9.0）和一加 12（ColorOS 16.0.10） |
| v0.4 | ① 分栏比例新增三星推荐的"均分 50:50"，并设为默认；② 逐条对照三星开发者文档（新增 §3.6.4），据此补充：大平板常驻抽屉与三栏布局、宽屏短任务改用小弹窗、宽屏边距 ≥24dp、屏幕边缘与挖孔避让、对话框位置、双向拖放、Tab 位置连续性、三星官方测试清单对照 |

---

## 0. 一页结论

**核心规则：按 App 实际拿到的窗口尺寸来决定布局，不按机型判断。** 宽度决定用几栏、用哪种导航，高度决定功能栏能占多少空间。

| 显示模式 | 窗口（估算） | 尺寸类 | 导航 | 内容结构 | 点开一条微博后 |
| --- | --- | --- | --- | --- | --- |
| **外屏** | ≈475×751dp | 宽 Compact / 高 Medium | 保留底部悬浮胶囊 | 单栏，满宽 | 正文页整页打开，正文和评论在同一列滚动 |
| **内屏横屏**（展开后的默认方向） | ≈933×704dp | 宽 Expanded / 高 Medium | **左侧导航栏 Rail**（参照 X），底部不放导航 | 列表和详情左右两栏，**比例由用户选择**：均分 50:50（三星推荐，默认）/ 详情优先（左窄右宽）/ 列表优先（左宽右窄） | 左栏列表保持不动并高亮当前这条，右栏显示正文和评论；点"展开"进入专注态，**左边正文、右边评论**，沿用同一比例选项 |
| **内屏竖屏**（旋转后） | ≈704×933dp | 宽 Medium / 高 Expanded（临界） | **左侧导航栏 Rail**，与内屏横屏保持一致 | 单栏，内容区约 624dp | 正文页整页打开，单列限宽 640dp |
| **图片查看器** | 任意 | 任意 | 无 | 始终占满整个窗口，跨过分栏 | 横屏可开右侧信息栏（左图右文）；竖屏用底部信息抽屉 |

**影响全局的三个事实：**

1. **内屏底部边缘留给系统。** 在 One UI 内屏上，从底部上滑既是"回到桌面"手势，也是呼出平板式任务栏的手势（实机已确认，见 §3.6）。所以内屏的全局导航放在左侧，不放底部。
2. **Fold8 不支持 Flex 模式（悬停）。** 半折叠的姿态布局对主力机型没有用处，降为可选，只给 Fold8 Ultra、Flip8 等支持悬停的机型保留（§6.5）。
3. **分栏比例做成用户可选的三种模式**：默认用三星推荐的均分 50:50，另外可选详情优先（左窄右宽）和列表优先（左宽右窄）。选项对所有左右两栏的界面（列表/详情、正文/评论、私信、设置）统一生效（§6.2.2）。

**分四个阶段实施：** P0 实测与基础设施 → P1 单窗格自适应（三种模式的界面都可用，包括 Rail）→ P2 列表-详情分栏（Jetpack WindowManager 的 Activity Embedding）和比例选项 → P3 增强（姿态只在支持悬停的机型上做）。P1 单独上线也成立：如果 Activity Embedding 不可用，内屏横屏下点开正文就整页打开，并自动变成"左正文、右评论"两栏。

---

## 1. 背景、目标与边界

### 1.1 现状

- 本仓库是 **APK 级修补工程**：用 apktool 解包、修改 smali 和资源、重新签名。不引入 Compose，不改登录、网络、签名请求、native 库和业务数据（见 CONTEXT 的 Requested Scope）。
- 已有的补丁资产必须复用，不另起一套：
  - `FloatingNavigationBarDelegate`：主页悬浮胶囊，186×56dp；负责主题同步、滚动显隐、手势区 inset
  - `FloatingStatusActionBarDelegate`：正文页悬浮操作胶囊，高 48dp
  - `ImeAwareNavigationBarController`：输入法与滚动显隐合并控制
  - `BottomNavigationBehavior`：nested scroll 桥接
  - 以正文实际背景色 `theme_background_color` 为准的主题判断
  - 透明导航栏策略 `O0O0O0o()`
  - Android 16 的转场和半透明修复
- 目前只在 Xiaomi 24129PN74C（直板机，Android 16）上做过真机验证，**没有在任何大屏或折叠屏上验证过**；CONTEXT 中写明旋转也尚未验证。

### 1.2 目标

1. Fold8 的外屏、内屏横屏、内屏竖屏三种模式各有专门优化的布局，达到 Google《Adaptive app quality guidelines》Tier 2（大屏优化）。在拖放和键鼠上部分达到 Tier 1；姿态相关只在支持悬停的机型上做。
2. 折叠、展开、旋转、进出分屏时**状态连续**：滚动位置、打开的那条微博、评论草稿、图片索引都不丢。
3. 内屏把纵向空间尽量留给内容，详情页里正文和评论的区域分配合理；分栏比例让用户自己选。
4. 规则不绑定机型，其他折叠屏、平板、分屏小窗自动适用；常规手机（一加 12）零回归。

### 1.3 非目标

- 不改用 Compose，不把正文 Activity 重构成 Fragment。
- 不改包名，不换签名证书（必须继续使用 `signing/` 下的同一个 keystore），不动网络层和业务逻辑。
- 不做平板专属的视觉皮肤，沿用现有的悬浮胶囊视觉语言。
- **Fold8 上不做悬停（Flex 模式）布局。**
- 不支持多实例（同时打开两个 Share 窗口）：`StatusActivity` 是 singleTask。
- 纯血鸿蒙（HarmonyOS NEXT）设备不能运行 APK，不在适配范围内。

---

## 2. 目标设备与窗口尺寸

### 2.1 设备参数

下表的 dp 按三星常用的默认密度 420dpi（density 2.625）估算，且**没有扣除状态栏和任务栏**。实际值受"屏幕缩放"设置影响，P0 阶段必须实测。

| 屏幕 | 尺寸 | 物理分辨率 | 比例 | 估算 dp（宽×高） | 宽度类 | 高度类 | 折痕 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Fold8 外屏 | 5.5" | 1248×1972 | 10:16 | ≈475×751 | Compact | Medium | 无 |
| Fold8 外屏横持 | — | 1972×1248 | 16:10 | ≈751×475 | Medium | **Compact** | 无 |
| **Fold8 内屏横持**（默认） | 7.6" | 2448×1848 | 4:3 | ≈933×704 | **Expanded** | Medium | 竖向居中（**不支持悬停**） |
| **Fold8 内屏竖持** | 7.6" | 1848×2448 | 3:4 | ≈704×933 | **Medium** | Expanded（扣除系统栏后约为 Medium） | 横向居中（**不支持悬停**） |
| Fold8 Ultra 外屏（媒体报道） | 6.5" | 1080×2520 | 21:9 | ≈411×960 | Compact | Medium/Expanded | 无 |
| Fold8 Ultra 内屏（媒体报道） | 8.0" | 2256×2504（近方形） | ≈1:1.1 | ≈859×954 / 954×859 | **横竖都是 Expanded** | Medium/Expanded | 支持 Flex 模式 |
| 一加 12（常规手机基线） | 6.82" | 1440×3168 | ≈20:9 | ≈411×905（随分辨率档位变化） | Compact | Medium | 无 |
| 一加 12 横屏 | — | 3168×1440 | — | ≈905×411 | Expanded | **Compact** | 无 |

据此得出四条设计推论：

1. **外屏宽而矮**（10:16，高约 751dp，普通手机约 905–915dp），纵向空间比普通手机紧约 18%，同样需要节省纵向空间。
2. **内屏横持是 Expanded × Medium**：宽度够放两栏，但高度只有约 700dp。功能栏放在上下边会非常拥挤。
3. **内屏竖持是 Medium**：两栏太挤，单栏又太宽。左侧放 Rail 后，内容区约 624dp，刚好是舒适的单列宽度。
4. **内屏底部边缘被系统占用**：任务栏的呼出手势、回到桌面的手势、呼出后的任务栏本身都在这里。全局导航不能放在这里（§3.6）。

> Google 官方把内屏分为两类：**4:3 宽内屏**（横持时达到 Expanded，配 10:16 外屏，Fold8 就是这一类）和 **1:1 方形内屏**（横竖都是 Medium 或 Expanded，Fold7 和 Fold8 Ultra 属于这一类）。Android Studio 有对应的模拟器配置 `Foldable (4:3 inner display)` 和 `Foldable (1:1 inner display)`。

### 2.2 P0 实测清单（必须先做）

在 Fold8（One UI 9.0）上，分别采集 **外屏、外屏横持、内屏横持、内屏竖持、内屏 1/2 分屏、内屏 1/3 分屏、弹出窗口** 七种状态。内屏状态还要再分两种：**任务栏隐藏** 和 **任务栏已呼出**。

```sh
adb shell wm size                     # 物理分辨率与覆盖值
adb shell wm density                  # 当前密度
adb shell dumpsys window displays     # 各显示屏、DisplayFrames、任务栏/手势区
adb shell dumpsys activity activities | grep -E "mBounds|windowingMode"
```

App 内的临时日志（只在 P0 调试构建中加入）需要输出：

- `Configuration.screenWidthDp/screenHeightDp`
- `WindowManager.getCurrentWindowMetrics().getBounds()`（API 30+）
- `WindowInsets` 中的 `statusBars`、`navigationBars`、`tappableElement`、`systemGestures`、`displayCutout`

**重点风险：** CONTEXT 第 5 条记录过，小米 Android 16 对这个 targetSdk 29 的应用报告的导航 inset 是 0，所以现有补丁用了 24dp 兜底。必须查清三星内屏在以下两种情况下的 inset：

- 任务栏隐藏（默认上滑呼出）
- 任务栏已呼出或被设为常驻

同时确认呼出的任务栏是叠加在 App 上面，还是会让 App 窗口缩小，并据此确定底部控件的避让规则（§9）。

---

## 3. 设计依据：Google、Apple、三星与优秀 App

### 3.1 Google / Android / Material 3

| 规范要点 | 内容 | 本方案的落点 |
| --- | --- | --- |
| 窗口尺寸类 | 宽度：Compact <600dp，Medium 600–840，Expanded 840–1200，Large 1200–1600，Extra-large ≥1600。高度：Compact <480，Medium 480–900，Expanded ≥900。**以宽度为主，高度做补充**；尺寸类由窗口决定，不能写成"是不是平板"的判断 | §5 的模式判定表 |
| 尺寸会动态变化 | 折叠、展开、旋转、分屏都会改变窗口尺寸类；官方建议在 `View.onConfigurationChanged` 中重新计算 | 保留 configChanges，由运行时控制器分发（§5.3） |
| 标准布局 | List-detail（列表-详情）、Feed（信息流）、Supporting pane（辅助窗格） | 主页和正文用 List-detail；专注态和查看器信息栏用 Supporting pane |
| 导航组件 | Compact 用底部导航栏；Medium 用底栏或 Rail；Expanded 及以上用 Rail（M3 Expressive 中，展开态的 Rail 取代了常驻抽屉） | 外屏用胶囊；内屏横屏和竖屏都用 Rail |
| 窗格与边距（M3 推荐值） | Compact 边距 16dp；Medium 和 Expanded 边距 24dp；窗格之间留 24dp；List-detail 中列表常用固定宽度 360dp | §6 的尺寸表 |
| 折叠姿态 | FLAT 和 HALF_OPENED 两种状态；折痕横向时是桌面姿态，竖向时是书本姿态；对话框不要压在折痕上 | 只在支持悬停的机型上用（§6.5） |
| 应用连续性 | 折叠、展开时保存并恢复状态；展开后的内屏应该补充内容，而不只是把界面放大 | §8 |
| 多窗口 | Android 12+ 大屏上所有应用都按多窗口运行 | 判定只看窗口尺寸 |
| 方向策略 | Android 16 起，targetSdk 36 的应用在大屏上会忽略方向和宽高比限制 | 本应用是 targetSdk 29，暂时不受影响，但设计不能依赖方向锁定 |
| Activity Embedding | Android 12L 及以上可以让两个 Activity 并排显示；通过 SplitPairRule、PlaceholderRule、ActivityRule 配置；manifest 要声明 `PROPERTY_ACTIVITY_EMBEDDING_SPLITS_ENABLED` | P2 的主方案（§5.4） |

### 3.2 Apple（iPadOS / iOS 的自适应思路）

| Apple 概念 | 含义 | 对应到本方案 |
| --- | --- | --- |
| Size Class（Compact / Regular） | 按尺寸类布局，不针对具体设备 | 窗口尺寸类判定 |
| `UISplitViewController` | 双栏或三栏；Compact 宽度下**自动折叠成导航栈**；`secondaryOnly` 配合全屏按钮可以让详情占满屏幕 | 宽屏并排、窄屏堆叠；详情的"展开/专注" |
| `readableContentGuide` | 正文行宽有上限 | 内容最大宽度 560–640dp |
| Sidebar / 可变形的 Tab Bar | 宽屏时 Tab Bar 变成侧边栏 | 胶囊 ↔ Rail |
| Safe Area / Layout Margins | 内容避开系统区域 | inset 与任务栏处理 |
| WWDC26 可调尺寸 | 面向"一系列动态尺寸和宽高比"设计 | 同一套规则覆盖所有窗口 |
| iPhone Duo（2026-09 发布） | 首款折叠 iPhone，内屏 7.6"、外屏 5.4"，HIG 有专门的《Designing for iPhone Duo》页面 | 详见 §3.5 |

### 3.3 可借鉴的 App 模式

| 参考 | 模式 | 借鉴点 |
| --- | --- | --- |
| **X（Twitter）大屏布局**（本项目指定参考） | **导航放在屏幕左侧**，主时间线限制宽度，右侧是趋势等补充栏 | 内屏横屏、竖屏的左侧 Rail；占位栏放热搜（P3） |
| Gmail、Outlook、Google Messages | 列表-详情：宽屏双栏，窄屏堆叠；详情在右栏原地替换 | 点微博后左边列表不动并高亮，右栏替换内容；折叠后停在详情页 |
| Instagram、小红书网页版的帖子弹层 | 左图右文：媒体在左，正文和评论在右 | 专注态的"正文 \| 评论"、查看器信息栏 |
| YouTube | 横屏时视频旁边显示评论或简介 | 视频与正文的横屏布局 |
| Google Photos、三星相册 | 全屏查看配侧边信息面板 | 查看器信息栏、缩略条 |
| iPadOS 邮件、备忘录 | 侧边栏 + 列表 + 详情，详情可以全屏 | 专注态 |
| **华为/荣耀平行视界（本 App 已声明）** | `assets/easygo.json`：`StatusActivity → *`、`SearchActivity → *`，四个分发 Activity 设为 trans | 原作者已经确定"主页、搜索在左，其他页面在右"，直接迁移为 Activity Embedding 规则 |

### 3.4 本项目的设计规则

| # | 规则 | 来源 |
| --- | --- | --- |
| R1 | 布局由窗口宽度类决定，高度类做修正；禁止按机型判断 | Google 尺寸类、Apple Size Class |
| R2 | 折叠、展开、旋转、分屏时，滚动锚点、已打开的微博、草稿、图片索引都保持连续 | Google App continuity、Apple Duo |
| R3 | **宽度 ≥600dp 时全局导航放在左侧 Rail**；底部胶囊只在宽度 <600dp 时使用 | 三星官方、M3、X |
| R4 | 宽窗口并排、窄窗口堆叠；从宽变窄时保留**最后的焦点**（详情） | List-detail、`UISplitViewController` |
| R5 | 正文有阅读宽度上限：中文正文一行约 30–40 字，内容列宽 ≤560–640dp | `readableContentGuide`、三星"拉伸的应用更难阅读" |
| R6 | 两栏比例默认均分 50:50（三星推荐），用户可以改为详情优先或列表优先；对所有双栏界面统一生效 | 三星官方、本项目决策（§5.3 D5） |
| R7 | 图片和视频始终可以占满整个窗口，跨过分栏 | 主流相册和视频 App |
| R8 | 握持热区：横持时双手在两侧，主要操作放在左右边缘和下角；竖持时导航在左边缘 | 握持人机工程、三星"把控件放在易触及的侧边" |
| R9 | 复用现有胶囊、主题同步、滚动显隐、inset 机制；保持 `configChanges` 不重建 Activity | 本项目约束 |
| R10 | 渐进增强：Activity Embedding 或姿态 API 不可用时，回退到 P1 的单窗格自适应 | 稳定性 |
| R11 | **内屏底部边缘留给系统**（上滑回桌面、呼出任务栏）；固定在底部的页内控件必须避开 `systemGestures` inset，并在任务栏呼出状态下验证 | 三星任务栏行为（§3.6） |
| R12 | 姿态布局只在支持悬停的机型上启用；遇到半折叠时内容和控件不跨越折痕 | Fold8 不支持 Flex 模式；Google 姿态指南 |

### 3.5 补充说明：Apple iPhone Duo 设计规范（v0.2 追加）

> **更正：** v0.1 的 §3.2 把 Apple 折叠 iPhone 写成"未经官方证实，内屏约 7.8""，这是错误的。Apple 已于 2026-09-09 发布首款折叠 iPhone **iPhone Duo**（内屏 7.6"，外屏 5.4"，10 月 23 日上市），并在同一天往人机界面指南中新增了《Designing for iPhone Duo》页面。本节内容依据该页面原文整理。

#### 3.5.1 设备与姿态

- 两块屏幕各有一颗前置摄像头，中间是铰链。外屏"比其他 iPhone 更宽、更矮"。外屏摄像头在角落，始终可见；内屏摄像头藏在屏幕下方，只在启用时出现。
- 支持的姿态包括像书一样半折、平放在桌面、立在边缘等，插图里共画了 6 种，正文没有逐一命名。正文只区分"完全展开"和"部分折叠"两种状态。
- 页面没有给出点尺寸、宽高比和铰链宽度。

#### 3.5.2 规范要点

| 主题 | Apple 规范 |
| --- | --- |
| 布局基础 | 外屏用 Compact 宽度布局，内屏用 Regular 宽度布局，这两套就足以覆盖所有姿态；**不要为每种姿态单独设计**；使用尺寸类、布局边距和安全区，避免固定宽度和对某一块屏幕的依赖 |
| 多出来的空间 | 内容允许时，内屏多显示一层层级。例如 Mail：外屏显示列表或单封邮件，内屏左边列表、右边邮件。沉浸式、不滚动的界面可以占满全宽；也可以用全宽的背景或头部，配上内缩的滚动内容 |
| 分栏 | 分栏视图在内屏展开、在外屏收成单栏，各栏的宽度和边距会适配折痕。新增 **Arrangement View** 容器，分主视图和次视图：宽大于高时左右排，高大于宽时上下排；叠放模式下，半折叠时两个视图会分到折痕两侧；导航容器要放在 Arrangement View 外面 |
| 分栏比例 | 以 Notes 为例：**完全展开时左侧列表比右侧窄；半折叠时两栏等宽** |
| 控件位置 | 原本在顶部和底部的工具栏、标签栏、导航控件**移到侧边竖排**。**外屏默认这样做，内屏横屏也这样做；只有内屏竖屏纵向空间足够，保留横向栏**。侧边从上到下依次是：灵动岛、状态栏、工具栏（含导航按钮）、标签栏 |
| 侧边控件细则 | 控件相对外屏摄像头的位置固定，从右到左书写的语言也不换边；顶部留给"返回"或"关闭"，其次是"完成"这类主要操作；放不下的从下往上收进系统的溢出菜单，省略号只用于溢出菜单；以导航为主的界面在空间不够时把工具栏项收进溢出菜单，以任务为主的界面则把标签栏最小化；属于左侧窗格的控件留在该窗格上方（如 Mail 的列表控件）；不要改写系统默认的栏位置 |
| 连续性 | 开合时体验连续，元素状态保持一致；**只移动必要的部分，优先小调整，不要重新排布** |
| 预留区域 | 外屏摄像头（始终存在，Live Activity 时扩展为灵动岛）；内屏摄像头（只在启用时，界面会让开）；折痕区域（只在半折叠时，把内屏分成几个可用区域，中间不放内容）。系统弹窗、上下文菜单和弹出面板会自动避开折痕；自定义组件用 `ReservedRegion` 处理；重要元素远离中线 |
| 网格 | 优先使用偶数列。例如计算器在外屏排成 5 列、每列 4 个按钮；iPhone 16 竖屏是 4 列、每列 5 个 |
| 分屏多任务 | 两个 App 共用内屏时，各自把控件放在靠外侧的那条边 |
| 游戏 | 可以锁定方向，但每种姿态都要铺满屏幕；优先改变宽高比，而不是加黑边 |
| 没有涉及 | 图片和视频查看、桌面或书本姿态的具体布局、铰链宽度 |

#### 3.5.3 对本方案的影响

| 方面 | Apple iPhone Duo 规范 | 本方案（v0.3） | 结论 |
| --- | --- | --- | --- |
| 内屏横屏控件 | 移到侧边竖排 | 左侧 Rail（D3） | 一致 |
| 内屏竖屏控件 | 保留横向栏 | **左侧 Rail**（D4，v0.3 修订） | **有意不同**：三星官方要求 Z Fold 竖屏用 Rail，而且三星内屏底部要留给任务栏，以三星平台规则为准（§3.6） |
| 列表-详情 | 内屏展开、外屏收起，多显示一层层级 | §5.4、§6.2 | 一致 |
| 姿态切分 | Arrangement View：宽时左右、高时上下、半折叠时分到两侧 | §6.5（只在支持悬停的机型上） | 思路一致；Fold8 不适用 |
| 开合连续性 | 小调整，状态保持一致 | §8 | 一致；内屏横竖切换时 Rail 位置不变，正好符合"小调整" |
| 预留区域 | 摄像头和半折叠时的折痕 | `displayCutout` + `FoldingFeature` | 一致 |
| 溢出菜单 | 统一用系统溢出菜单 | 现有"更多"菜单 | 一致 |
| 外屏控件位置 | 侧边竖排 | 底部悬浮胶囊（§6.1） | **备选，默认不采纳**：胶囊向下滚动会自动隐藏，不长期占用纵向空间；三星和 M3 在 Compact 宽度都推荐底部导航；外屏横持（宽度 ≥600）按 R3 会自动改用 Rail |
| 平放时的分栏比例 | 完全展开时列表窄于详情 | 默认均分 50:50（三星推荐），可选"详情优先（左窄右宽）"或"列表优先"（D5） | 默认值遵循三星；Apple 的做法作为"详情优先"选项提供 |
| 偶数列网格 | 优先偶数列 | 跨过屏幕中线的全宽网格用偶数列（本方案的理解，Apple 原文没有说明原因）；窗格内的九宫格不受影响 | 补充 |
| 分屏时控件放外侧 | 各 App 控件放在靠外的一侧 | Rail 固定在左侧 | 暂不采纳，作为观察项 |
| 图片和视频 | 没有涉及 | §7 | 以 Google 和主流 App 的做法为准 |

### 3.6 三星官方说法与指导（v0.3 新增）

**标注规则：** 【官方】表示来自 developer.samsung.com 或 samsung.com 的页面原文；【媒体】表示来自第三方评测或报道；【实机】表示用户在 Fold8 上的观察。

#### 3.6.1 三星开发者文档：One UI 大屏与折叠屏设计（【官方】）

来源：developer.samsung.com › One UI › Large screen & Foldable（intro、large_screen_layout、designing_for_foldable 三页）。

| 主题 | 三星原文要点 | 本方案的处理 |
| --- | --- | --- |
| 按屏幕尺寸选导航 | "For small screens, use a navigation bar at the bottom of the screen. For medium-sized screens, a navigation rail along the side gives you more space for buttons. On large screens, keep the full navigation drawer visible…"。对照表：Compact（<600）用导航栏或模态抽屉；Medium（600–840）用 Rail 或模态抽屉，推荐 1 栏；Expanded（≥840）用 Rail、模态或常驻抽屉，推荐 2 栏 | R3：宽度 <600 用胶囊，≥600 用 Rail；≥1200 改用常驻抽屉（§3.6.4） |
| **Z Fold 竖屏** | "**Use a navigation rail for Z Fold devices in portrait orientation.**" | D4：内屏竖屏改用 Rail |
| 多栏 | 推荐按屏幕尺寸和方向支持 Rail、双栏、三栏；平板横屏推荐三栏 | 列表-详情 + 详情内再分两栏 |
| **分栏比例** | 600≤宽<960 时 42%/58%；宽≥960 时 38%/62%；只针对折叠屏的是 50%/50%；"**For Z Fold devices, a 50:50 ratio is recommended.**" | **采纳**：默认均分 50:50；另外提供两种非对称模式供用户选择（D5），数值取自三星表格的 42/58（≥960 时为 38/62）及其镜像 |
| 拉伸布局 | "Stretched-out apps are harder to read and waste the extra space of the large screen." | R5 阅读宽度上限 |
| 宽度阈值 | "Use a large screen layout for screens with a width of 600dp or more."（三星的表格把 Z Fold 的横竖屏都归为 Medium，这是按旧款方形内屏划分的；Fold8 内屏横持约 933dp，按实测宽度归为 Expanded） | 按实测宽度判定，不按机型名 |
| 菜单与内容同屏 | 菜单常驻屏幕上，与内容一起显示，方便快速切换 | Rail 常驻，不靠抽屉 |
| 易触及 | "in the One UI Camera app, control components are placed on the right side instead of the bottom" | 支持把控件放在侧边（R8） |
| 弹窗 | 大屏上弹窗出现在触发它的按钮附近；用小弹窗代替全屏覆盖 | 宽度 ≥600 时，分组切换、评论排序、转发、快速评论、"更多"菜单都改用锚定在触发位置的小弹窗（§9）；快速评论小面板列入 P2 |
| 铺满与横屏 | "Make sure your app fills the entire screen without letterboxing." / "Make sure your app supports landscape orientation." | 风险 R-8 升级：解除 `ThemeCustomActivity`、`MusicPlayerActivity` 的竖屏锁定 |
| Flex 模式 | "Show content on the top and provide controls on the bottom." / "Avoid positioning interactive elements near the crease…" | 只适用于支持悬停的机型（§6.5） |
| 多任务 | 最多 3 个分屏窗口和 5 个弹出窗口同时打开 | 任意窗口尺寸都要能正确判定模式 |
| **任务栏** | **开发者文档没有任何关于任务栏、inset 或底部边缘的说明** | 按 Android 通用 inset 规则处理，并以实测为准 |

#### 3.6.2 任务栏与导航栏

| 来源 | 内容 |
| --- | --- |
| 【官方】三星支持页（Galaxy 导航栏） | 底部导航栏"appears on the bottom of your screen"。手势模式下（One UI 6.1 及以上）：从底部上滑回到桌面，上滑并停住打开最近任务。全屏应用中导航栏可能隐藏，上滑可临时显示。**"If you use the Taskbar feature you can only position the Navigation bar on the left or right of the main screen."** Z Fold 系列主屏的导航按钮可以放在左、右或中间（设置 > 显示 > 导航栏 > 按钮位置） |
| 【官方】三星支持页（Fold4、Fold5 任务栏） | 任务栏在 设置 > 显示 > 任务栏 中开关，只在展开状态下可以设置（通过页面摘要确认，没有读到 One UI 9 版的原文） |
| 【媒体】SamMobile（2026-10，Fold8 / One UI 9.0） | 呼出任务栏要"从屏幕底部上滑"，这个手势和"回到桌面"共用：慢速上滑呼出任务栏，快速上滑回到桌面；作者把任务栏设成隐藏、需要时再呼出 |
| 【实机】用户确认 | Fold8 内屏默认**从底部上滑会拉出一个类似平板的任务栏** |

**结论（v0.3 决策依据）：**

1. 内屏底部边缘被"回到桌面"手势和"呼出任务栏"手势共用，任务栏呼出后还会出现在底部。把全局导航放在底部，容易误触手势，也会被任务栏遮住。**所以内屏横屏和竖屏的全局导航都放在左侧（参照 X）**，这与三星"Medium 和 Expanded 用 Rail""Z Fold 竖屏用 Rail"的官方建议一致。
2. 正文页的操作胶囊、专注态的评论输入条等页内底部控件仍然保留，但必须：
   - 底边距 ≥ max(`systemGestures` 底部 inset, `navigationBars` 底部 inset, 24dp) + 8dp；
   - 在"任务栏已呼出"状态下验证不被遮挡；如果被遮挡，就按 `tappableElement` inset 上移。
3. 用户把导航方式设为按钮时，按钮会出现在任务栏的左侧或右侧，底部被长期占用。这种情况下必须读取真实 inset，不能套用 24dp 兜底。

#### 3.6.3 Fold8 不支持 Flex 模式（悬停）

- 【媒体】SamMobile 和 Android Authority 都报道 Fold8（宽屏款）取消了 Flex 模式，设置里也没有 Flex 模式菜单。Fold8 Ultra 和 Flip8 仍然支持。
- 【实机】用户确认 Fold8 不能悬停。
- **结论：** Fold8 上不做桌面姿态和书本姿态的布局（非目标）。§6.5 只为 Fold8 Ultra、Flip8 等支持悬停的机型保留，优先级为可选。

#### 3.6.4 三星开发者建议逐条对照（v0.4）

v0.4 读完了三星开发者网站上所有相关页面，逐条与本文档对照：

- **One UI › Large screen & Foldable**：Designing for large screens、Layout design for large screens、Designing for foldables
- **Galaxy Z 开发者专区**：App Continuity、Multi Window、Flex Mode、Flex Window、UX and UI Considerations、Testing
- **One UI › Layout / Components**：Basic layout、Grid system、App bar、Bottom navigation、Bottom bar、Dialog、Lists

"状态"一列的含义：**符合**指文档原本就满足；**已修改 / 已补充**指 v0.4 据此改了正文；**已知差异**指有意保留不同的做法；**不适用**指与本项目无关。

| # | 三星建议（来源页） | 状态 | 处理与位置 |
| --- | --- | --- | --- |
| S1 | 多栏比例：宽 600–960 用 42/58，≥960 用 38/62，折叠屏 50/50；"For Z Fold devices, a 50:50 ratio is recommended."（Large screens） | **已修改** | 新增"均分 50:50"并设为默认（D5、§6.2.2） |
| S2 | 按尺寸选导航：Compact 用底部导航栏或模态抽屉；Medium 用 Rail 或模态抽屉；Expanded 用 Rail、模态或常驻抽屉；"On large screens, keep the full navigation drawer visible"（Large screens） | 符合，**已补充** | <600 胶囊、≥600 Rail 与表格一致；≥1200（大平板）改为常驻抽屉（§5.2、§6.4） |
| S3 | "Use a navigation rail for Z Fold devices in portrait orientation."（Large screens） | 符合 | D4 |
| S4 | Medium 推荐 1 栏，Expanded 推荐 2 栏（Large screens） | 符合 | §5.2 |
| S5 | "Use a triple-pane layout for tablets in landscape orientation"（Large screens） | **已补充** | 平板横屏改为明确的三栏：列表 ｜ 正文 ｜ 评论（§6.4） |
| S6 | 拉伸的应用难以阅读；用多栏显示更多信息（Large screens） | 符合 | R5、分栏 |
| S7 | 宽度 ≥600dp 使用大屏布局（Layout） | 符合 | R3 |
| S8 | 菜单与内容同屏显示（Layout） | 符合 | Rail 常驻 |
| S9 | 大屏上调整网格、显示更多信息（Layout） | 符合 | 热搜 3 列、九宫格放大 |
| S10 | 简短任务用小弹窗；弹窗出现在触发位置附近（Large screens、Layout） | **已补充** | 宽度 ≥600 时，列出的几类短任务都用锚定小弹窗；快速评论小面板列入 P2（§9、§10） |
| S11 | 把控件放在容易够到的侧边（Layout） | 符合 | R8、Rail |
| S12 | 拖放：在多个窗口之间移动、复制、附加文本、图片和网址；拖动开始时有视觉反馈，放置目标有提示（Large screens、Multi Window） | **已补充** | 支持拖出图片、文本、链接；发布页和评论编辑器接收拖入并高亮放置区（§7.3，P3） |
| S13 | 最多 3 个分屏窗口加 5 个弹出窗口；多实例（Large screens、Multi Window） | 符合，多实例除外 | 按窗口尺寸判定模式；多实例列为非目标（§1.3） |
| S14 | 展开、合上、半折叠时都要有优化的体验（Foldables） | 符合 | Fold8 不能半折；姿态布局只给支持悬停的机型（§6.5） |
| S15 | 连续性：换屏后铺满屏幕，保持滚动位置，保持已输入的文本和键盘（Foldables、Testing） | 符合 | §8 |
| S16 | 测试清单：Tab 位置保持不变；重启后关键数据能恢复（Testing） | **已补充** | §8 加入 Tab 位置连续性；§11 加入进程回收后恢复的用例 |
| S17 | 支持横屏；铺满屏幕、不加黑边；外屏和主屏都要显示正确（Foldables） | 符合 | R-8 |
| S18 | `resizeableActivity=true`（App Continuity） | 符合 | application 节点已声明，没有 Activity 单独设为 false；不新增宽高比限制（§4.2） |
| S19 | Flex 模式：内容在上、控件在下；进出时有过渡动画；避开折痕；设置之类的列表页可以不变（Foldables） | 符合，**已补充** | §6.5 补充了过渡动画和"列表页可以不变" |
| S20 | Jetpack WindowManager 使用 1.0.0 以上的稳定版（Flex Mode） | 符合 | P2 注入 1.4 / 1.5 稳定版 |
| S21 | 外屏比例接近直板机，主屏接近方形，要按这些比例测试（UX and UI） | 符合 | §2.1、§11；Fold8 主屏是 4:3，按实测宽度判定 |
| S22 | Flip 外屏（Flex Window）的小组件和 `launchDisplayId` 用法（Flex Window） | 不适用 | 非目标 |
| S23 | 左右边距至少 24dp（Grid） | **已修改** | 宽度 ≥600 的布局（包括分栏中的每个窗格）统一 ≥24dp；外屏沿用原 App 的边距以保证零回归，列为已知差异（§5.2、§9） |
| S24 | 防误触区和握持区；避开摄像头挖孔，旋转 90°/270° 时也要避开（Grid） | **已补充** | Rail 的可点击项距屏幕边缘至少 12dp；Rail 和工具栏在各个方向都读取 `displayCutout` inset（§9） |
| S25 | 上方是浏览区，下方是操作区（Basic layout） | 符合 | 外屏保留底部胶囊（只适用于手机和外屏） |
| S26 | 应用栏最多 3 个操作按钮；可展开的大标题应用栏（App bar） | 符合；大标题不采用 | 正文头部是"展开、分享、⋯"三个；大标题应用栏不采用，保留原 App 的工具栏（已知差异） |
| S27 | 底部导航 ≤4 项（最多 5 项），只显示文字，不能左右滑动切换 Tab（Bottom navigation） | 已知差异 | 胶囊 3 项、选中项显示图标、ViewPager 可以滑动，保留原 App 和现有补丁的行为（R-15） |
| S28 | 底部操作栏最多 5 个按钮，可以随滚动隐藏（Bottom bar） | 符合 | 正文操作胶囊 |
| S29 | 选择和确认类对话框在屏幕底部，信息类对话框居中（Dialog） | **已补充** | 外屏沿用底部对话框；宽度 ≥600 时用锚定小弹窗，或居中的小对话框（最宽 560dp），不做全宽（§9） |
| S30 | 列表主文字不超过 31 个字符；开关放在行的右侧（Lists） | 符合 | 「展开屏分栏」做成一行，副文本显示当前值，点开后选择 |
| S31 | 这些页面**没有涉及**：任务栏、键盘鼠标、S Pen、字体缩放、内容最大宽度、具体弹窗尺寸 | — | 按 Google 规范和实测处理（§3.6.2、R-13） |

---

## 4. 现状分析（代码层）

### 4.1 页面清单与大屏问题

| 页面 | Activity | 布局 | 当前结构 | 大屏下的问题 |
| --- | --- | --- | --- | --- |
| 主页（微博/消息/热门） | `module.status.StatusActivity`（singleTask） | `b4` → `b5` | `HomeDrawerLayout`（左侧抽屉 `NavigationView`，菜单动态生成）包着 `CoordinatorLayout`：`CommonAppBarLayout`（工具栏 `ah` 约 56dp + 热门页才有的子 Tab `CommonTabLayout`）、`content` ViewPager、发布 FAB `ns`、悬浮胶囊 `CustomBottomBar`（186×56） | 横屏时顶部的工具栏和 Tab、底部的胶囊一起占掉约 25–35% 的可用高度；内容被拉满全宽，行长过长；底部居中的胶囊**正好压在内屏的任务栏和手势区上**；FAB 单独停在右下角 |
| 正文（模式 1） | `statusdetail.StatusDetailActivity` | `b6` | `PullToRefreshLayout` 里的 RecyclerView，**正文是列表的头部项**；底部悬浮 `FloatingStatusActionBar`（48dp，左右 16dp） | 宽屏下单列被拉伸；正文和评论在同一个 RecyclerView 里，拆成两栏难度高 |
| 正文（模式 2） | `statusdetail.StatusDetail2Activity` | `b7` | `ScrollableHeaderLayout`：正文头 `pv`（include `kp`）+ Tab `aeq`（转发/评论/赞）+ `content`（评论 Fragment）+ 悬浮操作栏 | 同样是单列拉伸，但**结构天然分为"头部"和"Tab + 列表"两块**，最容易拆成左右两栏 |
| 评论楼层 | `StatusCommentFloorActivity` | — | 单栏列表 | 分栏时应在右栏内打开 |
| 图片查看 | `module.util.image.GalleryActivity`（Fragment `Yl`，布局 `f6`） | `f6` | `CommonViewPager` + 底部页码文字（距底 25dp）；用 `SubsamplingScaleImageView` 显示大图和长图；打开时记录缩略图位置用于转场（`PA`/`Av`）；`onCreate` 中把导航栏设为黑色；`screenOrientation="user"` | 没有信息栏和缩略条；折叠、展开后的缩放和转场需要处理；底部页码靠近任务栏区域 |
| 搜索 | `module.search.SearchActivity` | — | 打开时短暂半透明（修复 Android 16 黑帧） | 分栏时应在左栏 |
| 微博热搜 | `HotSearchActivity` | — | 自定义 inset，内容绘制到底部手势区下方 | 可以作为占位栏内容（P3） |
| 个人主页 | `profile.PersonalHomepageActivity` | — | 资料头部 + 时间线 | 横屏时头部吃掉一半以上的高度 |
| 私信 | `DirectMessageUsersActivity` → `DirectMessageChatActivity` | — | 会话列表 → 聊天 | 天然的列表-详情结构 |
| 消息 | `StatusNotifyActivity` 等 | — | 通知列表 | 列表-详情结构 |
| 设置 | `SettingActivity` → `SettingChildActivity` | — | 设置列表 → 子页面 | 天然的列表-详情结构；也是放"分栏比例"选项的位置 |
| 发布 / 快速评论 | `StatusPublishActivity` | — | 全屏编辑；快速评论通过 `convertToTranslucent` 做成半透明覆盖层（Android 16 修复） | 宽屏下编辑框过宽；分栏时应只覆盖右栏 |
| 视频 | `MediaPlayerActivity`、`VideoDetailActivity` | — | — | 横屏时可以加评论侧栏 |

### 4.2 技术约束与事实

1. **`configChanges` 几乎全部声明了**：除少数第三方 Activity 外，都包含 `orientation|screenLayout|screenSize|smallestScreenSize|uiMode`。
   - 好处：折叠、展开、旋转、分屏都**不会重建 Activity**，状态天然保留；现有的主题和透明导航补丁本来就依赖 `onConfigurationChanged`。
   - 代价：`layout-w840dp` 这类限定符资源**不会自动重新 inflate**。dimens 等资源值会更新，但已经生成的 View 树不会变。
   - **结论：保留 `configChanges`，新增运行时自适应控制器来调整 View 树（决策 D1）。**
2. **大屏资源基本没有**：`layout-sw600dp` 只有 Snackbar（`dp`、`n3`），`values-sw600dp` 只有少量 AppCompat 尺寸。原版没有做过平板布局。
3. **没有 Jetpack WindowManager**（找不到 `androidx/window`）：用不了 `FoldingFeature` 和 Activity Embedding。P2 需要以 smali 形式注入，建议放到新的 `smali_classes4`。
4. **已有华为平行视界配置**（`assets/easygo.json`，manifest 中 `EasyGoClient=true`）：
   - `activityPairs`：`StatusActivity → *`、`SearchActivity → *`
   - `transActivities`：`HttpDispatchActivity`、`SchemeDispatchActivity`、`ComposerDispatchActivity`、`OpenProductAppActivity`
   - 这是 P2 规则的蓝本。要防止它和 Activity Embedding 在同一台设备上**同时生效**（风险 R-9）。
5. **targetSdk 29**：
   - `UCropActivity`、`ThemeCustomActivity`、`MusicPlayerActivity` 锁定了竖屏，在内屏上会被加黑边。三星官方要求铺满屏幕、支持横屏（§3.6.1），建议后两个解除锁定。
   - `android.max_aspect=2.4` 对可调尺寸的 Activity 不起作用。
   - application 节点已声明 `resizeableActivity="true"`，没有 Activity 单独设为 false，符合三星 App Continuity 的要求；不新增 `minAspectRatio`/`maxAspectRatio` 限制。
6. **大多数 Activity 是 `screenOrientation="behind"`**：`StatusActivity` 没有指定方向，`GalleryActivity` 是 `user`。分栏中可以正常工作。
7. **inset 兜底需要调整**：现有的 24dp 兜底是针对"系统报告 0 inset"写的。三星内屏的任务栏默认上滑呼出、呼出后显示在底部（§3.6.2），所以兜底规则要改为"**优先用真实 inset；兜底值 = max(24dp, systemGestures, tappableElement)**"，并在任务栏呼出状态下验证。
8. **多进程**：`WebViewActivity` 和 `TransparentWebViewActivity` 跑在 `:tools` 进程。Activity Embedding 的规则按进程注册，建议这两个页面设为 alwaysExpand（全窗口显示）。
9. **加壳的 Application**：`com.minusoneapp.HookApplication`，配合 `assets/Hook_apk`、`App_dex`。新增的规则初始化和 dex 加载顺序，要在壳初始化完成之后验证（风险 R-3）。
10. **两种正文布局都要支持**：`b6` 和 `b7`。`b7` 拆两栏的成本最低，`b6` 的成本高（决策 D6）。

---

## 5. 自适应总体架构

### 5.1 窗口状态模型

```text
AdaptiveWindowState
├── widthDp / heightDp          当前 Activity 窗口（分栏时为所在窗格）的尺寸
├── widthClass                  COMPACT | MEDIUM | EXPANDED | LARGE
├── heightClass                 COMPACT | MEDIUM | EXPANDED
├── taskWidthClass              整个任务窗口的宽度类（分栏时决定导航形态）
├── embeddingRole               NONE | PRIMARY | SECONDARY | EXPANDED_SECONDARY   (P2)
├── splitMode                   EQUAL(默认) | DETAIL_FIRST | LIST_FIRST | OFF   (P2，用户设置)
├── posture                     NONE | FLAT | TABLETOP | BOOK                     (P3，仅支持悬停的机型)
└── insets                      statusBar / navigation / systemGestures / tappableElement / cutout / ime
```

**判定原则：**

- 窗格内部的布局（几栏、是否限宽、操作栏形态）由 `widthClass` 和 `heightClass` 决定。
- 全局导航（胶囊还是 Rail）由 `taskWidthClass` 决定。这样分栏时左窗格虽然只有约 466dp（均分），也知道自己处在 Expanded 任务窗口里，会继续显示 Rail。

### 5.2 模式判定表

| 条件（窗口或窗格） | 模式代号 | 典型场景 | 导航 | 栏数 | 边距与限宽 |
| --- | --- | --- | --- | --- | --- |
| W<600，H≥480 | `COMPACT` | Fold8 外屏、一加 12 竖屏、窄分屏、分栏中的单个窗格 | 底部悬浮胶囊（作为分栏左窗格、且任务窗口为 Expanded 时用 Rail） | 1 | 沿用原 App 边距，满宽 |
| W<600，H<480 | `COMPACT_SHORT` | 弹出窗口、小窗 | 胶囊默认收起，反向滑动时出现；工具栏随滚动收起 | 1 | 沿用原 App 边距 |
| 600≤W<840 | `MEDIUM` | **Fold8 内屏竖持**、Fold8 外屏横持、平板竖屏 | **左侧 Rail** | 1 | ≥24dp，内容 ≤640dp |
| W≥840，H≥480 | `EXPANDED` | **Fold8 内屏横持**、Ultra 内屏、平板横屏 | **左侧 Rail** | 2（比例由用户选择）；详情窗口自身 ≥840 时内部再分"正文 \| 评论" | 每个窗格左右 ≥24dp |
| W≥840，H<480 | `EXPANDED_SHORT` | 一加 12 等直板机横屏 | 左侧 Rail | 1 | 24dp，内容 ≤640dp |
| W≥1200 | `LARGE` | 大平板、三折叠展开 | **常驻导航抽屉**（三星："On large screens, keep the full navigation drawer visible"） | 横屏 3 栏：列表 ｜ 正文 ｜ 评论 | 24dp |

一句话概括：**宽度 <600 用底部胶囊，宽度 ≥600 用左侧 Rail；宽度 ≥840 且高度 ≥480 时开启分栏；宽度 ≥1200 改用常驻抽屉和三栏。**

```mermaid
stateDiagram-v2
    state "外屏 COMPACT：胶囊 + 单栏" as Cover
    state "内屏竖屏 MEDIUM：Rail + 单栏" as InnerP
    state "内屏横屏 EXPANDED：Rail + 分栏" as InnerL {
        state "浏览态：列表 + 占位" as Browse
        state "分栏态：列表 ｜ 正文+评论" as Split
        state "专注态：正文 ｜ 评论" as Focus
        [*] --> Browse
        Browse --> Split: 点击微博
        Split --> Focus: 展开 / 拖动分隔条
        Focus --> Split: 收起 / 返回
        Split --> Browse: 关闭详情
    }
    [*] --> Cover
    Cover --> InnerL: 展开
    InnerL --> Cover: 折叠（保留最后焦点）
    InnerL --> InnerP: 旋转（Rail 不动）
    InnerP --> InnerL: 旋转（Rail 不动）
    InnerP --> Cover: 折叠
```

### 5.3 关键决策

| 决策 | 选择 | 备选方案及放弃原因 |
| --- | --- | --- |
| **D1** 配置变化的处理 | **保留 `configChanges`**；新增 `AdaptiveWindowController`，在根布局里挂一个辅助 View，在它的 `onConfigurationChanged` 中重新计算状态，然后分发给各个页面的 delegate | 去掉 configChanges、改用资源限定符重建：老代码的 Fragment 和 ViewPager 状态恢复不可控，现有的主题和透明导航补丁也会被打乱 |
| **D2** 列表-详情的实现 | **Activity Embedding**（注入 Jetpack WindowManager） | 把正文改写成 Fragment：两个正文 Activity 合计约 8000 行 smali，改不动；依赖厂商的平行视界：三星没有这个功能 |
| **D3** 内屏横屏的导航 | **左侧 Rail（参照 X）**，发布按钮并入 Rail 顶部 | 保留底部胶囊：压在任务栏和手势区上，占用底部高度，横持时拇指够不到 |
| **D4** 内屏竖屏的导航 | **左侧 Rail**（v0.3 修订，原方案是保留胶囊） | 保留胶囊：三星官方要求"Z Fold 竖屏用 Rail"；底部是任务栏和手势区；旋转时导航从左边跳到底部，违反"小调整"原则。与 Apple Duo"内屏竖屏保留横向栏"的做法不同，**以三星平台规则为准** |
| **D5** 分栏比例 | **三种比例由用户选择，对所有双栏界面统一生效**：「均分」50:50（三星推荐，**默认**）；「详情优先」左窄右宽 42:58；「列表优先」左宽右窄 58:42（宽度 ≥960 时后两种改为 38:62 / 62:38）；另外可以关闭分栏 | 只提供 50:50：照顾不了偏阅读或偏浏览的习惯；只提供两种非对称比例（v0.3 的做法）：偏离三星对 Z Fold 的建议 |
| **D6** 详情页双栏的范围 | P1 先做 `b7`（StatusDetail2）的"正文 \| 评论"双栏；`b6` 在宽窗口下先做限宽单栏，P2 再评估拆出头部，或者在宽窗口下改走 `b7` 的结构 | 两套同时改：风险叠加 |
| **D7** 图片查看器 | **始终占满整个窗口**（alwaysExpand） | 嵌在右栏里：浪费一半屏幕 |
| **D8** 折叠姿态 | **Fold8 不做**；只给 Fold8 Ultra、Flip8 等支持悬停的机型留作可选（P3） | 全平台都做：主力机型用不上，投入产出低 |

### 5.4 Activity Embedding 规则草案（P2）

规则迁移自 `easygo.json`，并扩展到其他列表型页面：

| 规则 | 主（左） | 次（右） | 关键参数 |
| --- | --- | --- | --- |
| SplitPairRule：时间线 | `StatusActivity`、`SearchActivity`、`StatusFavoriteActivity`、`PersonalHomepageActivity`、`TopicHomePageActivity`、`HotSearchActivity`、`CardListActivity`、`StatusNotifyActivity` | `StatusDetailActivity`、`StatusDetail2Activity`、`ArticleActivity`、`QAActivity`、`VideoDetailActivity` | `minWidthDp=840`，`minSmallestWidthDp=600`，`maxAspectRatioInPortrait=1.4`；比例由 SplitAttributesCalculator 按 `splitMode` 动态计算（见下文）；`clearTop=true`（新详情替换旧详情）；`finishPrimaryWithSecondary=NEVER`；`finishSecondaryWithPrimary=ALWAYS` |
| SplitPairRule：私信 | `DirectMessageUsersActivity` | `DirectMessageChatActivity` | 同上 |
| SplitPairRule：设置 | `SettingActivity` | `SettingChildActivity`、`SettingAboutActivity` | 同上 |
| SplitPlaceholderRule | `StatusActivity` | 新增轻量 `FoldPlaceholderActivity`（P2 显示空状态，P3 放热搜面板） | `sticky=false`，`finishPrimaryWithPlaceholder=ALWAYS` |
| ActivityRule `alwaysExpand=true` | — | `GalleryActivity`、`MediaPlayerActivity`、`VVSActivity`、`PhotoEditActivity`、`CropImageActivity`、`UCropActivity`、Matisse 选图、`StatusPublishActivity`（完整发布）、登录与 SSO 系列、`GuidanceActivity`、`WebViewActivity`、`TransparentWebViewActivity` | 全窗口显示 |
| 透传 | — | `easygo.json` 中的四个 trans Activity | 只负责分发，立即结束 |

**比例计算：** 均分模式按整个窗口的中线切开；两种非对称模式按扣除 Rail 之后的内容区计算，再换算成 Activity Embedding 需要的 `splitRatio`：

```text
splitMode = EQUAL（默认）  → splitRatio = 0.5
                             按窗口中线切分，在 Fold8 上与折痕重合；Rail 算在左半边
splitMode = DETAIL_FIRST  → r = 0.42（W ≥ 960 时为 0.38）
splitMode = LIST_FIRST    → r = 0.58（W ≥ 960 时为 0.62）
  非均分时：contentW   = W − railWidth(80dp)
            primaryW   = railWidth + r × contentW
            splitRatio = primaryW / W
两侧窗格任一 < 340dp       → 不分栏，回退到单窗格
splitMode = OFF           → 返回 expandContainers（不分栏）
```

| Fold8 内屏横持（W≈933） | 左窗格（Rail + 列表） | 右窗格（详情） | splitRatio |
| --- | --- | --- | --- |
| 均分（默认，三星推荐） | 80 + ≈386dp（合计约 466dp） | ≈466dp | 0.50 |
| 详情优先 | 80 + ≈358dp | ≈495dp | ≈0.47 |
| 列表优先 | 80 + ≈495dp | ≈358dp | ≈0.62 |

其他约定：

- 在右栏中再打开的页面（点头像、话题、评论楼层）**默认进入右栏自己的栈**；返回时先在右栏内后退。
- 分隔条可以拖动（WindowManager 1.4 及以上的 `DividerAttributes`，需要 Android 15 及以上），吸附点为"均分""详情优先""列表优先""详情全宽（进入专注态）"。"拖到边缘变全屏"之类较新的能力需要在 One UI 9 上实测。
- manifest 的 application 节点声明 `android.window.PROPERTY_ACTIVITY_EMBEDDING_SPLITS_ENABLED=true`；规则在 Application 初始化时用 `RuleController` 注册（放在壳初始化之后）；`splitMode` 改变后调用 `SplitController.invalidateTopVisibleSplitAttributes()` 立即生效。

---

## 6. 三种显示模式详细设计

### 6.1 外屏（COMPACT，≈475×751dp）

外屏用于快速浏览和单手操作。它比普通手机宽约 15%、矮约 18%，纵向空间同样要省着用。

```text
+-----------------------------------+
| Status bar                        |
| Toolbar 56   [=]  Title v     [Q] |  <- 随滚动上移收起（现有行为，保持）
| Sub-tabs 48 (Hot page only)       |  <- 跟随工具栏一起收起
|-----------------------------------|
|                                   |
|   Feed, full width, 16dp margin   |
|                                   |
|                                   |
|         ( Capsule 186x56 )   (+)  |  <- 浮在内容上，向下滑动累计 24dp 后隐藏
| ===== gesture area =====          |
+-----------------------------------+
```

| 项 | 规格 |
| --- | --- |
| 导航 | 沿用现有悬浮胶囊：186×56dp，底部居中，距底 = 导航 inset + 8dp |
| 顶部栏 | 工具栏 56dp；热门页子 Tab 48dp；都随内容滚动收起（scroll + enterAlways） |
| 内容 | 满宽，沿用原 App 的边距（保证零回归；三星 Grid 建议 ≥24dp，列为已知差异）；九宫格单图约 145dp |
| 发布 FAB | 右下角，与胶囊一起隐藏（现有行为） |
| 正文页 | 沿用现有 `b6`/`b7` 单列结构；操作胶囊满宽、高 48dp，滚动时隐藏 |
| 外屏横持（≈751×475，MEDIUM 宽 / COMPACT 高） | 按 R3 改用**左侧 Rail**；工具栏随滚动收起；评论框加 `IME_FLAG_NO_EXTRACT_UI` |
| 纵向空间 | 可用高度约 707dp；目标是滚动后内容占 ≥90% |
| 侧边导航（备选） | Apple 在 iPhone Duo 外屏上把导航放在侧边；本方案默认不采用，原因见 §3.5.3 |

### 6.2 内屏横屏（EXPANDED × MEDIUM，≈933×704dp）——重点

#### 6.2.1 纵向空间预算

可用高度记为 A。任务栏默认隐藏（上滑呼出）时，A ≈ 704 − 状态栏 ≈28 − 手势条 ≈20 ≈ 656dp；如果用户把任务栏设成常驻，A 约再少 48dp（以 P0 实测为准）。

| 区域 | 现状（手机布局直接拉伸） | 目标：分栏态·左列表 | 目标：分栏态·右详情 | 目标：专注态 |
| --- | --- | --- | --- | --- |
| 顶部 | 工具栏 56 + 热门页 Tab 48 | **合并为一行 56**，随滚动收起到 0 | 详情头 56 | 通栏头 56 |
| 内容 | 余下部分 | 余下部分 | 正文 + 吸顶 Tab 48 + 评论 | 左：正文；右：Tab 48 + 评论 + 输入条 56 |
| 底部 | 胶囊 56+8 浮在内容上，并且压在任务栏和手势区上 | **无**（导航在左侧 Rail） | 操作胶囊 48，滚动时隐藏 | 右栏输入条（常驻，避开手势区） |
| **内容占 A 的比例** | 微博页约 82%，热门页约 74% | 约 91%，滚动后 100% | 约 91%（滚到评论区后约 84%） | 左约 91%，右约 75% |

**功能栏的分配原则：**

1. **导航和全局入口放在左侧 Rail**（参照 X）：宽 80dp；从上到下依次是抽屉入口 ≡ 或头像、发布按钮（FAB 并入 Rail）、微博、消息、热门三个目的地。**Rail 底部留空**，不放可点击元素，避开任务栏和手势区。
2. **顶部只保留一行（56dp）**：左边是标题或分组选择"全部微博 ▾"，右边是搜索；热门页的子 Tab 作为第二行，随滚动收起。
3. **底部不放全局导航**：底部边缘留给系统（R11）；与内容相关的操作（点赞、转发、评论）放在所属窗格内、避开手势区的位置。

#### 6.2.2 分栏比例选项（v0.3 新增，v0.4 加入均分）

| 模式 | 比例 | Fold8 横持时的实际宽度 | 适合 | 默认 |
| --- | --- | --- | --- | --- |
| **均分**（三星推荐） | 50 : 50，按窗口中线切分，与折痕重合 | 左半边（Rail + 列表约 386dp）｜ 详情约 466dp | 三星对 Z Fold 的推荐比例。每一半约等于外屏宽度，列表和正文都可以直接复用外屏布局 | ✅ |
| **详情优先**（左窄右宽） | 42 : 58，不含 Rail（W≥960 时 38 : 62） | 列表约 358dp ｜ 详情约 495dp | 主要用来读正文、看评论；与 Apple Notes 和三星 600–960 档的比例一致 | |
| **列表优先**（左宽右窄） | 58 : 42，不含 Rail（W≥960 时 62 : 38） | 列表约 495dp ｜ 详情约 358dp | 主要用来刷时间线，详情只是快速预览 | |
| 关闭分栏 | — | 时间线全宽（Rail + 限宽 640dp），点开正文整页打开 | 不习惯分栏的用户 | |

- **作用范围：** 对所有左右两栏的界面统一生效，包括列表/详情、专注态的正文/评论、私信、设置。用户只需要记住"均分""左窄右宽""左宽右窄"三种。
- **设置入口：** 设置 › 显示 › 「展开屏分栏」，副文本显示当前值；点开后可选 均分（三星推荐）/ 详情优先（左窄右宽）/ 列表优先（左宽右窄）/ 关闭。用 SharedPreferences 保存（键名建议 `fold_split_mode`，默认值 `equal`）。
- **快捷切换：** 详情头部的"⋯ › 切换分栏比例"；如果设备支持可拖动分隔条，双击分隔条按 均分 → 详情优先 → 列表优先 循环切换，拖动时吸附到这三种比例或"详情全宽"。
- **生效方式：** 不重建 Activity，立即重新计算比例（§5.4），各窗格的 delegate 按新宽度重新布局。
- **与三星建议的关系：** 默认值就是三星对 Z Fold 推荐的 50:50（§3.6.1）；两种非对称比例的数值也取自三星的比例表，作为用户可选项提供。

#### 6.2.3 浏览态（还没点开任何微博；默认均分）

```text
|<-80->|<-------- ~386dp --------->|<--------------- ~466dp ---------------->|
+------+---------------------------+-----------------------------------------+
| [=]  | All Weibo v           [Q] |                                         |
|      |---------------------------|                                         |
| (+)  | Feed item                 |        Placeholder pane                 |
|      | Feed item                 |        P2: empty state / logo           |
|*Weibo| Feed item                 |        P3: hot-search panel             |
| Msg  | Feed item                 |                                         |
| Hot  | Feed item                 |                                         |
|      | ...                       |                                         |
+------+---------------------------+-----------------------------------------+
|<------ left half ~466dp -------->|<------ right half ~466dp -------------->|
  divider on the screen midline (= fold line on Fold8)
  ===== bottom edge reserved for system (home gesture / taskbar) =====
```

- 进入内屏横屏时直接以分栏形式出现（右侧是占位栏），这样**点开微博时左栏不会重新排版、不会跳动**。
- 如果选择"关闭分栏"，或者 Activity Embedding 不可用（P1 回退），浏览态就是 Rail + 限宽时间线。

#### 6.2.4 点开微博：分栏态（左列表 ｜ 右"正文 + 评论"）

```text
Equal 50:50 (Samsung recommended, default)
|<-80->|<-------- ~386dp --------->|<--------------- ~466dp ---------------->|
+------+---------------------------+-----------------------------------------+
| [=]  | All Weibo v           [Q] | [x]  Post            [expand] [<] [...] |  56
|      |---------------------------|-----------------------------------------|
| (+)  | Feed item                 | Author . time                           |
|      |##Feed (selected)##########| Post text ...                           |
|*Weibo| Feed item                 | [ image grid ]                          |
| Msg  | Feed item                 |-----------------------------------------|
| Hot  | ...                       | Repost | Comments | Likes   (sticky 48) |
|      |                           | Comment ...                             |
|      |                           | Comment ...                             |
|      |                           |  ( Say something...     [<3]  [rt] )    |  48, above gesture inset
+------+---------------------------+-----------------------------------------+

Detail first (42:58)  |Rail| List ~358dp          | Detail ~495dp                  |
List first   (58:42)  |Rail| List ~495dp                  | Detail ~358dp          |
```

| 区域 | 规格 |
| --- | --- |
| 左栏 | 保持滚动位置；**当前打开的那条要高亮**（M3 选中态：secondaryContainer 底色，或左侧 3dp 指示条）；点其他微博时右栏原地替换 |
| 右栏头部 56dp | `×` 关闭详情、标题、**展开 ⤢**（进入专注态）、分享、⋯（包括"切换分栏比例"） |
| 右栏内容 | 宽度小于 600，按 Compact 处理，**直接复用外屏的正文布局**：正文 → 吸顶 Tab（转发/评论/赞）→ 评论列表，一列滚动 |
| 右栏操作栏 | 现有的悬浮胶囊，宽度跟随右栏（左右 16dp），向下滚动时隐藏；底边距按 R11 计算 |
| 右栏内的栈 | 点头像、话题、评论楼层都在右栏内打开；返回时先在右栏内后退 |
| 图片和视频 | 进入**全窗口**查看器（§7），返回后回到分栏 |

#### 6.2.5 点开微博：专注态（左正文 ｜ 右评论）

触发方式：右栏头部的 ⤢；把分隔条拖到"详情全宽"；或者在内屏横屏下单独打开正文（从通知、外链、分享进入），这时正文窗口自身 ≥840dp，自动切换为双栏。

```text
+-------------------------------------------------------------------------+
| [collapse]  Post                                       [<] [...]        |  56
+------------------------------------+------------------------------------+
| Author . time                      | Repost | Comments | Likes   [sort] |  48 sticky
| Post text (line width capped)      |------------------------------------|
|                                    | Comment ...                        |
| [ images / video ]                 | Comment ...                        |
|                                    | Comment ...                        |
| [ quoted / reposted card ]         | ...                                |
|                                    |------------------------------------|
| (scrolls independently)            | [Say something...]     [<3]  [rt]  |  56 docked
+------------------------------------+------------------------------------+
 Equal (default):      post ~466dp | comments ~466dp  (split on the midline = fold line)
 Detail first (42:58): post ~392dp | comments ~541dp
 List first (58:42):   post ~541dp | comments ~392dp
```

| 项 | 规格 |
| --- | --- |
| 栏宽 | 跟随分栏比例选项：均分时两栏各约 466dp，分界在屏幕中线，与折痕重合；详情优先时正文约 392dp、评论约 541dp；列表优先时正文约 541dp、评论约 392dp。任何一栏小于 340dp 时退回单列 |
| 左栏：正文 | 作者、正文（行宽上限 560dp）、图片（单图最大高度 = 栏高的 60%）、视频（16:9，置顶）、转发原文卡片；**独立滚动** |
| 右栏：评论 | Tab 48dp 吸顶；排序；评论列表独立滚动 |
| 操作区 | 悬浮胶囊改为**评论栏底部的常驻输入条**（56dp）："说点什么吧…" + 赞 + 转发；底边距按 R11 计算 |
| 快速评论编辑器 | 只在评论栏的宽度内出现，左侧正文保持可见；三星建议弹窗靠近触发位置，P2 评估改成锚定在输入条上方的小面板 |
| 键盘 | 键盘约占高度的 40–45%；`adjustResize` 只压缩评论列表 |
| 返回 | 返回或"收起"先回到分栏态，再按一次才关闭详情 |

#### 6.2.6 正文页内部结构随窗口宽度变化（所有模式通用）

| 正文窗口宽度 | 结构 | 操作栏 |
| --- | --- | --- |
| <600（外屏、分栏右栏、分屏窗口） | 单列：正文 → 吸顶 Tab → 评论 | 满宽悬浮胶囊 48dp，滚动时隐藏 |
| 600–840（内屏竖屏） | 单列，内容限宽 640dp 居中 | 胶囊限宽 640dp 居中 |
| ≥840（专注态、内屏横屏单独打开、平板） | 两栏：正文 ｜ Tab + 评论（比例跟随选项） | 评论栏底部常驻输入条 |

#### 6.2.7 其他页面

| 页面 | 布局 |
| --- | --- |
| 个人主页 | **资料头部放在侧边**（Supporting pane）：左边是头像、简介、关注数（约 320–360dp，独立滚动），右边是时间线 |
| 话题主页、超话 | 同上 |
| 消息 | 在 Rail 上选中"消息"后，左栏是消息分类和会话列表，右栏是对应列表或聊天 |
| 搜索 | 在左栏打开，搜索结果里的微博在右栏打开 |
| 设置 | 左边设置列表，右边子页面；"展开屏分栏"选项放在这里 |
| 发布 | 全窗口打开，编辑区限宽 640dp 居中；选图网格每行 6–8 张 |
| 热门 › 发现 | 热搜网格在左栏宽度下保持 2 列 |

### 6.3 内屏竖屏（MEDIUM × EXPANDED，≈704×933dp）

竖屏的特点是：放两栏太窄，单栏又太宽，但高度很充足。**v0.3 改为左侧 Rail 加单栏**：Rail 占掉 80dp 后，内容区约 624dp，正好是舒适的单列宽度；导航在横竖屏之间切换时位置不变。

```text
+------+----------------------------------+
| [=]  | Toolbar 56  All Weibo v      [Q] |  <- 常驻，不必收起
|      | Sub-tabs 48 (Hot page)           |
| (+)  |----------------------------------|
|      |                                  |
|*Weibo|  Feed, ~624dp, 24dp margins      |
| Msg  |                                  |
| Hot  |                                  |
|      |                                  |
|      |                                  |
+------+----------------------------------+
  ===== bottom edge reserved for system =====
```

| 项 | 规格 |
| --- | --- |
| 导航 | **左侧 Rail**，与内屏横屏同一个组件、同一种样式；发布按钮在 Rail 顶部 |
| 时间线 | 单列，内容区约 624dp（左右各 24dp，满足三星 Grid 要求；正文宽约 576dp），不用再额外限宽；九宫格单图约 190dp |
| 图片较多的页面 | 热门 › 发现的热搜网格改为 3 列；视频、相册类列表可以用两列 |
| 正文页 | 整页打开（宽度不到 840，不分栏）；单列限宽 640dp 居中；**带视频的微博，视频吸在顶部**（16:9，约 360dp 高），评论在下方继续滚动；操作胶囊限宽 640dp，底边距按 R11 计算 |
| 与 X 的差异 | X 在详情页仍然显示左侧导航；本项目的正文是独立的 Activity，竖屏整页打开时会盖住 Rail，返回后恢复。这是已知差异，P2 之后再评估是否改进 |
| 键盘 | 键盘约占 35% 高度；不使用全屏输入模式 |
| 个人主页 | 头部正常放在上方（高度足够），Tab 吸顶 |
| 不做的事 | 不做上下分栏；Fold8 也不支持悬停，因此不做桌面姿态的布局 |

### 6.4 其他机型与场景

| 机型或场景 | 窗口特点 | 表现（不需要专门写代码） |
| --- | --- | --- |
| Fold8 Ultra、Fold7 等近方形内屏 | 横竖都 ≥840dp | 横竖都按 EXPANDED 分栏，比例选项同样生效；**支持 Flex 模式**，可以启用 §6.5（可选） |
| Pixel Fold 类 4:3 宽内屏 | 与 Fold8 同类 | 与 Fold8 一致 |
| 国产折叠屏（荣耀、vivo、OPPO、小米） | 可能同时有厂商平行视界和 Activity Embedding | 优先使用 Activity Embedding；`easygo.json` 留给华为系；逐台实测，防止两套分栏同时生效 |
| Flip8 外屏 | 很小，支持 Flex 模式 | 按 COMPACT_SHORT 处理，只保证不崩溃、能滚动、能返回 |
| 一加 12 等直板机竖屏 | COMPACT | 与现状完全一致（零回归） |
| 直板机横屏 | EXPANDED_SHORT（宽 ≥840，高 <480） | 左侧 Rail + 单栏限宽，不分栏（最小宽度 <600） |
| 平板、三折叠（≥1200dp） | LARGE | **常驻导航抽屉**（三星建议大屏上保持完整抽屉可见）；横屏用**三栏：列表 ｜ 正文 ｜ 评论**（三星建议平板横屏用三栏）；比例选项作用于"列表 ｜ 详情"这一层 |
| 分屏 1/2、1/3、弹出窗口 | 任意尺寸 | 按窗口尺寸类重新判定；最低支持约 320×400dp |
| DeX、外接显示器 | 可以自由调整的窗口 | 同上，再加上键鼠支持（§9） |

### 6.5 折叠姿态（可选；**Fold8 不适用**）

Fold8 不支持 Flex 模式（§3.6.3），本节只用于 Fold8 Ultra、Flip8 等支持悬停的机型，优先级为 P3 可选。

| 姿态 | 触发条件 | 正文页 | 视频 | 图片查看器 |
| --- | --- | --- | --- | --- |
| 桌面姿态（TABLETOP） | 半折叠，折痕横向 | 上半屏：正文和媒体；下半屏：评论和输入条 | 上半屏视频；下半屏进度条、控件、评论 | 上半屏图片；下半屏缩略条、文字、操作 |
| 书本姿态（BOOK） | 半折叠，折痕竖向 | 按折痕分成"正文 \| 评论"（这时比例选项让位于折痕） | 左视频、右评论 | 左右双页，或左图右信息 |

遵守三星和 Google 的要求：内容在上、控件在下；按钮、输入框、对话框、弹出菜单**不跨越折痕**；折痕两侧各 24dp 内不放可点击元素（经验值）。进入和退出姿态时要有过渡动画；设置这类纯列表页面可以保持不变（三星 Flex 模式检查项）。

---

## 7. 图片与媒体查看器

### 7.1 通用规则

1. **全窗口显示**：查看器总是占满整个任务窗口，分栏时也跨过左右两栏（alwaysExpand）；黑色背景，进入时隐藏状态栏和导航栏（沉浸模式），单击切换控件显示。
2. **转场**：沿用现有的缩略图位置记录（`PA`/`Av`），用共享元素缩放进出；窗口尺寸变化后，如果原来的缩略图已经不可见，退出动画改用淡出。
3. **手势**：左右滑动翻页；双击在"适应屏幕"和"适应宽度/2 倍"之间切换；双指缩放；下拉退出；长按弹出保存、分享、复制链接。
4. **长图**：沿用 `SubsamplingScaleImageView` 的分块加载，默认适应宽度、纵向滚动。
5. **状态连续**：折叠、展开、旋转时保持当前是第几张；缩放重置为适应屏幕（`resetScaleAndCenter`）；控件的显示或隐藏状态保持不变。
6. **底部避让**：页码、缩略条等底部元素按 R11 避开手势区和任务栏。

### 7.2 各模式规格

| 项 | 外屏 | 内屏竖屏 | 内屏横屏 |
| --- | --- | --- | --- |
| 默认缩放 | 适应屏幕 | 适应屏幕（横图上下留黑，竖图基本铺满） | 适应屏幕（竖图左右留黑） |
| 长图 | 适应宽度，纵向滚动 | 适应宽度，纵向滚动 | **限宽 640dp 居中滚动**（按 933dp 全宽适应时字会过大）；双击切换到满宽 |
| 多图切换 | 页码 `3/9`（现有） | 页码 + **底部缩略条**（56dp，跟随控件显隐） | 页码 + 底部缩略条 |
| 文字信息 | 无 | **底部信息抽屉**：露出约 120dp（作者和正文前两行），上拉展开到 50% | **右侧信息栏 360dp**（点 ⓘ 开关）：作者、正文、互动数据、赞/转发/保存；P3 加入评论 |
| 双页模式（可选，P3） | — | — | 相邻两张都是竖图时，可以切换成左右两页并排 |

```text
Inner landscape, info pane on:
+---------------------------------------------------+---------------------+
| [x]                                  3/9   [i] [:]|  Author . time      |
|                                                   |  Post text ...      |
|                 Image stage (fit)                 |---------------------|
|                                                   |  [<3] [rt] [save]   |
|                                                   |  Comments (P3)      |
| [t][t][T][t][t][t]  thumbnails                    |                     |
+---------------------------------------------------+---------------------+
|<--------------------- ~573dp ------------------->|<------ 360dp ------>|
```

- 查看器的启动方法签名里有一个 `Loo00O;` 参数，需要确认它是不是微博实体，这决定了信息栏能不能直接显示正文（P1 调研项）。拿不到的话，P1 的信息栏只放操作按钮。
- 视频（`MediaPlayerActivity`）：内屏横屏时视频适应屏幕显示，控件浮在画面上，可以拉出右侧评论栏（P3）。

### 7.3 多窗口拖放（P3，Tier 1）

按三星多窗口的建议，在窗口之间双向支持拖放：

- **拖出**：查看器中长按图片，正文中选中的文本，以及链接，都可以拖到分屏里的另一个应用。使用 `View.startDragAndDrop`；图片的内容 URI 通过现有的 FileProvider `@xml/b` 提供，并授予读权限。拖动开始时给出视觉反馈：显示缩略阴影，原位置变为半透明。
- **拖入**：发布页和评论编辑器接收其他应用拖进来的图片和文本；拖动经过时高亮放置区域。

---

## 8. 状态连续性

| 场景 | 变化前 | 变化后 | 实现要点 |
| --- | --- | --- | --- |
| 外屏浏览时展开 | 时间线停在第 N 条 | 内屏横屏：Rail + 列表（仍在第 N 条）+ 占位栏 | 以第一条可见项和偏移量为锚点；Activity 不重建，只重新布局 |
| 外屏看正文时展开 | 栈：主页 → 正文 | 分栏：左侧列表**滚动到这一条并高亮**，右侧正文，评论的滚动位置不变 | Activity Embedding 在窗口变宽时自动并排；主页通过"当前打开的微博 id"定位 |
| 内屏分栏时折叠 | 左列表 + 右正文 | 外屏显示**正文**（最后的焦点），返回后回到列表 | 系统自动把两栏叠成栈 |
| 内屏专注态时折叠 | 正文 ｜ 评论 | 外屏单列正文；如果之前在看评论，就定位到评论 Tab 的同一位置 | 保存右栏的滚动锚点 |
| 内屏横屏 ↔ 竖屏 | Rail + 分栏 | Rail 不动；竖屏单栏显示正文（最后的焦点） | 符合 Apple"小调整"的原则 |
| 切换分栏比例 | 均分、详情优先、列表优先中的任意一种 | 另一种 | 两栏宽度变化，各自保持滚动锚点；不重建 Activity |
| Tab 位置 | 主页 Tab（微博/消息/热门）、热门子 Tab、正文 Tab（转发/评论/赞） | 换屏、旋转后保持不变 | 三星测试清单"Tab position same" |
| 进程被系统回收后重新进入 | 任意 | 当前 Tab、打开的微博、草稿能够恢复 | 三星测试清单"essential data saved and restored"；依赖原 App 的保存机制，P0 先记录现状 |
| 看图时折叠或展开 | 第 n 张 | 仍是第 n 张，缩放重置 | §7.1 |
| 写评论时折叠或展开 | 草稿 + 键盘 | 草稿保留，键盘重新弹出 | 验证现有的草稿机制和 `adjustResize` |
| 呼出任务栏 | 任意 | 底部控件不被遮挡，或在合理范围内被暂时盖住 | R11，P0 实测 |
| 进入或退出分屏 | 任意 | 按新的窗口尺寸重新判定模式 | 同一套判定规则 |
| 切换主题后再折叠 | — | 胶囊、Rail、分隔线、输入条都跟随正文的实际背景色 | 复用 `theme_background_color` 的判定 |

三星的"在外屏上继续使用应用"设置（上滑继续 / 始终 / 从不）会影响从内屏切到外屏的行为，三档都要验证。

---

## 9. 交互细节规范

| 主题 | 规范 |
| --- | --- |
| 触控目标 | 不小于 48dp；Rail 每项 56×56dp，选中指示器 56×32dp |
| Rail 视觉 | 与胶囊用同一套视觉：不透明的主题表面（浅色为白，深色为 `#34474E`），只有一个会移动的选中指示器；Rail 上图标和文字都常驻显示；Rail 贴满整个高度，背景与正文融为一体（参照 X）；可点击项离屏幕边缘至少 12dp，避开三星的防误触区和握持区 |
| 边距 | 宽度 ≥600 的布局（包括分栏中的每个窗格）左右边距不小于 24dp（三星 Grid 要求）；外屏沿用原 App 的边距（零回归，已知差异） |
| 挖孔与旋转 | Rail、工具栏和查看器控件在 0°、90°、180°、270° 各个方向都要读取 `displayCutout` inset，避开摄像头（外屏横持时挖孔可能落在左侧，正好与 Rail 重叠） |
| 应用栏按钮 | 每个页面的操作按钮最多 3 个（三星 App bar 要求），其余放进"⋯"；正文头部为 展开、分享、⋯ |
| **底部边缘（R11）** | 内屏底部边缘不放全局导航；固定在底部的页内控件，底边距 = max(`systemGestures`, `navigationBars`, 24dp) + 8dp；任务栏呼出后如果遮挡，就按 `tappableElement` 上移；Rail 底部不放可点击元素 |
| 分隔线 | 两栏之间用 1dp 分隔线（outlineVariant 色）；可拖动的手柄为 4×48dp，触控热区宽 24dp；双击按 均分 → 详情优先 → 列表优先 循环切换 |
| 弹窗与对话框 | **外屏**沿用 One UI 的习惯：选择和确认类对话框放在屏幕底部，信息类对话框居中。**宽度 ≥600** 时，短任务（分组切换"全部微博 ▾"、评论排序、转发、快速评论、"更多"菜单、分栏比例选择）改用锚定在触发位置的小弹窗；必须用对话框时居中显示，最大宽度 560dp，不做全宽（三星 Large screens、Dialog 页） |
| 动画 | 右栏替换、打开详情：300ms，emphasized decelerate 曲线；切换比例：250ms 宽度过渡；胶囊和 Rail 互相切换（只在折叠、展开时发生）：150ms 淡入 |
| 输入法 | 横屏评论框加 `IME_FLAG_NO_EXTRACT_UI`；`adjustResize` 只影响所在窗格 |
| 键盘和鼠标（P3） | Esc 关闭查看器或详情；← → 切换图片；Ctrl+Enter 发送；悬停高亮；右键菜单与长按菜单一致 |
| 无障碍 | Rail 的每一项声明为可选中的 Tab，并播报选中状态；大字号时 Rail 可以只显示图标，同时保留 contentDescription |
| 主题 | Rail、占位栏、分隔线、专注态输入条都使用正文的实际背景色体系，禁止单独读取系统夜间模式（遵守 CONTEXT 第 9 条） |

---

## 10. 实施路线图

### P0 实测与基础设施

| 内容 | 交付物 |
| --- | --- |
| 在 Fold8（One UI 9.0）上实测：七种窗口状态 × 任务栏隐藏/呼出下的 dp、密度和各类 inset；Activity Embedding 支持状态（`SplitController.splitSupportStatus`，可以用最小 Demo APK 测）；一加 12 竖屏、横屏、分屏、小窗下的同样数据 | 《实测记录》，追加到 CONTEXT |
| `AdaptiveWindowController` / `AdaptiveWindowState`；模式判定写成**纯函数**，方便静态测试 | `smali_classes3/.../ui/adaptive/*` |
| 修正 inset 策略：优先用真实 inset，兜底 = max(24dp, systemGestures, tappableElement) | `FloatingNavigationBarDelegate`、`FloatingStatusActionBarDelegate` 中处理 inset 的分支 |
| **验收**：各模式的日志代号正确；任务栏呼出时胶囊和操作栏不被遮挡；一加 12 竖屏零回归 | — |

### P1 单窗格自适应（三种模式都可用）

| 内容 | 主要改动点 |
| --- | --- |
| 主页：宽度 <600 用胶囊，≥600 用 Rail。Rail 是新建的 View，挂在 `b5` 的根 `acr` 下，并给 `k7` 设置起始边距；选中状态与 ViewPager 双向同步；宽度 ≥600 时隐藏 `CustomBottomBar`。FAB 移到 Rail 中；顶部栏合并为一行；时间线限宽 | `StatusActivity`、`FloatingNavigationBarDelegate`、新增 `FloatingNavigationRail` |
| 正文：`b7` 在宽度 ≥840 时切换为"正文 ｜ 评论"两栏（默认均分 50:50，跟随比例选项）。把 `pv` 移到左侧 NestedScrollView，把 `aeq` 和 `content` 移到右栏，记录原来的层级以便窄屏时还原；操作栏改为常驻输入条。`b6` 先做限宽 | `StatusDetail2Activity`、`StatusDetailActivity`、`FloatingStatusActionBarDelegate`、新增 `DetailAdaptiveDelegate` |
| 查看器：沉浸模式、缩略条、信息栏（文字和操作）、长图限宽、窗口变化后重置缩放、底部避让 | `GalleryActivity`、`Yl`、`f6` |
| 内屏竖屏：Rail + 单栏、视频吸顶 | 同上 |
| 宽度 ≥600 的通用规范：左右边距 ≥24dp；短任务改用锚定小弹窗（分组切换、评论排序、"更多"菜单、转发）；各个方向都读取挖孔 inset | 通用 delegate、各弹窗的调用点 |
| 解除 `ThemeCustomActivity`、`MusicPlayerActivity` 的竖屏锁定（三星要求支持横屏） | `AndroidManifest.xml` |
| **验收** | §11 中 P1 的用例全部通过；Activity Embedding 未接入时，内屏横屏的体验也完整 |

### P2 列表-详情分栏（Activity Embedding）和比例选项

| 内容 | 主要改动点 |
| --- | --- |
| 注入 Jetpack WindowManager（`window`、`window-java` 及其依赖）；核对与现有 `kotlin`、`androidx.core` 的版本兼容 | 新增 `smali_classes4` |
| manifest 属性；注册规则（§5.4）；`FoldPlaceholderActivity`；SplitAttributesCalculator（按 `splitMode` 计算比例，专注态时详情全宽） | `AndroidManifest.xml`、Application 初始化链、新增类 |
| **分栏比例选项**：设置项「展开屏分栏」（均分 / 详情优先 / 列表优先 / 关闭，默认均分）、详情菜单中的快捷切换、双击分隔条切换、保存选择并立即生效 | `SettingActivity`/`SettingChildActivity`、新增偏好键、Calculator |
| 主页作为左栏时的形态（Rail + 列表）、选中项高亮、记录"当前打开的微博 id" | `StatusActivity`、时间线 Adapter |
| 右栏正文头部的 × 和 ⤢；右栏自己的栈和返回 | 正文 Activity |
| 快速评论：宽度 ≥600 时改为锚定在输入条或操作栏上方的小面板（最大宽度 480dp），外屏保持现状；并且与 `convertToTranslucent` 修复兼容 | `StatusPublishActivity`、`dta.1` |
| 搜索的半透明转场 hack 在分栏中的表现 | `SearchActivity` |
| 与 `easygo.json` 共存的策略 | `assets/easygo.json`（只在确有冲突时修改） |
| **验收** | 分栏、内容替换、两种比例、专注态、折叠展开的连续性、返回栈、查看器全窗口 |

### P3 增强（全部为可选）

- 占位栏换成热搜面板（复用 `HotSearchActivity` 的数据或 Fragment）。
- 查看器信息栏加入评论；双页模式；多窗口双向拖放（拖出图片、文本、链接，拖入发布页和评论编辑器，见 §7.3）。
- 键盘快捷键和鼠标悬停；宽度 ≥1200 时使用常驻导航抽屉（显示分组列表），平板横屏使用三栏。
- 只在支持悬停的机型上（Fold8 Ultra、Flip8）：用 `WindowInfoTracker` 接入姿态（§6.5）。

### 新增静态回归脚本（沿用 `scripts/test_*.sh` 的写法）

| 脚本 | 检查内容 |
| --- | --- |
| `test_adaptive_window_mode.sh` | 判定阈值（600 / 840 / 1200 / 480）；宽度 ≥600 时用 Rail；没有机型或型号字符串的判断；没有直接读取系统夜间模式 |
| `test_main_navigation_rail.sh` | Rail 与胶囊使用同一个主题来源；宽度 ≥600 时胶囊为 GONE；FAB 已迁移；Rail 底部没有可点击元素 |
| `test_split_ratio_modes.sh` | `fold_split_mode` 有四个取值，默认值为 `equal`；比例常量为 0.5 / 0.42 / 0.58（≥960 时为 0.38 / 0.62）；窗格小于 340dp 时回退；切换时调用 invalidate |
| `test_detail_two_pane.sh` | `b7` 的控件 ID `pv`、`aeq`、`content`、`zq` 都保留；进入和退出两栏时还原原来的层级 |
| `test_gallery_adaptive.sh` | 查看器的全窗口规则；调用了缩放重置；缩略条和信息栏的开关 |
| `test_activity_embedding_rules.sh` | manifest 属性；规则覆盖 §5.4 列出的 Activity；`:tools` 进程的页面设为 alwaysExpand |
| `test_insets_taskbar.sh` | 兜底取 max(24dp, systemGestures, tappableElement)；不覆盖真实 inset |

---

## 11. 测试与验收矩阵

### 11.1 测试设备

#### 主力折叠测试机：Samsung Galaxy Z Fold8（承担所有折叠相关功能的验证）

| 项 | 内容 |
| --- | --- |
| 系统 | **One UI 9.0**（基于 Android 17） |
| 型号 | 待填写（设置 › 关于手机 › 型号名称） |
| 外屏 | 5.5"，1248×1972，10:16，120Hz |
| 内屏 | 7.6"，2448×1848（展开后默认横向），4:3，120Hz |
| 处理器 | Snapdragon 8 Elite Gen 5 for Galaxy |
| 折叠特性 | **不支持 Flex 模式（悬停）**；内屏任务栏默认从底部上滑呼出；支持最多 3 个分屏窗口和弹出窗口 |
| 测试职责 | 外屏、内屏横屏、内屏竖屏三种模式；开合连续性；任务栏避让；分屏和弹出窗口；Activity Embedding 与比例选项；主题同步；冷启动 |

Fold8 需要覆盖的配置组合：

| 维度 | 取值 |
| --- | --- |
| 导航方式 | 手势；按钮（按钮位置分别设为 左 / 右 / 居中） |
| 任务栏 | 开启（默认，上滑呼出）；开启并呼出时；关闭 |
| 显示缩放 | 默认；最大 |
| 字体大小 | 默认；最大 |
| 深色模式 | 关；开；使用中实时切换 |
| 在外屏继续使用应用 | 上滑继续；始终；从不 |
| 多窗口 | 1/2 分屏；1/3 分屏；弹出窗口 |
| 分栏比例选项（P2） | 均分（默认）；详情优先；列表优先；关闭 |

#### 常规手机测试机：OnePlus 12（Compact 基线和零回归）

| 项 | 内容 |
| --- | --- |
| 系统 | **ColorOS 16.0.10**（基于 Android 16） |
| 型号 | 待填写（设置 › 关于本机；国行版一般为 PJD110） |
| 屏幕 | 6.82"，3168×1440（QHD+），LTPO，120Hz；"屏幕分辨率"档位会影响 dp，记录实测值 |
| 处理器 | Snapdragon 8 Gen 3 |
| 测试职责 | ① 竖屏 COMPACT 零回归：现有悬浮胶囊、正文操作栏、主题同步、搜索转场、快速评论、热搜透明导航、冷启动闪屏等全部验收项保持不变；② 横屏 EXPANDED_SHORT：Rail + 单栏、不分栏；③ ColorOS 分屏和小窗下的模式判定；④ 手势导航和三键导航 |

#### 辅助环境

| 环境 | 用途 |
| --- | --- |
| Xiaomi 24129PN74C（Android 16，历史验证机） | 已有补丁的验证基线，抽查回归 |
| Android Studio `Foldable (4:3 inner display)` 模拟器 | 与 Fold8 同类，没有真机时用于开发调试 |
| Android Studio `Foldable (1:1 inner display)` 模拟器 | Fold7、Fold8 Ultra 类；可以模拟半折叠（用于 §6.5 可选项） |
| Samsung Remote Test Lab | 补测 Fold8 Ultra、Flip8、平板 |

### 11.2 验收用例（按阶段）

| # | 阶段 | 设备 | 用例 | 预期 |
| --- | --- | --- | --- | --- |
| 1 | P0 | Fold8 | 外屏、外屏横持、内屏横、内屏竖、1/2 分屏、1/3 分屏、弹出窗口 | 模式代号分别为 COMPACT / MEDIUM / EXPANDED / MEDIUM / 按宽度判定 / 按宽度判定 / 按宽度判定 |
| 2 | P0 | Fold8 | 内屏呼出任务栏；任务栏设为常驻；按钮导航 | 底部控件在手势区和任务栏上方 8dp，不重叠 |
| 3 | P0 | 一加 12 | 竖屏、横屏、分屏、小窗 | 代号分别为 COMPACT / EXPANDED_SHORT / 按宽度判定 / 按宽度判定 |
| 4 | P1 | Fold8 | 从外屏展开到内屏横屏 | 胶囊消失，左侧出现 Rail；时间线位置不变；没有闪烁 |
| 5 | P1 | Fold8 | 内屏横屏 ↔ 竖屏旋转 | Rail 位置和选中项不变；内容重新排版 |
| 6 | P1 | Fold8 | 点 Rail 的三项、左右滑动 ViewPager | Rail 和页面双向同步；只有一个指示器 |
| 7 | P1 | Fold8 | 内屏横屏打开正文（没有分栏时的回退） | 正文和评论两栏，各自独立滚动；底部常驻输入条 |
| 8 | P1 | Fold8 | 内屏竖屏浏览并打开正文 | Rail + 单栏；正文整页打开并限宽 640dp；视频吸顶 |
| 9 | P1 | Fold8 | 两栏正文旋转到竖屏 | 还原成单列；控件 ID 和监听都正常（赞、转发、评论可用） |
| 10 | P1 | Fold8 | 三种模式下查看九宫格和长图 | 全窗口显示；长图限宽规则正确；缩略条和信息栏可以开关 |
| 11 | P1 | Fold8 | 看图时折叠或展开 | 张数不变，缩放重置，退出转场正常或回退为淡出 |
| 12 | P1 | 一加 12 | 全部现有验收项（README 和验收清单） | 与改动前完全一致 |
| 13 | P2 | Fold8 | 内屏横屏的浏览态 | 左边列表 + 右边占位，默认均分 50:50，分界在屏幕中线 |
| 14 | P2 | Fold8 | 在设置中依次切换 均分 → 详情优先 → 列表优先 → 关闭 | 立即生效，不重建页面；两栏各自保持滚动锚点；关闭后列表占满宽度 |
| 15 | P2 | Fold8 | 在详情菜单中切换比例、双击分隔条、拖动分隔条 | 吸附到三种比例之一或详情全宽；选择会被保存 |
| 16 | P2 | Fold8 | 连续点开三条不同的微博 | 右栏原地替换；左栏高亮跟着变；返回栈不累积 |
| 17 | P2 | Fold8 | 在右栏点头像进个人主页，再返回 | 在右栏内打开和返回 |
| 18 | P2 | Fold8 | 点 ⤢ 进入专注态 | 正文和评论两栏，比例跟随当前选项；收起后回到分栏态 |
| 19 | P2 | Fold8 | 分栏时折叠；在外屏打开正文后展开 | 外屏显示正文；展开后自动并排，左栏定位到这一条 |
| 20 | P2 | Fold8 | 分栏时打开图片、快速评论、搜索、网页链接 | 查看器全窗口；评论编辑器只在右栏范围内、不出现黑屏；搜索在左栏、没有黑帧；网页全窗口打开且不崩溃 |
| 21 | 全部 | 两台 | 浅色和深色实时切换（各模式下、分栏中） | 胶囊、Rail、分隔线、输入条都与正文背景同步 |
| 22 | 全部 | 两台 | 冷启动（Fold8 外屏和内屏分别测） | 闪屏主题正确；首帧就是对应模式的布局 |
| 23 | 全部 | 两台 | TalkBack、最大字号 | Rail 项可以朗读、可以选中；布局不溢出 |
| 24 | P3 | RTL：Ultra / Flip8 | 半折叠时查看正文、视频、图片（可选） | 内容在上、控件在下，不跨越折痕 |
| 25 | P1 | Fold8 | 切换主页 Tab、热门子 Tab、正文 Tab 后折叠、展开或旋转 | Tab 位置保持不变 |
| 26 | 全部 | 两台 | 开启"不保留活动"，或让应用在后台被回收后重新进入 | 当前 Tab、打开的微博、草稿能够恢复；先记录原 App 的现状 |
| 27 | P1 | Fold8 | 写评论时折叠或展开 | 草稿和键盘都保留 |
| 28 | P1 | Fold8 | 外屏横持（挖孔在侧边）；内屏四个方向 | Rail、工具栏和查看器控件都避开挖孔 |
| 29 | P1 | Fold8 | 宽度 ≥600 时打开分组切换、排序、"更多"菜单、转发 | 小弹窗出现在触发位置附近，不全宽 |
| 30 | P3 | Fold8 | 分屏时把图片、文本、链接拖出，以及从其他应用拖入 | 有拖动反馈和放置高亮，双方都能接收 |

### 11.3 三星官方测试清单对照

三星 Galaxy Z 开发者专区的 Testing 页给出了官方检查项，与本文用例的对应关系如下：

| 三星检查项 | 对应用例 |
| --- | --- |
| 优化布局 Q1：按宽度、比例、尺寸自适应 | #1、#3、#4、#5 |
| 优化布局 Q2：每块屏幕使用正确的模板（外屏 / 主屏） | #4、#8 |
| 优化布局 Q3：铺满屏幕 | #4、风险 R-8 |
| 应用连续性 Q1：换屏后铺满屏幕 | #4、#19 |
| 应用连续性 Q2：Tab 位置不变 | #25 |
| 应用连续性 Q3：滚动位置不变 | #4、#19 |
| 应用连续性 Q4：键盘和已输入的文本不变 | #27 |
| 应用连续性 Q5：重启后关键数据能恢复 | #26 |
| 多窗口 Q1：多窗口和可调尺寸在尺寸变化时正常工作 | #1、#20、#30 |
| Flex 模式 Q1：布局随姿态变化 | #24（只适用于 Ultra / Flip8；Fold8 不支持） |

---

## 12. 风险与待确认事项

| ID | 风险或问题 | 影响 | 应对 |
| --- | --- | --- | --- |
| R-1 | Fold8 的实际密度和任务栏 inset 未知（本文中的 dp 都是估算） | 阈值和空间预算有偏差 | P0 实测后回填 §2 |
| R-2 | One UI 9 对 targetSdk 29 的应用是否支持 Activity Embedding | 决定 P2 是否可行 | P2 开始前用最小 Demo 验证；不支持时以 P1 作为最终形态，比例选项只作用于专注态 |
| R-3 | 加壳 Application 与新增 dex 的加载顺序 | 启动崩溃 | 规则注册放在壳初始化之后；新类放进 `smali_classes4`；做冷启动回归 |
| R-4 | 半透明 hack（搜索转场、快速评论 `convertToTranslucent`）在 TaskFragment 中的表现 | 黑帧或遮挡问题复发 | 用例 20 重点回归 |
| R-5 | `:tools` 进程的页面无法共享分栏规则 | 分栏错位 | 统一设为 alwaysExpand |
| R-6 | `b6`（RecyclerView 头部模式）拆成两栏的成本高 | 两种正文模式的体验不一致 | 决策 D6 |
| R-7 | 改变 Fragment 容器（`content`）的父布局后，Fragment 是否还保持 attach | 切换两栏时评论列表丢失 | P1 先做技术验证；不行就改为"左侧放正文快照，右侧保留原结构" |
| R-8 | 竖屏锁定的 Activity 在内屏被加黑边 | 违反三星"铺满屏幕、支持横屏"的要求 | P1 解除 `ThemeCustomActivity`、`MusicPlayerActivity` 的锁定；`UCropActivity` 是第三方组件，暂时接受 |
| R-9 | 华为、荣耀的平行视界与 Activity Embedding 同时生效 | 两套分栏叠加 | 国产机逐台验证；必要时按 `splitSupportStatus` 二选一 |
| R-10 | Fold8 Ultra 的规格来自媒体报道；Apple Duo 规范没有给出尺寸数值 | 参考有偏差 | 以实机为准，只借鉴原则 |
| R-11 | 签名链 | 无法覆盖升级 | 继续使用 `signing/` 下的同一个 keystore |
| R-12 | 平板等没有折痕的大屏上，三星表格推荐 42/58（<960）或 38/62（≥960），本方案默认仍然是均分 50:50 | 平板上的默认比例与三星表格不一致 | 平板不是主力目标，用户可以改选"详情优先"；如需完全遵循，可在 P2 把默认值改为"有折痕用 50:50，没有折痕用三星表格值" |
| R-13 | 三星开发者文档没有任务栏的开发指引；One UI 9 任务栏的细节主要来自媒体报道和实机观察 | 底部避让规则可能不准确 | P0 实测任务栏呼出前后的 inset，以实测结果为准 |
| R-14 | ColorOS 16 的分屏、小窗、手势实现与 AOSP 有差异 | 一加 12 上的模式判定或 inset 异常 | 用例 3、12 覆盖 |
| R-15 | 底部导航与 One UI 惯例不同（选中项带图标、可以左右滑动切 Tab），也没有采用 One UI 的大标题应用栏；外屏边距没有改为 24dp | 与三星组件规范不一致 | 保留原 App 和现有补丁的行为，列为已知差异（§3.6.4 S23、S26、S27） |

---

## 13. 术语

| 术语 | 含义 |
| --- | --- |
| 窗口尺寸类 | Google 按窗口宽高划分的断点：Compact / Medium / Expanded / Large / Extra-large |
| Rail（侧边导航栏） | 位于屏幕左侧的竖向导航，大屏上取代底部导航（参照 X） |
| 列表-详情 | 左边列表、右边详情；窄屏时两者叠成栈 |
| Supporting pane（辅助窗格） | 主内容旁边的辅助区域，例如左正文右评论、左图右信息 |
| 专注态 | 详情占满整个窗口，并在内部分成"正文 ｜ 评论"的状态 |
| 分栏比例选项 | 均分 50:50（三星推荐，默认）/ 详情优先（左窄右宽）/ 列表优先（左宽右窄）/ 关闭 |
| 占位栏 | 分栏后还没有选中内容时，右栏显示的内容 |
| 任务栏 | One UI 内屏上从底部上滑呼出的、类似平板的应用栏 |
| Activity Embedding | Jetpack WindowManager 提供的、让两个 Activity 并排显示的机制 |
| Flex 模式 / 悬停 | 半折叠时上下（或左右）分区的使用方式；Fold8 不支持 |

---

## 14. 参考资料

**Google / Android**
- [Use window size classes（尺寸类断点）](https://developer.android.com/develop/ui/views/layout/use-window-size-classes)
- [Learn about foldables（姿态、连续性、4:3 与 1:1 内屏）](https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/learn-about-foldables)
- [Activity embedding](https://developer.android.com/develop/ui/views/layout/activity-embedding)
- [Codelab: List-detail with activity embedding](https://developer.android.com/codelabs/large-screens/activity-embedding)
- [Design for large screens](https://developer.android.com/design/ui/large-screens)
- [Design an adaptive layout with Material Design（Codelab）](https://developer.android.com/codelabs/adaptive-material-guidance)
- [Adaptive app quality guidelines](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality)
- [Jetpack WindowManager 1.5 稳定版（Large/XL 断点）](https://developer.android.com/blog/posts/jetpack-window-manager-1-5-is-stable)

**Samsung**
- 【官方】[One UI: Designing for large screens（导航、分栏比例、Z Fold 竖屏 Rail）](https://developer.samsung.com/one-ui/largescreen-and-foldable/intro.html)
- 【官方】[One UI: Layout design for large screens](https://developer.samsung.com/one-ui/largescreen-and-foldable/large_screen_layout.html)
- 【官方】[One UI: Designing for foldables（Flex 模式、铺满、横屏）](https://developer.samsung.com/one-ui/largescreen-and-foldable/designing_for_foldable.html)
- 【官方】[Galaxy Z: App Continuity](https://developer.samsung.com/galaxy-z/app-continuity.html)
- 【官方】[Galaxy Z: Multi Window](https://developer.samsung.com/galaxy-z/multi-window.html)
- 【官方】[Galaxy Z: Flex Mode](https://developer.samsung.com/galaxy-z/flex-mode.html)
- 【官方】[Galaxy Z: UX and UI Considerations](https://developer.samsung.com/galaxy-z/ux-and-ui-considerations.html)
- 【官方】[Galaxy Z: Testing](https://developer.samsung.com/galaxy-z/testing.html)
- 【官方】[One UI: Basic layout](https://developer.samsung.com/one-ui/layout/basic.html)
- 【官方】[One UI: Grid system](https://developer.samsung.com/one-ui/layout/grid.html)
- 【官方】[One UI: App bar](https://developer.samsung.com/one-ui/comp/app-bar.html)
- 【官方】[One UI: Bottom navigation](https://developer.samsung.com/one-ui/comp/bottom-navigation.html)
- 【官方】[One UI: Dialog](https://developer.samsung.com/one-ui/comp/dialog.html)
- 【官方】[支持页：如何查看 Galaxy 导航栏（与任务栏共存的位置规则）](https://www.samsung.com/latin_en/support/mobile-devices/how-can-i-see-the-navigation-bar-on-my-galaxy-device/)
- 【官方】[支持页：Galaxy Z Fold5 任务栏](https://www.samsung.com/uk/support/mobile-devices/how-to-use-the-taskbar-on-galaxy-z-fold5/)
- 【官方】[Galaxy Z Fold8 产品页](https://www.samsung.com/us/smartphones/galaxy-z-fold8/)
- 【媒体】[SamMobile：Fold8 的 One UI 9 任务栏](https://www.sammobile.com/opinion/i-cant-stand-one-ui-feature-galaxy-z-fold-users-love/)
- 【媒体】[SamMobile：Fold8 不支持 Flex 模式](https://www.sammobile.com/news/samsung-galaxy-z-fold-8-flex-mode-support/)
- 【媒体】[Android Authority：Fold8 缺少 Flex 模式](https://www.androidauthority.com/galaxy-z-fold-8-drops-flex-mode-3690348/)
- 【媒体】[Android Authority：Galaxy Z Fold 8 发布与规格](https://www.androidauthority.com/samsung-galaxy-z-fold-8-3688636/)

**Apple**
- [HIG: Designing for iPhone Duo](https://developer.apple.com/design/human-interface-guidelines/designing-for-iphone-duo)
- [Apple Newsroom：Apple unveils iPhone Duo](https://www.apple.com/newsroom/2026/09/apple-unveils-iphone-duo/)
- [HIG: Layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- [HIG: Split views](https://developer.apple.com/design/human-interface-guidelines/split-views)
- [HIG: Sidebars](https://developer.apple.com/design/human-interface-guidelines/sidebars)
- [MacRumors：iOS 27 的可调尺寸要求（WWDC26）](https://www.macrumors.com/2026/06/08/ios-27-hints-at-foldable-iphone-with-app-resizability-push/)
