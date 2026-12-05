package com.doomsday;

import com.doomsday.config.ConfigManager;
import com.doomsday.core.FriendManager;
import com.doomsday.core.ModuleManager;
import com.doomsday.event.EventBus;
import com.doomsday.event.HudEvent;
import com.doomsday.event.TickEvent;
import com.doomsday.module.misc.AutoLeave;
import com.doomsday.module.misc.KeybindFriend;
import com.doomsday.module.misc.NoFriendDamage;
import com.doomsday.module.movement.Sprint;
import com.doomsday.module.player.AutoRespawn;
import com.doomsday.module.render.Brightness;
import com.doomsday.module.render.GuiModule;
import com.doomsday.module.render.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DoomsDayClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("DoomsDay");
    private static final EventBus BUS = new EventBus();
    private static final ModuleManager MODULES = new ModuleManager();
    private static final ConfigManager CONFIG = new ConfigManager();
    private static final FriendManager FRIENDS = new FriendManager();
    private static volatile boolean destroyed;

    public static EventBus bus() { return BUS; }
    public static ModuleManager modules() { return MODULES; }
    public static ConfigManager config() { return CONFIG; }
    public static FriendManager friends() { return FRIENDS; }
    public static boolean isDestroyed() { return destroyed; }

    @Override
    public void onInitializeClient() {
        MODULES.register(new AutoRespawn());
        MODULES.register(new Sprint());
        MODULES.register(new Brightness());
        MODULES.register(new Hud());
        MODULES.register(new GuiModule());
        MODULES.register(new NoFriendDamage());
        MODULES.register(new KeybindFriend());
        MODULES.register(new AutoLeave());

        BUS.subscribe(TickEvent.class, e -> MODULES.onTick());
        BUS.subscribe(HudEvent.class, e -> MODULES.onHud(e.context()));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!destroyed) BUS.post(new TickEvent());
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            if (!destroyed) BUS.post(new HudEvent(context));
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (destroyed || !(entity instanceof PlayerEntity target)) return ActionResult.PASS;
            NoFriendDamage m = MODULES.get(NoFriendDamage.class);
            boolean block = m != null && m.isEnabled() && FRIENDS.contains(target.getName().getString());
            return block ? ActionResult.FAIL : ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (!destroyed) CONFIG.save("default");
        });

        FRIENDS.load();
        CONFIG.load("default");
        LOG.info("Custom DoomsDay Client initialised with {} modules", MODULES.all().size());
    }

    /** Soft unload: disables every module and stops all callbacks. Classes stay loaded until the game exits. */
    public static void selfDestruct() {
        destroyed = true;
        MODULES.disableAll();
        LOG.info("Self-destruct: modules disabled, callbacks inert");
    }
}
