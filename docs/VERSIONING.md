# 版本号管理规则

本文件规定版本号怎么起、APK 怎么命名、文件放在哪里、什么时候打标签。Codex 和人工构建都按这里执行。

## 1. 三个编号，各管一件事

| 编号 | 格式 | 例子 | 管什么 | 谁改 |
| --- | --- | --- | --- | --- |
| 上游版本 | `X.Y.Z`（加 versionCode） | `3.9.6`（925） | 原版 Share 的版本，写在 APK 里 | **不改**（见第 2 节） |
| 项目版本 | 4.0.0 起：`X.Y.Z[-rc.测试号]`；之前：`上游版本-功能线.序号[-rc.测试号]` | `4.0.1-rc.1`；`3.9.6-foldable.1-rc.2` | 本修改项目的每一个产物 | 每次构建交付时 |
| 反馈轮次 | `R两位数` | `R01` | 一轮"真机反馈 → 修改指示 → 测试包"的对应关系 | 每轮反馈时 |

## 2. 为什么不改 APK 里的 versionName / versionCode

- `docs/CONTEXT.md` 要求"不替换原客户端身份"。原 App 或服务端可能读取版本号（更新检查、请求参数、反馈信息），改了有让客户端身份变化的风险。
- 4.0.0 换了签名证书，但 v3 签名里带有旧证书签的轮换证明，所以装过 rc.1–rc.13 的手机仍可直接覆盖升级（见 `docs/CONTEXT.md`「4.0.0 正式版与签名轮换」）。4.0.1 起只用新证书签名、不带轮换证明，还停在 rc 版的手机要先装 4.0.0。
- 签名证书不变时，**相同 versionCode 的 APK 可以直接覆盖安装**（`adb install -r` 或系统安装器都可以）。所以任意两个 rc 包之间可以互相升级、回退，不需要卸载，也不会丢数据。
- 因此项目版本只体现在**文件名、Git 标签、CHANGELOG 和交付报告**里，APK 内部保持 `3.9.6` / `925`。

> 如果以后确实需要在 App 内显示项目版本，只能在 adaptive 代码里加一个常量，显示在设置页「折叠屏与大屏」分组底部，不能改 Manifest。

## 3. 项目版本怎么变

**4.0.0 起**，项目版本不再挂在上游版本后面，改用独立的 `X.Y.Z`。3.9.6-foldable.1 这一批（rc.1–rc.13）的正式版就是 `4.0.0`。

```
4.0.0        折叠屏适配第一个正式版（内容同 3.9.6-foldable.1-rc.13，换新签名）
4.0.1-rc.1   只修问题的下一批测试包 → 通过后发布 4.0.1
4.1.0-rc.1   加新功能的下一批测试包 → 通过后发布 4.1.0
5.0.0        大改版，或者更换原版 APK 基线
```

rc 号的规则不变：交给用户测试的每一个 APK，rc 号 +1，不能重复。下面是 4.0.0 之前的旧规则，留作历史记录。

```
3.9.6-foldable.1-rc.1  第一个折叠屏测试包
3.9.6-foldable.1-rc.2  按 R01 反馈修改后的测试包
3.9.6-foldable.1-rc.3  按 R02 反馈修改后的测试包
3.9.6-foldable.1       通过最终检查，正式发布（去掉 -rc）
3.9.6-foldable.2-rc.1  下一批改动的第一个测试包
```

| 情况 | 怎么变 |
| --- | --- |
| 交给用户测试的每一个 APK | `rc` 号 +1，不能重复使用，构建失败没交付的号也作废 |
| 用户最终检查通过，正式发布 | 去掉 `-rc.M`，打 Git 标签，上传 GitHub Release |
| 发布后开始新一批改动 | 序号 +1，`rc` 从 1 重新开始 |
| 开始一个全新方向的功能 | 新起一条功能线（例如 `tablet`），序号从 1 开始 |
| 更换原版 APK 基线（例如原版升级到 3.9.7） | 上游版本跟着变，各功能线序号从 1 重新开始：`3.9.7-foldable.1-rc.1` |

**功能线名称**（小写英文，用连字符连接）：

