# Proposal

## Why

Maixr Core 的玩偶体系尚无可主动提供随机物品的玩偶，整合包测试与游玩缺少一个按玩家进度从模组物品切换到原版物品的奖励入口。新增 VisionaryChen 玩偶可复用现有玩偶的放置、佩戴和 AE2 网络能力，并将已有 R 快捷键扩展为按当前玩偶上下文触发对应功能。

## What Changes

- 新增 VisionaryChen 玩偶物品与可放置方块，使用附件提供的 64x64 玩家皮肤制作现有玩偶模型使用的纹理；接入普通玩偶的放置、Curios `doll` 专属槽/原版头盔槽佩戴，以及 AE2 单频道在线和每分钟产出行为。
- 新增玩家持久计数与配置阈值：正式环境默认 1 次，开发环境默认 1000 次；前 N 次从所有非 `minecraft` 命名空间注册物品中抽取，之后从原版物品池抽取。排除 `minecraft:air`，保留 VisionaryChen 自身。
- VisionaryChen 的 Shift+右键（包括指向方块）和快捷键触发随机抽取；每次数量均匀随机 1–12，触发即计数，背包无法接收时将物品掉落到世界。
- 将现有 R 变身快捷键改为玩偶使用快捷键：主手 VisionaryChen 优先，其次副手，再检查有效佩戴位置；未命中 VisionaryChen 时，若佩戴“致回忆中的明日”则保持原有变身行为。
- 更新玩偶网络能力规范和“致回忆中的明日”快捷键规范，记录新玩偶及 R 键上下文分派行为。

## Capabilities

### New Capabilities

- `visionary-chen-doll`: VisionaryChen 玩偶、玩家使用次数、物品池切换、随机发放、快捷键与交互行为。

### Modified Capabilities

- `doll-ae2-network`: 将 VisionaryChen 纳入可放置玩偶的 ME 网络频道、在线与周期产出契约。
- `memory-tomorrow-doll`: 调整 R 键入口，使它先响应 VisionaryChen，再在未命中时保留“致回忆中的明日”佩戴变身功能。

## Impact

- 影响 `MaixrMod`、玩偶物品/方块/方块实体注册、`MaixrConfig`、玩家持久附件、随机物品发放逻辑、`MaixrNetwork`、客户端快捷键与事件，以及 AE2 能力注册。
- 资源影响包括玩家皮肤转换后的玩偶纹理、模型/方块状态/物品模型、名称本地化和创造栏条目；文档影响 README 与 `_docs/玩偶接入AE2.md`。
- 不新增模组依赖；AE2 为项目现有必需依赖，Curios 继续作为可选依赖并遵守加载守卫。
