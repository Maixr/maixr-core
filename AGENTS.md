# Maixr Core Agent 指南

Minecraft NeoForge 1.21.1 核心模组，modid `maixr`（3.0.0 起只含玩偶与 `/maixr` 工具命令；破碎世界地形已拆到独立模组 AENX-BrokenWorld）。项目使用 Java 21、ModDevGradle 2.0.146。

## 开始工作前

1. 阅读 `openspec/config.yaml`，了解项目上下文、技术约束和当前能力清单。
2. 阅读与改动相关的 `openspec/specs/` 规范及 `_docs/` 设计文档。能力清单以 `openspec/config.yaml` 和规范目录为准，不在本文件维护容易过期的版本快照。
3. 修改已有行为前，先更新对应规范；新增或较大范围的工作使用 `/opsx:propose` 建立变更，再按变更任务实现并归档。
4. 开始编辑前检查 `git status` 和当前分支。保留已有本地修改，不覆盖或清理与当前任务无关的内容；提交前确认改动范围和目标分支。

## 关键文档

- 破碎世界（AENX-BrokenWorld）设计文档已随地形迁到对方仓库，本仓库不再保留副本。
- `_docs/玩偶接入AE2.md`：玩偶方块实体接入 ME 网络的实现要点。
- `_docs/生成性能测量.md`：`/maixr bench` 基准口径与 spark 火焰图定位流程。
- `openspec/specs/`：能力的长期行为规范（`broken-world-type` 已随地形迁到 AENX-BrokenWorld）；规范校验使用 `openspec validate --specs --strict`。

## 技术约束

- 自定义区块生成器注册类型必须是 `MapCodec<? extends ChunkGenerator>`；不能以 `Codec` 代替。
- 网络包通过 `RegisterPayloadHandlersEvent` 注册。
- `net.minecraft.client.*` 引用只能出现在 `com/maixr/client/` 下，或受 `@EventBusSubscriber(value = Dist.CLIENT)` 限定的客户端代码中。
- 物品 NBT 使用 `NbtCompat` 和 Data Components。`getOrCreate` 返回副本，修改后必须写回。
- Curios 等可选依赖的调用必须先以 `ModList.isLoaded()` 检查依赖是否存在。
- 新增或修改文档中的数值常量时，必须与代码保持一致；修改代码常量时同步更新相关文档。
- NeoForge 1.21.1 不兼容的 Forge 1.20.1 旧实现不得直接恢复编译。需要重做已删除系统时，必须按 NeoForge 的能力注册方式重新设计。

## 构建与开发环境

```bash
./gradlew build
```

- 使用 JDK 21 构建。
- 运行时依赖和版本以 `build.gradle`、`gradle.properties`、`mods.toml`、README 及本机 `libs/` 为准；必需依赖缺失时开发运行会失败。
- 开发客户端与服务端从 `run/mods/` 加载模组；`runClient` 和 `runServer` 依赖 `syncDevMods` 将 `libs/` 中的依赖同步到该目录。FML 不会通过普通 classpath 加载这些模组。
- `libs/` 中的第三方 jar 和本地 `_maven/` 镜像属于本机依赖，不要提交。仅在 `_maven/` 已存在且确实用于离线环境时启用它，不要为在线构建创建空目录。
- 基准与测量产物（例如 `run-bench*/`、`_bench-data/`、`logs/`、`_tools/classes/`）不得提交。

## Git、提交与 Pull Request

### 分支与工作树

- 遵循用户当前任务指定的目标分支；如未指定，先检查仓库当前分支及项目协作约定，不要假设分支必然已同步远端。
- 拉取远端更新前检查工作树状态。若存在本地改动，先确认这些改动是否需要保留；未经明确授权，不得用 reset、clean、checkout 等方式丢弃它们。
- 提交前检查 `git diff`、`git diff --cached` 和 `git status`，确保只包含本次任务相关内容，不包含构建产物、依赖 jar、密钥或个人环境文件。
- 不要擅自创建提交、推送分支、创建 PR 或发布 Release；只有用户明确要求时才执行。

### 提交文本

- 提交标题使用简体中文，采用 `<type>: <简洁主题>` 格式；技术名词、路径、命令和代码标识可保留原文。
- 常用类型：`feat`（功能）、`fix`（修复）、`docs`（文档）、`refactor`（重构）、`perf`（性能）、`test`（测试）、`build`（构建依赖）、`chore`（维护）。
- 标题应具体描述结果或目的，避免“更新”“修改”“修复问题”等无法识别内容的泛化表述；建议控制在 72 个字符以内，不以句号结尾。
- 需要正文时，说明变更动机、主要行为变化及验证结果。行为或配置存在限制时，注明影响范围；没有正文信息价值时不强行添加。
- 示例：

```text
fix: 修复玩偶饰品槽效果检测不一致

统一佩戴和效果读取使用的饰品槽位。
验证：./gradlew build
```

### Pull Request 文本

- PR 标题与提交标题采用相同的类型前缀和简体中文主题；一个 PR 聚焦一个可说明、可审查的变更。
- PR 描述至少写明：
  - **背景/目的**：要解决的问题或需要的能力。
  - **变更内容**：用户可观察到的行为变化及重要实现范围。
  - **验证**：运行过的构建、测试或手动验证命令及结果；未运行的检查应明确注明原因。
  - **风险与兼容性**：已知影响、依赖条件、迁移或回滚注意事项；没有已知项时写“无已知影响”。
- 涉及 OpenSpec 行为规范时，列出对应的变更或能力规范；纯文档改动应注明无需运行代码测试。
- PR 文本保持准确，不宣称未实际执行的测试、构建、部署或审查结果。

## 依赖与项目状态

项目依赖版本、模组能力状态和迁移约束以仓库中的 `openspec/config.yaml`、`openspec/specs/`、构建脚本及 README 当前内容为准；本文件不维护会随开发变化的分支状态、提交哈希或本机绝对路径。
