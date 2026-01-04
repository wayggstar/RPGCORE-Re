package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.ChatColor
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE

object ItemUtils {
    private val RPG_TYPE_KEY = NamespacedKey(RPGCORE.instance, "rpg-item-type")
    private val ENHANCE_LEVEL_KEY = NamespacedKey(RPGCORE.instance, "enhance-level")
    private fun STAT_KEY(stat: String) = NamespacedKey(RPGCORE.instance, "stat_$stat")
    private fun REQ_KEY(req: String) = NamespacedKey(RPGCORE.instance, "req_$req")
    private fun ID_KEY() = NamespacedKey(RPGCORE.instance, "item-id")

    fun getItemType(item: ItemStack): RPGItemType? {
        val typeName = item.itemMeta?.persistentDataContainer?.get(RPG_TYPE_KEY, PersistentDataType.STRING) ?: return null
        return try { RPGItemType.valueOf(typeName) } catch (e: IllegalArgumentException) { null }
    }
    fun getItemId(item: ItemStack): String? = item.itemMeta?.persistentDataContainer?.get(ID_KEY(), PersistentDataType.STRING)
    fun getEnhanceLevel(item: ItemStack): Int = item.itemMeta?.persistentDataContainer?.get(ENHANCE_LEVEL_KEY, PersistentDataType.INTEGER) ?: 0
    fun getNBTStatValue(item: ItemStack, statKey: String): Double = item.itemMeta?.persistentDataContainer?.get(STAT_KEY(statKey), PersistentDataType.DOUBLE) ?: 0.0
    fun getNBTRequirementValue(item: ItemStack, reqKey: String): Double = item.itemMeta?.persistentDataContainer?.get(REQ_KEY(reqKey), PersistentDataType.DOUBLE) ?: 0.0

    private fun setNBTAndPreserveType(item: ItemStack, key: NamespacedKey, dataType: PersistentDataType<*, *>, value: Any) {
        val meta = item.itemMeta ?: return
        val container = meta.persistentDataContainer

        val itemType = getItemType(item)

        @Suppress("UNCHECKED_CAST")
        container.set(key, dataType as PersistentDataType<Any, Any>, value)

        if (itemType != null) {
            container.set(RPG_TYPE_KEY, PersistentDataType.STRING, itemType.name)
        } else {
            RPGCORE.instance.logger.warning("§6[ItemUtils:Set] NBT 설정 중 RPG 타입 NBT 키가 누락되었습니다! Item ID: ${getItemId(item)}")
        }

        item.itemMeta = meta
        RPGCORE.instance.logger.info("§6[ItemUtils:Set] NBT 설정 완료: 키=${key.key}, 값=${value}")
    }

    fun setEnhanceLevel(item: ItemStack, level: Int) { setNBTAndPreserveType(item, ENHANCE_LEVEL_KEY, PersistentDataType.INTEGER, level) }
    fun setNBTStatValue(item: ItemStack, statKey: String, value: Double) { setNBTAndPreserveType(item, STAT_KEY(statKey), PersistentDataType.DOUBLE, value) }
    fun setNBTRequirementValue(item: ItemStack, reqKey: String, value: Double) { setNBTAndPreserveType(item, REQ_KEY(reqKey), PersistentDataType.DOUBLE, value) }
    fun setItemType(item: ItemStack, type: RPGItemType) {
        val meta = item.itemMeta ?: return
        meta.persistentDataContainer.set(RPG_TYPE_KEY, PersistentDataType.STRING, type.name)
        item.itemMeta = meta
    }
    fun setItemId(item: ItemStack, id: String) {
        setNBTAndPreserveType(item, ID_KEY(), PersistentDataType.STRING, id)
    }

    fun updateLore(item: ItemStack) {
        val meta = item.itemMeta ?: return
        val id = getItemId(item) ?: return
        if (getItemType(item) != RPGItemType.EQUIPMENT) return
        val itemData = ItemDataLoader.getItemById(id) ?: return

        val enhanceLevel = getEnhanceLevel(item)
        RPGCORE.instance.logger.info("§d[LoreUpdate] 아이템 ${id}: 강화 레벨 읽기 값 = +${enhanceLevel}")

        val currentValues = mutableMapOf<String, Double>()

        itemData.stats.keys.forEach { key ->
            val statValue = getNBTStatValue(item, key)
            currentValues[key] = statValue
            RPGCORE.instance.logger.info("§d[LoreUpdate] 스탯 ${key} 읽기 값: ${statValue}")
        }

        itemData.requiremnets.keys.forEach { key ->
            val reqValue = getNBTRequirementValue(item, key)
            currentValues["REQ_$key"] = reqValue
            RPGCORE.instance.logger.info("§d[LoreUpdate] 요구 조건 ${key} 읽기 값: ${reqValue}")
        }

        currentValues["ENHANCE_LEVEL"] = enhanceLevel.toDouble()

        val replacedLore = itemData.lore.map { line ->
            var replaced = ChatColor.translateAlternateColorCodes('&', line)

            currentValues.forEach { (key, value) ->
                val loreKey = key.lowercase().replace('_', '-')

                val finalLoreKey = if (key.startsWith("REQ_")) "${key.removePrefix("REQ_").lowercase().replace('_', '-')}-req" else loreKey

                val formatted = if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(value)

                replaced = replaced.replace("{$key}", formatted)
                replaced = replaced.replace("{$loreKey}", formatted)
                replaced = replaced.replace("{$finalLoreKey}", formatted)
            }
            replaced
        }.toMutableList()

        if (itemData.bind == true) {replacedLore.add(ChatColor.YELLOW.toString() + "귀속됨")}

        if (enhanceLevel > 0) {
            replacedLore.add(ChatColor.YELLOW.toString() + "현재 강화 횟수: §6+${enhanceLevel}§r")
        }

        meta.lore = replacedLore
        item.itemMeta = meta
        RPGCORE.instance.logger.info("§a[LoreUpdate] 아이템 ${id}의 로어 업데이트 및 최종 저장 완료.")
    }
}