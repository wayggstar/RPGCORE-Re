package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.ChatColor
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE

object ScrollBuilder {

    fun build(scrollData: EnhancementScrollData): ItemStack {
        val item = ItemStack(scrollData.material)
        val meta = item.itemMeta ?: return item

        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', scrollData.displayName))
        meta.lore = scrollData.lore.map { ChatColor.translateAlternateColorCodes('&', it) }.toMutableList()

        scrollData.customModelData?.let {
            meta.setCustomModelData(it)
        }

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "item-id"),
            PersistentDataType.STRING,
            scrollData.id
        )

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "rpg-item-type"),
            PersistentDataType.STRING,
            RPGItemType.SCROLL.name
        )

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "scroll_rate"),
            PersistentDataType.DOUBLE,
            scrollData.successRate
        )

        if (scrollData.bind == true) {
            val currentLore = meta.lore ?: mutableListOf()
            currentLore.add(ChatColor.YELLOW.toString() + "귀속됨")
            meta.lore = currentLore
        }

        item.itemMeta = meta
        return item
    }
}