package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.maixr.channel.ChannelOverrides;

import appeng.me.GridNode;

/**
 * 抬高「单个节点能通过的频道上限」。
 *
 * <p>AE2 原来是 {@code 8 * channelMode.factor()}（致密 32），所以给一个设备设 12 也只能占 8。
 * thunderbolt 自己也 mixin 了这个方法（高容量节点 128），所以这里用 <b>更高 priority</b>
 * 保证我们的 RETURN 注入在它之后执行，把它算出来的值再往上抬到覆盖值。</p>
 *
 * <p>注意：这只放宽「节点自身」的上限；如果设备走普通线缆，线缆仍是 8 ——
 * 无线连接/致密线缆才吃得到 8 以上。</p>
 */
@Mixin(value = GridNode.class, priority = 2000)
public abstract class GridNodeMaxChannelsMixin {

    @Inject(method = "getMaxChannels", at = @At("RETURN"), cancellable = true)
    private void maixr$raiseMaxChannels(CallbackInfoReturnable<Integer> cir) {
        GridNode self = (GridNode) (Object) this;
        int need = ChannelOverrides.channelsForOwner(self.getOwner());
        if (need > cir.getReturnValue()) {
            cir.setReturnValue(need);
        }
    }
}
