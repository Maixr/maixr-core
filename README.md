# Maixr Core

NeoForge **1.21.1** 整合包《Project Negentropy》的核心模组。

- **modid**：`maixr`
- **版本**：2.8.0
- **依赖**：Minecraft 1.21.1、NeoForge（mods.toml 要求 ≥21.1.0，开发环境 21.1.234）、
  **AE2 19.2+**（必需，玩偶接网络功能）；
  Curios（可选，缺失时佩戴自动回退原版头盔槽）、
  SkyblockBuilder（可选，缺失时 `maixr:overworld_broken` 维度加载失败，其余功能不受影响）

---

## 主要功能

### 1. 破碎世界类型（`maixr:broken`）

逐方块**碎裂场**生成的破碎世界（**碎裂场仅作用于主世界**；下界/末地为原版生成）：

**全图统一碎裂水平**（无安全平静区）：裂缝毛边网络 + 板块碎裂散落 +
垂直漂移与断层错位，任何坐标的碎裂强度一致。

碎裂场随种子变化（同种子内同坐标永远一致）；震中区域炸坑状加重侵蚀
（幽匿块/脉络，**绝不生成潜声装置**）；保证一座「被炸毁的倒数第二基地」
叙事地标震中（静滞锚点东北 45°、2896 格）。
地形与结构完全解耦：村庄/要塞/末地传送门在无地形区域照常完整落地
（悬空遗迹）。详见 `_docs/破碎世界.md`。

### 2. 破碎结构（天空结构）

「破碎」世界里，天空（y ≥ 201）会随机悬浮**任意已注册结构**（原版 + 全部模组）：
默认全图每 100 区块一座（1/100）；代码保留按带加密分支
（`uniformBand` 调至 ≥2.5 时碎屑水平 1/40，默认配置不可达）。
走的是原版 `StructureStart` 注册路线，跨区块放置由原版保证。

> **天空结构不带地基**：村庄/前哨站/要塞这类带 `terrain_adaptation` 的结构，
> 其地形适配（Beardifier）会在 BIOMES 阶段被临时屏蔽，避免在虚空里摊成
> 两三格厚的浮空薄板。实现见 `SkyStructurePlacer.maskSkyReferences`。

### 3. 空域浮岩（天隙矿脉）

y=-50~300 的空中生成**细长裂隙石脉**（每 4x4 区块单元一道，长 96~224 格，
跨区块无缝拼合）。宿主按高度分带：y≤8 全深板岩、y<180 全石头、
y≥180 有 15% 概率整脉为**天空石**（可粉碎成 AE2 陨石粉）。
脉内嵌铁/铜/金/钻石/锌/锇/铅/锡/铀/硅岩/银/钨/铝/钛等矿石矿囊，
每囊独立抽矿种、按已装模组自动过滤。

### 4. 通行与伴生岛（破碎世界）

- **裂缝桥**（生成期、常开）：本区块内 2~12 格宽的裂缝自动架起 3 格宽石砖桥面，
  每区块最多 6 座、只连 y ≤ 100 的地表——眼前的裂口抬脚就过；
- **碎片道路网**（配置 `bridgesEnabled`，默认关）：跨碎片 A* 寻路建桥，
  坡度 ≤ 45°、中线铁轨、沙岩桥墩，已建连接跨会话去重——碎片之间的「基建」；
- **伴生岛**（生成期、常开）：按区块确定性放置**高空悬浮岛**——
  甘蔗水岛 / 梦晶岛 / 末地 / 下界 / 沙漠沙丘 / 球形水族馆 / 苔藓水洞岛（含美西螈）；
  基准高度固定 y = 250~300、约每 6 个区块 1 座，与地面脱钩
  （取水点需要造塔或飞行）；放置前检查高空净空，不会与天空结构、天隙矿脉重叠；
- **悬空晶洞治理**：生成入口直接拦截悬空晶洞；生成期清理悬空岩浆与小晶洞坨
  （常开）；加载期大晶洞补扫（`geodeCleanupEnabled`，默认关）。

详见 `_docs/破碎世界.md`「一点九、通行与伴生岛」。

### 5. 玩偶（fumo）

`maixr:maixr_skin_doll` 与 `maixr:truth_doll`

- 各占 **1 个频道**，接入后显示为在线设备；
- 接入期间**每分钟产出 1 个自己**，直接写入网络存储；
- 存储满时每 5 秒重试一次，不会丢产出；
- 没有频道 / 网络没电时暂停计时；
- 佩戴（原版头盔槽 / Curios 专属 `doll` 槽；Curios 通用 `head` 槽无效）时
  Maixr 玩偶给**夜视**；MAGA/MAX 给夜视，牛奶玩偶给饱和；
