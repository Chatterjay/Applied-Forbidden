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
import com.stal111.forbidden_arcanus.common.block.ArcaneCrystalObeliskBlock;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.ActiveRitualData;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.RitualManager;
import com.stal111.forbidden_arcanus.common.block.properties.ObeliskPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.IItemHandler;
import net.valhelsia.valhelsia_core.api.common.block.entity.MenuCreationContext;
import org.chatterjay.applied_forbidden.api.ForgeEvents;
import org.chatterjay.applied_forbidden.api.IAppliedForge;
import org.chatterjay.applied_forbidden.api.IResourceCache;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesStorage;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity.MAIN_SLOT;

public class AutomatedForgeBlockEntity extends HephaestusForgeBlockEntity
        implements IInWorldGridNodeHost, IActionHost, ICraftingProvider, IStorageProvider, IAppliedForge {

    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    private static final int PEDESTAL_SCAN_RADIUS = 4;
    private static final int OBELISK_SCAN_RADIUS = 4;
    private static final Set<Direction> ALL_SIDES = Set.of(Direction.values());
    private static final TagKey<Block> PEDESTALS_TAG = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("forbidden_arcanus", "pedestals")
    );

    // AE2 grid
    @Nullable
    private IManagedGridNode managedGridNode;

    // Ritual state tracking for auto-output and auto-trigger
    private boolean wasRitualActive = false;

    // Time reduction accumulator (fractional extra ticks)
    private double timeReductionAccumulator = 0.0;

    // ---- Resource cache (Tier 5 ritual return) ----

    /** Cache of returned essences from rituals. */
    private final ResourceCache resourceCache = new ResourceCache();

    /** Essences actually consumed by the last ritual (after reduction). Used for ritual return. */
    private final int[] lastConsumedEssences = new int[4];

    // Reflection: accelerate ritual counter
    @Nullable
    private static final Field ACTIVE_RITUAL_DATA_FIELD;
    @Nullable
    private static final Field COUNTER_FIELD;
    @Nullable
    private static final Field DATA_CACHE_FIELD;
    private static boolean reflectionFailed = false;

    static {
        Field activeField = null;
        Field counterField = null;
        Field dataCacheField = null;
        try {
            activeField = RitualManager.class.getDeclaredField("activeRitualData");
            activeField.setAccessible(true);
            counterField = ActiveRitualData.class.getDeclaredField("counter");
            counterField.setAccessible(true);
            dataCacheField = HephaestusForgeBlockEntity.class.getDeclaredField("dataCache");
            dataCacheField.setAccessible(true);
        } catch (Exception e) {
            LOGGER.error("Failed to initialize reflection fields", e);
            reflectionFailed = true;
        }
        ACTIVE_RITUAL_DATA_FIELD = activeField;
        COUNTER_FIELD = counterField;
        DATA_CACHE_FIELD = dataCacheField;
    }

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
        return new AutomatedForgeMenu(id, getItemStackHandler(), getHephaestusForgeData(), context, getForgeLevel());
    }

    public ResourceCache getResourceCache() {
        return resourceCache;
    }

    // ------------------------------------------------------------------------
    // IAppliedForge
    // ------------------------------------------------------------------------

    @Override
    public int getForgeTier() {
        var level = getForgeLevel();
        return level != null ? level.ordinal() + 1 : 1;
    }

    @Override
    public int getEssence(EssenceType type) {
        return getEssenceManager().getStorage().getOrDefault(type, 0);
    }

    @Override
    public void setEssence(EssenceType type, int amount) {
        getEssenceManager().getStorage().put(type, Math.max(0, amount));
    }

    @Override
    public int getRitualProgress() {
        return getRitualProgressTicks();
    }

    @Override
    public boolean isRitualActive() {
        return getRitualManager().isRitualActive();
    }

    @Override
    public BlockPos getBlockPos() {
        return worldPosition;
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
            be.accelerateRitual();
            be.handleRitualAutoOutput();
            be.handleAutoTrigger();
            be.handleAutoExportCache();
        }
        be.scanPedestals();
        be.scanObelisks();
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
    // Time Reduction
    // ------------------------------------------------------------------------

    /**
     * Returns the ritual time multiplier for the current forge level.
     * 1.0 = normal speed, 0.5 = twice as fast.
     */
    public double getTimeMultiplier() {
        if (!Config.timeReductionEnabled) return 1.0;
        List<Double> multipliers = Config.timeReductionMultipliers;
        int level = getForgeLevel().ordinal(); // 0-based
        if (level < 0 || level >= multipliers.size()) return 1.0;
        return Math.max(0.01, multipliers.get(level)); // clamp to avoid division by zero
    }

    /**
     * Returns the essence consumption multiplier for the current forge level.
     * 1.0 = normal consumption, 0.75 = 25% reduction.
     */
    public double getConsumptionMultiplier() {
        if (!Config.consumptionReductionEnabled) return 1.0;
        if (getForgeLevel().ordinal() + 1 < Config.consumptionReductionApplyFromLevel) return 1.0;
        return 1.0 - Config.consumptionReductionRate;
    }

    /**
     * Accelerates the running ritual by advancing its internal counter.
     * Called every server tick after the parent's tick.
     */
    private void accelerateRitual() {
        if (!Config.timeReductionEnabled) return;
        if (reflectionFailed) return;
        if (!getRitualManager().isRitualActive()) {
            timeReductionAccumulator = 0.0;
            return;
        }

        double multiplier = getTimeMultiplier();
        if (multiplier >= 1.0) return;

        // How much extra to advance per tick vs FA's normal +1
        double extraPerTick = (1.0 / multiplier) - 1.0;
        timeReductionAccumulator += extraPerTick;
        int extraTicks = (int) timeReductionAccumulator;
        if (extraTicks <= 0) return;
        timeReductionAccumulator -= extraTicks;

        try {
            Object activeData = ACTIVE_RITUAL_DATA_FIELD.get(getRitualManager());
            if (activeData == null) return;
            int current = COUNTER_FIELD.getInt(activeData);
            COUNTER_FIELD.setInt(activeData, current + extraTicks);
        } catch (Exception e) {
            LOGGER.error("Failed to accelerate ritual at {}", worldPosition, e);
            reflectionFailed = true;
        }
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

        registerLevelServices();

        this.managedGridNode.create(level, worldPosition);
    }

    /**
     * Registers AE2 services that depend on the forge level.
     */
    private void registerLevelServices() {
        if (this.managedGridNode == null) return;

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
    // ICraftingProvider
    // ------------------------------------------------------------------------

    @Override
    public List<appeng.api.crafting.IPatternDetails> getAvailablePatterns() {
        return List.of();
    }

    @Override
    public int getPatternPriority() {
        return 0;
    }

    @Override
    public boolean pushPattern(appeng.api.crafting.IPatternDetails pattern, appeng.api.stacks.KeyCounter[] inputKeys) {
        return false;
    }

    @Override
    public boolean isBusy() {
        return false;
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
    // Level 2 — Auto-output ritual results to AE network
    // ------------------------------------------------------------------------

    private void handleRitualAutoOutput() {
        if (!hasAutoOutputCapability()) return;
        boolean isActive = getRitualManager().isRitualActive();
        if (wasRitualActive && !isActive) {
            // Fire RitualCompletedEvent
            ItemStack result = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
            NeoForge.EVENT_BUS.post(new ForgeEvents.RitualCompletedEvent(
                    worldPosition, getForgeTier(),
                    result.isEmpty() ? ItemStack.EMPTY : result.copy(),
                    lastConsumedEssences.clone()));

            pushResultToAE();
            handleRitualReturn();
        }
        wasRitualActive = isActive;
    }

    private void pushResultToAE() {
        if (this.managedGridNode == null) return;
        var node = this.managedGridNode.getNode();
        if (node == null || node.getGrid() == null) return;

        ItemStack result = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
        if (result.isEmpty()) return;

        var what = AEItemKey.of(result);
        if (what == null) return;

        int totalCount = result.getCount();
        long totalExtracted = 0;
        long remaining = totalCount;

        // 1. Try container above the forge first
        {
            BlockPos above = worldPosition.above();
            var handler = level.getCapability(Capabilities.ItemHandler.BLOCK, above, Direction.DOWN);
            if (handler != null) {
                ItemStack remainingStack = result.copyWithCount((int) remaining);
                for (int i = 0; i < handler.getSlots() && !remainingStack.isEmpty(); i++) {
                    remainingStack = handler.insertItem(i, remainingStack, false);
                }
                long taken = remaining - remainingStack.getCount();
                totalExtracted += taken;
                remaining = remainingStack.getCount();
            }
        }

        // 2. Send remaining to AE network
        if (remaining > 0) {
            var storage = node.getGrid().getService(IStorageService.class).getInventory();
            long inserted = storage.insert(what, remaining, Actionable.MODULATE, IActionSource.ofMachine(this));
            totalExtracted += inserted;
            remaining -= inserted;
        }

        if (totalExtracted > 0) {
            getItemStackHandler().extractItem(HephaestusForgeBlockEntity.MAIN_SLOT, (int) totalExtracted, false);
            LOGGER.debug("Auto-exported {}x {} (above: {}, AE: {})",
                    totalExtracted, what.getDisplayName().getString(),
                    totalExtracted - (totalCount - (int) remaining),
                    totalCount - (int) remaining);
        }
    }

    // ------------------------------------------------------------------------
    // Level 3 — Auto-trigger ritual when conditions are met
    // ------------------------------------------------------------------------

    private void handleAutoTrigger() {
        if (!hasAutoTriggerCapability()) return;
        if (!Config.autoTriggerEnabled) return;
        if (getRitualManager().isRitualActive()) return;

        var optionalRitual = getRitualManager().getValidRitual();
        if (optionalRitual.isEmpty()) return;

        if (!(this.level instanceof ServerLevel serverLevel)) return;
        ServerPlayer player = getNearestPlayer(serverLevel);
        if (player == null) return;

        Ritual ritual = optionalRitual.get().value();

        // Snapshot essences before for consumption reduction
        var storage = getEssenceManager().getStorage();
        EssencesDefinition before = snapshotEssences(storage);

        // Fire RitualStartingEvent — allow cancellation
        var startingEvent = new ForgeEvents.RitualStartingEvent(
                worldPosition, getForgeTier(), ritual, before);
        if (NeoForge.EVENT_BUS.post(startingEvent).isCanceled()) return;

        boolean started = getRitualManager().startRitual(player, storage);
        if (started) {
            applyConsumptionReduction(storage, before);
            LOGGER.debug("Auto-triggered ritual at {}", worldPosition);
        }
    }

    /**
     * Refunds a portion of consumed essences when consumption reduction is active.
     */
    private void applyConsumptionReduction(EssencesStorage storage, EssencesDefinition before) {
        double reductionMultiplier = getConsumptionMultiplier();

        EssencesDefinition after = snapshotEssences(storage);
        for (var type : EssenceType.values()) {
            int consumed = before.get(type) - after.get(type);
            if (consumed <= 0) continue;
            int idx = type.ordinal();
            if (reductionMultiplier < 1.0) {
                int reducedCost = Math.max(1, (int) Math.floor(consumed * reductionMultiplier));
                int refund = consumed - reducedCost;
                if (refund > 0) {
                    storage.put(type, after.get(type) + refund);
                }
                lastConsumedEssences[idx] = reducedCost;
            } else {
                lastConsumedEssences[idx] = consumed;
            }
        }
    }

    /**
     * Takes a snapshot of all four essence values.
     */
    private static EssencesDefinition snapshotEssences(com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesStorage storage) {
        return new EssencesDefinition(
                storage.getOrDefault(EssenceType.AUREAL, 0),
                storage.getOrDefault(EssenceType.SOULS, 0),
                storage.getOrDefault(EssenceType.BLOOD, 0),
                storage.getOrDefault(EssenceType.EXPERIENCE, 0)
        );
    }

    @Nullable
    private ServerPlayer getNearestPlayer(ServerLevel serverLevel) {
        ServerPlayer nearest = (ServerPlayer) serverLevel.getNearestPlayer(
                worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 10.0, false);
        if (nearest != null) return nearest;

        var players = serverLevel.getServer().getPlayerList().getPlayers();
        return players.isEmpty() ? null : players.iterator().next();
    }

    // ------------------------------------------------------------------------
    // Pedestal scanning
    // ------------------------------------------------------------------------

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
    // Obelisk scanning — acquire aureal essence from nearby obelisks
    // ------------------------------------------------------------------------

    private void scanObelisks() {
        if (this.level == null || this.level.isClientSide()) return;
        if (this.level.getGameTime() % 100 != 0) return;
        if (!Config.pedestalEnabled) return;

        var storage = getEssenceManager().getStorage();
        var maxEssences = getForgeLevel().getMaxEssences();
        if (storage.getOrDefault(EssenceType.AUREAL, 0) >= maxEssences.get(EssenceType.AUREAL)) return;

        BlockPos.betweenClosed(
                worldPosition.getX() - OBELISK_SCAN_RADIUS,
                worldPosition.getY() - OBELISK_SCAN_RADIUS,
                worldPosition.getZ() - OBELISK_SCAN_RADIUS,
                worldPosition.getX() + OBELISK_SCAN_RADIUS,
                worldPosition.getY() + OBELISK_SCAN_RADIUS,
                worldPosition.getZ() + OBELISK_SCAN_RADIUS
        ).forEach(pos -> {
            BlockState obeliskState = this.level.getBlockState(pos);
            if (obeliskState.getBlock() instanceof ArcaneCrystalObeliskBlock
                    && obeliskState.getValue(ArcaneCrystalObeliskBlock.PART) == ObeliskPart.LOWER) {
                getEssenceManager().increaseEssence(EssenceType.AUREAL, 1);
            }
        });
    }

    // ------------------------------------------------------------------------
    // Tier upgrade — in-world ritual upgrade
    // ------------------------------------------------------------------------

    private record ForgeUpgrade(String mainItemId, EssencesDefinition essenceCost) {
        Item getMainItem() {
            return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(mainItemId()));
        }
    }

    private static final Map<HephaestusForgeLevel, ForgeUpgrade> FORGE_UPGRADES = Map.of(
            HephaestusForgeLevel.ONE, new ForgeUpgrade(
                    "forbidden_arcanus:arcane_crystal_dust",
                    new EssencesDefinition(2000, 50, 8000, 500)),
            HephaestusForgeLevel.TWO, new ForgeUpgrade(
                    "forbidden_arcanus:dark_matter",
                    new EssencesDefinition(5000, 200, 12000, 2000)),
            HephaestusForgeLevel.THREE, new ForgeUpgrade(
                    "forbidden_arcanus:enchanted_soul",
                    new EssencesDefinition(10000, 500, 18000, 5000)),
            HephaestusForgeLevel.FOUR, new ForgeUpgrade(
                    "forbidden_arcanus:aquatic_dragon_scale",
                    new EssencesDefinition(25000, 1500, 30000, 10000))
    );

    public boolean tryUpgrade() {
        if (!Config.forgeEnabled) return false;
        if (!hasAEPower()) return false;

        HephaestusForgeLevel currentLevel = getForgeLevel();
        if (currentLevel == HephaestusForgeLevel.FIVE) return false;

        ForgeUpgrade upgrade = FORGE_UPGRADES.get(currentLevel);
        if (upgrade == null) return false;

        ItemStack mainSlot = getStack(HephaestusForgeBlockEntity.MAIN_SLOT);
        if (!mainSlot.is(upgrade.getMainItem())) return false;

        var storage = getEssenceManager().getStorage();
        int aureal = storage.getOrDefault(EssenceType.AUREAL, 0);
        int souls = storage.getOrDefault(EssenceType.SOULS, 0);
        int blood = storage.getOrDefault(EssenceType.BLOOD, 0);
        int exp = storage.getOrDefault(EssenceType.EXPERIENCE, 0);
        EssencesDefinition currentEssences = new EssencesDefinition(aureal, souls, blood, exp);
        if (!currentEssences.hasMoreThan(upgrade.essenceCost())) return false;

        // Fire ForgeUpgradeEvent — allow cancellation
        var upgradeEvent = new ForgeEvents.ForgeUpgradeEvent(
                worldPosition, currentLevel, upgrade.essenceCost(), mainSlot);
        if (NeoForge.EVENT_BUS.post(upgradeEvent).isCanceled()) return false;

        getItemStackHandler().extractItem(HephaestusForgeBlockEntity.MAIN_SLOT, 1, false);
        storage.reduce(upgrade.essenceCost());

        upgradeToNextTier();

        LOGGER.debug("Forge at {} upgraded from {} to next tier", worldPosition, currentLevel);
        return true;
    }

    private void upgradeToNextTier() {
        HephaestusForgeLevel current = getForgeLevel();
        HephaestusForgeLevel next = getNextLevel(current);
        if (next == null) return;

        AutomatedForgeBlock newBlock = getBlockForLevel(next);
        if (newBlock == null) return;

        CompoundTag savedData = saveWithoutMetadata(level.registryAccess());

        BlockState oldState = getBlockState();
        BlockState newState = newBlock.defaultBlockState()
                .setValue(AutomatedForgeBlock.POWERED, oldState.getValue(AutomatedForgeBlock.POWERED))
                .setValue(HephaestusForgeBlock.WATERLOGGED, oldState.getValue(HephaestusForgeBlock.WATERLOGGED))
                .setValue(HephaestusForgeBlock.ACTIVATED, oldState.getValue(HephaestusForgeBlock.ACTIVATED));

        level.setBlockAndUpdate(worldPosition, newState);

        if (level.getBlockEntity(worldPosition) instanceof AutomatedForgeBlockEntity newBE) {
            newBE.loadAdditional(savedData, level.registryAccess());
            newBE.setChanged();
        }

        destroyGridNode();
        if (level.getBlockEntity(worldPosition) instanceof AutomatedForgeBlockEntity newBE) {
            newBE.ensureGridNode();
        }
    }

    @Nullable
    private static HephaestusForgeLevel getNextLevel(HephaestusForgeLevel current) {
        return switch (current) {
            case ONE -> HephaestusForgeLevel.TWO;
            case TWO -> HephaestusForgeLevel.THREE;
            case THREE -> HephaestusForgeLevel.FOUR;
            case FOUR -> HephaestusForgeLevel.FIVE;
            default -> null;
        };
    }

    @Nullable
    private static AutomatedForgeBlock getBlockForLevel(HephaestusForgeLevel level) {
        return switch (level) {
            case ONE -> ModRegistry.AUTOMATED_FORGE.get();
            case TWO -> ModRegistry.AUTOMATED_FORGE_TIER_2.get();
            case THREE -> ModRegistry.AUTOMATED_FORGE_TIER_3.get();
            case FOUR -> ModRegistry.AUTOMATED_FORGE_TIER_4.get();
            case FIVE -> ModRegistry.AUTOMATED_FORGE_TIER_5.get();
            default -> null;
        };
    }

    /**
     * Returns the current ritual progress in ticks (counter value), or -1 if no ritual is active.
     * Uses the same reflection fields as accelerateRitual().
     */
    public int getRitualProgressTicks() {
        if (reflectionFailed) return -1;
        if (!getRitualManager().isRitualActive()) return -1;
        try {
            Object activeData = ACTIVE_RITUAL_DATA_FIELD.get(getRitualManager());
            if (activeData == null) return -1;
            return COUNTER_FIELD.getInt(activeData);
        } catch (Exception e) {
            reflectionFailed = true;
            return -1;
        }
    }

    // ------------------------------------------------------------------------
    // Resource Cache (Tier 5 ritual return)
    // ------------------------------------------------------------------------

    /**
     * Whether this forge level has ritual return capability (level 5).
     */
    public boolean hasRegenerationCapability() {
        return getForgeLevel() == HephaestusForgeLevel.FIVE && Config.regenerationEnabled;
    }

    /**
     * Called when a ritual finishes. Returns a portion of the actual consumed essences
     * (after any Tier 4 reduction) to the resource cache.
     */
    private void handleRitualReturn() {
        if (!hasRegenerationCapability()) return;

        boolean anyConsumed = false;
        for (int i = 0; i < 4; i++) {
            if (lastConsumedEssences[i] > 0) {
                anyConsumed = true;
                break;
            }
        }
        if (!anyConsumed) return;

        resourceCache.addRitualReturn(lastConsumedEssences);
        Arrays.fill(lastConsumedEssences, 0);
        setChanged();

        LOGGER.debug("Ritual return processed at {}", worldPosition);
    }

    /**
     * Auto-exports cached resources to the forge's essence storage, capped at the
     * forge level's maximum per essence type.
     */
    private void handleAutoExportCache() {
        if (!hasRegenerationCapability()) return;
        if (getRitualManager().isRitualActive()) return;

        var storage = getEssenceManager().getStorage();
        EssencesDefinition maxEssences = getForgeLevel().getMaxEssences();
        boolean anyExported = false;

        for (EssenceType type : EssenceType.values()) {
            int cached = resourceCache.get(type);
            if (cached <= 0) continue;
            int current = storage.getOrDefault(type, 0);
            int max = maxEssences.get(type);
            int canAdd = Math.min(cached, Math.max(0, max - current));
            if (canAdd <= 0) continue;
            resourceCache.take(type, canAdd);
            storage.put(type, current + canAdd);
            anyExported = true;
        }

        if (anyExported) {
            setChanged();
        }
    }

    // ------------------------------------------------------------------------
    // Serialization
    // ------------------------------------------------------------------------

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);

        // If data_cache was not saved (empty main slot at save time) but MAIN_SLOT
        // now has an item, update dataCache so it doesn't have stale EMPTY mainIngredient.
        ItemStack mainItem = getStack(MAIN_SLOT);
        if (!mainItem.isEmpty() && !tag.contains("data_cache") && DATA_CACHE_FIELD != null) {
            try {
                Object cache = DATA_CACHE_FIELD.get(this);
                if (cache != null) {
                    var getMain = cache.getClass().getMethod("mainIngredient");
                    if (getMain.invoke(cache) instanceof ItemStack mi && mi.isEmpty()) {
                        var setMain = cache.getClass().getMethod("setMainIngredient", ItemStack.class);
                        DATA_CACHE_FIELD.set(this, setMain.invoke(cache, mainItem));
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Failed to fix dataCache after load", e);
            }
        }

        ensureGridNode();
        if (this.managedGridNode != null) {
            this.managedGridNode.loadFromNBT(tag);
        }

        if (tag.contains("resource_cache", CompoundTag.TAG_COMPOUND)) {
            resourceCache.deserialize(tag.getCompound("resource_cache"), lookup);
        }
        resourceCache.syncConfig();
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        // Workaround: FA's ForgeDataCache CODEC uses ItemStack.CODEC which rejects
        // empty stacks (throws "Item must not be minecraft:air"). When MAIN_SLOT is
        // empty, onSlotChanged(4) set dataCache.mainIngredient to EMPTY, causing a
        // crash on save. Temporarily patch it with a dummy item to allow serialization.
        boolean needsFix = getStack(MAIN_SLOT).isEmpty()
                && DATA_CACHE_FIELD != null;
        Object originalCache = null;

        if (needsFix) {
            try {
                originalCache = DATA_CACHE_FIELD.get(this);
                if (originalCache != null) {
                    var setMain = originalCache.getClass().getMethod("setMainIngredient", ItemStack.class);
                    DATA_CACHE_FIELD.set(this, setMain.invoke(originalCache,
                            new ItemStack(net.minecraft.world.item.Items.STONE)));
                }
            } catch (Exception e) {
                needsFix = false;
                LOGGER.error("Failed to patch dataCache for save", e);
            }
        }

        super.saveAdditional(tag, lookup);

        if (needsFix) {
            // Remove the stale data_cache entry (contains the dummy stone, not real data)
            tag.remove("data_cache");
            try {
                DATA_CACHE_FIELD.set(this, originalCache);
            } catch (Exception e) {
                LOGGER.error("Failed to restore dataCache after save", e);
            }
        }

        if (this.managedGridNode != null) {
            this.managedGridNode.saveToNBT(tag);
        }

        tag.put("resource_cache", resourceCache.serialize(lookup));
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