| 功能线 | 内容 | 状态 |
| --- | --- | --- |
| `floating-navigation` | 手机端悬浮胶囊导航、主题同步、沉浸式等 | 已发布 `.1`–`.4` |
| `foldable` | 折叠屏和大屏适配 | 进行中 |

## 4. 文件命名和存放位置

| 内容 | 命名 | 位置 |
| --- | --- | --- |
| 真机反馈原文 | `R{NN}_{yyyy-mm-dd}_debug.md` | `review/R{NN}/` |
| 本轮总结 | `R{NN}_summary.md` | `review/R{NN}/` |
| 给 Codex 的修改指示 | `R{NN}_{主题}.md` | `review/R{NN}/` |
| APK | `Share-{项目版本}.apk` | `output/release/` |
| 交付报告、验收清单 | `Share-{项目版本}.report.md`、`Share-{项目版本}.验收清单.md` | `review/R{NN}/reports/` |
| 交付截图 | `Share-{项目版本}_screens/` | `review/R{NN}/reports/` |
| Codex 日志、审核构建输出、真机日志 | 按组号命名，如 `R03-A.jsonl` | `review/R{NN}/codex/`、`build/`、`device/` |

`review/` 整个目录被 `.gitignore` 忽略，只留在本地，不进 GitHub。交付报告放在产出它的那一轮：例如 rc.5 由 R02 产出，报告在 `review/R02/reports/`。
| 签名材料 | 保持原名 | `signing/`（只在本机，已加入 `.gitignore`，不进仓库） |

- `scripts/build_signed.sh` 读取环境变量 `SHARE_BUILD_VERSION`：4.0.0 起直接写完整版本（例如 `4.0.1-rc.1`），输出 `output/release/Share-4.0.1-rc.1.apk`；旧写法 `foldable.1-rc.2` 仍会输出 `output/release/Share-3.9.6-foldable.1-rc.2.apk`。上游版本号从 `decoded/share_full/apktool.yml` 里读取。从 rc.9 起，脚本在打包前还会把完整项目版本（如 `3.9.6-foldable.1-rc.9`）写进 `decoded/share_full/assets/foldable_version.txt`，App 关于页的「版本号」读这一行；APK 内的 `versionName` / `versionCode` 仍是上游的 `3.9.6` / `925`。
- 历史产物 `Share_floating_navigation_ui_fixed.apk` 是已发布的旧文件，保留原名，不重命名。

## 5. 轮次与版本对照表

每一轮反馈都在这里加一行，方便查"哪份反馈对应哪个包"。

