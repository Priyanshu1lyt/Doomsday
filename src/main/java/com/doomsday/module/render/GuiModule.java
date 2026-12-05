package com.doomsday.module.render;

import com.doomsday.core.Category;
import com.doomsday.core.Module;
import com.doomsday.gui.ClickGuiScreen;
import org.lwjgl.glfw.GLFW;

public final class GuiModule extends Module {
    public GuiModule() { super("GUI", Category.RENDER, GLFW.GLFW_KEY_RIGHT_SHIFT); }

    @Override public boolean isHidden() { return true; }

    /** The key toggles this module on; the next tick opens the screen and switches it back off. */
    @Override
    public void onTick() {
        setEnabled(false);
        mc.setScreen(new ClickGuiScreen());
    }
}
