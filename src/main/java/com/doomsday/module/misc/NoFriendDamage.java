package com.doomsday.module.misc;

import com.doomsday.core.Category;
import com.doomsday.core.Module;

/** Cancels your own attacks on players in your friends list. The check lives in DoomsDayClient's AttackEntityCallback. */
public final class NoFriendDamage extends Module {
    public NoFriendDamage() {
        super("NoFriendDamage", Category.MISC);
        setEnabled(true);
    }
}
