# DEV_STATUS — 山河问道（Shanhe Seeking the Dao）

- **当前分支**：`dev/solo`（`main` 保持在原始文档基线 `4178511`，未触碰、未推送）
- **版本基线**：Minecraft `1.20.1` + NeoForge `47.1.106`（Forge-47.1.106 API，`modId = shanhe`，主包名 `io.github.xize122.shanhe`）
- **正式代码交接文书（与原策划介绍隔离）**：[code-handoff/CODE_HANDOFF.md](code-handoff/CODE_HANDOFF.md)
- **里程碑状态**：**M0 scaffold + 首版 Steps 1–11 + M12–M16 + P0 实机生存闭环修复与 P1 六艺设施/世界生成/立体模型全面落地 全部完成、实跑校验通过并推送至 `origin/dev/solo`**
- **构造成果**：`build/libs/shanhe-0.1.0-alpha.jar`（`669,691` 字节）

---

## 1. 五门禁实跑口径（只写实际跑过的结果）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED**
   - 命令：`javac --release 17 -encoding UTF-8 -d <scratch>/pure_rules_out ShanheConstants.java rules/**/*.java`（共 `51` 个纯 Java 源文件）
   - 结果：`PURE_JAVAC_OK count=51`，exit code `0`
2. **Gradle Build & Reobf Packaging**：**PASSED**
   - 命令：`.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain`
   - 结果：`BUILD SUCCESSFUL in 23s`，产出 `build/libs/shanhe-0.1.0-alpha.jar`（`669,691` 字节）
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED（`71 passed, 0 failed, 0 skipped`）**
   - 测试类覆盖：`BootstrapSmokeTest`, `Step1ResourcesTest`, `Step2ResourcesTest`, `Step4ResourcesTest`, `EarthQiColumnRoundTest`, `FirstInductionGuaranteeTest`, `PlayerCloneBranchTest`, `QiLampBreakDispersesQiTest`, `QiLampUnloadPreservesProgressTest`, `HerbGardenRuleTest`, `AlchemyFurnaceRuleTest`, `FormationAndForgingRuleTest`, `SwordAndJianqiuRuleTest`, `SancaiStoveAndStep6Test`, `Step7BreakthroughAndSwordRackTest`, `Step8AutoStoveAndAutomationTest`, `Step9GoldenCoreAndVeinTest`, `Step10ReforgeAndDelegationTest`, `Step11PublicFurnacePolicyTest`, `M12Tier3MultiblocksTest`, `M13FormationsAndBarrierTest`, `M14SixArtsAnd43BlocksTest`, `M15WorldgenAndInvertedStreamTest`, `M16SpellsRootAndDebtTest`, `P0BugFixesAndSurvivalClosureTest`, `P1LiveFacilitiesAndWorldgenTest`
