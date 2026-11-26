package com.bleu.modules;

import com.bleu.modules.client.Bleu;
import com.bleu.modules.render.Fullbright;
import com.bleu.modules.world.TestModule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Modules {
    private final List<Module> modules = new ArrayList<>();

    public Modules() {
        modules.add(new TestModule());
        modules.add(new Bleu());
    }

    public void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;
            for (Module m : getModules()) {
                if (m.isEnabled()) {
                    m.onTick();
                }
            }
        });
    }

    public List<Module> getModules() {return Collections.unmodifiableList(modules);}
}