- 真理玩偶在**头盔槽 / Curios `doll` 槽 / 副手 / 主手**任一位置时，
  死亡触发**不死图腾保护**（生命值 1 + 再生 II + 吸收 II）并消耗 1 个；
- 可切换**旋转动画**：放置玩偶空手右键方块，佩戴玩偶空手右键空气；两者均同步旋转状态。旧存档中 Curios `head` 槽的玩偶不自动迁移，需重新佩戴到有效位置。

### 6. 致回忆中的明日（流萤/萨姆双形态玩偶，`maixr:memory_tomorrow_doll`）

崩坏：星穹铁道流萤主题玩偶，完整继承玩偶体系（占 1 频道 / 每分钟产出自己 /
可佩戴 / 放置态与佩戴态均可切换旋转），另有专属玩法：

- **双形态外观**：初始**流萤**，变身时变为**萨姆**（物品、放置方块、玩家皮肤三处同步切换，
  周围玩家也能看到换肤）；放置态**蹲下右键**在流萤/萨姆外观间切换（仅视觉，挖掘仍掉落流萤）；
- **变身**：手持右键（不蹲下），或**佩戴时按下快捷键**（默认 R，可在控制设置改键）触发：
  播放"我将点燃星海"语音、获得 **10 秒创造飞行**（立即起飞）+ **速度 II**；
  到期自动还原（收回飞行、皮肤还原、播放流萤大招结束音效）；
- **冷却 30 秒**：从触发瞬间起算，物品上有原版冷却条；
- 佩戴无被动效果（夜视/图腾保护仍专属前两只玩偶）。

### 7. VisionaryChen 玩偶（`maixr:visionary_chen_doll`）

- 玩家持有或佩戴时按住 Shift 右键可抽取；按默认 **R 玩偶使用键**也可抽取，主手优先、副手其次、再查 Curios `doll` 槽和原版头盔槽；未找到 VisionaryChen 时，才回退到有效佩戴的“致回忆中的明日”变身。
- 每次奖励随机 **1–12 个**同种物品；超过最大堆叠数时拆分，背包放不下的部分掉落在玩家位置。每名玩家的抽取次数会跨死亡、重登和换维度保存。
- 前 `visionaryChenModdedDraws` 次从全部非 `minecraft` 命名空间的已注册物品中按物品条目均匀抽取（包含 VisionaryChen 自身），之后从非空气原版物品池抽取。新建配置开发环境默认 `1000`、正式环境默认 `1`，设为 `0` 时始终抽取原版物品池。
- 放置后与其他玩偶一样占用 **1 个 ME 频道**、在线时每 **1200 tick**产出 1 个自身；存储满每 **100 tick**重试，离线时计时暂停。

### 8. 创造猪咪复制配方

合成台内 1 只创造猪咪（`ae2lt:creative_pigmee_fumo`）+ 1 件任意物品 →
复制为一整组（64 个）。与 ae2lt 原版不同：**猪咪会被消耗**；
凡是"NBT 里藏着猪咪"的容器物品一律拒绝复制，防套娃刷物品。

### 9. /maixr 配方脚本命令

快捷栏 0~8 摆材料、产物拿在副手，`/maixr list-recipe` 一键生成**点击即复制**的
KubeJS 配方脚本：shaped / shapeless / 熔炼 / 高炉 / 烟熏 / 营火 / 切石 / 锻造，
外加 Create / Mekanism / AE2 常用类型（`list-create` / `list-mekanism` /
`list-ae2`）；每条自带 `event.remove` 覆盖行与 `maixr:` 配方 id，贴进
`kubejs/server_scripts` 即生效。`/maixr recipe-ids <mod>` 与
`/maixr recipe-dump <id>` 可查询既有配方的 id 与结构。本模组**不依赖 KubeJS**——
只生成脚本文本，不加载、不执行配方。

### 10. /maixr bench 生成性能基准（OP）

随机传送基准：`/maixr bench tp <次数> [最近] [最远]`（缺省 3000~20000 格）按
「世界种子 + 参数 + 序号」确定性派生目的地（同种子同参数坐标序列相同），
逐次记录墙钟与 MSPT 峰值，结束时汇总（含 MSPT 回落时长）；`/maixr bench stop`
可中断。配合 spark 火焰图定位生成热点，操作手册见
[生成性能测量](_docs/生成性能测量.md)。

### 11. /maixr 物品文本（改名 / 介绍，OP）

按**物品 id 全局**改写显示文本，存在 `config/maixr-item-texts.json`（可随整合包分发），
命令执行后**立即生效**，无需重启：

