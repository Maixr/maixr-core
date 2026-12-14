package com.maixr;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** Curios 集成（仅在 curios 存在时调用，避免类加载失败）。 */
public final class MaixrCurios {
    private static final String DOLL_SLOT = "doll";

    private MaixrCurios() {}

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded("curios");
    }

    /** 尝试戴到 Curios 专属玩偶槽（槽 0）。成功返回 true。 */
    public static boolean equipDoll(Player player, ItemStack stack) {
        if (!isLoaded() || stack.isEmpty()) return false;
        try {
            var handler = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).orElse(null);
            if (handler == null) return false;
            var doll = handler.getStacksHandler(DOLL_SLOT).orElse(null);
            if (doll == null || doll.getStacks().getSlots() <= 0
                    || !doll.getStacks().getStackInSlot(0).isEmpty()) return false;

            ItemStack toEquip = stack.copy();
            toEquip.setCount(1);
            handler.setEquippedCurio(DOLL_SLOT, 0, toEquip);
            ItemStack equipped = doll.getStacks().getStackInSlot(0);
            if (ItemStack.isSameItemSameComponents(equipped, toEquip)) {
                stack.shrink(1);
                return true;
            }
        } catch (Throwable ignored) {
            // Curios 异常时回退到原版头盔槽
        }
        return false;
    }

    /** 读取玩家 Curios 专属玩偶槽(0)的物品。 */
    public static ItemStack getDollStack(LivingEntity entity) {
        if (!isLoaded()) return ItemStack.EMPTY;
        try {
            var handler = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity).orElse(null);
            if (handler == null) return ItemStack.EMPTY;
            var doll = handler.getStacksHandler(DOLL_SLOT).orElse(null);
            if (doll == null || doll.getStacks().getSlots() <= 0) return ItemStack.EMPTY;
            return doll.getStacks().getStackInSlot(0);
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    /** 写回玩家 Curios 专属玩偶槽(0)，失败时由调用方保留物品本体状态。 */
    public static boolean setDollStack(Player player, ItemStack stack) {
        if (!isLoaded()) return false;
        try {
            var handler = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).orElse(null);
            if (handler == null) return false;
            var doll = handler.getStacksHandler(DOLL_SLOT).orElse(null);
            if (doll == null || doll.getStacks().getSlots() <= 0) return false;
            handler.setEquippedCurio(DOLL_SLOT, 0, stack);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

}
