package org.wayggstar.rPGCORE.level

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import java.io.File
import java.util.logging.Level

class NPCLevelManager : Listener {

    private val npcLevelMap = mutableMapOf<String, Int>()
    private val dataFile = File("plugins/RPGCORE/npc_levels.yml")

    fun loadNPCLevels() {
        if (!dataFile.exists()) {
            Bukkit.getLogger().log(Level.WARNING, "[NPCLevelManager] npc_levels.yml 파일이 없습니다!")
            return
        }

        val lines = dataFile.readLines()
        for (line in lines) {
            val index = line.lastIndexOf(":")
            if (index == -1) {
                Bukkit.getLogger().log(Level.WARNING, "[NPCLevelManager] 잘못된 라인 형식: $line")
                continue
            }

            val name = line.substring(0, index).trim().trim('"')
            val level = line.substring(index + 1).trim().toIntOrNull()
            if (level == null) {
                Bukkit.getLogger().log(Level.WARNING, "[NPCLevelManager] 레벨 숫자 변환 실패: $line")
                continue
            }

            npcLevelMap[name] = level
            Bukkit.getLogger().log(Level.INFO, "[NPCLevelManager] NPC 등록: '$name' -> Lv.$level")
        }

        Bukkit.getLogger().log(Level.INFO, "[NPCLevelManager] 총 ${npcLevelMap.size}개의 NPC 레벨 등록 완료")
    }

    @EventHandler
    fun onPlayerAttackNPC(event: EntityDamageByEntityEvent) {
        val player = event.damager as? Player ?: return
        val npc = event.entity ?: return

        val rawName = npc.customName ?: npc.name ?: ""
        val npcName = rawName.replace(Regex("§[0-9a-fk-or]"), "").trim()

        if (npcName.isEmpty()) {
            player.sendMessage("§c이 몬스터는 이름이 없어 레벨 확인 불가!")
            return
        }

        val npcLevel = npcLevelMap[npcName] ?: return

        val playerLevel = player.level
        val diff = kotlin.math.abs(playerLevel - npcLevel)


        if (npcLevel > playerLevel && diff >= 10) {
            event.isCancelled = true
            player.sendMessage("§c이 몬스터와 레벨 차이가 너무 커서 공격할 수 없습니다! (몬스터 Lv.$npcLevel)")
        }
    }
}