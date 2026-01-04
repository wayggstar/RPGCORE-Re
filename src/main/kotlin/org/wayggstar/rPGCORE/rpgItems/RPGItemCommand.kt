package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.TabCompleter
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.wayggstar.rPGCORE.rpgItems.enhancement.EnhancementGUI
import org.wayggstar.rPGCORE.rpgItems.skill.CooldownManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillDataManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillLoader

class RPGItemCommand: CommandExecutor, TabCompleter {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {

        if (args.isEmpty()) {
            return true
        }

        when (args[0].lowercase()) {
            "give" -> {
                if (args.size < 3) {
                    sender.sendMessage("§c사용법: /rpgitem give <플레이어> <아이템ID> [수량]")
                    return true
                }

                val target = Bukkit.getPlayer(args[1])
                if (target == null) {
                    sender.sendMessage("§c플레이어를 찾을 수 없습니다.")
                    return true
                }

                val itemId = args[2]
                val amount = args.getOrNull(3)?.toIntOrNull() ?: 1
                val itemAmount = amount.coerceAtLeast(1)

                val itemData = ItemDataLoader.getItemById(itemId)
                val scrollData = ItemDataLoader.getScrollData(itemId)

                var itemStack: ItemStack? = null
                var itemName: String? = null

                if (itemData != null) {
                    itemStack = ItemBuilder.build(itemData).apply { this.amount = itemAmount }
                    itemName = itemData.displayName
                } else if (scrollData != null) {
                    itemStack = ScrollBuilder.build(scrollData).apply { this.amount = itemAmount }
                    itemName = scrollData.displayName
                }

                if (itemStack == null) {
                    sender.sendMessage("§c존재하지 않는 아이템 ID 또는 주문서 ID입니다. ($itemId)")
                    return true
                }

                target.inventory.addItem(itemStack)
                sender.sendMessage("§a${target.name}에게 아이템 ${itemName}을(를) ${itemAmount}개 지급했습니다.")
                target.sendMessage("§a관리자로부터 아이템 ${itemName}을(를) ${itemAmount}개 받았습니다.")
            }

            "reload" -> {
                ItemDataLoader.loadAllItems()
                val skillLoader = SkillLoader()
                skillLoader.loadAllSkills()
                SkillDataManager.initialize(skillLoader.getSkills())
                sender.sendMessage("§aRPG 아이템 데이터를 리로드했습니다.")
            }
            "resetcd" -> {
                if (args.size < 2) {
                    sender.sendMessage("§c사용법: /rpgitem resetcd <플레이어> [스킬ID]")
                    return true
                }

                val target = Bukkit.getPlayer(args[1])
                if (target == null) {
                    sender.sendMessage("§c플레이어를 찾을 수 없습니다.")
                    return true
                }

                val playerId = target.uniqueId.toString()
                val skillId = args.drop(2).joinToString(" ").trim()

                if (skillId.isNotEmpty()) {
                    CooldownManager.clearCooldown(playerId, skillId)
                    sender.sendMessage("§a${target.name}의 스킬 '$skillId' 쿨타임을 초기화했습니다.")
                } else {
                    CooldownManager.clearAllCooldowns(playerId)
                    sender.sendMessage("§a${target.name}의 모든 스킬 쿨타임을 초기화했습니다.")
                }
            }
            "reduce" -> {
                if (args.size < 4) {
                    sender.sendMessage("§c사용법: /rpgitem reduce <플레이어> <스킬ID> <퍼센트> [메시지_전송_여부]")
                    return true
                }

                val target = Bukkit.getPlayer(args[1])
                if (target == null) {
                    sender.sendMessage("§c플레이어를 찾을 수 없습니다.")
                    return true
                }

                val percent = args[args.size - 2].toDoubleOrNull()
                if (percent == null) {
                    sender.sendMessage("§c퍼센트는 숫자여야 합니다.")
                    return true
                }

                val sendMessages = args.getOrNull(args.size - 1)?.toBooleanStrictOrNull() ?: true

                val skillIdArgs =
                    if (args.size >= 5) args.slice(2 until args.size - 2) else args.slice(2 until args.size - 1)
                val skillId = skillIdArgs.joinToString(" ")

                if (skillId.isBlank()) {
                    sender.sendMessage("§c스킬 ID를 입력해야 합니다.")
                    return true
                }

                val playerId = target.uniqueId.toString()

                val newRemaining = CooldownManager.reduceCooldownPercent(playerId, skillId, percent)

                if (newRemaining < 0) {
                    sender.sendMessage("§c해당 스킬은 쿨타임이 없거나 이미 종료됨.")
                    return true
                }

                sender.sendMessage("§a${target.name}의 스킬 '$skillId' 남은 쿨타임을 $percent% 감소 → ${newRemaining / 1000.0}초")

                if (sendMessages) {
                    target.sendMessage("§a스킬 '$skillId' 남은 쿨타임이 $percent% 감소되었습니다!")
                }
            }
            else -> {
                sender.sendMessage("§c알 수 없는 명령어입니다.")
            }
        }

        return true
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String>? {
        if (!sender.isOp) return null

        return when (args.size) {
            1 -> {
                val subcommands = listOf("give", "reload", "resetcd", "reduce")
                subcommands.filter { it.startsWith(args[0], ignoreCase = true) }
            }
            2 -> {
                if (args[0].equals("give", ignoreCase = true)) {
                    Bukkit.getOnlinePlayers()
                        .map { it.name }
                        .filter { it.startsWith(args[1], ignoreCase = true) }
                } else {
                    null
                }
            }
            3 -> {
                if (args[0].equals("give", ignoreCase = true)) {
                    (ItemDataLoader.items.keys + ItemDataLoader.scrolls.keys)
                        .filter { it.startsWith(args[2], ignoreCase = true) }
                        .toList()
                } else if (args[0].equals("resetcd", ignoreCase = true)) {
                    if (args.size == 3) {
                        SkillDataManager.getAllSkills().keys
                            .filter { it.startsWith(args[2], ignoreCase = true) }
                    } else {
                        emptyList()
                    }
                } else if (args[0].equals("reduce", ignoreCase = true)) {
                if (args.size == 3) {
                    SkillDataManager.getAllSkills().keys
                        .filter { it.startsWith(args[2], ignoreCase = true) }
                } else {
                    emptyList()
                }
            }
            else {
                    null
                }
            }
            else -> null
        }
    }
}