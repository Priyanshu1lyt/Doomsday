package com.doomsday.module.render;

import com.doomsday.core.Category;
import com.doomsday.core.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night-vision effect. Disabling removes any night vision the player has, including a real one. */
public final class Brightness extends Module {
    public Brightness() { super("Brightness", Category.RENDER); }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current == null || current.getDuration() < 240) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
