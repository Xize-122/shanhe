# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: **M0 + 首版步骤 1–11 全部完成并终验通过** → 下一阶段进入 **客户端实机游走验收 + 首版之外 43 块设施 / 多流派 / 世界生成扩展**
- Active Branch: `dev/solo`
- Base Main Commit: `4178511`（`main` 未改动、未推送）
- Last Code Commit (Step 11): `87eda28`
- Package Root: `io.github.xize122.shanhe`
- Toolchain Target: `Minecraft 1.20.1` + `net.neoforged:forge:1.20.1-47.1.106` + `JDK 17 (Temurin 17.0.21.1+2)` + `ModDevGradle LegacyForge 2.0.150` + `Gradle 8.14.9`
- Built Jar: `build/libs/shanhe-0.1.0-alpha.jar`（`452109` 字节）

## 终验五项门禁实录（5 Gates）

1. **Build**: `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` -> **PASS** (`BUILD SUCCESSFUL in 13s`，exit 0；`javac --release 17 -encoding UTF-8` 34 份纯规则源码独立编译 -> **PASS**, `PURE_JAVAC_OK count=34`, exit 0)
2. **Tests Executed**: `.\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain` -> **PASS**（`49 passed, 0 failed, 0 skipped`，确认用例数 `> 0`：`BootstrapSmokeTest`×1、`Step1ResourcesTest`×2、`EarthQiColumnRoundTest`×4、`FirstInductionGuaranteeTest`×2、`PlayerCloneBranchTest`×3、`QiLampBreakDispersesQiTest`×1、`QiLampUnloadPreservesProgressTest`×1、`Step2ResourcesTest`×2、`HerbGardenRuleTest`×4、`AlchemyFurnaceRuleTest`×4、`Step4ResourcesTest`×1、`FormationAndForgingRuleTest`×3、`SwordAndJianqiuRuleTest`×3、`SancaiStoveAndStep6Test`×5、`Step7BreakthroughAndSwordRackTest`×4、`Step8AutoStoveAndAutomationTest`×2、`Step9GoldenCoreAndVeinTest`×3、`Step10ReforgeAndDelegationTest`×3、`Step11PublicFurnacePolicyTest`×1）
3. **Client Launch**: `NOT_RUN: 无人工图形界面操作环境，未启动 Minecraft 客户端窗口`
4. **Dedicated Server**: **PASS**（已运行最新 M0 + 步骤 1–11 全量包 `D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @build\moddev\serverRunVmArgs.txt @build\moddev\serverRunProgramArgs.txt`，日志确认 `Done (1.416s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`Loaded 7 recipes`（无任何 `shanhe` 报错或 JSON 解析失败），写入 `stop` 后 `Stopping server` / 全维度区块保存并 cleanly `exit 0`）
5. **Relog / Unload Persistence**: **PASS（规则与存档序列化层）** / **Client 手操重登 NOT_RUN**（`CultivationProvider` 死亡与跨维克隆、`EarthQiSavedData`、唯一剑五态账本、`FurnaceAccessPolicy` 权限与唯一回执锁、三才缺块平滑降阶与各 BE `CompoundTag` 序列化均在单测复验；实际双端重登流程因无客户端窗口未手动执行）

## 已完成里程碑提交清单（`origin/dev/solo`）

- `7af544f` — M0：Gradle 8.14.9 / ModDevGradle 2.0.150 / Forge 1.20.1-47.1.106 工程骨架
- `fea0507` — 步骤 1（石屋）：`rules/qi` 与蒲团 / 引气盏 / 16×16 气柱 / 角色修为能力与网络同步
- `bf29bf2` — 步骤 2（药畦）：`rules/herb` 与育种盆 / 零 BE 灵田 / 三种灵植与作物 / 灵药架 / 鲜度衰减
- `78cf18e` — 步骤 3（首炉）：`rules/furnace` 炼丹炉芯 / 0–15 温尺 / 暖息散 / 30 轮温养 / 3 轮过火废渣 / 拆块残胚
- `5de699d` — 步骤 4（自冶）：`rules/formation` 小旗 8 格连线（UID 防陌生旗继承）与 `ForgingFurnaceRule` / 初阵工具 / 灵矿与灵铜冶炼
- `766ae7d` — 步骤 5（练剑）：`UniqueArtifactLedger` 五态唯一账本、`UniqueArtifactSavedData`、炽热剑胚冷淬、`PlainIronSwordItem` 素铁青锋剑与《剪秋》三格直切
- `c4460d5` — 步骤 6（筑炉与成丹）：`SancaiStoveRule` 手工/自动四向三才药灶、防多炉共块与缺块平滑降档保留器历、`SpiritStoneRule`、`ReleasePedestalRule`、`LowSpiritStoneItem`、`SpiritSpringStoneBlock`、耐火灵砖 / 烟道 / 石阵基 / 铜热靴 / 灵泉水瓶 / 回灵散 / 筑基辅丹与 446 灵气总账单测
- `76630ef` — 步骤 7（撤援）：`FoundationBreakthroughRule`（60 个人灵力撤援筑基、断回流 30 轮调息且不退丹）、`SwordPathRule`（筑基 21 / 金丹 42 玉简录路）、`SwordRackRule` 与 `SwordRackBlock`+BE（单槽禁底抽、比较器 0/8/15）、`BlankJadeSlipItem`
- `8ce4c1a` — 步骤 8（拆墙与改灶）：`AlchemyFurnaceRule#forceFinishEarly`（≥70% 即 ≥38/54 轮回灵散出 1 降品回 8 灵力；筑基辅丹禁降品）与底漏斗默认关权手动开关
- `d80d183` — 步骤 9（结丹）：`QiPillarRule`（320/8 单向）、`DualReleasePedestalRule`（8/轮）、`VeinAndValveRule`（360 上限 / 180 初存 / 6 常规 / 12 强取 / 25% 锁线 / 50% 重开）、`ArtificialCrystallizerRule`（100->80，拒 4/轮）、`GoldenCoreBreakthroughRule`（三段 480 外气 + 第 6 章第 4 节全 4 条救炉分支）、`crude_core_embryo` 素丹胎及晶柱/双槽/调息阀/引脉石/测灵针/结晶台
- `05b277b` — 步骤 10（托剑）：`ArtifactReforgeRule`（0 耐久退化钝折残胚拒 Mending、450/900/1400 分阶重铸祭炼且保附魔与 `RepairCost`）、`SwordDelegationRule`（金丹五轮巡田 14 耗气，断权/遇障停末位报 8 不克隆）、`ForgingAnvilBlock` 锻灵台、`SpringQuenchTroughBlock` 灵泉淬槽、灵金/星铁锭与灵金阵基/导灵铜线
- `87eda28` — 步骤 11（公炉）：`FurnaceAccessPolicy`（四权分立、撤权即时生效、唯一回执 `commitOutputOnce` 防断线拆漏斗复交/双退款）及 `AlchemyFurnaceBlock` / `AlchemyFurnaceBlockEntity` / `FormationDiskItem` 权限接入

