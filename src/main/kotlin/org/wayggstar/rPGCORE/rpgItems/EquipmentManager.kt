package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.mana.ManaManager
import org.wayggstar.rPGCORE.rpgItems.ItemDataLoader
import org.wayggstar.rPGCORE.rpgItems.ItemUtils
import org.wayggstar.rPGCORE.stat.StatApplier
import org.wayggstar.rPGCORE.stat.StatDataManager
import java.util.UUID
import java.util.logging.Level

object EquipmentManager {

    private val METADATA_STAT_KEYS = listOf(
        "attack-damage", "defense", "dodge-chance", "crit-chance",
        "armor-penetration", "life-steal", "lifesteal-percent", "magic-damage"
    )

    private const val EQUIP_SOURCE_PREFIX = "EQUIP"

    private fun getHookUUID(key: String): UUID = UUID.nameUUIDFromBytes(key.toByteArray())

    fun updateEquipment(player: Player) {
        val statData = StatDataManager.get(player)
        val manaData = ManaManager.get(player)

        statData.removeModifiersBySourcePrefix("EQUIP" + "_")
        RPGCORE.instance.logger.log(Level.FINER, "[EquipmentManager] 기존 장비 모디파이어 제거 완료: ${player.name}")

        manaData.maxMana = 0.0
        manaData.regenRate = 0.0

        val equippedItems = listOfNotNull(
            player.inventory.helmet,
            player.inventory.chestplate,
            player.inventory.leggings,
            player.inventory.boots,
            player.inventory.itemInMainHand
        ).filter { ItemUtils.getItemId(it) != null }

        val slotNames = listOf("helmet", "chest", "legs", "boots", "main")

        for ((index, item) in equippedItems.withIndex()) {
            val slot = slotNames.getOrNull(index) ?: "slot$index"
            val id = ItemUtils.getItemId(item) ?: continue
            val itemData = ItemDataLoader.getItemById(id) ?: continue

            val sourceBase = "${EQUIP_SOURCE_PREFIX}_${slot}_$id"

            for ((statKey, _) in itemData.stats) {
                val value = ItemUtils.getNBTStatValue(item, statKey)

                val modifierId = "${sourceBase}_$statKey"
                statData.addModifier(org.wayggstar.rPGCORE.stat.StatModifier(modifierId, statKey, value))

                RPGCORE.instance.logger.log(Level.FINER, "[EquipmentManager] ${player.name} 장비 모디파이어 추가 -> source=$modifierId stat=$statKey value=$value")
            }
        }

        StatApplier.apply(player)

        try {
            ItemEffectManager.handlePassive(player)
        } catch (ex: Exception) {
            RPGCORE.instance.logger.log(Level.WARNING, "[EquipmentManager] ItemEffectManager.handlePassive 예외 발생: ${ex.message}")
        }

        RPGCORE.instance.logger.log(Level.FINER, "[EquipmentManager] updateEquipment 완료 for ${player.name}")
    }
}