package com.maixr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 放大版 Maixr 玩偶（MAGA = 3 倍、MAX = 9 倍）。
 *
 * <p>方块本身仍占 1 格，<b>渲染时按 {@link #scale()} 放大</b>（与
 * {@code neoecoprototype} 的 giant fumo 玩偶同一套做法：方块 {@code INVISIBLE}
 * + 方块实体渲染器里 {@code PoseStack.scale}），所以网格/光照/放置都不需要特殊处理。
 * 选中/碰撞体积同步放大，避免"看着是 9 格高、实际只点得到脚下 1 格"。</p>
 */
public class MaixrGiantDollBlock extends SkinDollBlock {

    private final float scale;

    public MaixrGiantDollBlock(Properties properties, float scale) {
        super(properties);
        this.scale = scale;
    }

    /** 渲染与碰撞的等比放大倍数（1 = 原版大小）。 */
    public float scale() {
        return this.scale;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(3.8D * scale, 0.0D, 3.8D * scale,
                12.3D * scale, 13.8D * scale, 14.8D * scale);
    }
}
