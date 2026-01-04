package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.Bukkit
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.*
import org.bukkit.inventory.ItemStack
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.configs.ConfigManager
import org.wayggstar.rPGCORE.rpgItems.enhancement.EnhancementGUI
import org.wayggstar.rPGCORE.rpgItems.skill.DoubleShiftManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillDataManager

class EquipmentListener: Listener {

    private fun scheduleFullEquipmentUpdate(player: Player) {
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            EquipmentManager.updateEquipment(player)
        }, 1L)
    }

    private fun getRpgItemData(item: ItemStack): ItemData? {
        val itemId = ItemUtils.getItemId(item) ?: return null
        return ItemDataLoader.getItemById(itemId)
    }

    @EventHandler
    fun onInventoryClick(e: InventoryClickEvent) {
        val player = e.whoClicked as? Player ?: return

        val isArmorSlot = e.slotType == InventoryType.SlotType.ARMOR
        val isShiftClickAction = e.isShiftClick && e.clickedInventory?.type == InventoryType.PLAYER
        val isHotbarSwapToEquipment = e.action == InventoryAction.HOTBAR_SWAP && isArmorSlot
        val isEquipmentSlotChange = isArmorSlot || isShiftClickAction || isHotbarSwapToEquipment

        if (isEquipmentSlotChange) {
            scheduleFullEquipmentUpdate(player)
        }

        val itemToEquip = e.currentItem ?: e.cursor

        if (itemToEquip != null && !itemToEquip.type.isAir) {

            if (ItemUtils.getItemType(itemToEquip) == RPGItemType.EQUIPMENT) {
                val itemData = getRpgItemData(itemToEquip)
                if (itemData != null) {
                    if (isEquipmentSlotChange && !ItemRequirementChecker.canEquip(player, itemData)) {
                        e.isCancelled = true
                        player.sendMessage("§c해당 아이템을 착용하기 위한 조건을 만족하지 않습니다.")
                        val missing = ItemRequirementChecker.getMissingRequirements(player, itemData)
                        missing.forEach { player.sendMessage("§7- ${it}") }
                    }
                }
            }
        }
    }

    @EventHandler
    fun onItemHeld(e: PlayerItemHeldEvent) {
        val player = e.player
        val newSlotItem = player.inventory.getItem(e.newSlot)

        scheduleFullEquipmentUpdate(player)

        if (newSlotItem == null || newSlotItem.type.isAir) return

        if (ItemUtils.getItemType(newSlotItem) == RPGItemType.EQUIPMENT) {
            val itemData = getRpgItemData(newSlotItem) ?: return

            if (!ItemRequirementChecker.canEquip(player, itemData)) {
                e.isCancelled = true
                player.sendMessage("§c이 무기를 사용하기 위한 조건을 만족하지 않습니다.")
                val missing = ItemRequirementChecker.getMissingRequirements(player, itemData)
                missing.forEach { player.sendMessage("§7- $it") }

                scheduleFullEquipmentUpdate(player)
            }
        }
    }

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        if (!ConfigManager.rpgItemsEnabled) return
        val player = event.player
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            EquipmentManager.updateEquipment(player)
            ItemEffectManager.handlePassive(player)
        }, 5L)
    }

    @EventHandler
    fun onQuit(e: PlayerQuitEvent) {
        val player = e.player
        ItemEffectManager.handleClearEffects(player)
    }

    @EventHandler
    fun onPlayerInteract(e: PlayerInteractEvent) {
        val player = e.player
        val item = player.inventory.itemInMainHand
        if (item.type.isAir) return

        if (ItemUtils.getItemType(item) != RPGItemType.EQUIPMENT) return

        val itemData = getRpgItemData(item) ?: return

        val clickType = when (e.action) {
            Action.RIGHT_CLICK_AIR -> if (player.isSneaking) "SHIFT_RIGHT_CLICK" else "RIGHT_CLICK"
            Action.RIGHT_CLICK_BLOCK -> if (player.isSneaking) "SHIFT_RIGHT_CLICK" else "RIGHT_CLICK"

            else -> return
        }

        val effects = itemData.effects.filter { it.type == EffectType.ON_CLICK && it.clickType == clickType }

        effects.forEach { effect ->
            ItemEffectManager.applyEffect(player, player, effect)
        }

        if (effects.isNotEmpty()) {
            scheduleFullEquipmentUpdate(player)
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    fun onPlayerSwingArm(e: PlayerAnimationEvent) {
        if (e.animationType != PlayerAnimationType.ARM_SWING) return

        val player = e.player
        val item = player.inventory.itemInMainHand
        if (item.type.isAir) return

        if (ItemUtils.getItemType(item) != RPGItemType.EQUIPMENT) return

        val itemData = getRpgItemData(item) ?: return

        val clickType = if (player.isSneaking) "SHIFT_LEFT_CLICK" else "LEFT_CLICK"

        val effects = itemData.effects.filter { it.type == EffectType.ON_CLICK && it.clickType == clickType }

        effects.forEach { effect ->
            ItemEffectManager.applyEffect(player, player, effect)
        }

        if (effects.isNotEmpty()) {
            scheduleFullEquipmentUpdate(player)
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    fun onPlayerSwapItem(e: PlayerSwapHandItemsEvent) {
        val player = e.player
        val item = player.inventory.itemInMainHand
        if (item.type.isAir) return

        if (ItemUtils.getItemType(item) != RPGItemType.EQUIPMENT) return

        val itemData = getRpgItemData(item) ?: return

        val clickType = "F"

        val effects = itemData.effects.filter { it.type == EffectType.ON_CLICK && it.clickType == clickType }

        effects.forEach { effect ->
            ItemEffectManager.applyEffect(player, player, effect)
            e.isCancelled = true
        }

        if (effects.isNotEmpty()) {
            scheduleFullEquipmentUpdate(player)
        }
    }
    @EventHandler
    fun onThrowItem(e: PlayerDropItemEvent) {
        val player = e.player
        val item = e.itemDrop.itemStack

        if (ItemUtils.getItemType(item) == RPGItemType.EQUIPMENT) {
            val itemData = getRpgItemData(item) ?: return

            if (itemData.bind == true && !player.isOp) {
                e.isCancelled = true
                player.sendMessage("§c이 아이템은 버릴 수 없습니다!")
                return
            }
            scheduleFullEquipmentUpdate(player)
        }
    }

    @EventHandler
    fun onShift(event: PlayerToggleSneakEvent) {
        val player = event.player

        if (!event.isSneaking) return

        if (DoubleShiftManager.checkDoubleShift(player)) {

            val clickType = "DOUBLE_SHIFT"

            val item = player.inventory.itemInMainHand
            if (item.type.isAir) return
            if (ItemUtils.getItemType(item) != RPGItemType.EQUIPMENT) return

            val itemData = getRpgItemData(item) ?: return

            val effects = itemData.effects.filter {
                it.type == EffectType.ON_CLICK &&
                        it.clickType == clickType
            }

            effects.forEach { effect ->
                ItemEffectManager.applyEffect(player, player, effect)
            }

            if (effects.isNotEmpty()) {
                scheduleFullEquipmentUpdate(player)
            }
        }
    }
}