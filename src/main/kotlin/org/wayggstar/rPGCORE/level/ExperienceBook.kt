package org.wayggstar.rPGCORE.level

import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

object ExperienceBook {
    private const val EXP_TAG_KEY = "RPGCORE_ExperienceValue"

    /**
     * 경험치 북을 생성합니다.
     * @param expAmount 부여할 경험치 양
     * @param questName 아이템 설명에 들어갈 퀘스트/경로 이름 (예: "MQ 1 보상", "전직 퀘스트")
     */
    fun create(expAmount: Double, questName: String): ItemStack {
        val book = ItemStack(Material.BOOK)
        val meta: ItemMeta? = book.itemMeta

        val formattedExp = String.format("%,.0f", expAmount)

        meta?.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6경험의 서: &e$formattedExp EXP"))

        val lore = listOf(
            ChatColor.GRAY.toString() + "우클릭하여 경험치를 획득하십시오.",
            ChatColor.DARK_GRAY.toString() + "--------------------",
            ChatColor.WHITE.toString() + "획득 EXP: " + ChatColor.YELLOW.toString() + formattedExp + " EXP",
            ChatColor.WHITE.toString() + "획득 경로: " + ChatColor.AQUA.toString() + questName
        )
        meta?.lore = lore
        meta?.setLocalizedName(EXP_TAG_KEY + ":" + expAmount.toString())

        book.itemMeta = meta
        return book
    }

    fun getExpValue(item: ItemStack): Double? {
        val meta = item.itemMeta
        val localizedName = meta?.localizedName ?: return null

        if (localizedName.startsWith(EXP_TAG_KEY)) {
            val parts = localizedName.split(":")
            return parts.getOrNull(1)?.toDoubleOrNull()
        }
        return null
    }
}