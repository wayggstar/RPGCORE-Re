package org.wayggstar.rPGCORE.rpgItems.skill

import org.bukkit.entity.Player
import java.util.*

object DoubleShiftManager {
    private val lastSneak = mutableMapOf<UUID, Long>()
    private const val threshold = 250L

    fun checkDoubleShift(player: Player): Boolean {
        val now = System.currentTimeMillis()
        val last = lastSneak[player.uniqueId] ?: 0L
        lastSneak[player.uniqueId] = now

        return now - last <= threshold
    }
}