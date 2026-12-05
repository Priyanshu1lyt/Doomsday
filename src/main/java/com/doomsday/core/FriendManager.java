package com.doomsday.core;

import com.doomsday.DoomsDayClient;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;

public final class FriendManager {
    private final Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("doomsday").resolve("friends.json");

    public boolean contains(String name) { return names.contains(name); }
    public List<String> names() { return new ArrayList<>(names); }

    /** Adds or removes the name. Returns true if the name is now a friend. */
    public boolean toggle(String name) {
        boolean added = !names.remove(name);
        if (added) names.add(name);
        save();
        return added;
    }

    public void load() {
        if (!Files.isRegularFile(file)) return;
        try {
            JsonElement root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (!root.isJsonArray()) return;
            names.clear();
            for (JsonElement e : root.getAsJsonArray()) if (e.isJsonPrimitive()) names.add(e.getAsString());
        } catch (IOException | RuntimeException ex) {
            DoomsDayClient.LOG.error("Could not read friends.json", ex);
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            JsonArray arr = new JsonArray();
            names.forEach(arr::add);
            Files.writeString(file, new Gson().toJson(arr), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            DoomsDayClient.LOG.error("Could not write friends.json", ex);
        }
    }
}
