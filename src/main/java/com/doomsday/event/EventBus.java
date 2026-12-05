package com.doomsday.event;

import com.doomsday.DoomsDayClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class EventBus {
    private final Map<Class<?>, List<Consumer<?>>> handlers = new HashMap<>();

    public <T> void subscribe(Class<T> type, Consumer<T> handler) {
        handlers.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
    }

    @SuppressWarnings("unchecked")
    public <T> void post(T event) {
        List<Consumer<?>> list = handlers.get(event.getClass());
        if (list == null) return;
        for (Consumer<?> c : list) {
            try {
                ((Consumer<T>) c).accept(event);
            } catch (RuntimeException ex) {
                DoomsDayClient.LOG.error("Event handler failed for {}", event.getClass().getSimpleName(), ex);
            }
        }
    }
}
