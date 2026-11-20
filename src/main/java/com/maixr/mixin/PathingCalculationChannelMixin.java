package com.maixr.mixin;

import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.maixr.channel.ChannelOverrides;

import appeng.api.networking.GridFlags;
import appeng.me.GridNode;
import appeng.me.pathfinding.PathingCalculation;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

/**
 * 让「频道覆盖表」里的设备在 AE2 原生寻路里真正吃掉 N 个频道：
 * 原方法每个设备只 +1（{@code channelBottlenecks.addTo(node, 1)}），
 * 这里在 {@code tryUseChannel} 的 HEAD 拦截——当该节点 owner 有覆盖值时，
 * 整套检查/累加按 N 重做一遍；覆盖值 ≤1 时完全不干预，走原逻辑。
 */
@Mixin(PathingCalculation.class)
public abstract class PathingCalculationChannelMixin {

    @Shadow
    @Final
    private Reference2IntOpenHashMap<GridNode> channelBottlenecks;

    @Shadow
    @Final
    private Set<GridNode> channelNodes;

    /** 控制器界面显示的「已用频道」来自这里（原逻辑每个设备 +1），必须同步按 N 计。 */
    @Shadow
    private int channelsInUse;

    @Inject(method = "tryUseChannel", at = @At("HEAD"), cancellable = true)
    private void maixr$tryUseChannel(GridNode start, CallbackInfoReturnable<Boolean> cir) {
        int n = ChannelOverrides.channelsForOwner(start.getOwner());
        if (n <= 1) {
            return; // 无覆盖：原逻辑
        }
        if (start.hasFlag(GridFlags.COMPRESSED_CHANNEL) && !start.getSubtreeAllowsCompressedChannels()) {
            cir.setReturnValue(false);
            return;
        }
        for (GridNode node = start; node != null; node = node.getHighestSimilarAncestor()) {
            if (channelBottlenecks.getInt(node) >= node.getMaxChannels()) {
                cir.setReturnValue(false);
                return;
            }
        }
        for (GridNode node = start; node != null; node = node.getHighestSimilarAncestor()) {
            channelBottlenecks.addTo(node, n);
        }
        channelNodes.add(start);
        // propagateAssignments 后面还会为这个节点 +1，这里先补 N-1，最终 channelsInUse += N
        this.channelsInUse += n - 1;
        cir.setReturnValue(true);
    }
}
