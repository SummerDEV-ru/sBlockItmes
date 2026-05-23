package me.saminolov.sblockitems.managers;

import me.saminolov.sblockitems.SBlockItems;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DropManager {

    private final SBlockItems plugin;
    private final List<ItemStack> dropItems = new ArrayList<>();

    public DropManager(SBlockItems plugin) {
        this.plugin = plugin;
        loadDrops();
    }

    public void loadDrops() {
        dropItems.clear();
        List<Map<?, ?>> rawList = plugin.getConfig().getMapList("drops");
        for (Map<?, ?> map : rawList) {
            try {
                String materialName = (String) map.get("material");
                int amount = map.containsKey("amount") ? (int) map.get("amount") : 1;
                String displayName = map.containsKey("display-name") ? (String) map.get("display-name") : null;

                Material material = Material.matchMaterial(materialName);
                if (material == null || material == Material.AIR) continue;

                ItemStack item = new ItemStack(material, amount);
                if (displayName != null && !displayName.isEmpty()) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(SBlockItems.colorize(displayName));
                        item.setItemMeta(meta);
                    }
                }
                dropItems.add(item);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load drop entry: " + e.getMessage());
            }
        }
        plugin.getLogger().info("Loaded " + dropItems.size() + " drop item(s).");
    }

    public void saveDrops() {
        List<Map<String, Object>> rawList = new ArrayList<>();
        for (ItemStack item : dropItems) {
            Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("material", item.getType().name());
            map.put("amount", item.getAmount());
            if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                map.put("display-name", item.getItemMeta().getDisplayName().replace("§", "&"));
            }
            rawList.add(map);
        }
        plugin.getConfig().set("drops", rawList);
        plugin.saveConfig();
    }

    public List<ItemStack> getDropItems() {
        return dropItems;
    }

    public boolean addDrop(ItemStack item) {
        ItemStack copy = item.clone();
        dropItems.add(copy);
        saveDrops();
        return true;
    }

    public boolean removeDrop(int index) {
        if (index < 0 || index >= dropItems.size()) return false;
        dropItems.remove(index);
        saveDrops();
        return true;
    }

    public void giveDrop(org.bukkit.entity.Player player) {
        if (dropItems.isEmpty()) return;
        ItemStack item = dropItems.get(new java.util.Random().nextInt(dropItems.size())).clone();
        player.getInventory().addItem(item).forEach((slot, leftover) ->
                player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }
}
