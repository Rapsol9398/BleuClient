package com.bleu.modules.world;

import com.bleu.gui.Category;
import com.bleu.modules.Module;
import com.bleu.settings.BooleanSetting;
import com.bleu.settings.NumbSetting;
import com.mojang.blaze3d.platform.InputConstants;

public class TestModule extends Module {

    private NumbSetting delay = new NumbSetting("amount", "test setting 1", 5, 0f, 10f, 0.1f);
    private BooleanSetting crit = new BooleanSetting("crit", "ignores delay if able to crit", true);

    public TestModule() {
        super("testmodule", "this is just a test module",  InputConstants.KEY_B, Category.world);
        addSetting(delay);
        addSetting(crit);
    }

    @Override
    public void onTick(){
        System.out.println("test");
    }
}
