package org.wayggstar.rPGCORE.orb

import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE
import net.kyori.adventure.key.Key
import org.bukkit.NamespacedKey

object OrbUtils {
    private val ORB_TYPE_KEY = NamespacedKey(RPGCORE.instance, "orb_type_key")
    private val ORB_LEVEL_KEY = NamespacedKey(RPGCORE.instance, "orb_level_key")

    fun isOrb(item: ItemStack): Boolean {
        return item.itemMeta?.persistentDataContainer?.has(ORB_TYPE_KEY, PersistentDataType.STRING) == true
    }

    fun isMasterOrb(item: ItemStack): Boolean {
        val level = item.itemMeta?.persistentDataContainer?.get(ORB_LEVEL_KEY, PersistentDataType.INTEGER) ?: 0
        return level == 4
    }

    fun getOrbType(item: ItemStack): OrbType? {
        val typeString = item.itemMeta?.persistentDataContainer?.get(ORB_TYPE_KEY, PersistentDataType.STRING) ?: return null
        return try { OrbType.valueOf(typeString) } catch (e: IllegalArgumentException) { null }
    }

    fun getOrbLevel(item: ItemStack): Int? {
        return item.itemMeta?.persistentDataContainer?.get(ORB_LEVEL_KEY, PersistentDataType.INTEGER)
    }
}