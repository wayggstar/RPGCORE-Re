package org.wayggstar.rPGCORE.passive

import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import java.io.File
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object PassivePlayerDataManager {
    private val cache = ConcurrentHashMap<UUID, PassivePlayerData>()

    fun get(player: Player): PassivePlayerData = cache.computeIfAbsent(player.uniqueId) { PassivePlayerData(it) }
}