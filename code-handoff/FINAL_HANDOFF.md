# 《山河问道》（Shanhe Seeking the Dao）最终工程与美术重构交接文书

> **本交接文书面向下一位接手的开发工程师或 AI 模型。** 严格区分**已实装可编译运行的代码/资源**、**未接客户端的离线概念母版**、**Phase 2 待开发模块**与**实际通过/未跑过的验收门禁**。

- **仓库**：`https://github.com/Xize-122/shanhe`
- **当前分支**：`dev/solo`（已推送至 `origin/dev/solo`，工作区洁净）
- **保护边界**：`main` 仍冻结在原始策划基线 `4178511adb117af667b5a74f182496dce72e2c64`；原策划及规范文件（`README.md`, `HANDOFF.md`, `AGENTS.md`, `ROADMAP.md`, `docs/**`, `code-handoff/art/HANDOVER.md`）**零修改**。
- **技术基线**：Minecraft Java `1.20.1` + NeoForge `1.20.1-47.1.106`（Forge-47.1.106 API，`modId = shanhe`，包名 `io.github.xize122.shanhe`）+ JDK `17` + JUnit Jupiter `5.10.3`。

---

## 1. 截至本次交接的已完成资产与代码总账

| 领域 | 已完成内容与代码依据 |
| --- | --- |
| **核心玩法与 `PLAN_REVIEW` 闭环** | 1. **M0–M16 + P0–P1**：1–10 境修炼/灵脉地气柱/引气保底/死亡与跨维分支、灵药园（600/120 轮鲜度、三草、灵田 32 态）、1–3 阶丹炉（0–15 温区与过火废渣）、炼器与重铸、三才与八卦/玄火多方块、百艺六设施、青溪草庐遗迹与灵脉晶洞世界生成、`InvertedStreamRealmRule` 与八派核心法术。<br>2. **P0 & `PLAN_REVIEW` 实服补全**（提交 `8773339` & `3197828`）：引气保底零泄公柱、脉源拆阀持久化、灵石拆堆充放、60 轮结丹统一结算路径、`SwordPatrolSessionRule` + 金丹 4 株《剪秋》、传送阵盘/百工台主客权限、丹炉 6→9→6 曲线与熔岩底部热源、全境站立/打坐回灵上限、八派首术与法衣整数减免、魔道煞债 1.5x 与还债优先级。 |
| **纯规则层（Zero-MC）** | 共 **57** 个零 MC/Forge 依赖纯 Java 文件（`ShanheConstants.java` + `rules/**/*.java`），含 Batch D 新增的 [`HeavenlyTribulationRule.java`](../src/main/java/io/github/xize122/shanhe/rules/tribulation/HeavenlyTribulationRule.java) 与 [`ZhaoxiDeerDeliveryRule.java`](../src/main/java/io/github/xize122/shanhe/rules/creature/ZhaoxiDeerDeliveryRule.java)。 |
| **全套在库美术重构（Batch A–D）** | `ASSETS.md` 中 **48/48 组方块与 46/46 组独立物品 = 100% 重绘并接入工程**，累计产出 **167 张逐像素 16×16 RGBA PNG**、全套 `[0..16]` 合法角度 `cutout` 3D 模型与实时 `BlockState`：<br>• **Batch A（点灯）**：[报告](art/BATCH_A_REPORT.md)（26 图：`meditation_mat`, `qi_lamp`, `copper_lamp_cup`, `alchemy_furnace 0..5`, `qi_pillar 0..4`, `plain_iron_sword` 4 态 + `sounds.json` 修复）<br>• **Batch B（剪秋）**：[报告](art/BATCH_B_REPORT.md)（42 图 + 4 株《剪秋》离线 6 格分镜：`seedling_basin`, `herb_drying_rack`, `spirit_farmland` 32 态, 3 灵草, `sword_rack`, `I01–I09`）<br>• **Batch C（问天）**：[报告](art/BATCH_C_REPORT.md)（28 图 + 照溪鹿体量送药分镜 + 九霄雷劫第九重四联图 + 三劫 6 格分镜：`B33–B37, B40, B42–B43` 实时 `BlockState` 同步 + `I42–I45`）<br>• **Batch D（全量补齐）**：[报告](art/BATCH_D_REPORT.md)（71 图 + 洞府设施正交板：`B10–B20, B23–B32, B38–B39, B41, B44–B48` + `I10–I23, I25–I40, I46` + `spirit_flag`/`treasure_flag` 故障模型与青玉书签 [`ShanheHudOverlay.java`](../src/main/java/io/github/xize122/shanhe/client/ShanheHudOverlay.java)）。 |
| **交接与跨模型文档体系** | • 傻瓜式跨模型总控与指南：[guides/README.md](guides/README.md) · [ART_FOOLPROOF_GUIDE.md](guides/ART_FOOLPROOF_GUIDE.md) · [GAMEPLAY_FOOLPROOF_GUIDE.md](guides/GAMEPLAY_FOOLPROOF_GUIDE.md)<br>• 原美术设计与审计清单：[ART_DIRECTION.md](ART_DIRECTION.md) · [art/ASSETS.md](art/ASSETS.md) · [PLAN_REVIEW.md](PLAN_REVIEW.md) |

---

## 2. Windows PowerShell 5.1 构建与验证工具链

