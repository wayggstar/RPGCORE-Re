package org.wayggstar.rPGCORE.passive

import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.stat.PlayerStatData
import org.wayggstar.rPGCORE.stat.StatModifier
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys

object PassiveApplier {
    fun apply(player: Player, data: PlayerStatData) {
        val playerData = PassivePlayerDataManager.get(player)

        playerData.learned.forEach { id ->
            PassiveRegistry.getPassive(id)?.effects?.forEach { effect ->
                data.addModifier(StatModifier("PASSIVE_$id", effect.stat, effect.value))
            }
        }

        playerData.metadata.forEach { (key, value) ->
            val statType = when (key) {
                "학살자" -> StatMetaKeys.ATTACK_DAMAGE
                "달빛낚시꾼_공격" -> StatMetaKeys.ATTACK_DAMAGE
                "달빛낚시꾼_방어" -> StatMetaKeys.DEFENSE
                else -> return@forEach
            }
            data.addModifier(StatModifier("PASSIVE_ACC_$key", statType, value))
        }
    }
}