package me.saminolov.sblockitems;

import me.saminolov.sblockitems.commands.SBlockItemsCommand;
import me.saminolov.sblockitems.listeners.BlockBreakListener;
import me.saminolov.sblockitems.listeners.GUIListener;
import me.saminolov.sblockitems.managers.DropManager;
import me.saminolov.sblockitems.gui.GUIManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SBlockItems extends JavaPlugin {

    private static SBlockItems instance;
    private DropManager dropManager;
    private GUIManager guiManager;
    private final Set<UUID> activePlayers = new HashSet<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        dropManager = new DropManager(this);
        guiManager = new GUIManager(this);

        getCommand("sblockitems").setExecutor(new SBlockItemsCommand(this));
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);

        getLogger().info("sBlockItems v" + getDescription().getVersion() + " enabled! Author: Saminolov | t.me/SummerDEV");
    }

    @Override
    public void onDisable() {
        if (dropManager != null) {
            dropManager.saveDrops();
        }
        getLogger().info("sBlockItems disabled.");
    }

    public static SBlockItems getInstance() {
        return instance;
    }

    public DropManager getDropManager() {
        return dropManager;
    }

    public GUIManager getGuiManager() {
        return guiManager;
    }

    public Set<UUID> getActivePlayers() {
        return activePlayers;
    }

    public boolean isActive(UUID uuid) {
        return activePlayers.contains(uuid);
    }

    public boolean toggleActive(UUID uuid) {
        if (activePlayers.contains(uuid)) {
            activePlayers.remove(uuid);
            return false;
        } else {
            activePlayers.add(uuid);
            return true;
        }
    }

    public String getMsg(String key) {
        String prefix = getConfig().getString("messages.prefix", "&8[&6sBI&8] ");
        String msg = getConfig().getString("messages." + key, "&cMessage not found: " + key);
        return colorize(prefix + msg);
    }

    public String getMsgRaw(String key) {
        String msg = getConfig().getString("messages." + key, "&cMessage not found: " + key);
        return colorize(msg);
    }

    public static String colorize(String text) {
        return text.replace("&", "§");
    }
}
