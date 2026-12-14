# Spec Delta

## MODIFIED Requirements

### Requirement: 佩戴与互动
玩偶物品 SHALL 可放置为方块，也可佩戴：Curios 已加载且 `doll:0` 可用时优先放入专属 `doll` 槽，否则放入原版头盔槽；Curios 通用 `head` 槽 MUST NOT 接受或识别玩偶。普通 Maixr、MAGA/MAX、牛奶和真理玩偶效果 MUST 一致识别原版头盔槽与 Curios `doll` 槽。真理玩偶主副手保护 MUST 保留。Curios 相关调用 MUST 有 `ModList.isLoaded()` 守卫。

#### Scenario: 真理玩偶救主
- **WHEN** 真理玩偶位于原版头盔槽、Curios `doll` 槽或主副手，且玩家死亡
- **THEN** 死亡取消，生命值恢复到 1，获得再生 II 与吸收 II，真理玩偶消耗 1 个

#### Scenario: 佩戴 Maixr 玩偶获得夜视
- **WHEN** 玩家在原版头盔槽或 Curios `doll` 槽佩戴 Maixr 玩偶
- **THEN** 夜视效果持续刷新

#### Scenario: 通用头饰槽不识别玩偶
- **WHEN** 玩偶位于 Curios 通用 `head` 槽
- **THEN** 不触发佩戴效果或渲染，MemoryTomorrow 快捷键无效

### Requirement: 旋转动画
放置的玩偶方块和有效佩戴位置 SHALL 支持通过主手空手右键切换旋转动画，旋转状态持久化并同步到客户端。头顶渲染层 SHALL 按佩戴物品的 `maixr_spin` 状态显示旋转；Curios 通用 `head` 槽中的玩偶 MUST NOT 被识别或渲染。

#### Scenario: 放置的玩偶旋转
- **WHEN** 空手右键放置的玩偶方块
- **THEN** 旋转状态切换并同步到客户端渲染

#### Scenario: 佩戴的玩偶旋转
- **WHEN** 玩家佩戴玩偶时主手空手右键空气
- **THEN** 切换有效位置中优先级最高的玩偶旋转状态并同步到头顶渲染
