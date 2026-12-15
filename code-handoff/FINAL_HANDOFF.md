# 《山河问道》（Shanhe Seeking the Dao）工程与美术重构完善交接总册

> **本交接总册兼顾「项目负责人手工交接操作」与「下一位开发工程师 / AI 模型冷启动接手」**。严格区分：**已实装并通过编译/专服测试的代码与资源**、**未入 JAR 的离线概念与审计母版**、**Phase 2 待建模块与真实缺口**、以及**实跑通过与尚未运行的验收门禁**。

- **仓库地址**：`https://github.com/Xize-122/shanhe`
- **唯一开发分支**：`dev/solo`（同步至 `origin/dev/solo`，工作区洁净）
- **保护基线（绝不修改/合并/推送）**：`main` 锁定在原始策划基线 `4178511adb117af667b5a74f182496dce72e2c64`；原策划及规范文件（`README.md`、`HANDOFF.md`、`AGENTS.md`、`ROADMAP.md`、`docs/**`、`code-handoff/art/HANDOVER.md`）保持**零改动**。
- **技术栈合同**：Minecraft Java `1.20.1` + NeoForge `1.20.1-47.1.106`（`net.neoforged.moddev.legacyforge:2.0.150`，Forge-47.1.106 API，`mod_id = shanhe`，`mod_version = 0.1.0-alpha`，主包名 `io.github.xize122.shanhe`）+ JDK `17` + JUnit Jupiter `5.10.3`。

---

## 1. 一分钟状态总览与口径红线

| 层面 | 当前真实进展（截至 `dev/solo` 最新提交） | 状态口径 / 边界说明 |
| --- | --- | --- |
| **服务端玩法与 `PLAN_REVIEW` 闭环** | **M0–M16 + P0–P1 + `PLAN_REVIEW` 全套实服缺口关闭**：1–10 境修炼/地气柱/引气保底（零泄公柱）/克隆与跨维规则、灵药园（600/120 轮鲜度、三草、灵田 32 态）、1–3 阶炼丹与炼器（6→9→6 温度曲线、熔岩热源、过火停进度与废渣）、三才与八卦/玄火多方块、百艺六设施、传送阵盘与百工台权限、温养剑架托付巡田 & 金丹《剪秋》4 株横扫、全境站立/打坐回灵、八派核心首术 + 法衣减免 + 魔道 1.5x 煞债、世界生成遗迹与矿脉晶洞。 | 服务端逻辑已编写并编译打包进 `shanhe-0.1.0-alpha.jar`，通过 JUnit 5 与 Dedicated Server 加载。**真实客户端联机手操尚未实测**。 |
| **零 MC 依赖纯规则层** | `api/ShanheConstants.java` + `rules/**/*.java`（10 个子包共 **57** 个纯 Java 文件，含 Batch D 新增 `HeavenlyTribulationRule` 与 `ZhaoxiDeerDeliveryRule`）。 | 独立 `javac --release 17` 零报错编译，零 `net.minecraft.*` / `net.minecraftforge.*` 依赖。 |
| **在库美术重构（Batch A–D）** | [ASSETS.md](art/ASSETS.md) 中 **48/48 组方块与 46/46 组独立物品 = 100% 重绘接入**：累计 **167 张逐像素 16×16 RGBA PNG**、全套 `[0..16]` 合法角度 `cutout` 3D 模型、实时 `BlockState` 同步（含 `qi_lamp`、`alchemy_furnace`、`qi_pillar`、`sword_rack`、`spirit_farmland`、Batch C 8 设施、Batch D 故障阵旗）及折叠青玉书签 HUD（[`ShanheHudOverlay.java`](../src/main/java/io/github/xize122/shanhe/client/ShanheHudOverlay.java)）。 | 全表已升级为 **`已接入（待实机客户端验证）`**；未经桌面 `runClient` 实机截屏验证前，**严禁标为 `实机通过`**。 |
| **离线视觉母版与审计板** | 12 张大尺寸工程定稿、分镜与 BT.709 灰度审计表（`code-handoff/art/batch-{a,b,c,d}/`）：含工坊材质板、点灯四视图、剪秋四视图与 6 格分镜、照溪鹿三视图+85 格送药分镜、九霄雷劫第九重四联图、三劫导演 6 格分镜、洞府设施 3×2 正交板及 Batch A–D 四张像素/灰度审计表。 | 严格独立于 `src/main/resources/`（JUnit 校验绝不漏入游戏 JAR）。`batch_d_schools_robes_sheet.png` 因 `image-generator` 触及 HTTP 429 配额上限（约 3.5 小时恢复）已诚实延后至 Phase 2。 |
| **明确待建项（Phase 2）** | 1) **Gate 5 桌面 `runClient` 验收**；<br>2) **21 主修 + 6 百艺可穿戴衣冠物品**（含延后的衣冠母版）；<br>3) **照溪鹿实体等 24 灵兽妖兽 + 9 修士 + 8 首领**；<br>4) **三劫服务端编排器（断线重连同步）& 客户端云龙/旧石屋/天门渲染器**；<br>5) **188 门法术实装客户端 VFX 与飞剑 `EntityRenderer`**；<br>6) **原创 CC0 `.ogg` 音频**（当前本机无 `ffmpeg`/`oggenc`/`sox`，暂保 `sounds.json` 4 条已验证原版事件映射）。 | 不得将 Phase 2 待建能力写为已完成或假装存在客户端表现。 |

