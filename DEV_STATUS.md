# 《山河问道》开发状态与交接台账（DEV_STATUS.md）

- Active Milestone: 步骤 3 完成 → 即将开始步骤 4（自冶：晶屑/灵墨/刻纹石板/阵盘/小旗/聚灵眼、灵铜首锭与炼器炉芯）
- Active Branch: dev/solo
- Base Main Commit: 4178511
- Package Root: io.github.xize122.shanhe
- Toolchain Target: Minecraft 1.20.1 + net.neoforged:forge:1.20.1-47.1.106 + JDK 17 (Temurin 17.0.21.1+2) + ModDevGradle LegacyForge 2.0.150 + Gradle 8.14.9
- Last Verified Gates (5 Gates):
  1. Build: `.\gradlew.bat clean compileJava build test prepareServerRun --rerun-tasks --no-daemon --console=plain` -> PASS (exit 0；`javac --release 17 -encoding UTF-8` 纯规则独立编译 exit 0)
  2. Tests Executed: `.\gradlew.bat test --rerun-tasks --no-daemon --console=plain` -> PASS (24 passed, 0 failed, 0 skipped：新增 `AlchemyFurnaceRuleTest`×4)
  3. Client Launch: NOT_RUN (无人工图形窗口操作)
  4. Dedicated Server: `runServer` (`serverRunVmArgs.txt` + `serverRunProgramArgs.txt`, `stop` on `Done (`) -> PASS (exit 0; `Done (1.452s)!`, 零 `shanhe` 配方/战利品表/加载报错，正常保存卸载)
  5. Relog / Unload Persistence: PASS (规则级快照持久化与真拆炉芯产中断残胚已在单测复验；客户端实操重登 NOT_RUN)
- Completed Subtasks:
  - M0：工程空壳与基线（`7af544f`）
  - 步骤 1（石屋）：`rules/qi` 与蒲团/引气盏/地气列/角色能力（`fea0507`）
  - 步骤 2（药畦）：`rules/herb` 与育种盆/零 BE 灵田/三种作物/灵药架（`bf29bf2`）
  - 步骤 3（首炉）：`rules/furnace`（0–15 温尺、单块上限 7 与超温方零扣料拒开、3 轮过火判废、30 轮温养上限+2 热复温、真拆炉出中断残胚 vs 卸载续跑、4 模式比较器）；1.20.1 接入（`copper_sheet`、`alchemy_furnace` 分面 `IItemHandler` 与红石口、`nuanxi_powder`、`waste_pill_dregs`、`interrupted_embryo`、16×16 资产与配方）
- In-Progress / Unfinished Files: 无（步骤 3 已闭环）
- Next Exact Action: 实现首版步骤 4（自冶：天然晶屑、基础灵墨、刻纹石板、阵盘、小旗、聚灵眼、灵铜粗胚/锭与单块炼器炉芯）
- Next Verification Command: .\gradlew.bat clean compileJava build test --rerun-tasks --no-daemon --console=plain
