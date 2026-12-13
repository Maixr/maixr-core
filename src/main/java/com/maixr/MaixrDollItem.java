package com.maixr;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

/** Maixr 皮肤玩偶：可放置为方块，也可佩戴——优先 Curios 专属 doll 槽，其次原版头盔槽。 */
public class MaixrDollItem extends BlockItem {
    public MaixrDollItem(Block block, Properties properties) {
        super(block, properties);
    }

    /**
     * 物品简介：<b>只有 Maixr 系列玩偶</b>（普通 / MAGA / MAX）显示「喂我小笼包」。
     *
     * <p>以前这里无条件加描述，导致真理玩偶、致回忆中的明日等也挂上了同一句话。</p>
     */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (isMaixrDoll()) {
            tooltip.add(Component.translatable("item.maixr.maixr_skin_doll.desc")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    /** 是否为 Maixr 本体玩偶（普通 / MAGA / MAX）。 */
    private boolean isMaixrDoll() {
        return this == MaixrMod.SKIN_DOLL_ITEM.get()
                || this == MaixrMod.SKIN_DOLL_MAGA_ITEM.get()
                || this == MaixrMod.SKIN_DOLL_MAX_ITEM.get();
    }

    /** 声明为头部装备（可放入原版头盔栏）。 */
    @Override
    @Nullable
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

    public static final String TAG_SPIN = "maixr_spin";

    public static boolean isSpinning(net.minecraft.world.item.ItemStack stack) {
        return NbtCompat.getOrCreate(stack).getBoolean(TAG_SPIN);
    }

    /** 佩戴时空手右键：切换旋转（true→转圈，false→停止）。 */
    public static boolean toggleSpin(net.minecraft.world.item.ItemStack stack) {
        boolean now = !isSpinning(stack);
        net.minecraft.nbt.CompoundTag tag = NbtCompat.getOrCreate(stack);
        tag.putBoolean(TAG_SPIN, now);
        NbtCompat.set(stack, tag);
        return now;
    }

    private boolean isVisionaryChen() {
        return this == MaixrMod.VISIONARY_CHEN_DOLL_ITEM.get();
    }

    /** VisionaryChen 潜行右键方块时优先抽取，不进入 BlockItem 放置流程。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (isVisionaryChen() && player != null && player.isShiftKeyDown()) {
            if (!context.getLevel().isClientSide && player instanceof ServerPlayer serverPlayer) {
                VisionaryChenRewards.drawAndGive(serverPlayer);
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return super.useOn(context);
    }

    /** 对空气右键 = 佩戴；VisionaryChen 潜行右键则抽取。 */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isVisionaryChen() && player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                VisionaryChenRewards.drawAndGive(serverPlayer);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            if (MaixrCurios.equipDoll(player, stack)) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 1.0F, 1.0F);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && stack.getEquipmentSlot() == EquipmentSlot.HEAD) {
                ItemStack toEquip = stack.split(1);
                player.setItemSlot(EquipmentSlot.HEAD, toEquip);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 1.0F, 1.0F);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
        }
        return InteractionResultHolder.pass(stack);
    }
}
