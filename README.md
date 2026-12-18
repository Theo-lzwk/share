# Share For Fold

这个项目在 APK 层修改 Android 微博客户端 Share 3.9.6，并为折叠屏手机和大屏设备重新做了界面适配并进行了现代化UI处理。登录、账号、网络请求、业务数据和 native 库都沿用原版，只改界面层：页面怎么排、怎么分栏、导航放在哪里、玻璃磨砂效果和动画。

> 本项目是非官方修改，与 Share 原作者及微博平台没有隶属或合作关系。请确认来源、签名和风险后再安装。

## 预览

### 外屏

<img src="docs/images/readme/outer-home.png" alt="外屏首页" width="312">

### 内屏

**微博详情页分屏展示**

| 竖屏                                             | 横屏                                             |
| ---------------------------------------------- | ---------------------------------------------- |
| <img src="docs/images/readme/inner-detail-portrait.jpg" alt="内屏竖屏正文页" width="308"> | <img src="docs/images/readme/inner-detail-landscape.jpg" alt="内屏横屏正文页" width="428"> |

**评论**

|                                                |                                                |
| ---------------------------------------------- | ---------------------------------------------- |
| <img src="docs/images/readme/inner-comment-1.jpg" alt="评论" width="390"> | <img src="docs/images/readme/inner-comment-2.jpg" alt="评论" width="297"> |


**评论区**

| 示例图                                            | 分屏比例  |
| ---------------------------------------------- | ----- |
| <img src="docs/images/readme/inner-split-42-58.png" alt="分屏比例 42:58" width="542">      | 42：58 |
| <img src="docs/images/readme/inner-split-50-50.png" alt="分屏比例 1:1" width="541">      | 1：1   |
| <img src="docs/images/readme/inner-split-58-42.png" alt="分屏比例 58:42" width="545">      | 58：42 |
| <img src="docs/images/readme/inner-split-expanded.jpg" alt="评论区完全展开" width="549"> | 完全展开  |

**新版视频UI**

|                                      |        |
| ------------------------------------ | ------ |
| <img src="docs/images/readme/video-player.png" alt="新版视频播放器" width="545"> |        |
| <img src="docs/images/readme/video-settings.png" alt="视频设置页" width="545"> | 设置页    |
| <img src="docs/images/readme/video-side-by-side.png" alt="视频左右分屏" width="545"> | 视频左右分屏 |
| <img src="docs/images/readme/video-floating.png" alt="视频悬浮窗" width="545"> | 悬浮窗    |

**内屏设置页**

<img src="docs/images/readme/inner-settings.jpg" alt="内屏设置页" width="595">

**夜间模式**

<img src="docs/images/readme/night-mode.png" alt="夜间模式" width="593">

（具体细节无法一一展示，请查看更新信息）
## 现在的版本

| 版本        | 状态              | 内容                                      |
| --------- | --------------- | --------------------------------------- |
| **4.0.0** | 已发布（2026-11-25） | 折叠屏适配第一个正式版，换了新签名证书                     |
| **4.1.0** | 已发布（2026-11-29） | 在 4.0.0 基础上继续打磨各个页面，修正真机测试中发现的问题 |
| **4.1.1** | 已发布（2026-12-18） | 修复侧边栏展开时点击头部空白区穿透到底层分组标题的问题       |

版本号规则见 [docs/VERSIONING.md](docs/VERSIONING.md)，逐版改动见 [docs/CHANGELOG.md](docs/CHANGELOG.md)。

## 适配了什么

主力测试设备是 Galaxy Z Fold 8（Android 17）：外屏约 475×751dp，内屏横持约 933×704dp。布局按窗口宽度切换，不按机型判断。其他折叠屏、平板和分屏窗口也会按宽度走对应的布局，但只在 Fold 8 上做过完整测试。

### 4.0.0

- **首页导航**：外屏用玻璃胶囊或 X 式通栏，内屏用左侧导航栏（Rail）。信息流全宽，顶栏和底栏是磨砂玻璃，分组菜单是网格卡片。
- **信息流**：头像独占一列，图片按栏宽排版，转发内容是 X 式引用框。
- **正文页**：内屏横屏时正文和评论分成两栏，比例可调，也可以收起；「说点什么吧」胶囊和发评论面板是磨砂的。
- **看图**：开合屏时保留缩放位置，长图默认铺满宽度，下面有缩略条。
- **设置、私信**：内屏分栏显示。设置里新增「折叠屏与大屏」分类，屏幕方向多了「跟随系统」。
- **视频播放器**：
  - 新界面默认隐藏控件，按钮透出视频的模糊；
  - 新的「更多」菜单和悬浮窗；
  - 内屏可以左边看视频、右边看微博正文，双指捏合进入、张开回到全屏。
- **精简**：去掉投屏（删除乐播 SDK）、启动弹窗和高级版推广；关于页只留「检查更新」和「版本号」。

### 4.1.0

- **主题**：主题色统一为 `#1b92e2`，不再从壁纸取色；标题文字跟随主题色；主题页精简。
- **设置**：
  - 内屏设置改成圆角底部弹窗，带拖动把手，可以下拉关闭；外屏全屏显示；
  - 新增设置搜索；
  - 勾选框改成开关，清理了用不到的设置项。
- **首页和信息流**：
  - 首帧排版不再跳动，外屏信息流更紧凑；
  - 内屏左侧栏有快捷按钮，顺序和抽屉一致；
  - 全局菜单统一成圆角玻璃样式，草稿箱有行内操作。
