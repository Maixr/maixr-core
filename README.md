# Maixr Core

NeoForge **1.21.1** 整合包《Project Negentropy》的核心模组 —— 玩偶（fumo）与开发工具集。

- **modid**：`maixr`
- **版本**：3.0.0
- **依赖**：Minecraft 1.21.1、NeoForge（mods.toml 要求 ≥21.1.0，开发环境 21.1.234）、
  **AE2 19.2+**（必需，玩偶接网络功能）；
  Curios（可选，缺失时佩戴自动回退原版头盔槽）

---

## ⚠️ 3.0.0 破坏性变更：破碎世界地形已拆出

**「破碎」世界类型（碎裂场 / 天空结构 / 天隙矿脉 / 连桥 / 出生点接管）已整体拆到独立模组
[AENX-BrokenWorld](https://github.com/tomorrow325/AENX-BrokenWorld)**
（modid `aenx_brokenworld`，命名空间同名）。

| 情况 | 要做的事 |
|---|---|
| 只是用玩偶 / `/maixr` 命令，不玩破碎世界 | 直接升到 3.0.0，无需其他操作 |
| 有破碎世界存档（2.4.0 及以前） | 装 AENX-BrokenWorld + 跑 `_tools/migrate_maixr_save.py` 迁移存档 |
| 要新开破碎世界 | 装 AENX-BrokenWorld，世界类型选「破碎」 |

**为什么必须迁移**：地形 id 从 `maixr:` 改成 `aenx_brokenworld:`，而 NeoForge 1.21.1
已移除 `MissingMappingsEvent`（1.20.5+ 删除），无法在加载时自动重映射。不迁移的话
世界会因为找不到生成器而拒绝加载。

迁移工具、详细步骤与配置迁移表见 **[AENX-BrokenWorld 的 README](https://github.com/tomorrow325/AENX-BrokenWorld#从-maixr-core-240-升级重要)**。

**没有受到影响的东西**：玩偶的方块 / 物品 / 方块实体 / 音效 / 配方 / 变身附件 id
全部保持 `maixr:*`，旧存档里的玩偶和配方书条目照常可用；`config/maixr-common.toml`
也仍在原位（只剩 `dollSoundEnabled`）。

---

## 主要功能

### 1. 玩偶（fumo）

皮肤为 `maixr:maixr_skin_doll` 与 `maixr:truth_doll`。

- 每只玩偶占用 1 个 AE2 频道；接上网络后**每分钟**产出一份自身副本，直接写入网络存储
- 存储满时每 5 秒重试；无频道或无网络电力时暂停产出
- Maixr 玩偶佩戴时提供夜视；真理玩偶在任意槽位都能触发不死图腾保护
- 空手右键切换旋转动画

### 2. 「致回忆中的明日」（`maixr:memory_tomorrow_doll`）

《崩坏：星穹铁道》流萤/萨姆主题玩偶，双形态外观。

- 手持右键，或佩戴时按绑定键（默认 `R`）变身
- 变身期间 10 秒创造飞行 + 速度 II，播放语音，冷却 30 秒
- 无被动效果

### 3. 创造猪咪复制配方

1 只创造猪咪 + 任意物品 → 复制为一整组（64）。猪咪被消耗。
NBT 里藏了猪咪的容器会被拒绝，防止递归复制。

### 4. `/maixr` 配方脚本命令

- `list-recipe` / `list-recipeless` / `list-smelting` / `list-blasting` /
  `list-smoking` / `list-campfire` / `list-stonecutting` / `list-smithing` / `list-remove`
  从快捷栏（0–8 材料）+ 副手（产物）生成可点击复制的 KubeJS 脚本
- `list-create` / `list-mekanism` / `list-ae2` 生成对应模组的配方调用
- `recipe-ids` / `recipe-dump` 查询已注册配方（**不依赖 KubeJS**）
- `bench tp|stop`（OP）随机传送基准，配合 spark 火焰图定位生成性能

> `bench` 的测量对象是破碎世界地形，需先安装 AENX-BrokenWorld 才有意义。

---

### 5. `/maixr` 物品文本（改名 / 介绍，OP）

按**物品 id 全局**改写显示文本，存在 `config/maixr-item-texts.json`（可随整合包分发），
命令执行后**立即生效**，无需重启：

- `/maixr rename <文本>` —— 给主手物品改名（单行；支持 `§` 颜色代码），
  全服所有该 id 的堆叠都显示新名字；物品自带铁砧/命名牌名字时**不覆盖**；
- `/maixr reintroduct <文本>` —— 加介绍，插在名称正下方，支持 `\n` / `\r` 换行，行数不限；
- `/maixr reremove` —— 清除主手物品的名称与介绍（不动频道覆盖）；
- `/maixr retext reload` —— 手动改过 json 后重读并立即生效。

> 只对**中文客户端**显示（玩家裁定：改名只影响中文），不改 NBT、不改存档数据。

## 历史

已移除的系统：伊甸工程、裂隙抉择、弧光 Boss、转化桌、故事物品、虚空凝尘。
旧 Forge 1.20.1 的人造排污/粉红鸟巢多方块机（依赖 `LazyOptional`，NeoForge 已移除）已整体删除。

3.0.0 拆出：破碎世界地形 → AENX-BrokenWorld。

## 项目规范（OpenSpec）

- `openspec/config.yaml` 是项目约定全文
- `openspec/specs/` 是能力规范：`doll-ae2-network` / `memory-tomorrow-doll` /
  `pigmee-duplication` / `maixr-recipe-commands` / `maixr-bench-commands`
  （`broken-world-type` 已随地形迁到 AENX-BrokenWorld）
- 校验：`openspec validate --specs --strict`
- 设计文档在 `_docs/`：`玩偶接入AE2.md`、`生成性能测量.md`

## 构建

```bash
./gradlew build
```

- JDK 21 + ModDevGradle 2.0.146
- 输出：`build/libs/MaixrCore-1.21.1-3.0.0.jar`
- 在线解析可用；离线开发机需要 `_maven/` 镜像（存在才启用）
- `libs/` 需要（编译期 `compileOnly`，不进 jar）：
  - `appliedenergistics2-19.2.18.jar`（必需）
  - `guideme-21.1.19.jar`（AE2 传递依赖）
  - `curios-neoforge-9.5.1+1.21.1.jar`（可选）
- dev 运行从 `run/mods/` 发现模组，`syncDevMods` 任务自动同步

## 许可

见 [LICENSE](LICENSE)。
