package com.doomsday.config;

import com.doomsday.DoomsDayClient;
import com.doomsday.core.Module;
import com.doomsday.core.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("doomsday");

    /** Pure: keeps [A-Za-z0-9_-], falls back to "config" when nothing is left. */
    public static String sanitize(String raw) {
        String s = raw == null ? "" : raw.replaceAll("[^A-Za-z0-9_-]", "");
        if (s.length() > 32) s = s.substring(0, 32);
        return s.isEmpty() ? "config" : s;
    }

    public boolean save(String name) {
        try {
            Files.createDirectories(dir);
            JsonObject modules = new JsonObject();
            for (Module m : DoomsDayClient.modules().all()) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", !m.isHidden() && m.isEnabled());
                o.addProperty("key", m.getKey());
                JsonObject settings = new JsonObject();
                for (Setting<?> s : m.settings()) settings.add(s.getName(), s.toJson());
                o.add("settings", settings);
                modules.add(m.getName(), o);
            }
            JsonObject root = new JsonObject();
            root.addProperty("version", 1);
            root.add("modules", modules);
            Files.writeString(dir.resolve(sanitize(name) + ".json"), GSON.toJson(root), StandardCharsets.UTF_8);
            return true;
        } catch (IOException | RuntimeException ex) {
            DoomsDayClient.LOG.error("Config save failed: {}", name, ex);
            return false;
        }
    }

    public boolean load(String name) {
        Path file = dir.resolve(sanitize(name) + ".json");
        if (!Files.isRegularFile(file)) return false;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject() || !parsed.getAsJsonObject().has("modules")) return false;
            JsonObject modules = parsed.getAsJsonObject().getAsJsonObject("modules");
            for (Module m : DoomsDayClient.modules().all()) {
                if (!modules.has(m.getName()) || !modules.get(m.getName()).isJsonObject()) continue;
                JsonObject o = modules.getAsJsonObject(m.getName());
                if (o.has("key") && o.get("key").isJsonPrimitive()) m.setKey(o.get("key").getAsInt());
                if (o.has("settings") && o.get("settings").isJsonObject()) {
                    JsonObject so = o.getAsJsonObject("settings");
                    for (Setting<?> s : m.settings()) if (so.has(s.getName())) s.fromJson(so.get(s.getName()));
                }
                if (!m.isHidden() && o.has("enabled") && o.get("enabled").isJsonPrimitive()) {
                    m.setEnabled(o.get("enabled").getAsBoolean());
                }
            }
            return true;
        } catch (IOException | RuntimeException ex) {
            DoomsDayClient.LOG.error("Config load failed: {}", name, ex);
            return false;
        }
    }

    public List<String> list() {
        if (!Files.isDirectory(dir)) return List.of();
        try (Stream<Path> files = Files.list(dir)) {
            List<String> out = new ArrayList<>();
            files.map(p -> p.getFileName().toString())
                 .filter(n -> n.endsWith(".json") && !n.equals("friends.json"))
                 .forEach(n -> out.add(n.substring(0, n.length() - 5)));
            Collections.sort(out);
            return out;
        } catch (IOException ex) {
            DoomsDayClient.LOG.error("Config list failed", ex);
            return List.of();
        }
    }
}
