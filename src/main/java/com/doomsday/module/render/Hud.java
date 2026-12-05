package com.doomsday.module.render;

import com.doomsday.DoomsDayClient;
import com.doomsday.core.Category;
import com.doomsday.core.Module;
import com.doomsday.core.setting.BoolSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class Hud extends Module {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLUE = 0xFF3D7BFF;

    private final BoolSetting watermark = add(new BoolSetting("Watermark", true));
    private final BoolSetting fps = add(new BoolSetting("FPS", true));
    private final BoolSetting coords = add(new BoolSetting("Coordinates", true));
    private final BoolSetting arrayList = add(new BoolSetting("ModuleList", true));

    public Hud() {
        super("Hud", Category.RENDER);
        setEnabled(true);
    }

    @Override
    public void onHud(DrawContext ctx) {
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        int y = 4;
        if (watermark.get()) { ctx.drawText(tr, "DoomsDay", 4, y, BLUE, true); y += 10; }
        if (fps.get()) { ctx.drawText(tr, mc.getCurrentFps() + " FPS", 4, y, WHITE, true); y += 10; }
        if (coords.get()) {
            String s = String.format(Locale.ROOT, "%.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            ctx.drawText(tr, s, 4, y, WHITE, true);
        }
        if (arrayList.get()) {
            List<String> names = new ArrayList<>();
            for (Module m : DoomsDayClient.modules().all()) if (m.isEnabled() && !m.isHidden()) names.add(m.getName());
            names.sort(Comparator.comparingInt((String n) -> -tr.getWidth(n)));
            int ry = 4;
            for (String n : names) {
                ctx.drawText(tr, n, ctx.getScaledWindowWidth() - 4 - tr.getWidth(n), ry, BLUE, true);
                ry += 10;
            }
        }
    }
}
