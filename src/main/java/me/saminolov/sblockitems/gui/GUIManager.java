package me.saminolov.sblockitems.gui;

import me.saminolov.sblockitems.SBlockItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GUIManager {

    private final SBlockItems plugin;
    // Tracks current page per player
    private final Map<UUID, Integer> playerPages = new HashMap<>();

    public static final int GUI_SIZE = 54;
    public static final int ITEMS_PER_PAGE = 45; // slots 0-44
    public static final int SLOT_PREV = 45;
    public static final int SLOT_NEXT = 53;
    public static final int SLOT_ADD = 49;
    public static final int SLOT_INFO = 47;
    public static final int SLOT_CLOSE = 51;

    public GUIManager(SBlockItems plugin) {
        this.plugin = plugin;
    }

    public void openGUI(Player player, int page) {
        List<ItemStack> drops = plugin.getDropManager().getDropItems();
        int totalPages = Math.max(1, (int) Math.ceil(drops.size() / (double) ITEMS_PER_PAGE));
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        playerPages.put(player.getUniqueId(), page);

        String title = SBlockItems.colorize(plugin.getConfig().getString("gui.title", "&8[&6sBI&8] &eНастройка предметов"))
                + (totalPages > 1 ? SBlockItems.colorize(" &7[" + (page + 1) + "/" + totalPages + "]") : "");

        Inventory gui = Bukkit.createInventory(null, GUI_SIZE, title);

        // Fill items for current page
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, drops.size());
        for (int i = start; i < end; i++) {
            ItemStack display = drops.get(i).clone();
            // Append lore hint
            ItemMeta meta = display.hasItemMeta() ? display.getItemMeta() : Bukkit.getItemFactory().getItemMeta(display.getType());
            if (meta != null) {
                List<String> lore = meta.hasLore() ? meta.getLore() : new java.util.ArrayList<>();
                lore.add(SBlockItems.colorize("&7&m-----------"));
                lore.add(SBlockItems.colorize("&cКлик &7— удалить из списка"));
                meta.setLore(lore);
                display.setItemMeta(meta);
            }
            gui.setItem(i - start, display);
        }

        // Border row (slots 45-53)
        fillBorder(gui);

        // Prev page
        if (page > 0) {
            gui.setItem(SLOT_PREV, makeButton(Material.ARROW,
                    SBlockItems.colorize("&e← Назад"),
                    Arrays.asList(SBlockItems.colorize("&7Страница " + page))));
        } else {
            gui.setItem(SLOT_PREV, makeFiller(Material.GRAY_STAINED_GLASS_PANE));
        }

        // Info button
        gui.setItem(SLOT_INFO, makeButton(Material.BOOK,
                SBlockItems.colorize("&6Информация"),
                Arrays.asList(
                        SBlockItems.colorize("&7Предметов в списке: &e" + drops.size()),
                        SBlockItems.colorize("&7Возьмите предмет в руку"),
                        SBlockItems.colorize("&7и нажмите &e[Добавить]&7.")
                )));

        // Add button
        gui.setItem(SLOT_ADD, makeButton(Material.LIME_STAINED_GLASS_PANE,
                SBlockItems.colorize("&a+ Добавить предмет из руки"),
                Arrays.asList(
                        SBlockItems.colorize("&7Возьмите любой предмет"),
                        SBlockItems.colorize("&7в руку и нажмите сюда.")
                )));

        // Close button
        gui.setItem(SLOT_CLOSE, makeButton(Material.BARRIER,
                SBlockItems.colorize("&cЗакрыть"),
                Arrays.asList(SBlockItems.colorize("&7Закрыть меню"))));

        // Next page
        if (page < totalPages - 1) {
            gui.setItem(SLOT_NEXT, makeButton(Material.ARROW,
                    SBlockItems.colorize("&eВперёд →"),
                    Arrays.asList(SBlockItems.colorize("&7Страница " + (page + 2)))));
        } else {
            gui.setItem(SLOT_NEXT, makeFiller(Material.GRAY_STAINED_GLASS_PANE));
        }

        player.openInventory(gui);
    }

    private void fillBorder(Inventory gui) {
        for (int i = 45; i <= 53; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, makeFiller(Material.BLACK_STAINED_GLASS_PANE));
            }
        }
    }

    private ItemStack makeButton(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack makeFiller(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            item.setItemMeta(meta);
        }
        return item;
    }

    public int getPage(UUID uuid) {
        return playerPages.getOrDefault(uuid, 0);
    }

    public void removePage(UUID uuid) {
        playerPages.remove(uuid);
    }

    public boolean isGUI(Inventory inv) {
        if (inv == null || inv.getHolder() != null) return false;
        String title = inv.getType().getDefaultTitle();
        // We match by size and title prefix
        return inv.getSize() == GUI_SIZE;
    }

    public boolean isOurGUI(String title) {
        String guiTitle = SBlockItems.colorize(plugin.getConfig().getString("gui.title", "&8[&6sBI&8] &eНастройка предметов"));
        return title.startsWith(guiTitle);
    }
}
