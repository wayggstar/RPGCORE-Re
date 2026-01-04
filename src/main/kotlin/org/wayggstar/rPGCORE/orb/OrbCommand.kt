package org.wayggstar.rPGCORE.orb

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.orb.OrbInventoryManager
import org.wayggstar.rPGCORE.orb.OrbType
import org.bukkit.NamespacedKey

class OrbCommand : CommandExecutor, TabCompleter {

    private val ORB_TYPE_KEY = NamespacedKey(RPGCORE.instance, "orb_type_key")
    private val ORB_LEVEL_KEY = NamespacedKey(RPGCORE.instance, "orb_level_key")

    private fun createOrbItem(type: OrbType, level: Int): ItemStack? {
        val material = when (type) {
            OrbType.TIME -> org.bukkit.Material.CLOCK
            OrbType.REGEN -> org.bukkit.Material.APPLE
            OrbType.DESTRUCTION -> org.bukkit.Material.DIAMOND_SWORD
            OrbType.SPEED -> org.bukkit.Material.FEATHER
            OrbType.CRITICAL -> org.bukkit.Material.REDSTONE
        }

        val item = ItemStack(material)
        setOrbData(item, type, level)
        return item
    }

    /**
     * Sets PersistentData and updates the display name of an existing item.
     */
    private fun setOrbData(item: ItemStack, type: OrbType, level: Int) {
        val meta = item.itemMeta ?: return

        // Set Persistent Data
        meta.persistentDataContainer.set(ORB_TYPE_KEY, PersistentDataType.STRING, type.name)
        meta.persistentDataContainer.set(ORB_LEVEL_KEY, PersistentDataType.INTEGER, level)

        // Set Display Name (using 'Tier' style)
        val levelName = when (level) {
            1 -> "3티어"
            2 -> "2티어"
            3 -> "1티어"
            4 -> "마스터 티어"
            else -> "알 수 없는 레벨"
        }
        val orbName = when (type) {
            OrbType.TIME -> "§6시간의 보주"
            OrbType.REGEN -> "§a재생의 보주"
            OrbType.DESTRUCTION -> "§c파괴의 보주"
            OrbType.SPEED -> "§b가속의 보주"
            OrbType.CRITICAL -> "§e치명의 보주"
        }

        meta.setDisplayName("§7§l[§7§l${levelName}§7§l]${orbName}")
        item.itemMeta = meta
    }

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {

        if (args.isEmpty()) {
            handleOpen(sender, args, label)
            return true
        }

        when (args[0].lowercase()) {
            "open" -> handleOpen(sender, args, label)
            "give" -> handleGive(sender, args, label)
            "set" -> handleSet(sender, args, label)
            else -> sender.sendMessage("§c알 수 없는 명령어입니다. /${label} 를 입력하세요.")
        }

        return true
    }

    private fun handleOpen(sender: CommandSender, args: Array<out String>, label: String) {
        val targetPlayer = if (args.size == 2) {
            Bukkit.getPlayer(args[1])
        } else {
            (sender as? Player)
        }

        if (targetPlayer == null) {
            sender.sendMessage("§c플레이어를 찾을 수 없습니다. 사용법: /${label} open [플레이어]")
            return
        }

        OrbInventoryManager.openInventory(targetPlayer)
        sender.sendMessage("§a${targetPlayer.name}의 보주 인벤토리를 열었습니다.")
    }

    private fun handleGive(sender: CommandSender, args: Array<out String>, label: String) {
        if (args.size < 4) {
            sender.sendMessage("§c사용법: /${label} give [플레이어] [타입] [레벨(1~4)]")
            return
        }

        val targetPlayer = Bukkit.getPlayer(args[1])
        if (targetPlayer == null) {
            sender.sendMessage("§c플레이어 ${args[1]}을(를) 찾을 수 없습니다.")
            return
        }

        val type: OrbType = try {
            OrbType.valueOf(args[2].uppercase())
        } catch (e: IllegalArgumentException) {
            sender.sendMessage("§c유효하지 않은 보주 타입입니다. (TIME, REGEN, DESTRUCTION, SPEED, CRITICAL)")
            return
        }

        val level: Int = args[3].toIntOrNull() ?: run {
            sender.sendMessage("§c레벨은 1부터 4 사이의 숫자여야 합니다.")
            return
        }

        if (level !in 1..4) {
            sender.sendMessage("§c레벨은 1부터 4 사이의 숫자여야 합니다.")
            return
        }

        val orbItem = createOrbItem(type, level)
        if (orbItem == null) {
            sender.sendMessage("§c보주 아이템 생성 중 오류가 발생했습니다.")
            return
        }

        targetPlayer.inventory.addItem(orbItem)
        sender.sendMessage("§a${targetPlayer.name}에게 ${type.name} 보주 레벨 ${level}을(를) 지급했습니다.")
    }

    private fun handleSet(sender: CommandSender, args: Array<out String>, label: String) {
        val player = sender as? Player
        if (player == null) {
            sender.sendMessage("§c이 명령어는 플레이어만 사용할 수 있습니다.")
            return
        }

        if (args.size < 3) {
            sender.sendMessage("§c사용법: /${label} set [타입] [레벨(1~4)]")
            return
        }

        val item = player.inventory.itemInMainHand
        if (item.type.isAir) {
            sender.sendMessage("§c손에 아무것도 들고 있지 않습니다.")
            return
        }

        val type: OrbType = try {
            OrbType.valueOf(args[1].uppercase())
        } catch (e: IllegalArgumentException) {
            sender.sendMessage("§c유효하지 않은 보주 타입입니다. (TIME, REGEN, DESTRUCTION, SPEED, CRITICAL)")
            return
        }

        val level: Int = args[2].toIntOrNull() ?: run {
            sender.sendMessage("§c레벨은 1부터 4 사이의 숫자여야 합니다.")
            return
        }

        if (level !in 1..4) {
            sender.sendMessage("§c레벨은 1부터 4 사이의 숫자여야 합니다.")
            return
        }

        setOrbData(item, type, level)
        player.sendMessage("§a들고 있는 아이템에 ${type.name} 보주 레벨 ${level}이(가) 성공적으로 설정되었습니다.")
    }


    override fun onTabComplete(sender: CommandSender, command: Command, label: String, args: Array<out String>): List<String>? {
        if (!sender.isOp) return null

        return when (args.size) {
            1 -> listOf("open", "give", "set").filter { it.startsWith(args[0], true) }
            2 -> when (args[0].lowercase()) {
                "open", "give" -> Bukkit.getOnlinePlayers().map { it.name }.filter { it.startsWith(args[1], true) }
                "set" -> OrbType.entries.map { it.name }.filter { it.startsWith(args[1], true) }
                else -> emptyList()
            }
            3 -> when (args[0].lowercase()) {
                "give" -> OrbType.entries.map { it.name }.filter { it.startsWith(args[2], true) }
                "set" -> listOf("1", "2", "3", "4").filter { it.startsWith(args[2], true) }
                else -> emptyList()
            }
            4 -> when (args[0].lowercase()) {
                "give" -> listOf("1", "2", "3", "4").filter { it.startsWith(args[3], true) }
                else -> emptyList()
            }
            else -> emptyList()
        }
    }
}