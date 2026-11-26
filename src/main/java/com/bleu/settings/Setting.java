package com.bleu.settings;

public abstract class Setting<T> {
    private final String name;
    private final String desc;
    private T value;

    protected Setting(String name, String desc, T value) {
        this.name = name;
        this.desc = desc;
        this.value = value;
    }

    public String getName() {return name;}
    public String getDesc() {return desc;}
    public void setValue(T value) {this.value = value;}
    public final T getValue() {return value;}
}
