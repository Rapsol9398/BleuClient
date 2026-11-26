package com.bleu.settings;

import java.util.List;

public class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(String name, String desc, String... modes) { //varargs lol
        super(name, desc, modes[0]);
        this.modes = List.of(modes);
    }

    public List<String> getModes() {return modes;}
    @Override
    public void setValue(String value) {
        if (modes.contains(value))
            super.setValue(value);
    }
}
