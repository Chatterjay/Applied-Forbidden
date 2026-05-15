package org.chatterjay.applied_forbidden.block;

import com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DebugFillBlock extends Block {

    private static final int SCAN_RADIUS = 3; // 6x6x6 total

    public DebugFillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        int count = 0;
        for (BlockPos scanPos : BlockPos.betweenClosed(
                pos.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS),
                pos.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS))) {
            BlockState scanState = level.getBlockState(scanPos);
            if (scanState.getBlock() instanceof HephaestusForgeBlock forgeBlock
                    && level.getBlockEntity(scanPos) instanceof HephaestusForgeBlockEntity forgeBE) {
                HephaestusForgeLevel forgeLevel = forgeBlock.getLevel();
                forgeBE.setEssences(forgeLevel.getMaxEssences());
                count++;
            }
        }

        player.displayClientMessage(
                Component.literal(String.format("§a[Dev] Filled %d forge(s) within 6x6x6 area", count)),
                true
        );
        return InteractionResult.SUCCESS;
    }
}
