# visionary-chen-doll Specification

## Purpose

VisionaryChen 玩偶为玩家提供可放置、可佩戴并接入 ME 网络的随机物品奖励入口。它按玩家持久使用次数在模组物品池与原版物品池之间切换，并支持快捷键与 Shift+右键触发。

## Requirements

### Requirement: 玩偶交互与奖励触发

VisionaryChen 玩偶 SHALL 可像普通玩偶一样通过普通右键放置或佩戴。玩家持有 VisionaryChen 时，Shift+右键 MUST 触发随机奖励，即使准星指向方块也不得放置或佩戴。快捷键触发规则由玩偶快捷键需求定义。

#### Scenario: 普通右键沿用玩偶行为
- **WHEN** 玩家未按 Shift 使用 VisionaryChen
- **THEN** 对方块右键执行放置，对空气右键按普通玩偶佩戴规则处理

#### Scenario: Shift 右键抽取
- **WHEN** 玩家按住 Shift 使用 VisionaryChen，无论目标为空气还是方块
- **THEN** 执行一次随机奖励，不执行该次使用对应的放置或佩戴

### Requirement: 玩家使用次数与物品池

VisionaryChen 的成功触发次数 SHALL 按玩家持久保存，并跨死亡、重生、重登和换维度保留。配置阈值 SHALL 允许非负整数；正式环境缺省值 SHALL 为 1，开发环境缺省值 SHALL 为 1000。触发前累计次数小于阈值时从所有非 `minecraft` 命名空间的已注册物品中抽取，否则只从 `minecraft` 命名空间抽取；两种池 MUST 排除 `minecraft:air`，模组物品池 MUST 包含 VisionaryChen 自身。阈值为 0 时每次都使用原版物品池。

#### Scenario: 前 N 次抽取模组物品
- **WHEN** 玩家累计成功触发次数小于配置阈值
- **THEN** 本次从全部非 `minecraft` 命名空间的注册物品中随机选择

#### Scenario: 达到阈值后抽取原版物品
- **WHEN** 玩家累计成功触发次数大于或等于配置阈值
- **THEN** 本次只从非空气的 `minecraft` 注册物品中随机选择

#### Scenario: 计数跨生命周期保留
- **WHEN** 玩家死亡、重生、登出重登或切换维度
- **THEN** 已累计的 VisionaryChen 触发次数保持不变

### Requirement: 随机奖励数量与计数时机

每次抽取 SHALL 从选中的物品池均匀随机选择一个物品，并为其生成 1 到 12 个物品的奖励数量；若所选物品最大堆叠数小于随机数量，则 SHALL 将该奖励拆分为合法堆叠。每次被有效触发的抽取 MUST 立即增加一次玩家计数；奖励优先进入玩家物品栏，无法完全收纳的部分 MUST 掉落在玩家所在世界。

#### Scenario: 抽取并发放奖励
- **WHEN** 玩家有效触发一次 VisionaryChen 抽取
- **THEN** 玩家收到一个随机物品，数量在 1 到 12 之间，成功发放部分及掉落部分合计等于抽取数量，且玩家计数增加 1

#### Scenario: 背包无法收纳奖励
- **WHEN** 随机奖励无法完全进入玩家物品栏
- **THEN** 未收纳部分掉落在玩家所在世界，且该次触发仍计入使用次数

### Requirement: 玩偶使用快捷键

现有默认 R 快捷键 SHALL 转为可改键的玩偶使用快捷键。触发时按主手、 副手、有效佩戴位置的优先顺序查找 VisionaryChen；找到后执行一次抽取。未找到 VisionaryChen 时，若有效佩戴位置存在“致回忆中的明日”则执行其变身行为；两者均未找到时 MUST 无效果。有效佩戴位置遵循玩偶专属 Curios `doll` 槽与原版头盔槽规则。

#### Scenario: 手持 VisionaryChen 使用快捷键
- **WHEN** 玩家按下玩偶使用快捷键且主手或副手持有 VisionaryChen
- **THEN** 触发一次 VisionaryChen 抽取，并按主手优先处理

#### Scenario: 佩戴 VisionaryChen 使用快捷键
- **WHEN** 玩家按下快捷键且双手没有 VisionaryChen，但有效佩戴位置有 VisionaryChen
- **THEN** 触发一次 VisionaryChen 抽取

#### Scenario: 快捷键保留“致回忆中的明日”变身
- **WHEN** 玩家没有手持或佩戴 VisionaryChen，但在有效佩戴位置佩戴“致回忆中的明日”
- **THEN** 触发该玩偶原有变身行为

#### Scenario: 快捷键没有适用玩偶
- **WHEN** 玩家按下快捷键且没有手持或有效佩戴的适用玩偶
- **THEN** 不产生效果且不增加 VisionaryChen 使用次数
