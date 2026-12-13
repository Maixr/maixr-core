package com.maixr;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** VisionaryChen 玩家抽取次数与奖励逻辑。 */
@EventBusSubscriber(modid = MaixrMod.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class VisionaryChenRewards {
    private static final String COUNT_TAG = "count";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MaixrMod.MODID);

    public static final Supplier<AttachmentType<UseCountData>> USE_COUNT =
            ATTACHMENT_TYPES.register("visionary_chen_use_count",
                    () -> AttachmentType.serializable((Supplier<UseCountData>) UseCountData::new).build());

    public static final class UseCountData implements INBTSerializable<CompoundTag> {
        private long count;

        public UseCountData() {}

        private UseCountData(long count) {
            this.count = Math.max(0L, count);
        }

        public long count() {
            return this.count;
        }

        public void increment() {
            if (this.count < Long.MAX_VALUE) {
                this.count++;
            }
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            tag.putLong(COUNT_TAG, this.count);
            return tag;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
            this.count = Math.max(0L, tag.getLong(COUNT_TAG));
        }
    }

    private static volatile ItemPools itemPools;

    private record ItemPools(List<Item> vanilla, List<Item> modded) {}

    public static long count(ServerPlayer player) {
        return player.getData(USE_COUNT.get()).count();
    }

    public static void increment(ServerPlayer player) {
        player.getData(USE_COUNT.get()).increment();
    }

    /** 按抽取前的玩家计数，从对应命名空间物品池等概率选取一个物品。 */
    public static Item selectItem(ServerPlayer player) {
        ItemPools pools = getItemPools();
        List<Item> pool = count(player) < MaixrConfig.visionaryChenModdedDraws()
                ? pools.modded()
                : pools.vanilla();
        if (pool.isEmpty()) {
            throw new IllegalStateException("VisionaryChen reward item pool is empty");
        }
        return pool.get(player.getRandom().nextInt(pool.size()));
    }

    /** 发放一次奖励；先按旧次数选池，再增加次数并交付奖励。 */
    public static void drawAndGive(ServerPlayer player) {
        Item reward = selectItem(player);
        increment(player);

        int remaining = player.getRandom().nextInt(12) + 1;
        while (remaining > 0) {
            int amount = Math.min(remaining, reward.getDefaultInstance().getMaxStackSize());
            ItemStack stack = new ItemStack(reward, amount);
            player.getInventory().add(stack);
            if (!stack.isEmpty()) {
                player.drop(stack, false);
            }
            remaining -= amount;
        }
    }

    /** 快捷键按主手、副手、Curios doll 槽、原版头盔槽优先级处理。 */
    public static boolean onHotkey(ServerPlayer player) {
        ItemStack mainHand = player.getMainHandItem();
        if (isVisionaryChen(mainHand)) {
            drawAndGive(player);
            return true;
        }

        ItemStack offHand = player.getOffhandItem();
        if (isVisionaryChen(offHand)) {
            drawAndGive(player);
            return true;
        }

        ItemStack curios = MaixrCurios.getDollStack(player);
        if (isVisionaryChen(curios)) {
            drawAndGive(player);
            return true;
        }

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (isVisionaryChen(head)) {
            drawAndGive(player);
            return true;
        }
        return false;
    }

    private static boolean isVisionaryChen(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == MaixrMod.VISIONARY_CHEN_DOLL_ITEM.get();
    }

    private static ItemPools getItemPools() {
        ItemPools current = itemPools;
        if (current != null) return current;
        synchronized (VisionaryChenRewards.class) {
            current = itemPools;
            if (current == null) {
                current = buildItemPools();
                itemPools = current;
            }
        }
        return current;
    }

    private static ItemPools buildItemPools() {
        List<Item> vanilla = new ArrayList<>();
        List<Item> modded = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) continue;
            if (id.getNamespace().equals("minecraft")) {
                vanilla.add(item);
            } else {
                modded.add(item);
            }
        }
        return new ItemPools(List.copyOf(vanilla), List.copyOf(modded));
    }

    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;

        Player original = event.getOriginal();
        Player replacement = event.getEntity();
        if (original.hasData(USE_COUNT.get())) {
            replacement.setData(USE_COUNT.get(), new UseCountData(original.getData(USE_COUNT.get()).count()));
        }
    }

    private VisionaryChenRewards() {}
}
