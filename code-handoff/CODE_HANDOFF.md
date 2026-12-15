# 《山河问道（Shanhe Seeking the Dao）》工程代码交接文书

> **跨模型 1 分钟傻瓜总控台**：新接入的任意 AI 模型请先打开 [**`guides/README.md`**](guides/README.md)（直达 [**美术傻瓜指南**](guides/ART_FOOLPROOF_GUIDE.md) 与 [**玩法代码傻瓜指南**](guides/GAMEPLAY_FOOLPROOF_GUIDE.md)），色号、谓词阈值、防呆守恒铁律与复现命令均已浓缩完毕。

> **2026-12-15 美术完全重构交接**　从[下一位 AI 接手说明](art/HANDOVER.md)和[美术总纲 · 雷过千山](ART_DIRECTION.md)开始。同步查看[代码一致性评估](PLAN_REVIEW.md)、[在库资源](art/ASSETS.md)、[衣冠与众生](art/ATLAS.md)、[188 门法术](art/SPELLS.md)、[渡劫与飞升](art/HEAVEN.md)、[洞府与世界](art/WORLD.md)。这次交付为设计与参考图，尚未替换实机资源。下文旧里程碑和第 8 节提示词仅供追溯原工程任务。

> **隔离声明**：本目录 [`code-handoff/`](.) 专用于**代码工程交接**，与仓库原有的项目策划介绍（[`README.md`](../README.md)、[`ROADMAP.md`](../ROADMAP.md)、[`docs/`](../docs/)）及早期策划/起步交接（`main` 分支 [`4178511`](../HANDOFF.md)、[`HANDOFF.md`](../HANDOFF.md)、[`AGENTS.md`](../AGENTS.md)）在以下两个层面**完全隔离**：
> 1. **Git 分支隔离**：全部代码与工程文书均位于开发分支 **`dev/solo`**（同步至 `origin/dev/solo`），**`main` 分支严禁触碰、严禁合入、严禁推送**（始终保持 `4178511adb117af667b5a74f182496dce72e2c64`）。
> 2. **文件目录隔离**：不修改 `README.md`、`HANDOFF.md`、`AGENTS.md`、`ROADMAP.md` 与 `docs/` 下任何策划正文，仅在独立目录 `code-handoff/` 维护工程交接信息。

---

## 1. 仓库与分支基线

- **仓库地址**：`https://github.com/Xize-122/shanhe`
- **本地工作目录**：`d:\Antigravity\shanhe`
- **当前代码开发分支**：`dev/solo`（对应远端 `origin/dev/solo`）
- **代码基线提交（P1 完成态）**：`e674875fb43c3c1ec09d935658ed16e2c7c44f75`（`P1: wire M13-M14 live facilities, worldgen structures, and 3D block models`）
- **受保护基线分支**：`main` = `4178511adb117af667b5a74f182496dce72e2c64`（纯策划基线，只读不写）

---

## 2. 技术栈与本机构建环境（Windows PowerShell 5.1）

| 项目 | 实际配置 |
| --- | --- |
| Minecraft 版本 | `1.20.1`（版本区间 `[1.20.1,1.21)`） |
| 加载器与构建插件 | NeoForge `1.20.1-47.1.106`（`net.neoforged.moddev.legacyforge` `2.0.150`，loader `[47,)`） |
| Java 工具链 | JDK `17`（Eclipse Adoptium `17.0.21.1+2`） |
| 测试框架 | JUnit Jupiter `5.10.3`（`junit-platform-launcher`） |
| Mod 元数据 | `mod_id = shanhe`，`mod_version = 0.1.0-alpha`，`mod_group_id = io.github.xize122.shanhe` |
| 主程序包名 | `io.github.xize122.shanhe` |

### 必需环境变量（执行 `javac` / `gradlew.bat` 前设置）

```powershell
$env:JAVA_HOME = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'D:\Antigravity\.toolchain\gradle-home'
$env:GRADLE_OPTS = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897'
```

> **Shell 注意事项**：本机终端为 Windows PowerShell 5.1，禁止使用 `&&` / `||` 连接命令，请使用 `;` 并检查 `$LASTEXITCODE` 或 `$ErrorActionPreference = 'Stop'`。

