package com.maixr;

import java.util.HashMap;
import java.util.Map;

/**
 * Mekanism 升级卡上限表（由 mekanism_empowered / mekanism_extras 新增的升级项）。
 *
 * <p>Mekanism 的数量上限来自 {@code mekanism.api.Upgrade#getMax()}（枚举 maxStack），
 * 而效果倍率公式是 {@code maxUpgradeMultiplier ^ (已装张数 / getMax())}：
 * getMax() 同时当"卡数上限"和"倍率分母"。本表把两者拆开：</p>
 * <ul>
 *   <li>{@link #CAPS}：新的卡数上限（16 / 32）</li>
 *   <li>{@link #ANCHOR}：倍率分母固定 8（保持不变）</li>
 * </ul>
 * 于是 16 张 = 10^(16/8) = 100 倍，32 张 = 10^(32/8) = 10000 倍。
 */
public final class MekanismUpgradeCaps {

    /** 倍率分母锚点（原版 8 张满配时的分母，保持不变）。 */
    public static final int ANCHOR = 8;

    private static final Map<String, Integer> CAPS = new HashMap<>();

    static {
        // 16 张 → 100 倍
        CAPS.put("empowered_speed", 16);
        CAPS.put("empowered_energy", 16);
        CAPS.put("stack", 16);            // mekanism_extras:upgrade_stack
        // 32 张 → 10000 倍
        CAPS.put("fast_item_eject", 32);
        CAPS.put("fast_item_insert", 32);
        CAPS.put("io_capacity", 32);
    }

    private MekanismUpgradeCaps() {
    }

    /** @return 该升级的新卡数上限；未列出的返回 -1（表示不干预）。 */
    public static int capFor(String serializedName) {
        return CAPS.getOrDefault(serializedName, -1);
    }

    /** @return 该升级的倍率分母；未列出的返回 -1（表示用原版 getMax()）。 */
    public static int anchorFor(String serializedName) {
        return CAPS.containsKey(serializedName) ? ANCHOR : -1;
    }
}
