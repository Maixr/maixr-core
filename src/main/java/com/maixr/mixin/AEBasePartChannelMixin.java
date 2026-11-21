package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;
import com.moakiee.thunderbolt.api.channel.HighCapacityChannelOwner;

import appeng.parts.AEBasePart;

/** 所有 AE2 部件（线缆接口、总线、终端……）：按部件物品 id 读覆盖表。 */
@Mixin(AEBasePart.class)
public abstract class AEBasePartChannelMixin implements ChannelRequestProvider, HighCapacityChannelOwner {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
