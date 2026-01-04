package org.wayggstar.rPGCORE.passive

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class PassiveCommand : CommandExecutor {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("플레이어 전용 명령어입니다.")
            return true
        }

        if (args.isNotEmpty() && args[0].equals("지급", ignoreCase = true)) {
            if (!sender.isOp) {
                sender.sendMessage("${ChatColor.RED}권한이 없습니다.")
                return true
            }

            if (args.size < 3) {
                sender.sendMessage("${ChatColor.RED}사용법: /패시브 지급 <player> <대천사|대악마>")
                return true
            }

            val target = Bukkit.getPlayer(args[1])
            if (target == null) {
                sender.sendMessage("${ChatColor.RED}플레이어를 찾을 수 없습니다.")
                return true
            }

            val job = args[2].lowercase()
            if (job !in listOf("대천사", "대악마")) {
                sender.sendMessage("${ChatColor.RED}직업은 '대천사' 또는 '대악마'만 가능합니다.")
                return true
            }

            target.inventory.addItem(createJobItem(job))
            sender.sendMessage("${ChatColor.GREEN}${target.name}에게 ${job} 전직서를 지급했습니다.")
            return true
        }

        val playerJob = PassivePlayerDataManager.get(sender).classId ?: return false
        val tree = PassiveTreeManager.getTree(playerJob) ?: null
        if (tree == null) {
            sender.sendMessage("${ChatColor.RED}패시브 트리가 없습니다.")
            return true
        }

        PassiveGUI().open(sender, tree)
        return true
    }

    private fun createJobItem(job: String): org.bukkit.inventory.ItemStack {
        val item = org.bukkit.inventory.ItemStack(org.bukkit.Material.PAPER)
        val meta = item.itemMeta ?: item.itemMeta!!
        val displayName = when (job) {
            "대천사" -> "${ChatColor.YELLOW}대천사 §f전직서"
            "대악마" -> "${ChatColor.DARK_RED}대악마 §f전직서"
            else -> "${ChatColor.GRAY}${job} 전직서"
        }
        meta.setDisplayName(displayName)
        meta.lore = listOf(
            "${ChatColor.WHITE}이 아이템을 사용하면",
            "${ChatColor.YELLOW}${displayName}으로 전직할 수 있습니다."
        )

        meta.persistentDataContainer.set(
            org.bukkit.NamespacedKey(org.wayggstar.rPGCORE.RPGCORE.instance, "job_item"),
            org.bukkit.persistence.PersistentDataType.STRING,
            job
        )

        item.itemMeta = meta
        return item
    }
}