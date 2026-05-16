package org.chatterjay.applied_forbidden;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.items.tools.powered.WirelessTerminalItem;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.*;

public class RitualAutoPlacer {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DELAY_TICKS = 4; // 0.2 seconds

    // Active placement tasks per player
    private static final Map<UUID, PlacementTask> ACTIVE_TASKS = new HashMap<>();

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) return;

        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        ItemStack heldItem = event.getItemStack();

        if (!heldItem.is(Items.STICK)) return;

        event.setCanceled(true);

        // Find wireless terminal
        ItemStack terminal = findWirelessTerminal(player);
        if (terminal.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.ritual_placer.no_terminal"), true);
            return;
        }

        // Get AE grid
        IGrid grid = getGridFromTerminal(terminal, level);
        if (grid == null) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.ritual_placer.no_grid"), true);
            return;
        }

        // Get structure blueprints
        List<StructureBlueprint> blueprints = StructureConfig.getStructures();
        if (blueprints.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.ritual_placer.no_rituals"), true);
            return;
        }

        // Filter blueprints to only those triggered by the clicked block
        String clickedBlockId = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();
        List<StructureBlueprint> matchingBlueprints = blueprints.stream()
                .filter(b -> b.trigger().contains(clickedBlockId))
                .toList();
        if (matchingBlueprints.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.ritual_placer.no_rituals"), true);
            return;
        }

        // Cancel any existing task for this player
        ACTIVE_TASKS.remove(player.getUUID());

        MEStorage storage = grid.getStorageService().getInventory();
        IActionSource actionSource = IActionSource.ofPlayer(player);

        // Build the full placement list
        List<PlacementEntry> entries = new ArrayList<>();
        for (StructureBlueprint blueprint : matchingBlueprints) {
            BlockPos anchor = blueprint.centerAnchor(pos);
            for (StructureBlueprint.PlacedBlock pb : blueprint.getNonAirBlocks()) {
                BlockPos targetPos = pb.worldPos(anchor);
                Block targetBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(pb.blockId()));
                if (targetBlock == null || targetBlock == Blocks.AIR) continue;

                BlockState existingState = level.getBlockState(targetPos);
                if (existingState.is(targetBlock)) continue;
                if (!existingState.isAir() && !existingState.canBeReplaced()) continue;

                entries.add(new PlacementEntry(targetPos.immutable(), targetBlock, pb.blockId()));
            }
        }

        if (entries.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.ritual_placer.summary", 0, 0), true);
            return;
        }

        int totalEntries = entries.size();
        player.displayClientMessage(
                Component.translatable("item.applied_forbidden.ritual_placer.structure_start", totalEntries), true);

        ACTIVE_TASKS.put(player.getUUID(), new PlacementTask(player.getUUID(), (ServerLevel) level, storage, actionSource, entries, totalEntries));
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE_TASKS.isEmpty()) return;

        Iterator<Map.Entry<UUID, PlacementTask>> it = ACTIVE_TASKS.entrySet().iterator();
        while (it.hasNext()) {
            PlacementTask task = it.next().getValue();
            task.tickCounter++;

            if (task.tickCounter >= DELAY_TICKS) {
                task.tickCounter = 0;
                if (!task.placeNext()) {
                    it.remove();
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // Placement task
    // ------------------------------------------------------------------------

    private record PlacementEntry(BlockPos pos, Block block, String blockId) {}

    private static class PlacementTask {
        final UUID playerUuid;
        final ServerLevel level;
        final MEStorage storage;
        final IActionSource actionSource;
        final List<PlacementEntry> entries;
        int index = 0;
        int tickCounter = 0;
        int placed = 0;
        int missing = 0;
        final int totalEntries;

        PlacementTask(UUID playerUuid, ServerLevel level, MEStorage storage, IActionSource actionSource,
                      List<PlacementEntry> entries, int totalEntries) {
            this.playerUuid = playerUuid;
            this.level = level;
            this.storage = storage;
            this.actionSource = actionSource;
            this.entries = entries;
            this.totalEntries = totalEntries;
        }

        /**
         * Places the next block. Returns true if there are more blocks to place.
         */
        boolean placeNext() {
            if (index >= entries.size()) {
                sendSummary();
                return false;
            }

            // Check player is still online
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerUuid);
            if (player == null) return false;

            PlacementEntry entry = entries.get(index);
            index++;

            // Re-check position
            BlockState existingState = level.getBlockState(entry.pos());
            if (existingState.is(entry.block())) {
                placed++; // Already correct, count as placed
                return index < entries.size();
            }
            if (!existingState.isAir() && !existingState.canBeReplaced()) {
                missing++; // Can't place here
                sendProgress(player);
                return index < entries.size();
            }

            // Try to extract from AE first, then player inventory
            ItemStack extracted = tryExtractBlock(entry.block(), player);
            if (extracted.isEmpty()) {
                missing++;
                player.displayClientMessage(
                        Component.translatable("item.applied_forbidden.ritual_placer.missing_block", entry.block().getName()), true);
                sendProgress(player);
                return index < entries.size();
            }

            // Place the block
            level.setBlock(entry.pos(), entry.block().defaultBlockState(), 3);
            placed++;

            // Sound: block place sound
            var soundType = entry.block().defaultBlockState().getSoundType();
            level.playSound(null, entry.pos(), soundType.getPlaceSound(), SoundSource.BLOCKS, 1.0f, 1.0f);

            // Particles: block break particles every ~4 blocks for a subtle construction effect
            if (index % 4 == 0) {
                level.levelEvent(2001, entry.pos(), Block.getId(entry.block().defaultBlockState()));
            }

            if (index >= entries.size()) {
                sendSummary();
                return false;
            }

            sendProgress(player);
            return true;
        }

        private void sendProgress(ServerPlayer player) {
            if (index % 10 == 0 || index == entries.size()) {
                player.displayClientMessage(
                        Component.translatable("item.applied_forbidden.ritual_placer.progress", placed, index, totalEntries), true);
            }
        }

        private void sendSummary() {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerUuid);
            if (player != null) {
                player.displayClientMessage(
                        Component.translatable("item.applied_forbidden.ritual_placer.summary", placed, missing), true);
            }
        }

        private ItemStack tryExtractBlock(Block block, ServerPlayer player) {
            // Creative mode: no consumption
            if (player.getAbilities().instabuild) {
                return new ItemStack(block.asItem(), 1);
            }

            var item = block.asItem();
            if (item == null || item == net.minecraft.world.item.Items.AIR) return ItemStack.EMPTY;

            AEItemKey key = AEItemKey.of(item);
            if (key == null) return ItemStack.EMPTY;

            // 1. Try AE2 network
            long extracted = storage.extract(key, 1, Actionable.MODULATE, actionSource);
            if (extracted > 0) {
                return key.toStack((int) extracted);
            }

            // 2. Fallback: try player inventory
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack slot = player.getInventory().getItem(i);
                if (slot.is(item)) {
                    ItemStack taken = slot.split(1);
                    player.getInventory().setChanged();
                    return taken;
                }
            }

            return ItemStack.EMPTY;
        }
    }

    // ------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------

    private static ItemStack findWirelessTerminal(Player player) {
        // Check main inventory + hotbar
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof WirelessTerminalItem) {
                return stack;
            }
        }
        // Check offhand
        ItemStack offhand = player.getInventory().offhand.get(0);
        if (offhand.getItem() instanceof WirelessTerminalItem) {
            return offhand;
        }
        // Check curios/accessory slots if Curios is loaded
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            try {
                ItemStack curiosStack = org.chatterjay.applied_forbidden.integration.CuriosHelper.findWirelessTerminal(player);
                if (!curiosStack.isEmpty()) return curiosStack;
            } catch (Exception e) {
                // Curios integration failed, ignore
            }
        }
        return ItemStack.EMPTY;
    }

    private static IGrid getGridFromTerminal(ItemStack terminal, Level level) {
        if (terminal.getItem() instanceof WirelessTerminalItem wti) {
            return wti.getLinkedGrid(terminal, level, msg -> LOGGER.debug("Grid link: {}", msg.getString()));
        }
        return null;
    }
}
