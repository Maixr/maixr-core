# Spec Delta

## MODIFIED Requirements

### Requirement: 手持右键变身与佩戴
手持玩偶物品右键（不蹲下）SHALL 触发变身；蹲下 + 手持右键 SHALL 触发佩戴。Curios 已加载且专属 `doll` 槽可用时优先放入该槽，否则回退到原版头盔槽；Curios 通用 `head` 槽 MUST NOT 作为佩戴位置。

#### Scenario: 手持变身
- **WHEN** 玩家手持玩偶物品右键空气（不蹲下）且不在冷却中
- **THEN** 触发变身（见变身效果需求）

#### Scenario: 蹲下佩戴
- **WHEN** 玩家蹲下 + 右键手持玩偶物品
- **THEN** 玩偶佩戴到 Curios `doll` 槽或原版头盔槽，不触发变身，并在玩家头顶渲染

#### Scenario: Curios 专属槽佩戴
- **WHEN** 玩家蹲下并右键手持玩偶，且 Curios 已加载并存在可用的 `doll` 槽
- **THEN** 玩偶进入 Curios `doll` 槽，不触发变身，并在玩家头顶渲染

#### Scenario: 原版头盔槽回退佩戴
- **WHEN** 玩家蹲下并右键手持玩偶，且 Curios 未加载或 `doll` 槽不可用、原版头盔槽为空
- **THEN** 玩偶进入原版头盔槽，不触发变身，并在玩家头顶渲染

### Requirement: 佩戴快捷键变身
模组 SHALL 注册一个可在控制设置中改键的快捷键（默认 R）。玩家在原版头盔槽或 Curios 专属 `doll` 槽佩戴本玩偶时按下该键 SHALL 触发变身；处于 Curios 通用 `head` 槽或未佩戴本玩偶时按下 MUST 无任何效果。

#### Scenario: 佩戴时按快捷键
- **WHEN** 玩家佩戴本玩偶（原版头盔槽或 Curios `doll` 槽）并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 未佩戴时按快捷键
- **WHEN** 玩家未在原版头盔槽或 Curios `doll` 槽佩戴本玩偶时按下快捷键
- **THEN** 无任何效果

#### Scenario: 专属槽佩戴时按快捷键
- **WHEN** 玩家在 Curios `doll` 槽佩戴本玩偶并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 头盔槽佩戴时按快捷键
- **WHEN** 玩家在原版头盔槽佩戴本玩偶并按下快捷键
- **THEN** 服务端校验通过后触发变身

#### Scenario: 通用头饰槽或未佩戴时按快捷键
- **WHEN** 玩家仅在 Curios `head` 槽佩戴本玩偶，或未在有效位置佩戴本玩偶时按下快捷键
- **THEN** 无任何效果

### Requirement: 放置态交互
放置的玩偶 SHALL 支持空手右键（不蹲下）切换旋转动画和蹲下右键切换流萤/萨姆外观；佩戴中的玩偶在原版头盔槽或 Curios `doll` 槽中显示在玩家头顶，并可通过空手右键切换旋转。

#### Scenario: 蹲下切换外观
- **WHEN** 玩家蹲下右键放置的玩偶
- **THEN** 外观在流萤/萨姆之间翻转，且不影响旋转状态

#### Scenario: 空手右键旋转
- **WHEN** 玩家不蹲下空手右键放置的玩偶
- **THEN** 旋转动画开启/关闭，与现有玩偶行为一致

#### Scenario: 放置态旋转
- **WHEN** 玩家不蹲下空手右键放置的玩偶方块
- **THEN** 旋转动画开启或关闭，与现有放置态行为一致

#### Scenario: 佩戴态头顶渲染与旋转
- **WHEN** 玩家将本玩偶佩戴在原版头盔槽或 Curios `doll` 槽
- **THEN** 玩偶显示在玩家头顶，空手右键可切换旋转状态
