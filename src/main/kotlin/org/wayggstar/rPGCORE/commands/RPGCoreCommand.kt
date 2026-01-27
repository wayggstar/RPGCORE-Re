package org.wayggstar.rPGCORE.commands

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.RPGCORE.Companion.DEBUG_MODE
import org.wayggstar.rPGCORE.configs.ConfigManager
import org.wayggstar.rPGCORE.gui.StatGui
import org.wayggstar.rPGCORE.level.PlayerLevelData
import org.wayggstar.rPGCORE.level.PlayerLevelDataManager
import org.wayggstar.rPGCORE.stat.StatApplier
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.level.ExperienceBook
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import org.wayggstar.rPGCORE.passive.PassiveRegistry

class RPGCoreCommand:CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            StatGui.open(sender as? Player ?: return false)
            return true
        }

        when (args[0].lowercase()) {
            "reload" -> {
                if (sender.isOp) {
                    ConfigManager.loadAll(RPGCORE.instance)

                    PassiveRegistry.loadAll()
                    Bukkit.getOnlinePlayers().forEach {
                        StatDataManager.load(it)
                    }
                    sender.sendMessage("§a설정이 재로드되었습니다.")
                }else {
                    sender.sendMessage("§c권한이 없습니다.")
                    return true
                }
            }

            "give" -> {
                if (sender.isOp) {
                    if (args.size < 3) {
                        sender.sendMessage("§c사용법: /rpgcore give <플레이어> <양>")
                        return true
                    }

                    val target = Bukkit.getPlayer(args[1])
                    val amount = args[2].toIntOrNull()
                    if (target == null || amount == null) {
                        sender.sendMessage("§c플레이어 또는 수치를 확인해주세요.")
                        return true
                    }

                    val data = StatDataManager.get(target)
                    data.availablePoints += amount
                    sender.sendMessage("§a${target.name}에게 스탯 포인트 ${amount}개를 부여했습니다.")
                    target.sendMessage("§a관리자에게 스탯 포인트 ${amount}개를 부여받았습니다")
                }else {
                    sender.sendMessage("§c권한이 없습니다.")
                    return true
                }
            }

            "givexpbook" -> {
                if (sender.isOp) {
                    if (args.size < 3) {
                        sender.sendMessage("§c사용법: /rpgcore givexpbook <플레이어> <EXP양> [책이름 (선택)]")
                        return true
                    }

                    val target = Bukkit.getPlayer(args[1])
                    val expAmount = args[2].toDoubleOrNull()

                    val bookName = if (args.size >= 4) {
                        args.sliceArray(3 until args.size).joinToString(" ")
                    } else {
                        "관리자 지급"
                    }

                    if (target == null || expAmount == null || expAmount <= 0) {
                        sender.sendMessage("§c플레이어 또는 유효한 경험치 양을 확인해주세요.")
                        return true
                    }

                    val xpBook = ExperienceBook.create(expAmount, bookName)
                    target.inventory.addItem(xpBook)

                    val formattedExp = String.format("%,.0f", expAmount)
                    sender.sendMessage("§a${target.name}에게 [${bookName}] 경험치 북 (${formattedExp} EXP)를 부여했습니다.")
                    target.sendMessage("§a관리자로부터 [${bookName}] 경험치 북을 부여받았습니다.")
                } else {
                    sender.sendMessage("§c권한이 없습니다.")
                    return true
                }
            }

            "reset" -> {
                if (sender.isOp) {
                    if (args.size < 2) {
                        sender.sendMessage("§c사용법: /rpgcore reset <플레이어>")
                        return true
                    }

                    val target = Bukkit.getPlayer(args[1])
                    if (target == null) {
                        sender.sendMessage("§c해당 플레이어를 찾을 수 없습니다.")
                        return true
                    }
                    val statData = StatDataManager.get(target)
                    statData.baseStats.clear()
                    statData.availablePoints = 0
                    PlayerLevelDataManager.set(target, PlayerLevelData())
                    target.level = 1
                    target.exp = 0f

                    sender.sendMessage("§a${target.name}의 스탯, 레벨 및 경험치가 초기화되었습니다.")
                    target.sendMessage("§c당신의 스텟, 레벨 및 경험치가 관리자에 의해서 초기화 되었습니다.")
                    StatApplier.apply(target)
                }else {
                    sender.sendMessage("§c권한이 없습니다.")
                    return true
                }

            }
            "debug" -> {
                if (sender.isOp){
                    if (args.size < 2) {
                        sender.sendMessage("§c사용법: /rpgcore debug <True/False>")
                        return true
                    }

                    DEBUG_MODE = args[1].toBoolean()?: return false
                }
            }
            else -> sender.sendMessage("§c알 수 없는 명령어입니다.")
        }
        return true
    }
}