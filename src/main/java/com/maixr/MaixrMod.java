package com.maixr;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

/**
 * Maixr Core（NeoForge 1.21.1）：
 * <ul>
 *   <li>「破碎」世界类型（{@code maixr:broken}）—— 逐方块碎裂场（静滞四带渐变 +
 *       裂缝噪声 + Voronoi 板块 + 震中）三维度应用 + 天空结构 + 空域浮岩；
 *       出生/复活走原版逻辑（平静区地表，开局空岛系统已移除）</li>
 *   <li>玩偶（fumo）：Maixr 皮肤玩偶 / 真理玩偶，可接入 AE2 ME 网络（占频道、每分钟产出）</li>
 *   <li>创造猪咪复制配方（消耗版）</li>
 * </ul>
 * 其余系统（伊甸工程 / 裂隙抉择 / 弧光 Boss / 转化桌 / 故事物品 / 虚空凝尘等）已整体移除。
 */
@Mod(MaixrMod.MODID)
public class MaixrMod {
    public static final String MODID = "maixr";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, MODID);
    /** 世界生成 Feature（空域浮岩） */
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(BuiltInRegistries.FEATURE, MODID);

    /** 空域里的天隙矿脉：宿主 stone/deepslate/ae2:sky_stone_block + 内嵌矿石矿囊 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SKY_STONE_CLUSTER =
            FEATURES.register("sky_stone_cluster", () -> new SkyStoneClusterFeature(
                    NoneFeatureConfiguration.CODEC));

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<Block, Block> SKIN_DOLL = BLOCKS.register("maixr_skin_doll",
            () -> new SkinDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion()));
    public static final DeferredHolder<Item, Item> SKIN_DOLL_ITEM = ITEMS.register("maixr_skin_doll",
            () -> new MaixrDollItem(SKIN_DOLL.get(), new Item.Properties()));

    /**
     * MAGA Maixr：渲染 3 倍；<b>碰撞/选中 = 原版一整格</b>；可佩戴，佩戴时永久夜视。
     * 合成：3×3 摆 9 个普通 Maixr 玩偶。
     */
    public static final DeferredHolder<Block, Block> SKIN_DOLL_MAGA = BLOCKS.register("maixr_skin_doll_maga",
            () -> new MaixrGiantDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion(), 3.0F));
    public static final DeferredHolder<Item, Item> SKIN_DOLL_MAGA_ITEM = ITEMS.register("maixr_skin_doll_maga",
            () -> new MaixrDollItem(SKIN_DOLL_MAGA.get(), new Item.Properties()));

    /**
     * MAX Maixr：渲染 <b>9 倍</b>（玩家确认：边长翻 9 倍）；
     * <b>碰撞/选中 = 原版一整格</b>；可佩戴，佩戴时永久夜视。
     * 合成：3×3 摆 9 个 MAGA 玩偶。
     */
    public static final DeferredHolder<Block, Block> SKIN_DOLL_MAX = BLOCKS.register("maixr_skin_doll_max",
            () -> new MaixrGiantDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion(), 9.0F));
    public static final DeferredHolder<Item, Item> SKIN_DOLL_MAX_ITEM = ITEMS.register("maixr_skin_doll_max",
            () -> new MaixrDollItem(SKIN_DOLL_MAX.get(), new Item.Properties()));

    /**
     * 牛奶：可佩戴（戴上给饱和 III）、可食用（潜行右键，恢复 100 点饱食度与饱和度）。
     */
    public static final DeferredHolder<Block, Block> MILK_DOLL = BLOCKS.register("milk_doll",
            () -> new SkinDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion()));
    public static final DeferredHolder<Item, Item> MILK_DOLL_ITEM = ITEMS.register("milk_doll",
            () -> new MilkDollItem(MILK_DOLL.get(), new Item.Properties().food(
                    new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(100)
                            .saturationModifier(1.0F)
                            .build())));

    /** 真理玩偶：样式与 Maixr 玩偶一致；佩戴/手持时玩家死亡触发不死图腾保护。 */
    public static final DeferredHolder<Block, Block> TRUTH_DOLL = BLOCKS.register("truth_doll",
            () -> new TruthSkinDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion()));
    public static final DeferredHolder<Item, Item> TRUTH_DOLL_ITEM = ITEMS.register("truth_doll",
            () -> new MaixrDollItem(TRUTH_DOLL.get(), new Item.Properties()));

    /** 致回忆中的明日：流萤/萨姆双形态玩偶，手持右键/佩戴快捷键变身（10s 创造飞行 + 速度 II），接入 AE2。 */
    public static final DeferredHolder<Block, Block> MEMORY_TOMORROW_DOLL = BLOCKS.register("memory_tomorrow_doll",
            () -> new MemoryTomorrowDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion()));
    public static final DeferredHolder<Item, Item> MEMORY_TOMORROW_DOLL_ITEM = ITEMS.register("memory_tomorrow_doll",
            () -> new MemoryTomorrowDollItem(MEMORY_TOMORROW_DOLL.get(), new Item.Properties()));

    /** VisionaryChen：支持随机物品奖励，可放置、佩戴并接入 AE2。 */
    public static final DeferredHolder<Block, Block> VISIONARY_CHEN_DOLL = BLOCKS.register("visionary_chen_doll",
            () -> new VisionaryChenDollBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 8)
                    .noOcclusion()));
    public static final DeferredHolder<Item, Item> VISIONARY_CHEN_DOLL_ITEM = ITEMS.register("visionary_chen_doll",
            () -> new MaixrDollItem(VISIONARY_CHEN_DOLL.get(), new Item.Properties()));

    /** 变身语音："我将点燃星海"（单声道 ogg，随距离衰减）。 */
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> MEMORY_DOLL_TRANSFORM_SOUND =
            SOUND_EVENTS.register("memory_doll_transform",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(MODID, "memory_doll_transform")));

    /** 是否任一玩偶物品（Maixr 玩偶 / 真理玩偶 / 致回忆中的明日）。 */
    public static boolean isDollItem(Item item) {
        return item == SKIN_DOLL_ITEM.get()
                || item == SKIN_DOLL_MAGA_ITEM.get()
                || item == SKIN_DOLL_MAX_ITEM.get()
                || item == MILK_DOLL_ITEM.get()
                || item == TRUTH_DOLL_ITEM.get()
                || item == MEMORY_TOMORROW_DOLL_ITEM.get()
                || item == VISIONARY_CHEN_DOLL_ITEM.get();
    }

    /** 消耗版「创造猪咪」复制配方：1 只创造猪咪 + 1 件任意物品 → 复制为一整组。 */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> PIGMEE_DUPLICATION_SERIALIZER =
            RECIPE_SERIALIZERS.register("creative_pigmee_duplication",
                    () -> MaixrPigmeeDuplicationRecipe.SERIALIZER);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_MAIXR = TABS.register("maixr",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(SKIN_DOLL_ITEM.get()))
                    .title(Component.translatable("itemGroup.maixr"))
                    .displayItems((params, output) -> {
                        output.accept(SKIN_DOLL_ITEM.get());
                        output.accept(SKIN_DOLL_MAGA_ITEM.get());
                        output.accept(SKIN_DOLL_MAX_ITEM.get());
                        output.accept(MILK_DOLL_ITEM.get());
                        output.accept(TRUTH_DOLL_ITEM.get());
                        output.accept(MEMORY_TOMORROW_DOLL_ITEM.get());
                        output.accept(VISIONARY_CHEN_DOLL_ITEM.get());
                    })
                    .build());

    /**
     * 构造：NeoForge 1.21 会把 {@code IEventBus}（mod 总线）与 {@code ModContainer} 直接注入进来，
     * 不再需要 {@code FMLJavaModLoadingContext.get().getModEventBus()}。
     */
    public MaixrMod(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        // 配置：config/maixr-common.toml（玩偶音效开关 + 统一碎裂水平）
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, MaixrConfig.SPEC);
        // uniformBand 静态缓存刷新（值恒等缓存，见 MaixrConfig#refreshCache）：
        // 密度热路径不再逐点走 ConfigValue.get（JFR 实测 ~4-6% worker 时间）
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading e) -> MaixrConfig.refreshCache(e.getConfig()));
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading e) -> MaixrConfig.refreshCache(e.getConfig()));
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        FEATURES.register(modBus);
        SOUND_EVENTS.register(modBus);
        MaixrBlockEntities.register(modBus);
        // 致回忆中的明日：变身状态附件（跨重登持久，死亡清除）
        MemoryDollTransforms.register(modBus);
        // VisionaryChen：玩家持久抽取次数附件
        VisionaryChenRewards.register(modBus);
        // AE2：两个玩偶方块实体必须显式注册「网络节点宿主」能力，否则线缆连不上
        modBus.addListener(MaixrAe2Integration::registerCapabilities);
        // /maixr list-recipe / list-recipeless —— 从快捷栏+副手生成 KubeJS 配方脚本（点击复制）
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(MaixrCommands::register);
        MaixrChunkGenerators.register(modBus);
        // 自定义密度函数类型（破碎世界碎裂场：noise_settings JSON 引用 maixr:xxx）
        MaixrDensityFunctions.register(modBus);
        // 破碎世界出生点接管（两段挂点都在游戏总线：CreateSpawnPosition 只取消
        // vanilla 搜索，真正的三级搜索延后到 ServerStarted —— 见 BrokenSpawnSearch）
        NeoForge.EVENT_BUS.addListener(BrokenSpawnSearch::onCreateSpawnPosition);
        NeoForge.EVENT_BUS.addListener(BrokenSpawnSearch::onServerStarted);
        // 末地折跃门 → 黑洞：末影龙死亡后武装轮询，找到新折跃门即放置并广播，随后自动解除
        NeoForge.EVENT_BUS.register(EndGatewayBlackHole.class);
        // 放大版玩偶（MAGA/MAX）戴在头上：永久夜视，摘下即消失
        NeoForge.EVENT_BUS.register(GiantDollEffects.class);
        // 频道覆盖提示：改过频道数的物品，tooltip 追加亮紫色「占用频道数：N」
        NeoForge.EVENT_BUS.register(com.maixr.channel.ChannelTooltipEvents.class);
        // 网络包注册：1.21 要求走 RegisterPayloadHandlersEvent（不能用 SimpleChannel 手动注册）
        modBus.addListener(MaixrNetwork::register);
        LOGGER.info("Maixr Core (NeoForge 1.21.1) loaded.");
    }

}
