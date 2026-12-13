package com.maixr;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Maixr Core 配置（{@code config/maixr-common.toml}，COMMON —— 单人与服务器共用）。
 *
 * <ul>
 *   <li>{@code dollSoundEnabled}：玩偶的<b>变身语音</b>（"我将点燃星海"）是否启用 ——
 *       <b>默认 false（禁用）</b>；其它玩偶音效（佩戴音/结束音/图腾音等）不受此配置影响；</li>
 *   <li>{@code uniformBand}：破碎世界全图统一碎裂水平的带进度（原为
 *       {@code FractureDensityFunction.UNIFORM_BAND} 静态常量，现由配置控制 ——
 *       改动只影响未生成区块，已生成区块不变）。</li>
 * </ul>
 */
public final class MaixrConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DOLL_SOUND_ENABLED =
            BUILDER.comment("玩偶的变身语音（我将点燃星海）是否启用；其它玩偶音效不受影响")
                    .define("dollSoundEnabled", false);

    /** 区块加载时清理悬空晶洞/岩浆（较重的方块扫描）。 */
    public static final ModConfigSpec.BooleanValue GEODE_CLEANUP_ENABLED =
            BUILDER.comment("区块加载时清理悬空晶洞与悬空岩浆：关闭可加快世界加载")
                    .define("geodeCleanupEnabled", false);

    public static final ModConfigSpec.DoubleValue UNIFORM_BAND =
            BUILDER.comment("破碎世界全图统一碎裂水平的带进度（越大越碎；改动只影响未生成区块）")
                    .defineInRange("uniformBand", FractureDensityFunction.UNIFORM_BAND, 0.0D, 3.0D);

    /** 首次创建配置时使用的抽取池切换阈值：开发环境便于测试，正式环境快速进入原版池。 */
    private static final int VISIONARY_CHEN_MODDED_DRAWS_DEFAULT =
            FMLLoader.isProduction() ? 1 : 1000;

    public static final ModConfigSpec.IntValue VISIONARY_CHEN_MODDED_DRAWS =
            BUILDER.comment("VisionaryChen 前多少次从模组物品池抽取；达到阈值后使用原版池")
                    .defineInRange("visionaryChenModdedDraws", VISIONARY_CHEN_MODDED_DRAWS_DEFAULT,
                            0, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** 首次创建配置时的 VisionaryChen 阈值；显式配置值由 COMMON 配置覆盖。 */
    public static int visionaryChenModdedDraws() {
        return SPEC.isLoaded() ? VISIONARY_CHEN_MODDED_DRAWS.get() : VISIONARY_CHEN_MODDED_DRAWS_DEFAULT;
    }

    /** 玩偶使用音效是否启用（配置未加载时回退默认 false）。 */
    public static boolean dollSoundEnabled() {
        return SPEC.isLoaded() && DOLL_SOUND_ENABLED.get();
    }

    /** 区块加载时是否清理悬空晶洞/岩浆（默认 false，重扫描会拖慢世界加载）。 */
    public static boolean geodeCleanupEnabled() {
        return SPEC.isLoaded() && GEODE_CLEANUP_ENABLED.get();
    }

    /**
     * {@code uniformBand} 的静态原语缓存 —— 密度求值热路径（bandProgress 被逐列/
     * 逐点调用）直接走 {@link ModConfigSpec.ConfigValue#get()} 实测占 worker 时间
     * ~4-6%（JFR 2026-10-25，见 {@code _docs/生成性能测量.md}），改为配置事件刷新。
     * 值恒等：缓存值即配置值（COMMON 配置不热更，Loading/Reloading 事件兜底刷新）。
     */
    private static volatile double cachedUniformBand = FractureDensityFunction.UNIFORM_BAND;

    /** 配置加载/重载事件回调（MaixrMod 在 mod 总线注册）。非本模组配置直接忽略。 */
    public static void refreshCache(net.neoforged.fml.config.ModConfig config) {
        if (config != null && config.getSpec() == SPEC) {
            cachedUniformBand = UNIFORM_BAND.get();
            MaixrMod.LOGGER.info("[Maixr] uniformBand 缓存已刷新 = {}", cachedUniformBand);
        }
    }

    /** 统一碎裂带进度（配置未加载时回退默认值；加载后走静态缓存，值恒等）。 */
    public static double uniformBand() {
        return SPEC.isLoaded() ? cachedUniformBand : FractureDensityFunction.UNIFORM_BAND;
    }

    private MaixrConfig() {}
}