---

## 3. 代码规模与分层架构地图

### 3.1 仓库实际清点规模（基于 `e674875`）

- **Java 源码（`src/main/java`）**：共 `143` 个 `.java` 文件
  - **零 MC/Forge 依赖纯规则层**：`51` 个文件（`api/ShanheConstants.java` + `rules/**/*.java` `50` 个）
  - **游戏接入与实体/表现层**：`92` 个文件（根入口 `ShanheMod`、`api/ShanheIds`、`content/`、`platform/`、`client/`）
- **自动化测试（`src/test/java`）**：`26` 个测试类，共 `71` 个 JUnit 5 用例
- **注册表规模**：`48` 个方块（`ShanheBlocks`）、`91` 个直接注册物品（`ShanheItems`）、`23` 个 `BlockEntityType`（`ShanheBlockEntities`）。按实际注册声明核对，不计事件总线挂接调用。
- **资源与数据包（`src/main/resources`）**：
  - 客户端资产：`48` 个 `blockstates/*.json`、`78` 个 `models/block/*.json`、`100` 个 `models/item/*.json`、`138` 张 `textures/**/*.png`、中英文语言文件（`en_us.json` / `zh_cn.json`）
  - 服务端数据包：`58` 个配方（`recipes/`）、`49` 个战利品表（`loot_tables/`）、`12` 个世界生成定义（`worldgen/`）、`5` 个群系注入（`forge/biome_modifier/`）、`1` 个二进制结构（`structures/qingxi_herb_cottage.nbt`）、`3` 个方块挖掘标签（`minecraft/tags/blocks/mineable/{axe,pickaxe,shovel}.json`）

### 3.2 分包职责与核心类索引

