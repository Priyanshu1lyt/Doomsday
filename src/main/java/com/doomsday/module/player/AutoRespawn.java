package com.doomsday.module.player;

import com.doomsday.core.Category;
import com.doomsday.core.Module;

public final class AutoRespawn extends Module {
    public AutoRespawn() { super("AutoRespawn", Category.PLAYER); }

    @Override
    public void onTick() {
        if (mc.player != null && mc.player.isDead()) mc.player.requestRespawn();
    }
}
