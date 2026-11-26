package com.bleu.gui;
public enum Category {

    WORLD("◌ World ◌"),
    RENDER("ಠ Render ಠ"),
    CLIENT("Ɔc Client Ɔc"),
    COMBAT("⚔ Combat ⚔");

    public String getName() {return name;}
    private final String name;
    Category(String name) {
        this.name = name;
    }
}