| 轮次 | 反馈 | 修改指示 | 被测包 | 修改后的包 | 状态 |
| --- | --- | --- | --- | --- | --- |
| — | — | — | — | `Share-3.9.6-foldable.1-rc.1.apk`（原 `artifacts/Share_foldable.apk`） | 已交付 |
| R01 | `review/R01/R01_2026-11-21_debug.md` | `review/R01/R01_fold-debug.md` | `foldable.1-rc.1` | `foldable.1-rc.2`（A 组）；`foldable.1-rc.3`（A+B 组）；`foldable.1-rc.4`（C、D 组） | rc.2、rc.3、rc.4 已交付（R01 全部 A–D 组）；rc.4 真机反馈见 R02 |
| R02 | `review/R02/R02_2026-11-22_debug.md` | `review/R02/R02_fold-polish.md` | `foldable.1-rc.4` | `foldable.1-rc.5`（A–D 组） | rc.5 已签名交付（2026-11-22，A–D 组审核通过、ART 校验 0 错误）；Claude 真机初测（F3）发现 6 处问题；用户真机反馈见 R03 |
| R03 | `review/R03/R03_2026-11-22_debug.md` | `review/R03/R03_fold-fixes.md` | `foldable.1-rc.5` | `foldable.1-rc.6`（A–E 组） | rc.6 已签名交付（2026-11-23，A–E 组审核通过、ART 校验 0 错误；B 组、D1 各返修一次）；Claude 真机初测和用户实测（F3 / F4 / F1）的反馈见 R04 |
| R04 | `review/R04/R04_2026-11-23_debug.md` | `review/R04/R04_fold-fixes.md` | `foldable.1-rc.6` | `foldable.1-rc.7`（A–E 组）；`foldable.1-rc.8`（返修 F 组） | rc.7 已签名交付（2026-11-23，A–E 组逐组一次审核通过、ART 校验 0 错误）；Claude 真机初测发现 E2 回退，用户要求转发块改 X 式描边，返修为 rc.8（2026-11-23，Claude 直接修改，ART 校验 0 错误，验收清单 `review/R04/reports/Share-3.9.6-foldable.1-rc.8.验收清单.md`）；rc.8 用户实测（20:2x – 21:5x）的反馈第 12–20 项见 R05；不参与修改的内容记在 `review/BACKLOG.md` |
| R05 | `review/R05/R05_2026-11-23_debug.md` | `review/R05/R05_fold-fixes.md` | `foldable.1-rc.8` | `foldable.1-rc.9`（A–G 组） | rc.9 已签名（2026-11-24 17:06；A–C 组 Codex、D–G 组 Gemini 执行，逐组审核通过，ART 校验 0 错误；验收清单 `review/R05/reports/Share-3.9.6-foldable.1-rc.9.验收清单.md`）；用户实测反馈第 24–31 项见 R06；不参与修改的内容记在 `review/BACKLOG.md` |
| R06 | `review/R06/R06_2026-11-24_debug.md` | `review/R06/R06_fold-fixes.md`（rc.10）；`review/R06/R06_rc11_视频播放器升级方案.md`（rc.11） | `foldable.1-rc.9` | `foldable.1-rc.10`（A 组：第 24–27、30 项）；`foldable.1-rc.11`（视频播放器 A–E 组 + 第 28 项） | rc.10 已签名（2026-11-24 21:28；A 组 Gemini 执行，Claude 一次审核通过，ART 校验 0 错误；验收清单 `review/R06/reports/Share-3.9.6-foldable.1-rc.10.验收清单.md`），未单独装机，按用户决定与 rc.11 一起真机验收；rc.11 已签名（2026-11-25 01:46；A–E 组 + F 组（删除 `PerfLog`）Gemini 执行，Claude 逐组审核通过、无返工，ART 校验 0 错误；验收清单 `review/R06/reports/Share-3.9.6-foldable.1-rc.11.验收清单.md`，已并入 rc.10 第 1–17 项）；rc.11 真机上点视频即崩溃（R07 第 34 项），rc.12 已签名（2026-11-25 10:22，A 组返工一次审核通过，ART 校验 0 错误，`final_override_scan` 0 处；10:23 装到 Fold 8；验收清单 `review/R06/reports/Share-3.9.6-foldable.1-rc.12.验收清单.md`）；rc.10 / rc.11 真机反馈第 32 项起见 R07 |
| R07 | `review/R07/R07_2026-11-25_debug.md` | `review/R07/R07_fold-fixes.md` | `foldable.1-rc.12` | `foldable.1-rc.13`（A 组：第 32、33、35、40 项；B 组：第 36、37 项；C 组：第 41、38、39 项） | rc.13 已签名（2026-11-25 12:25；A、B、C 组 Gemini 执行，Claude 逐组审核通过、无返工，`final_override_scan` 0 处，正式包 ART 校验 0 错误；验收清单 `review/R07/reports/Share-3.9.6-foldable.1-rc.13.验收清单.md`；2026-11-25 12:43 装到 Fold 8，用户真机验收全部通过）；诊断 `review/R07/R07_diagnosis.md`；监制手册 `review/SUPERVISOR.md` |
| — | — | — | `foldable.1-rc.13` | `4.0.0`（正式版，内容同 rc.13，换新签名并带轮换证明） | 4.0.0 已签名（2026-11-25；新证书 `963a9107…`，带旧证书签的轮换证明；ART 校验 0 错误；模拟器上 rc.13 → 4.0.0 原地升级通过，旧证书的包被拒绝；rc 包已移到 `output/release/archive/4.0.0/`）；标签 `v4.0.0` |
| R08 | `review/R08/R08_2026-11-27_debug.md`（需求，第 42–48 项） | `review/R08/R08_fold-fixes.md` | `4.0.0` | `4.1.0-rc.1`（A 组：第 47 项；B 组：第 42–44 项；C 组：第 45 项；D1 / D2 组：第 46 项；E 组：第 48 项） | 4.1.0-rc.1 已签名（2026-11-27 21:14，分支 `feature/settings-sheet`；A–C 组 Gemini，D1 Gemini 做、Codex 返工，D2 Codex，E 组 Codex 起头、Gemini 接手补完，Claude 逐组审核通过；`final_override_scan` 0 处，正式包 ART 校验 0 错误；验收清单 `review/R08/reports/Share-4.1.0-rc.1.验收清单.md`）；调查 `review/R08/R08_diagnosis.md` |
| R09 | `review/R09/R09_2026-11-27_debug.md`（rc.1 实测反馈，第 51–61 项） | `review/R09/R09_fold-fixes.md` | `4.1.0-rc.1` | `4.1.0-rc.2`（A 组：第 61、57、60、54 项；B 组：第 53、51 项；C 组：第 56、52、55 项；D 组：第 58、59 项） | 4.1.0-rc.2 已签名（2026-11-28 00:44，分支 `feature/settings-sheet`；A–D 组 Gemini 做，C、D 组各返工一次，Claude 逐组审核通过；`final_override_scan` 0 处，正式包 ART 校验 0 错误；验收清单 `review/R09/reports/Share-4.1.0-rc.2.验收清单.md`）；调查 `review/R09/R09_diagnosis.md` |
| R10 | `review/R10/R10_2026-11-27_debug.md`（rc.1、rc.2 实测反馈，第 62–79 项） | `review/R10/R10_fold-fixes.md` | `4.1.0-rc.2` | `4.1.0-rc.3`（A 组：第 74、76、77、75 项；B 组：第 65、70、71 项；C 组：第 63、79、68、66、64、78 项；D 组：第 62、72、73 项；E 组：第 67 项） | 4.1.0-rc.3 已签名（2026-11-28 04:5x，分支 `feature/settings-sheet`；A–F 组 Gemini 做（F 为签名后 Codex 静态预检发现的 4 处修正，04:25 第一次签的包未交付、已归档），D 组返工一次，Claude 逐组审核通过；用户授权 ★ 项按默认直接开工；`final_override_scan` 0 处，正式包 ART 校验 0 错误；验收清单 `review/R10/reports/Share-4.1.0-rc.3.验收清单.md`）；调查 `review/R10/R10_diagnosis.md` |
| R11 | `review/R11/R11_2026-11-28_debug.md`（rc.3 验收反馈，第 80–95 项） | `review/R11/R11_fold-fixes.md` | `4.1.0-rc.3` | `4.1.0-rc.4`（A 组：第 94、95 项；B 组：第 88、80、81 项；C 组：第 91、83 项；D 组：第 92、93 项；E 组：第 82、90、84、86 项；F 组：第 85、89 项；G 组：第 87 项，超话主页顶部头像区对齐帖子 + 帖子先显示再排版） | 2026-11-28 15:3x 开轮；Gemini 只读诊断 15:28–15:54（`review/R11/R11_diagnosis.md`），Codex 只读交叉核对 15:56–16:02，代码树前后都是 `14fbbb8d…`；修改指示已写，用户 16:1x 说开工；A–C 由 Gemini / Antigravity Opus 写，D–G 因两者额度用完改由 Codex `gpt-6.2-sol` 写（用户「codex sol 6.2来写，不用astra」），每组 Claude 审核通过（A–D、F、G 各返工 1 次）；Codex 只读预检 58 条存疑 6，核实后预检返工 r1（#88、#87、#94）；4.1.0-rc.4 已签名（2026-11-28 23:01，SHA-256 `66068368…708f88bf99`，35,760,292 字节，只用新证书；22:02 的第一个 rc.4 已归档为 `output/release/archive/Share-4.1.0-rc.4.pre-P_360e89a3.apk`）；验收清单 `review/R11/reports/Share-4.1.0-rc.4.验收清单.md`；2026-11-29 01:3x 用户验收完：62 条全部通过，另写了 4 条新反馈（第 96–99 项，转入 R12） |
| R12 | `review/R12/R12_2026-11-29_debug.md`（rc.4 验收反馈，第 96–99 项） | `review/R12/R12_fold-fixes.md` | `4.1.0-rc.4` | `4.1.0-rc.5`（A 组：第 98、96 项，@ 弹窗头像条、外屏打开后展开的弹窗页；B 组：第 97 项，内屏快捷评论改用内联表情面板；C 组：第 99 项，左侧栏夜间模式在设置上面） | 2026-11-29 01:4x 开轮；Codex `gpt-6.2-sol` 只读诊断 01:44–01:54（`review/R12/R12_diagnosis.md`），代码树前后都是 `c5edf960…`；修改指示已写；用户 01:5x 授权按默认直接开工（「按照你自己的方案直接给出修正方案，明天早上我来验收」），A–C 由 Codex `gpt-6.2-sol` 写，每组一次通过 Claude 审核；Codex 只读预检 23 条存疑 6，核实后预检返工 r1（#96 窗口尺寸兜底、#98 晚挂载列表避让、#97 延迟显示时转屏）；4.1.0-rc.5 已签名（2026-11-29 02:49，SHA-256 `088e0422…eb10da0e`，35,764,388 字节，只用新证书；02:33 的第一个 rc.5 没装过，已归档为 `output/release/archive/Share-4.1.0-rc.5.pre-P_e0129543.apk`）；正式包 ART 校验 0 错误；验收清单 `review/R12/reports/Share-4.1.0-rc.5.验收清单.md`；10:25 手机连上后自动装机（哈希一致），冷启动、发微博页冒烟没有报错；2026-11-29 10:4x 用户验收完：26 条全部通过，另报 2 条新反馈（第 100、101 项，转入 R13）；R12 未提交 |
| R13 | `review/R13/R13_2026-11-29_debug.md`（rc.5 验收反馈，第 100、101 项） | `review/R13/R13_fold-fixes.md` | `4.1.0-rc.5` | `4.1.0-rc.6` → `4.1.0-rc.7`（A 组：第 101 项，@ 弹窗历史和字母名单勾选同步；B 组：第 100a 项，快捷评论浮层开着时藏起来源页底部胶囊；C 组：第 100b 项，快捷评论卡片跟着键盘升起、落下；D 组：第 102 项，快捷评论卡片磨砂全程保持，rc.7） | 2026-11-29 10:4x 开轮；Codex `gpt-6.2-sol` 只读诊断 10:49–11:01（`review/R13/R13_diagnosis.md`），代码树前后都是 `e9474c89…`；修改指示已写；用户 10:4x 说「你确认并修正」，按默认直接开工，A–C 由 Codex `gpt-6.2-sol` 写，每组一次通过 Claude 审核；4.1.0-rc.6 已签名（2026-11-29 11:48，SHA-256 `0a1a15cd…fd8e1013`，35,768,484 字节，只用新证书）；正式包 ART 校验 0 错误；Codex 只读预检 24 条存疑 13（时序边角，核实后不改、不重签）；验收清单 `review/R13/reports/Share-4.1.0-rc.6.验收清单.md`；11:57 手机连上后自动装机（哈希一致），冷启动、发微博页、@ 页冒烟没有报错；12:1x 用户验收 24 条全部通过，另报第 102 项（评论卡片磨砂先不透明、动起来来回切），同轮 D 组修复：Codex `gpt-6.2-sol` 写，返工 r1、预检后返工 r2，交付 `4.1.0-rc.7`（2026-11-29 12:54 签名，SHA-256 `23a90295…0085021d`，35,772,580 字节，只用新证书；12:38 的第一个 rc.7 已归档为 `output/release/archive/Share-4.1.0-rc.7.pre-r2_5e600458.apk`），正式包 ART 0 错误，12:55 装机（哈希一致），验收清单 `review/R13/reports/Share-4.1.0-rc.7.验收清单.md`；R12、R13 已提交（`5fc14268`、`c959edae`），2026-11-29 合并进 `main` |
| — | — | — | `4.1.0-rc.7` | `4.1.0`（正式版，内容同 rc.7，只用新证书） | 4.1.0 已签名（2026-11-29 14:23；35,772,580 字节，SHA-256 `a431ba87…77181bd8`；和 rc.7 相比只有 `assets/foldable_version.txt` 和签名文件不同；密码泄漏检查 0；rc.7 已移到 `output/release/archive/4.1.0/`）；标签 `v4.1.0` |
| R14 | 用户口头反馈（侧边栏展开时点左上角分组位置穿透弹出分组菜单） | `review/R14/R14_fold-fixes.md` | `4.1.0` | `4.1.1`（正式热修复版，只用新证书） | Codex `gpt-6.3-astra`（`medium`）实施，监制复查通过；4.1.1 已签名（2026-12-18；35,772,580 字节，SHA-256 `3c62c063…63d9b9ab`；只用新证书；独立重建 `classes4.dex` 逐字节一致；7 个静态回归脚本、`FoldWindowChecks`、`final_override_scan` 0 处、正式包 API 37 模拟器 ART 校验 0 错误；密码泄漏检查 0）；标签 `v4.1.1` |

