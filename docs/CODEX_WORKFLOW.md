# 教程：让 Claude 监制 Codex 干活

这份教程说明一轮"真机反馈 → 修改指示 → Codex 实施 → Claude 检查 → 真机验收"该怎么启动、怎么推进。按步骤做即可，不需要记命令。

## 0. 三方分工

| 角色 | 负责什么 | 不负责什么 |
| --- | --- | --- |
| **你** | 真机测试、写反馈、拍板默认决定、决定是否发布 | 不需要写代码和命令 |
| **Claude**（Claude 桌面版的 Code 页） | 把反馈写成修改指示、启动 Codex、检查 Codex 的产出、追加修正、向你汇报 | 不替你做真机验收；没有你的明确指令不提交、不推送 |
| **Codex**（OpenAI Codex 桌面版） | 按修改指示改代码、构建 APK、写交付报告 | 除 `docs/CHANGELOG.md`、`docs/CONTEXT.md` 外不改 `docs/` 里的文档，不碰签名密码 |

```
 你：真机测试 → 写反馈 R{NN}
          │
          ▼
 Claude：写修改指示 review/R{NN}/R{NN}_*.md ──► 你：看第 7 节"默认决定"，有意见就说
          │
          ▼  你说"启动 Codex"
 Codex：改代码、构建 rc 包、写报告（后台运行，Claude 等它完成）
          │
          ▼
 Claude：检查改动、跑静态检查、核对产物 ──► 不合格：让同一个 Codex 会话继续修
          │ 合格
          ▼
 你：装到 Fold 8 / 一加 12 上验收 ──► 有问题：写下一轮反馈 R{NN+1}
          │ 通过
          ▼
 Claude：按 VERSIONING.md 准备发布（提交、标签、Release 都要你点头）
```

## 1. 一次性准备（只做一次）

**必需**
- [ ] Codex 桌面版已登录，并且**有额度**。额度用完时启动会直接失败，等额度恢复再启动即可。
- [ ] 在 Claude 桌面版的 Code 页里打开文件夹 `F:\Project\Share-Fold version\share`。

**本机已具备（我检查过，记录在这里，供以后排错）**

| 工具 | 位置 |
| --- | --- |
| Codex 命令行 | 随 Codex 桌面版安装，路径会随版本变化。Claude 每次启动前用 `Get-AppxPackage OpenAI.Codex` 自动查找 |
| Android SDK | `F:\Application\Android\sdk`（build-tools 36.0.0、platform android-37.0、adb） |
| JDK 21 | `C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot` |
| Gradle 缓存 | `%USERPROFILE%\.gradle\caches`（生成 adaptive dex 需要） |

> 注意：系统 PATH 里排第一的 `java` 是 Java 8。构建 adaptive dex 需要 JDK 21，Claude 启动 Codex 时会显式设置 `JAVA_HOME`。

**可选，但建议做**（在 PowerShell 里运行，只影响你自己的账户）：

把 SDK 和 JDK 写进用户环境变量，以后你自己打开 Codex 构建也能直接用：

```powershell
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", "F:\Application\Android\sdk", "User")
```

```powershell
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot", "User")
```

安装 ripgrep。静态检查脚本用到 `rg`，没有它，Claude 在这台机器上跑检查时只能临时用 grep 代替：

```powershell
winget install --id BurntSushi.ripgrep.MSVC
```

装完需要重启 Claude 桌面版和 Codex 桌面版，新的环境变量才会生效。

## 2. 每一轮怎么做

### 第 1 步：真机测试，写反馈

1. 安装要测的包。同证书的包可以直接覆盖安装，不会丢数据：

   ```powershell
   & "F:\Application\Android\sdk\platform-tools\adb.exe" install -r "output\release\Share-3.9.6-foldable.1-rc.2.apk"
   ```

   如果手机上装的是别的证书签名的 Share（比如原版），需要先卸载，卸载会清空应用数据。

2. 新建本轮文件夹 `review/R{NN}/` 和反馈文件 `review/R{NN}/R{NN}_{日期}_debug.md`，例如 `R02_2026-11-25_debug.md`。随手写即可，推荐用下面的格式，Claude 会帮你整理：

   ```markdown
   # R02 真机反馈（2026-11-25）
   被测包：Share-3.9.6-foldable.1-rc.2.apk
   设备：Z Fold 8 / One UI 9.0；OnePlus 12 / ColorOS 16.0.10

   1. 【内屏横屏｜详情页】现象：……；期望：……；截图：R02-01_detail-split.jpg
   2. 【外屏↔内屏切换｜图片查看器】现象：……；期望：……
   ```

