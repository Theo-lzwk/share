# AGENTS.md：给 Codex 等编码代理的入口说明

## 先读什么

1. `review/` 里编号最大的轮次文件夹中的修改指示（当前是 `review/R11/R11_fold-fixes.md`，调查依据是同一文件夹的 `R11_diagnosis.md`，Codex 的交叉核对在 `review/R11/codex/R11-xcheck_last-message.md`），这是本轮任务。同一文件夹里的 `R{NN}_summary.md` 是本轮总结，`R{NN}_{日期}_debug.md` 是真机反馈或需求原文。`review/BACKLOG.md` 是用户的备忘录（标记过但不参与修改的内容），不是任务，不要按它改代码。
2. `CONTEXT.md`：已验证的行为和关键补丁位置，不允许回退。
3. `docs/VERSIONING.md`：版本号、APK 命名、交付物放在哪里。
4. 需要设计依据时再读 `docs/FOLDABLE_ADAPTATION.md`。它和修改指示冲突时，以修改指示为准。

## 仓库结构

```text
.
├── AGENTS.md / README.md / CONTEXT.md / CHANGELOG.md   入口文档
├── docs/                     设计文档、规则、参考图（只读）
│   ├── FOLDABLE_ADAPTATION.md
│   ├── VERSIONING.md
│   ├── CODEX_WORKFLOW.md     Claude 监制 Codex 的流程（给人看的）
│   └── images/               readme/ 截图、reference/ 参考图（只在本地，不进 Git）
├── review/                   每轮修正的全部过程材料（.gitignore 忽略，不进 GitHub）
│   ├── tools/                Claude 的审核、签名、真机脚本
│   ├── BACKLOG.md            用户的备忘录：标记过但不参与修改的内容（不是任务）
│   └── R{NN}/                一轮一个文件夹
│       ├── R{NN}_{日期}_debug.md   真机反馈原文
│       ├── R{NN}_summary.md        本轮总结
│       ├── R{NN}_{主题}.md         给 Codex 的修改指示
│       ├── reports/          交付报告、验收清单、交付截图
│       ├── codex/            Codex 提示词、日志、最后消息
│       ├── build/            Claude 审核时的构建和测试输出
│       ├── device/           真机 logcat、现场截图
│       └── images/           问题截图
├── output/release/           APK（.gitignore 忽略，正式包走 GitHub Release）
├── signing/                  keystore 和签名说明（只在本机，已加入 .gitignore，不进仓库）
├── adaptive/                 折叠屏适配 Java 源码 → classes4.dex
├── decoded/share_full/       apktool 解包工程（smali、资源、Manifest）
├── scripts/                  构建、静态回归检查
├── original/Share.apk        原版基线
└── tools/apktool.jar
```

## 硬性规则

- 不改登录逻辑、账号存储、网络层、请求签名、native 库、业务数据；不引入 Compose。
- 不改包名和 APK 内的 `versionName` / `versionCode`。
- 只用 `signing/` 里的 keystore 签名（4.0.1 起只用新证书 `Share_release.keystore`，见 `CONTEXT.md`）；密码只通过 `SHARE_KEYSTORE_PASSWORD` 环境变量传入（重签 4.0.0 这种过渡版时还有 `SHARE_OLD_KEYSTORE_PASSWORD`），不能写进文件、日志、报告或提交。
- `docs/` 和 `review/` 里的反馈原文、总结、修改指示都是只读的：发现冲突写进交付报告。
- 交付物按 `docs/VERSIONING.md` 命名：APK 放进 `output/release/`；交付报告 `.report.md`、`_screens/` 放进本轮的 `review/R{NN}/reports/`。
- `review/` 不进 Git：不要把其中的文件加进提交，也不要改 `.gitignore` 里的这条规则。
- 每完成一组修改，跑一次 `scripts/test_*.sh`；改了 `adaptive/` 就重新运行 `scripts/build_adaptive_dex.ps1`。
- 未经用户要求，不提交（commit）、不推送。
