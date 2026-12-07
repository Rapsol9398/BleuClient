package com.bleu.modules.combat;

import com.bleu.gui.Category;
import com.bleu.mixin.AbstractContainerScreenAccessor;
import com.bleu.modules.Module;
import com.bleu.settings.BooleanSetting;
import com.bleu.settings.NumbSetting;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;

public class Totem extends Module {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final int OFFHAND_BUTTON = 40;

    private final NumbSetting hotbarSlot = new NumbSetting("Hotbar slot", "Hotbar slot to keep a totem in (1-9)", 8f, 1f, 9f, 1f);
    private final BooleanSetting moveMouse = new BooleanSetting("Move the Mouse", "Smoothly moves the cursor onto a totem", true);
    private final NumbSetting cursorSpeed = new NumbSetting("Cursor speed", "How fast the cursor moves", 0.8f, 0.1f, 3f, 0.1f);

    private static Totem instance;

    private boolean invOpen = false;
    private Slot targetSlot = null;
    private double targetX = -1, targetY = -1;
    private boolean animating = false;
    private long lastFrameTime = System.nanoTime();

    public Totem() {
        super("Totem", "Refills your totem", InputConstants.UNKNOWN.getValue(), Category.COMBAT);
        instance = this;
        addSetting(hotbarSlot);
        addSetting(moveMouse);
        addSetting(cursorSpeed);

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof InventoryScreen) {
                ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, tickProgress) -> {
                    if (isEnabled() && animating) animateMouse();
                });
            }
        });
    }

    @Override
    public void onEnable() {
        reset();
    }

    @Override
    public void onDisable() {
        reset();
    }

    @Override
    public void onTick() {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !mc.isWindowActive()
                || !(mc.gui.screen() instanceof InventoryScreen screen)) {
            reset();
            return;
        }

        if (!invOpen) {
            invOpen = true;
            onInventoryOpen(screen);
        } else {
            updateTarget(screen);
        }

        Slot slot = ((AbstractContainerScreenAccessor) screen).bleu$getHoveredSlot();
        if (slot != null && slot.getItem().is(Items.TOTEM_OF_UNDYING) && mc.gameMode != null) {
            int containerId = screen.getMenu().containerId;

            if (!hasTotemInOffhand()) {
                mc.gameMode.handleContainerInput(containerId, slot.index, OFFHAND_BUTTON, ContainerInput.SWAP, player);
            }

            int hotbar = getHotbarIndex();
            if (!player.getInventory().getItem(hotbar).is(Items.TOTEM_OF_UNDYING)) {
                mc.gameMode.handleContainerInput(containerId, slot.index, hotbar, ContainerInput.SWAP, player);
            }
        }

        if (hasTotemInOffhand() && hasTotemInHotbar()) {
            targetSlot = null;
            animating = false;
            targetX = targetY = -1;
        }
    }

    private void reset() {
        invOpen = false;
        targetSlot = null;
        animating = false;
    }

    private void onInventoryOpen(InventoryScreen screen) {
        if (hasTotemInOffhand() && hasTotemInHotbar()) {
            targetSlot = null;
            return;
        }
        Slot best = findClosestTotemSlot(screen);
        if (best != null) {
            targetSlot = best;
            moveToSlot(best, screen);
        }
    }

    private void updateTarget(InventoryScreen screen) {
        if (hasTotemInOffhand() && hasTotemInHotbar()) {
            targetSlot = null;
            animating = false;
            return;
        }
        if (targetSlot == null || !targetSlot.getItem().is(Items.TOTEM_OF_UNDYING)) {
            Slot next = findClosestTotemSlot(screen);
            targetSlot = next;
            if (next != null) moveToSlot(next, screen);
        }
    }

    private Slot findClosestTotemSlot(InventoryScreen screen) {
        AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) screen;
        int left = acc.bleu$getLeftPos();
        int top = acc.bleu$getTopPos();
        double centerX = left + acc.bleu$getImageWidth() / 2.0;

        Slot best = null;
        double minDist = Double.MAX_VALUE;
        for (Slot s : screen.getMenu().slots) {
            if (s.container != mc.player.getInventory()) continue;
            if (s.getContainerSlot() >= 36) continue;
            if (!s.getItem().is(Items.TOTEM_OF_UNDYING)) continue;

            double dist = Math.hypot(left + s.x + 8 - centerX, s.y + 8);
            if (dist < minDist) {
                minDist = dist;
                best = s;
            }
        }
        return best;
    }

    private void moveToSlot(Slot slot, InventoryScreen screen) {
        if (!moveMouse.getValue()) return;

        AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) screen;
        Window window = mc.getWindow();
        double guiX = acc.bleu$getLeftPos() + slot.x + 8;
        double guiY = acc.bleu$getTopPos() + slot.y + 8;

        targetX = guiX * window.getScreenWidth() / window.getGuiScaledWidth();
        targetY = guiY * window.getScreenHeight() / window.getGuiScaledHeight();

        animating = true;
        lastFrameTime = System.nanoTime();
    }

    private void animateMouse() {
        if (!moveMouse.getValue() || targetSlot == null || !targetSlot.getItem().is(Items.TOTEM_OF_UNDYING)) {
            animating = false;
            return;
        }

        long now = System.nanoTime();
        double deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
        lastFrameTime = now;

        double[] pos = getMousePos();
        double dx = targetX - pos[0];
        double dy = targetY - pos[1];
        double dist = Math.hypot(dx, dy);

        if (dist < 1) {
            setMousePos(targetX, targetY);
            animating = false;
            return;
        }

        double pixelsPerSecond = 2000 * cursorSpeed.getValue();
        double step = Math.min(dist, pixelsPerSecond * deltaTime);
        setMousePos(pos[0] + dx / dist * step, pos[1] + dy / dist * step);
    }

    private static long windowHandle() {
        return mc.getWindow().handle();
    }

    public static double[] getMousePos() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer x = stack.mallocFloat(1);
            FloatBuffer y = stack.mallocFloat(1);
            SDLMouse.SDL_GetMouseState(x, y);
            return new double[]{x.get(0), y.get(0)};
        }
    }

    public static void setMousePos(double x, double y) {
        SDLMouse.SDL_WarpMouseInWindow(windowHandle(), (float) x, (float) y);
    }

    private int getHotbarIndex() {
        return Math.round(hotbarSlot.getValue()) - 1;
    }

    public static boolean hasTotemInOffhand() {
        return mc.player != null && mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
    }

    public static boolean hasTotemInHotbar() {
        if (mc.player == null || instance == null) return false;
        return mc.player.getInventory().getItem(instance.getHotbarIndex()).is(Items.TOTEM_OF_UNDYING);
    }

    public static Totem getInstance() {
        return instance;
    }
}
