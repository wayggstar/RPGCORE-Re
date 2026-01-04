package org.wayggstar.rPGCORE.debug

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys

object DebugUtil {

    fun debug(player: Player?, msg: String) {
        if (!RPGCORE.DEBUG_MODE) return
        player?.sendMessage("§e[Debug] §f$msg")
    }

    fun broadcast(msg: String) {
        if (!RPGCORE.DEBUG_MODE) return
        RPGCORE.instance.server.onlinePlayers.forEach {
            it.sendMessage("§e[Debug] §f$msg")
        }
    }
}