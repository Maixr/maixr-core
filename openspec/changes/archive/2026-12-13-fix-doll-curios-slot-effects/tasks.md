# Tasks

## 1. Curios 专属槽与统一位置访问

- [x] 1.1 在 `src/main/resources/data/curios/curios/slots/doll.json` 定义单格 `doll` 槽，并在 `src/main/resources/data/curios/tags/items/doll.json` 列出全部可佩戴玩偶；用带 Curios 的资源加载或 JSON 校验确认槽位和标签可被识别。
- [x] 1.2 重构 `MaixrCurios` 的佩戴、读取和写回入口，仅访问 `doll:0`，对 Curios 未加载、槽不存在、槽满和 API 异常安全返回；验证源码中玩偶逻辑不再把 Curios `head` 作为有效位置。
- [x] 1.3 更新 `MaixrDollItem` 与 `MemoryTomorrowDollItem` 的佩戴路径，按 `doll:0` 优先、原版头盔槽回退的顺序处理所有玩偶；验证两种有效位置及两者都占用时的固定优先级。

## 2. 服务端效果与交互行为

- [x] 2.1 统一普通 Maixr、MAGA/MAX、牛奶和真理玩偶的有效佩戴检测为原版头盔槽或 `doll:0`，保留真理玩偶主副手保护；验证夜视、饱和和死亡保护在两种有效位置生效，在 Curios `head` 槽不生效。
- [x] 2.2 更新“致回忆中的明日”的快捷键变身和变身期间标记同步，仅接受原版头盔槽或 `doll:0`；验证 `head` 槽和未佩戴时快捷键无效果，冷却与现有变身时序不变。
- [x] 2.3 保留佩戴态空手右键旋转入口，仅限原版头盔槽或 `doll:0` 中的玩偶；修正 `MaixrDollItem.toggleSpin()` 使用 `NbtCompat.set()` 写回，并验证佩戴态与放置态旋转状态持久化、同步和渲染。

## 3. 客户端渲染与文档同步

- [x] 3.1 更新 `MaixrClientEvents` 头顶玩偶查询为原版头盔槽优先、`doll:0` 次之，忽略 Curios `head` 槽；验证两种有效位置均在头顶渲染并按旋转状态显示。
- [x] 3.2 同步 README、`_docs/玩偶接入AE2.md` 及相关源码注释，说明专属 `doll` 槽、原版头盔槽和通用 `head` 槽的行为，以及放置态和佩戴态均可旋转；验证文档中的佩戴规则与实现一致。
- [x] 3.3 为 Curios 存在和缺失两种运行条件补充可重复的手动验证记录或测试覆盖，包含专属槽佩戴、原版头盔回退、旧 `head` 槽无效、效果读取、头顶渲染、佩戴态与放置态旋转；验证记录明确未自动迁移旧存档物品。

## 4. 集成验证

- [x] 4.1 运行 `openspec validate --specs --strict`，修复规范格式、场景和 delta 完整性问题。
- [x] 4.2 使用项目要求的 JDK 21 运行 `./gradlew build`，确认 NeoForge 编译、资源处理和 Curios 可选依赖加载均通过，并检查 `git diff` 只包含本变更相关文件。
