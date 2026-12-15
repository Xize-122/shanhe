# Batch A（点灯）工程修复与美术重构交付报告

> **严格区分口径**：本报告严格区分**已有玩法代码修复**、**美术定稿母版**、**已接入游戏工程的 16×16 贴图与立体模型**、**仍待制作项**以及**实际运行过的验收门禁**。**在无桌面环境执行 `runClient` 前，不宣称任何视觉实机验收通过。**

[返回制作交接总纲](HANDOVER.md) · [总纲](../ART_DIRECTION.md) · [逐件资产表](ASSETS.md) · [代码一致性简评](../PLAN_REVIEW.md)

---

## 1. 已有代码修复与状态升级（对应 `PLAN_REVIEW.md` 三笔核心账 + `sounds.json`）

1. **修复账 1：私有保底不再流入公用灵柱**
   - 修改 [`QiLampRule.java`](../../src/main/java/io/github/xize122/shanhe/rules/qi/QiLampRule.java) 与 [`QiLampBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/QiLampBlockEntity.java)，独立累计公共气源贡献量 `publicContributedQi`（持久化键 `public_contributed_qi`，兼容旧存档回退）。
   - `tryCompleteInduction()` 回送量严格按 `min(4, max(0, publicContributedQi - 8))` 结算；纯个人呼吸保底完成 12 轮教学后，`returnedToWorld == 0`，公用气柱增量为 `0`。
2. **修复账 2：防拆阀重置灵脉 & 灵石堆叠倍增/清空修复**
   - 修改 [`EarthQiSavedData.java`](../../src/main/java/io/github/xize122/shanhe/content/worlddata/EarthQiSavedData.java) 与 [`FlowValveBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/FlowValveBlockEntity.java)：调息阀通过 `findAttachedVeinSourcePos()` 优先绑定邻接 `vein_core`（次选 `vein_tap_stone`）并将 `VeinAndValveRule` 状态持久化到 `EarthQiSavedData` 的 `vein_pools` 中；拆阀重放不再重置储量回 180，双阀接同一脉源时在同一轮按 `sourceKey` 去重，共享上限。
   - 修改 [`QiPillarBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/QiPillarBlockEntity.java) 与 [`LightningPillarBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/LightningPillarBlockEntity.java)：手持多枚堆叠下品灵石充能/放能时先拆分单枚（`split(1)`）再入包或掉落，避免整叠被同步改写或清空。
3. **修复账 3：结丹第 48 轮接力实服与单测共路径对齐**
   - 新增零 MC/Forge 依赖纯规则 [`RoundQiSettlementRule.java`](../../src/main/java/io/github/xize122/shanhe/rules/qi/RoundQiSettlementRule.java)，并将 [`ShanheWorldEvents.java`](../../src/main/java/io/github/xize122/shanhe/platform/event/ShanheWorldEvents.java) 接入同一结算函数 `settleLocalProviders(...)`：
     - 自然小脉常规余量（如 1–20 轮需求 7、自然供给 8 的 +1/轮）与地气余量一并被动充入同区块晶柱（第 20/40/47 轮精确为 `130 / 70 / 21`）；
     - 双槽/单槽释灵座先于储灵晶柱放能（第 48 轮插满石即以 4/轮分担，60 轮结束石余 `28`、柱归 `0`）；
     - `GC:` 结丹需求先做原子足额预检：若可达供气仍不足当前轮费用，不扣释灵座灵石与晶柱储量，并释放该失效轮次所占公共自然份额给同轮丹炉（第 51 轮结丹原子失败，二阶回灵散仍按第 54 轮正常出丹）。
4. **修复 `sounds.json` 失效事件映射**
   - [`sounds.json`](../../src/main/resources/assets/shanhe/sounds.json) 4 条声音事件全部改为合法 MC `1.20.1` `"type": "event"` 事件映射（`block.amethyst_block.chime`、`block.beacon.activate`、`block.wool.place`、`entity.player.attack.sweep`），保留字幕键。
5. **升级状态读数属性（支撑无着色器纯模型表达真实数值）**
   - [`QiPillarBlock.java`](../../src/main/java/io/github/xize122/shanhe/content/block/QiPillarBlock.java) + [`QiPillarBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/QiPillarBlockEntity.java)：新增 `FACING`（四向朝向）与 `FILL_LEVEL`（`0..4` 对应 `0 / 1..80 / 81..160 / 161..240 / 241..320`）。
   - [`AlchemyFurnaceBlock.java`](../../src/main/java/io/github/xize122/shanhe/content/block/AlchemyFurnaceBlock.java) + [`AlchemyFurnaceBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/AlchemyFurnaceBlockEntity.java)：将 `HEAT_BAND` 扩展为 `0..5`，精确对应 [`WORLD.md`](WORLD.md) 炉温六档（`0 / 1–3 / 4–7 / 8–11 / 12–14 / 15`），并在过火最高档呈现抖盖告警。

---

## 2. Batch A 设计定稿母版（存于 `code-handoff/art/batch-a/`，未打入 JAR）

- 工程四视图定稿板：[batch_a_orthographic_sheet.png](batch-a/batch_a_orthographic_sheet.png)（引气盏四视图、双层编草靛布蒲团、四窗铜阀储灵晶柱、三足双耳齿尺炼丹炉芯、素铁青锋剑四态）
- 七组色板与灰度明度对照试片：[batch_a_material_swatches.png](batch-a/batch_a_material_swatches.png)
- 全部 26 张 16×16 贴图彩色 / Alpha 剪影 / BT.709 灰度审计表：[batch_a_pixel_audit.png](batch-a/batch_a_pixel_audit.png)

