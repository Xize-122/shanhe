# Batch D（全量资产重制、青玉 HUD 与规则补齐）交付报告

> **严格区分口径**：至此 `ASSETS.md` 中**全部 48 组方块与 46 组独立物品（共 167 张逐像素 16×16 贴图及全套立体模型）已 100% 重制并接入工程**，同时完成青玉书签 HUD 重绘与九霄雷劫/照溪鹿纯规则骨架。所有美术进度严谨标为 **`已接入（待实机客户端验证）`**；对**外部生图模型配额触限（`batch_d_schools_robes_sheet.png`）、缺失本地 Vorbis 编码器（`.ogg`）及 Phase 2 实体/服务端编排器**如实登记，绝不掩盖缺口。

[返回制作交接总纲](HANDOVER.md) · [最终交接文书](../FINAL_HANDOFF.md) · [逐件资产表](ASSETS.md) · [Batch C 报告](BATCH_C_REPORT.md)

---

## 1. Batch D 母版定稿与灰度审计表（存于 `code-handoff/art/batch-d/`，不入 JAR）

- **洞府与矿石设施 3×2 正交工程板**：[batch_d_facilities_orthographic.png](batch-d/batch_d_facilities_orthographic.png)（无文字/无水印，包含炼器三件套、三阶阵旗、导灵管件、符道/百工/藏经台、耐火烟道热砖与矿脉晶簇；注：原案 Cell 4 藏经架与 Cell 6 星铁矿细节的二轮修图因生图模型 429 配额耗尽未续跑，已由手工 16×16 贴图严格按 `ASSETS.md` 逐像素准确补全空简槽与散星银叶）
- **八派衣冠 & 六艺服饰板（`batch_d_schools_robes_sheet.png`）**：**因外部 `image-generator` 触及 HTTP 429 `RESOURCE_EXHAUSTED` 配额上限（约 3h28m 后恢复），本轮未伪造占位图**，已列入 [`FINAL_HANDOFF.md`](../FINAL_HANDOFF.md) Phase 2 待补清单。
- **71 张 Batch D 16×16 贴图三列灰度审计表**：[batch_d_pixel_audit.png](batch-d/batch_d_pixel_audit.png)（彩色 \| Alpha 剪影 \| BT.709 灰度）

---

## 2. 本批重制资源与功能增量

1. **71 张逐像素 16×16 RGBA 贴图（补齐 `ASSETS.md` 最后 `29` 组方块 + `31` 组独立物品 -> `48/48` 方块 & `46/46` 物品 100% 重制）**：
   - **38 张方块贴图**：`small_flag_{pole,cloth,cloth_fault}`、`gathering_eye_{base,top_off,top_on}`、`forging_furnace_{body,front_off,front_on}`、`spirit_ore`、`deepslate_spirit_ore`、`refractory_brick`、`spirit_flue`、`stone_pedestal_base`、`copper_heat_boot`、`release_pedestal_single{,_charged}`、`spirit_spring_stone`、`release_pedestal_double`、`flow_valve`、`vein_tap_stone`、`artificial_crystallizer`、`spirit_gold_base`、`spirit_copper_wire`、`forging_anvil`、`spring_quench_trough`、`spirit_flag{,_fault}`、`treasure_flag{,_fault}`、`talisman_desk`、`puppet_workbench`、`scripture_shelf`、`budding_spirit_rock`、`vein_core`、`spirit_cluster`、`spirit_gold_ore`、`star_iron_ore`。
   - **33 张物品贴图**：`I10–I23`、`I25 low_spirit_stone{,_partial,_full}`（兼容 `qi_fill` 谓词）、`I26–I40`、`I46 plain_wood_pouch`。
