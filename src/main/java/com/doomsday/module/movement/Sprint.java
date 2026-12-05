package com.doomsday.module.movement;

import com.doomsday.core.Category;
import com.doomsday.core.Module;

public final class Sprint extends Module {
    private boolean forced;

    public Sprint() { super("Sprint", Category.MOVEMENT); }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean want = mc.options.forwardKey.isPressed() && !mc.player.isSneaking();
        if (want) {
            mc.options.sprintKey.setPressed(true);
            forced = true;
        } else if (forced) {
            mc.options.sprintKey.setPressed(false);
            forced = false;
        }
    }

    @Override
    protected void onDisable() {
        if (forced && mc.options != null) mc.options.sprintKey.setPressed(false);
        forced = false;
    }
}
