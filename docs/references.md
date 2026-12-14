# 研究依据与需要复核的版本差异

[首页](../README.md) · [灵气](04-qi.md) · [阵法](05-formations.md) · [洞府自动化](06-cave-automation.md) · [装备法宝](07-artifacts-spirits.md)

本页记录设计取材和适用边界。目标为 Java 1.20.1 与 NeoForge，Forge 仅作同代接口参考，见[架构依据](architecture.md)。下列出处支持相应的原版机制或创意来源，灵气、阵法算法和参数全部是本项目提案。公开资料核对未覆盖整本小说、所有模组版本或联机兼容测试。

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
| [营火](https://minecraft.wiki/w/Campfire) · [活塞](https://minecraft.wiki/w/Piston) · [炼药锅](https://minecraft.wiki/w/Cauldron) | 原版提供热源方块与容器。温度 0–15、铜热靴、在制设备禁推与冷淬判定都是新增规则。 |
| [铁砧机制](https://minecraft.wiki/w/Anvil_mechanics) · [锻造台](https://minecraft.wiki/w/Smithing_Table) · [经验修补](https://minecraft.wiki/w/Mending) | 常规铁砧作业可能费用超限，原物仍在。模组重铸保留器历和原版既往工作信息，经验不转为灵气。 |
| [潜影盒](https://minecraft.wiki/w/Shulker_Box) · [游戏规则](https://minecraft.wiki/w/Game_rule) · [掉落实体](https://minecraft.wiki/w/Item_%28entity%29) | 以原版容器限制与物品掉落为基线。储物袋双向禁套与器冢是模组提案。普通掉落物消失按实体运转的游戏刻计算。 |
| [考古](https://minecraft.wiki/w/Archaeology) · [自定义维度](https://minecraft.wiki/w/Custom_dimension) | 可疑砂砾与刷子支持遗迹考古。洞天无人时暂停、秘境待返与归锚均为模组规则，不能仅凭维度存在就认定已隔离。 |
| [讲台输出公式](https://minecraft.wiki/w/Redstone_Comparator) · [侦测器](https://minecraft.wiki/w/Observer) · [漏斗锁定](https://minecraft.wiki/w/Hopper) | 15 页书才可用页码直接举例标定 1–15。侦测器报告变化，成熟要复验。锁定漏斗不能约束所有邻接设备。 |
| [矿车线路](https://minecraft.wiki/w/Tutorial%3AMinecarts) · [重力方块示例](https://www.minecraft.net/es-mx/article/block-week-sand) | 轨道和速度影响实际停车。阵眼提供放行许可，不能让矿车瞬停。搬山必须检查普通石块以外的支撑和邻接变化。 |
| [Minecraft 漏斗说明](https://www.minecraft.net/en-us/article/hopper) | 原版漏斗从正上方取物。第 17 章自动灶把炉底留给漏斗，侧下引热为模组规则。 |
| [1.20.1 末地维度数据镜像](https://raw.githubusercontent.com/misode/mcmeta/1.20.1-data/data/minecraft/dimension_type/the_end.json) | 固定时间 6000，无天空光。第 19 章末地试炼另用场地微脉。 |

## 创作取材

- [《凡人修仙传》药材](https://lite.wuxiaworld.com/novel/rmji/rmji-chapter-26)、[《百炼成仙》简介](https://t.shuqi.com/book/49010.html)、[《修真世界》第二册](https://book.douban.com/subject/20283092/)提供资源稀缺、废料利用与百艺谋生的视角。让种植和工艺能通向高境界。
- [《仙逆》意境](https://lite.wuxiaworld.com/novel/renegade-immortal/rge-chapter-264)、[《仙葫》简介](https://t.shuqi.com/book/72180.html)、[《剑来》本命飞剑](https://www.wuxiaworld.com/novel/unsheathed/un-chapter-625-1)启发多途修行、问心与法宝个性。
- [《阵问长生》单阵与复阵](https://www.webnovel.com/book/28648289808790305/78262631403682445)、[《我欲封天》器物联系](https://www.wuxiaworld.com/novel/i-shall-seal-the-heavens/issth-book-6-chapter-858)、[《一念永恒》炼药事故](https://www.wuxiaworld.com/novel/a-will-eternal/awe-chapter-910)启发阵枢、神识诊断与可隔离的工艺风险。
- [《文艺报》论《玄鉴仙族》及《大道争锋》](https://wyb.chinawriter.com.cn/Pad/content/202406/26/content75138.html)提供集体延续和师承关系的视角。飞升者留下的阵法应当可接管。
- [小翔的修仙世界](https://modrinth.com/mod/xiaoxiang-cultivation-world)已有境界、多元出身灵根、功法、破境试炼、剑和阵法等综合内容，启发本模组的多元根基与三路破境筹备。[Ars Nouveau 施法炮台](https://ars.guide/book/crafting/basic_spell_turret/)、[Botania 游戏书](https://botaniamod.net/lexicon.html)、[Nature’s Aura](https://www.curseforge.com/minecraft/mc-mods/natures-aura)分别展示引式/术核/变式模块化术式拼装、活体生态协同、可见传输与环境资源。山河问道在此基础上强调严格守恒，并把自创术式与亲自练成的招式交给自建山门运行。
- [Create 负载](https://github.com/Creators-of-Create/Create/wiki/Stress-Units,-Capacity-and-Impact)、[Mekanism 分面](https://wiki.aidancbrady.com/w/index.php?title=Machine_Configuration)、[Thaumcraft 6 注魔](https://ftb.fandom.com/wiki/Infusion_Altar_%28Thaumcraft_6%29)、[Astral Sorcery 早期选址设计](https://www.curseforge.com/minecraft/mc-mods/astral-sorcery/files/2449675)启发通量、物流、星盘道途专精树、原地逐阶扩建多方块祭坛与实体直线折光导能。老版本案例只作设计参考。
- [Iron’s Spells](https://iron.wiki/)、[Malum](https://www.curseforge.com/minecraft/mc-mods/malum)、[Spectrum](https://www.curseforge.com/minecraft/mc-mods/spectrum)、[Goety](https://www.curseforge.com/minecraft/mc-mods/goety)、[Blood Magic](https://github.com/WayofTime/BloodMagic)、[Hex Casting](https://hexcasting.hexxy.media/v/latest/main/en_us/)用于比较六阶施法载体扩槽、高辨识度定式施法手感、法衣纯套与散件混搭、卷轴留白符、渐进发现、资源共享、重生代价与空间施法。特效可读性参考 [Riot 的战斗视觉分析](https://www.leagueoflegends.com/en-us/news/dev/clarity-in-league/)。
