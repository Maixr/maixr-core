# Spec Delta

## ADDED Requirements

### Requirement: VisionaryChen 玩偶 ME 网络接入

VisionaryChen 方块实体 SHALL 与现有玩偶相同地接入 AE2：真实占用 1 个频道并显示为在线设备；接入且在线时每 1200 tick 向网络存储插入 1 个 VisionaryChen 玩偶物品；存储满时每 100 tick 重试，未取得频道或网络断电时产出计时原地暂停。其网络节点宿主能力 MUST 显式注册。

#### Scenario: VisionaryChen 接入网络
- **WHEN** ME 线缆连接到 VisionaryChen 玩偶且网络有频道和电力
- **THEN** 网络显示该玩偶为在线设备并占用 1 个频道

#### Scenario: VisionaryChen 周期产出
- **WHEN** VisionaryChen 已接入在线网络且网络存储有余位
- **THEN** 每 1200 tick 网络存储增加 1 个 VisionaryChen 玩偶物品

#### Scenario: VisionaryChen 存储满或离线
- **WHEN** 网络存储已满、玩偶未取得频道或网络断电
- **THEN** 存储满时每 100 tick 重试，离线期间产出计时暂停
