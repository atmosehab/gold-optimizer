package com.goldmenace.goldoptimizer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

/** Inventory menu slots 5-45: armor, main inventory, hotbar, offhand. One swap per tick. */
public class KitLoader {
    public static final int FIRST = 5, LAST = 45;
    private static Config.Kit kit;
    private static int next;

    public static String key(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|" + stack.getHoverName().getString();
    }

    public static void start(Config.Kit target) {
        kit = target;
        next = FIRST;
    }

    public static void tick(Minecraft mc) {
        if (kit == null) return;
        if (mc.player == null || mc.gameMode == null || !(mc.screen instanceof InventoryScreen)) {
            kit = null;
            return;
        }
        InventoryMenu menu = mc.player.inventoryMenu;
        if (!menu.getCarried().isEmpty()) {
            kit = null;
            return;
        }
        while (next <= LAST) {
            int slot = next++;
            String wanted = kit.slots.get(slot);
            if (wanted == null) continue;
            ItemStack now = menu.getSlot(slot).getItem();
            if (!now.isEmpty() && key(now).equals(wanted)) continue;
            int from = find(menu, slot + 1, wanted);
            if (from < 0) continue;
            click(mc, menu, from);
            click(mc, menu, slot);
            click(mc, menu, from);
            return;
        }
        kit = null;
    }

    private static int find(InventoryMenu menu, int start, String wanted) {
        for (int i = start; i <= LAST; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (!s.isEmpty() && key(s).equals(wanted)) return i;
        }
        String id = wanted.substring(0, wanted.indexOf('|') + 1);
        for (int i = start; i <= LAST; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (!s.isEmpty() && key(s).startsWith(id)) return i;
        }
        return -1;
    }

    private static void click(Minecraft mc, InventoryMenu menu, int slot) {
        mc.gameMode.handleInventoryMouseClick(menu.containerId, slot, 0, ClickType.PICKUP, mc.player);
    }
}