3. 截图放进 `review/R{NN}/images/`，按 `R{NN}-{条目号}_{简述}.jpg` 命名；参考图放进 `docs/images/reference/`（截图里有用户自己的账号信息，这个目录只留在本地）。`review/` 整个目录不进 GitHub。

> 小技巧：手机连着电脑时，可以直接对 Claude 说"帮我抓一下 ShareFold 日志"。R01 要求 Codex 在每次窗口变化时输出 `ShareFold` 日志，Claude 抓到后会附到反馈里。

### 第 2 步：让 Claude 写修改指示

对 Claude 说：

> 我写好了 review/R02/R02_2026-11-25_debug.md，转成 Codex 修改指示

Claude 会生成本轮总结 `review/R02/R02_summary.md` 和修改指示 `review/R02/R02_{主题}.md`，并更新 `docs/VERSIONING.md` 里的轮次对照表。

### 第 3 步：看"默认决定"

打开修改指示的最后一节"默认决定"。这些是反馈里没有说死、Claude 先替你选的做法。不同意哪条就直接说，比如"Q3 改成显示文字"，Claude 会改指示。都同意就进入下一步。

### 第 4 步：启动 Codex

对 Claude 说下面任意一句：

| 你说 | Claude 做什么 |
| --- | --- |
| 启动 Codex 做 R01 的 A 组 | 只做 A 组，做完检查，再问你是否继续（**推荐**，出问题好定位） |
| 启动 Codex 做整份 R01 | A–D 组一次做完 |
| 启动 Codex 做 R01，先别构建 APK | 只改代码、跑静态检查，不出 rc 包 |

启动前 Claude 会确认两件事：Codex 桌面版里**没有别的任务正在改这个文件夹**（两个 Codex 同时改会互相覆盖），以及本轮要用的 rc 号。

启动后 Codex 在后台运行，可能要几十分钟到几小时。你可以关掉对话框做别的事，Codex 结束后 Claude 会收到通知并开始检查。

### 第 5 步：Claude 检查（"监制"的具体内容）

Codex 结束后，Claude 会逐项检查：

1. 读 Codex 的最终消息和交付报告 `review/R{NN}/reports/Share-{版本}.report.md`。
2. 逐个审查改动的文件，确认没有碰登录、网络、请求签名、native 库；没有改 versionName / versionCode；所有文件里都没有出现签名密码。
3. 跑全部 `scripts/test_*.sh` 和 `FoldWindowChecks`。
4. 核对产物：文件名符合 VERSIONING.md；签名证书 SHA-256 是 `4abaeb3c…5bbe75`；报告里的 SHA-256 与实际文件一致；APK 内版本仍是 3.9.6 / 925。
5. 对照修改指示逐条核对：已修、部分修、没修、Codex 声称已修但没验证。
6. 向你汇报结论，并给出一份真机验收清单。

不合格时，Claude 会在**同一个 Codex 会话**里追加修正指示（Codex 保留之前的上下文），直到合格或需要你拍板。

### 第 6 步：真机验收，然后发布或进入下一轮

- 有问题：回到第 1 步，写 R{NN+1} 反馈。被测包就是这一轮的 rc 包。
- 通过：对 Claude 说"rc.2 真机通过，准备发布"。Claude 按 [VERSIONING.md](VERSIONING.md) 第 8 节做最终检查，然后**逐项征求你的同意**：提交（commit）、打标签、推送、创建 GitHub Release。

## 3. 常用口令

| 你说 | 效果 |
| --- | --- |
| Codex 现在做到哪了 | Claude 读运行日志，告诉你进度 |
| 停掉 Codex | Claude 停止后台任务，已做的改动保留在工作区 |
| 让 Codex 接着修 XXX | 在同一个 Codex 会话里追加指示 |
| Codex 做完了，帮我检查 | 你自己在 Codex 桌面版里跑完后，让 Claude 按第 5 步检查 |
| 提交这次改动 | Claude 写提交信息并提交到本地（不推送） |
| 推送 | 推送到你的 fork（公开仓库，内容会公开） |
| Codex 没额度了，你直接改 | Claude 自己实施修改指示，消耗的是 Claude 的额度 |

## 4. 额度不够时

- **启动前没额度**：Codex 启动后会立即报错退出，Claude 会告诉你。等额度恢复再说"启动"。
- **跑到一半额度用完**：已完成的改动会保留在工作区，Claude 会汇总做到了哪一步。额度恢复后对 Claude 说"让 Codex 接着做"，Claude 用同一个会话继续，不会从头开始。
- **不想等**：可以让 Claude 直接动手，见上表最后一行。

