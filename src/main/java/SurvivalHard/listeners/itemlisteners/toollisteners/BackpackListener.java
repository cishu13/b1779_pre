package SurvivalHard.listeners.itemlisteners.toollisteners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.ChatColor;
import java.util.List;
import java.util.ArrayList;
import SurvivalHard.items.tools.Backpack;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.event.inventory.InventoryDragEvent;

public class BackpackListener implements Listener {
    private final Backpack backpack;
    private static final int BACKPACK_SIZE = 27; // 3x9 inventory
    private static final int MAX_STACK_SIZE = 256; // Customizable stack size
    private static final String BACKPACK_TITLE = "Backpack";

    public BackpackListener(Backpack backpack) {
        this.backpack = backpack;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item != null && backpack.isBackpack(item)) {
            // Prevent default action
            event.setCancelled(true);

            // Load contents from the backpack item
            Map<Integer, ItemStack> contents = backpack.getBackpackContents(item);

            // Create and populate inventory – compress each stack into a single display item with its amount shown in the lore
            Inventory backpackInv = Bukkit.createInventory(null, BACKPACK_SIZE, BACKPACK_TITLE);
            for (Map.Entry<Integer, ItemStack> entry : contents.entrySet()) {
                ItemStack original = entry.getValue();
                if (original == null || original.getType() == Material.AIR) {
                    continue;
                }

                int totalAmount = getStoredCount(original);

                ItemStack displayItem = original.clone();
                updateDisplayItem(displayItem, totalAmount);

                backpackInv.setItem(entry.getKey(), displayItem);
            }

            backpackInv.setMaxStackSize(MAX_STACK_SIZE);

            player.openInventory(backpackInv);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        // Remove vanilla functionality of backpack item
        if ((cursor != null && item != null) && (cursor.getType() != Material.AIR && item.getType() != Material.AIR) && (backpack.isBackpack(cursor) || backpack.isBackpack(item))) {
            event.setCancelled(true);
            return;
        }

        // Exit listener if not in a backpack UI
        if (!(event.getInventory().getHolder() == null && event.getView().getTitle().equals(BACKPACK_TITLE))) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        Inventory backpackInv = event.getInventory();

        // Cancel the default behaviour – we will manage everything manually
        event.setCancelled(true);

        boolean clickInsideBackpack = event.getClickedInventory() == backpackInv;

        if (clickInsideBackpack && (player.getItemOnCursor() == null
                || player.getItemOnCursor().getType() == Material.AIR)) {
            ItemStack displayItem = event.getCurrentItem();
            if (displayItem == null || displayItem.getType() == Material.AIR) {
                return;
            }

            int stored = getStoredCount(displayItem);
            if (stored <= 0) {
                return;
            }

            int maxPerStack = displayItem.getType().getMaxStackSize();

            int remaining = stored;
            while (remaining > 0) {
                int chunk = Math.min(maxPerStack, remaining);
                ItemStack chunkStack = getBaseItem(displayItem); // preserve full meta
                chunkStack.setAmount(chunk);
                Map<Integer, ItemStack> leftover = player.getInventory().addItem(chunkStack);
                if (!leftover.isEmpty()) {
                    int notFit = leftover.values().iterator().next().getAmount();
                    remaining = notFit + (remaining - chunk);
                    break;
                }
                remaining -= chunk;
            }
            stored = remaining;

            if (stored <= 0) {
                backpackInv.setItem(event.getSlot(), null);
            } else {
                updateDisplayItem(displayItem, stored);
                backpackInv.setItem(event.getSlot(), displayItem);
            }
            return; // Withdrawal handled
        }

        ItemStack sourceItem = null;

        sourceItem = event.getCurrentItem();
        if (sourceItem == null || sourceItem.getType() == Material.AIR)
            return;

        // Remove from player inventory manually
        event.getClickedInventory().setItem(event.getSlot(), null);

        if (sourceItem.getMaxStackSize() <= 1) {
            player.sendMessage("§cOnly stackable items are allowed in the backpack!");
            player.getInventory().addItem(sourceItem);
            return;
        }

        addItemToBackpack(player, backpackInv, sourceItem);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() == null && event.getView().getTitle().equals(BACKPACK_TITLE))) {
            return;
        }

        // Cancel default drag behaviour
        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        ItemStack dragged = event.getOldCursor();
        if (dragged == null || dragged.getType() == Material.AIR)
            return;

        // After cancelling, oldCursor still contains the items – clear it manually
        player.setItemOnCursor(null);

        addItemToBackpack(player, event.getInventory(), dragged);
    }

    private void addItemToBackpack(Player player, Inventory backpackInv, ItemStack toAdd) {
        int amountLeft = toAdd.getAmount();

        // 1) Merge into existing stacks of same material
        for (int i = 0; i < BACKPACK_SIZE && amountLeft > 0; i++) {
            ItemStack existing = backpackInv.getItem(i);
            if (existing == null || existing.getType() == Material.AIR)
                continue;

            if (itemsMatch(existing, toAdd)) { // compare by type + meta (ignoring counter)
                int existingCount = getStoredCount(existing);
                int space = MAX_STACK_SIZE - existingCount;
                if (space <= 0)
                    continue;

                int transfer = Math.min(space, amountLeft);
                existingCount += transfer;
                amountLeft -= transfer;
                updateDisplayItem(existing, existingCount);
                backpackInv.setItem(i, existing);
            }
        }

        // 2) Use empty slots – may need multiple if amountLeft still exceeds cap
        for (int i = 0; i < BACKPACK_SIZE && amountLeft > 0; i++) {
            ItemStack existing = backpackInv.getItem(i);
            if (existing != null && existing.getType() != Material.AIR)
                continue;

            int part = Math.min(MAX_STACK_SIZE, amountLeft);
            ItemStack display = toAdd.clone();
            updateDisplayItem(display, part);
            backpackInv.setItem(i, display);
            amountLeft -= part;
        }

        // 3) If still leftover, give back to player
        if (amountLeft > 0) {
            ItemStack leftoverStack = toAdd.clone();
            leftoverStack.setAmount(amountLeft);
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(leftoverStack);
            // If player's inventory also full, drop the items at player location
            if (!leftover.isEmpty()) {
                int remain = leftover.values().iterator().next().getAmount();
                ItemStack drop = toAdd.clone();
                drop.setAmount(remain);
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
    }

    // Get the amount of items stored in the backpack
    private int getStoredCount(ItemStack displayItem) {
        ItemMeta meta = displayItem.getItemMeta();
        if (meta != null && meta.getLore() != null && !meta.getLore().isEmpty()) {
            String first = ChatColor.stripColor(meta.getLore().get(0));
            Matcher m = Pattern.compile("x(\\d+)").matcher(first);
            if (m.find()) {
                try {
                    return Integer.parseInt(m.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return displayItem.getAmount();
    }

    // Update the display item with the new count
    private void updateDisplayItem(ItemStack item, int newCount) {
        if (newCount <= 0) {
            item.setAmount(0);
            return;
        }

        item.setAmount(1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            // Remove any previous counter line
            lore.removeIf(BackpackListener::isCountLine);
            // Prepend the updated counter
            lore.add(0, ChatColor.GRAY + "x" + newCount);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() == null && event.getView().getTitle().equals(BACKPACK_TITLE))) {
            return;
        }

        Player player = (Player) event.getPlayer();
        Inventory backpackInv = event.getInventory();

        // Find the backpack item in the player's inventory
        ItemStack backpackItem = findBackpackInInventory(player);
        if (backpackItem == null) {
            return;
        }

        Map<Integer, ItemStack> contents = new HashMap<>();

        for (int i = 0; i < BACKPACK_SIZE; i++) {
            ItemStack displayItem = backpackInv.getItem(i);
            if (displayItem == null || displayItem.getType() == Material.AIR) {
                continue;
            }

            int realAmount = getStoredCount(displayItem);

            ItemStack storedItem = displayItem.clone();
            updateDisplayItem(storedItem, realAmount);

            contents.put(i, storedItem);
        }

        backpack.setBackpackContents(backpackItem, contents);
    }

    private ItemStack findBackpackInInventory(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && backpack.isBackpack(item)) {
                return item;
            }
        }
        // Also check offhand
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (offhand != null && backpack.isBackpack(offhand)) {
            return offhand;
        }
        return null;
    }

    private static boolean isCountLine(String line) {
        return line != null && ChatColor.stripColor(line).matches("x\\d+");
    }

    private ItemStack getBaseItem(ItemStack item) {
        ItemStack base = item.clone();
        base.setAmount(1);
        ItemMeta meta = base.getItemMeta();
        if (meta != null && meta.hasLore()) {
            List<String> lore = new ArrayList<>(meta.getLore());
            lore.removeIf(BackpackListener::isCountLine);
            meta.setLore(lore.isEmpty() ? null : lore);
            base.setItemMeta(meta);
        }
        return base;
    }

    private boolean itemsMatch(ItemStack displayItem, ItemStack newItem) {
        return getBaseItem(displayItem).isSimilar(newItem);
    }
}