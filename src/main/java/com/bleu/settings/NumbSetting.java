package com.bleu.settings;

public class NumbSetting extends Setting<Float> {
    private final float minValue;
    private final float maxValue;
    private final float step;

    public NumbSetting(String name, String desc, float value, float minValue, float maxValue, float step) {
        super(name, desc, value);
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.step = step;
        setValue(value); //stays in range
    }

    public float getStep() {return step;}
    public float getMinValue() {return minValue;}
    public float getMaxValue() {return maxValue;}
    @Override
    public void setValue(Float value) {
        float f = Math.clamp(Math.round(value / step) * step, minValue, maxValue);
        super.setValue(f); //dont call iteself
    }
}
