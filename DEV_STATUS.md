# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 6 完成 → 准备进入 Phase 7 终验（M0 + 步骤 1–6 全量收口）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (36 passed, 0 failed, 0 skipped：新增 `SancaiStoveAndStep6Test`×5)
  3. Client Launch: NOT_RUN (将在 Phase 7 保持真实未运行口径或实测)
  4. Dedicated Server: 将在 Phase 7 对当前 M0 + 步骤 1–6 全量资产执行最新一次真实启停验收
  5. Relog / Unload Persistence: PASS (规则级快照/五态唯一账本/三才缺块平滑降阶均在单测复验；客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳与基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 与蒲团/引气盏/地气列/角色能力（`fea0507`）
  - 步骤 2（药畦）：`rules/herb` 与育种盆/零 BE 灵田/三种作物/灵药架（`bf29bf2`）
  - 步骤 3（首炉）：`rules/furnace` 炼丹炉芯/0–15 温尺/暖息散（`78cf18e`）
  - 步骤 4（自冶）：`rules/formation` 小旗连线与 `ForgingFurnaceRule`（`5de699d`）
  - 步骤 5（练剑）：`UniqueArtifactLedger` 五态账本与《剪秋》三格巡切（`766ae7d`）
  - 步骤 6（筑炉与成丹）：`SancaiStoveRule`（手工南北/东西与自动热靴斜对烟道四向对称验形 + 禁共块防重 + 缺块平滑降档保留器历与进度）、`SpiritStoneRule`、`ReleasePedestalRule`（4/轮稳释、非空壳底抽禁用）、`LowSpiritStoneItem`（0–80 充能/仅满石作筑基药引）、`SpiritSpringStoneBlock`（邻水源扣 4 地气聚下品灵泉水）、`ReleasePedestalBlock`+BE、耐火灵砖/回热烟道/石阵基/铜热靴/回灵散/筑基辅丹、446 灵气与 94 热量总账单测
- In-Progress / Unfinished Files: 无（步骤 6 已闭环）
- Next Exact Action: 执行 Phase 7 终验（纯规则 `javac` + `clean compileJava build test prepareServerRun` + 专用服真进程 `Done`/`stop` 校验），回写完整 5 项门禁与中文交接提示词，推送 `origin/dev/solo` 并关机。
- Next Verification Command: .\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain
