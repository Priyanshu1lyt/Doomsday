package com.doomsday.module.misc;

import com.doomsday.core.Category;
import com.doomsday.core.Module;
import com.doomsday.core.setting.NumberSetting;
import net.minecraft.text.Text;

/** Disconnects from a multiplayer server when health drops to the threshold (in half-hearts). */
public final class AutoLeave extends Module {
    private final NumberSetting health = add(new NumberSetting("Health", 6.0, 1.0, 19.0, 1.0));

    public AutoLeave() { super("AutoLeave", Category.MISC); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.getNetworkHandler() == null || mc.isInSingleplayer()) return;
        float hp = mc.player.getHealth();
        if (hp > 0f && hp <= health.get()) {
            setEnabled(false);
            mc.getNetworkHandler().getConnection().disconnect(Text.literal("AutoLeave: health " + hp));
        }
    }
}
