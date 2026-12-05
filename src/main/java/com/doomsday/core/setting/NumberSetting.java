package com.doomsday.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name, clamp(def, min, max));
        this.min = min;
        this.max = max;
        this.step = step;
    }

    /** Pure: clamps v into [min, max]; non-finite input falls back to min. */
    public static double clamp(double v, double min, double max) {
        if (!Double.isFinite(v)) return min;
        return Math.max(min, Math.min(max, v));
    }

    public void step(boolean up) {
        double next = value + (up ? step : -step);
        value = clamp(Math.round(next / step) * step, min, max);
    }

    @Override public void set(Double v) { super.set(clamp(v, min, max)); }
    @Override public JsonElement toJson() { return new JsonPrimitive(value); }

    @Override public void fromJson(JsonElement e) {
        if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) value = clamp(e.getAsDouble(), min, max);
    }
}
