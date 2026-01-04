package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.wayggstar.rPGCORE.RPGCORE
import kotlin.random.Random

object EnhancementManager {

    /**
     * 장비 아이템에 대해 강화 주문서를 사용하여 강화를 시도합니다.
     */
    fun tryEnhance(player: Player, itemStack: ItemStack, enhancementScroll: ItemStack) {

        val scrollId = ItemUtils.getItemId(enhancementScroll) ?: run {
            player.sendMessage("§c강화서 ID를 찾을 수 없습니다."); return
        }
        val scrollData = ItemDataLoader.getScrollData(scrollId) ?: run {
            player.sendMessage("§c강화서 데이터를 찾을 수 없습니다."); return
        }

        val currentLevel = ItemUtils.getEnhanceLevel(itemStack)

        // 1. 주문서 소모
        if (enhancementScroll.amount <= 0) return
        enhancementScroll.amount--

        // 2. 확률 판정
        val isSuccessRoll = Random.nextDouble() < scrollData.successRate
        // RPGCORE.instance.logger.info("강화 시도: ${scrollData.successRate * 100}% 확률, 결과: ${if (isSuccessRoll) "성공" else "실패"}")

        if (isSuccessRoll) {
            // ----------------------------------------------------
            // 3. 강화 성공 로직
            // ----------------------------------------------------

            val newLevel = currentLevel + 1
            ItemUtils.setEnhanceLevel(itemStack, newLevel) // 레벨 NBT 업데이트

            // 스탯 증가 (NBT 업데이트)
            scrollData.stats.forEach { (statKey, incrementValue) ->
                val currentNBTValue = ItemUtils.getNBTStatValue(itemStack, statKey)
                val newNBTValue = currentNBTValue + incrementValue
                ItemUtils.setNBTStatValue(itemStack, statKey, newNBTValue)
            }

            // 요구 조건 증가 (NBT 업데이트)
            scrollData.requiremnets.forEach { (reqKey, incrementValue) ->
                val currentNBTValue = ItemUtils.getNBTRequirementValue(itemStack, reqKey)
                val newNBTValue = currentNBTValue + incrementValue
                ItemUtils.setNBTRequirementValue(itemStack, reqKey, newNBTValue)
            }

            // 로어 업데이트 (변경된 NBT를 기반으로 로어 재생성)
            ItemUtils.updateLore(itemStack)

            player.sendMessage("§a[강화 성공] §7장비가 §e+${newLevel}§7로 강화되었으며, 스탯이 증가했습니다!")

        } else {
            // ----------------------------------------------------
            // 4. 강화 실패 로직 (현재는 아이템 보존)
            // ----------------------------------------------------

            // 💡 확장 지점: 강화 실패 시 페널티 로직 추가 가능
            /*
            if (currentLevel >= 5) {
                // 특정 레벨 이상일 경우 파괴/하락 로직 추가
                ItemUtils.setEnhanceLevel(itemStack, currentLevel - 1)
                ItemUtils.updateLore(itemStack)
                player.sendMessage("§c[강화 실패] 강화 레벨이 1 하락했습니다!")
                return
            }
            */

            player.sendMessage("§c[강화 실패] §7확률 판정에 실패했습니다. 아이템은 안전합니다. (강화서 소모)")
        }
    }
}