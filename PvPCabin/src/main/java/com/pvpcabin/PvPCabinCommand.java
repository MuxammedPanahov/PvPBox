package com.pvpcabin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class PvPCabinCommand implements CommandExecutor, TabCompleter {
    private final PvPCabinPlugin plugin;

    public PvPCabinCommand(PvPCabinPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text(plugin.getConfig().getString("messages.only-players", "Только игроки могут использовать эту команду!"), NamedTextColor.RED));
            return true;
        }
        
        if (!player.hasPermission("pvpcabin.use")) {
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.no-permission", "Нет прав!"), NamedTextColor.RED));
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "wand" -> giveWand(player);
            case "save" -> saveCabin(player, args);
            case "list" -> listCabins(player);
            case "teleport" -> teleportToCabin(player, args);
            case "delete" -> deleteCabin(player, args);
            default -> sendHelp(player);
        }
        return true;
    }

    private void giveWand(Player player) {
        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        meta.displayName(Component.text("§6§lPvP Wand"));
        meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(plugin, "pvp_wand"),
                PersistentDataType.STRING, "true");
        wand.setItemMeta(meta);
        player.getInventory().addItem(wand);
        player.sendMessage(Component.text(plugin.getConfig().getString("messages.wand-given", "🪄 Получен инструмент выделения! ЛКМ - точка 1, ПКМ - точка 2"), NamedTextColor.GREEN));
    }

    private void saveCabin(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Использование: /pvpcabin save <название>", NamedTextColor.YELLOW));
            return;
        }
        
        if (!plugin.getSelectionManager().hasCompleteSelection(player)) {
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.no-selection", "❌ Сначала выделите территорию с помощью /pvpcabin wand"), NamedTextColor.RED));
            return;
        }
        
        String name = args[1];
        Location[] sel = plugin.getSelectionManager().getSelection(player);
        
        Cabin cabin = new Cabin(name, player.getWorld(),
                sel[0].getBlockX(), sel[0].getBlockY(), sel[0].getBlockZ(),
                sel[1].getBlockX(), sel[1].getBlockY(), sel[1].getBlockZ());
        
        plugin.getCabinManager().addCabin(cabin);
        plugin.getSelectionManager().clearSelection(player);
        player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-saved", "✅ Кабинка '{name}' сохранена!").replace("{name}", name), NamedTextColor.GREEN));
    }

    private void listCabins(Player player) {
        Collection<Cabin> cabins = plugin.getCabinManager().getAllCabins();
        if (cabins.isEmpty()) {
            player.sendMessage(Component.text("Кабинок нет!", NamedTextColor.YELLOW));
            return;
        }
        
        player.sendMessage(Component.text("=== Список кабинок ===", NamedTextColor.GOLD));
        for (Cabin cabin : cabins) {
            String status;
            if (cabin.isOnCooldown()) {
                status = "§eКулдаун (заберите ресурсы)";
            } else if (cabin.isActive()) {
                status = "§cАктивное PvP";
            } else {
                int count = 0;
                for (Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
                    if (cabin.contains(p.getLocation())) count++;
                }
                status = count > 0 ? "§6Ожидает противника (" + count + "/2)" : "§aСвободна";
            }
            player.sendMessage(Component.text("• " + cabin.getName() + " - " + status));
        }
    }

    private void teleportToCabin(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Использование: /pvpcabin teleport <название>", NamedTextColor.YELLOW));
            return;
        }
        
        Cabin cabin = plugin.getCabinManager().getCabin(args[1]);
        if (cabin == null) {
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-not-found", "❌ Кабинка не найдена!"), NamedTextColor.RED));
            return;
        }
        
        cabin.setWinnerTeleport(player.getLocation());
        plugin.getCabinManager().addCabin(cabin);
        player.sendMessage(Component.text(plugin.getConfig().getString("messages.teleport-set", "✅ Точка телепорта для '{name}' установлена!").replace("{name}", cabin.getName()), NamedTextColor.GREEN));
    }

    private void deleteCabin(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Использование: /pvpcabin delete <название>", NamedTextColor.YELLOW));
            return;
        }
        Cabin cabin = plugin.getCabinManager().getCabin(args[1]);
        if (cabin == null) {
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-not-found", "❌ Кабинка не найдена!"), NamedTextColor.RED));
            return;
        }
        if (cabin.isActive()) {
            player.sendMessage(Component.text(plugin.getConfig().getString("messages.cannot-delete-active", "❌ Нельзя удалить активную кабинку!"), NamedTextColor.RED));
            return;
        }
        plugin.getCabinManager().removeCabin(args[1]);
        player.sendMessage(Component.text(plugin.getConfig().getString("messages.cabin-deleted", "✅ Кабинка '{name}' удалена!").replace("{name}", args[1]), NamedTextColor.GREEN));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("wand", "save", "list", "teleport", "delete").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("teleport") || args[0].equalsIgnoreCase("delete"))) {
            return plugin.getCabinManager().getAllCabins().stream()
                    .map(Cabin::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }

    private void sendHelp(Player player) {
        player.sendMessage(Component.text("=== PvPCabin Команды ===", NamedTextColor.GOLD));
        player.sendMessage(Component.text("/pvpcabin wand - Получить инструмент выделения"));
        player.sendMessage(Component.text("/pvpcabin save <имя> - Сохранить кабинку"));
        player.sendMessage(Component.text("/pvpcabin list - Список кабинок"));
        player.sendMessage(Component.text("/pvpcabin teleport <имя> - Установить точку телепорта"));
        player.sendMessage(Component.text("/pvpcabin delete <имя> - Удалить кабинку"));
    }
}
