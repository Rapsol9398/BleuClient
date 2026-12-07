package com.bleu.gui;

public enum Category {
    WORLD("World"),
    RENDER("Render"),
    CLIENT("Client"),
    COMBAT("Combat");

    private final String displayName;

    public String getDisplayName() {return displayName;}

    Category(String displayName) {
        this.displayName = displayName;
    }
}
