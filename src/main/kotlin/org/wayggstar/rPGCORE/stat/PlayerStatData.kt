package org.wayggstar.rPGCORE.stat

import java.util.UUID

class PlayerStatData(
    val uuid: UUID,
    var availablePoints: Int = 0,
    val baseStats: MutableMap<String, Int> = mutableMapOf()
) {
    val modifiers = mutableListOf<StatModifier>()

    val stats: Map<String, Double>
        get() {
            val result = baseStats.mapValues { it.value.toDouble() }.toMutableMap()

            for (mod in modifiers) {
                val origin = result.getOrDefault(mod.stat, 0.0)
                result[mod.stat] = origin + mod.value
            }
            return result
        }

    fun addModifier(mod: StatModifier) {
        modifiers.add(mod)
    }

    fun removeModifiersBySource(source: String) {
        modifiers.removeIf { it.source == source }
    }

    fun removeModifiersBySourcePrefix(prefix: String) {
        modifiers.removeIf { it.source.startsWith(prefix) }
    }

    fun clearModifiers() {
        modifiers.clear()
    }

    fun getBaseStat(stat: String): Int {
        return baseStats.getOrDefault(stat, 0)
    }

    fun getStatWithModifiers(stat: String): Double {
        return this.stats.getOrDefault(stat, 0.0)
    }

    fun hasStatAtLeast(stat: String, required: Double): Boolean {
        return getStatWithModifiers(stat) >= required
    }
}