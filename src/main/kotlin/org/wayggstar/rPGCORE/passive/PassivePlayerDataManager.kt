package org.wayggstar.rPGCORE.passive

import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.stat.StatDataManager
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object PassivePlayerDataManager {
    private val map = ConcurrentHashMap<UUID, PassivePlayerData>()
    private val folder = File(RPGCORE.instance.dataFolder, "passive-player").apply { if (!exists()) mkdirs() }

    fun get(player: Player): PassivePlayerData =
        map.computeIfAbsent(player.uniqueId) { PassivePlayerData(it) }

    fun save(player: Player){
        val data = get(player)
        val file = File(folder, "${player.name}.yml")
        val cfg = YamlConfiguration()
        cfg.set("classId", data.classId)
        cfg.set("passivePoints", data.passivePoints)
        cfg.set("learned", data.learned.toList())
        cfg.save(file)
    }

    fun load(player: Player) {
        val file = File(folder, "${player.name}.yml")
        if (!file.exists()) return

        FileInputStream(file).use { fis ->
            val cfg = YamlConfiguration.loadConfiguration(InputStreamReader(fis, Charsets.UTF_8))

            val data = PassivePlayerData(player.uniqueId)
            data.classId = cfg.getString("classId", null)
            data.passivePoints = cfg.getInt("passivePoints", 0)
            data.learned.addAll(cfg.getStringList("learned"))

            map[player.uniqueId] = data
        }

    }

    fun remove(player: Player) {
        map.remove(player.uniqueId)
    }
}