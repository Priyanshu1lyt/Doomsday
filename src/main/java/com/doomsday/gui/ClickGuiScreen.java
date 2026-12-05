package com.doomsday.gui;

import com.doomsday.DoomsDayClient;
import com.doomsday.config.ConfigManager;
import com.doomsday.core.Category;
import com.doomsday.core.Module;
import com.doomsday.core.setting.BoolSetting;
import com.doomsday.core.setting.NumberSetting;
import com.doomsday.core.setting.Setting;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Six-column module GUI. Mouse and key capture use GLFW polling inside render() so this class does not
 * depend on the Screen input-method signatures that changed around 1.21.9.
 * Left click: toggle. Right click: bind key. Middle click: expand settings.
 */
public final class ClickGuiScreen extends Screen {
    private static final int ROW = 14, HEAD = 16, GAP = 10, TOP = 34;
    private static final int COL_BG = 0xA0000000, HEAD_BG = 0xC0000000, BLUE = 0xFF2F6BFF;
    private static final int HOVER = 0x40FFFFFF, WHITE = 0xFFFFFFFF, DIM = 0xFF9A9A9A, RED = 0xFFFF5555;

    private enum Tab { MODULES, CONFIGS, FRIENDS }

    private Tab tab = Tab.MODULES;
    private TextFieldWidget search;
    private final boolean[] mouseDown = new boolean[3];
    private final boolean[] keyDown = new boolean[GLFW.GLFW_KEY_LAST + 1];
    private final Set<Module> expanded = new HashSet<>();
    private Module binding;
    private List<String> configNames = List.of();
    private String status = "";

