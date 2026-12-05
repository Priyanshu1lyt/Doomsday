package com.doomsday.core;

import com.doomsday.DoomsDayClient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module module) { modules.add(module); }
    public List<Module> all() { return List.copyOf(modules); }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    /** Modules of one category whose name contains query (case-insensitive), longest name first like the reference layout. */
    public List<Module> search(Category category, String query) {
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == category && m.getName().toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        }
        out.sort(Comparator.comparingInt((Module m) -> -m.getName().length()).thenComparing(Module::getName));
        return out;
    }

    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean noScreen = mc.currentScreen == null;
        long window = mc.getWindow().getHandle();
        for (Module m : List.copyOf(modules)) {
            try {
                if (noScreen) m.pollKey(window);
                if (m.isEnabled()) m.onTick();
            } catch (RuntimeException ex) {
                DoomsDayClient.LOG.error("Module {} tick failed, disabling", m.getName(), ex);
                m.setEnabled(false);
            }
        }
    }

    public void onHud(DrawContext context) {
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            try {
                m.onHud(context);
            } catch (RuntimeException ex) {
                DoomsDayClient.LOG.error("Module {} HUD render failed, disabling", m.getName(), ex);
                m.setEnabled(false);
            }
        }
    }

    public void disableAll() {
        for (Module m : modules) m.setEnabled(false);
    }
}
