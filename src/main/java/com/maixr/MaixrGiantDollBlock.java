package com.maixr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 放大版 Maixr 玩偶（MAGA / MAX）。
 *
 * <p><b>渲染</b>：方块本身仍占 1 格，由 {@link MaixrDollBlockRenderer} 按
 * {@link #scale()} 等比放大（与 {@code neoecoprototype} 的 giant fumo 同一套做法）。</p>
 *
 * <p><b>碰撞</b>：按玩家要求单独给定，与渲染尺寸解耦 ——
 * MAGA 是 1 格方块碰撞，MAX 是 3×3×3 格碰撞。碰撞盒超出 1 格是允许的
 * （原版碰撞直接对 AABB 取并集，不做区块裁剪）。</p>
 */
public class MaixrGiantDollBlock extends SkinDollBlock {

    private final float scale;
    private final VoxelShape selectionShape;
    private final VoxelShape collisionShape;

    /**
     * @param scale       渲染放大倍数（1 = 原版大小）
     * @param collMinX    碰撞盒最小 X（单位：格，可为负）
     * @param collMinZ    碰撞盒最小 Z
     * @param collWidthXZ 碰撞盒 X/Z 边长
     * @param collHeight  碰撞盒高度
     */
    public MaixrGiantDollBlock(Properties properties, float scale,
                               double collMinX, double collMinZ, double collWidthXZ, double collHeight) {
        super(properties);
        this.scale = scale;
        this.selectionShape = Block.box(3.8D * scale, 0.0D, 3.8D * scale,
                12.3D * scale, 13.8D * scale, 14.8D * scale);
        this.collisionShape = Block.box(collMinX * 16.0D, 0.0D, collMinZ * 16.0D,
                (collMinX + collWidthXZ) * 16.0D, collHeight * 16.0D,
                (collMinZ + collWidthXZ) * 16.0D);
    }

    /** 渲染放大倍数（1 = 原版大小）。 */
    public float scale() {
        return this.scale;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.selectionShape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.collisionShape;
    }
}