- **热门、搜索、热搜**：
  - 热门页分类栏下移并去重；
  - 搜索页用悬浮磨砂胶囊，热搜页用磨砂顶栏，内容都限制在 640dp 宽的中间列；
  - 搜索结果分组显示，多 Tab 搜索结果页重新对齐。
- **个人主页、关注、超话**：个人主页有磨砂顶栏和状态栏，封面上是圆底按钮，各 Tab 对齐到中间列；内屏关注页和超话主页也对齐到中间列。
- **发微博**：
  - 内屏上，发微博页底部按钮打开的选图、@、# 页面是底部圆角弹窗；
  - 表情面板按宽度自适应，配图在内屏排成紧凑网格；
  - 开合屏时页面和键盘状态复位；
  - 在外屏打开的选图、@、# 页面，展开到内屏后也会变成圆角弹窗；
  - 能显示微博自定义表情。
- **评论**：
  - 快捷评论卡片跟着键盘一起升降；
  - 打开时藏起来源页的底部胶囊，磨砂背景在进出场、键盘升降和切表情时都保持不变；
  - 内屏快捷评论使用内联表情面板；
  - 独立的评论回复页用底部磨砂胶囊。
- **@ 选人**：「在网络上搜索」移到输入框右侧；「历史记录」和字母名单的勾选同步。
- **分享面板**：全应用改成圆角底部弹窗，内屏居中显示。

### 4.1.1

- **侧边栏防穿透**：修复点击头像唤出侧边栏后，点击左上角头部空白区或菜单下方空白区仍会穿透到底层页面、点出顶栏分组菜单的问题；保留抽屉内控件点击、列表滚动与左滑关闭手势。

## 下载与安装

到本项目的 [Releases](../../releases) 下载最新正式版。

| 项目           | 值                                                                                                                                                                  |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 包名           | `com.hengye.share`                                                                                                                                                 |
| 关于页「版本号」     | 项目版本，例如 `4.1.1`                                                                                                                                                    |
| APK 内版本      | 一直是 `3.9.6`（versionCode `925`），系统「应用信息」里显示的是这个，原因见 [版本规则](docs/VERSIONING.md) 第 2 节                                                                                |
| Android SDK  | minSdk `21`，targetSdk `29`                                                                                                                                         |

### 换证书后的升级路线

- 已装 4.0.0 的手机，可以直接覆盖安装 4.1.0，登录和设置都保留。
- 还在用旧证书版本的手机（`3.9.6-foldable.1` 测试包、悬浮导航版），先装 4.0.0，再装 4.1.0。只适用于 Android 9 及以上；Android 8.1 及以下要卸载重装。
- 原版 Share 或用其他证书签名的版本，要先卸载再安装。卸载会清除应用的本地数据，请提前备份。

## 工作原理

原版 APK 用 apktool 解包成 smali 和资源（`decoded/share_full/`），新增的界面逻辑用 Java 写在 `adaptive/`，编译成单独的 `classes4.dex` 放进包里。改 smali 时，只在原版代码里加少量调用点，把控制权交给 `adaptive/` 里的类。`adaptive/r8.pro` 保留这些入口类。

几条硬性边界（详见 [docs/CONTEXT.md](docs/CONTEXT.md)）：

- 不改登录、账号存储、网络层、请求签名、native 库和业务数据，不新增网络请求；
- 不改包名，也不改 APK 内的 `versionName` / `versionCode`；
- 签名密码只通过环境变量传入，不写进任何文件。

## 仓库结构

```text
.
├── README.md                 本文件
├── AGENTS.md                 给编码代理的入口说明和硬性规则（只在本地，不进 Git）
├── docs/
│   ├── CHANGELOG.md             逐版改动
│   ├── CONTEXT.md               已验证的行为和关键补丁位置（不能回退）
│   ├── FOLDABLE_ADAPTATION.md   折叠屏适配设计文档
│   ├── VERSIONING.md            版本号、APK 命名和交付规则
│   ├── CODEX_WORKFLOW.md        Claude 监制 Codex 的流程
│   └── images/readme/           README 截图
├── adaptive/                 适配代码（Java）→ classes4.dex；r8.pro；icons/ 图标来源
├── decoded/share_full/       apktool 解包工程：smali、资源、Manifest、classes4.dex
├── scripts/                  构建脚本、FoldWindowChecks、静态回归检查
├── original/Share.apk        原版基线
├── tools/apktool.jar         apktool 2.9.3
├── output/release/           APK（不进 Git，正式包走 GitHub Releases）
├── review/                   每轮的过程材料（只在本地，不进 Git）
└── signing/                  keystore 和签名说明（只在本地，不进 Git）
```

继续修改前请先读 [docs/CONTEXT.md](docs/CONTEXT.md) 和 [docs/CHANGELOG.md](docs/CHANGELOG.md)，避免破坏原有业务逻辑、签名升级链和已经验证过的修复。

## 致谢 / 许可

导航图标采用 Google Material Symbols Rounded（字重 400，描线和实心两版），依 Apache License 2.0 使用。[图标来源](https://github.com/google/material-design-icons/tree/master/symbols/web) · [许可证](https://www.apache.org/licenses/LICENSE-2.0) · [仓库中的 SVG 来源记录](adaptive/icons/SOURCE.md)

## 免责声明

本仓库仅用于技术研究和个人设备的兼容性调整并且完全免费，不提供原项目的官方支持也不保证未来的和当前的功能更新。使用者应自行确认 APK、账号、数据和平台规则相关的风险，并遵守适用的法律法规和服务条款。

本仓库没有附加开源许可证。公开可见不等于授予复制、修改或再分发的权利。
