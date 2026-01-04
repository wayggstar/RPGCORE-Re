package org.wayggstar.rPGCORE.stat

import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.metadata.FixedMetadataValue
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.orb.OrbEffectApplier
import org.wayggstar.rPGCORE.rpgItems.EquipmentManager

class StatUpdateListener: Listener {

    private val HEALTH_KEY = "rpgcore_held_health" // 현재 체력을 저장할 Metadata 키

    @EventHandler
    fun onPlayerItemHeld(event: PlayerItemHeldEvent) {
        val player = event.player
        if (player.health > 0) {
            player.setMetadata(HEALTH_KEY, FixedMetadataValue(RPGCORE.instance, player.health))
        }
        EquipmentManager.updateEquipment(player)

        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            if (player.hasMetadata(HEALTH_KEY)) {
                val savedHealth = player.getMetadata(HEALTH_KEY).first().asDouble()
                val maxHealth = player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH)?.value ?: 20.0
                val healthToRestore = savedHealth.coerceAtMost(maxHealth)
                player.health = healthToRestore.coerceAtLeast(1.0)
                player.removeMetadata(HEALTH_KEY, RPGCORE.instance)
            }
        }, 1L)
    }
}