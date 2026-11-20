package com.maixr;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.longs.LongSet;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 「破碎」世界类型的<b>主世界生成器</b> —— 薄标记子类，地形全部交给碎裂场。
 *
 * <h2>★ 碎裂场（v2.0 重写）</h2>
 *
 * <p>旧版的「区块级渐变虚空」（{@code isVoided}/{@code roll01}/三常量渐变 +
 * 三阶段跳过）已整体删除。地形破碎现在完全由 vanilla 密度管线内的
 * <b>逐方块碎裂场</b>承担：</p>
 *
 * <ul>
 *   <li>{@code maixr:fracture} —— 四带静滞渐变 × 脊状裂缝噪声 × 板块存活
 *       （±震中加压）的符号掩码（见 {@link FractureDensityFunction}）；</li>
 *   <li>{@code maixr:plate_field} / {@code maixr:plate_displace} —— 板块存活与
 *       垂直漂移（见 {@link PlateFieldLogic}）；</li>
 *   <li>接线在 {@code data/maixr/worldgen/noise_settings/broken_overworld.json}：
 *       {@code final_density = min(mul(cache_2d(fracture), 原版地形链), 原floor)}。</li>
 * </ul>
 *
 * <h2>★★★ 关键设计：地形与结构【完全解耦】</h2>
 *
 * <p>密度为 0 的地方自动无地形，而 {@code StructurePiece.postProcess()} 是
 * <b>无条件 {@code setBlock}</b> 的 —— 结构落地与脚下地形无关。
 * 所以旧版"虚空区块跳过地形阶段"的跳过逻辑全部不再需要（v5 教训自动成立）：
 * 本类<b>不覆写</b> {@code fillFromNoise}/{@code buildSurface}/{@code applyCarvers}，
 * 结构与装饰一律照常跑，悬空的残存建筑就是这个世界要的氛围。</p>
 *
 * <h2>本类还剩什么</h2>
 *
 * <ul>
 *   <li><b>类型标记</b>：{@link BrokenWorld#isBrokenWorldType} 靠
 *       {@code instanceof BrokenOverworldChunkGenerator} 判定世界类型；</li>
 *   <li><b>天空结构地基屏蔽</b>：{@link #createBiomes} 里调
 *       {@link SkyStructurePlacer#maskSkyReferences}（Beardifier 在 BIOMES 阶段
 *       就被读走并缓存，必须在那时摘掉天空结构）；</li>
 *   <li><b>天空结构挂钩</b>：{@link #createStructures} 里调
 *       {@link SkyStructurePlacer#tryPlace}；</li>
 *   <li><b>材质 dressing</b>：{@link #applyBiomeDecoration} 链尾的确定性
 *       逐方块置换（震中幽匿侵蚀 / 碎屑带天空石结晶，见 5.1）。</li>
 * </ul>
 *
 * <p>★ 只对<b>还没生成过</b>的区块生效；老存档里已经落盘的区块保持原样。</p>
 */
public class BrokenOverworldChunkGenerator extends NoiseBasedChunkGenerator {
    /**
     * 【1.21.1 修正】必须是 {@link MapCodec}，不能声明成父类型 {@code Codec}。
     *
     * <p>{@code Registries.CHUNK_GENERATOR} 的值类型是 {@code MapCodec<? extends ChunkGenerator>}；
     * 若声明成 {@code Codec}，区块生成器注册表在反序列化维度 json 时会把
     * {@code MapCodec.MapCodecCodec} 强转成 {@code MapCodec} 并抛
     * {@code ClassCastException}，症状为「世界生成页面卡住」。</p>
     */
    public static final MapCodec<BrokenOverworldChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
            NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(generator -> generator.settings)
    ).apply(instance, BrokenOverworldChunkGenerator::new));

    /** 让本类被正确识别为自身的 codec（否则会沿用父类 NoiseBasedChunkGenerator 的）。 */
    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /**
     * 父类 {@code NoiseBasedChunkGenerator} 的 {@code settings} 字段是
     * <b>private</b>，子类读不到，所以这里必须留一份自己的引用给 codec 用。
     */
    private final Holder<NoiseGeneratorSettings> settings;

    public BrokenOverworldChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings) {
        super(biomeSource, settings);
        this.settings = settings;
    }

    /** 给 codec 用的 getter。 */
    public Holder<NoiseGeneratorSettings> settings() {
        return this.settings;
    }

    /**
     * ★★ 生物群系阶段 —— <b>在这里摘掉天空结构，防止它们在天上"长出地基"</b>。
     *
     * <h2>为什么必须是这里（不是 fillFromNoise）</h2>
     *
     * <p>{@code NoiseBasedChunkGenerator.createBiomes} → {@code doCreateBiomes}
     * 会调 {@code chunk.getOrCreateNoiseChunk(...)}，而 NoiseChunk 的构造参数里
     * 就带着 {@code Beardifier.forStructuresInChunk(...)}。也就是说
     * <b>Beardifier 在 BIOMES 阶段就被读走、并永久缓存</b>
     * （{@code ChunkAccess.noiseChunk} 一旦创建，全 jar 没有任何地方重置它）。</p>
     *
     * <p>所以想影响 Beardifier，只能在 {@code super.createBiomes(...)} <b>之前</b>
     * 把天空结构从本区块的 references 里摘掉；本区块 BIOMES 跑完再还原
     * （FEATURES 的 {@code applyBiomeDecoration} 还要靠 references 放结构方块）。</p>
     *
     * <p>摘除/还原的完整推理见 {@link SkyStructurePlacer#maskSkyReferences}。</p>
     */
    @Override
    public CompletableFuture<ChunkAccess> createBiomes(RandomState randomState, Blender blender,
                                                       StructureManager structureManager, ChunkAccess chunk) {
        Map<Structure, LongSet> original = SkyStructurePlacer.maskSkyReferences(chunk, structureManager);
        if (original == null) {
            return super.createBiomes(randomState, blender, structureManager, chunk);
        }
        // ★ super.createBiomes 是异步的（supplyAsync），所以还原挂在 whenComplete 上，
        //   不能用 try/finally —— 那会在 future 刚创建时就还回去。
        return super.createBiomes(randomState, blender, structureManager, chunk)
                .whenComplete((result, error) -> chunk.setAllReferences(original));
    }

    /**
     * 结构生成 —— 照常 + ★「破碎结构」：天上随机生成任意结构（原版/模组/下界/末地都行）。
     */
    @Override
    public void createStructures(RegistryAccess registryAccess, ChunkGeneratorStructureState structureState,
                                 StructureManager structureManager, ChunkAccess chunk, StructureTemplateManager structureTemplateManager) {
        super.createStructures(registryAccess, structureState, structureManager, chunk, structureTemplateManager);

        SkyStructurePlacer.tryPlace(chunk, registryAccess,
                structureState.randomState(), structureManager, structureTemplateManager,
                this, structureState.getLevelSeed());
    }

    /**
     * 世界生成越界读的<b>诊断计数</b>（按结构 id 分桶）—— 供日志/指令统计用。
     */
    public static final Map<String, Integer> DECORATION_OUT_OF_BOUNDS =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** 前 N 次越界打完整日志，之后只计数（防刷屏）。 */
    private static final int MAX_LOGGED_OUT_OF_BOUNDS = 50;

    private static final java.util.concurrent.atomic.AtomicInteger LOGGED_OUT_OF_BOUNDS =
            new java.util.concurrent.atomic.AtomicInteger();

    /** 是否是 {@code WorldGenRegion} 越界读（"Requested chunk unavailable during world generation"）。 */
    private static boolean isRegionBoundsError(Throwable t) {
        String msg = t.getMessage();
        return msg != null && msg.contains("Requested chunk unavailable");
    }

    /**
     * 生物群系装饰 —— <b>照常跑（结构在这里落地，绝不能跳过）</b>，
     * 链尾追加确定性材质 dressing（震中幽匿侵蚀 / 碎屑带天空石结晶）。
     *
     * <h2>v6.3：定向越界读防线（与 v6.1 被移除的那层不同）</h2>
     *
     * <p>v6.2 的结论"catch 会把越界读吞成静默失败"仍然成立，所以这层<b>不是</b>
     * 宽泛的 {@code catch(RuntimeException)}：</p>
     * <ul>
     *   <li>只吞 {@link IllegalStateException}，且 message 必须含
     *       {@code "Requested chunk unavailable"}（{@code WorldGenRegion.getChunk} 越界）；</li>
     *   <li>其它任何异常原样 {@code throw} —— 真正的 bug 依旧 fail-fast；</li>
     *   <li>每次越界都记日志：区块坐标 + 本区块登记的全部结构 id + pieces 数 +
     *       跨区块跨度 spanX/spanZ + Y 范围，并按结构 id 累加到
     *       {@link #DECORATION_OUT_OF_BOUNDS} —— 可据此定位"哪个结构太大"。</li>
     * </ul>
     *
     * <p>为什么要兜住：越界读会让整块区块生成失败，c2me 会把失败区块当"未完成"反复重试，
     * 实测连锁拖垮相邻 7 个区块（{@code Error upgrading chunk [89..95, -58]}），
     * 服务器掉到 18 TPS、单次卡 22 秒并连出多份 crash report。</p>
     */
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        try {
            super.applyBiomeDecoration(level, chunk, structureManager);
        } catch (IllegalStateException e) {
            if (!isRegionBoundsError(e)) {
                throw e;                        // ★ 非越界读 → 原样炸穿，保持 fail-fast
            }
            reportOutOfBounds(level, chunk, e);
        }
        // ★ 材质 dressing（design D4）：装饰完成后的链尾确定性逐方块置换
        //   （震中幽匿侵蚀 / 碎屑带天空石结晶；潜声装置禁令见 MaixrDressingPass）
        MaixrDressingPass.run(level, chunk);
    }

    /** 记录一次越界读：按结构 id 计数 + 限流打日志。 */
    private static void reportOutOfBounds(WorldGenLevel level, ChunkAccess chunk, IllegalStateException e) {
        ChunkPos chunkPos = chunk.getPos();
        StringBuilder detail = new StringBuilder();
        int candidates = 0;
        try {
            for (Map.Entry<Structure, StructureStart> entry : chunk.getAllStarts().entrySet()) {
                StructureStart start = entry.getValue();
                if (start == null || !start.isValid()) {
                    continue;
                }
                String id;
                try {
                    id = String.valueOf(level.registryAccess()
                            .registryOrThrow(Registries.STRUCTURE).getKey(entry.getKey()));
                } catch (Throwable t) {
                    id = entry.getKey().getClass().getSimpleName();
                }
                int minCX = Integer.MAX_VALUE, maxCX = Integer.MIN_VALUE;
                int minCZ = Integer.MAX_VALUE, maxCZ = Integer.MIN_VALUE;
                int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
                for (StructurePiece piece : start.getPieces()) {
                    BoundingBox b = piece.getBoundingBox();
                    minCX = Math.min(minCX, b.minX() >> 4);
                    maxCX = Math.max(maxCX, b.maxX() >> 4);
                    minCZ = Math.min(minCZ, b.minZ() >> 4);
                    maxCZ = Math.max(maxCZ, b.maxZ() >> 4);
                    minY = Math.min(minY, b.minY());
                    maxY = Math.max(maxY, b.maxY());
                }
                candidates++;
                DECORATION_OUT_OF_BOUNDS.merge(id, 1, Integer::sum);
                detail.append("\n    - ").append(id)
                        .append(" pieces=").append(start.getPieces().size())
                        .append(" spanX=").append(maxCX - minCX + 1)
                        .append(" spanZ=").append(maxCZ - minCZ + 1)
                        .append(" y=").append(minY).append("..").append(maxY);
            }
        } catch (Throwable t) {
            detail.append("\n    (结构枚举时出错: ").append(t).append(')');
        }
        if (candidates == 0) {
            detail.append("\n    （本区块 getAllStarts() 为空 —— 越界可能来自特征/其它生成器，而不是结构）");
        }
        int n = LOGGED_OUT_OF_BOUNDS.getAndIncrement();
        if (n < MAX_LOGGED_OUT_OF_BOUNDS) {
            MaixrMod.LOGGER.error("[破碎生成] 区块 ({}, {}) 装饰越界读被跳过 —— 候选结构 {} 个:{}",
                    chunkPos.x, chunkPos.z, candidates, detail, e);
        } else if (n == MAX_LOGGED_OUT_OF_BOUNDS) {
            MaixrMod.LOGGER.error("[破碎生成] 越界读已超过 {} 次，后续只计数（统计见 DECORATION_OUT_OF_BOUNDS）",
                    MAX_LOGGED_OUT_OF_BOUNDS);
        }
    }
}
