package org.chatterjay.applied_forbidden.client.screen;

import com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import org.chatterjay.applied_forbidden.inventory.AutomatedForgeMenu;

/**
 * Extends FA's HephaestusForgeScreen with a resource cache info panel on the right.
 * Toggle visibility with a small button at the top-right of the screen.
 */
public class AutomatedForgeScreen extends HephaestusForgeScreen {

    private static final int PANEL_WIDTH = 100;
    private static final int PANEL_HEIGHT = 110;
    private static final int PANEL_COLOR = 0xC0101010;
    private static final int PANEL_BORDER = 0xFF444444;
    private static final int TEXT_COLOR = 0xFFCCCCCC;
    private static final int VALUE_COLOR = 0xFFFFFF55;
    private static final int TITLE_COLOR = 0xFFFFAA00;

    private boolean showRegenPanel = false;
    private Button toggleButton;

    public AutomatedForgeScreen(HephaestusForgeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    private AutomatedForgeMenu getForgeMenu() {
        return (AutomatedForgeMenu) this.menu;
    }

    @Override
    protected void init() {
        super.init();
        this.toggleButton = this.addRenderableWidget(
                Button.builder(Component.literal("♻"), btn -> showRegenPanel = !showRegenPanel)
                        .bounds(this.leftPos + this.imageWidth - 16, this.topPos + 4, 12, 12)
                        .build()
        );
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);

        if (!showRegenPanel) return;

        int panelX = this.leftPos + this.imageWidth + 4;
        int panelY = this.topPos + 20;

        // Panel background
        guiGraphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, PANEL_COLOR);
        guiGraphics.renderOutline(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, PANEL_BORDER);

        // Title
        guiGraphics.drawString(this.font,
                Component.translatable("gui.applied_forbidden.regen.title"),
                panelX + 4, panelY + 4, TITLE_COLOR, false);

        // Read cache data from the client-side block entity
        AutomatedForgeBlockEntity forge = getBlockEntity();
        if (forge == null) return;

        var cache = forge.getResourceCache();
        int maxCache = cache.getMaxPerResource();
        int returnTotal = (int) Math.min(cache.getRitualReturnTotal(), Integer.MAX_VALUE);

        // Cache levels for each essence type
        int y = panelY + 16;
        for (EssenceType type : EssenceType.values()) {
            int current = cache.get(type);
            String name = type.name().charAt(0) + type.name().substring(1).toLowerCase();
            String text = name + ": " + current + " / " + maxCache;
            guiGraphics.drawString(this.font, text, panelX + 4, y, TEXT_COLOR, false);
            // Simple progress bar
            int barWidth = PANEL_WIDTH - 12;
            int filled = maxCache > 0 ? (current * barWidth) / maxCache : 0;
            guiGraphics.fill(panelX + 4, y + 10, panelX + 4 + barWidth, y + 12, 0xFF333333);
            if (filled > 0) {
                guiGraphics.fill(panelX + 4, y + 10, panelX + 4 + filled, y + 12, 0xFF44AA44);
            }
            y += 16;
        }

        // Ritual return total
        guiGraphics.drawString(this.font,
                Component.translatable("gui.applied_forbidden.regen.return_total", returnTotal),
                panelX + 4, y + 2, VALUE_COLOR, false);
    }

    @Nullable
    private AutomatedForgeBlockEntity getBlockEntity() {
        Level level = Minecraft.getInstance().level;
        if (level == null) return null;
        var pos = getForgeMenu().getBlockPos();
        if (level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity be) {
            return be;
        }
        return null;
    }
}
