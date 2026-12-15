# 《山河问道》玩法与代码傻瓜式设计指导（给任何 AI 模型照抄执行）

> **读完这一页，就能知道代码在哪、哪些规则绝不能改坏、哪些系统已经实装、哪些还只停在文档里，以及每写完一行怎么用 3 条命令验出真假。**

[总控台](README.md) · [旧工程交接](../CODE_HANDOFF.md) · [代码一致性简评](../PLAN_REVIEW.md) · [运行总账](../../DEV_STATUS.md)

---

## 1. 三层架构图（看图放文件，绝对不能串层）

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 层 1：纯规则层（零 MC / 零 Forge / 零客户端依赖，必须能单独 javac 编译）        │
│ 位置：api/ShanheConstants.java + rules/**/*.java（当前共 55 个 .java 文件）   │
│ 职责：所有数值、境界/配方定义、守恒状态机、EarthQiDistributor、RoundQiSettlementRule│
├─────────────────────────────────────────────────────────────────────────┤
│ 层 2：服务端权威层（方块 / 实体 / Capability / SavedData / 事件 / 网络 / 指令） │
│ 位置：content/** + platform/**                                            │
│ 职责：每 20 tick（1 轮）驱动规则层，保存 NBT/SavedData，校权、扣物并下发同步包   │
├─────────────────────────────────────────────────────────────────────────┤
│ 层 3：客户端表现层（只读缓存，严禁反向改写服务端结果或伪造进度）                 │
│ 位置：client/** + resources/assets/shanhe/**                             │
│ 职责：ShanheClientSetup 谓词、ShanheHudOverlay HUD、3D 模型与 16×16 贴图渲染 │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 2. 八条防呆守恒铁律（常见写错方式 vs 唯一正确做法）

| # | ❌ 常见写错方法（会制造刷物/死锁 Bug） | ✅ 唯一正确做法（必须照此实现） |
| --- | --- | --- |
| **1** | 在 `setRemoved()` 中清零 `QiLampRule` 进度；或在方块掉落 `loot_table` 用 `copy_nbt` 保存教学气 | **拆块（`onRemove` 真移块）**调用 `disperseOnBreak()` 散去未完成气且掉落物**绝对禁止 `copy_nbt`**；**区块卸载/重登（`setRemoved`）**保留进度且不补离线轮次 |
| **2** | 用 `EarthQiColumnRule` 结算后把 `个人呼吸保底(1/轮)` 当作普通公共气在完成时 `returnQiToWorld(4)` 回送公用灵柱 | 严格使用 `QiLampRule.publicContributedQi` 记账：只有真正抽自公共气源的部分超过 `8` 才回送（`min(4, max(0, publicContributedQi - 8))`），纯个人保底回送为 `0` |
| **3** | 在 `FlowValveBlockEntity` 自身字段存 `180` 储量，或仅按阀坐标去重 | `FlowValve` 必须通过 `findAttachedVeinSourcePos()`（优先邻接 `vein_core`，次选 `vein_tap_stone`）绑定至 `EarthQiSavedData.veinPools` 持久化池，**拆阀再放不重置**，同源多阀按 `sourceKey` 每轮只步进一次 |
| **4** | 对 `held.getItem() instanceof LowSpiritStoneItem` 直接调 `setQi(held, ...)`，不检查数量 | 当 `held.getCount() > 1` 时必须先拆出 1 枚（`shrink(1)` / `split(1)` 并写新物品塞回背包或掉落），防止 64 颗灵石一键倍增或集体清空 |
| **5** | 单元测试单独写一套供需循环，而 `ShanheWorldEvents` 另写一套顺序不同的循环 | **一律共用 [`RoundQiSettlementRule.settleLocalProviders(...)`](../../src/main/java/io/github/xize122/shanhe/rules/qi/RoundQiSettlementRule.java)**：自然脉余量充本地晶柱；**释灵座优先于晶柱放能**；`GC:` 结丹需求**原子足额预检**（不够就不扣石不扣柱并释放占用的自然份给丹炉） |
| **6** | 同一轮内为每个消费者分别调用 `valve.stepRound` / `pedestal.stepRelease`，造成单轮上限乘 N 倍 | 每个提供者每轮有唯一 `budget`（单槽 `4`、双槽 `8`、晶柱 `8`、小脉常 `6`/强 `12`），用预算对象传给 `RoundQiSettlementRule` 统一扣减 |
| **7** | 给 `budding_spirit_rock` 或 `vein_core` 配常规方块掉落，或允许精准采集无限重放 | 母晶/脉芯战利品表**必须为空**，且产簇与破坏均须登记到 [`WorldSourceSavedData`](../../src/main/java/io/github/xize122/shanhe/content/worlddata/WorldSourceSavedData.java) 配额锁（每块母晶限产 `10` 簇） |
| **8** | 允许漏斗从任意面抽走正在炼制的半成品丹药，或多人同取炉产物翻倍 | 在制槽完全隐藏于 `IItemHandler` 外；底部漏斗默认关闭授权；交付必须经 [`FurnaceAccessPolicy.commitOutputOnce`](../../src/main/java/io/github/xize122/shanhe/rules/furnace/FurnaceAccessPolicy.java) 原子提交 |

---

## 3. 核心数值死记表（100% 对齐 [`ShanheConstants.java`](../../src/main/java/io/github/xize122/shanhe/api/ShanheConstants.java)）

| 系统 | 核心硬数字（禁止私自魔改） |
| --- | --- |
| **时钟与周天** | `1 轮 = 20 有效刻`（1 秒）；`1 大结算周期 = 1,200 有效刻`（60 轮）。离线/睡觉**0 补轮** |
| **普通地气（按区块列）** | 单柱容量 `120`，每轮自然恢复 `2`，常规出力上限 `2/轮`（同区块多层共享同一份） |
| **引气入门** | 目标 `12`（普通地气 `6` 轮），完成送回公共 `4`（上限受 `publicContributedQi` 制约），本人留存 `8` 余量；地气枯竭时个人呼吸保底 `1/轮` |
| **灵药三草与新鲜度** | 育种盆耗气 `6`（`3` 轮）；灵田作物每阶耗气 `2`；鲜草保鲜 `600` 轮（`12,000` 刻）；药架阴干 `120` 轮 / 手干 `20` 轮 |
| **炼丹炉（`0..15` 温区）** | 一阶单炉上限温 `7`（`暖息散` 6温/30轮/2气）；二阶三才上限 `11`（`回灵散` 9温/54轮/3气/产2；`筑基辅丹` 9温/40轮/3气）；三阶八卦上限 `15`（`凝婴露`/`淬体灵药` 12温）；温养上限 `30` 轮，复温付 `2` 热；过火连 `3` 轮废渣；70% 可提前开炉结算 |
| **灵石 / 释灵座 / 晶柱** | 下品灵石容量 `80`；单槽释灵座 `4/轮`（仅空壳可底抽）；双槽 `8/轮`；晶柱容量 `320`、单向上限 `8/轮`（同轮不可既充又放）；小脉容量 `360`（初存 `180`、常 `6`/强 `12`、低于 `25%=90` 锁死、回升 `50%=180` 解锁）；人工结晶 `5/轮 × 20 轮` 得满石 `80` |
| **阵法与中继** | 旗距 `<=8` 格，小旗 `4`、灵旗/宝旗按两端 `min`；聚灵眼最大入流 `16`，每跳实传扣 `1` 路耗；护山阵眼应急池 `48` |
| **筑基 & 金丹 60 轮走账** | 筑基消耗 `60` 个人灵气（失败冷却 `30` 轮）。金丹共 `60` 轮三段每轮 `4 / 8 / 12`（总 `480`）；典例（初柱 `110`+常供 `8`+同步二阶炉 `3/轮`）：第 `20` 轮柱 `130`、第 `40` 轮 `70`、第 `47` 轮 `21`；第 `48` 轮插满石成功且石余 `28` 柱归 `0`；无援第 `51` 轮原子失败且炉第 `54` 轮照常出 `2` 回灵散 |
| **剑道 / 灵根 / 魔道煞债** | 《剪秋》消耗 `6` 气（范围 `3` 格）；空白玉简录路 `21`（筑基）/ `42`（金丹）；剑架缓充 `64`；灵根效率 `130 / 115 / 105 / 95 / 85%`（仅个人炼化）；法衣维持最低 `>=1/轮`；魔道煞债 `1.5x` 牛奶不消、死亡/跨维保留 |

---

## 4. 「已写代码 vs 仅在策划」真假边界表（动手前必看！）

| 已经写进代码并通过测试/专服验证（可直接改用） | 目前**仅存在于 `docs/*.md` 与美术分册**（代码里**还没有**！） |
| --- | --- |
| 11 阶境界枚举与真元/灵气/煞债账本（`CultivationLedger` + `CultivationProvider`） | 元婴–飞升期突破仪式与天劫实机事件（9 重雷劫 / 红尘心魔劫 / 山河天劫） |
| `48` 个核心方块（含三阶丹炉/器台、六艺台、矿石、晶洞母晶）与 `23` 种 BlockEntity | 其余 `180` 门法术实机释放管线与第 3 轨模块化自创法术载体实体 |
| 炼丹（含分段温区与营火/灵魂营火/熔岩热源）、炼器、灵草、初阶阵法中继/护山阵眼/阵枢、传送台与傀儡权限、藏经架、引雷柱、星光镜与浑天仪、剑与《剪秋》（含金丹 4 株）/剑架托付巡田、残胚重铸、全境站立/打坐回灵与 1:1 煞债清偿、8 派首术实装（`/shanhe cast`）、`RoundQiSettlementRule` | `24` 种灵兽与妖兽实体、`9` 类正魔散修人形生态、`8` 大阶段 BOSS 实体与 AI、客户端动画渲染器 |
| `spirit_ore` / `spirit_gold_ore` / `star_iron_ore` / `spirit_vein_geode` / `qingxi_herb_cottage.nbt` 世界生成 | 《倒溪》秘境与太虚灵界实际 Minecraft `DimensionType` / 浮岛地形 |
| `/shanhe status` / `focus` / `cast` / `furnace` / `sword_rack` / `pad` / `puppet`、`ShanheHudOverlay`、Batch A 重绘 26 张贴图与模型 | `65` 件佩饰的 2 格饰品位系统、JEI / Patchouli 联动指南 |

> **规则**：遇到右侧“还没有”的功能却要做相关表现或任务时，**禁止假装已有事件已经触发！** 要么在纯规则 + 服务端层先实现真实事件再对接表现，要么先输出离线设定/分镜并在交接里白纸黑字列出缺口文件名与行号。

---

## 5. 新增或修改玩法的傻瓜 6 步 SOP + 复现命令（Windows PowerShell 5.1）

1. **查边界**：读 `ShanheConstants.java`、对应 `rules/<域>/*.java` 与 `ShanheWorldEvents.java` 确认是否已有现成规则或事件。
2. **先写纯规则 + 单测**：先改或新增 `rules/**` 纯 Java 类（**严禁 import MC/Forge**），再写 JUnit 5 单测。
3. **接线服务端**：把纯规则接到 `Block` / `BlockEntity` / `Item` / `SavedData` / `ShanheWorldEvents` / `ShanheNetwork`，同步检查 `onRemove` vs `setRemoved` 与堆叠拆分 `split(1)`。
4. **独立编译纯规则（门禁 1）** → **全量 Gradle 构建与单测（门禁 2 & 3）** → **专用服启动与无报错退出（门禁 4）**。
5. **诚实汇报门禁 5（`runClient`）**：有桌面前如实执行并看截图；无桌面环境**必须**写明 `GUI Client Launch: NOT_RUN`。
6. **只提交推送到 `dev/solo`**，按 [`AGENTS.md`](../../AGENTS.md) 提交格式写清 `做了什么` / `实际跑了什么及结果` / `下一步` / `Next-Verify:`，更新 [`DEV_STATUS.md`](../../DEV_STATUS.md)。

### 一键复现命令（PowerShell 5.1，禁止 `&&`）

```powershell
# 1. 环境初始化（每次新 Shell 必跑）
$env:JAVA_HOME = 'D:\Antigravity\.toolchain\jdk\jdk-17.0.21.1+2'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'D:\Antigravity\.toolchain\gradle-home'
$env:GRADLE_OPTS = '-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=7897 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=7897'
Set-Location 'd:\Antigravity\shanhe'

# 2. 门禁 1：纯规则零依赖独立编译
$out = Join-Path $env:TEMP 'shanhe_pure_out'
if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Path $out | Out-Null
$pure = @('src\main\java\io\github\xize122\shanhe\api\ShanheConstants.java') + (Get-ChildItem 'src\main\java\io\github\xize122\shanhe\rules' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d $out $pure

# 3. 门禁 2 & 3：全量编译、打包与 JUnit 5 测试 + 准备专用服
.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain

# 4. 门禁 5（仅图形桌面环境下执行）：
.\gradlew.bat runClient --no-daemon
```
