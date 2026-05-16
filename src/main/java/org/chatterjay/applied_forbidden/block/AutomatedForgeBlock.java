package org.chatterjay.applied_forbidden.block;

import org.chatterjay.applied_forbidden.Config;
import org.chatterjay.applied_forbidden.ModRegistry;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import com.mojang.logging.LogUtils;
import com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.stats.Stats;
import org.jetbrains.annotations.Nullable;

public class AutomatedForgeBlock extends HephaestusForgeBlock {

    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public AutomatedForgeBlock(HephaestusForgeLevel level, Properties properties) {
        super(level, properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(WATERLOGGED, false)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AutomatedForgeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        BlockEntityType<AutomatedForgeBlockEntity> type = (BlockEntityType<AutomatedForgeBlockEntity>) ModRegistry.AUTOMATED_FORGE_BE.get();
        if (blockEntityType != type) {
            return null;
        }
        return level.isClientSide()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<AutomatedForgeBlockEntity>) AutomatedForgeBlockEntity::clientTick
                : (BlockEntityTicker<T>) (BlockEntityTicker<AutomatedForgeBlockEntity>) AutomatedForgeBlockEntity::serverTick;
    }

    @Override
    public void updateState(BlockState state, Level level, BlockPos pos) {
        // Activate the forge when it has an AE2 network connection, instead of
        // requiring the FA multiblock structure (BASE_HEPHAESTUS_PATTERN).
        if (level.isClientSide()) return;
        if (level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be) {
            boolean hasPower = be.hasAEPower();
            boolean wasActivated = state.getValue(ACTIVATED);
            if (wasActivated != hasPower) {
                LOGGER.debug("updateState at {}: ACTIVATED {} -> {}", pos, wasActivated, hasPower);
                level.setBlockAndUpdate(pos, state.setValue(ACTIVATED, hasPower));
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        LOGGER.debug("useWithoutItem called at {} (client={})", pos, level.isClientSide());
        updateState(state, level, pos);
        BlockState currentState = level.getBlockState(pos);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be) {
            if (currentState.getValue(ACTIVATED)) {
                LOGGER.debug("Opening menu for AutomatedForgeBlockEntity at {}", pos);
                player.openMenu(be);
            } else if (!be.hasAEPower()) {
                player.displayClientMessage(
                        Component.translatable("block.applied_forbidden.automated_forge.no_network"), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        // When right-clicked with a ritual starter item, check forge upgrade first
        if (!level.isClientSide()
                && level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be
                && stack.get(ModDataComponents.RITUAL_STARTER) != null) {
            if (be.tryUpgrade()) {
                return ItemInteractionResult.SUCCESS;
            }
        }
        // Let FA's logic handle ritual starter detection — it calls updateState()
        // first, so our override will set ACTIVATED based on AE2 power.
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (newState.getBlock() instanceof AutomatedForgeBlock) {
            super.onRemove(state, level, pos, newState, isMoving);
            return;
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be) {
            be.destroyGridNode();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        ItemStack stack = super.getCloneItemStack(state, target, level, pos, player);
        if (level instanceof Level l && l.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be) {
            be.saveToItem(stack, l.registryAccess());
        }
        return stack;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be
                && !Config.preserveForgeData) {
            be.resetEssences();
        }
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005F);
        if (blockEntity instanceof AutomatedForgeBlockEntity be) {
            ItemStack dropStack = new ItemStack(this);
            be.saveToItem(dropStack, level.registryAccess());
            popResource(level, pos, dropStack);
        } else {
            dropResources(state, level, pos, blockEntity, player, tool);
        }
    }
}
