package org.chatterjay.applied_forbidden.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ForgeControllerBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.join(
            Shapes.box(4.0/16, 0, 4.0/16, 12.0/16, 2.0/16, 12.0/16),   // base
            Shapes.box(4.0/16, 5.0/16, 4.0/16, 12.0/16, 7.0/16, 12.0/16), // screen frame
            BooleanOp.OR
    );

    public ForgeControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
