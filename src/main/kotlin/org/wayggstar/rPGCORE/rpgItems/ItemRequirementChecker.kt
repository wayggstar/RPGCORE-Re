package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.stat.StatRegistry
import kotlin.math.floor

object ItemRequirementChecker {

    fun canEquip(player: Player, itemData: ItemData) : Boolean{
        val playerStats = StatDataManager.get(player).stats

        return itemData.requiremnets.all { (statKey, requiredValue) ->
            if (statKey == "LEVEL") {
                player.level >= requiredValue.toInt()
            } else {
                playerStats.getOrDefault(statKey, 0.0) >= requiredValue
            }
        }
    }

    fun getMissingRequirements(player: Player, itemData: ItemData): List<String>{
        val missing = mutableListOf<String>()
        val playerStats = StatDataManager.get(player).stats

        itemData.requiremnets.forEach { (statKey, requiredValue) ->

            if (statKey == "LEVEL") {
                val requiredInt = floor(requiredValue).toInt()
                if (player.level < requiredInt) {
                    missing.add("§e[레벨]: §c$requiredInt§7 필요 (현재: §f${player.level}§7)")
                }
            } else {
                val currentValue = playerStats.getOrDefault(statKey, 0.0)

                if (currentValue < requiredValue) {
                    val statName = StatRegistry.stats[statKey]?.displayName ?: statKey
                    val requiredInt = floor(requiredValue).toInt()
                    val currentInt = floor(currentValue).toInt()
                    missing.add("§e[${statName}]: §c$requiredInt§7 필요 (현재: §f$currentInt§7)")
                }
            }
        }
        return missing
    }
}