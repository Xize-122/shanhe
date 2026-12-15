# 《山河问道》美术傻瓜式设计指导（给任何 AI 模型照抄执行）

> **读完这一份文档，不用再从 6 本长分册里猜该怎么画。** 所有色号、尺寸、MC 1.20.1 模型格式硬规则、代码状态映射表和分批施工单都在这里。遇细节长文案时再按索引查原文。

[总控台](README.md) · [美术总纲](../ART_DIRECTION.md) · [逐件资产表](../art/ASSETS.md) · [Batch A 样板](../art/BATCH_A_REPORT.md)

---

## 1. 一句话看懂你要画什么

把 **Minecraft `1.20.1` 的 16×16 硬体素方块骨架** 和 **中国修仙动画（青绿矿彩山水、旧铜黑铁工笔、素衣月白剑光、层叠火羽与云中负形雷龙）** 拼在一起，**不靠光影包、不靠外部渲染器、在关粒子 + 黑白灰度模式下也能一眼认出状态、方向和危险边界**。

### 核心视觉记忆线索（贯穿全模组）
> **「缺口 = 还没做完」**
- 引气盏的粗陶碗沿留**缺口**、蒲团内圈绣线未闭合、三节铜环断开、天门双檐中央留缺——过程未满时不闭合，完成瞬间才短暂合拢，日常恢复器物本来构造。

---

## 2. 美术 DO / DON'T 红黑榜（8 条死规则）

| ❌ 绝对禁止这样干（会导致崩端或返工） | ✅ 必须严格这样做 |
| --- | --- |
| **拿概念图直接裁剪 / 缩放成 `16×16` 贴图** | **必须**在像素网格（如 Java `BufferedImage` / Python Pillow）逐像素按本手册第 3 节色板绘制 `16×16 RGBA PNG` |
| **在方块模型 JSON 的 `rotation.angle` 写 `12`、`15`、`30` 等任意角度** | Minecraft `1.20.1` 解析器**只允许** `-45`、`-22.5`、`0`、`22.5`、`45` 五个角度！写错角度进游戏直接崩溃 |
| **把单格方块模型做出 `[0..16]` 外太远（超过 `[-16..32]` 直接崩）或遮死邻格** | 所有常规单格方块 `elements` 坐标老实写在 **`[0, 0, 0]` 到 `[16, 16, 16]` 之内**，贴合 `Block.box(...)` |
| **把 AI 生成的大尺寸概念图 / 四视图 / 审计图放进 `src/main/resources/`** | 大尺寸设定图、灰度审计图**只能**放 `code-handoff/art/batch-*/`，严禁塞进游戏 JAR |
| **只看彩色不看灰度；在洞府/矿洞暗处一团黑** | 必须为每批产出 **彩色 \| Alpha 剪影 \| ITU-R BT.709 灰度** 三列放大审计图；关键状态变化必须能靠形状和明暗差看清 |
| **用“全身大发光”、“满屏光柱”、“发光轮廓透视墙后矿物/玩家”** | 高亮（`10%` 面积）只留给触点、断口、刃尖或炉口；任何时候不得透墙描边 |
| **随便改物品/方块英文 ID 或删掉已有模型父级，导致旧存档紫黑块** | 全部保留 `ASSETS.md` 中的注册 ID；换新模型时用逐批替换覆盖同名文件 |
| **没跑 `runClient` 就把 `ASSETS.md` 标成“实机通过”** | 没进客户端截图确认前，最高只能标为 **`已接入（待实机客户端验证）`** |

---

## 3. 死记色板（直接复制 Hex，禁止乱调高饱和荧光色）

**配比口诀：`70% 沉色`（底色/阴影） + `20% 材质色`（主结构） + `10% 亮色`（刃/火/玉口/提示）。**

