package org.wayggstar.rPGCORE.rpgItems.enhancement

import org.bukkit.Bukkit
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import org.bukkit.Material
import org.bukkit.ChatColor
import org.bukkit.inventory.meta.ItemMeta

class EnhancementGUI : InventoryHolder {

    private val inventory: Inventory = Bukkit.createInventory(this, 9, "§8§l[ §f강화 인터페이스 §8§l]")

    init {
        val filler = createGuiItem(Material.GRAY_STAINED_GLASS_PANE, " ")

        // 배경 및 안내 아이템 배치
        inventory.setItem(0, createGuiItem(
            Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            "§b아이템 입력 (SLOT 1)"
        ))

        inventory.setItem(2, createGuiItem(
            Material.YELLOW_STAINED_GLASS_PANE,
            "§6강화 주문서 (SLOT 3)"
        ))

        inventory.setItem(4, filler)

        inventory.setItem(6, createGuiItem(
            Material.RED_STAINED_GLASS_PANE,
            "§c강화 진행중..."
        ))

        inventory.setItem(8, createGuiItem(
            Material.LIME_STAINED_GLASS_PANE,
            "§a결과 출력 (SLOT 7)"
        ))

        // 강화 시작 버튼 (5번 슬롯)
        val enhanceButton = createGuiItem(
            Material.ANVIL,
            "§a§l강화 시작!",
            listOf(
                "§7아이템과 강화서를 배치하고",
                "§7클릭하여 강화를 시도합니다.",
                "§c(강화 실패 시 아이템은 유지됩니다)"
            )
        )
        inventory.setItem(5, enhanceButton)
    }

    private fun createGuiItem(material: Material, name: String, lore: List<String> = emptyList()): ItemStack {
        val item = ItemStack(material)
        val meta: ItemMeta = item.itemMeta ?: return item
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name))
        meta.lore = lore.map { ChatColor.translateAlternateColorCodes('&', it) }
        item.itemMeta = meta
        return item
    }

    override fun getInventory(): Inventory {
        return inventory
    }
}