在任何新开终端中按原样设置环境变量（**不要使用 `&&` 或 `||`**）：

```powershell
$env:JAVA_HOME = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'D:\Antigravity\.toolchain\gradle-home'
$env:GRADLE_OPTS = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897'
```

---

## 3. 五门禁真实状态表（仅记录实际跑过的结果）

1. **Gate 1 — Pure Rules Compilation (`javac --release 17 -encoding UTF-8`)**：**PASSED** — 编译 `ShanheConstants.java` + `rules/**/*.java` 共 `57` 个纯规则 Java 文件（`PURE_JAVAC_OK count=57`），exit `0`。
2. **Gate 2 — Gradle Build & Reobf (`.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain`)**：**PASSED** — `BUILD SUCCESSFUL in 26s`，产物 `build/libs/shanhe-0.1.0-alpha.jar`（`794,645` 字节）。
3. **Gate 3 — JUnit 5 Automated Suite**：**PASSED** — `89 passed, 0 failed, 0 skipped`（`31` 个测试套件全过）。
4. **Gate 4 — Dedicated Server Boot & Clean Stop**：**PASSED** — `run/` 实机启动输出 `Done (2.463s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`，`stop` 正常退出 `SERVER_EXIT=0`，`NON_COREMOD_ERRORS=0`。
5. **Gate 5 — GUI Client Launch (`.\gradlew.bat runClient --no-daemon`)**：**NOT_RUN**（无图形桌面运行环境，未对 Batch A–D 模型贴图、青玉 HUD、灰度/粒子最少模式及双人重连渲染做实机截屏验收；`ASSETS.md` 最高状态止于 `已接入（待实机客户端验证）`）。

---

## 4. Phase 2 明确待建清单（下一阶段开发路线）

以下模块**尚未实装**，交由下一位开发工程师按优先级推进：

1. **【首要验收】有桌面环境跑通 `runClient`（Gate 5）**：在山谷药庐同景验证 48 组方块 / 46 组物品纹理、20+32+8 态模型旋转、青玉 HUD 避让效果与极简/灰度可读性，通过后才可将 `ASSETS.md` 逐项从 `已接入（待实机客户端验证）` 升格为 `实机通过`。
2. **【生图配额恢复后补充】八派 & 六艺衣冠概念板**：Batch D 生图阶段 `batch_d_schools_robes_sheet.png` 触及 `image-generator` HTTP 429 配额上限（约 3.5 小时恢复），后续可先补齐正交服饰母版，再注册 21 主修 + 6 百艺可穿戴法衣/工艺围裙物品与模型。
3. **【实体与生态】照溪鹿等 24 灵兽妖兽 + 9 修士 + 8 首领**：将已完成的 [`ZhaoxiDeerDeliveryRule`](../src/main/java/io/github/xize122/shanhe/rules/creature/ZhaoxiDeerDeliveryRule.java) 接入真实 `ZhaoxiDeerEntity`（`LivingEntity` + 寻路 + `EntityRenderer`）并补全其余生物。
4. **【终局劫难实装】三劫服务端编排器 & 客户端渲染器**：将已完成的 [`HeavenlyTribulationRule`](../src/main/java/io/github/xize122/shanhe/rules/tribulation/HeavenlyTribulationRule.java) 接入服务端定时事件、断线持久化与包同步（警告框/分流箭/断供横杠），并补充红尘心魔旧石屋投影、山河天劫天门缺口与九重云龙负形渲染器。
5. **【法术表现与音频实件】**：补充 188 门法术实装、飞剑 `EntityRenderer`、青玉 HUD 点击展开道册，以及在具备 `ffmpeg` / `oggenc` 的环境中制作原创 CC0 `.ogg` 音频（木/铜/玉/水/琴笛鼓）替换 `sounds.json` 中的原版事件代理。

---

## 5. 可直接复制给下一位 AI 的中文交接提示词

```text
请先阅读 d:\Antigravity\shanhe\AGENTS.md、d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md 与 d:\Antigravity\shanhe\DEV_STATUS.md，再操作仓库。
当前进展：shanhe 仓库已经在 dev/solo 分支完成 M0–M16 + P0–P1 + PLAN_REVIEW 全套实服闭环，并已完成全套在库美术 Batch A/B/C/D 重构（ASSETS.md 48/48 方块与 46/46 物品共计 167 张 16×16 贴图、立体模型、青玉 HUD 与 57 个零 MC 依赖纯规则全部接入；main 仍在 4178511 切勿触碰）。
已知未完成/待测项（严禁虚标）：
1) Gate 5（.\gradlew.bat runClient --no-daemon）因前期无桌面环境标记为 NOT_RUN；
2) batch_d_schools_robes_sheet.png 因生图配额 429 延迟至 Phase 2；
3) 照溪鹿/三劫实体与服务端编排器已有纯规则骨架（HeavenlyTribulationRule、ZhaoxiDeerDeliveryRule），尚待接入 LivingEntity/WorldEvents/客户端渲染；原创 .ogg 尚待具备 Vorbis 编码器后录制导出。
请你先复现 pure javac、Gradle 全量构建测试（89+ JUnit）和 Dedicated Server 检查，再在图形环境推进 runClient 验收或 Phase 2 实体与三劫实装。
```
