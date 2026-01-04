package org.wayggstar.rPGCORE.stat

import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.configuration.file.FileConfiguration

object StatRegistry {
    val stats: MutableMap<String, StatDefinition> = mutableMapOf()

    fun loadFromConfig(config: FileConfiguration){
        val section = config.getConfigurationSection("stats") ?: return

        for (key in section.getKeys(false)){
            val statSec = section.getConfigurationSection(key) ?: continue

            val display = ChatColor.translateAlternateColorCodes('&',statSec.getString("display") ?: key)
            val icon = Material.matchMaterial(statSec.getString("icon") ?: "BARRIER") ?: Material.BARRIER
            val description = statSec.getStringList("description").map { ChatColor.translateAlternateColorCodes('&', it) }

            val effects: Map<String, Double> = statSec.getConfigurationSection("per-point")?.getKeys(false)?.associateWith {
                statSec.getDouble("per-point.$it")
            } ?: emptyMap()

            val max = statSec.getInt("max", Int.MAX_VALUE)

            stats[key] = StatDefinition(key, display, icon, description, effects, max)
        }
    }

    fun get(id: String): StatDefinition? = stats[id]

    fun getByInternalKey(internalKey: String): StatDefinition? {
        return stats.values.find { definition ->
            definition.effectPerPoint.containsKey(internalKey)
        }
    }
}