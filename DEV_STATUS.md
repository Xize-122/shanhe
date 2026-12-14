# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: M0 完成 → 即将开始步骤 1（石屋：蒲团、引气盏、地气列、首次吐纳与能力持久化）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test --rerun-tasks --info --no-daemon` -> PASS (exit 0; `build/libs/shanhe-0.1.0-alpha.jar` 3,712 B, `build/devlibs/shanhe-0.1.0-alpha.jar` 3,384 B)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --info --no-daemon` -> PASS (1 passed, 0 failed, 0 skipped; `BootstrapSmokeTest`)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: `runServer` (bootstrap via `serverRunVmArgs.txt` + `serverRunProgramArgs.txt`, `stop` on `Done (`) -> PASS (exit 0; `Shanhe mod initialized (1.20.1 / NeoForge)`, `NeoForge v47.1.106 Initialized`, `Done (1.054s)!`, clean save & exit)
  5. Relog / Unload Persistence: NOT_RUN (M0 空壳尚未含存档方块实体，将在步骤 1 补齐并实测)
- Completed Subtasks:
  - M0：在 `dev/solo` 建立 Gradle Wrapper (8.14.9)、ModDevGradle LegacyForge (2.0.150) + `net.neoforged:forge:1.20.1-47.1.106`、JDK 17 构建、双端安全入口 `ShanheMod`、客户端隔离桩 `ShanheClientSetup`、JUnit 5 冒烟测试与专用服启停验证
- In-Progress / Unfinished Files: 无（M0 已闭环）
- Next Exact Action: 实现首版步骤 1（`rules/qi` 纯规则 + 蒲团/引气盏/地气 `SavedData`/角色 `Capability` + 分立拆块散气/卸载保进度测试）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --info --no-daemon
