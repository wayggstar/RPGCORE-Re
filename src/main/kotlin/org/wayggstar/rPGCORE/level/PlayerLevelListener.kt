package org.wayggstar.rPGCORE.listeners

import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerExpChangeEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.wayggstar.rPGCORE.level.ExperienceBook
import org.wayggstar.rPGCORE.level.LevelManager
import org.wayggstar.rPGCORE.level.PlayerLevelDataManager
import org.wayggstar.rPGCORE.stat.StatDataManager

class PlayerLevelListener : Listener {

    @EventHandler
    fun onPlayerDeath(event: PlayerDeathEvent) {
        event.setDroppedExp(0)
    }

    @EventHandler
    fun onPlayerUseBook(event: PlayerInteractEvent) {
        if (event.action != Action.RIGHT_CLICK_AIR && event.action != Action.RIGHT_CLICK_BLOCK) return

        val item = event.item ?: return
        val player = event.player
        val expValue = ExperienceBook.getExpValue(item) ?: return
        event.isCancelled = true

        val totalExp = expValue * item.amount
        val levelData = PlayerLevelDataManager.get(player)
        LevelManager.addExp(player, levelData, totalExp)

        player.inventory.removeItem(item)

        player.sendMessage(
            ChatColor.GREEN.toString() +
                    "경험의 서 ${item.amount}권을 사용하여 " +
                    String.format("%.0f", totalExp) +
                    " EXP를 획득했습니다!"
        )
    }
}