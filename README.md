

# Share Floating Navigation

面向 Share 3.9.6 Android 客户端的 APK 级 UI 修补项目。在保留原有页面、ViewPager、发布流程、登录、网络层与 native 库行为的前提下，为主界面加入悬浮胶囊底栏，并修复新版 Android 上的主题同步、搜索转场和手势导航区域显示问题。

> 这是非官方修改项目，与 Share 原作者及相关平台无隶属或合作关系。请在确认来源、签名和适用风险后自行安装。

## 悬浮导航基线预览

| 微博 | 消息 | 热门 |
| --- | --- | --- |
| ![微博页面](docs/images/readme/main-final.png) | ![消息页面](docs/images/readme/message-tab.png) | ![热门页面](docs/images/readme/hot-tab.png) |

| 滚动时显示 | 向下浏览后隐藏 |
| --- | --- |
| ![悬浮底栏显示状态](docs/images/readme/scroll-shown.png) | ![悬浮底栏隐藏状态](docs/images/readme/scroll-hidden.png) |

| 正文操作栏显示 | 向下浏览后隐藏 |
| --- | --- |
| ![正文悬浮操作栏](docs/images/readme/status-action-shown.png) | ![正文操作栏隐藏状态](docs/images/readme/status-action-hidden.png) |

## 悬浮导航基线的主要改动

- 将原底栏改为居中的悬浮胶囊，保留“微博 / 消息 / 热门”三个入口。
- 选中项显示图标与文字，使用唯一的移动指示器完成切换动画。
- 向下浏览累计超过 24dp 后隐藏底栏，反向手势立即恢复；程序滚动不会误触发。
- 分别处理滚动和输入法隐藏状态，并让底栏与发布按钮避开手势导航区域。
- 根据正文实际使用的主题背景同步底栏明暗，支持冷启动和运行中浅色 / 深色切换。
- 将微博正文页的评论、点赞和转发操作栏改为悬浮胶囊，并沿用向下隐藏、反向恢复和手势安全区规则。
- 修复 Android 16 上主页面进入搜索时短暂出现黑帧的问题。
- 修复 Android 16 上发表评论时编辑器上方显示黑屏的问题。
- 让微博热搜正文延伸至透明手势导航区域，消除底部独立色带。
- 保留“热门 > 发现”的微博热搜内容，移除人物 / 直播入口和图片推荐卡。

## 下载与安装

折叠屏 rc.13 已签名，下载 [Share-3.9.6-foldable.1-rc.13.apk](output/release/Share-3.9.6-foldable.1-rc.13.apk)。rc.13 修复了 rc.11 / rc.12 真机反馈（R07 第 32–41 项）：

- 详情页：「说点什么吧」胶囊恢复磨砂；左栏整栏都能拖动；竖屏转横屏后，评论区不再一滑就刷新；进出分栏后不再出现黑块。
- 播放器分栏：退出分栏后画面恢复全屏，不再冻在左栏大小；右下角胶囊不再带一条视频边。
- 播放器交互：「详情」改成圆形图标按钮，分栏时变成「全屏」按钮；新增双指捏合打开详情、张开回到全屏的手势。

审核与签名记录见 rc.13 交付报告，真机验收步骤见 rc.13 验收清单（本地 `review/R07/reports/`，不进仓库）。

折叠屏 rc.12 已签名，下载 [Share-3.9.6-foldable.1-rc.12.apk](output/release/Share-3.9.6-foldable.1-rc.12.apk)。rc.12 修复 rc.11 点开视频就崩溃的问题（R07 第 34 项：播放页误重写了父类的 `final` 方法），其余内容和 rc.11 相同。审核与签名记录见 rc.12 交付报告，真机验收步骤见 rc.12 验收清单（本地 `review/R06/reports/`，不进仓库）。

rc.11 升级视频播放器（R06 第 31 项），并修复悬浮窗锁屏幕方向（第 28 项）：
- **播放页**：打开视频默认只有画面，单击才显示界面，播放中 3 秒后自动隐藏；横竖屏两套新布局，显示作者、正文和「赞」「详情」两个胶囊；跟随手机方向，不再有全屏按钮；播放结束停在最后一帧。
- **磨砂**：按钮和胶囊透出模糊后的视频画面；「折叠屏设置」里可以关掉「播放器磨砂效果」，关掉后是深色半透明。
- **更多菜单**：右上「更多」改成弹出菜单，倍速、静音、画质、保存视频、复制链接、悬浮窗、锁定屏幕、查看微博详情都在里面。
- **悬浮窗**：圆角小窗，左上回到视频、右上关闭；按住拖动、右下角缩放、双击暂停，记住位置和大小；开着悬浮窗不再锁屏幕方向，点别的视频会正常打开播放页。
- **详情分栏**：内屏横屏点「详情」时视频在左、详情在右（58 : 42），视频不停；竖屏和外屏正常打开详情页。

