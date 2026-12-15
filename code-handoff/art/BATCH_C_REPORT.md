# Batch C（问天）美术重构、三劫与照溪鹿定稿母版及事件缺口审计报告

> **严格区分口径**：本报告严格区分**已有服务端设施规则与方框状态接线**、**照溪鹿与三劫离线视觉定稿母版**、**已接入游戏工程的 28 张 16×16 贴图与 20 个立体模型文件（含 8 组实时 BlockState）**、**三劫与灵兽真实事件缺口**以及**实际运行过的验收门禁**。**在无桌面环境执行 `runClient` 前，不宣称任何视觉实机验收通过。**

[返回制作交接总纲](HANDOVER.md) · [三劫导演本](HEAVEN.md) · [造型册](ATLAS.md) · [逐件资产表](ASSETS.md) · [Batch B 交付报告](BATCH_B_REPORT.md)

---

## 1. Batch C 设计定稿母版与审计图（存于 `code-handoff/art/batch-c/`，未打入 JAR）

- **照溪鹿体量三视图 & 85 格三段送药分镜板**：[batch_c_zhaoxi_deer_sheet.png](batch-c/batch_c_zhaoxi_deer_sheet.png)（月白短毛、石青分杈玉角、黑蹄、铜葫芦铃、腰侧 4 眼皮囊、木桥石灯 1 格体量对照；底部 4 格为藤巢满袋出发 → 溪石转耳驻足 → 断桥最末整板急停回望不瞬移不烟散 → 实交接后药袋干瘪+轻点单响铃+扣减耐力眼熄灭）
- **九霄雷劫第九重四联图（仰视 / 平视 / 低头 / 灰度极简）**：[batch_c_ninth_thunder_quad.png](batch-c/batch_c_ninth_thunder_quad.png)（山脚仰视云中负形雷龙双角独眼、谷中平视龙身穿峰不遮地面、第一人称低头铜角选址+向内尖齿+外向分流箭+断供封口横杠、严苛 BT.709 灰度且 0 粒子极简对照）
- **三劫导演 6 格分镜板**：[batch_c_three_tribulations_storyboard.png](batch-c/batch_c_three_tribulations_storyboard.png)（第一重至第三重针雷与边界金鼓 → 第八重断供至第九重龙口直落主笔 → 红尘心魔劫半透炭笔旧石屋与真出口+待舍朱线 → 山河天劫三身承压 → 天门双檐中央与引气盏同形缺口 → 撤线圆周天、天门静分与还剑入架）
- **全部 28 张 16×16 贴图彩色 / Alpha 剪影 / BT.709 灰度审计表**：[batch_c_pixel_audit.png](batch-c/batch_c_pixel_audit.png)

---

## 2. 已重制并接入工程的资产与实时 BlockState（`ASSETS.md` 状态：`已接入（待实机客户端验证）`）

均按 [`ART_DIRECTION.md`](../ART_DIRECTION.md) 七组矿彩色板在 16×16 像素网格逐像素绘制（非概念图裁切），严格限制在 `[0..16]` 立体坐标与 MC `1.20.1` 合法角度（`0 / ±22.5 / ±45`）内，全部 20 个方块模型 JSON 均声明 `"render_type": "minecraft:cutout"`，并在 7 个已有 Block/BlockEntity 上补齐兼容老存档的实时视觉 `BlockState` 同步（`SpiritRootStoneBlock` 已有 `POWERED`）：

