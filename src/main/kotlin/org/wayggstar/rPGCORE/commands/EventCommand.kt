package org.wayggstar.rPGCORE.commands

import org.bukkit.Bukkit
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable
import org.wayggstar.rPGCORE.RPGCORE

class EventCommand : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (!sender.isOp) {
            sender.sendMessage("§c[!] 권한이 없습니다.")
            return true
        }

        if (args.isEmpty()) {
            sendHelp(sender)
            return true
        }

        when (args[0].lowercase()) {
            "avalon" -> {
                if (args.size < 2) {
                    sender.sendMessage("§c[!] 사용법: /event avalon <플레이어>")
                    return true
                }
                val target = Bukkit.getPlayer(args[1]) ?: return false
                playExcaliburAwakenEvent(target)
                sender.sendMessage("§a[!] ${target.name}의 엑스칼리버 강림 연출을 시작했습니다.")
            }

            else -> sendHelp(sender)
        }
        return true
    }

    private fun sendHelp(sender: CommandSender) {
        sender.sendMessage("§6§l[ RPG-EVENT 관리 ]")
        sender.sendMessage("§e/event avalon <플레이어> §7- 엑스칼리버 각성 연출")
    }

    private fun sendPlayerNotFound(sender: CommandSender, name: String) {
        sender.sendMessage("§c[!] 플레이어 '$name'을(를) 찾을 수 없습니다.")
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String>? {
        if (!sender.isOp) return emptyList()

        return when (args.size) {
            1 -> listOf("avalon").filter { it.startsWith(args[0].lowercase()) }
            2 -> if (args[0].lowercase() == "avalon") null else emptyList() // null은 온라인 플레이어 목록 반환
            else -> emptyList()
        }
    }

    fun playExcaliburAwakenEvent(luckyPlayer: Player) {
        val allPlayers = Bukkit.getOnlinePlayers()
        val loc = luckyPlayer.location

        // [Step 1] 전조 (0초): 대기가 진동하며 고요한 종소리
        allPlayers.forEach {
            it.playSound(it.location, Sound.BLOCK_BELL_RESONATE, 1.2f, 0.5f)
            it.sendTitle("§7세상이 숨을 죽이며...", "§8하늘의 기운이 한곳으로 모입니다.", 20, 40, 20)
        }

        // [Step 2] 의지 (3초): 자격에 대한 언급
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            allPlayers.forEach {
                it.playSound(it.location, Sound.BLOCK_BEACON_AMBIENT, 1.5f, 0.8f)
                it.sendTitle("§f누구도 닿지 못한 §e성검§f의 자격,", "§7그 고결한 의지가 증명되었습니다.", 10, 50, 10)
            }
        }, 60L)

        // [Step 3] 현현 (6초): 강렬한 천둥과 함께 존재감 각인
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            allPlayers.forEach {
                it.playSound(it.location, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.8f)
                it.sendTitle("§6약속된 승리의 검§f이", "§f이 땅 위에 그 모습을 드러냅니다.", 10, 50, 10)
            }
        }, 120L)

        // [Step 4] 강림 (9초): 주인공의 이름과 함께 최종 각성
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            Bukkit.broadcastMessage("§6§m-----------------------------------------")
            Bukkit.broadcastMessage("§f")
            Bukkit.broadcastMessage("§e§l[ 전설 ] §n${luckyPlayer.name}§f님이 모든 시련을 이겨내고")
            Bukkit.broadcastMessage("§6§l성검 엑스칼리버§f의 진정한 주인이 되었습니다!")
            Bukkit.broadcastMessage("§f")
            Bukkit.broadcastMessage("§6§m-----------------------------------------")

            allPlayers.forEach {
                it.playSound(it.location, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2f, 1.0f)
                it.playSound(it.location, Sound.ENTITY_WITHER_SPAWN, 0.4f, 1.2f)
                it.playSound(it.location, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.3f, 1.0f)

                it.sendTitle("§6§lEXCALIBUR", "§e${luckyPlayer.name} §f- 빛의 세례를 받은 용사", 10, 120, 30)
            }

            // [주인공 연출] 10초간 지속되는 거대한 빛의 기둥과 폭발적인 파티클
            object : BukkitRunnable() {
                var time = 0
                override fun run() {
                    if (time > 100) {
                        cancel()
                        return
                    }

                    for (i in 0..20) {
                        val y = i * 0.7
                        luckyPlayer.world.spawnParticle(Particle.END_ROD, loc.clone().add(0.0, y, 0.0), 4, 0.1, 0.4, 0.1, 0.02)
                        luckyPlayer.world.spawnParticle(Particle.FIREWORKS_SPARK, loc.clone().add(0.0, y, 0.0), 2, 0.3, 0.3, 0.3, 0.05)
                    }

                    // 바닥 마법진 연출 (회전하는 느낌)
                    val angle = (time * 10).toDouble()
                    val rad = Math.toRadians(angle)
                    val x = Math.cos(rad) * 2.5
                    val z = Math.sin(rad) * 2.5
                    luckyPlayer.world.spawnParticle(Particle.TOTEM, loc.clone().add(x, 0.1, z), 5, 0.1, 0.1, 0.1, 0.05)
                    luckyPlayer.world.spawnParticle(Particle.TOTEM, loc.clone().add(-x, 0.1, -z), 5, 0.1, 0.1, 0.1, 0.05)

                    time += 2
                }
            }.runTaskTimer(RPGCORE.instance, 0L, 2L)

        }, 180L)

        // [Step 5] 여운 (14초): 마지막 사운드와 액션바
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            allPlayers.forEach {
                it.playSound(it.location, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 0.5f)
                it.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                    net.md_5.bungee.api.chat.TextComponent("§6새로운 전설이 시작되었습니다."))
            }
        }, 280L)
    }
}