**历史版本**

| 项目版本 | Git 标签 / 提交 | 说明 |
| --- | --- | --- |
| `3.9.6-floating-navigation.1` | 标签 `v3.9.6-floating-navigation.1`（9423a889） | 悬浮导航首发 |
| `3.9.6-floating-navigation.2` | 标签 `v3.9.6-floating-navigation.2`（ce00d58e） | 冷启动主题 |
| `3.9.6-floating-navigation.3` | 标签 `v3.9.6-floating-navigation.3`（af8bcb78） | Android 16 评论遮挡；README 的下载链接指向这一版 |
| `3.9.6-floating-navigation.4` | 标签 `v3.9.6-floating-navigation.4`（4caed7eb） | 搜索结果讨论栏胶囊 |
| — | `Share_floating_navigation_ui_fixed.apk` 最后更新于提交 298cba79（`.3` 之后、`.4` 之前） | 手机端 APK，曾在仓库里跟踪，2026-11-29 起移出 Git（历史提交里仍在） |

## 6. Git 规则

- **只有正式发布才打标签**：`v{项目版本}`，例如 `v4.0.0`。rc 包不打标签。
- **APK 不进 Git 提交**：`.gitignore` 已经忽略 `output/release/*.apk`。正式包作为 GitHub Release 附件上传。历史上跟踪过的 `Share_floating_navigation_ui_fixed.apk` 和它的验收清单 2026-11-29 起也移出了 Git，只留在本地。`AGENTS.md` 同样只留在本地（Codex 从工作区读取）。
- 提交信息里注明版本，例如 `fold: R01 修复内外屏切换（3.9.6-foldable.1-rc.2）`。
- 签名密码不能出现在任何提交、文档、日志或交付报告里。

