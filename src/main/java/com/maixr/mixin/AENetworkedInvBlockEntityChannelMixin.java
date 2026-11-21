package com.maixr.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.moakiee.thunderbolt.api.channel.HighCapacityChannelOwner;

import appeng.blockentity.grid.AENetworkedInvBlockEntity;

/**
 * ME 驱动器 / IO 端口这一支（{@code AENetworkedInvBlockEntity}）的单节点容量标记。
 *
 * <p>它不继承 {@code AENetworkedBlockEntity}，所以要单独标；只标「库存网络设备」，
 * 不含控制器与线缆，避免整片网络变成高容量模式。</p>
 */
@Mixin(AENetworkedInvBlockEntity.class)
public abstract class AENetworkedInvBlockEntityChannelMixin implements HighCapacityChannelOwner {
}
