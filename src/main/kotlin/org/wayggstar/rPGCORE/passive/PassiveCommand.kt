package org.wayggstar.rPGCORE.passive

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PassiveCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) return true

        if (args.isNotEmpty() && args[0] == "지급" && sender.isOp) {
            if (args.size < 3) {
                sender.sendMessage("§c사용법: /패시브 지급 <플레이어> <패시브ID>")
                return true
            }

            val target = Bukkit.getPlayer(args[1])
            if (target == null) {
                sender.sendMessage("§c존재하지 않는 플레이어입니다.")
                return true
            }

            val passiveId = args[2]
            val item = PassiveItemManager().createPassiveItem(passiveId)
            if (item == null) {
                sender.sendMessage("§c존재하지 않는 패시브 ID입니다: $passiveId")
                return true
            }

            target.inventory.addItem(item)
            sender.sendMessage("§a${target.name}에게 ${passiveId} 패시브 아이템을 지급했습니다.")
            return true
        }

        PassiveGUI().open(sender)
        return true
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String> {
        if (!sender.isOp) return emptyList()

        return when (args.size) {
            1 -> listOf("지급").filter { it.startsWith(args[0], ignoreCase = true) }
            2 -> {
                if (args[0] == "지급") {
                    Bukkit.getOnlinePlayers().map { it.name }.filter { it.startsWith(args[1], ignoreCase = true) }
                } else emptyList()
            }
            3 -> {
                if (args[0] == "지급") {
                    PassiveRegistry.getAll().map { it.id }.filter { it.startsWith(args[2], ignoreCase = true) }
                } else emptyList()
            }
            else -> emptyList()
        }
    }
}