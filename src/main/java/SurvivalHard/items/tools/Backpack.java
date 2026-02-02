package SurvivalHard.items.tools;

import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.ChatColor;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import SurvivalHard.SurvivalHard;

// Add imports for serialization
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import org.bukkit.persistence.PersistentDataContainer;

public class Backpack {

    // Create a NamespacedKey for the tool type
    private final NamespacedKey TOOL_TYPE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "tool_type");
    private final Gson gson = new GsonBuilder().create();

    public ItemStack createBackpack() {
        ItemStack item = new ItemStack(Material.BUNDLE);
        ItemMeta meta = item.getItemMeta();

        // Set display name
        meta.setDisplayName(ChatColor.GOLD + "Backpack");

        // Create lore
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "A magical backpack that provides");
        lore.add(ChatColor.GRAY + "extra storage space for your adventures.");
        lore.add("");
        lore.add(ChatColor.YELLOW + "Right-click to open backpack");
        lore.add("");
        lore.add(ChatColor.GOLD + "Capacity: " + ChatColor.GREEN + "27 slots");
        lore.add(ChatColor.GOLD + "Weight: " + ChatColor.RED + "Light");
        lore.add("");
        lore.add(ChatColor.DARK_PURPLE + "Special Tool");

        meta.setLore(lore);

        // Add metadata to identify this as a backpack tool
        meta.getPersistentDataContainer().set(TOOL_TYPE_KEY, PersistentDataType.STRING, "backpack");

        item.setItemMeta(meta);
        return item;
    }

    public boolean isBackpack(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Check if the item has backpack metadata
            return meta.getPersistentDataContainer().has(TOOL_TYPE_KEY, PersistentDataType.STRING) &&
                    "backpack".equals(meta.getPersistentDataContainer().get(TOOL_TYPE_KEY, PersistentDataType.STRING));
        }
        return false;
    }

    public String getToolType(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Get the tool type from metadata
            return meta.getPersistentDataContainer().get(TOOL_TYPE_KEY, PersistentDataType.STRING);
        }
        return null;
    }

    // Modified to use ItemStack.serialize() for each item in the map
    public Map<Integer, ItemStack> getBackpackContents(ItemStack backpackItem) {
        ItemMeta meta = backpackItem.getItemMeta();
        if (meta == null)
            return new HashMap<>();

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        NamespacedKey contentsKey = new NamespacedKey(SurvivalHard.getInstance(), "backpack_contents");

        if (!pdc.has(contentsKey, PersistentDataType.STRING)) {
            return new HashMap<>();
        }

        String encoded = pdc.get(contentsKey, PersistentDataType.STRING);
        if (encoded == null)
            return new HashMap<>();

        try {
            Map<Integer, ItemStack> contents = new HashMap<>();
            String[] slotData = encoded.split(";");

            for (String data : slotData) {
                if (data.isEmpty())
                    continue;

                String[] parts = data.split(":", 2);
                if (parts.length == 2) {
                    int slot = Integer.parseInt(parts[0]);
                    String itemData = parts[1];

                    if (!itemData.equals("null")) {
                        Type mapType = new TypeToken<Map<String, Object>>() {
                        }.getType();
                        Map<String, Object> itemMap = gson.fromJson(itemData, mapType);
                        ItemStack item = ItemStack.deserialize(itemMap);
                        contents.put(slot, item);
                    }
                }
            }

            return contents;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    // Modified to use ItemStack.serialize() for each item in the map
    public void setBackpackContents(ItemStack backpackItem, Map<Integer, ItemStack> contents) {
        ItemMeta meta = backpackItem.getItemMeta();
        if (meta == null)
            return;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        NamespacedKey contentsKey = new NamespacedKey(SurvivalHard.getInstance(), "backpack_contents");

        try {
            StringBuilder encoded = new StringBuilder();

            for (Map.Entry<Integer, ItemStack> entry : contents.entrySet()) {
                int slot = entry.getKey();
                ItemStack item = entry.getValue();

                if (encoded.length() > 0) {
                    encoded.append(";");
                }

                if (item == null) {
                    encoded.append(slot).append(":null");
                } else {
                    Map<String, Object> itemMap = item.serialize();
                    String itemData = gson.toJson(itemMap);
                    encoded.append(slot).append(":").append(itemData);
                }
            }

            pdc.set(contentsKey, PersistentDataType.STRING, encoded.toString());
            backpackItem.setItemMeta(meta);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper method to get an item from a specific slot
    public ItemStack getItemAtSlot(ItemStack backpackItem, int slot) {
        Map<Integer, ItemStack> contents = getBackpackContents(backpackItem);
        return contents.getOrDefault(slot, null);
    }

    // Helper method to set an item at a specific slot
    public void setItemAtSlot(ItemStack backpackItem, int slot, ItemStack item) {
        Map<Integer, ItemStack> contents = getBackpackContents(backpackItem);
        if (item == null) {
            contents.remove(slot);
        } else {
            contents.put(slot, item);
        }
        setBackpackContents(backpackItem, contents);
    }

    // Helper method to remove an item from a specific slot
    public void removeItemAtSlot(ItemStack backpackItem, int slot) {
        setItemAtSlot(backpackItem, slot, null);
    }

    // Helper method to get all occupied slots
    public List<Integer> getOccupiedSlots(ItemStack backpackItem) {
        Map<Integer, ItemStack> contents = getBackpackContents(backpackItem);
        return new ArrayList<>(contents.keySet());
    }

    // Helper method to check if a slot is occupied
    public boolean isSlotOccupied(ItemStack backpackItem, int slot) {
        Map<Integer, ItemStack> contents = getBackpackContents(backpackItem);
        return contents.containsKey(slot) && contents.get(slot) != null;
    }
}