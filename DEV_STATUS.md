# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 2 完成 → 即将开始步骤 3（首炉：铜片、单块丹炉芯、0–15 温尺与暖息散）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (20 passed, 0 failed, 0 skipped：新增 `HerbGardenRuleTest`×4、`Step2ResourcesTest`×2)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: 步骤 1 已实证 PASS (Done + stop exit 0)；步骤 2 仅完成 `prepareServerRun`，未重跑专用服进程（将在步骤 3 与终验一并复跑）
  5. Relog / Unload Persistence: PASS (规则级快照持久化与真拆块散气已在单测复验；客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳与基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 与蒲团/引气盏/地气列/角色能力（`fea0507`）
  - 步骤 2（药畦）：`rules/herb`（育种盆 6 气、鲜药 600 轮三档粗粒度衰减、灵药架 120 轮干制/过期枯渣）；1.20.1 接入（`seedling_basin`、`herb_drying_rack` 顶侧进底出 `IItemHandler`、`spirit_farmland` 纯 `BlockState` 零 BE、三种作物、鲜干药、16×16 资产与配方战利品表）
- In-Progress / Unfinished Files: 无（步骤 2 已闭环）
- Next Exact Action: 实现首版步骤 3（首炉：铜片、`alchemy_furnace` 0–15 火候尺/温养/过火判废/封闭在制槽、暖息散）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain
