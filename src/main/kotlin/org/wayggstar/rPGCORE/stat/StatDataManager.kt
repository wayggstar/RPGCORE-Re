package org.wayggstar.rPGCORE.stat

import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.configuration.file.YamlConfiguration
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.debug.DebugUtil
import org.wayggstar.rPGCORE.level.PlayerLevelDataManager
import org.wayggstar.rPGCORE.orb.OrbEffectApplier
import org.wayggstar.rPGCORE.passive.PassiveApplier
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object StatDataManager {

    private val orbInventoryCache = mutableMapOf<UUID, Array<ItemStack?>>()
    private val playerDataMap = ConcurrentHashMap<UUID, PlayerStatData>()
    private val dataFolder = File(RPGCORE.instance.dataFolder, "data").apply { if (!exists()) mkdirs() }

    fun get(player: Player): PlayerStatData {
        return playerDataMap.computeIfAbsent(player.uniqueId) { PlayerStatData(it) }
    }

    fun remove(player: Player) {
        playerDataMap.remove(player.uniqueId)
        orbInventoryCache.remove(player.uniqueId)
    }

    fun save(player: Player) {
        val playerData = get(player)
        val file = File(dataFolder, "${player.name}.yml")
        val cfg = YamlConfiguration()

        cfg.set("level", PlayerLevelDataManager.get(player).level)
        cfg.set("currentExp", PlayerLevelDataManager.get(player).currentExp)

        cfg.set("availablePoints", playerData.availablePoints)
        cfg.set("baseStats", playerData.baseStats)

        val mods = playerData.modifiers.map {
            mapOf("source" to it.source, "stat" to it.stat, "value" to it.value)
        }
        cfg.set("modifiers", mods)

        val orbContents = orbInventoryCache[player.uniqueId]?.toList() ?: emptyList<ItemStack?>()
        cfg.set("orbInventory", orbContents)

        val passiveData = PassivePlayerDataManager.get(player)
        cfg.set("passive.learned", passiveData.learned.toList())

        val passiveMeta = cfg.createSection("passive.metadata")
        passiveData.metadata.forEach { (k, v) -> passiveMeta.set(k, v) }

        cfg.save(file)
    }

    fun load(player: Player) {
        val file = File(dataFolder, "${player.name}.yml")
        if (!file.exists()) return

        val cfg = YamlConfiguration.loadConfiguration(file)

        val level = cfg.getInt("level", 1)
        val currentExp = cfg.getDouble("currentExp", 0.0)
        PlayerLevelDataManager.loadData(player, level, currentExp)

        val availablePoints = cfg.getInt("availablePoints", 0)
        val baseStats = cfg.getConfigurationSection("baseStats")?.getValues(false)
            ?.mapValues { it.value.toString().toInt() }?.toMutableMap() ?: mutableMapOf()
        val playerData = PlayerStatData(player.uniqueId, availablePoints, baseStats)

        val modsList = cfg.getMapList("modifiers")
        modsList.forEach {
            val source = it["source"]?.toString() ?: return@forEach
            val stat = it["stat"]?.toString() ?: return@forEach
            val value = (it["value"] as? Number)?.toDouble() ?: return@forEach
            playerData.addModifier(StatModifier(source, stat, value))
        }
        playerDataMap[player.uniqueId] = playerData

        val rawList = cfg.getList("orbInventory")
        val items = arrayOfNulls<ItemStack>(27)
        if (rawList != null) {
            for (i in items.indices) {
                val obj = rawList.getOrNull(i)
                if (obj is ItemStack?) items[i] = obj
            }
        }
        orbInventoryCache[player.uniqueId] = items

        val passiveData = PassivePlayerDataManager.get(player)
        passiveData.learned.clear()
        passiveData.learned.addAll(cfg.getStringList("passive.learned"))

        passiveData.metadata.clear()
        cfg.getConfigurationSection("passive.metadata")?.let { section ->
            for (key in section.getKeys(false)) {
                passiveData.metadata[key] = section.getDouble(key)
            }
        }

        OrbEffectApplier.apply(player, orbInventoryCache[player.uniqueId] ?: items)
        recalculateAllStats(player)
    }

    fun recalculateAllStats(player: Player) {
        DebugUtil.debug(player, "====[ 재계산 시작 ]====")
        val data = get(player)

        data.clearModifiers()
        StatResetter.reset(player)

        val orbInv = orbInventoryCache[player.uniqueId] ?: Array<ItemStack?>(27) { null }
        OrbEffectApplier.apply(player, orbInv)

        PassiveApplier.apply(player, data)

        StatApplier.apply(player)
        DebugUtil.debug(player, "====[ 재계산 종료 ]====")
    }

    fun cacheOrbInventory(player: Player, inventory: Inventory) {
        orbInventoryCache[player.uniqueId] = inventory.contents.clone()
        save(player)
    }

    fun loadCachedOrbInventory(player: Player): Array<ItemStack?>? {
        return orbInventoryCache[player.uniqueId] ?: loadCachedOrbOnly(player)
    }

    private fun loadCachedOrbOnly(player: Player): Array<ItemStack?>? {
        val file = File(dataFolder, "${player.name}.yml")
        if (!file.exists()) return null
        val cfg = YamlConfiguration.loadConfiguration(file)
        val rawList = cfg.getList("orbInventory") ?: return null
        val items = arrayOfNulls<ItemStack>(27)
        for (i in items.indices) { items[i] = rawList.getOrNull(i) as? ItemStack }
        orbInventoryCache[player.uniqueId] = items
        return items
    }
}