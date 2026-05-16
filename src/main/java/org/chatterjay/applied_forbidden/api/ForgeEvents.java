package org.chatterjay.applied_forbidden.api;

import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge events fired by Applied Forbidden machines.
 * Subscribe to {@link net.neoforged.neoforge.common.NeoForge#EVENT_BUS}.
 */
public final class ForgeEvents {

    private ForgeEvents() {}

    // ========================================================================
    // Forge events
    // ========================================================================

    /** Fired before a forge ritual starts. Cancel to prevent the ritual. */
    public static class RitualStartingEvent extends Event implements ICancellableEvent {
        private final BlockPos pos;
        private final int forgeLevel;
        private final Ritual ritual;
        private final EssencesDefinition currentEssences;

        public RitualStartingEvent(BlockPos pos, int forgeLevel, Ritual ritual, EssencesDefinition currentEssences) {
            this.pos = pos;
            this.forgeLevel = forgeLevel;
            this.ritual = ritual;
            this.currentEssences = currentEssences;
        }

        public BlockPos getPos() { return pos; }
        public int getForgeLevel() { return forgeLevel; }
        public Ritual getRitual() { return ritual; }
        public EssencesDefinition getCurrentEssences() { return currentEssences; }
    }

    /** Fired after a forge ritual completes. */
    public static class RitualCompletedEvent extends Event {
        private final BlockPos pos;
        private final int forgeLevel;
        @Nullable
        private final ItemStack result;
        private final int[] consumedEssences;

        public RitualCompletedEvent(BlockPos pos, int forgeLevel, @Nullable ItemStack result, int[] consumedEssences) {
            this.pos = pos;
            this.forgeLevel = forgeLevel;
            this.result = result;
            this.consumedEssences = consumedEssences;
        }

        public BlockPos getPos() { return pos; }
        public int getForgeLevel() { return forgeLevel; }
        @Nullable
        public ItemStack getResult() { return result; }
        /** Aureal, Souls, Blood, Experience consumed. */
        public int[] getConsumedEssences() { return consumedEssences; }
    }

    /** Fired before a forge tier upgrade. Cancel to prevent. */
    public static class ForgeUpgradeEvent extends Event implements ICancellableEvent {
        private final BlockPos pos;
        private final HephaestusForgeLevel currentLevel;
        private final EssencesDefinition cost;
        private final ItemStack upgradeItem;

        public ForgeUpgradeEvent(BlockPos pos, HephaestusForgeLevel currentLevel, EssencesDefinition cost, ItemStack upgradeItem) {
            this.pos = pos;
            this.currentLevel = currentLevel;
            this.cost = cost;
            this.upgradeItem = upgradeItem;
        }

        public BlockPos getPos() { return pos; }
        public HephaestusForgeLevel getCurrentLevel() { return currentLevel; }
        public int getCurrentTier() { return currentLevel.ordinal() + 1; }
        public EssencesDefinition getCost() { return cost; }
        public ItemStack getUpgradeItem() { return upgradeItem; }
    }

    // ========================================================================
    // Pedestal events
    // ========================================================================

    /** Fired when an automated pedestal's item changes. */
    public static class PedestalItemChangedEvent extends Event {
        private final BlockPos pos;
        private final ItemStack oldItem;
        private final ItemStack newItem;
        private final ChangeSource source;

        public PedestalItemChangedEvent(BlockPos pos, ItemStack oldItem, ItemStack newItem, ChangeSource source) {
            this.pos = pos;
            this.oldItem = oldItem;
            this.newItem = newItem;
            this.source = source;
        }

        public BlockPos getPos() { return pos; }
        public ItemStack getOldItem() { return oldItem; }
        public ItemStack getNewItem() { return newItem; }
        public ChangeSource getSource() { return source; }

        public enum ChangeSource { AE2, PLAYER }
    }
}
