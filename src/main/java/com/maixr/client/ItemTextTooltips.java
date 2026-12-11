package com.maixr.client;

import java.util.List;

import com.maixr.MaixrMod;
import com.maixr.texts.ItemTexts;
import com.maixr.texts.LegacyText;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** 在 tooltip 名称下方插入自定义介绍（5A / 18A：名称之后、物品自身说明之前）。 */
@EventBusSubscriber(modid = MaixrMod.MODID, value = Dist.CLIENT)
public final class ItemTextTooltips {

    private ItemTextTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        if (!ClientLang.isChinese()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        List<String> intro = ItemTexts.introFor(id);
        if (intro.isEmpty()) {
            return;
        }
        int at = Math.min(1, event.getToolTip().size());
        for (String line : intro) {
            event.getToolTip().add(at++, LegacyText.parse(line));
        }
    }
}
