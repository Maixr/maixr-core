package com.maixr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

/** VisionaryChen AE2 玩偶实体，只将周期产出物替换为自身物品。 */
public class VisionaryChenDollBlockEntity extends MaixrDollBlockEntity {
    public VisionaryChenDollBlockEntity(BlockPos pos, BlockState state) {
        super(MaixrBlockEntities.VISIONARY_CHEN_DOLL.get(), pos, state);
    }

    @Override
    protected Item getProducedItem() {
        return MaixrMod.VISIONARY_CHEN_DOLL_ITEM.get();
    }
}
