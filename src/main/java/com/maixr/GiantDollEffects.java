package com.maixr;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 放大版和牛奶玩偶的佩戴效果：有效位置为原版头盔槽或 Curios doll 槽。 */
public final class GiantDollEffects {

    /** 已由本模组施加夜视的玩家（弱引用，玩家对象释放后自动回收）。 */
    private static final Map<UUID, Boolean> APPLIED = new WeakHashMap<>();

    /** 已由本模组施加「饱和」的玩家（牛奶玩偶）。 */
    private static final Map<UUID, Boolean> APPLIED_SATURATION = new WeakHashMap<>();

    private GiantDollEffects() {
    }

    private static boolean isWearing(ServerPlayer player, net.minecraft.world.item.Item item) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(item)) return true;
        return MaixrCurios.getDollStack(player).is(item);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean giantWorn = isWearing(player, MaixrMod.SKIN_DOLL_MAGA_ITEM.get())
                || isWearing(player, MaixrMod.SKIN_DOLL_MAX_ITEM.get());
        if (giantWorn) {
            // duration 400 tick（20s），每 tick 刷新 = 实际永久；无粒子、非环境光
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, true));
            APPLIED.put(player.getUUID(), Boolean.TRUE);
        } else if (APPLIED.remove(player.getUUID()) != null) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }

        // 牛奶玩偶：戴上给饱和 III，摘下立即移除（只删我们自己给的那一份）
        if (isWearing(player, MaixrMod.MILK_DOLL_ITEM.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 400, 2, false, false, true));
            APPLIED_SATURATION.put(player.getUUID(), Boolean.TRUE);
        } else if (APPLIED_SATURATION.remove(player.getUUID()) != null) {
            player.removeEffect(MobEffects.SATURATION);
        }
    }
}
