package me.saminolov.sblockitems.commands;

import me.saminolov.sblockitems.SBlockItems;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SBlockItemsCommand implements CommandExecutor, TabCompleter {

    private final SBlockItems plugin;

    public SBlockItemsCommand(SBlockItems plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЭта команда только для игроков.");
            return true;
        }

        if (!player.hasPermission("sblockitems.use")) {
            player.sendMessage(plugin.getMsg("no-permission"));
            return true;
        }

        // /sbi — toggle mode
        if (args.length == 0) {
            boolean active = plugin.toggleActive(player.getUniqueId());
            if (active) {
                player.sendMessage(plugin.getMsg("mode-enabled"));
            } else {
                player.sendMessage(plugin.getMsg("mode-disabled"));
                if (plugin.getDropManager().getDropItems().isEmpty()) {
                    player.sendMessage(plugin.getMsg("list-empty"));
                }
            }
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "gui", "menu", "open" -> {
                if (!player.hasPermission("sblockitems.gui")) {
                    player.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                player.sendMessage(plugin.getMsg("gui-opened"));
                plugin.getGuiManager().openGUI(player, 0);
            }

            case "reload" -> {
                if (!player.hasPermission("sblockitems.reload")) {
                    player.sendMessage(plugin.getMsg("no-permission"));
                    return true;
                }
                plugin.reloadConfig();
                plugin.getDropManager().loadDrops();
                player.sendMessage(plugin.getMsg("reloaded"));
            }

            case "help" -> sendHelp(player, label);

            default -> sendHelp(player, label);
        }

        return true;
    }

    private void sendHelp(Player player, String label) {
        player.sendMessage(SBlockItems.colorize("&8&m------------------------------"));
        player.sendMessage(SBlockItems.colorize("&6sBlockItems &7— Справка по командам"));
        player.sendMessage(SBlockItems.colorize("&e/" + label + " &7— переключить режим выдачи"));
        player.sendMessage(SBlockItems.colorize("&e/" + label + " gui &7— открыть меню настройки"));
        player.sendMessage(SBlockItems.colorize("&e/" + label + " reload &7— перезагрузить конфиг"));
        player.sendMessage(SBlockItems.colorize("&7Автор: &fSaminolov &7| &bt.me/SummerDEV"));
        player.sendMessage(SBlockItems.colorize("&8&m------------------------------"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("gui", "reload", "help");
        }
        return Collections.emptyList();
    }
}
