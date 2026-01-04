package org.wayggstar.rPGCORE.rpgItems.enhancement

import org.bukkit.Bukkit
import org.bukkit.Sound
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.rpgItems.EnhancementManager
import org.wayggstar.rPGCORE.rpgItems.EquipmentManager
import org.wayggstar.rPGCORE.rpgItems.ItemUtils
import org.wayggstar.rPGCORE.rpgItems.ItemDataLoader
import org.wayggstar.rPGCORE.rpgItems.RPGItemType
import org.bukkit.inventory.ItemStack

class EnhancementListener : Listener {

    private val ITEM_SLOT = 1
    private val SCROLL_SLOT = 3
    private val ENHANCE_BUTTON_SLOT = 5
    private val RESULT_SLOT = 7

    private val BACKGROUND_SLOTS = listOf(0, 2, 4, 6, 8)

    @org.bukkit.event.EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return

        if (event.inventory.holder !is EnhancementGUI) return

        val clickedSlot = event.slot

        if (event.clickedInventory != null && event.clickedInventory!!.holder is EnhancementGUI) {

            if (BACKGROUND_SLOTS.contains(clickedSlot)) {
                event.isCancelled = true
                return
            }

            if (clickedSlot == ENHANCE_BUTTON_SLOT) {
                event.isCancelled = true
                processEnhancementAttempt(player, event.inventory)
                return
            }

            if (event.inventory.getItem(RESULT_SLOT) != null) {
                if (clickedSlot == ITEM_SLOT || clickedSlot == SCROLL_SLOT) {
                    event.isCancelled = true
                    player.sendMessage("§e[알림] 강화 결과를 먼저 인벤토리로 가져가세요.")
                    return
                }
            }

            val allowedInteractionSlots = listOf(ITEM_SLOT, SCROLL_SLOT, RESULT_SLOT)

            if (clickedSlot < event.inventory.size && !allowedInteractionSlots.contains(clickedSlot)) {
                event.isCancelled = true
                return
            }
        }
    }

    private fun processEnhancementAttempt(player: Player, inventory: Inventory) {
        val itemToEnhance = inventory.getItem(ITEM_SLOT)
        val enhancementScroll = inventory.getItem(SCROLL_SLOT)

        if (inventory.getItem(RESULT_SLOT) != null) {
            player.sendMessage("§c[강화 실패] 강화 결과를 먼저 가져가세요.")
            return
        }

        if (itemToEnhance == null || enhancementScroll == null) {
            player.sendMessage("§c[강화 실패] 강화 대상 아이템과 강화 주문서가 모두 필요합니다.")
            return
        }

        // NBT 타입 검증: 장비
        if (ItemUtils.getItemType(itemToEnhance) != RPGItemType.EQUIPMENT) {
            player.sendMessage("§c[강화 실패] 강화 대상 슬롯에는 RPG 장비만 배치할 수 있습니다. (유형 오류)")
            return
        }

        // NBT 타입 검증: 강화 주문서
        if (ItemUtils.getItemType(enhancementScroll) != RPGItemType.SCROLL) {
            player.sendMessage("§c[강화 실패] 강화 주문서 슬롯에는 유효한 강화 주문서만 배치할 수 있습니다. (유형 오류)")
            return
        }

        val scrollId = ItemUtils.getItemId(enhancementScroll)
        if (scrollId == null || ItemDataLoader.getScrollData(scrollId) == null) {
            player.sendMessage("§c[강화 실패] 유효하지 않은 강화 주문서입니다. (데이터 오류)")
            return
        }

        val initialLevel = ItemUtils.getEnhanceLevel(itemToEnhance)

        // 강화 로직 실행
        EnhancementManager.tryEnhance(player, itemToEnhance, enhancementScroll)

        val finalLevel = ItemUtils.getEnhanceLevel(itemToEnhance)

        // 강화 성공/실패 소리 출력
        if (finalLevel > initialLevel) {
            player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f)
        } else {
            player.playSound(player.location, Sound.BLOCK_ANVIL_LAND, 1.0f, 0.8f)
        }

        // 결과 슬롯에 업데이트된 아이템 배치 및 입력 슬롯 비우기
        inventory.setItem(RESULT_SLOT, itemToEnhance)
        inventory.setItem(ITEM_SLOT, null)

        // 강화서 잔여 수량 처리
        if (enhancementScroll.amount <= 0) {
            inventory.setItem(SCROLL_SLOT, null)
        } else {
            inventory.setItem(SCROLL_SLOT, enhancementScroll)
        }

        // 🚨 장비 스탯이 플레이어에게 다시 적용되도록 업데이트
        Bukkit.getScheduler().runTaskLater(RPGCORE.instance, Runnable {
            EquipmentManager.updateEquipment(player)
        }, 1L)
    }
}