| 包路径 | 文件数 | 核心职责与代表类 |
| --- | ---: | --- |
| `io.github.xize122.shanhe` | 1 | 模组入口 `ShanheMod`（注册总线、`CultivationProvider`、`ShanheNetwork`、`ShanheCommands`、客户端初始化挂接） |
| `...api` | 2 | `ShanheConstants`（零依赖全局常量）、`ShanheIds`（全模组 ID 常量） |
| `...rules.qi` | 13 | 修为与灵气纯规则：`Realm`、`CultivationLedger`、`CultivationSnapshot`、`EarthQiColumnRule`、`EarthQiDistributor`、`QiDensityTier`、`QiLampRule`、`QiPillarRule`、`SpiritStoneRule`、`VeinAndValveRule`、`ArtificialCrystallizerRule`、`FoundationBreakthroughRule`、`GoldenCoreBreakthroughRule` |
| `...rules.formation` | 8 | 阵法与多方块结构纯规则：`FormationNetworkRule`、`GuardianBarrierRule`、`FormationHubRule`、`ReleasePedestalRule`、`DualReleasePedestalRule`、`SancaiStoveRule`、`BaguaAltarRule`、`XuanhuoForgeRule` |
| `...rules.furnace` | 6 | 丹器炉与权限纯规则：`AlchemyFurnaceRule`、`AlchemyRecipeDef`、`ForgingFurnaceRule`、`ForgingRecipeDef`、`FuelHeatValues`、`FurnaceAccessPolicy`（含 `commitOutputOnce` 原子交付） |
| `...rules.profession` | 7 | 百艺设施纯规则：`LightningPillarRule`、`PuppetWorkbenchRule`、`ScriptureShelfRule`、`SpiritBeastNestRule`、`StarlightObservatoryRule`、`TalismanDeskRule`、`TeleportPadRule` |
| `...rules.sword` | 6 | 剑道与重铸纯规则：`SwordPathRule`、`JianqiuCutRule`、`SwordRackRule`、`SwordDelegationRule`、`ArtifactReforgeRule`、`UniqueArtifactLedger` |
| `...rules.herb` | 4 | 灵草培育与新鲜度纯规则：`HerbType`、`SeedlingBasinRule`、`FreshnessRule`、`HerbDryingRackRule` |
| `...rules.spell` | 4 | 法术消耗与灵根纯规则：`SpiritRootAffinityRule`、`RobeUpkeepRule`、`DemonicDebtRule`、`SpellCostRule` |
| `...rules.world` | 2 | 防刷源与秘境纯规则：`WorldSourceLedger`、`InvertedStreamRealmRule` |
| `...content.block` | 37 | 方块实现与结构校验（含 `SancaiStoveValidator`、`XuanhuoForgeValidator`、`BuddingSpiritRockBlock`、`QiLampBlock`、`GuardianEyeBlock`、`TeleportPadBlock`、`ScriptureShelfBlock`、`TalismanDeskBlock`、`LightningPillarBlock`、`PuppetWorkbenchBlock`、`SpiritRootStoneBlock`、`SpiritFarmlandBlock` 等） |
| `...content.blockentity` | 23 | 对应 24 个注册类型的方块实体与 NBT 持久化（含 `GatheringEyeBlockEntity`、`GuardianEyeBlockEntity`、`FormationHubBlockEntity`、`TeleportPadBlockEntity`、`ScriptureShelfBlockEntity`、`LightningPillarBlockEntity`、`StarlightLensBlockEntity`、`ObservatoryArmillaryBlockEntity`、`PuppetWorkbenchBlockEntity`、`AlchemyFurnaceBlockEntity`、`ForgingFurnaceBlockEntity`、`QiPillarBlockEntity`、`FlowValveBlockEntity` 等） |
| `...content.item` | 12 | `FormationDiskItem`、`BlankJadeSlipItem`、`PracticeTalismanItem`、`PlainIronSwordItem`、`HotIronSwordBlankItem`、`CrudeCoreEmbryoItem`、`LowSpiritStoneItem`、`FreshHerbItem`、`NuanxiPowderItem`、`SpiritPillItem`、`QiLampBlockItem`、`QiProbeNeedleItem` |
| `...content.capability` | 3 | 玩家修为能力附加与同步：`ICultivationData`、`CultivationData`、`CultivationProvider` |
| `...content.worlddata` | 3 | 世界级持久化 `SavedData`：`EarthQiSavedData`（地气份额/多方块归属/阵法与设施活跃索引）、`UniqueArtifactSavedData`（唯一法宝五态）、`WorldSourceSavedData`（自然矿脉/母晶/秘境防刷源账本） |
| `...platform.registry` | 5 | `ShanheBlocks`、`ShanheItems`、`ShanheBlockEntities`、`ShanheCreativeTabs`、`ShanheSounds` |
| `...platform.event` | 1 | `ShanheWorldEvents`（20 tick/轮主循环、阵法中继、护山屏障、观星夜间加成、傀儡收割、雷击充能、破块重验/防刷源、灵根亲和/属性同步） |
| `...platform.network` | 2 | `ShanheNetwork`（`shanhe:main` 协议版本 `"1"`）+ `SyncCultivationPacket`（S2C 修为同步） |
| `...platform.command` | 1 | `ShanheCommands`（`/shanhe status`、`/shanhe furnace grant\|revoke\|designate`） |
| `...client` | 3 | `ShanheClientSetup`（`ItemProperties` 谓词切换等）、`ShanheHudOverlay`（顶部修为/真元/灵气/煞债 HUD）、`ClientCultivationCache` |

### 3.3 世界生成与结构数据包清单

- **矿脉生成（`configured_feature` + `placed_feature` + `biome_modifier`）**：
  - `spirit_ore`（主世界灵石矿脉，`add_spirit_ore.json`）
  - `spirit_gold_ore`（下界灵金矿，`add_spirit_gold_ore.json`）
  - `star_iron_ore`（深板岩与末地星铁矿，`add_star_iron_ore_overworld.json` + `add_star_iron_ore_end.json`）
  - `spirit_vein_geode`（灵脉晶洞，含母晶 `budding_spirit_rock` / `vein_core` / 晶簇，`add_spirit_vein_geode.json`）
- **Jigsaw 结构与考古**：
  - `structures/qingxi_herb_cottage.nbt`
  - `worldgen/template_pool/qingxi_herb_cottage.json`
  - `worldgen/structure/qingxi_herb_cottage.json`
  - `worldgen/structure_set/qingxi_herb_cottage.json`
  - `loot_tables/archaeology/qingxi_cottage_gravel.json`