---

## 3. 已重制并接入工程的资源清单（`ASSETS.md` 状态：`已接入（待实机客户端验证）`）

均按 [`ART_DIRECTION.md`](../ART_DIRECTION.md) 七组矿彩/金属/玉/火/月白像素手绘重制（非概念图裁切），严格限制在 1 格 `0..16` 立体体素边界内：

| 资产 | 新制贴图（16×16 RGBA） | 新制/重构模型与 BlockState |
| --- | --- | --- |
| **B01 `meditation_mat`** | `meditation_mat_top`, `meditation_mat_occupied`, `meditation_mat_side` | `models/block/meditation_mat.json`, `meditation_mat_occupied.json`（双层编草宽边 + 靛布下沉中心 + 月白内圈绣线） |
| **B02 `qi_lamp` + I41 `copper_lamp_cup`** | `qi_lamp_wood`（粗陶+三截旧铜）, `qi_lamp_charcoal`, `qi_lamp_core_{off,low,high,full}`, `item/copper_lamp_cup` | `blockstates/qi_lamp.json`（8 态）、`models/block/qi_lamp_{0..3}.json`、`qi_lamp_gathering_{0..2}.json`（北面清晰缺口 + 分段亮起三截铜片 + 采集月白气丝） |
| **B09 `alchemy_furnace`** | `alchemy_furnace_body`, `alchemy_furnace_top`, `alchemy_furnace_front_{0..5}`（6 档齿尺与炉芯 + 第 5 档锯齿告警边） | `blockstates/alchemy_furnace.json`（24 态：`facing × heat_band=0..5`）、`models/block/alchemy_furnace_{0..5}.json`（三足、双耳方环、6 档递进升盖、温区 15 `-22.5°` 抖盖告警） |
| **B22 `qi_pillar`** | `qi_pillar`, `qi_pillar_valve`, `qi_pillar_jade_empty`, `qi_pillar_jade_full` | `blockstates/qi_pillar.json`（20 态：`facing × fill_level=0..4`）、`models/block/qi_pillar.json` + `qi_pillar_{0..4}.json`（铜石底座/顶盖/四角柱框/正面独立铜阀轮/四窗逐段升高翠玉柱） |
| **I24 `plain_iron_sword`** | `item/plain_iron_sword`, `_spirit`, `_fabao`, `_damaged`（四态直刃、斜磨痕、单断铜环、三段错金环+朱绳、钝缺崩刃） | 现有 `models/item/plain_iron_sword*.json` 与 `ShanheClientSetup` 谓词精确匹配 |

---

## 4. 仍待制作清单（本批未覆盖）

- **B03–B08、B10–B21、B23–B48（其余 44 组方块）与其余 44 组独立物品**：仍使用原占位贴图/模型，[`ASSETS.md`](ASSETS.md) 保持 `待重制`。
- **Batch B（剪秋剑路分镜、实田作物与水波粒子）、Batch C（问天三劫导演演出、照溪鹿与九重雷龙）、Batch D（188 门法术实装演出、21 主修/6 百艺衣冠、生物实体、青玉书签 HUD 重绘、原创音频实件）**：尚未开工。

---

## 5. 五门禁实跑口径（Batch A 最终提交前实测）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED** — `javac --release 17 -encoding UTF-8` 编译 `52` 个纯 Java 文件（`ShanheConstants.java` + `rules/**/*.java`），输出 `PURE_JAVAC_OK count=52`，exit `0`。
2. **Gradle Build & Reobf Packaging**：**PASSED** — `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` 成功（`BUILD SUCCESSFUL in 20s`），产出 `build/libs/shanhe-0.1.0-alpha.jar`（`694,398` 字节）。
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED** — `74 passed, 0 failed, 0 skipped`（共 `27` 个测试类，含新增 [`PlanReviewThreeFixesTest`](../../src/test/java/io/github/xize122/shanhe/rules/qi/PlanReviewThreeFixesTest.java) 3 项测试）。
4. **Dedicated Server Boot & Clean Stop**：**PASSED** — `run/` 下启动专用服：`Done (1.857s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`stop` 退出 `SERVER_EXIT=0`；`run/logs/latest.log` 中无 `shanhe` / recipe / loot / worldgen / `BiomeModifier` / `Sounds` 相关报错。
5. **GUI Client Launch & 手动客户端视觉/重登联调**：**NOT_RUN**（无图形桌面运行环境，未启动 `.\gradlew.bat runClient --no-daemon` 验证渲染效果、光影、灰度可读性与客户端交互）。

## 6. 下一接手建议

1. 如当前机器有图形桌面环境，优先执行 `.\gradlew.bat runClient --no-daemon`，放置并交互验证 Batch A 四套方块/四态青锋剑在不同光照（白天/夜晚/下雨/洞穴/最低粒子）与旋转/充能/过火状态下的表现，通过后再将 `ASSETS.md` 中 `B01/B02/B09/B22/I24/I41` 推进至 `实机通过`；
2. 无桌面环境或视觉验收完成后，按 [`HANDOVER.md`](HANDOVER.md) 第 3 节顺序推进 **Batch B（剪秋：剑匣/灵田三草与四态剑路分镜）** 或 **专用服双人复验三笔账**。
