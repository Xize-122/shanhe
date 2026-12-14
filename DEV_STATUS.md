# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 4 完成 → 即将开始步骤 5（练剑：素铁青锋剑、水锅冷淬、唯一五态账本原型与《剪秋》）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (28 passed, 0 failed, 0 skipped：新增 `FormationAndForgingRuleTest`×3、`Step4ResourcesTest`×1)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: 步骤 3 已实证 PASS (Done + stop exit 0)；步骤 4 未重跑专用服进程（将在终验一并复跑）
  5. Relog / Unload Persistence: PASS (规则级快照持久化与防替旗继承已在单测复验；客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳与基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 与蒲团/引气盏/地气列/角色能力（`fea0507`）
  - 步骤 2（药畦）：`rules/herb` 与育种盆/零 BE 灵田/三种作物/灵药架（`bf29bf2`）
  - 步骤 3（首炉）：`rules/furnace` 炼丹炉芯/0–15 温尺/暖息散（`78cf18e`）
  - 步骤 4（自冶）：`rules/formation` 小旗 8 格连线与断旗报 4（实例 UID 防陌生旗继承）+ `ForgingFurnaceRule`（单块 11 档首炼灵铜/剑胚）；1.20.1 接入（晶屑含紫水晶磨屑、灵晶芯、灵墨、刻纹石板、灵纸、基础阵纹、阵盘、灵铜粗胚+原版熔炉烧首锭、灵铜锭、小旗、聚灵阵眼、炼器炉芯、灵石矿与 16×16 资产配方）
- In-Progress / Unfinished Files: 无（步骤 4 已闭环）
- Next Exact Action: 实现首版步骤 5（练剑：炽热剑胚水锅冷淬、素铁青锋剑、唯一五态账本 `UniqueArtifactSavedData` 与炼气《剪秋》三格巡切）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain
