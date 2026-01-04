package org.wayggstar.rPGCORE.stat

import org.bukkit.entity.Player
import org.bukkit.metadata.FixedMetadataValue
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.debug.DebugUtil
import org.wayggstar.rPGCORE.orb.OrbEffectApplier
import org.wayggstar.rPGCORE.orb.OrbInventoryManager
import org.wayggstar.rPGCORE.passive.PassiveApplier
import org.wayggstar.rPGCORE.stat.effects.StatEffectHookRegistry

object StatApplier {

    /**
     * 플레이어의 모든 스텟을 다시 계산해 효과를 적용한다.
     * 기본 스탯 + 모디파이어를 모두 합산하여 StatEffectHookRegistry 에 전달.
     */
    fun apply(player: Player) {
        val data = StatDataManager.get(player)
        val accumulated = mutableMapOf<String, Double>()

        DebugUtil.debug(player, "----[ StatApplier.apply() 시작 ]----")
        DebugUtil.debug(player, "현재 스탯: ${data.stats}")
        DebugUtil.debug(player, "현재 모디파이어: ${data.modifiers}")

        player.setMetadata("rpgcore_stat_reset", FixedMetadataValue(RPGCORE.instance, true))


        for ((statId, level) in data.stats) {
            val def = StatRegistry.get(statId) ?: continue

            for ((effectId, perPoint) in def.effectPerPoint) {
                val add = perPoint * level
                accumulated[effectId] = (accumulated[effectId] ?: 0.0) + add

            }
        }

        for (mod in data.modifiers) {
            accumulated[mod.stat] = (accumulated[mod.stat] ?: 0.0) + mod.value
        }

        DebugUtil.debug(player, "최종 합산된 효과: $accumulated")

        for ((effectId, totalValue) in accumulated) {
            val hook = StatEffectHookRegistry.get(effectId)
            if (hook != null) {
                hook.apply(player, totalValue)
            }
        }

        player.removeMetadata("rpgcore_stat_reset", RPGCORE.instance)

    }
}