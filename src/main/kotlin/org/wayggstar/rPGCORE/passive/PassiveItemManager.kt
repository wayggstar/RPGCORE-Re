package org.wayggstar.rPGCORE.passive

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.stat.StatDataManager

class PassiveItemManager : Listener {
    private val key = NamespacedKey(RPGCORE.instance, "passive_id")

    fun createPassiveItem(id: String): ItemStack? {
        val node = PassiveRegistry.getPassive(id) ?: return null
        val item = ItemStack(Material.ENCHANTED_BOOK)
        val meta = item.itemMeta ?: return null

        meta.setDisplayName("§6[패시브 서] §f${node.name}")
        meta.lore = listOf("§7우클릭하여 신비한 힘을 깨우칩니다.")

        meta.persistentDataContainer.set(key, PersistentDataType.STRING, id)
        item.itemMeta = meta
        return item
    }

    @EventHandler
    fun onInteract(e: PlayerInteractEvent) {
        if (e.action != Action.RIGHT_CLICK_AIR && e.action != Action.RIGHT_CLICK_BLOCK) return
        val item = e.item ?: return
        val id = item.itemMeta?.persistentDataContainer?.get(key, PersistentDataType.STRING) ?: return

        e.isCancelled = true
        val player = e.player
        val data = PassivePlayerDataManager.get(player)

        if (data.learned.contains(id)) {
            player.sendMessage("§c이미 깨우친 패시브입니다.")
            return
        }

        data.learned.add(id)
        item.amount -= 1
        player.sendMessage("§a새로운 힘 [${PassiveRegistry.getPassive(id)?.name}]을(를) 얻었습니다!")
        StatDataManager.recalculateAllStats(player)
    }
}