package com.bleu.settings;

public class BooleanSetting extends Setting <Boolean>{

    public BooleanSetting(String name, String desc, boolean value) {
        super(name, desc, value);
    }

    public void toggle() {setValue(!getValue());}
}
