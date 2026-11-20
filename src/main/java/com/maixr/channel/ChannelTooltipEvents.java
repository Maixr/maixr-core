package com.maixr.channel;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 在<b>任何物品</b>的 tooltip 上追加一条亮紫色提示：该物品对应的方块/部件当前占几个频道。
 *
 * <p>只在覆盖表里存在 &gt;1 的记录时显示；没改过的物品完全不受影响。</p>
 */
public final class ChannelTooltipEvents {

    /** 亮紫（与聊天栏 §d 同色系但更亮）。 */
    private static final int LIGHT_PURPLE = 0xFF55FF;

    private ChannelTooltipEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        int channels = ChannelOverrides.overrideFor(stack);
        if (channels <= 1) {
            return;
        }
        event.getToolTip().add(Component.literal("占用频道数：" + channels)
                .withStyle(style -> style.withColor(LIGHT_PURPLE)));
    }
}