| 材质组 | 暗部 Shadow | 主色 Mid | 亮边 Highlight | 典型用途 |
| --- | --- | --- | --- | --- |
| **夜山・玄衣玄铁** | `#101828` | `#243755` | `#546C86` | 玄铁剑脊、靛布蒲团芯、道袍暗部、炉门硬铁框 |
| **石青・松柏铜锈** | `#11343F` | `#176972` | `#52A49B` | 青绿山水、测灵石、灵矿层、铜器绿锈暗面 |
| **青玉・木生灵气** | `#185648` | `#52BE96` | `#D8FFDD` | 晶柱液柱、满灵石晶面、阵纹导流、木系生机 |
| **古铜・神性错金** | `#573623` | `#BD8140` | `#FFDB88` | 丹炉腹耳、晶柱框架与铜阀、引气盏三截铜、护手断环 |
| **朱绦・炉火丹焰** | `#6D2028` | `#CD3B30` | `#FFAA4D`（极亮芯 `#FFF4C8`） | 炉火 1–15 档、炼器风箱焰、过火警齿、道袍朱绦 |
| **雷云・星夜九霄** | `#201D42` | `#7051B9` | `#C0ABFF` | 引雷柱绝缘环与蓄雷、观星折射光、天劫云边 |
| **月白・青锋灵丝** | `#537890` | `#AADAE2` | `#F2FFF6` | 剑刃锋线、引气月白气丝、蒲团吐纳内环、纯白色白 |
| **Batch A 辅色（写实工笔用）** | 粗陶 `#3E261A / #5E3A26 / #7D5239` | 编草 `#7A5B2E / #B08A47 / #D9B66C` | 焦炭 `#131720 / #202633 / #343D4F` | 青铜炉壁 `#243534 / #354A47 / #47635E` |

**环境反差兜底**：雪地亮线外加 `#101828` 墨底；岩浆旁火羽下缘压 `#131720` 炭黑边；末地紫雷以 `#F2FFF6` 为主干 + `#FFDB88` 落点。

---

## 4. 必须抄对的代码真实状态与谓词表（防贴图画错状态！）

> **画任何带状态的物品或方块之前，先核对下面两张表！** 代码只发这几个精确取值。

### 4.1 物品模型 `overrides` 谓词速查（源码见 [`ShanheClientSetup.java`](../../src/main/java/io/github/xize122/shanhe/client/ShanheClientSetup.java)）

| 物品 ID | 代码注册的谓词名 | Java 计算公式 | 模型 JSON `overrides` 阈值与对应模型 |
| --- | --- | --- | --- |
| `fresh_xisui_herb`<br>`fresh_ninglu_flower` | `shanhe:freshness_tier` | `barCount() / 3.0f`<br>（3格=`1.0`，2格=`0.667`，1格=`0.333`，临败0格=`0.0`） | `0.0` → `*_low`（萎蔫卷边）<br>`0.6` → `*_mid`（微卷）<br>`0.9` → 原版（鲜挺） |
| `low_spirit_stone` | `shanhe:qi_fill` | `qi / 80.0f`<br>（空壳=`0.0`，余石=`0.0125..0.9875`，满石=`1.0`） | 无匹配 → 空壳贯孔 `low_spirit_stone`<br>`0.01` → 余石槽线 `*_partial`<br>`1.0` → 满石整面 `*_full` |
| `plain_iron_sword` | `shanhe:grade`<br>`shanhe:damaged`<br>`shanhe:qi_level`<br>`shanhe:state` | `grade / 7.0f`（1凡≈0.143，2灵≈0.286，3法宝≈0.429）<br>`damaged`（`0.0` 或 `1.0`）<br>`qi_level / 3.0f`（`0..3`）<br>`state / 4.0f`（`0..4`） | `grade: 0.25` → `*_spirit`<br>`grade: 0.40` → `*_fabao`<br>`damaged: 1.0`（放最后覆盖）→ `*_damaged` |

### 4.2 已接线多状态方块 `BlockState` 速查

