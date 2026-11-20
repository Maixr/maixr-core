package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.maixr.channel.ChannelOverrides;

import appeng.me.GridNode;

/**
 * 让「占用频道数」上报也按覆盖值走。
 *
 * <p>{@code propagateChannelsUpwards(consumesChannel)} 原逻辑是每个消耗频道的设备
 * {@code usedChannels++}；这里在 RETURN 处按覆盖值补上 {@code n-1}，使网络里显示的
 * 占用、以及向父节点传播的计数都是 N。</p>
 */
@Mixin(GridNode.class)
public abstract class GridNodeChannelMixin {

    @Shadow
    int usedChannels;

    @Inject(method = "propagateChannelsUpwards", at = @At("RETURN"), cancellable = true)
    private void maixr$scaleUsedChannels(boolean consumesChannel, CallbackInfoReturnable<Integer> cir) {
        if (!consumesChannel) {
            return;
        }
        GridNode self = (GridNode) (Object) this;
        int n = ChannelOverrides.channelsForOwner(self.getOwner());
        if (n > 1) {
            usedChannels += n - 1;
            cir.setReturnValue(usedChannels);
        }
    }

    /**
     * 多方块结构的频道是在 {@code PathingCalculation.propagateAssignments} 末尾通过
     * {@code multiblockNode.incrementChannelCount(1)} 加的（不经过 tryUseChannel），
     * thunderbolt 的 provider 也管不到 —— 这里按覆盖值放大。
     */
    @Inject(method = "incrementChannelCount", at = @At("HEAD"), cancellable = true)
    private void maixr$scaleMultiblockChannels(int channels, CallbackInfo ci) {
        GridNode self = (GridNode) (Object) this;
        int n = ChannelOverrides.channelsForOwner(self.getOwner());
        if (n > 1) {
            usedChannels += n * channels;
            ci.cancel();
        }
    }
}
