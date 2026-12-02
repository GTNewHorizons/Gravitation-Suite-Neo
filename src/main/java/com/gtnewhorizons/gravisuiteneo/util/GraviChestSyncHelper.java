package com.gtnewhorizons.gravisuiteneo.util;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2FPacketSetSlot;

public final class GraviChestSyncHelper {

    private GraviChestSyncHelper() {}

    /**
     * Immediately pushes the server's chestplate ItemStack to the client for {@code player.inventoryContainer} and
     * updates the container's cached stack copy. This keeps the client's ItemStack NBT ({@code isFlyActive},
     * {@code isLevitationActive}) in sync with chat messages and player capabilities even if another container is
     * currently open or the engine is toggled multiple times within a single server tick.
     */
    @SuppressWarnings("unchecked")
    public static void syncChestplateSlot(EntityPlayerMP player, ItemStack chestStack) {
        if (player == null || player.playerNetServerHandler == null || player.inventoryContainer == null) {
            return;
        }
        if (player.inventory.armorInventory[2] != chestStack) {
            return;
        }
        Container container = player.inventoryContainer;
        int chestInventoryIndex = player.inventory.mainInventory.length + 2;
        int chestSlotIndex = -1;
        for (int i = 0; i < container.inventorySlots.size(); i++) {
            Slot slot = (Slot) container.inventorySlots.get(i);
            if (slot.isSlotInInventory(player.inventory, chestInventoryIndex)) {
                chestSlotIndex = i;
                break;
            }
        }
        if (chestSlotIndex < 0) {
            return;
        }
        ItemStack copy = chestStack == null ? null : chestStack.copy();
        if (chestSlotIndex < container.inventoryItemStacks.size()) {
            container.inventoryItemStacks.set(chestSlotIndex, copy);
        }
        player.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(container.windowId, chestSlotIndex, copy));
    }
}
