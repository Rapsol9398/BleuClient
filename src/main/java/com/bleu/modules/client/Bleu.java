package com.bleu.modules.client;

import com.bleu.gui.Category;
import com.bleu.gui.ClickGui;
import com.bleu.modules.Module;
import com.bleu.settings.BooleanSetting;
import com.bleu.settings.NumbSetting;
import com.mojang.blaze3d.platform.InputConstants;

public class Bleu extends Module {

    private NumbSetting delay = new NumbSetting("amount", "test setting 1", 5, 0f, 10f, 0.1f);
    private BooleanSetting crit = new BooleanSetting("crit", "ignores delay if able to crit", true);

    public Bleu() {
        super("Bleu", "GUI and client settings",  InputConstants.KEY_RSHIFT, Category.CLIENT);
        addSetting(delay);
        addSetting(crit);
    }

    @Override
    protected void onEnable(){
        mc.gui.setScreen(new ClickGui(this));
    }
    @Override
    protected void onDisable(){
        mc.gui.setScreen(null);
    }
}
