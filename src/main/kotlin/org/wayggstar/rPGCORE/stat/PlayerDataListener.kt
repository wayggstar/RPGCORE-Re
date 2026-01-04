package org.wayggstar.rPGCORE.stat

import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager

class PlayerDataListener: Listener {

    @EventHandler
    fun onJoin(e: PlayerJoinEvent){

        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            PassivePlayerDataManager.load(e.player)
            StatDataManager.load(e.player)
            StatApplier.apply(e.player)
        }, 2L)
    }

    @EventHandler
    fun onQuit(e: PlayerQuitEvent){
        StatDataManager.save(e.player)
    }
}