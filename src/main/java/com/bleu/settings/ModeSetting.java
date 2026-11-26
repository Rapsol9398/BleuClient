package com.bleu.settings;

import java.util.List;
import java.util.Objects;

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

    public void cycle () {
        int index = getModes().indexOf(getValue());
        int next;
        if (index < getModes().size() -1) //index is automatically increasing by 1
            next = index +1;
        else next = 0;
        setValue(getModes().get(next));
    }

    public boolean is (String mode) {
        return (Objects.equals(getValue(), mode));
    }
}
