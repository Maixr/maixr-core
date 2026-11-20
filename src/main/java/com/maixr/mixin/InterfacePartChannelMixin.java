package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

import appeng.parts.misc.InterfacePart;

/** 部件形态的 ME 接口：同上（见 {@link InterfaceBlockEntityChannelMixin}）。 */
@Mixin(InterfacePart.class)
public abstract class InterfacePartChannelMixin implements ChannelRequestProvider {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
