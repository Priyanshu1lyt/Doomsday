package com.doomsday.core;

import com.doomsday.DoomsDayClient;
import com.doomsday.core.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int key;
    private boolean keyWasDown;

    protected Module(String name, Category category) { this(name, category, GLFW.GLFW_KEY_UNKNOWN); }

    protected Module(String name, Category category, int defaultKey) {
        this.name = name;
        this.category = category;
        this.key = defaultKey;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public boolean isEnabled() { return enabled; }
    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }
    /** Hidden modules are not toggled by clicking and are not listed on the HUD. */
    public boolean isHidden() { return false; }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        try {
            if (value) onEnable(); else onDisable();
        } catch (RuntimeException ex) {
            DoomsDayClient.LOG.error("Module {} failed during {}", name, value ? "enable" : "disable", ex);
            enabled = false;
        }
    }

    final void pollKey(long window) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return;
        boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
        if (down && !keyWasDown) toggle();
        keyWasDown = down;
    }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onHud(DrawContext context) {}
}
