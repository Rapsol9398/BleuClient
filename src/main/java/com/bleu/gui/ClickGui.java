package com.bleu.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    public ClickGui(Module module) {
        super(Component.literal("BleuGui"));
        this.module = module;
    }
    private final Module module;

    private static final int HEADER_COLOR = 0xFF5865F2;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private static final int PANEL_WIDTH = 5;
    private static final int PANEL_GAP = 50;


    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            int x1 = 10 + i * (PANEL_WIDTH + PANEL_GAP);
            int y1 = 15;
            int x2 = x1 + PANEL_GAP;
            int y2 = y1 + 12;

            graphics.fill(x1, y1, x2, y2, HEADER_COLOR);
            drawText(graphics, categories[i].getDisplayName(), x1 +4, y1 +3);
            //graphics.text(font, categories[i].getDisplayName(), x1 + 4, y1 + 4, TEXT_COLOR);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    private void drawText(GuiGraphicsExtractor graphics, String text, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(0.80f, 0.80f);
        graphics.text(font, text, 0, 0, TEXT_COLOR);
        graphics.pose().popMatrix();
    }
}
