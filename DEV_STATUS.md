# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 1 完成 → 即将开始步骤 2（药畦：育种盆、三种灵植、鲜干药与灵药架、灵田零 BE）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0; `build/libs/shanhe-0.1.0-alpha.jar` 78,815 B；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (14 passed, 0 failed, 0 skipped：`BootstrapSmokeTest`×1、`Step1ResourcesTest`×2、`EarthQiColumnRoundTest`×4、`FirstInductionGuaranteeTest`×2、`PlayerCloneBranchTest`×3、`QiLampBreakDispersesQiTest`×1、`QiLampUnloadPreservesProgressTest`×1)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: `runServer` (`serverRunVmArgs.txt` + `serverRunProgramArgs.txt`, `stop` on `Done (`) -> PASS (exit 0; `Done (1.469s)!`, 零 `shanhe` 配方/战利品表/加载报错，正常保存卸载)
  5. Relog / Unload Persistence: PASS (规则级快照持久化与真拆块散气已在分立单测 `QiLampBreakDispersesQiTest` / `QiLampUnloadPreservesProgressTest` / `PlayerCloneBranchTest` 实证；游戏客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳、工具链锁定与专用服基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 纯规则（地气列 120 上限/每轮先恢复 2 后供 2、多盏轮转限额 2、引气盏 6 轮聚 12 返 4 留 8、缺气个人保底 1、真拆块 `disperseOnBreak` vs 卸载 `Snapshot` 严格分离、1200 刻结真元与 `copyForClone` 双分支）；1.20.1 接入（`meditation_mat` 无 BE、`qi_lamp`+BE+测气物品、`EarthQiSavedData`、20 刻全局轮时钟、`CultivationProvider`、`SyncCultivationPacket`、16×16 青绿丹青贴图、立体模型、双语与原版字幕、3×3 配方与无 `copy_nbt` 战利品表）
- In-Progress / Unfinished Files: 无（步骤 1 已闭环）
- Next Exact Action: 实现首版步骤 2（药畦：育种盆、三种灵植、鲜干药与灵药架、灵田纯 BlockState 零 BE）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain
