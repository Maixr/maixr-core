package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

import appeng.blockentity.grid.AENetworkedBlockEntity;

/**
 * 给 AE2 的网络方块设备基类挂上 thunderbolt 的频道需求接口。
 *
 * <p>这样<b>所有继承它的设备</b>（接口、总线、分子装配室、多方块控制器……）
 * 都会按 {@link ChannelOverrides}（按方块 id）声明自己要占几个频道，
 * 而不是只能一个个类单独写 mixin。</p>
 */
@Mixin(AENetworkedBlockEntity.class)
public abstract class AENetworkedBlockEntityChannelMixin implements ChannelRequestProvider {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
