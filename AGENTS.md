# Maixr Core — Agent 指南

Minecraft NeoForge 1.21.1 模组（modid `maixr`，v3.0.0）。Java 21 + ModDevGradle 2.0.146。
**只含玩偶 + 命令工具**；破碎世界地形在 3.0.0 拆到了 AENX-BrokenWorld。

## 模块边界（先读）

| 内容 | 所在 |
|---|---|
| 玩偶（方块/物品/BE/音效/变身/AE2 网络/Curios） | **本仓库** `com.maixr` |
| `/maixr` 配方脚本命令、`/maixr bench`、猪咪复制配方 | **本仓库** |
| 破碎世界地形（碎裂场/天空结构/矿脉/连桥/出生点） | **AENX-BrokenWorld**（`aenx_brokenworld`） |

**不要把地形代码搬回来。** 两边已各自独立构建、独立发版。

## 规范入口（先读，按序）

1. `openspec/config.yaml` — 项目约定全文（技术栈、当前能力清单、1.21.1 移植硬规则、文档规范）
2. `openspec/specs/` — 能力规范：`doll-ae2-network` / `memory-tomorrow-doll` /
   `pigmee-duplication` / `maixr-recipe-commands` / `maixr-bench-commands`
   （`broken-world-type` 已迁到 AENX-BrokenWorld）
   **改行为前先改对应 spec，再改代码**；校验用 `openspec validate --specs --strict`
3. 变更流程：`/opsx:propose` 发起变更提案（写进 `openspec/changes/`），实现后归档

## 关键文档

- `_docs/玩偶接入AE2.md` — 玩偶方块实体接入 ME 网络的实现要点
- `_docs/生成性能测量.md` — `/maixr bench` 与 spark 火焰图的测量口径陷阱（必读）
- 地形设计文档 `_docs/破碎世界.md` 已随代码迁到 AENX-BrokenWorld，本仓库不再保留副本

## 硬规则速查

- 网络包走 `RegisterPayloadHandlersEvent`；客户端类引用只允许出现在 `com/maixr/client/`
- 物品 NBT 走 `NbtCompat`（Data Components）；`getOrCreate` 返回副本，改完必须 `set` 写回
- Curios 调用必须有 `ModList.isLoaded()` 守卫
- **AE2 是必需依赖**：`MaixrDollBlockEntity extends AENetworkedBlockEntity`，
  且 `MaixrMod` 构造器里有 `MaixrAe2Integration::registerCapabilities` 方法引用
  （会在此刻解析 AE2 类）。不要试图改成软依赖，除非做双 BE 重构
- 文档中的常量值必须与代码常量一致

## 存档兼容红线

- **玩偶相关的所有 id 必须保持 `maixr:*`**：`maixr:maixr_skin_doll`、`maixr:truth_doll`、
  `maixr:memory_tomorrow_doll`、`maixr:memory_doll_transform`、`maixr:sam_transform`、
  三个网络包 id、`curios` 头部标签、配方 `maixr:maixr_skin_doll` 与
  `maixr:creative_pigmee_duplication`
- 物品数据组件键 `maixr_spin` / `maixr_sam`、BE NBT 键 `Spinning` / `Cooldown`
  也不要改名（会让已有玩偶丢状态）
- `config/maixr-common.toml` 文件名由 modid 决定，改名 = 玩家配置丢失
- 破碎世界的 id 已全部迁到 `aenx_brokenworld:*`；本仓库不应再出现这些 id

## Git 约定

- 工作分支 `main` 为基线；本仓库 3.0.0 的拆分在 `chore/split-worldgen` 提交
- 基准/测量产物（`run-bench*/`、`_bench-data/`、`logs/`、`_tools/classes/`）已在 `.gitignore`，永不入库

## 构建

```bash
./gradlew build
```

- 本机 JDK 21 在 `D:\dev-env\.jdks\ms-21.0.12`；`GRADLE_USER_HOME=D:\dev-env\gradle`
- `libs/` 共 3 个 jar 已就位（AE2 19.2.18 / guideme 21.1.19 / Curios 9.5.1+1.21.1），
  均在 `.gitignore` 中
- dev 运行从 `run/mods/` 发现模组：`syncDevMods` 自动同步，`runClient`/`runServer` 已依赖它
- `ae2` 是 mods.toml 的必需依赖，dev 环境缺它启动即崩（"Mod maixr requires ae2"）
- `_maven/` 离线镜像存在才启用；本机没有它，走在线解析