2. **立体 `cutout` 3D 模型与故障旗 BlockState 修复**：
   - 新增 `spirit_flag_fault.json`、`treasure_flag_fault.json` 并修复 `blockstates/{spirit_flag,treasure_flag}.json` 的 `fault=true` 垂旗红叉绑定；重构 `small_flag{,_fault}`、`gathering_eye_{off,on}`、`forging_furnace_{off,on}`、`release_pedestal_single{,_charged}`、`release_pedestal_double`、`flow_valve`、`artificial_crystallizer`、`spirit_copper_wire`、`forging_anvil`、`spring_quench_trough`、`talisman_desk`、`puppet_workbench`、`scripture_shelf`、`spirit_cluster{,_0..3}`、`copper_heat_boot`、`spirit_flue`。
3. **青玉书签常驻 HUD 重构（[`ShanheHudOverlay.java`](../../src/main/java/io/github/xize122/shanhe/client/ShanheHudOverlay.java)）**：
   - 左上角折叠青玉书签底框（`#101828` 深墨底 + `#BD8140` 古铜细边 + `#176972` 石青书脊 + 右上角翡翠折角）。
   - 新增带中点刻度槽的**灵气横尺**（`#52BE96/#D8FFDD`）与**真元横尺**（`#FFDB88`）；存在魔道煞债时书脊切朱红 `#CD3B30` 并点亮 `[!]` 单色可读带锁缺口警告行。
4. **2 个零 MC 依赖纯权威规则（纯规则类增至 `57` 个）**：
   - [`HeavenlyTribulationRule.java`](../../src/main/java/io/github/xize122/shanhe/rules/tribulation/HeavenlyTribulationRule.java)：九霄雷劫 1–9 重状态机，严格禁止 `T=100%` 前提前放雷，建模第 8 重断供与恢复，并实现断线冻结 + 重连后场地/权限/器物/供给复核（不重播已过劫次、失败保已过劫）。
   - [`ZhaoxiDeerDeliveryRule.java`](../../src/main/java/io/github/xize122/shanhe/rules/creature/ZhaoxiDeerDeliveryRule.java)：照溪鹿 85 格三段送药，仅在实际分段完成扣 4 眼耐力、断桥停在最末整板（不瞬移）、实到达后药袋单次干瘪并响铃一次。
5. **音效现状如实记录**：
   - 本机环境未安装 `ffmpeg` / `oggenc` / `sox` Vorbis 编码器，故严禁写入伪造/损坏 `.ogg` 二进制；[`sounds.json`](../../src/main/resources/assets/shanhe/sounds.json) 保留 4 条已通过 Dedicated Server 与单测验证的原版事件映射，将原创乐器 `.ogg`（木/铜/玉/琴笛箫鼓）交接至 Phase 2 桌面制作阶段。

---

## 3. 五门禁实跑口径（Batch D 最终提交前实测）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED** — `javac --release 17 -encoding UTF-8` 编译 `57` 个纯 Java 文件（`ShanheConstants.java` + `rules/**/*.java`），输出 `PURE_JAVAC_OK count=57`，exit `0`。
2. **Gradle Build & Reobf Packaging**：**PASSED** — `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` 成功（`BUILD SUCCESSFUL in 26s`），产出 `build/libs/shanhe-0.1.0-alpha.jar`（`794,645` 字节）。
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED** — `89 passed, 0 failed, 0 skipped`（共 `31` 个测试类，含新增 [`BatchDAssetsHudAndRulesTest`](../../src/test/java/io/github/xize122/shanhe/rules/BatchDAssetsHudAndRulesTest.java) 4 项校验）。
4. **Dedicated Server Boot & Clean Stop**：**PASSED** — `run/` 下启动专用服：`Done (2.463s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`stop` 退出 `SERVER_EXIT=0`；`run/logs/latest.log` 中 `NON_COREMOD_ERRORS=0`（无 `shanhe` / recipe / loot / worldgen / sound / command / model / blockstate 报错）。
5. **GUI Client Launch & 手动客户端视觉/重登联调**：**NOT_RUN**（无图形桌面运行环境，未启动 `.\gradlew.bat runClient --no-daemon` 验证渲染、HUD、灰度与客户端交互）。
