package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;
import com.moakiee.thunderbolt.api.channel.HighCapacityChannelOwner;

import appeng.me.helpers.IGridConnectedBlockEntity;

/**
 * 直接给「网络方块设备」的统一接口 {@link IGridConnectedBlockEntity} 补上
 * thunderbolt 的 {@link ChannelRequestProvider} 默认实现。
 *
 * <p>这样无论具体设备继承的是 {@code AENetworkedBlockEntity}、
 * {@code AENetworkedInvBlockEntity}（ME 驱动器 / IO 端口…）还是别的分支，
 * 都会按方块 id 读取 {@link ChannelOverrides} 的覆盖值——
 * 不需要再逐个基类写 mixin。</p>
 *
 * <p>同时实现 {@link HighCapacityChannelOwner}：thunderbolt 的
 * {@code HighCapacityChannelSupport.is128ChannelOwner} 只认这个标记，
 * 有了它单节点上限才从 8 抬到 128；容量 ≠ 占用，占用仍由
 * {@link ChannelRequestProvider} 决定。</p>
 */
@Mixin(IGridConnectedBlockEntity.class)
public interface GridConnectedChannelMixin extends ChannelRequestProvider, HighCapacityChannelOwner {

    @Override
    default int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner(this));
    }
}
