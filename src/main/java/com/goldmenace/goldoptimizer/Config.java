package com.goldmenace.goldoptimizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class Config {
    public static final int KITS = 6;

    public static class Kit {
        public String name;
        public Map<Integer, String> slots = new HashMap<>();
    }

    public Map<String, Integer> scales = new HashMap<>();
    public Kit[] kits = new Kit[KITS];

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("goldoptimizer.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[GoldOptimizer] config load failed: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[GoldOptimizer] config save failed: " + e);
        }
    }

    public static int scale(Item item) {
        int s = INSTANCE.scales.getOrDefault(BuiltInRegistries.ITEM.getKey(item).toString(), 1);
        return Math.max(1, Math.min(5, s));
    }
}
