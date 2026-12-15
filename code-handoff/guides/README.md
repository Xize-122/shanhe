# 《山河问道》傻瓜式开发与美术设计总控台（给所有 AI 模型）

> **你只需要看懂这一页，就知道先打开哪份手册、有哪些红线绝对不能碰、以及从哪一条命令开始干活。**
> 本目录专用于跨模型快速上手（零历史上下文冷启动），不替代原策划正文，也**绝对不触碰** `main` 分支（`4178511`）及 `README.md` / `HANDOFF.md` / `AGENTS.md` / `ROADMAP.md` / `docs/**` / `code-handoff/art/HANDOVER.md`。

---

## 1. 1 分钟路由：你这次要干什么？

| 如果用户让你…… | 先打开这 1 份核心傻瓜指南 | 再按需查这几个原始依据 |
| --- | --- | --- |
| **画贴图、改 3D 模型、做特效/分镜、调 HUD/音效** | 👉 [**美术傻瓜式设计指导 (`ART_FOOLPROOF_GUIDE.md`)**](ART_FOOLPROOF_GUIDE.md) | [美术总纲](../ART_DIRECTION.md) · [逐件资产表](../art/ASSETS.md) · [Batch A 交付报告](../art/BATCH_A_REPORT.md) |
| **写玩法规则、修 Bug、加方块实体、调公式/存档/指令** | 👉 [**玩法与代码傻瓜式指导 (`GAMEPLAY_FOOLPROOF_GUIDE.md`)**](GAMEPLAY_FOOLPROOF_GUIDE.md) | [旧工程交接](../CODE_HANDOFF.md) · [一致性简评](../PLAN_REVIEW.md) · [运行总账](../../DEV_STATUS.md) |
| **两条线都要改（例如新增设施 + 配贴图模型）** | 两份一起看：**先按玩法指南写纯规则与方块状态，再按美术指南出 16×16 贴图与 3D 模型** | [`ShanheConstants.java`](../../src/main/java/io/github/xize122/shanhe/api/ShanheConstants.java) · [`ShanheClientSetup.java`](../../src/main/java/io/github/xize122/shanhe/client/ShanheClientSetup.java) |

---

## 2. 仓库当前真实快照（截至代码基线 `8773339`）

| 维度 | 当前实情（只记已核实结果） |
| --- | --- |
| **技术版本** | Minecraft Java `1.20.1` + NeoForge `1.20.1-47.1.106` + JDK `17`（`mod_id = shanhe`，包名 `io.github.xize122.shanhe`） |
| **代码分支** | **`dev/solo`**（与 `origin/dev/solo` 同步于 `8773339`）；`main` 仍为原始策划 `4178511adb117af667b5a74f182496dce72e2c64` |
| **代码规模** | `rules/**` + `ShanheConstants.java` 共 **52** 个零 MC 依赖纯 Java 文件；`74` 个 JUnit 5 测试（27 个测试类） |
| **美术进度** | 概念定稿 4 张（[雷过千山](../art/thunder-valley.png) / [人物鹿剑](../art/figures.png) / [四艺特效](../art/four-arts.png) / [工坊](../art/workshop.png)）+ **Batch A（点灯）6 组资产（26 张 16×16 PNG、立体模型与状态）已接入**；其余 44 组方块、44 组物品、188 门法术、24 生物、三劫演出仍**待重制** |
| **实跑门禁** | 纯规则 `javac`：**PASSED**（`52`）；Gradle 构建：**PASSED**（`694,398` 字节 JAR）；JUnit 测试：**PASSED**（`74/74`）；Dedicated Server：**PASSED**（`Done (1.857s)!`, exit `0`）；**GUI 客户端 `runClient`：NOT_RUN**（无桌面环境） |

---

## 3. 全模型通用的 6 条死红线（碰一条就算事故）

1. **分支隔离**：只能在 `dev/solo` 提交和推送；**绝不能**向 `main` 提交、合入或推送，也**不能**修改 `README.md`、`HANDOFF.md`、`AGENTS.md`、`ROADMAP.md`、`docs/**`、`code-handoff/art/HANDOVER.md`。
2. **纯规则零污染**：`api/ShanheConstants.java` 与 `rules/**/*.java` **严禁 import 任何 `net.minecraft.*`、`net.minecraftforge.*` 或 `net.neoforged.*`**。任何新改动后必须单独跑过 `javac --release 17` 才能算过。
3. **贴图严禁偷懒**：游戏内贴图必须逐像素画 `16×16 RGBA PNG`，**严禁**把概念图裁剪或缩成方块/物品贴图；大尺寸设定图与审计图**只能**放 `code-handoff/art/batch-*/`，严禁放进 `src/main/resources/`。
4. **客户端不准说谎**：客户端只许画「服务端已经确认的真实数值与事件」，不准用客户端粒子或假光圈掩盖缺失玩法（无事件就明写缺口，先画离线分镜）。
5. **进度口径严禁虚标**：美术资产进度严格按 `待重制 → 稿件已审 → 已制作 → 已接入 → 实机通过` 推进；没真跑过 `runClient` 看过游戏画面前，最高只能写 **`已接入（待实机客户端验证）`**，门禁 5 必须写 **`NOT_RUN`**。
6. **保留旧 ID 与存档兼容**：重制美术或修玩法 bug 时，不得擅自更改已有方块/物品的注册 ID 或破坏老存档 NBT 字段读取。

---

## 4. 一键复制给任何新 AI 模型的冷启动提示词

```text
请接手《山河问道》（MC 1.20.1 / NeoForge 47.1.106 / JDK 17），仓库 https://github.com/Xize-122/shanhe ，开发分支 dev/solo（切勿触碰 main@4178511 及原策划文档）。
请先依次阅读：
1) d:\Antigravity\shanhe\code-handoff\guides\README.md
2) 如做美术看 ART_FOOLPROOF_GUIDE.md；如做玩法看 GAMEPLAY_FOOLPROOF_GUIDE.md
3) DEV_STATUS.md

当前代码基线为 8773339（已完成 Batch A 点灯美术重构与三笔核心账修复；GUI Client Launch 为 NOT_RUN）。
请严格区分「已有代码」、「设计目标」、「待制作资源」与「实机验收结果」，按对应指南的傻瓜 SOP 先复现纯规则 javac、Gradle 构建测试与专用服检查，再开展本次任务。
```
