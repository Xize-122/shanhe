# Batch B（剪秋）美术重构、离线分镜与实服事件缺口交付报告

> **严格区分口径**：本报告严格区分**已有服务端玩法闭环（含 `3197828`）**、**美术定稿与离线分镜母版**、**已接入游戏工程的 42 张 16×16 贴图与立体模型**、**客户端表现待补事件缺口**以及**实际运行过的验收门禁**。**在无桌面环境执行 `runClient` 前，不宣称任何视觉实机验收通过。**

[返回制作交接总纲](HANDOVER.md) · [总纲](../ART_DIRECTION.md) · [逐件资产表](ASSETS.md) · [法术册](SPELLS.md) · [Batch A 交付报告](BATCH_A_REPORT.md)

---

## 1. Batch B 设计定稿母版与离线分镜（存于 `code-handoff/art/batch-b/`，未打入 JAR）

- 工程四视图定稿板：[batch_b_orthographic_sheet.png](batch-b/batch_b_orthographic_sheet.png)（方足歪口陶沿育种盆、暗雪松配竹节阴干灵药架、三档垄沟灵田及三草、黑红木皮衬温养剑架空槽与实剑挂签）
- 《剪秋》四株离线 6 格分镜图：[batch_b_jianqiu_storyboard.png](batch-b/batch_b_jianqiu_storyboard.png)（起手金色预瞄平线 → 第一株成熟穗俯首实落 → 第二株未熟短横保留 → 第三株已被抢收空株微风掠过 → 第四株近篱折返半弯月收弧 → 青锋归架挂签）
- 全部 42 张 16×16 贴图彩色 / Alpha 剪影 / BT.709 灰度审计表：[batch_b_pixel_audit.png](batch-b/batch_b_pixel_audit.png)

---

## 2. 已重制并接入工程的资源清单（`ASSETS.md` 状态：`已接入（待实机客户端验证）`）

均按 [`ART_DIRECTION.md`](../ART_DIRECTION.md) 七组矿彩/植物/木革/朱铜色板逐像素重绘（非概念图裁切），严格限制在 1 格 `[0..16]` 立体边界与合法旋转角度（`0 / ±45 / ±22.5`）内，所有透明镂空模型均显式声明 `"render_type": "minecraft:cutout"`：

| 资产编号 | 新制 16×16 RGBA 贴图 | 新制/重构模型与 BlockState |
| --- | --- | --- |
| **B03 `seedling_basin`** | `seedling_basin_pot`, `soil`, `soil_active`, `soil_ready`, `sprout_1`, `sprout_2`（6 张） | `models/block/seedling_basin_{0..2}.json`（四方足、水痕腰带、北东双边加高歪口陶沿、干土裂纹 / 湿土水环 / 翡翠芯、`±45°` 交叉嫩芽） |
| **B04 `herb_drying_rack`** | `herb_drying_rack_wood`, `tray_{0..2}`, `bundle_fresh`, `bundle_dried`（6 张） | `models/block/herb_drying_rack_{0..2}.json`（暗雪松立柱、竹节横梁、透空编竹筛配麻绳结、`stage=1` 挺立鲜药、`stage=2` 顶梁绳悬**倒挂**干品） |
| **B05 `spirit_farmland`** | `spirit_farmland_dry`, `moist`, `infused`（3 张） | `blockstates/spirit_farmland.json` 显式映射 `moisture=0..7 × qi_infused=0..3` 共 32 态（垄面哑光只湿沟底、注灵只亮沟底短根纹且不越界） |
| **B06 `xisui_herb_crop`** | `xisui_herb_crop_{0..3}`（4 张） | `models/block/xisui_herb_crop_{0..3}.json`（对生狭长锯叶，阶段 3 底座露出浅白玉色根颈） |
| **B07 `ninglu_flower_crop`** | `ninglu_flower_crop_{0..3}`（4 张） | `models/block/ninglu_flower_crop_{0..3}.json`（圆叶托银露，阶段 3 绽放四角亮蕊） |
| **B08 `spirit_grain_crop`** | `spirit_grain_crop_{0..3}`（4 张） | `models/block/spirit_grain_crop_{0..3}.json`（阶段 0–1 直立绿苗，阶段 2 微弯抽穗，阶段 3 俯弯两列厚实金穗） |
| **B21 `sword_rack`** | `sword_rack`, `sword_rack_detail`（2 张：暗红木铜钉 + 缝线暖皮/暗槽/朱铜挂签/剑刃钢条四象限） | `blockstates/sword_rack.json`（8 态）、`models/block/sword_rack.json`（U 形皮革托口宽距贯通**空槽露底**）、`sword_rack_occupied.json`（3D 水平青锋剑 + 右前立柱朱铜锁定挂签） |
| **I01–I09 草药与种子** | 13 张独立物品贴图：`xisui_herb_seeds`, `ninglu_flower_seeds`, `spirit_grain_seeds`, `fresh_xisui_herb{,_mid,_low}`, `fresh_ninglu_flower{,_mid,_low}`, `dried_xisui_herb`, `dried_ninglu_flower`, `spirit_grain`, `withered_herb_dregs` | 完整保留 `ShanheClientSetup` `freshness_tier`（`0.0 / 0.6 / 0.9`）三档模型覆盖；枯败草渣 100% 暗褐断叉 **0 绿色像素**；干凝露花顶绳倒挂去露滴 |

