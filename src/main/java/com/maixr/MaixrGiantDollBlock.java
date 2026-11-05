package com.maixr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 放大版 Maixr 玩偶（MAGA / MAX）。
 *
 * <p><b>渲染</b>：方块本身仍占 1 格，由 {@link MaixrDollBlockRenderer} 按
 * {@link #scale()} 等比放大（与 {@code neoecoprototype} 的 giant fumo 同一套做法）。</p>
 *
 * <p><b>碰撞 / 选中</b>：一律用<b>原版一整格方块</b>（{@link Shapes#block()}）。
 * 之前把选中框按渲染倍数放大，结果是 9 倍玩偶的选中框巨大且偏离方块本体，
 * 玩家根本找不到准心、挖也挖不掉；现在渲染与碰撞彻底解耦 ——
 * 看着是 3 倍/9 倍大，实际占的还是脚下这一格，用普通方块的方式挖。</p>
 */
public class MaixrGiantDollBlock extends SkinDollBlock {

    private final float scale;

    public MaixrGiantDollBlock(Properties properties, float scale) {
        super(properties);
        this.scale = scale;
    }

    /** 渲染放大倍数（1 = 原版大小）。 */
    public float scale() {
        return this.scale;
    }

    /** 选中框 = 原版整格。 */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    /** 碰撞箱 = 原版整格（走不过去、也挖得掉）。 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }
}
