# DEV_STATUS — 山河问道（Shanhe Seeking the Dao）

- **当前分支**：`dev/solo`（`main` 保持在原始文档基线 `4178511`，未触碰、未推送）
- **版本基线**：Minecraft `1.20.1` + NeoForge `47.1.106`（Forge-47.1.106 API，`modId = shanhe`，主包名 `io.github.xize122.shanhe`）
- **正式代码交接文书（与原策划介绍隔离）**：[code-handoff/FINAL_HANDOFF.md](code-handoff/FINAL_HANDOFF.md) · [code-handoff/CODE_HANDOFF.md](code-handoff/CODE_HANDOFF.md)（美术完全重构线见 [code-handoff/art/HANDOVER.md](code-handoff/art/HANDOVER.md) · [Batch A](code-handoff/art/BATCH_A_REPORT.md) · [Batch B](code-handoff/art/BATCH_B_REPORT.md) · [Batch C](code-handoff/art/BATCH_C_REPORT.md) · [Batch D](code-handoff/art/BATCH_D_REPORT.md)）
- **跨模型傻瓜式指导入口**：[code-handoff/guides/README.md](code-handoff/guides/README.md)（[美术指南](code-handoff/guides/ART_FOOLPROOF_GUIDE.md) · [玩法指南](code-handoff/guides/GAMEPLAY_FOOLPROOF_GUIDE.md)）
- **里程碑状态**：**M0–M16 + P0–P1 + `PLAN_REVIEW` 遗留实服闭环 + Batch A–D 全套在库资产重制（`ASSETS.md` 48/48 方块 & 46/46 物品共计 167 张 16×16 贴图、立体模型、青玉书签 HUD 与 57 个纯规则）完成、编译测试与专用服校验通过并推送至 `origin/dev/solo`**
- **构造成果**：`build/libs/shanhe-0.1.0-alpha.jar`（`794,645` 字节）

---

## 1. 五门禁实跑口径（只写实际跑过的结果）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED**
   - 命令：`javac --release 17 -encoding UTF-8 -d <scratch>/pure_rules_out ShanheConstants.java rules/**/*.java`（共 `57` 个纯 Java 源文件）
   - 结果：`PURE_JAVAC_OK count=57`，exit code `0`
2. **Gradle Build & Reobf Packaging**：**PASSED**
   - 命令：`.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain`
   - 结果：`BUILD SUCCESSFUL in 26s`，产出 `build/libs/shanhe-0.1.0-alpha.jar`（`794,645` 字节）
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED（`89 passed, 0 failed, 0 skipped`）**
   - 测试类覆盖：`BootstrapSmokeTest`, `Step1ResourcesTest`, `Step2ResourcesTest`, `Step4ResourcesTest`, `EarthQiColumnRoundTest`, `FirstInductionGuaranteeTest`, `PlayerCloneBranchTest`, `QiLampBreakDispersesQiTest`, `QiLampUnloadPreservesProgressTest`, `HerbGardenRuleTest`, `AlchemyFurnaceRuleTest`, `FormationAndForgingRuleTest`, `SwordAndJianqiuRuleTest`, `SancaiStoveAndStep6Test`, `Step7BreakthroughAndSwordRackTest`, `Step8AutoStoveAndAutomationTest`, `Step9GoldenCoreAndVeinTest`, `Step10ReforgeAndDelegationTest`, `Step11PublicFurnacePolicyTest`, `M12Tier3MultiblocksTest`, `M13FormationsAndBarrierTest`, `M14SixArtsAnd43BlocksTest`, `M15WorldgenAndInvertedStreamTest`, `M16SpellsRootAndDebtTest`, `P0BugFixesAndSurvivalClosureTest`, `P1LiveFacilitiesAndWorldgenTest`, `PlanReviewThreeFixesTest`, `PlanReviewRemainingClosuresTest`, `BatchBAssetsAndStoryboardTest`, `BatchCAssetsAndHeavenAuditTest`, `BatchDAssetsHudAndRulesTest`
