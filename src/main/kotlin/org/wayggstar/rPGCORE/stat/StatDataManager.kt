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
import org.wayggstar.rPGCORE.passive.PassiveTreeManager
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object StatDataManager {

    private val orbInventoryCache = mutableMapOf<UUID, Array<ItemStack?>>()
    private val playerDataMap = ConcurrentHashMap<UUID, PlayerStatData>()

    private val dataFolder = File(RPGCORE.instance.dataFolder, "data").apply { if (!exists()) mkdirs() }

    fun cacheOrbInventory(player: Player, inventory: Inventory) {
        orbInventoryCache[player.uniqueId] = inventory.contents.clone()
        save(player)
    }

    fun loadCachedOrbInventory(player: Player): Array<ItemStack?>? {
        orbInventoryCache[player.uniqueId]?.let { return it }

        val file = File(dataFolder, "${player.name}.yml")
        if (!file.exists()) return null

        val cfg = YamlConfiguration.loadConfiguration(file)
        val rawList = cfg.getList("orbInventory") ?: return null

        val items = arrayOfNulls<ItemStack>(27)
        for (i in items.indices) {
            val obj = rawList.getOrNull(i)
            if (obj is ItemStack?) items[i] = obj
        }

        orbInventoryCache[player.uniqueId] = items
        return items
    }

    fun getCachedOrbInventoryOrEmpty(player: Player): Array<ItemStack?> {
        return orbInventoryCache[player.uniqueId] ?: Array<ItemStack?>(27) { null }
    }

    fun get(player: Player): PlayerStatData {
        return playerDataMap.computeIfAbsent(player.uniqueId) { PlayerStatData(it) }
    }

    fun remove(player: Player) {
        playerDataMap.remove(player.uniqueId)
        orbInventoryCache.remove(player.uniqueId)
    }

    fun reset(player: Player) {
        get(player).clearModifiers()
        StatApplier.apply(player)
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
        OrbEffectApplier.apply(player, orbInventoryCache[player.uniqueId] ?: items)
        StatApplier.apply(player)
    }

    fun recalculateAllStats(player: Player) {
        DebugUtil.debug(player, "====[ 재계산 시작 ]====")
        val data = get(player)

        // 1) 모든 modifier 초기화 (완전 리셋)
        data.clearModifiers()
        DebugUtil.debug(player, "PlayerStatData.modifiers 초기화 완료")

        // 2) 기본 속성 리셋 (Attr 초기값 등)
        StatResetter.reset(player)
        DebugUtil.debug(player, "플레이어 속성 초기화 완료")

        // 3) 오브 재적용 (orb는 ORB_SYSTEM으로 source를 찍어 추가)
        val orbInv = orbInventoryCache[player.uniqueId] ?: Array<ItemStack?>(27) { null }
        OrbEffectApplier.apply(player, orbInv)
        DebugUtil.debug(player, "오브 효과 재적용 완료: ${data.modifiers}")

        // 4) 패시브(트리) 재적용 (PASSIVE_SYSTEM)
        PassiveApplier.apply(player, data)
        DebugUtil.debug(player, "패시브 효과 적용 완료: ${data.modifiers}")

        // 5) 장비 모디파이어는 EquipmentManager.updateEquipment가 호출하는 경우에 추가됨.
        //    (만약 여기서 장비 적용도 책임지게 할거면 EquipmentManager 함수를 호출)

        // 6) 최종 적용
        StatApplier.apply(player)
        DebugUtil.debug(player, "최종 StatApplier.apply() 완료")
        DebugUtil.debug(player, "====[ 재계산 종료 ]====")
    }
}