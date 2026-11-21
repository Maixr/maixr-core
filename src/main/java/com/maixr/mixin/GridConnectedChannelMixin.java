package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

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
 * <p><b>不要</b>在这里加 {@code HighCapacityChannelOwner}：那会让整片网络进入
 * 高容量模式，末影发信器等设备的「总可用频道」会变成 int 上限（实测 2147483646）。
 * 需要单设备 &gt;8 请用 AE2 自带的 {@code /ae2 x2} 提高全局单节点容量。</p>
 */
@Mixin(IGridConnectedBlockEntity.class)
public interface GridConnectedChannelMixin extends ChannelRequestProvider {

    @Override
    default int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner(this));
    }
}
