package ru.funtime.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ServerData data = new ServerData();

    public static class HomePos {
        public String dimension;
        public double x, y, z;
        public float yaw, pitch;

        public HomePos(String dimension, double x, double y, double z, float yaw, float pitch) {
            this.dimension = dimension;
            this.x = x; this.y = y; this.z = z;
            this.yaw = yaw; this.pitch = pitch;
        }
    }

    public static class ServerData {
        public Map<String, Long> balances = new HashMap<>();
        public Map<String, Long> auras = new HashMap<>();
        public Map<String, Boolean> compassGiven = new HashMap<>();
        public Map<String, HomePos> homes = new HashMap<>();
    }

    public static void load(MinecraftServer server) {
        File file = server.getSavePath(WorldSavePath.ROOT).resolve("funtime_data.json").toFile();
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                ServerData loaded = GSON.fromJson(reader, ServerData.class);
                if (loaded != null) {
                    if (loaded.balances == null) loaded.balances = new HashMap<>();
                    if (loaded.auras == null) loaded.auras = new HashMap<>();
                    if (loaded.compassGiven == null) loaded.compassGiven = new HashMap<>();
                    if (loaded.homes == null) loaded.homes = new HashMap<>();
                    data = loaded;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void save(MinecraftServer server) {
        if (server == null) return;
        File file = server.getSavePath(WorldSavePath.ROOT).resolve("funtime_data.json").toFile();
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static long getBalance(UUID uuid) {
        return data.balances.getOrDefault(uuid.toString(), 0L);
    }

    public static void setBalance(UUID uuid, long amount) {
        data.balances.put(uuid.toString(), Math.max(0L, amount));
    }

    public static void addBalance(UUID uuid, long amount) {
        setBalance(uuid, getBalance(uuid) + amount);
    }

    public static boolean takeBalance(UUID uuid, long amount) {
        long current = getBalance(uuid);
        if (current >= amount) {
            setBalance(uuid, current - amount);
            return true;
        }
        return false;
    }

    public static long getAura(UUID uuid) {
        return data.auras.getOrDefault(uuid.toString(), 0L);
    }

    public static void setAura(UUID uuid, long amount) {
        data.auras.put(uuid.toString(), Math.max(0L, amount));
    }

    public static void addAura(UUID uuid, long amount) {
        setAura(uuid, getAura(uuid) + amount);
    }

    public static boolean takeAura(UUID uuid, long amount) {
        long current = getAura(uuid);
        if (current >= amount) {
            setAura(uuid, current - amount);
            return true;
        }
        return false;
    }

    public static void setHome(UUID uuid, HomePos pos) {
        data.homes.put(uuid.toString(), pos);
    }

    public static HomePos getHome(UUID uuid) {
        return data.homes.get(uuid.toString());
    }
}
