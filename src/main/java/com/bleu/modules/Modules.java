package com.bleu.modules;

import com.bleu.modules.client.Bleu;
import com.bleu.modules.combat.Crystal;
import com.bleu.modules.combat.Totem;
import com.bleu.modules.world.TestModule;
import com.bleu.modules.world.TestModule2;
import com.bleu.modules.world.TestModule3;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.*;

public class Modules {
    private final List<Module> modules = new ArrayList<>();
    private final Set<Module> wasDown = new HashSet<>();

    public Modules() {
        modules.add(new TestModule());
        modules.add(new Bleu());
        modules.add(new Crystal());
        modules.add(new TestModule2());
        modules.add(new TestModule3());
        modules.add(new Totem());
    }

    private void keybinding() {
        for (Module m : modules) {
            if (m.getKeybind() == 0) continue;
            if (InputConstants.isKeyDown(m.getKeybind()) && !wasDown.contains(m)) {
                m.toggle();
                wasDown.add(m);
            } else if (!InputConstants.isKeyDown(m.getKeybind())) wasDown.remove(m);
        }
    }

    public void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;
            if (client.gui.screen() == null) keybinding();
            for (Module m : getModules()) {
                if (m.isEnabled()) {
                    m.onTick();
                }
            }
        });
    }

    public List<Module> getModules() {return Collections.unmodifiableList(modules);}
}