---

## 4. 已完成里程碑提交账本（`dev/solo`）

| 阶段 | 提交 SHA | 核心交付内容 |
| --- | --- | --- |
| **M0** | `7af544f` | `1.20.1` + NeoForge `47.1.106` 工程骨架、`mods.toml`、`CultivationProvider`、`ShanheNetwork`、事件循环 |
| **Step 1** | `fea0507` | 石屋起步：`meditation_mat` / `qi_lamp`、`EarthQiColumnRule`、首次引气保底、`PlayerCloneBranch`、拆块散气/卸载保进度隔离 |
| **Step 2** | `bf29bf2` | 灵药育种园：`seedling_basin` / `herb_drying_rack` / `spirit_farmland`、三草、新鲜度 `600` 轮与干制 `120` 轮 |
| **Step 3** | `78cf18e` | 一阶单炉丹房：`alchemy_furnace` 0–15 温区、过火 3 轮废渣、`nuanxi_powder`、`copper_sheet` |
| **Step 4** | `5de699d` | 初代阵法与炼器炉：`formation_disk` / `small_flag` / `gathering_eye` / `forging_furnace` |
| **Step 5** | `766ae7d` | 剑道起步与神识《剪秋》：`plain_iron_sword`、`UniqueArtifactLedger` 五态 |
| **Step 6** | `c4460d5` | 二阶三才药灶、下品灵石 `80`、单槽释灵座、`huiling_powder`、`foundation_aux_pill` |
| **Step 7–11** | `76630ef`..`87eda28` | 筑基突破、温养剑架 `sword_rack`、玉简 `21/42` 录路、自动三才炉、金丹三段破境、`qi_pillar`、`release_pedestal_double`、`flow_valve`、`vein_tap_stone`、`artificial_crystallizer`、残胚重铸、公炉分权 `FurnaceAccessPolicy` 与原子单次交付 |
| **M12–M16** | `2406548`..`ce3d405` | 三阶八卦丹坛与玄火百炼台；`spirit_flag`/`treasure_flag`/`guardian_eye`/`formation_hub`/`spirit_root_stone`/`spirit_charcoal`；六艺设施与 43 块表；自然矿脉、`WorldSourceLedger`/`WorldSourceSavedData`、倒溪界规则与 `.gitignore` 作用域修复；灵根亲和、法衣减免、魔道煞债、八派核心法术成本表 |
| **P0** | `e2bd72e` | 修复首版全部生存死锁与运行时 Bug（晶簇 `{qi:80}`、下界/末地新矿、耕地灵化、防乘 N 倍吞吐、`FlowValve` 邻接检验、`QiPillar` 8/轮上限、丹器炉燃料/漏斗/早期开炉/多方块坐标与破块重验、金丹 60 轮实机挑战、`/shanhe` 指令、`ShanheHudOverlay`、物品谓词切换） |
| **P1（代码最新）** | `e674875` | 打通 M13–M14 剩余设施占位逻辑、世界生成结构与立体方块模型：`GatheringEye` 多跳（<=8 跳）限流中继与实注气；`GuardianEye` + `FormationHub` 驱怪弹反与策略联动；`TeleportPad` 互绑与块加载；`ScriptureShelf` 6 槽与 `READ_COPY`/`TAKE_ORIGINAL`；`PracticeTalismanItem` 与 `TalismanDeskBlock.onRemove`；`LightningPillar` 雷击与灵石充能；`StarlightLens`/`ObservatoryArmillary` <=3 跳光路遮挡射线与夜间加成；`PuppetWorkbench` 自动收割；`BuddingSpiritRock` 配额锁；`spirit_vein_geode`；`qingxi_herb_cottage.nbt` + Jigsaw；17 种非整格方块 3D 模型与 `spirit_cluster_0..3`；`P1LiveFacilitiesAndWorldgenTest` |

---

## 5. 五门禁实跑口径（基于代码基线 `e674875`）

