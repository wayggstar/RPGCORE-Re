package org.wayggstar.rPGCORE.tasks

import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.stat.effects.HPRegenPer5sHook
import org.wayggstar.rPGCORE.stat.effects.getStatMetaDouble
import kotlin.math.max
import kotlin.math.min

object RegenerationTask : Runnable {

    private const val REGEN_PERIOD_TICKS = 100L

    override fun run() {
        Bukkit.getOnlinePlayers().forEach { applyRegen(it) }
    }

    fun applyRegen(player: Player) {
        if (!player.isOnline) return
        if (player.health <= 0.0) return
        if (player.gameMode == GameMode.SPECTATOR || player.gameMode == GameMode.CREATIVE) return

        val regenPercent = player.getStatMetaDouble(HPRegenPer5sHook.key, 0.0)

        if (regenPercent.isNaN() || regenPercent <= 0.0) return
        val safeRegen = min(regenPercent, 500.0)

        val maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH)?.value ?: player.maxHealth

        val healAmount = maxHealth * (safeRegen / 100.0)
        val newHealth = min(player.health + healAmount, maxHealth)

        player.health = newHealth
    }

    fun start() {
        Bukkit.getScheduler().runTaskTimer(
            RPGCORE.instance,
            this,
            REGEN_PERIOD_TICKS,
            REGEN_PERIOD_TICKS
        )
    }
}