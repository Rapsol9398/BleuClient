package com.bleu.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("hoveredSlot")
	Slot bleu$getHoveredSlot();

	@Accessor("leftPos")
	int bleu$getLeftPos();

	@Accessor("topPos")
	int bleu$getTopPos();

	@Accessor("imageWidth")
	int bleu$getImageWidth();
}
