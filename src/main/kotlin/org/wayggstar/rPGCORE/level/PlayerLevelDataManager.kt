package org.wayggstar.rPGCORE.level

import org.bukkit.entity.Player
import java.util.*

object PlayerLevelDataManager {
    private val playerDataMap = mutableMapOf<UUID, PlayerLevelData>()

    fun get(player: Player): PlayerLevelData {
        return playerDataMap.getOrPut(player.uniqueId) {
            PlayerLevelData()
        }
    }

    fun set(player: Player, data: PlayerLevelData) {
        playerDataMap[player.uniqueId] = data
    }

    /**
     * StatDataManager에서 파일을 로드할 때 호출되어 레벨 및 경험치 데이터를 설정합니다.
     * @param player 데이터를 설정할 플레이어
     * @param level 파일에서 읽어온 레벨
     * @param currentExp 파일에서 읽어온 현재 경험치
     */
    fun loadData(player: Player, level: Int, currentExp: Double) {
        val data = get(player)

        data.level = level
        data.currentExp = currentExp

    }

    fun getAll(): Map<UUID, PlayerLevelData> {
        return playerDataMap
    }

    fun remove(player: Player) {
        playerDataMap.remove(player.uniqueId)
    }

    fun clear() {
        playerDataMap.clear()
    }
}