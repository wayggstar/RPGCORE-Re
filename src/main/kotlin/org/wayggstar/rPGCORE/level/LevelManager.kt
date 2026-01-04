package org.wayggstar.rPGCORE.level

import org.bukkit.ChatColor
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.configs.ConfigManager
import org.wayggstar.rPGCORE.msg.MessageManager
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import org.wayggstar.rPGCORE.stat.StatDataManager
import java.io.ObjectInputFilter.Config

object LevelManager {
    private val expTable = mutableMapOf<Int, Double>()
    private val pointsTable = mutableMapOf<Int, Int>()

    private var baseExp = 1000.0
    private var multiplier = 1.2
    private var defaultStatPoints = 1

    private val statsPerLevel: Map<IntRange, Map<String, Int>> = mapOf()

    private val DEBUG_MODE: Boolean
        get() = RPGCORE.DEBUG_MODE

    fun load(config: FileConfiguration) {
        baseExp = config.getDouble("base-exp", 1000.0)
        multiplier = config.getDouble("default-multiplier", 1.2)

        val levelSection = config.getConfigurationSection("levels")
        levelSection?.getKeys(false)?.forEach { key ->
            val level = key.toIntOrNull() ?: return@forEach
            expTable[level] = levelSection.getDouble(key)
        }

        val pointSection = config.getConfigurationSection("points-per-level")
        defaultStatPoints = pointSection?.getInt("default", 1) ?: 1
        pointSection?.getKeys(false)?.forEach {
            if (it == "default") return@forEach
            val level = it.toIntOrNull() ?: return@forEach
            pointsTable[level] = pointSection.getInt(it)
        }

    }

    fun loadStatsPerLevel(config: FileConfiguration): List<Pair<IntRange, Map<String, Int>>>{
        val section = config.getConfigurationSection("stats-per-level") ?: return emptyList()
        val list = mutableListOf<Pair<IntRange, Map<String, Int>>>()

        for ( key in section.getKeys(false)){
            val range = key.split("-").mapNotNull {it.toIntOrNull()}
            if (range.size != 2) continue
            val start = range[0]
            val end = range[1]
            val stats = section.getConfigurationSection(key)?.getValues(false)?.mapValues {
                it.value.toString().toInt()
            } ?: continue

            list.add(start..end to stats)
        }
        return list
    }

    fun getRequiredExp(level: Int): Double {
        return expTable[level] ?: (baseExp * Math.pow(multiplier, (level).toDouble()))
    }

    private fun getStatPointsForLevel(level: Int): Int {
        return pointsTable[level] ?: defaultStatPoints
    }

    fun addExp(player: Player, data: PlayerLevelData, exp: Double) {
        if (exp <= 0) return
        data.currentExp += exp

        // 획득 메시지
        val expMsg = MessageManager.get(
            "exp-gain",
            mapOf("exp" to String.format("%.1f", exp))
        )
        player.sendMessage(expMsg)

        // 디버그 출력
        if (DEBUG_MODE) {
            player.sendMessage(ChatColor.DARK_AQUA.toString() + "DEBUG: 획득 EXP: ${String.format("%.1f", exp)}")
            player.sendMessage(ChatColor.DARK_AQUA.toString() + "DEBUG: 현재 레벨: ${data.level}, 보유 EXP: ${String.format("%.1f", data.currentExp)}")
        }

        var loopCount = 0
        while (data.currentExp >= getRequiredExp(data.level)) {
            val requiredExp = getRequiredExp(data.level)

            if (DEBUG_MODE) {
                player.sendMessage(ChatColor.LIGHT_PURPLE.toString() + "DEBUG: Lv ${data.level} -> ${data.level + 1} 필요 XP: ${String.format("%.1f", requiredExp)}")
            }

            data.currentExp -= requiredExp
            data.level++
            loopCount++

            val statPoints = getStatPointsForLevel(data.level)
            val statData = StatDataManager.get(player)
            statData.availablePoints += statPoints

            val passiveData = PassivePlayerDataManager.get(player)
            if (data.level % 20 == 0) {
                passiveData.passivePoints = (passiveData.passivePoints ?: 0) + 1
                PassivePlayerDataManager.save(player)
                if (DEBUG_MODE) player.sendMessage("§e[Passive] 레벨 ${data.level} 달성으로 패시브 포인트 +1 지급")
                player.sendMessage("§6축하합니다! §eLv ${data.level} §6달성 — 패시브 포인트를 1 획득했습니다.")
                val announce = "§6§l[ 서버 공지 ] §e${player.name}§f 님이 §aLv ${data.level} §f을 달성했습니다!"
                player.server.broadcastMessage(announce)
            }

            val statIncrease = getStatForLevel(data.level, loadStatsPerLevel(ConfigManager.levelConfig))
            statIncrease.forEach { (statId, value) ->
                statData.baseStats[statId] = (statData.baseStats[statId] ?: 0) + value
            }

            StatDataManager.recalculateAllStats(player)
            playLevelUpEffect(player)
            sendLevelUpMessage(player, data.level, statPoints)
        }

        if (DEBUG_MODE) {
            player.sendMessage(ChatColor.DARK_AQUA.toString() + "DEBUG: 최종 레벨: ${data.level}, 총 레벨업 횟수: $loopCount")
        }

        val nextLevExp = getRequiredExp(data.level)
        player.exp = (data.currentExp / nextLevExp).coerceIn(0.0, 1.0).toFloat()
        player.level = data.level
    }

    private fun getStatForLevel(level: Int, list: List<Pair<IntRange, Map<String, Int>>>): Map<String, Int>{
        for ((range, stats) in list){
            if (level in range) return stats
        }
        return emptyMap()
    }

    private fun playLevelUpEffect(player: Player) {
        val loc = player.location
        val world = player.world

        world.spawn(loc, org.bukkit.entity.Firework::class.java) { firework ->
            val meta = firework.fireworkMeta
            meta.power = 1
            meta.addEffect(
                org.bukkit.FireworkEffect.builder()
                    .withColor(org.bukkit.Color.YELLOW)
                    .withFade(org.bukkit.Color.WHITE)
                    .with(org.bukkit.FireworkEffect.Type.BALL_LARGE)
                    .flicker(true)
                    .trail(true)
                    .build()
            )
            firework.fireworkMeta = meta
        }
    }

    private fun sendLevelUpMessage(player: Player, newLevel: Int, points: Int) {
        player.sendMessage("")
        player.sendMessage("§6§l[ LEVEL UP! ] §f레벨이 §e$newLevel §f로 상승했습니다!")
        player.sendMessage("§7▶ §f획득 능력치 포인트: §a+$points")
        player.sendMessage("")
    }
}