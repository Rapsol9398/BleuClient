package com.bleu.gui;

import com.bleu.BleuClient;
import com.bleu.settings.BooleanSetting;
import com.bleu.settings.ModeSetting;
import com.bleu.settings.NumbSetting;
import com.bleu.settings.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.bleu.modules.Module;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ClickGui extends Screen {
    public ClickGui(Module module) {
        super(Component.literal("BleuGui"));
        this.module = module;
    }

    private final Set<Module> expanded = new HashSet<>();
    private final Module module;

    private NumbSetting dragging;
    private int sliderStart;
    private int sliderWidth;

    private static final int HEADER_COLOR = 0xFF111184;
    private static final int TEXT_COLOR = 0xFFA6A6F4;

    private static final int MODULE_OFF = 0xFF323232;
    private static final int MODULE_ON = 0xFF2222E3;

    private static final int SETTING = 0xFF4E55B1;

    private static final int COLOR_TRUE = 0xFF2222E3;
    //private static final int COLOR_FALSE = 0xFF676C98;

    private static final int PANEL_GAP = 5;
    private static final int PANEL_WIDTH = 50;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            int x1 = 10 + i * (PANEL_GAP + PANEL_WIDTH);
            int y1 = 15;
            int x2 = x1 + PANEL_WIDTH;
            int y2 = y1 + 12;

            graphics.fill(x1, y1, x2, y2, HEADER_COLOR);
            drawText(graphics, categories[i].getDisplayName(), x1 + 4, y1 + 3);
            //graphics.text(font, categories[i].getDisplayName(), x1 + 4, y1 + 4, TEXT_COLOR);

            int moduleY = y2;
            int moduleHeight = 12;
            int settingHeight = 10;

            for (Module m : BleuClient.getModules().getModules()) {
                if (m.getCategory() != categories[i]) continue;

                if (m.isEnabled()) graphics.fill(x1, moduleY, x2, moduleY + moduleHeight, MODULE_ON);
                else graphics.fill(x1, moduleY, x2, moduleY + moduleHeight, MODULE_OFF);

                drawText(graphics, m.getName(), x1 + 4, moduleY + 3);
                moduleY += 12;
                int settingY = moduleY;
                if (expanded.contains(m)) {
                    for (Setting<?> s : m.getSettings()) {
                        switch (s) {
                            case BooleanSetting b -> {
                                if (b.getValue()) {
                                    graphics.fill(x1+1, settingY, x2-1, settingY + settingHeight, COLOR_TRUE);
                                    drawText(graphics, s.getName(), x1+2, settingY + 2);
                                } else {
                                    graphics.fill(x1+1, settingY, x2-1, settingY + settingHeight, SETTING);
                                    drawText(graphics, s.getName(), x1+2, settingY + 2);
                                }
                            }
                            case NumbSetting n -> {
                                float part = (n.getValue() - n.getMinValue()) / (n.getMaxValue() - n.getMinValue());
                                int filledPart = (int) (part * (x2 - x1 - 2));
                                graphics.fill(x1+1, settingY, x2-1, settingY + settingHeight, SETTING);
                                graphics.fill(x1+1, settingY, x1 + filledPart + 1, settingY + settingHeight, COLOR_TRUE);

                                drawText(graphics, s.getName() + ": " + String.format(Locale.ROOT, "%.1f", n.getValue()), x1+2, settingY + 2);
                            }
                            case ModeSetting mo -> {
                                graphics.fill(x1+1, settingY, x2-1, settingY + settingHeight, SETTING);
                                drawText(graphics, mo.getValue(), x1+2, settingY + 2);
                            }

                            default -> throw new IllegalStateException("Unexpected value: " + s);
                        }
                        settingY += settingHeight;
                        moduleY = settingY;
                    }
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            int x1 = 10 + i * (PANEL_GAP + PANEL_WIDTH);
            int y1 = 15;
            int x2 = x1 + PANEL_WIDTH;
            int y2 = y1 + 12;

            int moduleY = y2;
            int moduleHeight = 12;
            int settingHeight = 10;

            for (Module m : BleuClient.getModules().getModules()) {
                if (m.getCategory() != categories[i]) continue;
                boolean hit = event.x() >= x1 && event.x() <= x2 && event.y() >= moduleY && event.y() <= moduleY + moduleHeight;
                //toggle
                if (event.button() == 1 && hit) {
                    m.toggle();
                    return true;
                }
                //settings
                if (event.button() == 3 && hit) {
                    if (expanded.contains(m)) expanded.remove(m);
                    else expanded.add(m);
                    return true;
                }
                moduleY += 12;
                int settingY = moduleY;
                if (expanded.contains(m)) {
                    for (Setting<?> s : m.getSettings()) {
                        boolean hitSetting =
                                event.x() >= x1 &&
                                event.x() <= x2 &&
                                event.y() >= settingY &&
                                event.y() <= settingY + settingHeight;
                        switch (s) {
                            case BooleanSetting b -> {
                                if (hitSetting) {
                                    b.toggle();
                                    return true;
                                }
                            }
                            case NumbSetting n -> {
                                if (hitSetting){
                                    dragging = n;
                                    sliderStart = x1 +1;
                                    sliderWidth = x2 - x1 - 2;
                                    setSliderValue(n, event.x(), sliderStart, sliderWidth);
                                    return true;
                                }
                            }
                            case ModeSetting mo -> {
                                if (hitSetting) {
                                    mo.cycle();
                                    return true;
                                }
                            }
                            default -> throw new IllegalStateException("Unexpected value: " + s);
                        }
                        settingY += settingHeight;
                        moduleY = settingY;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            setSliderValue(dragging, event.x(), sliderStart, sliderWidth);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void removed() {
        module.setEnabled(false);
    }

    private void setSliderValue(NumbSetting n, double mouseX, int start, int width) {
        float part = (float) ((mouseX - start) / width);
        n.setValue(n.getMinValue() + part * (n.getMaxValue() - n.getMinValue()));
    }

    private void drawText(GuiGraphicsExtractor graphics, String text, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(0.80f, 0.80f);
        graphics.text(font, text, 0, 0, TEXT_COLOR);
        graphics.pose().popMatrix();
    }
}