4. **Dedicated Server Boot & Clean Stop**：**PASSED**
   - 命令：`D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @..\build\moddev\serverRunVmArgs.txt @..\build\moddev\serverRunProgramArgs.txt`（工作目录 `run/`）
   - 日志结果：`Done (2.463s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、发送 `stop` 后 `SERVER_EXIT=0`；`run/logs/latest.log` 中 `NON_COREMOD_ERRORS=0`（无 `shanhe`/recipe parsing/loot/worldgen/`BiomeModifier`/`spirit_vein_geode`/`qingxi_herb_cottage`/`.nbt`/`Sounds`/command/model/blockstate 报错）
5. **GUI Client Launch & 手动客户端重登联调**：**NOT_RUN**（本轮无图形化交互运行环境，未启动 GUI 客户端及客户端手工重登/渲染/HUD 实测）

---

## 2. 已完成里程碑提交账本（按时间顺序，均位于 `dev/solo`）

- `7af544f` — **M0**: `1.20.1` + NeoForge `47.1.106` 工程骨架、`mods.toml`、`CultivationProvider`、`ShanheNetwork`、`WorldEvents`
- `fea0507` — **Step 1**: 石屋起步（`meditation_mat` / `qi_lamp`、`EarthQiColumnRule`、`FirstInductionGuarantee`、`PlayerCloneBranch`）
- `bf29bf2` — **Step 2**: 灵药育种园（`seedling_basin` / `herb_drying_rack` / `spirit_farmland`、三草、新鲜度 `600` 轮与干制 `120` 轮）
- `78cf18e` — **Step 3**: 一阶单炉丹房（`alchemy_furnace` 0–15 温区、过火 3 轮废渣、`nuanxi_powder`）
- `5de699d` — **Step 4**: 初代阵法与炼器炉（`formation_disk` / `small_flag` / `gathering_eye` / `forging_furnace`）
- `766ae7d` — **Step 5**: 剑道起步与神识《剪秋》（`plain_iron_sword`、`UniqueArtifactLedger` 五态、3 格不克隆）
- `c4460d5` — **Step 6**: 二阶三才药灶、下品灵石 `80`、单槽释灵座、`huiling_powder` 与 `foundation_aux_pill`
- `dfd1d90` — **Handoff 1**: Steps 1–6 状态账本
- `76630ef` — **Step 7**: 筑基突破、温养剑架 `sword_rack`、空白玉简 `21/42` 录路
- `8ce4c1a` — **Step 8**: 自动三才炉第 30 轮复位、丹炉底面漏斗默认关闭授权、70% 提前开炉不退破境丹
- `d80d183` — **Step 9**: 金丹三段破境、`qi_pillar`、`release_pedestal_double`、`flow_valve`、`vein_tap_stone`、`artificial_crystallizer`、`crude_core_embryo`
- `05b277b` — **Step 10**: 残胚重铸保 `RepairCost`/禁修补、`forging_anvil`、`spring_quench_trough`、金丹托付巡检
- `87eda28` — **Step 11**: 公共炉主客分权 `FurnaceAccessPolicy` 与原子单次交付 `commitOutputOnce`
- `e22af5e` — **Handoff 2**: Steps 1–11 收尾状态账本
- `2406548` — **M12**: 三阶八卦丹坛（`BaguaAltarRule`）、玄火百炼器台（`XuanhuoForgeRule` / `XuanhuoForgeValidator`）、`ningying_dew`、`quench_body_elixir`、武火 12/13 冶炼
- `cffe805` — **M13**: 阵法扩阶（`spirit_flag` / `treasure_flag` 两端取 min 限流）、`guardian_eye`（48 应急池与维护能耗）、`formation_hub`（零存气三策略）、`spirit_root_stone`、`spirit_charcoal`（28 热无套利）
- `e74f037` — **M14**: 补齐六艺设施与 8 个中间件（`starlight_lens` / `observatory_armillary` / `talisman_desk` / `puppet_workbench` / `spirit_beast_nest` / `scripture_shelf` / `lightning_pillar` / `teleport_pad` / `budding_spirit_rock` / `vein_core` / `spirit_cluster` 等），母晶/脉芯空战利品表防精准采集，灵晶簇 `stage=3` 产 `80` 满下品灵石
- `6031c5b` + `ad3ca77` — **M15**: 数据驱动自然矿脉 `spirit_ore`（`configured_feature` / `placed_feature` / `biome_modifier`）、青溪草庐考古砂砾战利品表、`WorldSourceLedger` + `WorldSourceSavedData`（零重生防刷源）、`InvertedStreamRealmRule`（3600/1200/40、900 轮宣领边界、离线待运零刻休眠、四级撤离链）；同时修正 `.gitignore` 作用域以免 `rules/world` 被忽略
- `ce3d405` — **M16**: 灵根亲和（`130/115/105/95/85%` 仅限个人炼化）、法衣维持整数减免（`PLAIN_LINEN -1` / `CLOUD_SILK -2`，最低 `>= 1/轮`，《火羽衣》44、《玄霆》50→46）、魔道煞债 `DemonicDebtRule`（1.5x 牛奶不消且死亡/跨维保留）、八派核心法术表 `SpellCostRule`（含 `transferredOnce` 防双扣）及 `SpiritRootStoneBlock` 真实持久化集成
- `7505e1c` — **Handoff 3**: M0–M16 状态账本
- `e2bd72e` — **P0**：修复复核检出的全部首版生存死锁与运行时 Bug：
  - 修正 `spirit_cluster.json` 掉落 NBT 键 `{qi:80}`，移除免费工作台 `practice_talisman.json` 旁路；新增下界 `spirit_gold_ore` 与深板岩/末地 `star_iron_ore` 矿石与世界生成彻底破除三阶炉死锁；新增潜行用晶屑将原版耕地化为 `spirit_farmland` 及作物消耗 `QI_INFUSED` 闭环；补齐 `mineable/axe.json`、`mineable/shovel.json` 与缺失翻译键
  - 修复同轮多需求补气吞吐上限乘 N 倍 Bug；`FlowValve` 绑定邻接 `vein_tap_stone`/`vein_core` 防凭空造气；打通 `QiPillar` 灵石手动充能与余气/脉阀被动充能且单轮累计严守 8/轮；`QiLamp` 完结实退 4 气归地气柱；`SpringQuenchTrough` 实扣灵泉水瓶退空瓶
  - 修复丹炉/器炉漏斗自动开工、取消手动装料劫持、校验燃料 `maxTempSupported()`、接线 70% `forceFinishEarly()` 与 `commitOutputOnce`、`quench_body_elixir` 补验蜂蜜/甜浆果、持久化 `extraOverheatGrace` 与 `EarthQiSavedData` 多方块关键块归属表；修正 `XuanhuoForgeValidator` 四正灵金阵基坐标及 `SancaiStoveValidator` 破块真重验
  - 打通 `GoldenCoreBreakthroughRule` 60 轮实机挑战（蒲团比较器 15）、`SpiritRootAffinityRule` 真实炼化效率、`Realm.maxHealth` 属性加成、`ArtifactReforgeRule` 锻灵台灵器/法宝升阶、`/shanhe` 公炉权限与状态指令、客户端顶部修为 HUD（`ShanheHudOverlay`）及剑/灵石/鲜药物品模型 `overrides` 谓词切换
- `e674875` — **P1**：打通 M13–M14 剩余设施占位逻辑、世界生成遗迹/灵脉晶洞及非立方 3D 方块模型（`GatheringEye` 多跳、`GuardianEye`/`FormationHub` 驱怪弹反、`TeleportPad` 互绑、`ScriptureShelf`/`PracticeTalisman`/`TalismanDesk`/`LightningPillar`/`StarlightLens`/`ObservatoryArmillary`/`PuppetWorkbench`/`BuddingSpiritRock` 配额、`spirit_vein_geode`、`qingxi_herb_cottage.nbt` + Jigsaw、17+4 立体块模型）
- `00cb97d` + `e9996b5` — **文档交接**：新增隔离工程交接文书 `code-handoff/CODE_HANDOFF.md` 及中国修仙动画全套美术重构方向文档与概念图（`code-handoff/ART_DIRECTION.md`、`PLAN_REVIEW.md`、`code-handoff/art/*`）
- **Batch A（本提交）**：完成「A 点灯」全套美术重构接入与 `PLAN_REVIEW.md` 三笔核心账/`sounds.json` 修复：
  - 修复 `QiLampRule`/`QiLampBlockEntity` 个人保底隔离（0 漏入公柱）、`EarthQiSavedData` + `FlowValveBlockEntity` 脉源持久化防拆阀重置、灵石堆叠充放能先 `split(1)`、以及 `RoundQiSettlementRule` 统一结算路径（结丹第 20/40/47 轮精确 `130/70/21`、第 48 轮补石余 `28`、第 51 轮原子失败不废炉不扣石）；修复 `sounds.json` `"type": "event"` 映射；新增 `PlanReviewThreeFixesTest`
  - 重制并接入 **B01 `meditation_mat`、B02 `qi_lamp`（含 I41 `copper_lamp_cup`）、B09 `alchemy_furnace`（0–5 六档炉温 + 15 抖盖告警）、B22 `qi_pillar`（四向铜阀 + `fill_level 0..4` 四窗翠玉升降柱）、I24 `plain_iron_sword`（四态断铜环/错金环/崩刃）** 的 26 张 16×16 矿彩工笔 PNG、立体 3D 模型与 BlockStates，生成设计定稿与灰度审计表至 `code-handoff/art/batch-a/`（不入 JAR），并更新 `code-handoff/art/ASSETS.md` 与 `BATCH_A_REPORT.md`
- **PLAN_REVIEW 遗留实服闭环（本提交）**：
  - **温养剑架托付巡田 & 金丹《剪秋》**：新增 `SwordPatrolSessionRule` + `UniqueArtifactLedger.State.FROZEN_AUDIT`，接线 `SwordRackBlock` / `SwordRackBlockEntity` / `EarthQiSavedData`（玉简录路绑定、灵石拆堆充能、主/托付人分权取剑与巡田、断权/阻路停驻与破架防克隆、`onLevelTick` 自动巡田及剑架被动充能）；新增 `JianqiuCutRule.evaluateMulti`（金丹 4 株多目标横扫）
  - **传送阵盘与百工装配台权限**：新增 `FacilityAccessRule`，接线 `TeleportPadBlock`/`TeleportPadBlockEntity`/`FormationDiskItem`（双端置权/白名单/公开开关/破境禁传/阵盘配对校权）与 `PuppetWorkbenchBlock`/`PuppetWorkbenchBlockEntity`（停工 15 比较器 + 音符盒警示 + 路径射线遮挡 + `/shanhe puppet` 撤权停机）
  - **丹炉热量曲线完善**：`AlchemyRecipeDef.stageTargetTemp`（`6→9→6` 与 `9→12→9`）与 `AlchemyFurnaceRule.BottomHeatSource`（`CAMPFIRE` / `SOUL_CAMPFIRE` / `LAVA` 8–10 躁动），支持 `WARM_HOLD` 拉燃料、无热源每 2 轮降 1 档、过火停进度、`coldLossRounds` 3 轮宽限转提前结算
  - **全境个人回灵 & 八派首术实装**：`Realm` 补全 1–10 境站立/打坐每轮回灵上限，`CultivationLedger` 实现 `QI_FIRST`/`YUAN_FIRST`、2 轮静待窗口、1:1 先还魔道煞债；接线 `LivingHurtEvent`、牛奶饮用无效提示、`SpiritPillItem`/`NuanxiPowderItem` 100 刻冷却与还债、以及 `SpellCastRule` + `ShanheSpellCaster`（8 门首术含法衣减耗、`ChargeContext` 防双扣、破境锁、魔道透支及 `/shanhe cast` / `/shanhe focus`）
  - 新增 `PlanReviewRemainingClosuresTest`（7 项测试）并补齐 `en_us.json` / `zh_cn.json`（每端 42 条双语键）
- **Batch B（剪秋）**：`aac2aea` — 完成「B 剪秋」42 张 16×16 贴图/立体模型、`spirit_farmland` 32 态映射、《剪秋》离线 6 格分镜及事件缺口审计，新增 `BatchBAssetsAndStoryboardTest`
- **Batch C（问天）**：`5a9678a` — 完成「C 问天」四张离线定稿与审计板、7 个已有设施实时 `BlockState`、28 张 16×16 贴图、20 个 `cutout` 立体模型、三劫/照溪鹿缺口审计与 `BatchCAssetsAndHeavenAuditTest`
- **Batch D & 最终交接（本提交）**：完成「D 全量补齐」与最终交接文书 [`code-handoff/FINAL_HANDOFF.md`](code-handoff/FINAL_HANDOFF.md) — 洞府正交工程板 `batch_d_facilities_orthographic.png`、71 张 16×16 贴图（补齐 `ASSETS.md` 最后 29 方块 + 31 物品，达成 48/48 + 46/46 = 100% 重制并处 `已接入（待实机客户端验证）`）、`spirit_flag`/`treasure_flag` 故障模型修复、青玉书签 [`ShanheHudOverlay`](src/main/java/io/github/xize122/shanhe/client/ShanheHudOverlay.java)、纯规则 `HeavenlyTribulationRule` + `ZhaoxiDeerDeliveryRule`、`BATCH_D_REPORT.md` 与 `BatchDAssetsHudAndRulesTest`；诚实登记八派衣冠母版因 HTTP 429 与 `.ogg` 原创音频因无 Vorbis 编码器延至 Phase 2

---

## 3. 给下一位接入 AI / 测试工程师的中文交接提示词

```text
请先阅读 d:\Antigravity\shanhe\AGENTS.md、d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md 与 d:\Antigravity\shanhe\DEV_STATUS.md，再操作仓库。
当前进展：shanhe 仓库已经在 dev/solo 分支（main 仍在 4178511 切勿触碰或推送）完成 M0–M16 + P0–P1 + PLAN_REVIEW 全套实服闭环，并已完成全套在库美术 Batch A/B/C/D 重构（ASSETS.md 48/48 方块与 46/46 独立物品共计 167 张 16×16 贴图、立体模型、青玉书签 HUD 与 57 个零 MC 依赖纯规则全部接入）：
- 工具链环境：JAVA_HOME=D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2、GRADLE_USER_HOME=D:\Antigravity\.toolchain\gradle-home、GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897"。
- 已实际通过的门禁：
  1) 57 个纯规则/常量类（ShanheConstants + rules/**/*.java）独立 javac --release 17 -encoding UTF-8 零错误编译；
  2) .\gradlew.bat clean compileJava build test prepareServerRun 全量通过（89 个 JUnit 5 测试 0 失败 0 跳过，构建产物 build/libs/shanhe-0.1.0-alpha.jar 794,645 字节）；
  3) run/ 下真实专用服启动成功（Done (2.463s)!，Enabled Gametest Namespaces: [shanhe]，stop 优雅退出 SERVER_EXIT=0，NON_COREMOD_ERRORS=0）。
- 尚未实测与 Phase 2 明确待建项（请勿伪造）：
  GUI Client Launch（runClient）仍为 NOT_RUN；八派衣冠板（HTTP 429 延后）、原创 .ogg 音频（待装 Vorbis 编码器）、照溪鹿实体/24 生物/9 修士/8 首领、三劫服务端编排器与 188 法术渲染器请见 code-handoff/FINAL_HANDOFF.md。
你的下一步任务：
1) 在有桌面环境执行 .\gradlew.bat runClient --no-daemon 完成 Gate 5 实机视觉/灰度/粒子最少/HUD/重登验收；
2) 按 FINAL_HANDOFF.md 第 4 节 Phase 2 路线图推进实体、三劫编排、服饰、法术渲染与原创音频实件。
```