## 7. CHANGELOG 写法

每一个交付的 rc 包和正式包都在 `docs/CHANGELOG.md` 最上面加一节：

```markdown
## 3.9.6-foldable.1-rc.2（2026-11-xx）

- 对应反馈：R01（review/R01/R01_fold-debug.md）
- 修复：……
- 变更：……
- 验证：设备、系统版本、覆盖的测试矩阵编号
- 已知问题：……
```

正式发布那一节把版本号去掉 `-rc`，并汇总这一批所有 rc 的要点。

## 8. 发布前的最终检查

- [ ] 文件名符合第 4 节。
- [ ] `apksigner verify --print-certs` 显示的证书 SHA-256：4.0.1 起只有新证书 `963a9107287a1992e8b6b4693f15caa7d441a0e0e3f46d92850730f8bda6e899`（v1 / v2 / v3 都是），不带轮换证明。过渡版 4.0.0 是 v3 用新证书、v1 / v2 用旧证书 `4abaeb3cd7a99ac96985806f1a5f1f2f096504ebd20c834d68fc862d9b5bbe75`，并带轮换证明（`apksigner lineage --in <apk> --print-certs` 可查）。
- [ ] APK 内的 versionName / versionCode 仍是 `3.9.6` / `925`。
- [ ] 交付报告里逐条写明反馈状态，SHA-256 与实际文件一致。
- [ ] `docs/CHANGELOG.md`、第 5 节对照表、README 下载信息都已更新。
- [ ] 用户在主测机（Z Fold 8）和普通手机（OnePlus 12）上确认通过后，才去掉 `-rc` 并打标签。

## 9. 清理规则

- 当前序号的所有 rc 包都留在 `output/release/`。
- 正式发布后，把这一批的 rc 包移到 `output/release/archive/{项目版本}/`；报告和截图已经按轮次放在 `review/R{NN}/reports/`，不再移动。
- `review/R{NN}/` 里的反馈、总结、指示文件不删除，作为本地历史记录保留。
