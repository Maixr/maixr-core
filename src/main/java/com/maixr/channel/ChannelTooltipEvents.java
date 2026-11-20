package com.maixr.channel;

import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import appeng.api.parts.IPartItem;

/**
 * 在物品 tooltip 上追加一条亮紫色提示：该物品对应的方块/部件当前占几个频道。
 *
 * <p>显示范围：</p>
 * <ul>
 *   <li><b>AE2 系</b>的方块/部件——包括没改过的，显示默认值 <b>1</b>；</li>
 *   <li>任何在 {@link ChannelOverrides} 里有 &gt;1 记录的非 AE2 物品（例如给别的模组设备也设了频道）。</li>
 * </ul>
 *
 * <p>普通物品（泥土、剑、面包……）不会显示，避免全物品栏都被这行刷屏。</p>
 */
public final class ChannelTooltipEvents {

    /** 亮紫。 */
    private static final int LIGHT_PURPLE = 0xFF55FF;

    /** 视作「AE2 系」的命名空间：本体 + 常见附属。 */
    private static final Set<String> AE2_NAMESPACES = Set.of(
            "ae2", "appliedenergistics2", "ae2wtlib", "megacells", "appflux",
            "appliedgenerators", "appliedexperienced", "appliedagristics",
            "neoecoae", "entropy_tech", "ae2_gvt", "ae2addonlib");

    private ChannelTooltipEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        int override = ChannelOverrides.overrideFor(stack);
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        boolean ae2Related = override > 1
                || stack.getItem() instanceof IPartItem<?>
                || AE2_NAMESPACES.contains(id.getNamespace());
        if (!ae2Related) {
            return;
        }
        int channels = override > 1 ? override : 1;
        event.getToolTip().add(Component.literal("占用频道数：" + channels)
                .withStyle(style -> style.withColor(LIGHT_PURPLE)));
    }
}