---

## 2. 代码与资产架构定位图

### 2.1 Java 源码结构（`src/main/java/io/github/xize122/shanhe/`，共 150 个源文件）

| 目录 / 包名 | 职责与核心文件 | 改动约束 |
| --- | --- | --- |
| `api/` | `ShanheConstants.java`（纯常量）、`ShanheIds.java`（全部方块/物品注册名与 ID） | 严禁擅改已有注册 ID（兼容老存档）；`ShanheConstants` 不得引入 MC/Forge |
| `rules/`（10 子包，56 文件） | 纯权威计算与状态机：<br>• `qi/`（14：`CultivationLedger`, `EarthQiColumnRule`, `QiLampRule`, `QiPillarRule`, `Realm`, `RoundQiSettlementRule`, `SpiritStoneRule` 等）<br>• `furnace/`（6：`AlchemyFurnaceRule`, `AlchemyRecipeDef`, `ForgingFurnaceRule` 等）<br>• `herb/`（4：`FreshnessRule`, `HerbDryingRackRule`, `HerbType`, `SeedlingBasinRule`）<br>• `formation/`（8：`BaguaAltarRule`, `FormationHubRule`, `FormationNetworkRule`, `GuardianBarrierRule`, `SancaiStoveRule`, `XuanhuoForgeRule` 等）<br>• `sword/`（7：`ArtifactReforgeRule`, `JianqiuCutRule`, `SwordPatrolSessionRule`, `SwordRackRule`, `UniqueArtifactLedger` 等）<br>• `profession/`（8：`FacilityAccessRule`, `LightningPillarRule`, `PuppetWorkbenchRule`, `ScriptureShelfRule`, `SpiritBeastNestRule`, `StarlightObservatoryRule`, `TeleportPadRule` 等）<br>• `spell/`（5：`DemonicDebtRule`, `RobeUpkeepRule`, `SpellCastRule`, `SpellCostRule`, `SpiritRootAffinityRule`）<br>• `world/`（2：`InvertedStreamRealmRule`, `WorldSourceLedger`）<br>• `tribulation/`（1：`HeavenlyTribulationRule`）<br>• `creature/`（1：`ZhaoxiDeerDeliveryRule`） | **严格零 MC/Forge 依赖**；任何修改后必须通过 Gate 1 独立 `javac --release 17` |
| `content/block/` | 36 个方块类 + 2 个多方块校验器（`SancaiStoveValidator`, `XuanhuoForgeValidator`） | 已接入实时 `BlockState`（详见 2.2）；旧存档缺失新属性时由 `BlockEntity.onLoad()` 同步 |
| `content/blockentity/` | 23 个方块实体类（`AlchemyFurnace`, `QiLamp`, `QiPillar`, `SwordRack`, `TeleportPad`, `LightningPillar`, `GuardianEye` 等） | 所有 NBT 读写保持向后兼容 |
| `content/item/` & `content/spell/` & `content/capability/` & `content/worlddata/` | 物品逻辑（`LowSpiritStoneItem`, `PlainIronSwordItem`, `FreshHerbItem`, `FormationDiskItem`, `SpiritPillItem` 等）、`ShanheSpellCaster`、玩家修炼 Capability、`EarthQiSavedData` / `UniqueArtifactSavedData` / `WorldSourceSavedData` | 灵石堆叠充放前必须先 `split(1)`；`UniqueArtifactLedger` 防止独一器物复制 |
| `client/` | `ShanheClientSetup`（物品谓词注册）、`ClientCultivationCache`、`ShanheHudOverlay`（青玉书签 HUD） | **仅渲染类可在此**；不得被通用端、注册表、规则或数据包类反向引用 |
| `platform/` | `registry/`（Blocks/Items/BlockEntities/CreativeTabs/Sounds）、`network/`（`ShanheNetwork`, `SyncCultivationPacket`）、`event/`（`ShanheWorldEvents`）、`command/`（`ShanheCommands`） | 多人同步与定时结算核心入口 |

