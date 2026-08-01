package com.pvpcabin;

import org.bukkit.Location;
import org.bukkit.World;

public class Cabin {
    private final String name;
    private final World world;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;
    private Location winnerTeleport;
    private boolean active;
    private long cooldownUntil;

    public Cabin(String name, World world, int x1, int y1, int z1, int x2, int y2, int z2) {
        this.name = name;
        this.world = world;
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);
        this.active = false;
        this.cooldownUntil = 0;
    }

    public boolean contains(Location loc) {
        if (!loc.getWorld().equals(world)) return false;
        return loc.getBlockX() >= minX && loc.getBlockX() <= maxX &&
               loc.getBlockY() >= minY && loc.getBlockY() <= maxY &&
               loc.getBlockZ() >= minZ && loc.getBlockZ() <= maxZ;
    }

    public String getName() { return name; }
    public World getWorld() { return world; }
    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxY() { return maxY; }
    public int getMaxZ() { return maxZ; }
    public Location getWinnerTeleport() { return winnerTeleport; }
    public void setWinnerTeleport(Location loc) { this.winnerTeleport = loc; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getCooldownUntil() { return cooldownUntil; }
    public void setCooldownUntil(long time) { this.cooldownUntil = time; }
    public boolean isOnCooldown() { return System.currentTimeMillis() < cooldownUntil; }
}
