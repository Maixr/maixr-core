package com.maixr;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 末地折跃门 → 黑洞。
 *
 * <p><b>规则（玩家裁定）</b>：每次击杀末影龙、原版在末地生成一座新的折跃门后，
 * 在该折跃门<b>正上方 16 格</b>放置 {@code ae2_gvt:black_hole}；若目标格被占，
 * 向上找最近的空气格。成功后在聊天栏向<b>全服</b>广播一条斜体、方括号内为
 * 紫色逐字渐变的提示。</p>
 *
 * <p><b>为什么是轮询而不是 mixin</b>：原版把折跃门位置算在
 * {@code EndDragonFight#spawnNewGateway(BlockPos)} 这个私有方法里，没有事件暴露。
 * 玩家选择「每 tick 询问、找到即停」：只在<b>末影龙死亡后</b>武装，
 * 每 tick 只检查 20 个固定候选坐标（用 {@code getChunkNow} 避免强制加载），
 * <b>一旦放置成功立即解除武装</b>，平时零开销。</p>
 */
public final class EndGatewayBlackHole {

    /** 要放置的方块（模组缺失时静默跳过，不炸世界生成）。 */
    private static final ResourceLocation BLACK_HOLE = ResourceLocation.fromNamespaceAndPath("ae2_gvt", "black_hole");

    /** 原版折跃门：半径 96、y=75、20 个预置方位（见 EndDragonFight#spawnNewGateway）。 */
    private static final int GATEWAY_RADIUS = 96;
    private static final int GATEWAY_Y = 75;
    private static final int GATEWAY_COUNT = 20;

    /** 黑洞相对折跃门的垂直偏移。 */
    private static final int BLACK_HOLE_OFFSET = 16;
    /** 被占时向上找空位的最远距离。 */
    private static final int MAX_UPWARD_SEARCH = 32;

    /**
     * 武装时长：末影龙死亡到折跃门真正出现之间有约 200 tick 的死亡动画，
     * 留 1200 tick（60 秒）余量；期间找不到就自动解除，不会永久轮询。
     */
    private static final int ARM_TICKS = 20 * 60;

    /** 已处理过的折跃门（按世界隔离；弱引用，世界卸载后自动回收）。 */
    private static final Map<ServerLevel, Set<BlockPos>> HANDLED = new WeakHashMap<>();

    private static ServerLevel armedLevel;
    private static int ticksLeft;

    private EndGatewayBlackHole() {
    }

    /** 末影龙死亡 → 武装轮询。 */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon)) {
            return;
        }
        if (!(dragon.level() instanceof ServerLevel level)) {
            return;
        }
        if (dragon.level().dimension() != Level.END) {
            return;
        }
        armedLevel = level;
        ticksLeft = ARM_TICKS;
    }

    /** 每 tick 询问；找到并部署后立刻解除武装。 */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel level = armedLevel;
        if (level == null) {
            return;
        }
        if (--ticksLeft <= 0) {
            armedLevel = null;
            return;
        }
        BlockPos gateway = findNewGateway(level);
        if (gateway == null) {
            return;
        }
        armedLevel = null;
        handled(level).add(gateway);
        placeBlackHole(level, gateway);
    }

    /** 世界关闭时清理状态，避免换存档后误判。 */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        armedLevel = null;
        ticksLeft = 0;
        HANDLED.clear();
    }

    private static Set<BlockPos> handled(ServerLevel level) {
        // 必须用 HashSet：BlockPos 的实例不共享，IdentityHashMap 会让去重失效
        return HANDLED.computeIfAbsent(level, k -> new java.util.HashSet<>());
    }

    /** 在 20 个固定方位里找「已经出现、且还没处理过」的折跃门；只读已加载区块。 */
    private static BlockPos findNewGateway(ServerLevel level) {
        Set<BlockPos> done = handled(level);
        for (int i = 0; i < GATEWAY_COUNT; i++) {
            double angle = 2.0D * (-Math.PI + (Math.PI / GATEWAY_COUNT) * i);
            int x = Mth.floor(GATEWAY_RADIUS * Math.cos(angle));
            int z = Mth.floor(GATEWAY_RADIUS * Math.sin(angle));
            BlockPos pos = new BlockPos(x, GATEWAY_Y, z);
            if (done.contains(pos)) {
                continue;
            }
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                continue;                       // 未加载：不 force-load，下一 tick 再看
            }
            if (level.getBlockState(pos).is(Blocks.END_GATEWAY)) {
                return pos;
            }
        }
        return null;
    }

    /** 在折跃门上方放置黑洞（被占则向上找空位），成功后广播。 */
    private static void placeBlackHole(ServerLevel level, BlockPos gateway) {
        var block = BuiltInRegistries.BLOCK.get(BLACK_HOLE);
        if (block == Blocks.AIR) {
            MaixrMod.LOGGER.warn("[末端黑洞] 找不到方块 {}（ae2_gvt 未安装？），跳过 {}", BLACK_HOLE, gateway);
            return;
        }
        BlockState hole = block.defaultBlockState();

        BlockPos target = gateway.above(BLACK_HOLE_OFFSET);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, target.getY() + MAX_UPWARD_SEARCH);
        while (target.getY() <= maxY) {
            if (level.getChunkSource().getChunkNow(target.getX() >> 4, target.getZ() >> 4) == null) {
                MaixrMod.LOGGER.warn("[末端黑洞] 目标区块未加载，跳过 {} -> {}", gateway, target);
                return;
            }
            if (level.getBlockState(target).isAir()) {
                break;
            }
            target = target.above();
        }
        if (target.getY() > maxY) {
            MaixrMod.LOGGER.warn("[末端黑洞] 折跃门 {} 上方 16~48 格没有空位，跳过", gateway);
            return;
        }

        level.setBlockAndUpdate(target, hole);
        MaixrMod.LOGGER.info("[末端黑洞] 折跃门 {} -> 黑洞 {}", gateway, target);

        MinecraftServer server = level.getServer();
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(message(target), false);
        }
    }

    /** 斜体 + 方括号紫色逐字渐变。 */
    private static Component message(BlockPos pos) {
        String bracket = "[看来末地的引力波又异常了……]";
        int from = 0xE9C7FF;        // 浅紫
        int to = 0x6A1BB0;          // 深紫
        MutableComponent line = Component.empty();
        for (int i = 0; i < bracket.length(); i++) {
            float t = bracket.length() <= 1 ? 0.0F : (float) i / (float) (bracket.length() - 1);
            int rgb = lerp(from, to, t);
            int index = i;
            line.append(Component.literal(String.valueOf(bracket.charAt(index)))
                    .withStyle(style -> style
                            .withColor(TextColor.fromRgb(rgb))
                            .withItalic(true)));
        }
        line.append(Component.literal("新的黑洞生成在 (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
                .withStyle(ChatFormatting.ITALIC));
        return line;
    }

    private static int lerp(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF;
        int ag = (a >> 8) & 0xFF;
        int ab = a & 0xFF;
        int br = (b >> 16) & 0xFF;
        int bg = (b >> 8) & 0xFF;
        int bb = b & 0xFF;
        int r = Mth.clamp(Math.round(ar + (br - ar) * t), 0, 255);
        int g = Mth.clamp(Math.round(ag + (bg - ag) * t), 0, 255);
        int bl = Mth.clamp(Math.round(ab + (bb - ab) * t), 0, 255);
        return (r << 16) | (g << 8) | bl;
    }
}
