package com.bleu.modules.combat;

import com.bleu.gui.Category;
import com.bleu.modules.Module;
import com.bleu.settings.BooleanSetting;
import com.bleu.settings.NumbSetting;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class Crystal extends Module {
    NumbSetting attackDelay = new NumbSetting("attack delay", "how much delay before attacking", 1, 0, 10, 1);
    NumbSetting placeDelay = new NumbSetting("place delay", "how much delay before placing", 1, 0, 10, 1);
    BooleanSetting place = new BooleanSetting("place", "if off, then it doesnt place crystals at all", true);

    public Crystal() {
        super("Crystal", "automatically places and breaks end crystals", InputConstants.KEY_Y, Category.COMBAT);
    }
    private int ts1 = 0;
    private int ts2 = 0;
    private boolean rotate;
    @Override
    public void onTick() {
        if (mc.player.getInventory().getSelectedItem().getItem() != Items.END_CRYSTAL) return;
        if (mc.options.keyUse.isDown()) {
            if (!rotate && place.getValue()) {
                if (ts2 >= placeDelay.getValue()) {
                    interact();
                    //System.out.println("placed");
                    ts2 = 0;
                    rotate = true;
                } else ts2++;
            }
            if (rotate) {
                if (ts1 >= attackDelay.getValue()) {
                    attack();
                    //System.out.println("attacked");
                    ts1 = 0;
                    rotate = false;
                } else ts1++;
            }
        } else rotate = false;
    }
    private void interact() {
        if (mc.hitResult instanceof BlockHitResult hitResult) {
            if (!mc.level.getBlockState(hitResult.getBlockPos()).is(Blocks.OBSIDIAN) && !mc.level.getBlockState(hitResult.getBlockPos()).is(Blocks.BEDROCK)) return;
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hitResult);
            mc.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
            mc.player.connection.send(ServerboundPunchPacket.INSTANCE); //grim flags witout since swing doesnt send a packet
        }
    }
    private void attack() {
        if (mc.hitResult instanceof EntityHitResult entityHitResult) {
            if (entityHitResult.getEntity() instanceof EndCrystal) {
                mc.gameMode.attack(mc.player, entityHitResult.getEntity());
                mc.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
                mc.player.connection.send(ServerboundPunchPacket.INSTANCE);
            }
        }
    }
}