| 方块 ID | 属性名与合法取值 | 画面必须读出的区别 |
| --- | --- | --- |
| `meditation_mat` | `facing`（4向）× `occupied`（`false/true`） | `true` 时中心软垫下沉并亮起月白绣线内环 |
| `qi_lamp` | `fill_level`（`0..3`）× `gathering`（`false/true`）共 8 态 | `fill=0` 熄火见暗炭芯；`1..3` 依次点亮三截铜片与焰芯；`gathering=true` 且未满时北侧缺口向上探出一缕月白气丝 |
| `alchemy_furnace` | `facing`（4向）× `heat_band`（`0..5`）共 24 态<br>`0`=熄火、`1`=1–3 温养、`2`=4–7 文火、`3`=8–11 中火、`4`=12–14 武火（保留暗炉边）、`5`=15 **过火告警** | 腹前 6 枚黄铜齿按档点亮；炉盖逐档微抬透暖光；**`heat_band=5` 顶盖 `-22.5°` 斜掀抖盖 + 焦红锯齿口** |
| `qi_pillar` | `facing`（4向）× `fill_level`（`0..4`）共 20 态<br>`0`=0、`1`=1–80、`2`=81–160、`3`=161–240、`4`=241–320 | 正面有突出铜阀轮（随 `facing` 旋转），四窗内部翠玉液柱严格按 `fill_level` 阶梯上升，`0` 态露暗空槽 |
| `small_flag` / `spirit_flag` / `treasure_flag` | `facing`（4向）× 完整/故障态 | 旗尖永远朝向传气方向；断旗/失灵出现 `4` 号红叉与垂旗态 |
| `guardian_eye` / `formation_hub` / `spirit_root_stone` | `ACTIVE`（true/false）/ `MODE`（`0=ECONOMY,1=NORMAL,2=WARTIME`）/ `POWERED` | 护眼激活亮出玉瞳与裂尺；阵枢按齿数/色彩分档；测灵石亮起矿纹枝脉 |
| `starlight_lens` / `observatory_armillary` / `spirit_beast_nest` | `LIT` / `LIT` / `STAGE`（`0..2`） | 折光镜准直双线相合；浑天仪下投暗弦；灵兽巢切换蹄印/灵谷饼/毛绒谷穗 |
| `lightning_pillar` / `teleport_pad` | `CHARGE_LEVEL`（`0..3`）/ `LINKED`（true/false） | 避雷柱按存雷量点亮 0–3 层绝缘环（绝不冒充天气雷）；传送阵盘断框 vs 闭环 |
| 阵法比较器 7 档语义 | `0` 关、`2` 休眠、`4` 断旗或封签、`6` 缺额、`8` 就绪、`12` 稳定、`15` 过载 | **同一比较器数字在不同设备上颜色与形状标号必须不同**（如阵眼稳定用实箭+低嗡，过载才翻粗裂角） |

### 4.3 三档画质装饰上限（特效颗粒 / 尾带 / 远云）
- **绚丽**：`768` 装饰粒子 / `24` 高细节尾带 / `12` 远景云片
- **均衡（默认）**：`320` / `12` / `6`（他人特效减半，48 格外只留轮廓）
- **极简（无障碍兜底）**：`0 / 0 / 0` — **禁止任何装饰粒子**，仅靠判定框线、方块状态模型、生物姿态与字幕传达全部信息。

---

## 5. 傻瓜式 5 步美术开工 SOP（照着做不会错）

