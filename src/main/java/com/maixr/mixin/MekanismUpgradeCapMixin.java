package com.maixr.mixin;

import com.maixr.MekanismUpgradeCaps;

import mekanism.api.Upgrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 抬高指定升级卡的"可安装数量"上限（决定 TileComponentUpgrade.addUpgrades 的钳制值）。
 *
 * <p>只改 getMax()，倍率分母由 {@link MekanismFractionAnchorMixin} 单独钉回 8。</p>
 */
@Mixin(value = Upgrade.class, remap = false)
public abstract class MekanismUpgradeCapMixin {

    @Inject(method = "getMax", at = @At("HEAD"), cancellable = true, remap = false)
    private void maixr$raiseUpgradeCap(CallbackInfoReturnable<Integer> cir) {
        int cap = MekanismUpgradeCaps.capFor(((Upgrade) (Object) this).getSerializedName());
        if (cap > 0) {
            cir.setReturnValue(cap);
        }
    }
}
