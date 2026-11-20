package com.maixr;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * 牛奶玩偶：平时右键是<b>佩戴/放置</b>（继承 {@link MaixrDollItem}），
 * <b>潜行右键</b>才是吃。
 *
 * <p>食物属性由 {@code Item.Properties#food(...)} 提供，所以
 * {@code finishUsingItem} 直接走原版 {@code Item.finishUsingItem} →
 * {@code LivingEntity.eat(...)}，不需要自己扣物品/加饱食度。</p>
 *
 * <p>戴上后每 tick 给<b>饱和 III</b>（见 {@link GiantDollEffects}），摘下即消失。</p>
 */
public class MilkDollItem extends MaixrDollItem {

    public MilkDollItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean edible = stack.getFoodProperties(player) != null;
        if (edible && player.isShiftKeyDown()) {
            if (player.canEat(false)) {
                player.startUsingItem(hand);
                return InteractionResultHolder.consume(stack);
            }
            return InteractionResultHolder.fail(stack);
        }
        // 非潜行：沿用玩偶的佩戴/放置逻辑
        return super.use(level, player, hand);
    }
}
