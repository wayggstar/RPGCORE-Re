package org.wayggstar.rPGCORE.orb

import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class OrbInventoryHolder(val player: Player) : InventoryHolder {

    private lateinit var inv: Inventory

    fun setInventory(inventory: Inventory) {
        this.inv = inventory
    }

    override fun getInventory(): Inventory {
        return inv
    }
}