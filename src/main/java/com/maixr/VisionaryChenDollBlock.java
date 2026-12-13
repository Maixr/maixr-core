package com.maixr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** VisionaryChen 玩偶方块：复用普通玩偶的放置与旋转行为。 */
public class VisionaryChenDollBlock extends SkinDollBlock {
    public VisionaryChenDollBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VisionaryChenDollBlockEntity(pos, state);
    }
}