## 下一棒中文接力词

```text
请接手 https://github.com/Xize-122/shanhe 的代码开发，先读根目录 AGENTS.md 与 DEV_STATUS.md。原 AI 已完成 M0 与首版步骤 1–11 全部核心循环并终验通过后交接。
你接替 单人，目标 开展 MC 客户端实机游走验收（补齐 Client Launch 与实操重登门禁）并按 ROADMAP.md / docs/12-recipes.md / docs/17-multiblocks-sanctuary.md 推进三阶八卦丹台、玄火百炼器台、护山/八卦设施、世界生成（Spirit Ore 与古药庐/废剑阁遗迹）及更多百艺流派内容，分支 dev/solo（基于 main 4178511），提交见本次推送 HEAD，远端已核实与 origin/dev/solo 一致。
已完成 M0 及 docs/first-release.md 步骤 1–11 全套 34 份纯规则文件（io.github.xize122.shanhe.rules.*，无游戏依赖）与 1.20.1 Forge 47.1.106 方块/物品/方块实体/存档/配方/战利品表/16×16 贴图/中英文语言接入。未提交 无。另一位 AI 无（单人模式）。
验证 工作目录 d:\Antigravity\shanhe，JDK 17 (D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2)，Gradle 8.14.9 (GRADLE_USER_HOME=D:\Antigravity\.toolchain\gradle-home)；执行 javac --release 17 -encoding UTF-8 -> PURE_JAVAC_OK count=34；执行 .\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain -> BUILD SUCCESSFUL (49 passed, 0 failed, 0 skipped)，生成 build/libs/shanhe-0.1.0-alpha.jar (452109 B)；专用服实跑 Done (1.416s)! + stop cleanly exit 0，零 shanhe 报错。未测或阻塞 Client Launch 与客户端手操重登因无图形交互界面标记为 NOT_RUN。
先 在 PowerShell 配置好 JDK 17 与 GRADLE_USER_HOME 后复跑 .\gradlew.bat test --rerun-tasks --no-daemon --console=plain（有桌面环境可启动 runClient 实操重登），再 核对 docs/12-recipes.md 43 块设施与 docs/15-worldgen-details.md 推进世界生成与三阶八卦扩建，以 现有 49 个及新增规则/资产单测全绿、纯规则 javac 零报错及双端实跑无错 为通过。权限 允许提交并推送 origin/dev/solo（禁止改动或推送 main）。保留现有改动，继续实现。
```