## 5. 幕后：Claude 实际运行的命令（供参考）

你不需要自己运行。写在这里是为了透明，也方便以后排错。

```powershell
$res   = Join-Path (Get-AppxPackage -Name OpenAI.Codex).InstallLocation "app\resources"
$codex = Join-Path $res "codex.exe"
$env:ANDROID_SDK_ROOT = "F:\Application\Android\sdk"
$env:BUILD_TOOLS_DIR  = "F:\Application\Android\sdk\build-tools\36.0.0"
$env:JAVA_HOME        = "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot"
# JDK 21 优先；bash 指向 Git Bash 而不是 WSL；$res 里有 Codex 自带的 rg.exe
$env:PATH = "$env:JAVA_HOME\bin;F:\Code\Git\bin;$res;$env:PATH"
& $codex exec -C "F:\Project\Share-Fold version\share" -s workspace-write --json `
    -o "output\logs\R01-A_last-message.md" `
    "请完整阅读 review/R01/codex/R01-A_prompt.md，并严格按其中的要求执行 R01 的 A 组。" `
    > "output\logs\R01-A.jsonl"
```

- 详细的任务说明写在 `review/R01/codex/R01-A_prompt.md` 里，命令行只让 Codex 去读这个文件。原因是 Windows PowerShell 5.1 会把参数里的双引号拆开，长提示词直接写在命令行上会出错。
- 正式开始前，Claude 会先跑一个很小的环境测试（写一个文件、运行 `java -version` 和 `bash`），确认登录、额度和沙箱都正常。
- `-s workspace-write`：Codex 只能写这个项目文件夹。不使用 `--dangerously-bypass-approvals-and-sandbox`。如果需要联网下载图标（R01 的 B3），会额外加 `-c sandbox_workspace_write.network_access=true`。
- 日志和 Codex 最后一条消息写进本轮的 `review/R{NN}/codex/`（`review/tools/run_codex.ps1` 按组号自动放），整个 `review/` 已被 `.gitignore` 忽略。日志开头记录了会话编号，追加指示时用：

  ```powershell
  & $codex exec resume <会话编号> "继续：……"
  ```

- **签名由 Claude 完成，Codex 不接触签名密码。** Codex 只用 apktool 打出未签名的包，证明能打包。Claude 检查通过后，从 `signing/` 的说明里用脚本取出密码，只放进自己进程的环境变量，然后运行 `scripts/build_signed.sh`。`apksigner` 用 `env:SHARE_KEYSTORE_PASSWORD` 读取密码，所以密码不会出现在任何命令行、日志或 Codex 的会话记录里。
- Codex 桌面版升级后，安装路径里的版本号会变；第一行命令每次都会自动找到新路径。

## 6. 附：要不要装 gh（GitHub CLI）

`gh` 是 GitHub 官方的命令行工具。GitHub Desktop 管的是提交、推送、拉取这类 git 操作；`gh` 管的是 GitHub 网站上的事。

**装了的好处**

| 用途 | 不装 gh 时 | 装了以后 |
| --- | --- | --- |
| 正式发布：建 Release、上传 APK、写说明 | 你在网页上手动建 Release，上传 32MB 的 APK，复制 CHANGELOG | 你说"发布 foldable.1"，Claude 用一条命令完成：标签、APK、从 CHANGELOG 提取的说明（会先征求你同意） |
| 查看仓库状态（是否公开、Release 列表、下载次数） | 开网页查 | Claude 直接查 |
| 给上游作者提 PR，把折叠屏适配贡献回去 | 网页上操作 | Claude 帮你建 PR、写说明，跟进评论 |
| Claude 桌面版的 PR 功能（自动跟踪 CI、处理评审意见） | 用不了 | 可以用 |
| 下载上游 Release 里的 APK 做对比 | 手动下载 | Claude 直接下载到指定文件夹 |

**不装的影响**：日常改代码、构建、提交、推送都不受影响；只是发布和 PR 要你自己在网页上操作。

**怎么装**（需要时再装）：

```powershell
winget install --id GitHub.cli
```

```powershell
gh auth login
```

登录时选 GitHub.com → HTTPS → 用浏览器登录。登录凭据只保存在本机。装好后，Claude 每次用它做会改变 GitHub 上内容的操作（建 Release、推标签、开 PR），都会先问你。
