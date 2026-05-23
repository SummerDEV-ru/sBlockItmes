package me.saminolov.sblockitems.listeners;

import me.saminolov.sblockitems.SBlockItems;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {

    private final SBlockItems plugin;

    public BlockBreakListener(SBlockItems plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.isActive(event.getPlayer().getUniqueId())) return;
        if (plugin.getDropManager().getDropItems().isEmpty()) return;
        plugin.getDropManager().giveDrop(event.getPlayer());
    }
}
