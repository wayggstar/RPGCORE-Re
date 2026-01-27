package org.wayggstar.rPGCORE.passive.passives

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import org.wayggstar.rPGCORE.stat.StatDataManager

class PassiveSlayerListener : Listener {

    @EventHandler
    fun onPlayerKill(e: PlayerDeathEvent) {
        val killer = e.entity.killer ?: return
        val data = PassivePlayerDataManager.get(killer)

        if (data.learned.contains("학살자")) {
            val currentBonus = data.metadata.getOrDefault("학살자", 0.0)
            if (currentBonus < 700.0) {
                val nextBonus = currentBonus + 10.0
                data.metadata["학살자"] = nextBonus.coerceAtMost(700.0)

                killer.sendMessage("§4§l[학살자] §f영혼을 흡수하여 공격력이 증가했습니다. §c(+${data.metadata["학살자"]?.toInt()})")
                StatDataManager.recalculateAllStats(killer)
            }
        }
    }
}