| 资产编号 | 新制 16×16 RGBA 贴图 | 实时 `BlockState` 与新制 3D 模型 |
| --- | --- | --- |
| **B33 `guardian_eye`** | `guardian_eye`, `guardian_eye_top`, `guardian_eye_active`（3 张） | `GuardianEyeBlock.ACTIVE`（`false/true`）：休眠闭目青石 vs 激活翠玉瞳孔 + 两侧受力刻度裂尺与外翻 4 面玉檐（±22.5°） |
| **B34 `formation_hub`** | `formation_hub`, `formation_hub_top_{economy,normal,wartime}`（4 张） | `FormationHubBlock.MODE`（`0=ECONOMY / 1=NORMAL / 2=WARTIME`）：单齿省能、四向平衡、八齿朱金战时咬合盘面配中轴露头 |
| **B35 `spirit_root_stone`** | `spirit_root_stone`, `spirit_root_stone_powered`（2 张） | `SpiritRootStoneBlock.POWERED`（`false/true`）：素净暗石面 vs 渗入矿纹的支脉高反差印记（灰度形状可辨） |
| **B36 `starlight_lens`** | `starlight_lens`, `starlight_lens_crystal{,_lit}`（3 张） | `StarlightLensBlock.LIT`（`false/true`）：45° 斜置透空晶片，休眠镜轴与出向刻度分离，准直点亮后双线相合 |
| **B37 `observatory_armillary`** | `observatory_armillary`, `observatory_armillary_lit`（2 张） | `ObservatoryArmillaryBlock.LIT`（`false/true`）：±45° 交叉镂空双铜环围空心；点亮时上弧月白星辉与下半截暗弦分明 |
| **B40 `spirit_beast_nest`** | `spirit_beast_nest`, `spirit_beast_nest_{bed,feeding,rested}`（4 张） | `SpiritBeastNestBlock.STAGE`（`0=空巢脚印 / 1=喂食灵谷饼 / 2=休养充足`）：藤木编筐挡风斜檐 + 脚印/灵谷饼/月白兽毛双谷穗换牌 |
| **B42 `lightning_pillar`** | `lightning_pillar`, `lightning_pillar_charge_{1,2,3}`（4 张） | `LightningPillarBlock.CHARGE_LEVEL`（`0..3` 按存雷 `0 / 1..21 / 22..42 / 43..72`）：grounded 铜针分节入地、雷电严格锁在 3 层绝缘环间（绝不冒充天气雷） |
| **B43 `teleport_pad`** | `teleport_pad`, `teleport_pad_linked`（2 张） | `TeleportPadBlock.LINKED`（`false/true`）：未联通仅四角断口短柱，已配对显现闭合铜玉互补门框 |
| **I42–I45 谷中器物** | `frost_jade_chip`, `twin_tone_bell`, `grain_cake`, `beast_repellent_incense`（4 张） | `frost_jade_chip` 缺角六棱单侧结霜；`twin_tone_bell` 一宽一窄红绳双铃；`grain_cake` 侧缘露粒；`beast_repellent_incense` 错长褐香偏绳扣 |

---

## 3. 三劫（`HEAVEN.md`）与照溪鹿（`ATLAS.md`）服务端/客户端诚实缺口审计

严格遵守 `HANDOVER.md` 与 `ART_FOOLPROOF_GUIDE.md` 准则：**绝不编造假雷、假掉落或无事件支撑的特效**，以下逐项对照「已有服务端设施」与「尚未实现的系统缺口」：

