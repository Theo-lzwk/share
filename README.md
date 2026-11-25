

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

**4.0.0** 是折叠屏与大屏适配的第一个正式版：内容和 rc.13 相同（汇总 rc.2–rc.13 的全部改动），并换了新的签名证书。到本项目的 [Releases](../../releases) 下载 `Share-4.0.0.apk`。

- **首页**：按窗口宽度切换导航，外屏是玻璃胶囊或 X 式通栏，内屏是左侧 Rail；信息流全宽，顶栏和底栏是磨砂玻璃，分组菜单是网格卡片。
- **信息流**：头像独占一列，图片按栏宽排版，转发块是 X 式引用框。
- **详情页**：内屏横屏时正文和评论分两栏，比例可调、可收起；「说点什么吧」胶囊和发评论面板是磨砂的。
- **图库**：开合屏时保留缩放位置，长图默认铺满宽度，下面有缩略条。
- **设置、私信**：内屏分栏显示；设置里有「折叠屏与大屏」分类，屏幕方向可选「跟随系统」。
- **视频播放器**：新的界面默认隐藏，按钮透出视频的模糊；新的更多菜单、悬浮窗；内屏可以左边看视频、右边看微博详情，双指捏合进入、张开回到全屏。
- **精简**：去掉投屏（删除乐播 SDK）、启动弹窗和高级版推广；关于页只留「检查更新」和「版本号」。

逐版说明见 [CHANGELOG](CHANGELOG.md)。

| 项目 | 值 |
| --- | --- |
| 包名 | `com.hengye.share` |
| 关于页「版本号」 | `4.0.0` |
| APK 内版本 | `3.9.6`（versionCode `925`），系统设置的应用信息里显示的是这个，原因见 [版本规则](docs/VERSIONING.md) 第 2 节 |
| Android SDK | minSdk `21`，targetSdk `29` |
| APK SHA-256 | `ef39ef71acd984196030a118cebb484d134f64349b605dd8e7eec22f3df32377` |
| 签名证书 SHA-256 | 4.0.0 起：`963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899`；rc.1–rc.13：`4abaeb3cd7a99ac96985806f1a5f1f2f096504ebd20c834d68fc862d9b5bbe75` |
| 签名 | APK Signature Scheme v1 / v2 / v3，v3 带签名轮换证明 |

**换证书后怎么装**

- 装过 rc.1–rc.13 的手机可以直接覆盖安装 4.0.0，不用卸载，登录和设置都保留：
  - Android 9 及以上，系统通过 v3 里的轮换证明，确认新证书由旧证书授权；
  - Android 8.1 及以下只看 v1 / v2 签名，这部分仍用旧证书签。
- 装了 4.0.0 之后，在 Android 9 及以上，旧证书签的包不能再覆盖安装。旧证书早已随上游仓库公开，这样别人就不能用它冒充本项目推送更新。Android 8.1 及以下没有这层保护，请只从本项目 Releases 下载。
- 原版 Share，或者用其他证书签名的版本，要先卸载再安装；卸载会清除应用的本地数据，请提前备份。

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
- 签名材料，放在 `signing/`：新证书 `Share_release.keystore`；有轮换证明 `Share_rotation.lineage` 时，还要旧证书 `Share_floating_navigation.keystore`（它签 v1 / v2，并为新证书作证）

仓库已包含 apktool 2.9.3 和统一构建脚本。将签名材料放在 `signing/` 后，通过环境变量传入密码和本次的项目版本号：

```sh
export ANDROID_SDK_ROOT=/path/to/android-sdk
export SHARE_KEYSTORE_PASSWORD='new-keystore-password'
export SHARE_OLD_KEYSTORE_PASSWORD='old-keystore-password'   # 只有带轮换证明时需要
export SHARE_BUILD_VERSION=4.0.1-rc.1
scripts/build_signed.sh
```

也可以设置 `BUILD_TOOLS_DIR`，直接指定 Android Build Tools 目录。脚本会依次完成 apktool 重建、zipalign、v1 / v2 / v3 签名验证和 SHA-256 输出，产物输出到 `output/release/Share-<SHARE_BUILD_VERSION>.apk`，同名文件已存在时脚本会拒绝覆盖（旧写法 `foldable.1-rc.N` 仍可用，会自动加上 `3.9.6-` 前缀）。打包前，脚本会把项目版本写进 `decoded/share_full/assets/foldable_version.txt`，关于页「版本号」显示的就是这一行。普通打包会直接带入已编译的 `classes4.dex`。如修改 `adaptive/` 下的 Java 源码，先使用 JDK 21 运行以下命令重新生成该 dex。脚本从 Gradle 缓存读取列出的固定版本，也可用 `-LibraryDirectory` 传入对应的 JAR 目录。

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
