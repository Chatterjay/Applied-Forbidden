package org.chatterjay.applied_forbidden.block.entity;

import org.chatterjay.applied_forbidden.Config;
import org.chatterjay.applied_forbidden.ModRegistry;
import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.pedestal.effect.PedestalEffectTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import org.chatterjay.applied_forbidden.api.ForgeEvents;
import org.chatterjay.applied_forbidden.api.IAppliedPedestal;
import org.jetbrains.annotations.Nullable;
import java.util.Set;

public class AutomatedPedestalBlockEntity extends PedestalBlockEntity implements IInWorldGridNodeHost, IAEPowerStorage, IStorageProvider, IAppliedPedestal {

    private static final double MAX_POWER = 10000.0;
    private static final Set<Direction> EXPOSED_SIDES = Set.of(
            Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    );

    // AE2 grid
    @Nullable
    private IManagedGridNode managedGridNode;

    // AE2 power
    private double currentPower = 0.0;

    public AutomatedPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModRegistry.AUTOMATED_PEDESTAL_BE.get();
    }

    // ------------------------------------------------------------------------
    // IAppliedPedestal
    // ------------------------------------------------------------------------

    @Override
    public ItemStack getStoredItem() {
        return getStack();
    }

    @Override
    public boolean hasItem() {
        return hasStack();
    }

    @Override
    public double getAEPower() {
        return this.currentPower;
    }

    // ------------------------------------------------------------------------
    // Pedestal item change detection
    // ------------------------------------------------------------------------

    @Override
    public void setStack(ItemStack stack, @Nullable Player player, PedestalEffectTrigger trigger) {
        ItemStack oldStack = getStack().copy();
        super.setStack(stack, player, trigger);
        if (!ItemStack.matches(oldStack, getStack())) {
            var source = player != null
                    ? ForgeEvents.PedestalItemChangedEvent.ChangeSource.PLAYER
                    : ForgeEvents.PedestalItemChangedEvent.ChangeSource.AE2;
            NeoForge.EVENT_BUS.post(new ForgeEvents.PedestalItemChangedEvent(
                    worldPosition, oldStack, getStack().copy(), source));
        }
    }

    @Override
    public void clearStack(@Nullable Player player, PedestalEffectTrigger trigger) {
        ItemStack oldStack = getStack().copy();
        super.clearStack(player, trigger);
        if (!oldStack.isEmpty() && getStack().isEmpty()) {
            var source = player != null
                    ? ForgeEvents.PedestalItemChangedEvent.ChangeSource.PLAYER
                    : ForgeEvents.PedestalItemChangedEvent.ChangeSource.AE2;
            NeoForge.EVENT_BUS.post(new ForgeEvents.PedestalItemChangedEvent(
                    worldPosition, oldStack, ItemStack.EMPTY, source));
        }
    }

    // ------------------------------------------------------------------------
    // Pedestal logic
    // ------------------------------------------------------------------------

    public static void clientTick(Level level, BlockPos pos, BlockState state, AutomatedPedestalBlockEntity be) {
        PedestalBlockEntity.clientTick(level, pos, state, be);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutomatedPedestalBlockEntity be) {
        PedestalBlockEntity.serverTick(level, pos, state, be);
        be.tickGridNode();
    }

    // ------------------------------------------------------------------------
    // AE2 grid
    // ------------------------------------------------------------------------

    private void ensureGridNode() {
        if (this.managedGridNode != null) return;
        if (this.level == null || this.level.isClientSide()) return;
        if (!Config.pedestalEnabled) return;

        this.managedGridNode = GridHelper.createManagedNode(this, new IGridNodeListener<AutomatedPedestalBlockEntity>() {
            @Override
            public void onSaveChanges(AutomatedPedestalBlockEntity host, IGridNode node) {
            }

            @Override
            public void onGridChanged(AutomatedPedestalBlockEntity host, IGridNode node) {
            }
        })
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setExposedOnSides(EXPOSED_SIDES)
                .setInWorldNode(true)
                .setIdlePowerUsage(Config.channelUsage)
                .setTagName("pedestal");
        this.managedGridNode.addService(IStorageProvider.class, this);
        this.managedGridNode.addService(IAEPowerStorage.class, this);
        this.managedGridNode.create(level, worldPosition);
    }

    private void tickGridNode() {
        ensureGridNode();
        if (this.managedGridNode == null) return;

        // Reconnect orphaned nodes (node exists but lost its grid)
        var node = this.managedGridNode.getNode();
        if (node != null && node.getGrid() == null) {
            this.managedGridNode.destroy();
            this.managedGridNode = null;
            ensureGridNode();
            if (this.managedGridNode == null) return;
        }

        boolean wasPowered = this.getBlockState().getValue(AutomatedPedestalBlock.POWERED);
        boolean isPowered = this.managedGridNode.isActive();

        if (wasPowered != isPowered) {
            this.level.setBlockAndUpdate(
                    this.getBlockPos(),
                    this.getBlockState().setValue(AutomatedPedestalBlock.POWERED, isPowered)
            );
        }
    }

    public void destroyGridNode() {
        if (this.managedGridNode != null) {
            this.managedGridNode.destroy();
            this.managedGridNode = null;
        }
    }

    @Nullable
    @Override
    public IGridNode getGridNode(@Nullable Direction direction) {
        ensureGridNode();
        return this.managedGridNode != null ? this.managedGridNode.getNode() : null;
    }

    @Override
    public AECableType getCableConnectionType(@Nullable Direction direction) {
        return AECableType.GLASS;
    }

    // ------------------------------------------------------------------------
    // AE2 power storage
    // ------------------------------------------------------------------------

    @Override
    public double getAECurrentPower() {
        return this.currentPower;
    }

    @Override
    public double getAEMaxPower() {
        return MAX_POWER;
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Override
    public AccessRestriction getPowerFlow() {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double injectAEPower(double amt, Actionable mode) {
        double toAdd = Math.min(amt, MAX_POWER - this.currentPower);
        if (mode == Actionable.MODULATE) {
            this.currentPower += toAdd;
        }
        return amt - toAdd;
    }

    @Override
    public double extractAEPower(double amt, Actionable mode, PowerMultiplier multiplier) {
        double toExtract = Math.min(amt, this.currentPower);
        if (mode == Actionable.MODULATE) {
            this.currentPower -= toExtract;
        }
        return toExtract;
    }

    @Override
    public int getPriority() {
        return 0;
    }

    // ------------------------------------------------------------------------
    // IStorageProvider — expose pedestal inventory to the ME network
    // ------------------------------------------------------------------------

    @Override
    public void mountInventories(IStorageMounts mounts) {
        mounts.mount(new MEStorage() {
            @Override
            public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
                if (getStack().isEmpty() && what instanceof AEItemKey itemKey) {
                    long inserted = Math.min(amount, 1);
                    if (mode == Actionable.MODULATE) {
                        setStack(itemKey.toStack((int) inserted), null, PedestalEffectTrigger.LOAD);
                        if (managedGridNode != null) {
                            IStorageProvider.requestUpdate(managedGridNode);
                        }
                    }
                    return inserted;
                }
                return 0;
            }

            @Override
            public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
                if (!getStack().isEmpty() && what instanceof AEItemKey itemKey && itemKey.matches(getStack())) {
                    long extracted = Math.min(amount, getStack().getCount());
                    if (mode == Actionable.MODULATE) {
                        setItemHeightTarget(120);
                        clearStack(null, PedestalEffectTrigger.LOAD);
                        if (managedGridNode != null) {
                            IStorageProvider.requestUpdate(managedGridNode);
                        }
                    }
                    return extracted;
                }
                return 0;
            }

            @Override
            public void getAvailableStacks(KeyCounter out) {
                if (!getStack().isEmpty()) {
                    out.add(AEItemKey.of(getStack()), getStack().getCount());
                }
            }

            @Override
            public Component getDescription() {
                return Component.translatable("block.applied_forbidden.automated_pedestal");
            }
        }, 0);
    }

    // ------------------------------------------------------------------------
    // Serialization
    // ------------------------------------------------------------------------

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);

        this.currentPower = tag.getDouble("AEPower");

        ensureGridNode();
        if (this.managedGridNode != null) {
            this.managedGridNode.loadFromNBT(tag);
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);

        tag.putDouble("AEPower", this.currentPower);

        if (this.managedGridNode != null) {
            this.managedGridNode.saveToNBT(tag);
        }
    }

    // ------------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------------

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.destroyGridNode();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.destroyGridNode();
    }
}