### 2.2 已接入的实时 `BlockState` 与物品模型谓词速查

- **物品模型谓词（[`ShanheClientSetup.java`](../src/main/java/io/github/xize122/shanhe/client/ShanheClientSetup.java)）**：
  - `fresh_xisui_herb` / `fresh_ninglu_flower`：`shanhe:freshness_tier`（`barCount()/3.0f`，阈值 `0.0`→`_low` / `0.6`→`_mid` / `0.9`→原版）
  - `low_spirit_stone`：`shanhe:qi_fill`（`qi/80.0f`，无匹配→空壳 / `0.01`→`_partial` / `1.0`→`_full`）
  - `plain_iron_sword`：`grade`（`0.25`灵器 / `0.40`法宝）与 `damaged: 1.0`（`_damaged`）
- **多状态方块（均有对应 3D `cutout` 模型与测试覆盖）**：
  - `meditation_mat`（`facing × occupied`）、`qi_lamp`（`fill_level 0..3 × gathering`）、`alchemy_furnace`（`facing × heat_band 0..5`）、`qi_pillar`（`facing × fill_level 0..4`）
  - `sword_rack`（`facing × has_sword`）、`spirit_farmland`（`moisture 0..7 × qi_infused 0..3` 共 32 态）、`seedling_basin` / `herb_drying_rack`（`stage 0..2`）
  - `guardian_eye`（`active`）、`formation_hub`（`mode 0..2`）、`spirit_root_stone`（`powered`）、`starlight_lens` / `observatory_armillary`（`lit`）、`spirit_beast_nest`（`stage 0..2`）、`lightning_pillar`（`charge_level 0..3`）、`teleport_pad`（`linked`）
  - `small_flag` / `spirit_flag` / `treasure_flag`（`facing × fault`）、`gathering_eye`（`facing × active`）、`forging_furnace`（`facing × lit`）、`release_pedestal_single`（`has_stone × charged`）、`spirit_cluster`（`stage 0..3`）

---

## 3. 关键里程碑提交账本（均位于 `dev/solo`）