1. **Step 1：领任务并查状态** — 打开 [`ASSETS.md`](../art/ASSETS.md) 确认目标编号（如 `B03`、`B04`），查本指南第 4 节或读对应 `Block.java` 看 `BlockState` 属性名。
2. **Step 2：出母版参考（可选 AI 生图，禁裁切）** — 用 `image-generator` 生成深蓝灰背景（`#101828`）无文字工程四视图 / 材质板，保存至 **`code-handoff/art/batch-<字母>/`**。
3. **Step 3：手绘程序化 16×16 PNG + 审计图** — 写一段 Java（`BufferedImage`）或 Python（Pillow）脚本，按第 3 节 Hex 色板逐像素绘制 `16×16 RGBA PNG` 写入 `src/main/resources/assets/shanhe/textures/...`，**同时生成 `batch_<x>_pixel_audit.png`（彩色 \| Alpha 剪影 \| BT.709 灰度三列对照）** 并用 `read_file` 看图检查：在灰度下能分出高低档和暗边吗？
4. **Step 4：写立体 3D JSON 模型与 BlockState** — 按以下合规骨架编写模型（`angle` 只用 `0 / ±22.5 / ±45`，坐标保持在 `[0..16]`）：
   ```json
   {
     "parent": "minecraft:block/block",
     "textures": { "body": "shanhe:block/...", "particle": "shanhe:block/..." },
     "elements": [
       { "from": [2, 0, 2], "to": [14, 14, 14],
         "faces": { "north": { "uv": [0, 0, 16, 16], "texture": "#body" } } }
     ]
   }
   ```
5. **Step 5：校验 + 分层落账** — 跑 JUnit 全量测试与 Dedicated Server 启停确认零资源解析报错；更新 [`ASSETS.md`](../art/ASSETS.md) 状态为 **`已接入（待实机客户端验证）`**（**绝对不要写 `实机通过`**），新建 `code-handoff/art/BATCH_<X>_REPORT.md`，更新 [`DEV_STATUS.md`](../../DEV_STATUS.md)，再推送至 `dev/solo`。

---

## 6. 分批施工看板（当前进度与下一步顺序）

| 批次 | 目标范围 | 当前状态 | 交接参考文档 |
| --- | --- | --- | --- |
| **Batch A：点灯** | `meditation_mat`、`qi_lamp`、`copper_lamp_cup`、`alchemy_furnace`（0..5）、`qi_pillar`（0..4）、`plain_iron_sword`（四态）+ `sounds.json` 修复 | **已接入（待实机客户端验证）**（提交 `8773339`，26 PNG + 立体模型） | [`BATCH_A_REPORT.md`](../art/BATCH_A_REPORT.md) |
| **Batch B：剪秋** | `B03` 育种盆、`B04` 灵药架、`B05` 灵田（32 态）、`B06–B08` 灵草三株、`B21` 温养剑架（皮衬/挂签）、`I01–I09` 草药鲜干物品（42 张 PNG + 立体模型）+ **《剪秋》4 株离线 6 格分镜与事件缺口记录** | **已接入（待实机客户端验证）**（含四视图/分镜/像素审计表） | [`BATCH_B_REPORT.md`](../art/BATCH_B_REPORT.md) |
| **Batch C：问天** | 照溪鹿体量三视图+85 格送药分镜、九霄雷劫第九重四联图、三劫导演 6 格分镜、三劫/灵兽事件缺口审计 + **8 组设施方块（`B33–B37, B40, B42–B43` 实时 `BlockState`）与 `I42–I45`（28 张 PNG + 20 立体模型）** | **已接入（待实机客户端验证）**（含四母版与像素灰度审计表） | [`BATCH_C_REPORT.md`](../art/BATCH_C_REPORT.md) |
| **Batch D：全量补齐** | `B10–B20, B23–B32, B38–B39, B41, B44–B48` + `I10–I23, I25–I40, I46`（71 张 16×16 PNG + 故障阵旗/`cutout` 模型）、洞府正交板、青玉书签 HUD 重绘（[`ShanheHudOverlay`](../../src/main/java/io/github/xize122/shanhe/client/ShanheHudOverlay.java)）+ `HeavenlyTribulationRule` / `ZhaoxiDeerDeliveryRule` | **已接入（待实机客户端验证）**（`ASSETS.md` 48/48 方块 + 46/46 物品 100% 完成；八派衣冠母版因 429 延至 Phase 2，`.ogg` 音频延至具备 Vorbis 编码器后） | [`BATCH_D_REPORT.md`](../art/BATCH_D_REPORT.md) · [`FINAL_HANDOFF.md`](../FINAL_HANDOFF.md) |