4. **Dedicated Server Boot & Clean Stop**：**PASSED**
   - 命令：`D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @build/moddev/serverRunVmArgs.txt @build/moddev/serverRunProgramArgs.txt`（工作目录 `run/`）
   - 日志结果：`Done (2.169s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、发送 `stop` 后 `SERVER_EXIT=0`；`run/logs/latest.log` 中无 `shanhe`/recipe parsing/loot/worldgen/`BiomeModifier`/`spirit_vein_geode`/`qingxi_herb_cottage`/`.nbt` 报错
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
- **P1（本提交）**：打通 M13–M14 剩余设施占位逻辑、世界生成遗迹/灵脉晶洞及非立方 3D 方块模型：
  - 阵法与传送闭环：`GatheringEyeBlockEntity` 支持最多 8 跳 `SmallFlagBlockEntity` 多跳中继、`FormationNetworkRule.evaluateChainThroughput` 真实限流与 `ShanheWorldEvents` 真实往 `QiPillar`/`GuardianEye` 注气；`GuardianEyeBlock`/`GuardianEyeBlockEntity` + `FormationHubBlockEntity` 持久化注册至 `EarthQiSavedData`，支持下品灵石充能、`ECONOMY`/`WARTIME` 策略与实际驱离敌对怪物/弹开敌对弹射物；`TeleportPadBlock`/`TeleportPadBlockEntity` + `FormationDiskItem` 完成双向互绑、块加载判定与 0/8/15 比较器输出
  - 六艺设施实体接线：`ScriptureShelfBlock`/`ScriptureShelfBlockEntity` 实现 6 槽玉简存取、非主人 `READ_COPY`（扣 10 气制 `copied_no_owner_perm` 副本）与主人 `TAKE_ORIGINAL` 及破坏掉落；`PracticeTalismanItem` 实现消耗型右键施法（迅捷 100t + 夜视 200t）与灰烬结算；`TalismanDeskBlock.onRemove` 掉落成型符箓；`LightningPillarBlockEntity` + `ShanheWorldEvents` 接线自然雷击事件充能与下品灵石充能（-16 蓄能 -> +12 灵石气，上限 80）；`StarlightLensBlockEntity` + `ObservatoryArmillaryBlockEntity` 实现最多 3 跳星光折射光路遮挡射线检测与夜间满天光修炼额外 +1 灵气；`PuppetWorkbenchBlockEntity` 支持装载 `DiggerItem`/`ShearsItem`、潜行启停、路径检查与范围自动收割成熟灵药/作物并消耗耐久
  - 自然世界生成与实体晶洞：`BuddingSpiritRockBlock` 接入 `WorldSourceSavedData` 配额锁（每块限生 10 枚 `spirit_cluster`）与 `onBlockBreak` 防刷源登记；新增 `spirit_vein_geode`（`configured_feature`/`placed_feature`/`biome_modifier`）；生成 `data/shanhe/structures/qingxi_herb_cottage.nbt` 并配齐 `qingxi_herb_cottage` Jigsaw `template_pool`、`structure`、`structure_set` 与 `P1LiveFacilitiesAndWorldgenTest`
  - 美术立体模型：为 17 种核心/六艺非整格设施方块（`qi_pillar`、`forging_anvil`、`spring_quench_trough`、`guardian_eye`、`formation_hub`、`lightning_pillar`、`observatory_armillary`、`puppet_workbench`、`spirit_beast_nest`、`talisman_desk`、`teleport_pad`、`starlight_lens`、`release_pedestal_double`、`flow_valve`、`artificial_crystallizer`、`spirit_root_stone`、`scripture_shelf`）与 4 阶段 `spirit_cluster_0..3` 补齐立体 `"elements"` 块模型、方框状态映射及中英文翻译键

---

## 3. 给下一位接入 AI / 测试工程师的中文交接提示词

```text
请先阅读 d:\Antigravity\shanhe\AGENTS.md 和 d:\Antigravity\shanhe\DEV_STATUS.md，再操作仓库。
当前进展：shanhe 仓库已经在 dev/solo 分支（最新提交见 DEV_STATUS.md，main 仍在 4178511 切勿触碰或推送）完成 M0–M16 全部代码、纯规则、资产、数据包、SavedData 与 JUnit 5 测试：
- 工具链环境：JAVA_HOME=D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2、GRADLE_USER_HOME=D:\Antigravity\.toolchain\gradle-home、GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897"。
- 已实际通过的门禁：
  1) 51 个纯规则/常量类（ShanheConstants + rules/**/*.java）独立 javac --release 17 -encoding UTF-8 零错误编译；
  2) .\gradlew.bat clean compileJava build test prepareServerRun 全量通过（71 个 JUnit 5 测试 0 失败 0 跳过，构建产物 build/libs/shanhe-0.1.0-alpha.jar 669,691 字节）；
  3) run/ 下真实专用服启动成功（Done (2.169s)!，Enabled Gametest Namespaces: [shanhe]，stop 优雅退出 SERVER_EXIT=0，无 shanhe/recipe/loot/worldgen/BiomeModifier/spirit_vein_geode/qingxi_herb_cottage 报错）。
- 尚未实测的门禁（请勿伪造已通过）：
  GUI Client Launch 与客户端手动重登/渲染/HUD/真实游玩交互均标记为 NOT_RUN。
你的下一步任务：
1) 如有图形界面环境，执行 runClient 验证全部 43+ 方块贴图/模型渲染、HUD 显示、客户端重登同步、配方工作台合成、三阶丹炉/器台实景搭建、灵晶簇掉落及 `spirit_ore` 地层生成；
2) 若需继续拓展高阶内容（元婴–飞升期 Boss 生态、太虚界/新维度实体与客户端渲染器、完整 JEI/Patchouli 引导等），请先阅读对应 docs/*.md，继续在 dev/solo 上按"纯规则 -> 注册与实体 -> 资产 -> 测试 -> 专用服校验 -> 提交推送"节奏推进。
```
