package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.network.ExpeditionBookPayload;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Pantalla sencilla del Cuaderno de Expedición. Muestra las familias conocidas
 * con su nivel, si está descubierta, si tiene sello y cuántas victorias hay.
 */
public class ExpeditionBookScreen extends Screen {
    private static final int LINE_HEIGHT = 12;
    private static final int PADDING = 24;
    private static final int TITLE_COLOR = 0xFFE0B24A;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int DIM_COLOR = 0xFF9A9A9A;

    private final List<ExpeditionBookPayload.Entry> entries;

    public ExpeditionBookScreen(List<ExpeditionBookPayload.Entry> entries) {
        super(Component.translatable("screen.dubaichocolate_craft.expedition_book.title"));
        this.entries = entries;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = PADDING;
        int top = PADDING;
        int right = this.width - PADDING;
        int bottom = Math.min(this.height - PADDING, top + 28 + Math.max(1, entries.size()) * (LINE_HEIGHT * 2 + 6));
        graphics.fill(left - 8, top - 8, right + 8, bottom + 8, 0xCC1E1510);
        graphics.drawString(this.font, this.title, left, top, TITLE_COLOR, false);

        int y = top + 20;
        if (entries.isEmpty()) {
            graphics.drawString(this.font, Component.translatable("screen.dubaichocolate_craft.expedition_book.empty"),
                    left, y, DIM_COLOR, false);
            return;
        }
        for (ExpeditionBookPayload.Entry entry : entries) {
            Component name = Component.translatable(entry.displayName());
            Component tier = Component.translatable("screen.dubaichocolate_craft.expedition_book.tier", entry.tier());
            graphics.drawString(this.font, name.copy().append(" (").append(tier).append(")"), left, y, TEXT_COLOR, false);
            y += LINE_HEIGHT;

            MutableComponent status;
            int color;
            if (!entry.discovered()) {
                status = Component.translatable("screen.dubaichocolate_craft.expedition_book.unknown");
                color = DIM_COLOR;
            } else if (entry.seal()) {
                status = Component.translatable("screen.dubaichocolate_craft.expedition_book.seal",
                        Component.translatable("item.dubaichocolate_craft.cacao_seal"), entry.completions());
                color = TITLE_COLOR;
            } else {
                status = Component.translatable("screen.dubaichocolate_craft.expedition_book.discovered");
                color = TEXT_COLOR;
            }
            graphics.drawString(this.font, status, left + 8, y, color, false);
            y += LINE_HEIGHT + 6;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
