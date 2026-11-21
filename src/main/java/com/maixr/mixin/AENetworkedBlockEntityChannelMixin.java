package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;
import com.moakiee.thunderbolt.api.channel.HighCapacityChannelOwner;

import appeng.blockentity.grid.AENetworkedBlockEntity;

/**
 * 给 AE2 的网络方块设备基类挂上 thunderbolt 的频道需求接口。
 *
 * <p>这样<b>所有继承它的设备</b>（接口、总线、分子装配室、多方块控制器……）
 * 都会按 {@link ChannelOverrides}（按方块 id）声明自己要占几个频道，
 * 而不是只能一个个类单独写 mixin。</p>
 *
 * <p>同时实现 {@link HighCapacityChannelOwner}：thunderbolt 只认这个标记来决定
 * 「单节点容量 128」，否则 {@code getMaxChannels()} 恒为 8，设 12 也只能占 8。</p>
 *
 * <p><b>注意</b>：只标这条分支（接口 / 样板供应器 / 分子装配室…），
 * <b>不标</b>控制器所在的 {@code AENetworkedPoweredBlockEntity} 与线缆部件，
 * 否则整片网络会进入高容量模式，末影发信器等会显示 int 上限的总可用频道。</p>
 */
@Mixin(AENetworkedBlockEntity.class)
public abstract class AENetworkedBlockEntityChannelMixin implements ChannelRequestProvider, HighCapacityChannelOwner {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
