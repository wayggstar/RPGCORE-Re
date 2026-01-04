package org.wayggstar.rPGCORE.orb

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.RPGCORE.Companion.DEBUG_MODE
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.tasks.RegenerationTask

class OrbInventoryListener : Listener {

    private fun debugLog(message: String) {
        if (DEBUG_MODE) {
            Bukkit.getLogger().info("[OrbInvDebug] $message")
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val inventory = event.inventory

        if (inventory.holder !is OrbInventoryHolder) return

        val clickedSlot = event.slot
        val clickedInventory = event.clickedInventory ?: return
        val isOrbSlot = OrbInventoryManager.ORB_SLOTS.contains(clickedSlot)

        debugLog("Player: ${player.name}, Slot: $clickedSlot, Type: ${event.click}, Shift: ${event.isShiftClick}")

        event.isCancelled = true

        if (event.isShiftClick) {
            handleShiftClickAttempt(event, player, inventory)
            return
        }

        if (clickedInventory == inventory) {

            if (OrbInventoryManager.GUIDE_SLOTS.contains(clickedSlot)) {
                player.updateInventoryLater(1L)
                return
            }

            if (isOrbSlot) {
                handleOrbSlotExtraction(player, inventory, clickedSlot)
                return
            }
        }
    }

    private fun handleOrbSlotExtraction(player: Player, orbInventory: Inventory, clickedSlot: Int) {
        val currentItem = orbInventory.getItem(clickedSlot)
        if (currentItem == null || currentItem.type.isAir) return

        val itemToMove = currentItem.clone()
        val remaining = player.inventory.addItem(itemToMove).values

        if (remaining.isEmpty()) {
            orbInventory.setItem(clickedSlot, null)
        } else {
            orbInventory.setItem(clickedSlot, remaining.first())
        }

        OrbInventoryManager.saveInventory(player, orbInventory)
        OrbEffectApplier.apply(player, orbInventory.contents)
        RegenerationTask.applyRegen(player)
        StatDataManager.recalculateAllStats(player)
        player.updateInventoryLater(1L)
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onInventoryDrag(event: InventoryDragEvent) {
        if (event.inventory.holder is OrbInventoryHolder) {
            val inventorySlots = event.rawSlots.filter { it < event.inventory.size }

            if (inventorySlots.any { it in OrbInventoryManager.GUIDE_SLOTS || it in OrbInventoryManager.ORB_SLOTS }) {
                event.isCancelled = true
                (event.whoClicked as? Player)?.sendMessage("§c[!] 보주 인벤토리에서는 드래그를 사용할 수 없습니다.")
                (event.whoClicked as? Player)?.updateInventoryLater(1L)
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onInventoryClose(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return

        if (event.inventory.holder is OrbInventoryHolder) {
            OrbInventoryManager.saveInventory(player, event.inventory)
            StatDataManager.recalculateAllStats(player)
            RegenerationTask.applyRegen(player)
        }
    }

    private fun handleShiftClickAttempt(event: InventoryClickEvent, player: Player, orbInventory: Inventory) {
        val itemToMove = event.currentItem ?: return
        val currentInventory = event.clickedInventory ?: return

        if (!OrbUtils.isOrb(itemToMove)) {
            player.updateInventoryLater(1L)
            player.sendMessage("§c[!] 보주만 장착 가능합니다.")
            return
        }

        if (currentInventory.type == InventoryType.PLAYER) {
            val targetSlot = findEmptyOrbSlot(orbInventory)
            if (targetSlot != null) {
                if (!isAttemptValid(player, orbInventory, targetSlot, itemToMove)) {
                    player.sendMessage("§c[!] 장착 규칙을 위반하여 보주를 장착할 수 없습니다.")
                    player.updateInventoryLater(1L)
                    return
                }

                event.currentItem = null
                orbInventory.setItem(targetSlot, itemToMove)
                OrbInventoryManager.saveInventory(player, orbInventory)
                StatDataManager.recalculateAllStats(player)
                RegenerationTask.applyRegen(player)
            } else {
                player.sendMessage("§c[!] 보주를 장착할 빈 슬롯이 없습니다.")
                player.updateInventoryLater(1L)
            }
        } else if (currentInventory.holder is OrbInventoryHolder) {
            if (OrbInventoryManager.ORB_SLOTS.contains(event.slot)) {
                val remaining = player.inventory.addItem(itemToMove).values
                if (remaining.isEmpty()) {
                    orbInventory.setItem(event.slot, null)
                } else {
                    orbInventory.setItem(event.slot, remaining.first())
                }
                OrbInventoryManager.saveInventory(player, orbInventory)
                StatDataManager.recalculateAllStats(player)
                RegenerationTask.applyRegen(player)
                player.updateInventoryLater(1L)
            }
        }
    }

    private fun isAttemptValid(player: Player, inventory: Inventory, targetSlot: Int, itemToPlace: ItemStack): Boolean {
        var masterOrbCount = 0
        val equippedOrbTypes = mutableSetOf<String>()

        for (slot in OrbInventoryManager.ORB_SLOTS) {
            val item = if (slot == targetSlot) itemToPlace else inventory.getItem(slot)
            if (item == null || item.type.isAir) continue

            val orbType = OrbUtils.getOrbType(item) ?: continue
            val itemId = orbType.name
            val level = OrbUtils.getOrbLevel(item) ?: 0

            if (level == 4) {
                masterOrbCount++
                if (masterOrbCount > 1) return false
            }

            if (equippedOrbTypes.contains(itemId)) return false
            equippedOrbTypes.add(itemId)
        }
        return true
    }

    private fun findEmptyOrbSlot(inventory: Inventory): Int? {
        return OrbInventoryManager.ORB_SLOTS.firstOrNull { slot ->
            inventory.getItem(slot) == null || inventory.getItem(slot)?.type?.isAir == true
        }
    }

    private fun Player.updateInventoryLater(delay: Long) {
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            this.updateInventory()
        }, delay)
    }
}