# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 5 完成 → 即将开始步骤 6（三才阵筑炉与蕴灵石成丹：耐火砖、聚灵烟道、导热铜靴、石座垫块、灵泉石、聚灵泉水瓶、散气台单格、下品灵石、回灵散、固基丹）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (31 passed, 0 failed, 0 skipped：新增 `SwordAndJianqiuRuleTest`×3)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: 步骤 3 已实证 PASS (Done + stop exit 0)；步骤 4–5 将在步骤 6 后的终验一并复跑
  5. Relog / Unload Persistence: PASS (五态唯一账本代际校验与区块卸载保留均已在单测复验；客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳与基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 与蒲团/引气盏/地气列/角色能力（`fea0507`）
  - 步骤 2（药畦）：`rules/herb` 与育种盆/零 BE 灵田/三种作物/灵药架（`bf29bf2`）
  - 步骤 3（首炉）：`rules/furnace` 炼丹炉芯/0–15 温尺/暖息散（`78cf18e`）
  - 步骤 4（自冶）：`rules/formation` 小旗连线与 `ForgingFurnaceRule`（`5de699d`）
  - 步骤 5（练剑）：`UniqueArtifactLedger` 五态账本与 `UniqueArtifactSavedData`、`HotIronSwordBlankItem` 炼器水锅/水源冷淬、`PlainIronSwordItem` 素铁青锋剑与《剪秋》三格单株巡切（`JianqiuCutRule`，6 个人灵气、栅栏阻断、同株防连割）、模型属性与 16×16 贴图
- In-Progress / Unfinished Files: 无（步骤 5 已闭环）
- Next Exact Action: 实现首版步骤 6（三才炼丹炉多方块升档至 11 档与缺块平滑降档、散气台单格、灵泉石取泉水瓶、下品灵石 0–80 充能/半石拒收、回灵散、固基丹与 446 灵气总账验证）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain
