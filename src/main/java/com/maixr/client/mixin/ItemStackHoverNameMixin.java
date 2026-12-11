package com.maixr.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.maixr.client.ClientLang;
import com.maixr.texts.ItemTexts;
import com.maixr.texts.LegacyText;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 全局物品改名（客户端显示层）。
 *
 * <p>规则（玩家裁定）：</p>
 * <ul>
 *   <li>按物品 id 全局生效——所有该 id 的堆叠都显示自定义名；</li>
 *   <li>物品自带 {@code CUSTOM_NAME}（铁砧/命名牌改过）时<b>不覆盖</b>（3B）；</li>
 *   <li>只在中文客户端显示（17）；</li>
 *   <li>不改 NBT、不改存档数据，纯显示。</li>
 * </ul>
 */
@Mixin(ItemStack.class)
public abstract class ItemStackHoverNameMixin {

    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void maixr$itemTextName(CallbackInfoReturnable<Component> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.isEmpty()) {
            return;
        }
        if (self.has(DataComponents.CUSTOM_NAME)) {
            return;
        }
        if (!ClientLang.isChinese()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(self.getItem()).toString();
        String name = ItemTexts.nameFor(id);
        if (name != null && !name.isBlank()) {
            cir.setReturnValue(LegacyText.parse(name));
        }
    }
}
