package org.wayggstar.rPGCORE.passive

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.stat.StatModifier

class PassiveGUI : Listener {

    private val TITLE = "${ChatColor.GOLD}${ChatColor.BOLD}Passive Tree"
    private val SIZE = 54
    private val PASSIVE_SOURCE = "PASSIVE_SYSTEM"


    fun open(player: Player, tree: PassiveTree?) {
        if (tree == null) return

        val inv = Bukkit.createInventory(null, SIZE, TITLE)

        val empty = ItemStack(Material.GRAY_STAINED_GLASS_PANE)
        val emptyMeta = empty.itemMeta
        emptyMeta?.setDisplayName(" ")
        empty.itemMeta = emptyMeta

        for (i in 0 until SIZE) inv.setItem(i, empty)

        for ((slot, node) in treeNodesWithSlots(tree)) {
            inv.setItem(slot, createItemForNode(player, node))
        }

        player.openInventory(inv)
    }

    private fun treeNodesWithSlots(tree: PassiveTree): Map<Int, PassiveNode> {
        val map = mutableMapOf<Int, PassiveNode>()
        for (s in 0 until SIZE) {
            tree.getNodeAtSlot(s)?.let { map[s] = it }
        }
        return map
    }

    private fun createItemForNode(player: Player, node: PassiveNode): ItemStack {
        val item = ItemStack(Material.NETHER_STAR)
        val meta = item.itemMeta ?: run {
            item.itemMeta = Bukkit.getItemFactory().getItemMeta(Material.NETHER_STAR)
            item.itemMeta!!
        }

        val pdata = PassivePlayerDataManager.get(player)
        val learned = pdata.learned.contains(node.id)
        val canLearn = !learned && player.level >= node.requiredLevel && (pdata.passivePoints >= node.cost)

        val displayName = when {
            learned -> "${ChatColor.AQUA}${node.name} ${ChatColor.GRAY}(배움)"
            canLearn -> "${ChatColor.GREEN}${node.name}"
            else -> "${ChatColor.GRAY}${node.name}"
        }
        meta.setDisplayName(displayName)

        val lore = mutableListOf<String>()
        lore.add("${ChatColor.WHITE}설명: ${ChatColor.YELLOW}${node.description}")
        lore.add("${ChatColor.WHITE}필요 레벨: ${ChatColor.GOLD}${node.requiredLevel}   ${ChatColor.WHITE}비용: ${ChatColor.GOLD}${node.cost}")
        lore.add(" ")
        lore.add("${ChatColor.WHITE}효과:")
        for (e in node.effects) {
            lore.add(" ${ChatColor.GRAY}- ${ChatColor.YELLOW}${e.stat} ${ChatColor.WHITE}+${e.value}")
        }
        lore.add(" ")
        lore.add(
            when {
                learned -> "${ChatColor.AQUA}이미 배운 패시브"
                canLearn -> "${ChatColor.GREEN}클릭하여 배우기"
                else -> "${ChatColor.RED}조건 미달"
            }
        )

        meta.lore = lore
        item.itemMeta = meta
        return item
    }

    @EventHandler
    fun onClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return
        if (e.view.title != TITLE) return
        e.isCancelled = true

        val slot = e.slot
        val playerJob = PassivePlayerDataManager.get(player).classId ?: return
        val tree = PassiveTreeManager.getTree(playerJob) ?: return
        val node = tree.getNodeAtSlot(slot) ?: return

        val pdata = PassivePlayerDataManager.get(player)

        if (pdata.learned.contains(node.id)) {
            player.sendMessage("${ChatColor.AQUA}이미 배운 패시브입니다.")
            return
        }
        if (player.level < node.requiredLevel) {
            player.sendMessage("${ChatColor.RED}레벨이 부족합니다.")
            return
        }
        if (pdata.passivePoints < node.cost) {
            player.sendMessage("${ChatColor.RED}패시브 포인트가 부족합니다.")
            return
        }

        pdata.passivePoints -= node.cost
        pdata.learned.add(node.id)
        PassivePlayerDataManager.save(player)

        val statData = StatDataManager.get(player)
        for (effect in node.effects) {
            statData.addModifier(StatModifier(PASSIVE_SOURCE, effect.stat, effect.value))
        }

        StatDataManager.recalculateAllStats(player)

        player.world.spawnParticle(org.bukkit.Particle.END_ROD, player.location.add(0.0, 1.0, 0.0), 20, 0.3, 0.6, 0.3)
        player.playSound(player.location, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f)

        player.sendMessage("${ChatColor.GREEN}패시브 ${ChatColor.YELLOW}${node.name} ${ChatColor.WHITE}을(를) 배웠습니다!")
        player.closeInventory()

        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable { open(player, tree) }, 2L)
    }

    @EventHandler
    fun onJobItemUse(e: PlayerInteractEvent) {
        if (e.action != Action.RIGHT_CLICK_AIR && e.action != Action.RIGHT_CLICK_BLOCK) return
        val item = e.item ?: return
        val meta: ItemMeta = item.itemMeta ?: return
        val nameRaw = meta.displayName ?: return
        val stripped = ChatColor.stripColor(nameRaw) ?: return

        val player = e.player

        when {
            stripped.contains("대악마 전직서", ignoreCase = true) -> {
                e.isCancelled = true
                setJob(player, "대악마")
            }
            stripped.contains("대천사 전직서", ignoreCase = true) -> {
                e.isCancelled = true
                setJob(player, "대천사")
            }
        }
    }

    private fun setJob(p: Player, job: String) {
        val data = PassivePlayerDataManager.get(p)

        if (data.classId == job) {
            p.sendMessage("${ChatColor.RED}이미 해당 직업입니다.")
            return
        }

        data.classId = job
        data.learned.clear()
        data.passivePoints = 0
        PassivePlayerDataManager.save(p)

        p.world.spawnParticle(org.bukkit.Particle.FIREWORKS_SPARK, p.location.add(0.0, 1.0, 0.0), 40, 0.4, 0.7, 0.4)
        p.world.playSound(p.location, org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f)

        val title = if (job.equals("대천사", ignoreCase = true)) "${ChatColor.WHITE}[${ChatColor.AQUA}대천사${ChatColor.WHITE}]" else "${ChatColor.WHITE}[${ChatColor.DARK_RED}대악마${ChatColor.WHITE}]"

        p.sendMessage(" ")
        p.sendMessage("${ChatColor.GOLD}─────────────")
        p.sendMessage("   $title ${ChatColor.YELLOW}전직 완료!")
        p.sendMessage("${ChatColor.GOLD}─────────────")
        p.sendMessage(" ")

        val desiredTreeId = when (job.lowercase()) {
            "angel", "대천사", "archangel" -> "대천사"
            "demon", "대악마", "demonlord" -> "대악마"
            else -> job.lowercase()
        }
        val tree = PassiveTreeManager.getTree(desiredTreeId) ?: PassiveTreeManager.getAnyTree()
        if (tree != null) {
            Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable { open(p, tree) }, 6L)
        }

        StatDataManager.recalculateAllStats(p)
    }
}