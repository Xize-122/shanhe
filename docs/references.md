# 研究依据与需要复核的版本差异

[首页](../README.md) · [灵气](04-qi.md) · [阵法](05-formations.md) · [洞府自动化](06-cave-automation.md) · [装备法宝](07-artifacts-spirits.md)

本页记录设计取材和适用边界。暂按 Java 1.20.1 讨论，Forge 是资料样本。下列出处支持相应的原版机制或创意来源，灵气、阵法算法和参数全部是本项目提案。公开资料核对未覆盖整本小说、所有模组版本或联机兼容测试。

## 原版与加载器

| 依据 | 用在本项目的哪一步 |
| --- | --- |
| [Java 1.17 紫晶母岩、避雷针、滴水石](https://www.minecraft.net/en-us/article/caves---cliffs--part-i-out-today-java) · [详细更新记录](https://feedback.minecraft.net/hc/en-us/articles/4402626897165-Minecraft-Caves-Cliffs-Part-1-1-17-Java) | 给晶芽留生长面，避雷针被击中会有红石输出。把雷力存起来需要新增设施。 |
| [随机刻](https://minecraft.wiki/w/Tick) · [紫晶母岩](https://minecraft.wiki/w/Budding_Amethyst) | 默认每个合格子区块每刻抽 3 个位置，按 20 TPS 估算，单块平均约 68.27 秒被抽中一次。若 20% 概率尝试生长、六面均选、指定一面可长四次，期望约 8192 秒。这个数只适用于指定的一面，不预测首次收获。 |
| [1.20.1 区块活动层级](https://mappings.dev/1.20.1/net/minecraft/server/level/ChunkLevel.html) · [Java 1.21.5 随机刻变更](https://feedback.minecraft.net/hc/en-us/articles/35298208390797-Minecraft-Java-Edition-1-21-5-Spring-to-Life) | 区分已载入、方块运转、实体运转和随机刻。1.21.5 放宽了玩家附近随机刻范围的限制。换版本先重核农场与远端阵段。 |
| [Java 1.19.3 水源与熔岩源转化](https://www.minecraft.net/en-us/article/minecraft-java-edition-1-19-3) · [耕地湿润](https://minecraft.wiki/w/Farmland) | 尊重服务器规则。原版耕地参考同层或高一格、水平含对角各四格以内的水，或有效降雨。模组局部雨需要显式处理有效作用。 |
| [靶子](https://www.minecraft.net/ko-kr/article/block-week--target) · [比较器](https://www.minecraft.net/en-us/article/taking-inventory--redstone-comparator) · [漏斗](https://www.minecraft.net/en-us/article/hopper) | 强度可表达不同信息，通电可锁住漏斗本身的主动运输。机器仍须自行限制可抽槽位，避免其他容器访问在制物。 |
| [Java 1.20 更新记录](https://feedback.minecraft.net/hc/en-us/articles/16499677456781-Minecraft-Java-Edition-1-20-Trails-Tales) · [讲台](https://www.minecraft.net/en-us/article/lectern) | 雕纹书架输出最近交互的槽号，讲台可读阅读进度。校频幽匿感测体筛的是事件频率，紫水晶块可重发振动。信号不能证明身份或支付灵气。 |
| [音符盒](https://www.minecraft.net/en-us/article/block-week-note-block) · [悦灵与回响碎片](https://feedback.minecraft.net/hc/en-us/articles/6731464524941-Minecraft-Java-Edition-1-19) · [蜜蜂](https://www.minecraft.net/en-us/article/bee) | 音修伴奏与交货、木修授粉路线。悦灵听到音符盒后有 30 秒偏好，回响碎片不能成为全服稀缺的唯一突破门票。 |
| [磁石](https://www.minecraft.net/en-us/article/block-week--lodestone) · [霜冰](https://www.minecraft.net/en-us/article/frosted-ice) · [阳光探测器](https://www.minecraft.net/en-us/article/daylight-detector) | 同维度定位、临时冰的消融预警、日光检测。跨维传送、额外寒力和月相记录需模组自行定义。 |
| [Forge 1.20.1 方块实体](https://docs.minecraftforge.net/en/1.20.1/blockentities/) · [维度数据](https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/) · [分面物品接口](https://docs.minecraftforge.net/en/1.20.1/datastorage/capabilities/) | 供给来源和库存各有唯一归属。拆机、存档、移除与重载要验证。跨区块交易的一致性需另行设计。 |
| [逻辑端职责](https://docs.minecraftforge.net/en/1.20.1/concepts/sides/) · [网络消息与区块访问](https://docs.minecraftforge.net/en/1.20.1/networking/simpleimpl/) · [粒子](https://docs.minecraftforge.net/en/1.20.1/gameeffects/particles/) | 服务端重验坐标、距离、身份、权限与区块状态。客户端绘制轨迹与余韵。只检查已加载，仍不足以证明该区块能运行相应逻辑。 |
| [营火](https://minecraft.wiki/w/Campfire) · [活塞推动限制](https://minecraft.wiki/w/Piston) · [炼药锅](https://minecraft.wiki/w/Cauldron) | 炉底原版热源梯度（营火/灵魂营火/熔岩源）对齐 `0–15` 火候尺；带库存和唯一性功能方块禁活塞推动防错位刷物；盛水/细雪炼药锅接入器坊冷淬。 |
| [铁砧机制](https://minecraft.wiki/w/Anvil_mechanics) · [锻造台](https://minecraft.wiki/w/Smithing_Table) · [经验修补](https://minecraft.wiki/w/Mending) | 原版铁砧累积工作惩罚导致旧剑报废；锻灵台效仿锻造台原地升阶保留附魔与剑历；Mending 仅修物理刃口耐久，绝不代替灵气充能。 |
| [潜影盒嵌套限制](https://minecraft.wiki/w/Shulker_Box) · [游戏规则](https://minecraft.wiki/w/Game_rule) | 储物袋/戒沿用潜影盒禁嵌套铁律防 NBT 数据包超限（Chunk Ban）；死亡与掉落严格服从 `keepInventory` 等服务器游戏规则。 |
| [原版考古与刷子](https://minecraft.wiki/w/Archaeology) · [自定义维度](https://minecraft.wiki/w/Custom_dimension) | 古药庐与古战场接入刷子与可疑砂砾，强挖碎毁、轻刷得残篇；私人洞天、秘境与太虚灵界依原版多维度与区块卸载规则隔离运行，人离即休眠。 |

## 创作取材

- [《凡人修仙传》药材](https://lite.wuxiaworld.com/novel/rmji/rmji-chapter-26)、[《百炼成仙》简介](https://t.shuqi.com/book/49010.html)、[《修真世界》第二册](https://book.douban.com/subject/20283092/)提供资源稀缺、废料利用与百艺谋生的视角。让种植和工艺能通向高境界。
- [《仙逆》意境](https://lite.wuxiaworld.com/novel/renegade-immortal/rge-chapter-264)、[《仙葫》简介](https://t.shuqi.com/book/72180.html)、[《剑来》本命飞剑](https://www.wuxiaworld.com/novel/unsheathed/un-chapter-625-1)启发多途修行、问心与法宝个性。
- [《阵问长生》单阵与复阵](https://www.webnovel.com/book/28648289808790305/78262631403682445)、[《我欲封天》器物联系](https://www.wuxiaworld.com/novel/i-shall-seal-the-heavens/issth-book-6-chapter-858)、[《一念永恒》炼药事故](https://www.wuxiaworld.com/novel/a-will-eternal/awe-chapter-910)启发阵枢、神识诊断与可隔离的工艺风险。
- [《文艺报》论《玄鉴仙族》及《大道争锋》](https://wyb.chinawriter.com.cn/Pad/content/202406/26/content75138.html)提供集体延续和师承关系的视角。飞升者留下的阵法应当可接管。
- [小翔的修仙世界](https://modrinth.com/mod/xiaoxiang-cultivation-world)已有境界、功法、剑和阵法等综合内容。[Ars Nouveau 施法炮台](https://ars.guide/book/crafting/basic_spell_turret/)、[Botania 游戏书](https://botaniamod.net/lexicon.html)、[Nature’s Aura](https://www.curseforge.com/minecraft/mc-mods/natures-aura)分别展示施法自动化、可见传输和环境资源。山河问道重点研究如何把自己练成的招式交给自建的山门运行。
- [Create 负载](https://github.com/Creators-of-Create/Create/wiki/Stress-Units,-Capacity-and-Impact)、[Mekanism 分面](https://wiki.aidancbrady.com/w/index.php?title=Machine_Configuration)、[Thaumcraft 6 注魔](https://ftb.fandom.com/wiki/Infusion_Altar_%28Thaumcraft_6%29)、[Astral Sorcery 早期选址设计](https://www.curseforge.com/minecraft/mc-mods/astral-sorcery/files/2449675)启发通量、物流、空间稳定性与地利。老版本案例只作设计参考。
- [Iron’s Spells](https://iron.wiki/)、[Malum](https://www.curseforge.com/minecraft/mc-mods/malum)、[Spectrum](https://www.curseforge.com/minecraft/mc-mods/spectrum)、[Goety](https://www.curseforge.com/minecraft/mc-mods/goety)、[Blood Magic](https://github.com/WayofTime/BloodMagic)、[Hex Casting](https://hexcasting.hexxy.media/v/latest/main/en_us/)用于比较卷轴、符纹、渐进发现、资源共享、重生代价与空间施法。特效可读性参考 [Riot 的战斗视觉分析](https://www.leagueoflegends.com/en-us/news/dev/clarity-in-league/)。
