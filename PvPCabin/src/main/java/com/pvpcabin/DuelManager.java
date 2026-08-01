package com.pvpcabin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.*;

public class DuelManager {
    private final PvPCabinPlugin plugin;
    private final CabinManager cabinManager;
    private final BarrierManager barrierManager;
    private final Map<String, Set<UUID>> activeDuels = new HashMap<>();

    public DuelManager(PvPCabinPlugin plugin, CabinManager cabinManager, BarrierManager barrierManager) {
        this.plugin = plugin;
        this.cabinManager = cabinManager;
        this.barrierManager = barrierManager;
    }

    public void checkAndStartDuel(Cabin cabin) {
        if (cabin.isActive() || cabin.isOnCooldown()) return;
        
        List<Player> playersInCabin = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (cabin.contains(p.getLocation())) {
                playersInCabin.add(p);
            }
        }
        
        if (playersInCabin.size() == 2) {
            startDuel(cabin, playersInCabin);
        }
    }

    private void startDuel(Cabin cabin, List<Player> players) {
        cabin.setActive(true);
        Set<UUID> participants = new HashSet<>();
        
        String titleText = plugin.getConfig().getString("titles.duel-start.title", "⚔️ ДУЭЛЬ НАЧАЛАСЬ!");
        String subtitleText = plugin.getConfig().getString("titles.duel-start.subtitle", "Победитель забирает всё!");
        long fadeIn = plugin.getConfig().getLong("titles.duel-start.fade-in", 500);
        long stay = plugin.getConfig().getLong("titles.duel-start.stay", 3000);
        long fadeOut = plugin.getConfig().getLong("titles.duel-start.fade-out", 1000);
        
        Title title = Title.title(
                Component.text(titleText, NamedTextColor.RED),
                Component.text(subtitleText, NamedTextColor.GOLD),
                Title.Times.times(Duration.ofMillis(fadeIn), Duration.ofMillis(stay), Duration.ofMillis(fadeOut))
        );
        
        for (Player p : players) {
            participants.add(p.getUniqueId());
            p.showTitle(title);
        }
        activeDuels.put(cabin.getName(), participants);
        barrierManager.placeBarriers(cabin);
    }

    public void handleDeath(Player loser, Cabin cabin) {
        if (!cabin.isActive()) return;
        
        Set<UUID> participants = activeDuels.get(cabin.getName());
        if (participants == null || !participants.contains(loser.getUniqueId())) return;
        
        UUID winnerUUID = participants.stream()
                .filter(uuid -> !uuid.equals(loser.getUniqueId()))
                .findFirst().orElse(null);
        
        endDuel(cabin, winnerUUID);
    }

    private void endDuel(Cabin cabin, UUID winnerUUID) {
        cabin.setActive(false);
        activeDuels.remove(cabin.getName());
        
        int cooldownSeconds = plugin.getConfig().getInt("cooldown-seconds", 20);
        cabin.setCooldownUntil(System.currentTimeMillis() + (cooldownSeconds * 1000L));
        
        if (winnerUUID != null) {
            Player winner = Bukkit.getPlayer(winnerUUID);
            if (winner != null) {
                String titleText = plugin.getConfig().getString("titles.victory.title", "🏆 ПОБЕДА!");
                String subtitleRaw = plugin.getConfig().getString("titles.victory.subtitle", "У вас {time} секунд чтобы забрать ресурсы!");
                String subtitleText = subtitleRaw.replace("{time}", String.valueOf(cooldownSeconds));
                long fadeIn = plugin.getConfig().getLong("titles.victory.fade-in", 500);
                long stay = plugin.getConfig().getLong("titles.victory.stay", 5000);
                long fadeOut = plugin.getConfig().getLong("titles.victory.fade-out", 1000);
                
                Title winTitle = Title.title(
                        Component.text(titleText, NamedTextColor.GOLD),
                        Component.text(subtitleText, NamedTextColor.YELLOW),
                        Title.Times.times(Duration.ofMillis(fadeIn), Duration.ofMillis(stay), Duration.ofMillis(fadeOut))
                );
                winner.showTitle(winTitle);
            }
        }
        
        new BukkitRunnable() {
            @Override
            public void run() {
                cabin.setCooldownUntil(0);
                barrierManager.removeBarriers(cabin);
                
                if (winnerUUID != null) {
                    Player winner = Bukkit.getPlayer(winnerUUID);
                    if (winner != null && cabin.contains(winner.getLocation())) {
                        Location tp = cabin.getWinnerTeleport();
                        if (tp != null) {
                            winner.teleport(tp);
                            winner.sendMessage(Component.text(plugin.getConfig().getString("messages.time-up", "✅ Время вышло! Телепортация..."), NamedTextColor.GREEN));
                        }
                    }
                }
            }
        }.runTaskLater(plugin, 20L * cooldownSeconds);
    }

    public boolean isInDuel(Cabin cabin) {
        return cabin.isActive();
    }

    public boolean isParticipant(Cabin cabin, Player player) {
        Set<UUID> participants = activeDuels.get(cabin.getName());
        return participants != null && participants.contains(player.getUniqueId());
    }
}
