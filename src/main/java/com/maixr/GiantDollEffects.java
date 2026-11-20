package com.maixr;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 放大版玩偶的佩戴效果：戴在头上时<b>永久夜视</b>，摘下立即消失。
 *
 * <p>实现方式：每 tick 往头盔槽检查一次；戴着就刷新一次
 * {@link MobEffects#NIGHT_VISION}（20 秒时长、无粒子、非环境效果），
 * 摘下时由本类负责 <b>主动移除</b>该效果 —— 所以「摘下则效果消失」是即时的，
 * 不依赖效果自然过期。</p>
 *
 * <p>只处理我们自己加上的效果：用 {@link #APPLIED} 记下哪些玩家是我们给的夜视，
 * 避免误删玩家自己喝药水/吃金苹果得到的夜视。</p>
 */
public final class GiantDollEffects {

    /** 已由本模组施加夜视的玩家（弱引用，玩家对象释放后自动回收）。 */
    private static final Map<UUID, Boolean> APPLIED = new WeakHashMap<>();

    /** 已由本模组施加「饱和」的玩家（牛奶玩偶）。 */
    private static final Map<UUID, Boolean> APPLIED_SATURATION = new WeakHashMap<>();

    private GiantDollEffects() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean worn = head.is(MaixrMod.SKIN_DOLL_MAGA_ITEM.get())
                || head.is(MaixrMod.SKIN_DOLL_MAX_ITEM.get());

        if (worn) {
            // duration 400 tick（20s），每 tick 刷新 = 实际永久；无粒子、非环境光
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, true));
            APPLIED.put(player.getUUID(), Boolean.TRUE);
        } else if (APPLIED.remove(player.getUUID()) != null) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }

        // 牛奶玩偶：戴上给饱和 III，摘下立即移除（只删我们自己给的那一份）
        if (head.is(MaixrMod.MILK_DOLL_ITEM.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 400, 2, false, false, true));
            APPLIED_SATURATION.put(player.getUUID(), Boolean.TRUE);
        } else if (APPLIED_SATURATION.remove(player.getUUID()) != null) {
            player.removeEffect(MobEffects.SATURATION);
        }
    }
}
