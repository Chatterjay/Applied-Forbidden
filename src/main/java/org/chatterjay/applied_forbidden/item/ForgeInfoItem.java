package org.chatterjay.applied_forbidden.item;

import org.chatterjay.applied_forbidden.block.AutomatedForgeBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import org.chatterjay.applied_forbidden.block.entity.ResourceCache;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * When right-clicked on an Automated Forge, displays real-time forge stats
 * including time reduction and essence consumption reduction.
 */
public class ForgeInfoItem extends Item {

    private static final int DEFAULT_RITUAL_DURATION = 500; // FA default

    public ForgeInfoItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockPos pos = context.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof AutomatedForgeBlockEntity forge)) {
            context.getPlayer().displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.not_forge"), true);
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        if (player == null) return InteractionResult.SUCCESS;

        displayForgeInfo(player, forge);
        return InteractionResult.SUCCESS;
    }

    private void displayForgeInfo(Player player, AutomatedForgeBlockEntity forge) {
        var levelName = forge.getForgeLevel().name();
        player.displayClientMessage(Component.translatable("item.applied_forbidden.forge_info.level", levelName), false);

        // Time reduction
        double timeMult = forge.getTimeMultiplier();
        int originalTime = DEFAULT_RITUAL_DURATION;
        int actualTime = Math.max(1, (int) Math.floor(originalTime * timeMult));
        int speedPercent = (int) Math.round((1.0 - timeMult) * 100);

        player.displayClientMessage(
                Component.translatable("item.applied_forbidden.forge_info.time",
                        String.format("%.2f", timeMult), speedPercent, originalTime, actualTime),
                false);

        // Ritual progress in seconds
        int progressTicks = forge.getRitualProgressTicks();
        if (progressTicks >= 0) {
            int progressSeconds = progressTicks / 20;
            int totalSeconds = actualTime / 20;
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.progress", progressSeconds, totalSeconds),
                    false);
        } else {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.idle"),
                    false);
        }

        // Consumption reduction
        double consMult = forge.getConsumptionMultiplier();
        int consPercent = (int) Math.round((1.0 - consMult) * 100);
        if (consPercent > 0) {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.consumption", consPercent),
                    false);
        } else {
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.no_consumption"),
                    false);
        }

        // Resource cache (Tier 5 ritual return)
        if (forge.hasRegenerationCapability()) {
            ResourceCache cache = forge.getResourceCache();
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.regen_header"), false);
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.regen_cache",
                            cache.get(EssenceType.AUREAL),
                            cache.get(EssenceType.SOULS),
                            cache.get(EssenceType.BLOOD),
                            cache.get(EssenceType.EXPERIENCE)),
                    false);
            player.displayClientMessage(
                    Component.translatable("item.applied_forbidden.forge_info.regen_return_total",
                            cache.getRitualReturnTotal()),
                    false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.applied_forbidden.forge_info.tooltip"));
    }
}
