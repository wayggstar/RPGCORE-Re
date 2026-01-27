package org.wayggstar.rPGCORE.passive.passives

import org.bukkit.Bukkit
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.scheduler.BukkitRunnable
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import org.wayggstar.rPGCORE.stat.StatDataManager
import kotlin.random.Random

class PassiveSpecialLogic : Listener {

    @EventHandler
    fun onFish(e: PlayerFishEvent) {
        if (e.state != PlayerFishEvent.State.CAUGHT_FISH) return

        val player = e.player
        val data = PassivePlayerDataManager.get(player)

        if (data.learned.contains("달빛낚시꾼")) {
            val currentAtk = data.metadata.getOrDefault("달빛낚시꾼_공격", 0.0)
            val currentDef = data.metadata.getOrDefault("달빛낚시꾼_방어", 0.0)
            if (currentAtk < 1000.0 || currentDef < 600.0) {
                data.metadata["달빛낚시꾼_공격"] = (currentAtk + 5.0).coerceAtMost(1000.0)
                data.metadata["달빛낚시꾼_방어"] = (currentDef + 3.0).coerceAtMost(600.0)

                player.sendMessage("§b[달빛낚시꾼] §f월척을 낚아 신체 능력이 강화되었습니다!")
                player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 2f)
                StatDataManager.recalculateAllStats(player)
            }
        }
    }
}