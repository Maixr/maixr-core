package com.maixr.mixin;

import com.maixr.MekanismUpgradeCaps;

import mekanism.api.Upgrade;
import mekanism.common.util.MekanismUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 把 MekanismUtils.fractionUpgrades 里 {@code upgrade.getMax()} 的分母换回固定锚点 8。
 *
 * <p>否则 16 张 / 16 = 1，只能得到 10 倍，抬上去的上限就白改了。</p>
 */
@Mixin(value = MekanismUtils.class, remap = false)
public abstract class MekanismFractionAnchorMixin {

    @Redirect(
            method = "fractionUpgrades",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Upgrade;getMax()I"),
            remap = false
    )
    private static int maixr$anchorDenominator(Upgrade upgrade) {
        int anchor = MekanismUpgradeCaps.anchorFor(upgrade.getSerializedName());
        return anchor > 0 ? anchor : upgrade.getMax();
    }
}