> 只记录真实执行并观察到的结果，未执行项严格标记 `NOT_RUN`。

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED**
   - 范围：`ShanheConstants.java` + `rules/**/*.java`（共 `51` 个纯 Java 源文件）
   - 实跑结果：`PURE_JAVAC_OK count=51`，exit code `0`
2. **Gradle Build & Reobf Packaging**：**PASSED**
   - 命令：`.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain`
   - 实跑结果：`BUILD SUCCESSFUL in 23s`，产物 `build/libs/shanhe-0.1.0-alpha.jar`（本地生成，`669,691` 字节）
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED**
   - 实跑结果：`71 passed, 0 failed, 0 skipped`（覆盖 `src/test/java` 全部 `26` 个测试类）
4. **Dedicated Server Boot & Clean Stop**：**PASSED**
   - 命令：`D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe @build/moddev/serverRunVmArgs.txt @build/moddev/serverRunProgramArgs.txt`（工作目录 `run/`）
   - 实跑结果：`Done (2.169s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、发送 `stop` 优雅停服 `SERVER_EXIT=0`；`run/logs/latest.log` 中无 `shanhe`/recipe parsing/loot/worldgen/`BiomeModifier`/`spirit_vein_geode`/`qingxi_herb_cottage`/`.nbt` 相关报错
5. **GUI Client Launch & 手动客户端重登联调**：**NOT_RUN**
   - 原因：此前开发与校验均在无图形化交互环境下完成，**尚未启动 `runClient`** 进行视觉渲染、HUD、客户端重登同步及手操体验测试。

### 接手人复现命令（PowerShell 5.1）

```powershell
# 1. 设置工具链环境变量
$env:JAVA_HOME = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'D:\Antigravity\.toolchain\gradle-home'
$env:GRADLE_OPTS = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897'
Set-Location 'd:\Antigravity\shanhe'