- `/maixr rename <文本>` —— 给主手物品改名（单行；支持 `§` 颜色代码），
  全服所有该 id 的堆叠都显示新名字；物品自带铁砧/命名牌名字时**不覆盖**；
- `/maixr reintroduct <文本>` —— 加介绍，插在名称正下方，支持 `\n` / `\r` 换行，行数不限；
- `/maixr reremove` —— 清除主手物品的名称与介绍（不动频道覆盖）；
- `/maixr retext reload` —— 手动改过 json 后重读并立即生效。

> 只对**中文客户端**显示（玩家裁定：改名只影响中文），不改 NBT、不改存档数据。

---

## 历史

早期版本还包含伊甸工程（世界修复/提交池/纪元）、裂隙抉择、弧光 Boss、
转化桌、故事物品、虚空凝尘等系统 —— 已整体移除，设计文档见 git 历史。

早期的人造排污鸟巢 / 粉红鸟巢多方块机器（Forge 1.20.1 旧代码，原放在 `_deferred_nest/`）
已**整体删除** —— 它们依赖已被 NeoForge 移除的 `LazyOptional` 能力体系，
旧代码见 git 历史；如需重做须按 NeoForge 的能力注册方式整套重写。

---

## 项目规范（OpenSpec）

本工程用 [OpenSpec](https://github.com/Fission-AI/OpenSpec) 管理规范与变更：

- `openspec/config.yaml` —— 项目约定（技术栈、代码硬规则、文档规范）；
- `openspec/specs/` —— 现有能力规范（`broken-world-type` / `doll-ae2-network` /
  `memory-tomorrow-doll` / `visionary-chen-doll` / `pigmee-duplication` / `maixr-recipe-commands` /
  `maixr-bench-commands`），
  改动对应行为前先改规范；
- `openspec/changes/` —— 变更提案（`/opsx:propose` 发起，归档后进 `changes/archive/`）；
- 校验：`openspec validate --specs --strict`。

设计与排查文档在 `_docs/`：[玩偶接入AE2](\_docs/玩偶接入AE2.md)、[破碎世界](\_docs/破碎世界.md)、[生成性能测量](\_docs/生成性能测量.md)。

---

## 构建

本工程使用 **ModDevGradle 2.0.146** + JDK 21（本机 JDK：`C:\Users\Administrator\.jdks\ms-21.0.12`，
已配好 `JAVA_HOME`；`build_run.cmd` 未设 `JAVA_HOME` 时自动回退到该路径）。

```bash
./gradlew build          # 网络可达：自动从 gradle.org / maven.neoforged.net / mavenCentral 在线解析
./gradlew build --offline  # 离线：需先备好 _maven/ 本地镜像（存在才启用，见 settings.gradle）
```

产物：`build/libs/MaixrCore-1.21.1-2.8.0.jar`

> `maven.neoforged.net` 在旧开发机不可达，因此 `settings.gradle` 保留了 `_maven`
> 本地镜像优先的机制 —— **`_maven/` 目录存在时才启用**并摘掉 neoforged.net 远程仓库
> （完全离线构建）；目录不存在时自动走官方仓库在线解析。`_maven/` 与 `libs/`
> 均在 `.gitignore` 中排除（体积大 / 第三方版权），需自行准备。

### 编译与开发运行依赖（放在 `libs/`，已配好）

| jar | 来源（Modrinth，NeoForge 1.21.1） | 用途 |
|---|---|---|
| `appliedenergistics2-19.2.18.jar` | ae2 | 玩偶接入 ME 网络（mods.toml 必需依赖） |
| `guideme-21.1.19.jar` | guideme | AE2 的必需传递依赖 |
| `curios-neoforge-9.5.1+1.21.1.jar` | curios | 玩偶佩戴（头饰槽） |
| `[空岛建立者] SkyblockBuilder-21.1.37.jar` | skyblock-builder | 破碎空岛生成器 |
| `LibX-1.21.1-6.0.15.jar` | libx | SkyblockBuilder 的必需传递依赖 |

> 重建 `libs/` 时从 Modrinth 按上表版本号下载对应文件并重命名即可（文件名与
> `build.gradle` 里的 `devModJars` 声明一致，SkyblockBuilder 需加 `[空岛建立者] ` 前缀）。

### 开发运行（`gradlew runClient`）

★ FML 在 dev 环境只从 `run/mods/` 文件夹发现模组 —— classpath 上的 jar
**不会被当作模组**（`additionalRuntimeClasspath` 实测无效，踩过的坑）。
`build.gradle` 里的 `syncDevMods` 任务挂在 runClient / runServer 之前，
自动把上面 5 个 jar 同步到 `run/mods/`，直接 `./gradlew runClient` 即可。

---

## 许可

见 [LICENSE](LICENSE)。
