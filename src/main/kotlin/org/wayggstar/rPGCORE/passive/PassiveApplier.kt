package org.wayggstar.rPGCORE.passive

import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.stat.PlayerStatData
import org.wayggstar.rPGCORE.stat.StatModifier

object PassiveApplier {
    fun apply(player: Player, data: PlayerStatData) {
        val passiveData = PassivePlayerDataManager.get(player)
        val tree = PassiveTreeManager.getTree(passiveData.classId ?: return)
            ?: PassiveTreeManager.getAnyTree() ?: return

        passiveData.learned.forEach { nodeId ->
            tree.getNodeById(nodeId)?.effects?.forEach { effect ->
                data.addModifier( StatModifier("PASSIVE_${nodeId}", effect.stat, effect.value) )
            }
        }
    }
}