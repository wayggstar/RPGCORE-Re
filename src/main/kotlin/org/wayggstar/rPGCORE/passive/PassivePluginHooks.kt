package org.wayggstar.rPGCORE.passive

import org.bukkit.Bukkit

object PassivePluginHooks {
    fun onEnable() {
        PassiveTreeManager.loadAll()
    }

    fun onDisable() {
        Bukkit.getOnlinePlayers().forEach {
            PassivePlayerDataManager.save(it)
        }
    }
}