| 玩法对象 | 代码中**已存在并接通**的规则与设施 | **仍缺失的服务端 / 客户端实现（Batch D 待建）** |
| --- | --- | --- |
| **第一劫：九霄雷劫（1–9 重）** | `LightningPillarRule` / `LightningPillarBlockEntity`（自然雷+24、付费引雷+16、红石拒充、3 档绝缘环 `BlockState`）、`GuardianBarrierRule`、`FormationHubRule`、`GoldenCoreBreakthroughRule`（金丹破境挑战骨架） | 1. **缺服务端九霄雷劫编排器**：尚无 `HeavenlyTribulationRule` 驱动第 1–9 重（单雷/连击/金鼓冲击波/持续电弧/多向落雷/雷池/法宝共鸣/断供/九重雷龙）与真实提前预警区间 `T`<br>2. **缺断线冻结与重连快照恢复**：尚无个人天劫中断冻结、公用释放及重连核验场地/器物/授权后再续下一重逻辑<br>3. **缺客户端表现包**：尚无 `TribulationTelgraphPacket`（选址空铜角/向内尖齿/外向分流箭/断供横杠）、本地云龙负形渲染器及极简 0 粒子折云线渲染器 |
| **第二劫：红尘心魔劫** | `DemonicDebtRule` 与 `CultivationLedger`（煞债倍率、死亡/跨维保留与还债结算） | 1. **缺服务端心魔试炼状态机与私有记忆采样**：尚无心魔对阵 AI、已有招式同步约束与“主动舍去依赖”提交校验（禁假掉落/假销毁）<br>2. **缺私有投影视图同步隔离**：旁人只见坛边一灯明灭，自身所见半透炭笔旧石屋与朱线归还交互均待开发 |
| **第三劫：山河天劫 & 留剑飞升** | `SwordRackBlockEntity` + `SwordPatrolSessionRule`（留剑入架空实 `HAS_SWORD` 模型与主客继承分权底层已有），`QiLampBlockEntity`（缺口意向基底） | 1. **缺山河天劫五阶段状态机**：供给失衡、三身承压、天门中央缺口阻停、本人主动解除外援完成最后一周天、天门静开（无强制传送倒数）与上界切维落脚校验<br>2. **缺云檐天门、法相负重及返乡余晖渲染** |
| **照溪鹿（`ATLAS.md`）** | `SpiritBeastNestRule` / `SpiritBeastNestBlockEntity`（灵谷饼喂养、60 轮回体力、`STAGE 0..2` 巢床视觉状态）、`twin_tone_bell` / `grain_cake` / `beast_repellent_incense`（物品与配方已注册） | 1. **缺 `ZhaoxiDeerEntity` 实体类、寻路与 85 格三段送药状态机**：药袋满/瘪同步、服务端扣减触发四眼耐力逐眼熄灭、断桥不瞬移不穿墙急停回望 AI<br>2. **缺客户端基岩风格层级模型与动作动画**（前蹄探路/转耳听溪/葫芦铃单响） |

---

## 4. 仍待制作清单（Batch D 全量补齐）

- **在库方块与物品重制剩余**：`ASSETS.md` 尚余 **29 组方块**（`B10–B20, B23–B32, B38–B39, B41, B44–B48`）与 **31 组独立物品**（`I10–I23, I25–I40, I46`）待逐像素重绘与立体模型重构。
- **新系统与客户端管线**：21 主修 + 6 百艺衣冠、24 灵兽妖兽（含照溪鹿实体）+ 9 修士 + 8 首领、188 门法术与飞剑巡检实体渲染器、三劫服务端编排器与断线恢复快照、青玉书签 HUD 重绘、原创 `.ogg` 音频替换。

---

## 5. 五门禁实跑口径（Batch C 最终提交前实测）

1. **Pure Rules Compilation（无 MC/Forge 依赖纯规则编译）**：**PASSED** — `javac --release 17 -encoding UTF-8` 编译 `55` 个纯 Java 文件（`ShanheConstants.java` + `rules/**/*.java`），输出 `PURE_JAVAC_OK count=55`，exit `0`。
2. **Gradle Build & Reobf Packaging**：**PASSED** — `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` 成功（`BUILD SUCCESSFUL in 23s`），产出 `build/libs/shanhe-0.1.0-alpha.jar`（`783,030` 字节）。
3. **Automated Test Execution（JUnit 5 全量测试）**：**PASSED** — `85 passed, 0 failed, 0 skipped`（共 `30` 个测试类，含新增 [`BatchCAssetsAndHeavenAuditTest`](../../src/test/java/io/github/xize122/shanhe/rules/BatchCAssetsAndHeavenAuditTest.java) 2 项资产/BlockState/MC 1.20.1 约束/防漏打校验）。
4. **Dedicated Server Boot & Clean Stop**：**PASSED** — `run/` 下启动专用服：`Done (2.890s)! For help, type "help"`、`Enabled Gametest Namespaces: [shanhe]`、`stop` 退出 `SERVER_EXIT=0`；`run/logs/latest.log` 中除开发期 ModDev Forge `CoreModBaseTransformer` 标准告警外，`NON_COREMOD_ERRORS=0`（无任何 `shanhe` / recipe / loot / worldgen / sound / command / model / blockstate 报错）。
5. **GUI Client Launch & 手动客户端视觉/重登联调**：**NOT_RUN**（无图形桌面运行环境，未启动 `.\gradlew.bat runClient --no-daemon` 验证渲染效果、光影、灰度可读性与客户端交互）。