# 2. 纯规则独立编译（验证 0 MC/Forge 依赖）
$pureOut = Join-Path $env:TEMP 'shanhe_pure_check'
if (Test-Path $pureOut) { Remove-Item $pureOut -Recurse -Force }
New-Item -ItemType Directory -Path $pureOut | Out-Null
$pureFiles = @('src\main\java\io\github\xize122\shanhe\api\ShanheConstants.java') + (Get-ChildItem 'src\main\java\io\github\xize122\shanhe\rules' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d $pureOut $pureFiles

# 3. 全量构建 + 71 个 JUnit 测试 + 生成专用服参数
.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain

# 4. 图形界面客户端实景运行（待在有桌面环境下执行）
.\gradlew.bat runClient --no-daemon
```

---

## 6. 接手开发必须坚守的工程底线（防坑指南）

1. **纯规则零污染约束**：`ShanheConstants.java` 与 `rules/**/*.java` 严禁 import 任何 `net.minecraft.*`、`net.minecraftforge.*` 或 `net.neoforged.*` 类；新增数值或状态机先写纯规则 + JUnit 单测，再接入 `content/` 与 `platform/`。
2. **`QiLampBlock` 两种卸载语义严禁混用**：拆块（`onRemove` 真移块）必须散去未完成教学气且不写入掉落物 NBT；正常区块卸载 / 退出重进必须持久化保留进度且不补离线轮次。
3. **同轮公共气源吞吐上限**：地气/百艺以服务端每 `20` 有效刻为 1 轮，多个设施或玩家在同一轮抽取同一 `EarthQiSavedData` 单元时不得绕过单轮上限造成刷气。
4. **世界不可再生源防刷保护**：`budding_spirit_rock` 与 `vein_core` 必须保持空战利品表（防止精准采集循环刷源），生成簇与破坏均须经过 `WorldSourceSavedData` 配额锁登记。
5. **`.gitignore` 路径作用域**：切勿将 `.gitignore` 中仅用于屏蔽服务端存档目录的 `/world/` 改为无前导斜杠的 `world/`，否则 `src/**/rules/world/*.java` 会被再次忽略。
6. **分支与介绍文档隔离**：仅在 `dev/solo`（或从其切出的功能分支）开发并提交代码与 `DEV_STATUS.md` / `code-handoff/`；未经用户明确要求，不要修改 `README.md`、`HANDOFF.md`、`AGENTS.md`、`ROADMAP.md`、`docs/`，也不要触碰或合并 `main`。

---

## 7. 后续待做路线（P2+）

- **P2（优先完成客户端与实景闭环验收）**：
  1. 在图形桌面环境运行 `.\gradlew.bat runClient --no-daemon`，逐项验收门禁 5：`48` 个方块的贴图与 `17+4` 个立体模型渲染、剑/灵石/鲜药模型谓词切换、`ShanheHudOverlay` 顶部修为条显示、退出重登客户端状态同步；
  2. 生存模式验证工作台/熔炉配方链路、三阶八卦丹坛与玄火百炼台实景搭建与退热/原子输出、`/locate feature shanhe:spirit_vein_geode` 与 `/locate structure shanhe:qingxi_herb_cottage` 实景生成及考古毛刷掉落；
  3. 补充面向 `ServerLevel` / `BlockEntity` 的服务端 GameTest 集成测试。
- **P3（高阶与生态扩展，按 `docs/*.md` 推进）**：
  1. 元婴–飞升境界突破与天劫逻辑实机化；
  2. `docs/14-creatures.md` 与 `docs/19-world-ecology-and-bosses.md` 规划的 24 种灵兽/妖兽、9 类正魔人形生态与 8 大阶段 BOSS 实体及客户端渲染器；
  3. `docs/spells/spellcrafting.md` 第三轨模块化自创法术载体与视觉/粒子/音效演出；
  4. 倒溪秘境与太虚灵界实体维度构建、65 件佩饰 2 格饰品位系统、以及可选的 JEI / Patchouli 游戏内指引集成。

---

## 8. 旧工程接力提示词（原 P2 联调任务）

当前美术任务使用[美术交接第 6 节](art/HANDOVER.md)，以下仅保留作原代码验收参考。

```text
请接手 https://github.com/Xize-122/shanhe 的代码开发（仅处理代码分支 dev/solo，切勿触碰 main@4178511 及 README.md/HANDOFF.md/AGENTS.md/ROADMAP.md/docs/ 原策划介绍文档）。
请先阅读 d:\Antigravity\shanhe\code-handoff\CODE_HANDOFF.md 和 d:\Antigravity\shanhe\DEV_STATUS.md。
你接替单人代码接力，目标为优先完成 P2 客户端与实景联调验收（或按 CODE_HANDOFF.md 第 7 节推进后续开发）。
当前代码分支 dev/solo（已推送 origin/dev/solo，代码功能基线提交 e674875fb43c3c1ec09d935658ed16e2c7c44f75，main 保持 4178511）。
已完成：M0–M16 + P0 生存闭环修复与 P1 六艺设施实体接线、spirit_vein_geode、qingxi_herb_cottage.nbt、17+4 立体方块模型与 P1LiveFacilitiesAndWorldgenTest；工作区干净。
已验证结果（在 code-handoff/CODE_HANDOFF.md 所记录工具链下）：
1) 51 个纯规则/常量类 javac --release 17 -encoding UTF-8 零错通过（PURE_JAVAC_OK count=51）；
2) .\gradlew.bat clean compileJava build test prepareServerRun 全量通过（BUILD SUCCESSFUL in 23s，71 passed / 0 failed / 0 skipped，产物 build/libs/shanhe-0.1.0-alpha.jar 669,691 字节）；
3) 真实 Dedicated Server 启动并 stop 优雅退出（Done (2.169s)!，Enabled Gametest Namespaces: [shanhe]，SERVER_EXIT=0，无 shanhe/worldgen/recipe/loot/structure 报错）。
未测项：门禁 5（GUI Client Launch & 客户端重登/渲染/HUD/实景游玩联调）为 NOT_RUN。
请先按 CODE_HANDOFF.md 第 5 节命令复现构建与测试，再根据当前环境执行 .\gradlew.bat runClient --no-daemon 或进入 P2/P3 开发，每步完成后更新 DEV_STATUS.md 与 code-handoff/CODE_HANDOFF.md 并仅推送至 dev/solo。
```
