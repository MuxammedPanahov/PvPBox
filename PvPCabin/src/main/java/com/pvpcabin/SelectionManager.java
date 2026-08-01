package com.pvpcabin;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SelectionManager {
    private final Map<UUID, Location[]> selections = new HashMap<>();

    public void setPos1(Player player, Location loc) {
        Location[] sel = selections.computeIfAbsent(player.getUniqueId(), k -> new Location[2]);
        sel[0] = loc;
    }

    public void setPos2(Player player, Location loc) {
        Location[] sel = selections.computeIfAbsent(player.getUniqueId(), k -> new Location[2]);
        sel[1] = loc;
    }

    public Location[] getSelection(Player player) {
        return selections.get(player.getUniqueId());
    }

    public boolean hasCompleteSelection(Player player) {
        Location[] sel = selections.get(player.getUniqueId());
        return sel != null && sel[0] != null && sel[1] != null;
    }

    public void clearSelection(Player player) {
        selections.remove(player.getUniqueId());
    }
}
