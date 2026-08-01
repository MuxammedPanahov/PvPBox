package com.pvpcabin;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.Location;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CabinManager {
    private final PvPCabinPlugin plugin;
    private final Map<String, Cabin> cabins = new ConcurrentHashMap<>();
    private File configFile;
    private FileConfiguration config;

    public CabinManager(PvPCabinPlugin plugin) {
        this.plugin = plugin;
        loadCabins();
    }

    public void addCabin(Cabin cabin) {
        cabins.put(cabin.getName().toLowerCase(), cabin);
        saveCabins();
    }

    public Cabin getCabin(String name) {
        return cabins.get(name.toLowerCase());
    }

    public void removeCabin(String name) {
        cabins.remove(name.toLowerCase());
        saveCabins();
    }

    public Collection<Cabin> getAllCabins() {
        return Collections.unmodifiableCollection(cabins.values());
    }

    public Cabin getCabinAt(Location loc) {
        for (Cabin cabin : cabins.values()) {
            if (cabin.contains(loc)) return cabin;
        }
        return null;
    }

    private void loadCabins() {
        configFile = new File(plugin.getDataFolder(), "cabins.yml");
        if (!configFile.exists()) return;
        config = YamlConfiguration.loadConfiguration(configFile);
        for (String key : config.getKeys(false)) {
            String world = config.getString(key + ".world");
            int x1 = config.getInt(key + ".x1");
            int y1 = config.getInt(key + ".y1");
            int z1 = config.getInt(key + ".z1");
            int x2 = config.getInt(key + ".x2");
            int y2 = config.getInt(key + ".y2");
            int z2 = config.getInt(key + ".z2");
            double tx = config.getDouble(key + ".tpX");
            double ty = config.getDouble(key + ".tpY");
            double tz = config.getDouble(key + ".tpZ");
            float yaw = (float) config.getDouble(key + ".tpYaw");
            float pitch = (float) config.getDouble(key + ".tpPitch");
            
            Cabin cabin = new Cabin(key, plugin.getServer().getWorld(world), x1, y1, z1, x2, y2, z2);
            if (tx != 0 || ty != 0 || tz != 0) {
                cabin.setWinnerTeleport(new Location(plugin.getServer().getWorld(world), tx, ty, tz, yaw, pitch));
            }
            cabins.put(key.toLowerCase(), cabin);
        }
    }

    private void saveCabins() {
        config = new YamlConfiguration();
        for (Cabin cabin : cabins.values()) {
            String k = cabin.getName();
            config.set(k + ".world", cabin.getWorld().getName());
            config.set(k + ".x1", cabin.getMinX());
            config.set(k + ".y1", cabin.getMinY());
            config.set(k + ".z1", cabin.getMinZ());
            config.set(k + ".x2", cabin.getMaxX());
            config.set(k + ".y2", cabin.getMaxY());
            config.set(k + ".z2", cabin.getMaxZ());
            if (cabin.getWinnerTeleport() != null) {
                Location tp = cabin.getWinnerTeleport();
                config.set(k + ".tpX", tp.getX());
                config.set(k + ".tpY", tp.getY());
                config.set(k + ".tpZ", tp.getZ());
                config.set(k + ".tpYaw", tp.getYaw());
                config.set(k + ".tpPitch", tp.getPitch());
            }
        }
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save cabins: " + e.getMessage());
        }
    }
}