| 提交哈希 | 里程碑 | 核心交付摘要 |
| --- | --- | --- |
| `7af544f` – `7505e1c` | **M0 – M16** | MC `1.20.1` + NeoForge `47.1.106` 工程、全部核心规则与六艺/多方块/世界生成/倒溪/法术数值奠基 |
| `e2bd72e` | **P0** | 修复三阶炉矿石死锁、多需求补气吞吐上限 Bug、漏斗劫持、结丹 60 轮与基础 HUD/谓词 |
| `e674875` | **P1** | 补通 M13–M14 实服设施交互、`spirit_vein_geode`、`qingxi_herb_cottage.nbt` 与 21 个非立方体模型 |
| `00cb97d` + `e9996b5` | **美术总纲** | 隔离工程交接文书、美术总纲 `ART_DIRECTION.md`、`PLAN_REVIEW.md` 与四张原创概念图 |
| `8773339` | **Batch A** | 完成「点灯」26 贴图/模型、`sounds.json` 修复与引气保底/脉源/结丹三核心修复 |
| `b12c81e` | **傻瓜指导** | 新增 `code-handoff/guides/` 跨模型傻瓜式美术与玩法指导手册 |
| `3197828` | **PLAN_REVIEW 收口** | 补全剑架托付巡田、金丹《剪秋》4 株横扫、传送阵/百工台权限、丹炉温度曲线、全境回灵与 8 首术 |
| `aac2aea` | **Batch B** | 完成「剪秋」42 贴图/立体模型、灵田 32 态、6 格离线分镜与客户端缺口审计 |
| `5a9678a` | **Batch C** | 完成「问天」照溪鹿/九霄雷劫四联/三劫 6 格分镜、8 设施实时 `BlockState` 接线、28 贴图与缺口审计 |
| `6cd66c7` | **Batch D** | 完成「全量补齐」71 贴图（达成 48/48 方块 & 46/46 物品 100% 重制）、故障阵旗模型、青玉 HUD、`HeavenlyTribulationRule`、`ZhaoxiDeerDeliveryRule` |

---

## 4. 环境复现命令、五门禁实情与避坑指南

### 4.1 五门禁真实状态（于 `6cd66c7` 实跑记录）