    public ClickGuiScreen() { super(Text.literal("DoomsDay")); }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, 8, height - 24, 130, 16, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search..."));
        addDrawableChild(search);
        long win = client.getWindow().getHandle();
        for (int i = 0; i < 3; i++) mouseDown[i] = GLFW.glfwGetMouseButton(win, i) == GLFW.GLFW_PRESS;
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) keyDown[k] = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
    }

    @Override public boolean shouldPause() { return false; }

    /** Empty on purpose: keeps gameplay visible behind the GUI (no blur, no dim). */
    @Override public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long win = client.getWindow().getHandle();
        boolean[] click = new boolean[3];
        for (int i = 0; i < 3; i++) {
            boolean d = GLFW.glfwGetMouseButton(win, i) == GLFW.GLFW_PRESS;
            click[i] = d && !mouseDown[i];
            mouseDown[i] = d;
        }
        pollBinding(win);
        super.render(ctx, mx, my, delta);
        drawNav(ctx, mx, my, click);
        if (client.currentScreen != this) return;
        switch (tab) {
            case MODULES -> drawModules(ctx, mx, my, click);
            case CONFIGS -> drawConfigs(ctx, mx, my, click);
            case FRIENDS -> drawFriends(ctx, mx, my, click);
        }
        if (!status.isEmpty()) ctx.drawText(textRenderer, status, 8, height - 38, DIM, false);
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawNav(DrawContext ctx, int mx, int my, boolean[] click) {
        String[] labels = {"Modules", "Configs", "Friends", "Self-destruct"};
        int[] widths = new int[labels.length];
        int total = 0;
        for (int i = 0; i < labels.length; i++) { widths[i] = textRenderer.getWidth(labels[i]) + 20; total += widths[i]; }
        int x = (width - total) / 2;
        for (int i = 0; i < labels.length; i++) {
            boolean hov = in(mx, my, x, 6, widths[i], 16);
            if (hov) ctx.fill(x, 6, x + widths[i], 22, HOVER);
            if (i < 3 && tab.ordinal() == i) ctx.fill(x, 20, x + widths[i], 22, BLUE);
            ctx.drawText(textRenderer, labels[i], x + 10, 11, i == 3 ? RED : WHITE, false);
            if (hov && click[0]) {
                if (i == 3) {
                    DoomsDayClient.selfDestruct();
                    client.setScreen(null);
                    return;
                }
                tab = Tab.values()[i];
                if (tab == Tab.CONFIGS) configNames = DoomsDayClient.config().list();
            }
            x += widths[i];
        }
    }

    private int rowsOf(Module m) { return 1 + (expanded.contains(m) ? m.settings().size() : 0); }

    private void drawModules(DrawContext ctx, int mx, int my, boolean[] click) {
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        Category[] cats = Category.values();
        int colW = Math.max(60, Math.min(112, (width - 20 - GAP * (cats.length - 1)) / cats.length));
        int total = colW * cats.length + GAP * (cats.length - 1);
        int x0 = Math.max(4, (width - total) / 2);
        for (int i = 0; i < cats.length; i++) {
            List<Module> mods = DoomsDayClient.modules().search(cats[i], q);
            int x = x0 + i * (colW + GAP);
            int h = HEAD;
            for (Module m : mods) h += rowsOf(m) * ROW;
            ctx.fill(x, TOP, x + colW, TOP + h + 2, COL_BG);
            ctx.fill(x, TOP, x + colW, TOP + HEAD, HEAD_BG);
            String title = cats[i].display().toUpperCase(Locale.ROOT);
            ctx.drawText(textRenderer, title, x + (colW - textRenderer.getWidth(title)) / 2, TOP + 4, WHITE, false);
            int y = TOP + HEAD;
            for (Module m : mods) y = drawModule(ctx, m, x, y, colW, mx, my, click);
        }
    }

    private int drawModule(DrawContext ctx, Module m, int x, int y, int w, int mx, int my, boolean[] click) {
        boolean hov = in(mx, my, x, y, w, ROW);
        if (m.isEnabled() && !m.isHidden()) ctx.fill(x, y, x + w, y + ROW, BLUE);
        else if (hov) ctx.fill(x, y, x + w, y + ROW, HOVER);
        ctx.drawText(textRenderer, binding == m ? "Press a key..." : m.getName(), x + 4, y + 3, WHITE, false);
        if (binding != m && m.getKey() != GLFW.GLFW_KEY_UNKNOWN) {
            String k = keyName(m.getKey());
            ctx.drawText(textRenderer, k, x + w - 4 - textRenderer.getWidth(k), y + 3, DIM, false);
        }
        if (hov) {
            if (click[0] && !m.isHidden()) m.toggle();
            if (click[1]) { binding = m; status = "Press a key for " + m.getName() + " (Backspace clears)"; }
            if (click[2] && !m.settings().isEmpty() && !expanded.remove(m)) expanded.add(m);
        }
        y += ROW;
        if (expanded.contains(m)) {
            for (Setting<?> s : m.settings()) {
                drawSetting(ctx, s, x, y, w, mx, my, click);
                y += ROW;
            }
        }
        return y;
    }

    private void drawSetting(DrawContext ctx, Setting<?> s, int x, int y, int w, int mx, int my, boolean[] click) {
        boolean hov = in(mx, my, x, y, w, ROW);
        if (hov) ctx.fill(x, y, x + w, y + ROW, HOVER);
        String value;
        if (s instanceof BoolSetting b) {
            value = b.get() ? "ON" : "OFF";
            if (hov && click[0]) b.set(!b.get());
        } else if (s instanceof NumberSetting n) {
            value = String.format(Locale.ROOT, "%.1f", n.get());
            if (hov && click[0]) n.step(mx >= x + w / 2);
        } else {
            value = "";
        }
        ctx.drawText(textRenderer, s.getName(), x + 8, y + 3, DIM, false);
        ctx.drawText(textRenderer, value, x + w - 4 - textRenderer.getWidth(value), y + 3, WHITE, false);
    }

    private void drawConfigs(DrawContext ctx, int mx, int my, boolean[] click) {
        ConfigManager cm = DoomsDayClient.config();
        int w = 200, x = (width - w) / 2, y = TOP;
        ctx.fill(x, y, x + w, y + HEAD + (configNames.size() + 1) * ROW + 2, COL_BG);
        ctx.fill(x, y, x + w, y + HEAD, HEAD_BG);
        ctx.drawText(textRenderer, "CONFIGS", x + 6, y + 4, WHITE, false);
        y += HEAD;
        for (String n : new ArrayList<>(configNames)) {
            boolean hov = in(mx, my, x, y, w, ROW);
            if (hov) ctx.fill(x, y, x + w, y + ROW, HOVER);
            ctx.drawText(textRenderer, n, x + 6, y + 3, WHITE, false);
            if (hov && click[0]) status = cm.load(n) ? "Loaded " + n : "Could not load " + n;
            y += ROW;
        }
        String name = ConfigManager.sanitize(search.getText());
        boolean hov = in(mx, my, x, y, w, ROW);
        if (hov) ctx.fill(x, y, x + w, y + ROW, HOVER);
        ctx.drawText(textRenderer, "+ Save as '" + name + "' (type name in search box)", x + 6, y + 3, BLUE, false);
        if (hov && click[0]) {
            status = cm.save(name) ? "Saved " + name : "Could not save " + name;
            configNames = cm.list();
        }
    }

    private void drawFriends(DrawContext ctx, int mx, int my, boolean[] click) {
        List<String> names = DoomsDayClient.friends().names();
        int w = 200, x = (width - w) / 2, y = TOP;
        ctx.fill(x, y, x + w, y + HEAD + Math.max(1, names.size()) * ROW + 2, COL_BG);
        ctx.fill(x, y, x + w, y + HEAD, HEAD_BG);
        ctx.drawText(textRenderer, "FRIENDS (click to remove)", x + 6, y + 4, WHITE, false);
        y += HEAD;
        if (names.isEmpty()) ctx.drawText(textRenderer, "Enable KeybindFriend, middle-click a player", x + 6, y + 3, DIM, false);
        for (String n : names) {
            boolean hov = in(mx, my, x, y, w, ROW);
            if (hov) ctx.fill(x, y, x + w, y + ROW, HOVER);
            ctx.drawText(textRenderer, n, x + 6, y + 3, WHITE, false);
            if (hov && click[0]) { DoomsDayClient.friends().toggle(n); status = "Removed " + n; }
            y += ROW;
        }
    }

    private void pollBinding(long win) {
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            boolean d = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
            if (binding != null && d && !keyDown[k]) {
                if (k == GLFW.GLFW_KEY_ESCAPE) {
                    status = "Bind cancelled";
                } else if (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) {
                    binding.setKey(GLFW.GLFW_KEY_UNKNOWN);
                    status = binding.getName() + " unbound";
                } else {
                    binding.setKey(k);
                    status = binding.getName() + " bound to " + keyName(k);
                }
                binding = null;
            }
            keyDown[k] = d;
        }
    }

    private static String keyName(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
            default -> {
                String n = GLFW.glfwGetKeyName(key, 0);
                yield n == null ? "KEY" + key : n.toUpperCase(Locale.ROOT);
            }
        };
    }
}
