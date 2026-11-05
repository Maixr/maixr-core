package com.maixr;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 末地折跃门 → 黑洞。
 *
 * <p><b>规则（玩家裁定）</b>：每当末地出现一座新的折跃门，就在它<b>正上方 16 格</b>
 * 放置 {@code ae2_gvt:black_hole}（被占则向上找最近的空气格），并向全服广播一条
 * 斜体、方括号内紫色逐字渐变的提示。</p>
 *
 * <p><b>为什么不用事件、也不按固定坐标</b>：
 * <ul>
 *   <li>PA020 装了 YUNG's Better End Island，折跃门由 {@code betterendisland:gateway}
 *       结构模板摆放，位置不在原版 {@code (96cosθ, 75, 96sinθ)} 那 20 个格点上；</li>
 *   <li>原版也没有任何事件暴露「折跃门刚生成」，用 {@code LivingDeathEvent} 取决于
 *       击杀路径（{@code /kill} 走 {@code EnderDragon#kill()}，根本不发死亡事件）。</li>
 * </ul>
 * 所以改成：<b>每 10 tick 扫一次末地中心已加载区块里的折跃门方块实体</b>
 * （只读区块的方块实体表，不逐方块读、不强制加载），发现「没记录过的新门」就放置。
 * 已处理过的门用 {@link SavedData} 持久化：<b>同一座门永远只放一次黑洞</b>，
 * 首次启用时把已有的门全部记为「旧门」，不会给老存档补一堆黑洞。</p>
 */
public final class EndGatewayBlackHole {

    /** 要放置的方块（模组缺失时静默跳过，不炸世界）。 */
    private static final ResourceLocation BLACK_HOLE = ResourceLocation.fromNamespaceAndPath("ae2_gvt", "black_hole");

    /** 黑洞相对折跃门的垂直偏移。 */
    private static final int BLACK_HOLE_OFFSET = 16;
    /** 被占时向上找空位的最远距离。 */
    private static final int MAX_UPWARD_SEARCH = 32;
    /** 扫描半径（区块）：够覆盖末地主岛与折跃门环。 */
    private static final int SCAN_CHUNK_RADIUS = 9;
    /** 扫描间隔（tick）。 */
    private static final int SCAN_INTERVAL = 10;

    private static final String DATA_ID = "maixr_end_gateways";

    private EndGatewayBlackHole() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % SCAN_INTERVAL != 0) {
            return;
        }
        ServerLevel level = server.getLevel(Level.END);
        if (level == null) {
            return;
        }
        State state = state(level);
        Set<BlockPos> found = scanGateways(level);

        if (!state.initialized) {
            // 首次启用：把现存的门全部记为「旧门」，一黑洞都不放
            state.handled.addAll(found);
            state.initialized = true;
            state.setDirty();
            MaixrMod.LOGGER.info("[末端黑洞] 初始化：记录已有折跃门 {} 座（不再处理）", found.size());
            return;
        }

        for (BlockPos gateway : found) {
            if (state.handled.contains(gateway)) {
                continue;
            }
            if (placeBlackHole(level, gateway)) {
                state.handled.add(gateway);
                state.setDirty();
            }
            return;     // 一次只处理一座，剩余的下一轮再说
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        // 状态在 SavedData 里，无需内存清理
    }

    /** 诊断报告（/maixr blackhole status 用）。 */
    public static String statusReport(ServerLevel level) {
        State state = state(level);
        StringBuilder sb = new StringBuilder();
        sb.append("初始态=").append(state.initialized)
                .append(" 已记录=").append(state.handled.size())
                .append(" 当前可见门=").append(scanGateways(level).size())
                .append(" 方块可解析=").append(BuiltInRegistries.BLOCK.get(BLACK_HOLE) != Blocks.AIR);
        for (BlockPos pos : scanGateways(level)) {
            sb.append(" | ").append(pos.getX()).append(',').append(pos.getY()).append(',').append(pos.getZ());
        }
        return sb.toString();
    }

    private static State state(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(State::new, State::load), DATA_ID);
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

    /** 在折跃门上方放置黑洞（被占则向上找空位），成功后广播。返回是否成功。 */
    private static boolean placeBlackHole(ServerLevel level, BlockPos gateway) {
        var block = BuiltInRegistries.BLOCK.get(BLACK_HOLE);
        if (block == Blocks.AIR) {
            MaixrMod.LOGGER.warn("[末端黑洞] 找不到方块 {}（ae2_gvt 未安装？），跳过 {}", BLACK_HOLE, gateway);
            return true;        // 记成已处理，别每轮重试刷日志
        }
        BlockState hole = block.defaultBlockState();

        BlockPos target = gateway.above(BLACK_HOLE_OFFSET);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, target.getY() + MAX_UPWARD_SEARCH);
        while (target.getY() <= maxY) {
            if (level.getChunkSource().getChunkNow(target.getX() >> 4, target.getZ() >> 4) == null) {
                MaixrMod.LOGGER.warn("[末端黑洞] 目标区块未加载，稍后重试 {} -> {}", gateway, target);
                return false;
            }
            if (level.getBlockState(target).isAir()) {
                break;
            }
            target = target.above();
        }
        if (target.getY() > maxY) {
            MaixrMod.LOGGER.warn("[末端黑洞] 折跃门 {} 上方没有空位，跳过", gateway);
            return true;
        }

        level.setBlockAndUpdate(target, hole);
        MaixrMod.LOGGER.info("[末端黑洞] 折跃门 {} -> 黑洞 {}", gateway, target);

        MinecraftServer server = level.getServer();
        if (server != null) {
            server.getPlayerList().broadcastSystemMessage(message(target), false);
        }
        return true;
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

    /** 已处理折跃门（按世界持久化）。 */
    public static final class State extends SavedData {
        private boolean initialized;
        private final Set<BlockPos> handled = new HashSet<>();

        static State load(CompoundTag tag, HolderLookup.Provider registries) {
            State s = new State();
            s.initialized = tag.getBoolean("Init");
            for (long l : tag.getLongArray("Handled")) {
                s.handled.add(BlockPos.of(l));
            }
            return s;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putBoolean("Init", initialized);
            tag.putLongArray("Handled", handled.stream().mapToLong(BlockPos::asLong).toArray());
            return tag;
        }
    }
}
