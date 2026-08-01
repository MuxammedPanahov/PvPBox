package com.pvpcabin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class PlayerListener implements Listener {
    private final PvPCabinPlugin plugin;
    private final NamespacedKey wandKey;

    public PlayerListener(PvPCabinPlugin plugin) {
        this.plugin = plugin;
        this.wandKey = new NamespacedKey(plugin, "pvp_wand");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null || !isWand(item)) return;
        
        Player player = event.getPlayer();
        if (!player.hasPermission("pvpcabin.use")) return;
        
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            plugin.getSelectionManager().setPos1(player, event.getClickedBlock().getLocation());
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.pos1-set", "✅ Точка 1 установлена"), NamedTextColor.GREEN));
            event.setCancelled(true);
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            plugin.getSelectionManager().setPos2(player, event.getClickedBlock().getLocation());
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.pos2-set", "✅ Точка 2 установлена"), NamedTextColor.GREEN));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (to == null) return;
        
        Cabin cabin = plugin.getCabinManager().getCabinAt(to);
        if (cabin == null) return;
        
        if (cabin.isActive()) {
            if (!plugin.getDuelManager().isParticipant(cabin, player)) {
                player.teleport(getSafeLocation(player, cabin));
                player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-busy", "❌ Кабинка занята! Телепортация..."), NamedTextColor.RED));
            }
            return;
        }
        
        if (cabin.isOnCooldown()) return;
        
        int playersInCabin = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (cabin.contains(p.getLocation())) playersInCabin++;
        }
        
        if (playersInCabin > 2) {
            player.teleport(getSafeLocation(player, cabin));
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-full", "❌ Кабинка переполнена! Телепортация..."), NamedTextColor.RED));
        } else if (playersInCabin == 2) {
            plugin.getDuelManager().checkAndStartDuel(cabin);
        }
    }
    
    private Location getSafeLocation(Player player, Cabin cabin) {
        Location tp = cabin.getWinnerTeleport();
        if (tp != null) return tp;
        Location bed = player.getBedSpawnLocation();
        if (bed != null) return bed;
        return player.getWorld().getSpawnLocation();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Cabin cabin = plugin.getCabinManager().getCabinAt(player.getLocation());
        if (cabin != null && cabin.isActive()) {
            plugin.getDuelManager().handleDeath(player, cabin);
        }
    }

    private boolean isWand(ItemStack item) {
        return item.getPersistentDataContainer().has(wandKey, PersistentDataType.STRING);
    }

    public NamespacedKey getWandKey() { return wandKey; }
}
