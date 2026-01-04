package org.wayggstar.rPGCORE.orb

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.wayggstar.rPGCORE.stat.StatDataManager

object OrbInventoryManager {

    const val INVENTORY_TITLE = "§8보주 관리함"
    private const val INVENTORY_SIZE = 27

    val ORB_SLOTS = listOf(11, 13, 15)

    val GUIDE_SLOTS = (0 until INVENTORY_SIZE).filter { it !in ORB_SLOTS }

    private lateinit var DECO_ITEM: ItemStack

    fun initialize() {
        DECO_ITEM = ItemStack(Material.GRAY_STAINED_GLASS_PANE).apply {
            val meta: ItemMeta = itemMeta ?: return@apply
            meta.setDisplayName("§7[보주 슬롯]")
            meta.lore = listOf("§f보주를 장착하여 캐릭터를 강화하세요.")
            itemMeta = meta
        }
    }

    fun getDecoItem(): ItemStack = DECO_ITEM.clone()

    fun getInventory(player: Player): Inventory {
        val holder = OrbInventoryHolder(player)
        val inventory = Bukkit.createInventory(
            holder,
            INVENTORY_SIZE,
            ChatColor.translateAlternateColorCodes('&', INVENTORY_TITLE)
        )
        holder.setInventory(inventory)

        val cached = StatDataManager.loadCachedOrbInventory(player)

        if (cached != null && cached.size == INVENTORY_SIZE) {
            inventory.contents = cached
        }

        for (slot in GUIDE_SLOTS) {
            val item = inventory.getItem(slot)
            if (item == null || item.type == Material.AIR) {
                inventory.setItem(slot, getDecoItem())
            }
        }

        return inventory
    }

    fun openInventory(player: Player) {
        player.openInventory(getInventory(player))
    }

    fun saveInventory(player: Player, inventory: Inventory) {
        StatDataManager.cacheOrbInventory(player, inventory)
        StatDataManager.recalculateAllStats(player)
    }
}