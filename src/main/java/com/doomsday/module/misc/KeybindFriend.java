package com.doomsday.module.misc;

import com.doomsday.DoomsDayClient;
import com.doomsday.core.Category;
import com.doomsday.core.Module;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Middle mouse button on the player under the crosshair adds or removes them from the friends list. */
public final class KeybindFriend extends Module {
    private boolean wasDown;

    public KeybindFriend() { super("KeybindFriend", Category.MISC); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen != null) return;
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (down && !wasDown && mc.targetedEntity instanceof PlayerEntity target) {
            String name = target.getName().getString();
            boolean added = DoomsDayClient.friends().toggle(name);
            mc.player.sendMessage(Text.literal((added ? "Added friend: " : "Removed friend: ") + name), true);
        }
        wasDown = down;
    }

    @Override protected void onDisable() { wasDown = false; }
}