---

## 3. 《剪秋》四株分镜与真实事件对应 / 客户端缺口审计表

承接 [`SPELLS.md`](SPELLS.md)「剪秋 · 一垄田胜过一次满屏开花」与提交 `3197828`（服务端玩法闭环），诚实列出**已真接服务端事实**与**仍缺客户端渲染管线**：

| 分镜节拍 | 对应离线分镜格 | 服务端真实事件状态（截至 `3197828`） | 客户端表现层与包同步现状（**诚实缺口清单**） |
| --- | --- | --- | --- |
| **t0 起手选路** | 第 1 格 | **已接入**：[`PlainIronSwordItem.java`](../../src/main/java/io/github/xize122/shanhe/content/item/PlainIronSwordItem.java) 与 [`SwordRackBlockEntity.java`](../../src/main/java/io/github/xize122/shanhe/content/blockentity/SwordRackBlockEntity.java) 校验炼气 3 格/金丹 4 格或已绑玉简路线 | **缺口**：尚无客户端本地“贴穗扁金细线/折返箭头”静态预览渲染器 |
| **t4 首株实收** | 第 2 格 | **已接入**：[`JianqiuCutRule.evaluateMulti`](../../src/main/java/io/github/xize122/shanhe/rules/sword/JianqiuCutRule.java) 与 `ShanheSpellCaster.runJianqiuSweep` 实收熟株、真掉落并重置生长期，播 `SWORD_JIANQIU` 音效 | **缺口**：仅通过原版掉落物+动作栏提示+音效反馈，尚缺专用 `JianqiuSweepFxPacket` 驱动月白刀光与穗头俯首粒子 |
| **t8 未熟保留** | 第 3 格 | **已接入**：`MultiCutOutcome.skippedImmatureIndices` 严格跳过未熟株，不割断、不掉物 | **缺口**：尚缺未熟株茎上“保留短横”临时贴花/微粒反馈 |
| **t12 他人已抢收空株** | 第 4 格 | **已接入**：重判 `isMaxAge(cropState)` 与 `alreadyHarvestedByOther` 后仅记空挥，绝不伪造第二份掉落 | **缺口**：尚缺空株处纯微风波纹表现（当前低档/极简可视为无额外装饰） |
| **t16 终株收割 & 遇墙/断权** | 第 5 格 | **已接入**：金丹第 4 格收割或 `blocked == true` / `SwordPatrolSessionRule` 撤权阻断即刻停驻 | **缺口**：尚缺折返半道弯月尾带及离身飞行实体渲染器（`IN_FLIGHT` 目前无飞剑 `EntityRenderer`） |
| **t18 归架与挂签状态** | 第 6 格 | **已接入**：[`SwordRackBlock.HAS_SWORD`](../../src/main/java/io/github/xize122/shanhe/content/block/SwordRackBlock.java) 真实切换 `sword_rack` / `sword_rack_occupied` 3D 模型（带朱铜挂签）且比较器输出 `0 / 8 / 15` | **已以纯方块状态 3D 模型落盘**（无粒子与灰度模式下亦清晰可读） |

---

## 4. 仍待制作清单

- **Batch C（问天）**：照溪鹿体量参照、九霄雷劫第九重四联图（仰视/平视/低头/灰度）与三劫导演分镜及断线恢复清单。
- **Batch D（全量补齐）**：其余 37 组方块、35 组独立物品、21 主修 + 6 百艺衣冠、24 灵兽妖兽 + 9 修士 + 8 首领、188 门法术客户端演出包与飞剑实体渲染器、青玉书签 HUD 重绘、原创 `.ogg` 音频实件。

---

## 5. 五门禁实跑口径（Batch B 最终提交前实测）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED** — `javac --release 17 -encoding UTF-8` 编译 `55` 个纯 Java 文件（`ShanheConstants.java` + `rules/**/*.java`），输出 `PURE_JAVAC_OK count=55`，exit `0`。
2. **Gradle Build & Reobf Packaging**：**PASSED** — `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` 成功（`BUILD SUCCESSFUL in 31s`），产出 `build/libs/shanhe-0.1.0-alpha.jar`（`760,901` 字节）。
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED** — `83 passed, 0 failed, 0 skipped`（共 `29` 个测试类，含新增 [`BatchBAssetsAndStoryboardTest`](../../src/test/java/io/github/xize122/shanhe/rules/BatchBAssetsAndStoryboardTest.java) 2 项资产/分镜/防漏打规范校验）。
4. **Dedicated Server Boot & Clean Stop**：**PASSED** — `run/` 下启动专用服：`Done (2.491s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`stop` 退出 `SERVER_EXIT=0`；`run/logs/latest.log` 中无 `shanhe` / recipe / loot / worldgen / `BiomeModifier` / `Sounds` / command / model / blockstate 报错。
5. **GUI Client Launch & 手动客户端视觉/重登联调**：**NOT_RUN**（无图形桌面运行环境，未启动 `.\gradlew.bat runClient --no-daemon` 验证渲染效果、光影、灰度可读性与客户端交互）。
