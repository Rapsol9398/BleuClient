package com.bleu.modules;

import com.bleu.gui.Category;
import com.bleu.settings.Setting;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module { //abstract so ..new Module is no possible
    private final String name;
    private final String desc;
    private int keybind;
    private final Category category;
    private boolean enabled;
    protected static final Minecraft mc = Minecraft.getInstance();

    public Module(String name, String desc, int keybind, Category category) {
        this.name = name;
        this.desc = desc;
        this.keybind = keybind;
        this.category = category;
    }

    public Module (String name, String desc, Category category) { //for modules without keybind
        this(name, desc, 0, category);
    }

    public int getKeybind() {return keybind;}
    public void setKeybind(int keybind) {this.keybind = keybind;}
    public Category getCategory() {return category;}
    public String getName() {return name;}
    public String getDesc() {return desc;}

    public void onTick(){}
    protected void onEnable(){}
    protected void onDisable(){}
    public boolean isEnabled(){return enabled;}
    public void setEnabled(boolean state) {
        if (isEnabled() == state) return;
        enabled = state;
        if (isEnabled()) onEnable();
        if (!isEnabled()) onDisable();
    }
    public void toggle(){setEnabled(!isEnabled());}

    private final List<Setting<?>> settings = new ArrayList<>();
    protected void addSetting(Setting<?> setting){
        settings.add(setting);
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }
}
