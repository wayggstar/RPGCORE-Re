package org.wayggstar.rPGCORE.rpgItems.enhancement

import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class RPGItemEnhanceCommand : CommandExecutor {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("§c강화 인터페이스는 플레이어만 열 수 있습니다.")
            return true
        }

        sender.openInventory(EnhancementGUI().inventory)
        sender.sendMessage("§a강화 인터페이스를 엽니다.")
        return true
    }
}