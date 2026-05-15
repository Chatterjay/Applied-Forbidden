package org.chatterjay.applied_forbidden.block.entity;

import com.mojang.logging.LogUtils;
import org.chatterjay.applied_forbidden.Config;
import org.chatterjay.applied_forbidden.ModRegistry;
import org.chatterjay.applied_forbidden.block.AutomatedForgeBlock;
import org.chatterjay.applied_forbidden.inventory.AutomatedForgeMenu;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.config.Actionable;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageService;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.valhelsia.valhelsia_core.api.common.block.entity.MenuCreationContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class AutomatedForgeBlockEntity extends HephaestusForgeBlockEntity
        implements IInWorldGridNodeHost, IActionHost, ICraftingProvider, IStorageProvider {

    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    private static final int PEDESTAL_SCAN_RADIUS = 4;
    private static final Set<Direction> ALL_SIDES = Set.of(Direction.values());
    private static final TagKey<Block> PEDESTALS_TAG = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("forbidden_arcanus", "pedestals")
    );

    // AE2 grid
    @Nullable
    private IManagedGridNode managedGridNode;

    // Crafting queue
    private final Queue<CraftingJob> craftingQueue = new ArrayDeque<>();

    // Ritual state tracking for auto-output and auto-trigger
    private boolean wasRitualActive = false;

    public AutomatedForgeBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        LOGGER.debug("AutomatedForgeBlockEntity created at {}", pos);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModRegistry.AUTOMATED_FORGE_BE.get();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, MenuCreationContext<HephaestusForgeBlockEntity, IItemHandler> context) {
        LOGGER.debug("AutomatedForgeBlockEntity.createMenu called at {} with level={}", worldPosition, level);
        HephaestusForgeLevel forgeLevel = getForgeLevel();
        return new AutomatedForgeMenu(id, getItemStackHandler(), getHephaestusForgeData(), context, forgeLevel);
    }

    // ------------------------------------------------------------------------
    // Tick
    // ------------------------------------------------------------------------

    public static void clientTick(Level level, BlockPos pos, BlockState state, AutomatedForgeBlockEntity be) {
        HephaestusForgeBlockEntity.clientTick(level, pos, state, be);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutomatedForgeBlockEntity be) {
        HephaestusForgeBlockEntity.serverTick(level, pos, state, be);
        if (Config.forgeEnabled) {
            be.tickGridNode();
            be.tickCrafting();
            be.handleRitualAutoOutput();
            be.handleAutoTrigger();
        }
        be.scanPedestals();
    }

    // ------------------------------------------------------------------------
    // Forge level
    // ------------------------------------------------------------------------

    /**
     * Returns the current forge level from the block state.
     */
    public HephaestusForgeLevel getForgeLevel() {
        if (getBlockState().getBlock() instanceof HephaestusForgeBlock forgeBlock) {
            return forgeBlock.getLevel();
        }
        return HephaestusForgeLevel.ONE;
    }

    /**
     * Whether this forge level can connect to the AE2 grid (levels 1+).
     */
    public boolean hasGridCapability() {
        return true;
    }

    /**
     * Whether this forge level can auto-output ritual results to AE (level 2+).
     */
    public boolean hasAutoOutputCapability() {
        return getForgeLevel().ordinal() >= HephaestusForgeLevel.TWO.ordinal();
    }

    /**
     * Whether this forge level can auto-trigger rituals (level 3+).
     */
    public boolean hasAutoTriggerCapability() {
        return getForgeLevel().ordinal() >= HephaestusForgeLevel.THREE.ordinal();
    }

    /**
     * Whether this forge level exposes patterns to the AE2 network (level 4+).
     */
    public boolean hasPatternProviderCapability() {
        return getForgeLevel().ordinal() >= HephaestusForgeLevel.FOUR.ordinal();
    }

    /**
     * Whether this forge level can accept AE2 crafting patterns (level 5).
     */
    public boolean hasCraftingMachineCapability() {
        return getForgeLevel().ordinal() >= HephaestusForgeLevel.FIVE.ordinal();
    }

    /**
     * Whether the forge has AE2 power/channel — used to determine ACTIVATED state.
     */
    public boolean hasAEPower() {
        if (this.managedGridNode == null) return false;
        return this.managedGridNode.isActive();
    }

    /**
     * Resets forge essences to zero (used when preserve_forge_data is disabled).
     */
    public void resetEssences() {
        setEssences(new EssencesDefinition(0, 0, 0, 0));
    }

    // ------------------------------------------------------------------------
    // AE2 grid
    // ------------------------------------------------------------------------

    private void ensureGridNode() {
        if (this.managedGridNode != null) return;
        if (this.level == null || this.level.isClientSide()) return;

        this.managedGridNode = GridHelper.createManagedNode(this, new IGridNodeListener<AutomatedForgeBlockEntity>() {
            @Override
            public void onSaveChanges(AutomatedForgeBlockEntity host, IGridNode node) {
                host.setChanged();
            }

            @Override
            public void onGridChanged(AutomatedForgeBlockEntity host, IGridNode node) {
            }
        })
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setExposedOnSides(ALL_SIDES)
                .setInWorldNode(true)
                .setIdlePowerUsage(Config.forgeChannelUsage)
                .setTagName("forge");

        // Register services based on forge level
        registerLevelServices();

        this.managedGridNode.create(level, worldPosition);
    }

    /**
     * Registers AE2 services that depend on the forge level.
     * Called when the node is created and re-checked on level changes.
     */
    private void registerLevelServices() {
        if (this.managedGridNode == null) return;

        // ICraftingProvider is always added; getAvailablePatterns() returns
        // empty unless hasPatternProviderCapability(), so it's a no-op at low levels.
        this.managedGridNode.addService(ICraftingProvider.class, this);
        this.managedGridNode.addService(IStorageProvider.class, this);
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

        boolean wasPowered = this.getBlockState().getValue(AutomatedForgeBlock.POWERED);
        boolean isPowered = this.managedGridNode.isActive();

        if (wasPowered != isPowered) {
            this.level.setBlockAndUpdate(
                    this.getBlockPos(),
                    this.getBlockState().setValue(AutomatedForgeBlock.POWERED, isPowered)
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

    @Override
    public IGridNode getActionableNode() {
        ensureGridNode();
        return this.managedGridNode != null ? this.managedGridNode.getNode() : null;
    }

    // ------------------------------------------------------------------------
    // Crafting / ICraftingProvider
    // ------------------------------------------------------------------------

    /**
     * Defines which sides accept incoming materials from AE2.
     */
    public boolean isPushDirection(Direction direction) {
        return direction != Direction.UP; // accept from all sides except top
    }

    @Override
    public List<appeng.api.crafting.IPatternDetails> getAvailablePatterns() {
        if (!hasPatternProviderCapability()) {
            return List.of();
        }
        // TODO: integrate with FA ritual system to return actual patterns
        return List.of();
    }

    @Override
    public int getPatternPriority() {
        return 0;
    }

    @Override
    public boolean pushPattern(appeng.api.crafting.IPatternDetails pattern, KeyCounter[] inputKeys) {
        if (!hasCraftingMachineCapability()) {
            return false;
        }
        if (isBusy()) {
            return false;
        }
        return craftingQueue.offer(new CraftingJob(pattern, inputKeys));
    }

    @Override
    public boolean isBusy() {
        return craftingQueue.size() >= Config.craftingQueueMax;
    }

    @Override
    public Set<AEKey> getEmitableItems() {
        return Set.of();
    }

    // ------------------------------------------------------------------------
    // IStorageProvider — expose forge main slot to ME network
    // ------------------------------------------------------------------------

    @Override
    public void mountInventories(IStorageMounts mounts) {
        mounts.mount(new MEStorage() {
            @Override
            public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
                if (!getStack(HephaestusForgeBlockEntity.MAIN_SLOT).isEmpty()) return 0;
                if (!(what instanceof AEItemKey itemKey)) return 0;
                var stack = itemKey.toStack((int) Math.min(amount, 1));
                var result = getItemStackHandler().insertItem(HephaestusForgeBlockEntity.MAIN_SLOT, stack, mode == Actionable.SIMULATE);
                long inserted = stack.getCount() - result.getCount();
                if (inserted > 0 && mode == Actionable.MODULATE && managedGridNode != null) {
                    IStorageProvider.requestUpdate(managedGridNode);
                }
                return inserted;
            }

            @Override
            public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
                ItemStack stack = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
                if (stack.isEmpty() || !(what instanceof AEItemKey itemKey) || !itemKey.matches(stack)) return 0;
                long extracted = Math.min(amount, stack.getCount());
                if (mode == Actionable.MODULATE) {
                    getItemStackHandler().extractItem(HephaestusForgeBlockEntity.MAIN_SLOT, (int) extracted, mode == Actionable.SIMULATE);
                    setChanged();
                    if (managedGridNode != null) {
                        IStorageProvider.requestUpdate(managedGridNode);
                    }
                }
                return extracted;
            }

            @Override
            public void getAvailableStacks(KeyCounter out) {
                ItemStack stack = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
                if (!stack.isEmpty()) {
                    out.add(AEItemKey.of(stack), stack.getCount());
                }
            }

            @Override
            public Component getDescription() {
                return Component.translatable("block.applied_forbidden.automated_forge");
            }
        }, 100);
    }

    // ------------------------------------------------------------------------
    // Crafting tick
    // ------------------------------------------------------------------------

    private void tickCrafting() {
        if (craftingQueue.isEmpty()) return;
        if (!hasCraftingMachineCapability()) {
            craftingQueue.clear();
            return;
        }

        CraftingJob job = craftingQueue.peek();
        if (job == null) return;

        // TODO: process inputs and start the ritual
        // For now, drain the queue on each tick (placeholder behavior)
        craftingQueue.poll();

        if (managedGridNode != null) {
            ICraftingProvider.requestUpdate(managedGridNode);
        }
    }

    // ------------------------------------------------------------------------
    // Level 2 — Auto-output ritual results to AE network
    // ------------------------------------------------------------------------

    /**
     * Detects when a ritual completes and pushes the result to the AE network.
     * The parent's serverTick calls RitualManager.tick() which places the result
     * in MAIN_SLOT (slot 4) via lambda$serverTick$4.
     */
    private void handleRitualAutoOutput() {
        if (!hasAutoOutputCapability()) return; // level 2+
        boolean isActive = getRitualManager().isRitualActive();
        if (wasRitualActive && !isActive) {
            pushResultToAE();
        }
        wasRitualActive = isActive;
    }

    /**
     * Pushes the ritual result from MAIN_SLOT into the ME network.
     * If the network is full or unavailable, the item stays in the slot.
     */
    private void pushResultToAE() {
        if (this.managedGridNode == null) return;
        var node = this.managedGridNode.getNode();
        if (node == null || node.getGrid() == null) return;

        ItemStack result = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
        if (result.isEmpty()) return;

        var storage = node.getGrid().getService(IStorageService.class).getInventory();
        var what = AEItemKey.of(result);
        if (what == null) return;

        long inserted = storage.insert(what, result.getCount(), Actionable.MODULATE, IActionSource.ofMachine(this));
        if (inserted > 0) {
            getItemStackHandler().extractItem(HephaestusForgeBlockEntity.MAIN_SLOT, (int) inserted, false);
            LOGGER.debug("Auto-exported {}x {} to AE network", inserted, what.getDisplayName().getString());
        }
    }

    // ------------------------------------------------------------------------
    // Level 3 — Auto-trigger ritual when conditions are met
    // ------------------------------------------------------------------------

    /**
     * Automatically starts a valid ritual when the forge has the required
     * materials and essences, without requiring a hammer hit.
     */
    private void handleAutoTrigger() {
        if (!hasAutoTriggerCapability()) return; // level 3+
        if (!Config.autoTriggerEnabled) return;
        if (getRitualManager().isRitualActive()) return;

        var validRitual = getRitualManager().getValidRitual();
        if (validRitual.isEmpty()) return;

        // Need a ServerPlayer reference for FA's startRitual (used for UUID tracking)
        if (!(this.level instanceof ServerLevel serverLevel)) return;
        ServerPlayer player = getNearestPlayer(serverLevel);
        if (player == null) return;

        boolean started = getRitualManager().startRitual(player, getEssenceManager().getStorage());
        if (started) {
            LOGGER.debug("Auto-triggered ritual at {}", worldPosition);
        }
    }

    /**
     * Finds the nearest player to the forge, or any online player as fallback.
     */
    @Nullable
    private ServerPlayer getNearestPlayer(ServerLevel serverLevel) {
        ServerPlayer nearest = (ServerPlayer) serverLevel.getNearestPlayer(
                worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 10.0, false);
        if (nearest != null) return nearest;

        // Fallback: any online player on the server
        var players = serverLevel.getServer().getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.iterator().next();
    }

    // ------------------------------------------------------------------------
    // Pedestal scanning — bypasses FA's POI-based forge detection
    // ------------------------------------------------------------------------

    /**
     * Scans for nearby pedestals (blocks in the forbidden_arcanus:pedestals tag)
     * and updates the forge data cache with their items. This replaces FA's
     * POI-based system that doesn't include our forge block.
     */
    private void scanPedestals() {
        if (this.level == null || this.level.isClientSide()) return;
        if (this.level.getGameTime() % Config.pedestalScanInterval != 0) return;
        if (!Config.pedestalEnabled) return;

        BlockPos.betweenClosed(
                worldPosition.getX() - PEDESTAL_SCAN_RADIUS,
                worldPosition.getY() - PEDESTAL_SCAN_RADIUS,
                worldPosition.getZ() - PEDESTAL_SCAN_RADIUS,
                worldPosition.getX() + PEDESTAL_SCAN_RADIUS,
                worldPosition.getY() + PEDESTAL_SCAN_RADIUS,
                worldPosition.getZ() + PEDESTAL_SCAN_RADIUS
        ).forEach(pos -> {
            BlockState pedestalState = this.level.getBlockState(pos);
            if (pedestalState.is(PEDESTALS_TAG)) {
                ItemStack stack = ItemStack.EMPTY;
                if (this.level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal) {
                    stack = pedestal.getStack();
                }
                updatePedestalStack(pos.immutable(), stack);
            }
        });
    }

    // ------------------------------------------------------------------------
    // Serialization
    // ------------------------------------------------------------------------

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);

        ensureGridNode();
        if (this.managedGridNode != null) {
            this.managedGridNode.loadFromNBT(tag);
        }

        // Load crafting queue
        craftingQueue.clear();
        // TODO: deserialize queue from NBT
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);

        if (this.managedGridNode != null) {
            this.managedGridNode.saveToNBT(tag);
        }

        // TODO: serialize crafting queue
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