| 门禁 | 实际结果 | 验证输出 / 产物指标 |
| --- | --- | --- |
| **1. Pure Rules 编译** | **PASSED** | `PURE_JAVAC_OK count=57`（exit `0`） |
| **2. Gradle 全量构建打包** | **PASSED** | `BUILD SUCCESSFUL in 26s`，产物 `build/libs/shanhe-0.1.0-alpha.jar`（`794,645` 字节） |
| **3. JUnit 5 全量测试** | **PASSED** | `89 passed, 0 failed, 0 skipped`（共 `31` 个测试类） |
| **4. Dedicated Server 启停** | **PASSED** | `Done (2.463s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`SERVER_EXIT=0`、`NON_COREMOD_ERRORS=0` |
| **5. GUI 客户端（`runClient`）** | **NOT_RUN** | 无图形桌面运行环境；**必须由接手者在桌面端补测后才可更新 `ASSETS.md` 为 `实机通过`** |

### 4.2 Windows PowerShell 5.1 标准验证命令（禁 `&&` / `||`）

每次新开终端先导入工具链环境变量：

```powershell
Set-Location 'd:\Antigravity\shanhe'
$env:JAVA_HOME = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'D:\Antigravity\.toolchain\gradle-home'
$env:GRADLE_OPTS = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897'
```

**命令 1（Gate 1 — 纯规则独立编译）**：
```powershell
New-Item -ItemType Directory -Force -Path build\tmp\pure_rules | Out-Null
$pureFiles = @('src\main\java\io\github\xize122\shanhe\api\ShanheConstants.java') + (Get-ChildItem -Recurse 'src\main\java\io\github\xize122\shanhe\rules' -Filter '*.java' | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d build\tmp\pure_rules $pureFiles
Write-Output ("PURE_JAVAC_OK count=" + $pureFiles.Count + " exit=" + $LASTEXITCODE)
```

**命令 2（Gate 2 & 3 — Gradle 编译 + 全量 89 项 JUnit 5 + 服务端准备）**：
```powershell
.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain
```

**命令 3（Gate 4 — Dedicated Server 启停防管道死锁脚本）**：
> ⚠️ PowerShell 重定向 `StandardOutput`/`StandardError` 时若不同步异步排水，子进程输出超过 ~4KB 会卡死！务必在 `Start()` 后立刻调用 `ReadToEndAsync()`：
```powershell
$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2\bin\java.exe'
$psi.Arguments = '@..\build\moddev\serverRunVmArgs.txt @..\build\moddev\serverRunProgramArgs.txt'
$psi.WorkingDirectory = 'd:\Antigravity\shanhe\run'
$psi.UseShellExecute = $false; $psi.RedirectStandardInput = $true; $psi.RedirectStandardOutput = $true; $psi.RedirectStandardError = $true
$proc = [System.Diagnostics.Process]::Start($psi)
$outTask = $proc.StandardOutput.ReadToEndAsync(); $errTask = $proc.StandardError.ReadToEndAsync()
Start-Sleep -Seconds 5; $proc.StandardInput.WriteLine('stop'); $proc.StandardInput.Flush()
$proc.WaitForExit(30000); $null = $outTask.Result; $null = $errTask.Result
Write-Output ("SERVER_EXIT=" + $proc.ExitCode)
```

**命令 4（Gate 5 — 有图形桌面后必跑的实机客户端验收）**：
```powershell
.\gradlew.bat runClient --no-daemon
```

### 4.3 Gate 5（`runClient`）手工实机验收清单（全部打勾后方可升格 `ASSETS.md`）

1. **物品栏与创造标签**：检查全 48 组方块与 46 组物品无紫黑缺块（Missing Model），持握手感/第一人称/第三人称角度自然。
2. **灵药园与《剪秋》**：放置 `meditation_mat`、`qi_lamp`、`seedling_basin`、`herb_drying_rack`、`spirit_farmland`（验证干/湿/注灵态）、三灵草及 `sword_rack`（空槽露底 + 放剑显剑与红铜挂签）。
3. **炉房状态**：验证 `alchemy_furnace` 0–5 档炉温与过火 15 档 `-22.5°` 抖盖；`qi_pillar` 0–4 档翠玉液位与朝向铜阀。
4. **谷中与阵法多态方块**：逐一测试 `guardian_eye`、`formation_hub`（3 档切换）、`spirit_root_stone`（右键显枝脉）、`starlight_lens` / `observatory_armillary`（夜晚点亮）、`spirit_beast_nest`（0/1/2 态）、`lightning_pillar`（引雷术/自然雷 `charge_level 0..3`）、`teleport_pad`（未配对断口 vs 配对闭环）及三档旗帜正常/红叉态。
5. **物品谓词切换**：验证 `fresh_xisui_herb`/`fresh_ninglu_flower` 3 档新鲜度、`low_spirit_stone` 空/余/满、`plain_iron_sword` 凡/灵/法宝/残胚。
6. **青玉书签 HUD**：检查左上角不挡原版血量、护甲、经验条与准星，打坐/灵气/真元变化流畅，触发魔道煞债时显示朱红 `[!]` 警告行。
7. **无光影 + 粒子最少 + 日夜对照 + 资源重载（`F3+T`）**：按 `F3+T` 重载资源后无材质残留、无报错。
8. **客户端退出重连 & 专服双人联调**：断线重连后所有设施状态与 HUD 读数完全还原。

### 4.4 工程与美术 7 大避坑备忘录

1. **MC `1.20.1` 方块模型 `rotation.angle` 硬规则**：JSON 中只允许 `-45`、`-22.5`、`0`、`22.5`、`45`；写其它角度进客户端直接解析崩溃。
2. **透明像素必加 `"render_type": "minecraft:cutout"`**：否则 1.20.1 客户端透明部分会糊成实心黑块。
3. **严禁概念图裁成 16×16 贴图，严禁把 `>64×64` 大图放入 `src/main/resources/`**：已由 `BatchB/C/D` 单元测试自动拦截。
4. **纯规则零污染**：绝不可在 `ShanheConstants.java` 或 `rules/**` 中 import MC/Forge 类。
5. **`.gitignore` 曾误杀 `/world/`**：仓库根 `.gitignore` 现已精准限定作用域，不要误改回宽松 `world/` 通配规则。
6. **`LowSpiritStoneItem` 堆叠安全**：任何充放能操作必须对堆叠物品先 `split(1)`，严禁整组同步覆盖 NBT 刷灵力。
7. **不可编造 `.ogg` 二进制或假事件**：未安装 Vorbis 编码器时不要写空文件或改后缀名假 `.ogg` 进 `assets/shanhe/sounds/`。

---

## 5. Phase 2 任务拆解与双 AI 并行防冲突方案

### 5.1 推荐模块工作包

| 包编号 | 负责内容 | 已有规则 / 设计基础 |
| --- | --- | --- |
| **`P2-1` 实机验收** | 桌面跑 `runClient` 走完 4.3 全部 8 项检查，截图归档至 `code-handoff/art/client-verify/`，把 `ASSETS.md` 升级为 `实机通过` | `Batch A–D` 全套模型/贴图/HUD |
| **`P2-2` 生物生态** | 实现 `ZhaoxiDeerEntity`（`LivingEntity` + AI + 基岩风层级模型 + 85 格送药接线 `ZhaoxiDeerDeliveryRule`），再拓展 24 灵兽妖兽 + 9 修士 + 8 首领 | `ATLAS.md` + [`ZhaoxiDeerDeliveryRule.java`](../src/main/java/io/github/xize122/shanhe/rules/creature/ZhaoxiDeerDeliveryRule.java) + `batch_c_zhaoxi_deer_sheet.png` |
| **`P2-3` 三劫与法术表现** | 实现 `HeavenlyTribulationManager`（WorldSavedData + `HeavenlyTribulationRule` + 断线重连包同步）、红尘心魔与山河天劫编排器、云龙负形与地面警告渲染、飞剑 `EntityRenderer`、188 法术粒子/音频事件 | `HEAVEN.md` · `SPELLS.md` · [`HeavenlyTribulationRule.java`](../src/main/java/io/github/xize122/shanhe/rules/tribulation/HeavenlyTribulationRule.java) · `batch-c/` 分镜 |
| **`P2-4` 八派百艺衣冠** | 配额恢复后补出 `batch_d_schools_robes_sheet.png`，注册 21 主修 + 6 百艺可穿戴法衣（接线 `RobeUpkeepRule` 与 `ShanheSpellCaster` 减耗判定） | `ATLAS.md` · `RobeUpkeepRule.java` |
| **`P2-5` 原创音频实件** | 在具备 `ffmpeg` / `oggenc` 环境录制/合成木、铜、玉、水、琴、笛、鼓 CC0 原创 `.ogg`，配全 `sounds.json` 与 `LICENSES.md` 许可表 | `WORLD.md` 第 4 节 · `sounds.json` |

### 5.2 双 AI 并行防冲突约定（仅在双 AI 同开时使用）

- **单集成者规则**：共享注册文件（`ShanheIds.java`、`ShanheBlocks/Items/Entities.java`、`ShanheNetwork.java`、`en_us/zh_cn.json`、`DEV_STATUS.md`）同一时刻**只允许 1 名主控（集成者）AI 修改**；并行 AI 各自建功能分支（如 `dev/p2-entities` 与 `dev/p2-vfx`），不得同时直接写 `dev/solo`。
- **目录硬隔离**：
  - **AI-A（生物与衣冠组）**：仅编辑 `rules/creature/`、`content/entity/`、`content/item/armor/`、`client/model/entity/`、`client/renderer/entity/`。
  - **AI-B（三劫与法术表现组）**：仅编辑 `rules/tribulation/`、`content/tribulation/`、`client/fx/`、`platform/network/fx/`、`assets/shanhe/sounds/`。
- **合并验收**：分别跑过各自单测后，由集成者在 `dev/solo` 统一注册与接线并重跑 **四门禁（Gate 1–4）**。

---

## 6. 项目负责人（人工）交接操作 SOP 与防翻车抽查表

如果你本人正要把工程交接给下一位开发者，或在 AI 额度耗尽时换另一个 AI 继续开发，**按以下 4 步操作即可零丢档、零冲突、零幻觉**：

### Step 1：交接前自己跑 1 次只读核对（10 秒）
在 `d:\Antigravity\shanhe` 打开 PowerShell 运行：
```powershell
git branch ; git status --short ; git log -n 3 --oneline
```
确认三件事：
1. 当前分支显示 `* dev/solo`；
2. `git status --short` 输出为空（无未提交半成品）；
3. `git log` 最顶部是已推送到远端的最新提交，且 `main` 未改动。

### Step 2：给下一个 AI 发第 7 节对应的交接提示词
- 不要口头只说“继续开发《山河问道》”，那样新 AI 会重新读 60 份策划文档浪费上下文甚至从头改掉既有架构。
- 直接复制 **第 7 节的对应模板（A/B/C/D）**，明确告诉它：**先读哪 3 个文件、当前哪些已完成、哪些明确没做、第一条要跑哪条验证命令**。

### Step 3：严格执行「5 小时额度 10% 止损线」
- 让 AI 每完成一个小模块就立刻提交并推送到 `dev/solo`；
- 一旦额度接近 **10%**（或生图/模型出现 429 限流），要求它**停止新开功能**，先确保测试全绿、更新 `DEV_STATUS.md`、提交并 `git push origin dev/solo` 后再暂停。

### Step 4：用下面 5 条“一眼识破翻车”抽查新 AI 的工作结果
1. **查分支**：问/看 `git branch`——如果它切去了 `main` 或准备合进 `main`，立刻叫停。
2. **查规则污染**：跑一遍命令 1（`javac --release 17` 仅编 `ShanheConstants + rules/**`）——如果报错 `net.minecraft.* does not exist`，说明它把 MC 代码污染进了纯规则层，必须退回重改。
3. **查虚假完成**：如果它没启动图形界面窗口跑 `runClient`，却把 `ASSETS.md` 改成 `实机通过` 或说“视觉效果已亲自进游戏确认”，立刻要求改回 `已接入（待实机客户端验证）` 和 `NOT_RUN`。
4. **查原策划文件保护**：跑 `git diff main -- README.md HANDOFF.md AGENTS.md ROADMAP.md docs code-handoff/art/HANDOVER.md`——如果在你未明确授权下改动了原策划正文，必须撤销。
5. **查增量提交**：要求每个阶段结束后都跑完整 **四门禁** 并给出一句可验证的 `PURE_JAVAC_OK` + JUnit 通过总数 + `SERVER_EXIT=0` 实测结果。

---

## 7. 4 套可直接复制使用的跨模型交接提示词模板

### 模板 A：在有图形桌面环境做 Gate 5 实机验收（最推荐第一步）

```text
请接手《山河问道》（MC 1.20.1 / NeoForge 47.1.106 / JDK 17），仓库 d:\Antigravity\shanhe，当前分支 dev/solo（切勿触碰 main@4178511 及原策划文档）。
请先依次阅读：
1) d:\Antigravity\shanhe\AGENTS.md
2) d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md
3) d:\Antigravity\shanhe\code-handoff\art\ASSETS.md

当前进度：M0–M16 + P0–P1 + PLAN_REVIEW 全服闭环与 Batch A–D（48/48 方块、46/46 物品、167 张 16×16 贴图、立体模型、青玉 HUD）均已通过 pure javac(57)、JUnit(89) 与 Dedicated Server(DONE) 验证；仅 Gate 5（runClient）仍为 NOT_RUN。
请严格按 FINAL_HANDOFF.md 第 4.2–4.3 节：
1) 设置 JDK17/GRADLE_USER_HOME/代理环境变量后，先复跑 .\gradlew.bat test --no-daemon；
2) 在本机启动 .\gradlew.bat runClient --no-daemon，逐项检查第 4.3 节 8 项实机画面、F3+T 重载、物品谓词、多态方块、青玉 HUD 与重连一致性；
3) 仅将亲眼在客户端确认无误的资产在 ASSETS.md 升格为「实机通过」，截图存 code-handoff/art/client-verify/（勿进 src/main/resources/），如发现渲染或模型 Bug 直接修复并重跑四门禁提交推送至 dev/solo。
```

### 模板 B：单 AI 开发 Phase 2 生物生态（从 `ZhaoxiDeerEntity` 起步）

```text
请接手《山河问道》（MC 1.20.1 / NeoForge 47.1.106 / JDK 17），开发分支 dev/solo（严禁修改 main@4178511 及原策划文档）。
请先阅读：
1) d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md
2) d:\Antigravity\shanhe\code-handoff\guides\GAMEPLAY_FOOLPROOF_GUIDE.md
3) d:\Antigravity\shanhe\code-handoff\art\ATLAS.md 与 d:\Antigravity\shanhe\code-handoff\art\batch-c\batch_c_zhaoxi_deer_sheet.png

当前已有基础：纯规则 ZhaoxiDeerDeliveryRule.java（85 格三段送药、4 眼耐力、断桥不瞬移急停、单次实交接）及 SpiritBeastNestBlock STAGE 0..2 状态已通过测试。
你的任务：
1) 保持 ZhaoxiDeerDeliveryRule 零 MC 依赖不变；
2) 新增 ZhaoxiDeerEntity（LivingEntity、实体注册表与 SpawnPlacement/卵）、基岩风格骨骼实体模型与 EntityRenderer，贴合月白短毛、石青玉角、黑蹄、葫芦铃与 4 眼药囊规格；
3) 接入真实寻路送药与 SpiritBeastNestBlockEntity/药柜交接，编写对应 JUnit/GameTest 校验，跑通全部四门禁并提交推送到 dev/solo。
```

### 模板 C：单 AI 开发 Phase 2 三劫服务端编排与客户端演出

```text
请接手《山河问道》（MC 1.20.1 / NeoForge 47.1.106 / JDK 17），开发分支 dev/solo（严禁修改 main@4178511 及原策划文档）。
请先阅读：
1) d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md
2) d:\Antigravity\shanhe\code-handoff\art\HEAVEN.md
3) d:\Antigravity\shanhe\code-handoff\art\BATCH_C_REPORT.md 第 3 节（缺口清单）及 batch-c 分镜板

当前已有基础：HeavenlyTribulationRule.java（九重雷劫纯状态机、T=100% 前零提前落雷、8 重断供、断线冻结与重连防重播）、LightningPillarBlock(CHARGE_LEVEL 0..3)、GuardianEyeBlock(ACTIVE) 已通过单测。
你的任务：
1) 严格遵循「先有真实事件，再做客户端演出；禁止假雷/毁建筑/极简粒子>0」底线；
2) 为九霄雷劫 1–9 重构建 SavedData 持久化服务端编排器与断线重连恢复协议，同步警告进度、分流与断供坐标包；
3) 在 client/ 层构建 3 档画质适配（极简 0 粒子仍全信息可读）的地面铜角/尖齿/分流箭/横杠渲染器与高空负形云龙投影；
4) 完成全部四门禁测试、更新交接记录并推送至 dev/solo。
```

### 模板 D：双 AI 并行协作启动提示词（需配合独立子分支）

```text
【分工说明：本轮采用双 AI 并行开发，最后合并至 dev/solo】
公共规则（两人必须遵守）：先读 d:\Antigravity\shanhe\AGENTS.md 与 d:\Antigravity\shanhe\code-handoff\FINAL_HANDOFF.md 第 5.2 节；严禁修改 main@4178511 与原策划文档；rules/** 与 ShanheConstants.java 严禁引入 MC/Forge 依赖。

- 【AI-1（负责生物与八派衣冠）】：在分支 dev/p2-entities 工作。只创建和编辑 rules/creature/**、content/entity/**、content/item/armor/**、client/model/entity/**、client/renderer/entity/**；如遇需要写入 ShanheIds/ShanheItems/lang，将新增条目列表输出到 code-handoff/p2_entities_manifest.md，勿直接改共享注册文件。
- 【AI-2（负责三劫编排、法术演出与原创音频）】：在分支 dev/p2-vfx 工作。只创建和编辑 rules/tribulation/**、content/tribulation/**、client/fx/**、platform/network/fx/**、assets/shanhe/sounds/**；共享包与 sounds.json 增量清单写到 code-handoff/p2_vfx_manifest.md。

各自完成后跑通 PURE_JAVAC_OK 与各自新增 JUnit 测试并汇报分支提交哈希，由集成者在 dev/solo 统一合入共享注册表并重跑全部四门禁。
```
