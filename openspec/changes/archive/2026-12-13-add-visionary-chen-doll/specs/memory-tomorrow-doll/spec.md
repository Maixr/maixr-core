# Spec Delta

## MODIFIED Requirements

### Requirement: 佩戴快捷键变身

模组 SHALL 注册一个可在控制设置中改键的玩偶使用快捷键（默认 R）。按键处理 SHALL 先按主手、 副手、有效佩戴位置的顺序查找 VisionaryChen；找到时执行 VisionaryChen 抽取。未找到 VisionaryChen 时，玩家在原版头盔槽或 Curios 专属 `doll` 槽佩戴本玩偶时按下该键 SHALL 触发变身；Curios 通用 `head` 槽或未佩戴适用玩偶时按下 MUST 无任何效果。

#### Scenario: 手持 VisionaryChen 时快捷键优先抽取
- **WHEN** 玩家按下快捷键且主手或副手持有 VisionaryChen
- **THEN** 执行一次 VisionaryChen 抽取，不触发“致回忆中的明日”变身

#### Scenario: 佩戴 VisionaryChen 时快捷键抽取
- **WHEN** 玩家双手没有 VisionaryChen，但在有效位置佩戴 VisionaryChen 并按下快捷键
- **THEN** 执行一次 VisionaryChen 抽取

#### Scenario: 佩戴时按快捷键
- **WHEN** 玩家没有手持或佩戴 VisionaryChen，佩戴本玩偶（原版头盔槽或 Curios `doll` 槽）并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 未佩戴时按快捷键
- **WHEN** 玩家未手持或在有效位置佩戴 VisionaryChen，且未在原版头盔槽或 Curios `doll` 槽佩戴本玩偶时按下快捷键
- **THEN** 无任何效果

#### Scenario: 专属槽佩戴时按快捷键
- **WHEN** 玩家没有手持或佩戴 VisionaryChen，在 Curios `doll` 槽佩戴本玩偶并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 头盔槽佩戴时按快捷键
- **WHEN** 玩家没有手持或佩戴 VisionaryChen，在原版头盔槽佩戴本玩偶并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 通用头饰槽或未佩戴时按快捷键
- **WHEN** 玩家未手持或在有效位置佩戴 VisionaryChen，且本玩偶仅位于 Curios 通用 `head` 槽或未在有效位置佩戴时按下快捷键
- **THEN** 无任何效果
