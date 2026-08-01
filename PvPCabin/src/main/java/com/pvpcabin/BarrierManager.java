package com.pvpcabin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class BarrierManager {
    private final PvPCabinPlugin plugin;
    private final Map<String, Set<Location>> activeBarriers = new HashMap<>();

    public BarrierManager(PvPCabinPlugin plugin) {
        this.plugin = plugin;
    }

    public void placeBarriers(Cabin cabin) {
        Set<Location> barriers = new HashSet<>();
        Location winnerTp = cabin.getWinnerTeleport();
        
        for (int x = cabin.getMinX(); x <= cabin.getMaxX(); x++) {
            for (int z = cabin.getMinZ(); z <= cabin.getMaxZ(); z++) {
                for (int y = cabin.getMinY(); y <= cabin.getMaxY(); y++) {
                    Location loc = new Location(cabin.getWorld(), x, y, z);
                    Block block = loc.getBlock();
                    if (block.getType() == Material.AIR || block.getType() == Material.CAVE_AIR) {
                        boolean isEdge = (x == cabin.getMinX() || x == cabin.getMaxX() ||
                                         z == cabin.getMinZ() || z == cabin.getMaxZ() ||
                                         y == cabin.getMinY() || y == cabin.getMaxY());
                        if (isEdge) {
                            if (winnerTp != null && winnerTp.getBlockX() == x && winnerTp.getBlockZ() == z) {
                                continue;
                            }
                            block.setType(Material.BARRIER);
                            barriers.add(loc);
                        }
                    }
                }
            }
        }
        activeBarriers.put(cabin.getName(), barriers);
    }

    public void removeBarriers(Cabin cabin) {
        Set<Location> barriers = activeBarriers.remove(cabin.getName());
        if (barriers != null) {
            for (Location loc : barriers) {
                if (loc.getBlock().getType() == Material.BARRIER) {
                    loc.getBlock().setType(Material.AIR);
                }
            }
        }
    }

    public void removeAllBarriers() {
        for (String name : new ArrayList<>(activeBarriers.keySet())) {
            Cabin cabin = plugin.getCabinManager().getCabin(name);
            if (cabin != null) removeBarriers(cabin);
        }
    }
}
