# 《山河问道》代码与策划一致性简评

2026-12-15 · [dev/solo 评审快照 00cb97d](https://github.com/Xize-122/shanhe/tree/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0) · Java 1.20.1 / NeoForge / JDK 17

**判断为部分一致。** 仓库已经有可构建的模组、玩家修炼数据、物品和方块注册、服务端交互与纯规则测试。境界顺序等骨架能对上原案。交接里 M0–M16 的完成标记不能当作生存全流程验收。以下是足以影响体验的抽查结果，均留待工程修复。

## 下一班先查三笔账

1. **私有保底会流入公用灵柱。** [供气设计](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/docs/04-qi.md#L43)要求个人保底留给本人。[QiLampBlockEntity](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/content/blockentity/QiLampBlockEntity.java#L80-L101) 把 12 点中的 4 点转入公柱，个人仅余 8。按同一玩家、多盏灯、另一玩家接柱复验。保底按人限额，公柱增量应为 0。
2. **灵脉与灵石可能凭空增减。** [FlowValveBlockEntity](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/content/blockentity/FlowValveBlockEntity.java#L17-L34) 每阀独立起账，局部相邻判定不足以证明真实灵脉连接。[LightningPillarBlockEntity](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/content/blockentity/LightningPillarBlockEntity.java#L24-L32) 给整叠灵石写入一次充能，[QiPillarBlockEntity](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/content/blockentity/QiPillarBlockEntity.java#L41-L51) 取能方向也需逐颗核对。用拆阀重放、同区块断路、两颗与 64 颗堆叠、拆柱再放查总量。
3. **结丹第 48 轮接力不符。** 按[验收场景](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/docs/06-cave-automation.md#L65-L89)用初储 110、地气 2、普通脉 6、无旁路负载，单区块连续装载。按[ShanheWorldEvents](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/platform/event/ShanheWorldEvents.java#L493-L570) 的分配顺序做隔离推演，第 20、40、47 轮储量得 110、50、1，策划为 130、70、21。第 48 轮接满石仍仅得 10/12 点，失败还扣石。[Step9GoldenCoreAndVeinTest](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/test/java/io/github/xize122/shanhe/rules/qi/Step9GoldenCoreAndVeinTest.java#L119-L134) 另算了一遍供需。优先让实服和测试共用一条结算路径，再验证无援第 51 轮失败、有援成功余 28，以及断线、缺胚、卸载不重结算。

## 其余风险和验证范围

- [SwordRackBlockEntity](https://github.com/Xize-122/shanhe/blob/00cb97d9172602c8cbbb64aa8422667cf4e4e6e0/src/main/java/io/github/xize122/shanhe/content/blockentity/SwordRackBlockEntity.java#L41-L105) 尚缺完整的托付权限与巡山执行闭环。另查传送和傀儡权限、丹炉热量曲线、金丹回气、法术耗费是否真正接入世界。先验证玩法事件，避免特效提前播报成功。
- 本次在隔离快照以 JDK 17 编译纯规则，Gradle 8.14.9 执行 `--offline --no-daemon --no-build-cache build test --rerun-tasks`。构建成功，26 个测试类共 71 项通过，失败、错误、跳过均为 0。上述数字推演为独立规则核对。没有运行 GameTest、图形客户端或新的专服实测。
- 下一步用专服双人存档复现上述三项，分别记录操作前后、资源增减、预期和实测。美术线可先做离线设定与分镜，实机表现必须跟随真实判定。此轮仅交接评估，未修改玩法。
