package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;

/**
 * 与 {@link AENetworkedBlockEntityChannelMixin} 相同，但覆盖「带能源的网络设备」这条继承链
 * （它是 {@code AEBasePoweredBlockEntity} 的子类，不是 {@code AENetworkedBlockEntity} 的子类）。
 */
@Mixin(AENetworkedPoweredBlockEntity.class)
public abstract class AENetworkedPoweredBlockEntityChannelMixin implements ChannelRequestProvider {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
