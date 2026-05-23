package me.saminolov.sblockitems.listeners;

import me.saminolov.sblockitems.SBlockItems;
import me.saminolov.sblockitems.gui.GUIManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GUIListener implements Listener {

    private final SBlockItems plugin;
    private final GUIManager guiManager;

    public GUIListener(SBlockItems plugin) {
        this.plugin = plugin;
        this.guiManager = plugin.getGuiManager();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // Detect our GUI by title
        String title = event.getView().getTitle();
        if (!guiManager.isOurGUI(title)) return;

        event.setCancelled(true);

        int slot = event.getRawSlot();

        // Clicked outside inventory bounds
        if (slot < 0 || slot >= GUIManager.GUI_SIZE) return;

        int page = guiManager.getPage(player.getUniqueId());

        // CLOSE button
        if (slot == GUIManager.SLOT_CLOSE) {
            player.closeInventory();
            return;
        }

        // ADD button
        if (slot == GUIManager.SLOT_ADD) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand == null || hand.getType() == Material.AIR) {
                player.sendMessage(plugin.getMsg("no-item"));
                return;
            }
            ItemStack toAdd = hand.clone();
            toAdd.setAmount(1); // add with amount 1, player can adjust in config
            plugin.getDropManager().addDrop(toAdd);
            String itemName = toAdd.hasItemMeta() && toAdd.getItemMeta().hasDisplayName()
                    ? toAdd.getItemMeta().getDisplayName()
                    : SBlockItems.colorize("&f" + prettify(toAdd.getType().name()));
            player.sendMessage(plugin.getMsg("item-added").replace("{item}", itemName));
            guiManager.openGUI(player, page);
            return;
        }

        // PREV page button
        if (slot == GUIManager.SLOT_PREV) {
            if (page > 0) guiManager.openGUI(player, page - 1);
            return;
        }

        // NEXT page button
        if (slot == GUIManager.SLOT_NEXT) {
            guiManager.openGUI(player, page + 1);
            return;
        }

        // INFO button — do nothing
        if (slot == GUIManager.SLOT_INFO) return;

        // Clicked an item slot (0-44) — remove from list
        if (slot < GUIManager.ITEMS_PER_PAGE) {
            List<ItemStack> drops = plugin.getDropManager().getDropItems();
            int realIndex = page * GUIManager.ITEMS_PER_PAGE + slot;
            if (realIndex >= drops.size()) return;

            ItemStack removed = drops.get(realIndex);
            String itemName = removed.hasItemMeta() && removed.getItemMeta().hasDisplayName()
                    ? removed.getItemMeta().getDisplayName()
                    : SBlockItems.colorize("&f" + prettify(removed.getType().name()));
            plugin.getDropManager().removeDrop(realIndex);
            player.sendMessage(plugin.getMsg("item-removed").replace("{item}", itemName));
            guiManager.openGUI(player, page);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (guiManager.isOurGUI(title)) {
            guiManager.removePage(player.getUniqueId());
        }
    }

    private String prettify(String enumName) {
        String[] words = enumName.split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(word.charAt(0)).append(word.substring(1).toLowerCase());
        }
        return sb.toString();
    }
}
