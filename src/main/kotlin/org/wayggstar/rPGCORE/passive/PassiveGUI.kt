package org.wayggstar.rPGCORE.passive

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack

class PassiveGUI : Listener {
    fun open(player: Player) {
        val all = PassiveRegistry.getAll()
        val inv = Bukkit.createInventory(null, 54, "§0보유 패시브 목록")
        val data = PassivePlayerDataManager.get(player)

        all.forEachIndexed { i, node ->
            val learned = data.learned.contains(node.id)
            val item = ItemStack(if (learned) Material.NETHER_STAR else Material.GRAY_DYE)
            val meta = item.itemMeta!!

            meta.setDisplayName(if (learned) "§e${node.name}" else "§7${node.name}")
            val lore = mutableListOf<String>()

            if (learned) {
                node.description.forEach { lore.add("§f$it") }
                if (data.metadata.containsKey("${node.id}_공격")) lore.add("§6누적 공격: +${data.metadata["${node.id}_공격"]?.toInt()}")
                lore.add("")
                lore.add("§a● 활성화됨")
            } else {
                lore.add("§8§kHIDDEN_PASSIVE")
                lore.add("§7아직 이 힘을 깨우치지 못했습니다.")
                lore.add("")
                lore.add("§c○ 미획득")
            }

            meta.lore = lore
            item.itemMeta = meta
            inv.setItem(i, item)
        }
        player.openInventory(inv)
    }

    @EventHandler fun onClick(e: InventoryClickEvent) { if (e.view.title == "§0보유 패시브 목록") e.isCancelled = true }
}