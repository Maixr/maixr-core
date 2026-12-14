package com.maixr;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 佩戴普通 Maixr 玩偶时持续获得夜视，并支持切换有效佩戴物的旋转。 */
@EventBusSubscriber(modid = MaixrMod.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class MaixrDollEffects {
    /** 夜视刷新时长（刻）。 */
    private static final int NIGHT_VISION_DURATION = 420;
    /** 剩余低于该时长时重新施加。 */
    private static final int REFRESH_AT = 220;

    private MaixrDollEffects() {}

    private static boolean isMaixrDollWorn(Player player) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(MaixrMod.SKIN_DOLL_ITEM.get())) return true;
        return MaixrCurios.getDollStack(player).is(MaixrMod.SKIN_DOLL_ITEM.get());
    }

    /** 佩戴着玩偶时空手右键 → 切换有效佩戴物的旋转。 */
    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        if (!player.getMainHandItem().isEmpty()) return;

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.isEmpty() && MaixrMod.isDollItem(head.getItem())) {
            boolean now = MaixrDollItem.toggleSpin(head);
            player.setItemSlot(EquipmentSlot.HEAD, head);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    now ? "\u00a7a玩偶开始旋转" : "\u00a77玩偶停止旋转"), true);
            return;
        }

        ItemStack curios = MaixrCurios.getDollStack(player);
        if (!curios.isEmpty() && MaixrMod.isDollItem(curios.getItem())) {
            boolean now = MaixrDollItem.toggleSpin(curios);
            MaixrCurios.setDollStack(player, curios);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    now ? "\u00a7a玩偶开始旋转" : "\u00a77玩偶停止旋转"), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !isMaixrDollWorn(player)) return;

        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        if (current == null || current.getDuration() < REFRESH_AT) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                    NIGHT_VISION_DURATION, 0, false, false, false));
        }
    }
}
