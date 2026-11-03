package com.maixr;

import java.util.HashSet;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 末地折跃门 → 黑洞。
 *
 * <p><b>规则（玩家裁定）</b>：每次击杀末影龙、原版生成新的折跃门后，在该折跃门
 * <b>正上方 16 格</b>放置 {@code ae2_gvt:black_hole}（被占则向上找空位），
 * 并向全服广播一条斜体、方括号内紫色逐字渐变的提示。</p>
 *
 * <p><b>为什么按「方块实体」找门，而不是按固定坐标</b>：
 * PA020 装了 YUNG's Better End Island，它把折跃门交给
 * {@code betterendisland:gateway} 结构模板去摆（{@code BetterEndGatewayFeature}），
 * 门不一定正好落在原版的 {@code (96cosθ, 75, 96sinθ)} 格子上，甚至可能不在那个
 * 区块里。所以这里在<b>末影龙死亡后</b>武装，每 3 tick 扫一次末地中心附近
 * 已加载区块里的 {@link TheEndGatewayBlockEntity}，只认「武装之后新出现的门」。</p>
 *
 * <p><b>性能</b>：只在武装窗口内扫描（默认 1200 tick = 60 秒），扫的是区块的
 * 方块实体表（每区块只有个位数条目），不逐方块读、不强制加载；
 * <b>一旦找到并放置就立刻解除武装</b>。</p>
 */
public final class EndGatewayBlackHole {

    /** 要放置的方块（模组缺失时静默跳过，不炸世界）。 */
    private static final ResourceLocation BLACK_HOLE = ResourceLocation.fromNamespaceAndPath("ae2_gvt", "black_hole");

    /** 原版折跃门的固定候选（半径 96、y=75、20 个方位），用于兜底判断。 */
    private static final int GATEWAY_RADIUS = 96;
    private static final int GATEWAY_Y = 75;
    private static final int GATEWAY_COUNT = 20;

    /** 黑洞相对折跃门的垂直偏移。 */
    private static final int BLACK_HOLE_OFFSET = 16;
    /** 被占时向上找空位的最远距离。 */
    private static final int MAX_UPWARD_SEARCH = 32;

    /** 扫描半径（区块）：末地主岛半径不到 8 区块，足够覆盖折跃门环。 */
    private static final int SCAN_CHUNK_RADIUS = 9;
    /** 每 N tick 扫一次（武装期间）。 */
    private static final int SCAN_INTERVAL = 3;
    /** 武装时长：覆盖末影龙 200 tick 死亡动画 + 折跃门生成。 */
    private static final int ARM_TICKS = 20 * 90;

    /** 每个世界已处理过的折跃门（避免重复放黑洞）。 */
    private static final Map<ServerLevel, Set<BlockPos>> HANDLED = new WeakHashMap<>();

    private static ServerLevel armedLevel;
    private static int ticksLeft;
    /** 武装瞬间已存在的门（旧门），这些一律不处理。 */
    private static Set<BlockPos> baseline = Set.of();

    private EndGatewayBlackHole() {
    }

    /** 末影龙死亡 → 记录旧门并武装。 */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon)) {
            return;
        }
        if (!(dragon.level() instanceof ServerLevel level)) {
            return;
        }
        if (level.dimension() != Level.END) {
            return;
        }
        baseline = scanGateways(level);
        armedLevel = level;
        ticksLeft = ARM_TICKS;
        MaixrMod.LOGGER.info("[末端黑洞] 末影龙死亡，开始监听新折跃门（已有 {} 座）", baseline.size());
    }

    /** 每 3 tick 扫一次；找到并部署后立刻解除武装。 */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel level = armedLevel;
        if (level == null) {
            return;
        }
        if (--ticksLeft <= 0) {
            armedLevel = null;
            MaixrMod.LOGGER.info("[末端黑洞] 监听超时，未发现新折跃门");
            return;
        }
        if (ticksLeft % SCAN_INTERVAL != 0) {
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

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        armedLevel = null;
        ticksLeft = 0;
        baseline = Set.of();
        HANDLED.clear();
    }

    private static Set<BlockPos> handled(ServerLevel level) {
        return HANDLED.computeIfAbsent(level, k -> new HashSet<>());
    }

    /** 末地中心附近已加载区块里所有折跃门方块实体的位置。 */
    private static Set<BlockPos> scanGateways(ServerLevel level) {
        Set<BlockPos> found = new HashSet<>();
        for (int cx = -SCAN_CHUNK_RADIUS; cx <= SCAN_CHUNK_RADIUS; cx++) {
            for (int cz = -SCAN_CHUNK_RADIUS; cz <= SCAN_CHUNK_RADIUS; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof TheEndGatewayBlockEntity) {
                        found.add(be.getBlockPos());
                    }
                }
            }
        }
        return found;
    }

    /** 找出武装之后新出现、且还没处理过的折跃门。 */
    private static BlockPos findNewGateway(ServerLevel level) {
        Set<BlockPos> handled = handled(level);
        Set<BlockPos> found = scanGateways(level);
        for (BlockPos pos : found) {
            if (baseline.contains(pos) || handled.contains(pos)) {
                continue;
            }
            return pos;
        }
        // 兜底：若方块实体没被扫到（例如门被别的实现替换），退回原版 20 个固定坐标
        for (int i = 0; i < GATEWAY_COUNT; i++) {
            double angle = 2.0D * (-Math.PI + (Math.PI / GATEWAY_COUNT) * i);
            int x = Mth.floor(GATEWAY_RADIUS * Math.cos(angle));
            int z = Mth.floor(GATEWAY_RADIUS * Math.sin(angle));
            BlockPos pos = new BlockPos(x, GATEWAY_Y, z);
            if (baseline.contains(pos) || handled.contains(pos)) {
                continue;
            }
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk != null && level.getBlockState(pos).is(Blocks.END_GATEWAY)) {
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
            MaixrMod.LOGGER.warn("[末端黑洞] 折跃门 {} 上方没有空位，跳过", gateway);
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
        int from = 0xE9C7FF;
        int to = 0x6A1BB0;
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
