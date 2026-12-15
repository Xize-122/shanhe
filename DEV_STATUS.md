# DEV_STATUS — 山河问道（Shanhe Seeking the Dao）

- **当前分支**：`dev/solo`（`main` 保持在原始文档基线 `4178511`，未触碰、未推送）
- **版本基线**：Minecraft `1.20.1` + NeoForge `47.1.106`（Forge-47.1.106 API，`modId = shanhe`，主包名 `io.github.xize122.shanhe`）
- **里程碑状态**：**M0 scaffold + 首版 Steps 1–11 + 扩展主线 M12–M16 全部完成、全部通过实跑校验并已推送至 `origin/dev/solo`**
- **构造成果**：`build/libs/shanhe-0.1.0-alpha.jar`（`604,851` 字节）

---

## 1. 五门禁实跑口径（只写实际跑过的结果）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED**
   - 命令：`javac --release 17 -encoding UTF-8 -d <scratch>/pure_rules_out ShanheConstants.java rules/**/*.java`（共 `51` 个纯 Java 源文件）
   - 结果：`PURE_JAVAC_OK count=51`，exit code `0`
2. **Gradle Build & Reobf Packaging**：**PASSED**
   - 命令：`.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain`
   - 结果：`BUILD SUCCESSFUL in 22s`，产出 `build/libs/shanhe-0.1.0-alpha.jar`（`604,851` 字节）
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED（`66 passed, 0 failed, 0 skipped`）**
   - 测试类覆盖：`BootstrapSmokeTest`, `Step1ResourcesTest`, `Step2ResourcesTest`, `Step4ResourcesTest`, `EarthQiColumnRoundTest`, `FirstInductionGuaranteeTest`, `PlayerCloneBranchTest`, `QiLampBreakDispersesQiTest`, `QiLampUnloadPreservesProgressTest`, `HerbGardenRuleTest`, `AlchemyFurnaceRuleTest`, `FormationAndForgingRuleTest`, `SwordAndJianqiuRuleTest`, `SancaiStoveAndStep6Test`, `Step7BreakthroughAndSwordRackTest`, `Step8AutoStoveAndAutomationTest`, `Step9GoldenCoreAndVeinTest`, `Step10ReforgeAndDelegationTest`, `Step11PublicFurnacePolicyTest`, `M12Tier3MultiblocksTest`, `M13FormationsAndBarrierTest`, `M14SixArtsAnd43BlocksTest`, `M15WorldgenAndInvertedStreamTest`, `M16SpellsRootAndDebtTest`
4. **Dedicated Server Boot & Clean Stop**：**PASSED**
   - 命令：`D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @build/moddev/serverRunVmArgs.txt @build/moddev/serverRunProgramArgs.txt`（工作目录 `run/`）
   - 日志结果：`Done (2.160s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、发送 `stop` 后 `SERVER_EXIT=0`；`run/logs/latest.log` 中无 `shanhe`/recipe parsing/loot/worldgen/`BiomeModifier` 报错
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

---

## 3. 给下一位接入 AI / 测试工程师的中文交接提示词

```text
请先阅读 d:\Antigravity\shanhe\AGENTS.md 和 d:\Antigravity\shanhe\DEV_STATUS.md，再操作仓库。
当前进展：shanhe 仓库已经在 dev/solo 分支（最新提交见 DEV_STATUS.md，main 仍在 4178511 切勿触碰或推送）完成 M0–M16 全部代码、纯规则、资产、数据包、SavedData 与 JUnit 5 测试：
- 工具链环境：JAVA_HOME=D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2、GRADLE_USER_HOME=D:\Antigravity\.toolchain\gradle-home、GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897"。
- 已实际通过的门禁：
  1) 51 个纯规则/常量类（ShanheConstants + rules/**/*.java）独立 javac --release 17 -encoding UTF-8 零错误编译；
  2) .\gradlew.bat clean compileJava build test prepareServerRun 全量通过（66 个 JUnit 5 测试 0 失败 0 跳过，构建产物 build/libs/shanhe-0.1.0-alpha.jar 604,851 字节）；
  3) run/ 下真实专用服启动成功（Done (2.160s)!，Enabled Gametest Namespaces: [shanhe]，stop 优雅退出 SERVER_EXIT=0，无 shanhe/recipe/loot/worldgen/BiomeModifier 报错）。
- 尚未实测的门禁（请勿伪造已通过）：
  GUI Client Launch 与客户端手动重登/渲染/HUD/真实游玩交互均标记为 NOT_RUN。
你的下一步任务：
1) 如有图形界面环境，执行 runClient 验证全部 43+ 方块贴图/模型渲染、HUD 显示、客户端重登同步、配方工作台合成、三阶丹炉/器台实景搭建、灵晶簇掉落及 `spirit_ore` 地层生成；
2) 若需继续拓展高阶内容（元婴–飞升期 Boss 生态、太虚界/新维度实体与客户端渲染器、完整 JEI/Patchouli 引导等），请先阅读对应 docs/*.md，继续在 dev/solo 上按"纯规则 -> 注册与实体 -> 资产 -> 测试 -> 专用服校验 -> 提交推送"节奏推进。
```
