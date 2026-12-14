# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: **M0 + 首版步骤 1–6 全部完成并终验通过** → 下一棒接手 **首版步骤 7（撤援筑基突破 / 温养剑架 / 玉简录路）**
- Active Branch: `dev/solo`
- Base Main Commit: `4178511`（`main` 未改动、未推送）
- Last Code Commit (Step 6): `c4460d5`
- Package Root: `io.github.xize122.shanhe`
- Toolchain Target: `Minecraft 1.20.1` + `net.neoforged:forge:1.20.1-47.1.106` + `JDK 17 (Temurin 17.0.21.1+2)` + `ModDevGradle LegacyForge 2.0.150` + `Gradle 8.14.9`
- Built Jar: `build/libs/shanhe-0.1.0-alpha.jar`（`334681` 字节）

## 终验五项门禁实录（5 Gates）

1. **Build**: `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` -> **PASS** (`BUILD SUCCESSFUL in 12s`，exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 -> **PASS**, `PURE_JAVAC_OK`, exit 0)
2. **Tests Executed**: `.\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain` -> **PASS**（`36 passed, 0 failed, 0 skipped`，确认用例数 `> 0`：`BootstrapSmokeTest`×1、`Step1ResourcesTest`×2、`EarthQiColumnRoundTest`×4、`FirstInductionGuaranteeTest`×2、`PlayerCloneBranchTest`×3、`QiLampBreakDispersesQiTest`×1、`QiLampUnloadPreservesProgressTest`×1、`Step2ResourcesTest`×2、`HerbGardenRuleTest`×4、`AlchemyFurnaceRuleTest`×4、`Step4ResourcesTest`×1、`FormationAndForgingRuleTest`×3、`SwordAndJianqiuRuleTest`×3、`SancaiStoveAndStep6Test`×5）
3. **Client Launch**: `NOT_RUN: 无人工图形界面操作环境，未启动 Minecraft 客户端窗口`
4. **Dedicated Server**: **PASS**（已运行最新 M0 + 步骤 1–6 全量包 `D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @build\moddev\serverRunVmArgs.txt @build\moddev\serverRunProgramArgs.txt`，日志确认 `Done (1.557s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`Loaded 7 recipes`（无任何 `shanhe` 报错或 JSON 解析失败），写入 `stop` 后 `Stopping server` / 区块保存并 cleanly `exit 0`）
5. **Relog / Unload Persistence**: **PASS（规则与数据层）** / **Client 手操重登 NOT_RUN**（`CultivationProvider` 死亡与跨维克隆、`EarthQiSavedData` 与各炉/盆/架/旗/释灵座快照序列化、拆块 vs 卸载分流、五态唯一器印代际校验、三才缺块平滑降阶均在单测复验；实际双端重登流程因无客户端窗口未手动执行）

## 已完成里程碑提交清单（`origin/dev/solo`）

- `7af544f` — M0：Gradle 8.14.9 / ModDevGradle 2.0.150 / Forge 1.20.1-47.1.106 工程骨架
- `fea0507` — 步骤 1（石屋）：`rules/qi` 与蒲团 / 引气盏 / 16×16 气柱 / 角色修为能力与网络同步
- `bf29bf2` — 步骤 2（药畦）：`rules/herb` 与育种盆 / 零 BE 灵田 / 三种灵植与作物 / 灵药架 / 鲜度衰减
- `78cf18e` — 步骤 3（首炉）：`rules/furnace` 炼丹炉芯 / 0–15 温尺 / 暖息散 / 30 轮温养 / 3 轮过火废渣 / 拆块残胚
- `5de699d` — 步骤 4（自冶）：`rules/formation` 小旗 8 格连线（UID 防陌生旗继承）与 `ForgingFurnaceRule` / 初阵工具 / 灵矿与灵铜冶炼
- `766ae7d` — 步骤 5（练剑）：`UniqueArtifactLedger` 五态唯一账本、`UniqueArtifactSavedData`、炽热剑胚冷淬、`PlainIronSwordItem` 素铁青锋剑与《剪秋》三格直切
- `c4460d5` — 步骤 6（筑炉与成丹）：`SancaiStoveRule` 手工/自动四向三才药灶、防多炉共块与缺块平滑降档保留器历、`SpiritStoneRule`、`ReleasePedestalRule`、`LowSpiritStoneItem`（0–80 充能/仅 80 满石作筑基辅丹药引）、`SpiritSpringStoneBlock`、`ReleasePedestalBlock`+BE、耐火灵砖 / 导气回热烟道 / 石阵基 / 导热铜靴 / 灵泉水瓶 / 回灵散 / 筑基辅丹及全套配方、战利品表、16×16 贴图与 446 灵气总账单测

## 下一棒中文接力词

```text
请接手 https://github.com/Xize-122/shanhe 的代码开发，先读根目录 AGENTS.md 与 DEV_STATUS.md。原 AI 已完成 M0 与首版步骤 1–6 后按规范停工交接。
你接替 单人，目标 推进 docs/first-release.md 步骤 7（撤援筑基突破、温养剑架与玉简录路，随后按步骤 8–11 推进），分支 dev/solo（基于 main 4178511），提交见本次推送 HEAD，远端已核实与 origin/dev/solo 一致。
已完成 M0 及首版步骤 1–6 全套纯规则（io.github.xize122.shanhe.rules.*，无游戏依赖）与 MC 1.20.1 Forge 47.1.106 接入层（石屋引气、零 BE 灵田与三植、0–15 炼丹炉与暖息散、初阵四旗聚灵眼与炼器炉、五态唯一剑账本与《剪秋》、三才手工/自动四向药灶与缺块平滑降档、单槽释灵座 4/轮与仅空壳底抽、灵泉石、0–80 下品灵石、回灵散与筑基辅丹、全套 16×16 资产与配方）。未提交 无。另一位 AI 无（单人模式）。
验证 工作目录 d:\Antigravity\shanhe，JDK 17 (D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2)，Gradle 8.14.9 (GRADLE_USER_HOME=D:\Antigravity\.toolchain\gradle-home)；执行 javac --release 17 -encoding UTF-8 -> PURE_JAVAC_OK；执行 .\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain -> BUILD SUCCESSFUL (36 passed, 0 failed, 0 skipped)，生成 build/libs/shanhe-0.1.0-alpha.jar (334681 B)；专用服实跑 Done (1.557s)! + stop exit 0，零 shanhe 报错。未测或阻塞 Client Launch 与客户端手操重登因无图形交互界面标记为 NOT_RUN。
先 在 PowerShell 配置好 JDK 17 与 GRADLE_USER_HOME 后复跑 .\gradlew.bat test --rerun-tasks --no-daemon --console=plain，再 阅读 docs/first-release.md 步骤 7 与 docs/12-recipes.md / docs/02-schools.md 剑道与突破条款，先补 pure rules 与单测再接 sword_rack、blank_jade_slip 等 1.20.1 方块物品与配方，以 现有 36 个及新增规则/资产单测全绿、纯规则 javac 零报错及专用服启停无错 为通过。权限 允许提交并推送 origin/dev/solo（禁止改动或推送 main）。保留现有改动，继续实现。
```
