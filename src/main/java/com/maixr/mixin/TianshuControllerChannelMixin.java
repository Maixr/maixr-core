package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.maixr.channel.ChannelOverrides;
import com.moakiee.thunderbolt.api.channel.ChannelRequestProvider;

/**
 * ae2lt 天枢超算控制器（{@code com.moakiee.ae2lt.blockentity.TianshuSupercomputerControllerBlockEntity}）—— 按方块 id 从 {@link ChannelOverrides} 读取占用频道数。
 *
 * <p>用字符串 targets，避免给 MaixrCore 引入对其它模组的编译期依赖；
 * 对应模组未安装时该 mixin 只会 apply 失败并记录，不影响启动（config required=false）。</p>
 */
@Mixin(targets = "com.moakiee.ae2lt.blockentity.TianshuSupercomputerControllerBlockEntity")
public abstract class TianshuControllerChannelMixin implements ChannelRequestProvider {

    @Override
    public int thunderbolt$getRequestedChannels() {
        return Math.max(1, ChannelOverrides.channelsForOwner((Object) this));
    }
}
