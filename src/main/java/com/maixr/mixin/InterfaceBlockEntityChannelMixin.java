package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

import appeng.blockentity.misc.InterfaceBlockEntity;

/**
 * 给 AE2 方块形态的 ME 接口挂上 thunderbolt 的 {@link ChannelRequestProvider}：
 * 它向 thunderbolt 的 max-flow 频道计算声明「本设备要占几个频道」，
 * 数值来自 {@link ChannelOverrides}（默认 1）。
 *
 * <p>需要 {@code config/thunderbolt-common.toml} 里 {@code [channel] mode = "DEVICE"}
 * （或有节点实现该接口时 DEVICE 会自动启用），否则 thunderbolt 不跑 max-flow。</p>
 */
@Mixin(InterfaceBlockEntity.class)
public abstract class InterfaceBlockEntityChannelMixin implements ChannelRequestProvider {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
