package com.maixr;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Maixr Core 配置（{@code config/maixr-common.toml}，COMMON —— 单人与服务器共用）。
 *
 * <p>★ 3.0.0 起破碎世界地形已拆到 AENX-BrokenWorld，原来这里的三项地形配置
 * （{@code uniformBand} / {@code bridgesEnabled} / {@code geodeCleanupEnabled}）
 * 已迁移到 {@code config/aenx_brokenworld-common.toml}，键名不变。本文件只剩玩偶相关项。</p>
 *
 * <ul>
 *   <li>{@code dollSoundEnabled}：玩偶的<b>变身语音</b>（"我将点燃星海"）是否启用 ——
 *       <b>默认 false（禁用）</b>；其它玩偶音效（佩戴音/结束音/图腾音等）不受此配置影响</li>
 * </ul>
 */
public final class MaixrConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DOLL_SOUND_ENABLED =
            BUILDER.comment("玩偶的变身语音（我将点燃星海）是否启用；其它玩偶音效不受影响")
                    .define("dollSoundEnabled", false);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** 玩偶使用音效是否启用（配置未加载时回退默认 false）。 */
    public static boolean dollSoundEnabled() {
        return SPEC.isLoaded() && DOLL_SOUND_ENABLED.get();
    }

    /**
     * 配置加载/重载事件回调（MaixrMod 在 mod 总线注册）。
     *
     * <p>保留这个钩子是为了将来加需要缓存的热路径配置项时不用再动入口类；
     * 当前配置只有一项且只在交互时读取，无需缓存。</p>
     */
    public static void refreshCache(net.neoforged.fml.config.ModConfig config) {
        if (config != null && config.getSpec() == SPEC) {
            MaixrMod.LOGGER.info("[Maixr] 配置已加载：dollSoundEnabled={}", dollSoundEnabled());
        }
    }

    private MaixrConfig() {}
}