rc.11 删除了 rc.9 起的临时冷启动计时日志。rc.10 没有单独装机，和 rc.11 一起验收。审核与签名记录见 rc.11 交付报告（本地 `review/R06/reports/`，不进仓库）。真机验收步骤见 rc.11 验收清单（本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.验收清单.md`，不进仓库，已并入 rc.10 的验收项）。

rc.10 修复 rc.9 的真机反馈（R06 第 24–27、30 项）：
- **左栏头像**：冷启动后侧栏头像直接显示真实头像，不再发白。
- **首页冷启动**：开着「打开应用后自动刷新微博」时，先显示上次的缓存列表，同时在顶部静默刷新，不再全屏转圈等网络。
- **详情分栏**：评论区的单图按评论栏宽度显示，不再被截断；左栏正文在留白和短内容处也能拖到底，「说点什么吧」胶囊下面不再露出白条。

rc.10 仍带临时的冷启动计时日志（logcat 标签 `ShareFold`，不含账号和完整网址），rc.11 删除。视频播放器升级和悬浮窗方向（第 28、31 项）在 rc.11。审核与签名记录见 rc.10 交付报告（本地 `review/R06/reports/`，不进仓库）。真机验收步骤见 rc.10 验收清单（本地 `review/R06/reports/Share-3.9.6-foldable.1-rc.10.验收清单.md`，不进仓库）。

rc.9 修复 rc.8 的真机反馈（R05 第 12–23 项）：
- **磨砂**：顶栏、底部胶囊和分组菜单的磨砂不再轻易自动关闭，玻璃更透；详情「说点什么吧」胶囊和发评论面板加了颜色稍深的磨砂。
- **分组菜单**：上面两个角改成直角贴住顶栏，开关时整张卡片一起滑动。
- **二级页面**：顶栏改成和首页同一底色；搜索页不再整页蓝色。
- **详情页**：分栏去掉拖动条，改为一条细线；分栏按钮和「刷新试试」统一配色。
- **内屏左栏**：头像挪到底部。
- **设置与弹窗**：设置首页隐藏「分享」「Share高级版」；不再弹出启动检查更新、升级说明和用户手册提示，抽屉也不再显示「开通高级版」推广条。
- **关于页**：只留「检查更新」（打开本项目 Releases）和「版本号」（显示完整构建版本）。
- **精简**：去掉投屏并删除乐播投屏 SDK，APK 小约 0.45 MB；去掉浏览历史的免费次数提示，以及「更多」里的「和阿鸡一起发财」；「微博样式」页隐藏两项卡片设置。

rc.9 起带有临时的冷启动计时日志，rc.11 删除。审核与签名记录见 rc.9 交付报告（本地 `review/R05/reports/`，不进仓库）。真机验收步骤见 rc.9 验收清单（本地 `review/R05/reports/Share-3.9.6-foldable.1-rc.9.验收清单.md`，不进仓库）。

rc.8 是 rc.7 的返修包：抽屉右侧圆角外不再露出浅色直角；转发块改成 X 式引用框（底色同卡片、细描边、12dp 圆角），块内文字仍对齐正文。rc.7 修复 rc.6 的真机反馈：信息流九宫格和超话标签不再在滑动或开合后越出正文边线，转发块对齐正文并加上圆角引用背景；分组菜单的玻璃卡片不再透明，分组名可显示 3–5 个字；详情页评论标签等分靠左、切换时不动，「说点什么吧」在评论栏展开时打开输入页，胶囊宽度随比例即时更新；看图缩略条每张都有缩略图并跟随当前张；手动切换深浅色会关掉「夜间模式跟随系统」，重启后保持手动选择；设置占位页补上顶栏色块，抽屉圆角去掉亮边。审核与签名记录见 rc.7、rc.8 交付报告（本地 `review/R04/reports/`，不进仓库），真机验收步骤见 rc.8 验收清单（本地 `review/R04/reports/Share-3.9.6-foldable.1-rc.8.验收清单.md`，不进仓库）。

悬浮导航基线：[下载 Share_floating_navigation_ui_fixed.apk](https://github.com/Zelayan/share/releases/download/v3.9.6-floating-navigation.3/Share_floating_navigation_ui_fixed.apk)（[Release 说明](https://github.com/Zelayan/share/releases/tag/v3.9.6-floating-navigation.3)）

| 项目 | 值 |
| --- | --- |
| 包名 | `com.hengye.share` |
| 版本 | `3.9.6`（versionCode `925`） |
| Android SDK | minSdk `21`，targetSdk `29` |
| APK SHA-256 | `f423fa85e1038bcea48531db8714180b05199989611d079f63bbf8912a1094ef` |
| 签名 | APK Signature Scheme v1 / v2 / v3 |

该 APK 使用独立证书签名，不是原版 Share 的发布签名。设备上如果已安装同包名但签名不同的版本，需要先卸载原应用再安装；卸载会清除应用本地数据，请提前备份。后续覆盖升级必须继续使用相同证书。

可在本地核对文件摘要：

```sh
shasum -a 256 output/release/Share_floating_navigation_ui_fixed.apk
```

## 构建

需要准备：

- Java Runtime / JDK
- Android SDK Build Tools 36.0.0，或通过 `BUILD_TOOLS_DIR` 指定其他包含 `zipalign`、`apksigner` 的版本
- 与已安装版本一致的签名 keystore

仓库已包含 apktool 2.9.3 和统一构建脚本。将签名材料放在 `signing/` 后，通过环境变量传入密码和本次的项目版本号：

```sh
export ANDROID_SDK_ROOT=/path/to/android-sdk
export SHARE_KEYSTORE_PASSWORD='your-keystore-password'
export SHARE_BUILD_VERSION=foldable.1-rc.4
scripts/build_signed.sh
```

也可以设置 `BUILD_TOOLS_DIR`，直接指定 Android Build Tools 目录。脚本会依次完成 apktool 重建、zipalign、v1 / v2 / v3 签名验证和 SHA-256 输出，产物输出到 `output/release/Share-<版本>-<SHARE_BUILD_VERSION>.apk`，同名文件已存在时脚本会拒绝覆盖。打包前，脚本会把 `<版本>-<SHARE_BUILD_VERSION>` 写进 `decoded/share_full/assets/foldable_version.txt`，关于页「版本号」显示的就是这一行。普通打包会直接带入已编译的 `classes4.dex`。如修改 `adaptive/` 下的 Java 源码，先使用 JDK 21 运行以下命令重新生成该 dex。脚本从 Gradle 缓存读取列出的固定版本，也可用 `-LibraryDirectory` 传入对应的 JAR 目录。

```powershell
./scripts/build_adaptive_dex.ps1 -AndroidJar "$env:ANDROID_SDK_ROOT/platforms/android-37.0/android.jar" -R8Jar "$env:ANDROID_SDK_ROOT/build-tools/36.0.0/lib/d8.jar"
```

## 回归检查

以下静态测试覆盖本项目新增的主题判断、微博热搜手势区域、热门页清理逻辑及热搜结果页操作栏：

```sh
scripts/test_theme_detection.sh
scripts/test_hot_search_navigation.sh
scripts/test_hot_page_cleanup.sh
scripts/test_status_action_bar.sh
scripts/test_search_result_action_bar.sh
```

悬浮导航基线 APK 已在 Xiaomi `24129PN74C` 上完成主要真机验证：Android 16 / API 36、1200 x 2670、520dpi、手势导航模式。已验证三页切换、主底栏与正文操作栏滚动显隐、浅色 / 深色主题同步、透明手势区域、搜索转场、评论编辑器透明转换、热门页清理，以及 APK 对齐和 v1 / v2 / v3 签名。

尚未完整覆盖三键导航、输入法开关、屏幕旋转、大字体和 TalkBack；其他设备与系统版本可能存在兼容性差异。完整步骤见[验收清单](output/release/Share_floating_navigation_验收清单.md)。

## 仓库结构

```text
.
├── AGENTS.md                 # 给 Codex 等编码代理的入口说明
├── README.md / CONTEXT.md / CHANGELOG.md
├── docs/                     # 设计文档、版本规则、图片
│   ├── FOLDABLE_ADAPTATION.md
│   ├── VERSIONING.md
│   ├── CODEX_WORKFLOW.md     # 教程：让 Claude 监制 Codex 工作
│   └── images/               # readme/ 截图、reference/ 参考图（只在本地，不进 Git）
├── review/                   # 本地审核材料，不进仓库：每轮一个 R{NN}/ 文件夹
│                             # （真机反馈、总结、修改指示、报告、日志、截图），tools/ 放审核脚本
├── output/release/           # APK（不进仓库，正式包走 GitHub Release）
├── signing/                  # keystore 与签名说明（只在本机，不进仓库）
├── adaptive/                 # 折叠屏适配 Java 源码（编译为 classes4.dex）
├── decoded/share_full/       # apktool 解包后的可重建工程
├── scripts/                  # 构建与回归检查脚本
├── original/                 # 原始 APK 基线
└── tools/apktool.jar         # apktool 2.9.3
```

继续修改前请先阅读[项目上下文](CONTEXT.md)和[变更记录](CHANGELOG.md)，避免破坏原有业务逻辑、签名升级链或已验证的兼容性修复。

## 致谢 / 许可

导航图标采用 Google Material Symbols Rounded，字重 400，包含描线和实心两版，依 Apache License 2.0 使用。[图标来源](https://github.com/google/material-design-icons/tree/master/symbols/web) · [许可证](https://www.apache.org/licenses/LICENSE-2.0) · [仓库中的 SVG 来源记录](adaptive/icons/SOURCE.md)

## 免责声明

本仓库仅用于技术研究与个人设备兼容性调整，不提供原项目官方支持。使用者应自行确认 APK、账号、数据和平台规则相关风险，并遵守适用的法律法规及服务条款。

本仓库当前未附加开源许可证；公开可见不等于授予复制、修改或再分发权利。
