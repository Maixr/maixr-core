package com.maixr.mixin;

import com.maixr.MekanismUpgradeCaps;

import mekanism.api.Upgrade;
import mekanism.common.util.UpgradeUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 悬浮提示里的"当前倍率"也用锚点 8 计算，否则会显示成 10^(张数/16)。
 */
@Mixin(value = UpgradeUtils.class, remap = false)
public abstract class MekanismTooltipAnchorMixin {

    @Redirect(
            method = "getMultScaledInfo",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Upgrade;getMax()I", ordinal = 0),
            remap = false
    )
    private static int maixr$tooltipGuard(Upgrade upgrade) {
        return maixr$anchor(upgrade);
    }

    @Redirect(
            method = "getMultScaledInfo",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Upgrade;getMax()I", ordinal = 1),
            remap = false
    )
    private static int maixr$tooltipDenominator(Upgrade upgrade) {
        return maixr$anchor(upgrade);
    }

    @Redirect(
            method = "getExpScaledInfo",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Upgrade;getMax()I"),
            remap = false
    )
    private static int maixr$tooltipExpGuard(Upgrade upgrade) {
        return maixr$anchor(upgrade);
    }

    private static int maixr$anchor(Upgrade upgrade) {
        int anchor = MekanismUpgradeCaps.anchorFor(upgrade.getSerializedName());
        return anchor > 0 ? anchor : upgrade.getMax();
    }
}
