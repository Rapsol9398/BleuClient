package com.bleu.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Shadow
    protected float hurtDir;

    @Inject(method = "animateHurt", at = @At("RETURN"))
    private void bleu$oldDamageTilt(float yaw, CallbackInfo ci) {
        this.hurtDir = -10F;
    }
}
