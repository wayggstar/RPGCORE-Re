package org.wayggstar.rPGCORE.rpgItems


import io.lumine.mythic.api.adapters.AbstractEntity
import io.lumine.mythic.api.adapters.AbstractLocation
import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import org.wayggstar.rPGCORE.configs.ConfigManager
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.stat.StatModifier
import io.lumine.mythic.api.skills.SkillTrigger
import io.lumine.mythic.bukkit.BukkitAPIHelper
import io.lumine.mythic.core.skills.SkillTriggers
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.rpgItems.skill.CooldownManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillDataManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillType
import org.wayggstar.rPGCORE.stat.StatApplier
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys
import org.wayggstar.rPGCORE.stat.effects.getStatMetaDouble
import java.util.*

object ItemEffectManager {
    private val lastCooldownMessageTime = mutableMapOf<UUID, Long>()
    private const val MESSAGE_COOLDOWN_MS = 1000L

    fun handleOnHitEffects(attacker: Player, target: LivingEntity, weapon: ItemStack) {
        if (!ConfigManager.rpgItemsEnabled) return
        val itemId = ItemUtils.getItemId(weapon) ?: return
        val itemData = ItemDataLoader.getItemById(itemId) ?: return

        itemData.effects.filter { it.type == EffectType.ON_HIT }.forEach { effect ->
            val chance = effect.chance ?: 1.0
            if (Math.random() <= chance) {
                applyEffect(attacker, target, effect)
            }
        }
    }

    fun handleOnEquip(player: Player, itemData: ItemData) {
        itemData.effects.filter { it.type == EffectType.ON_EQUIP }.forEach { effect ->
            applyStatEffect(player, effect, "equip-${itemData.id}")
        }
    }

    fun handlePassive(player: Player) {
        if (!ConfigManager.rpgItemsEnabled) return

        val equippedItems = listOfNotNull(
            player.inventory.helmet,
            player.inventory.chestplate,
            player.inventory.leggings,
            player.inventory.boots,
            player.inventory.itemInMainHand
        ).filter { it.type.isAir.not() }

        equippedItems.forEach { item ->
            val itemId = ItemUtils.getItemId(item) ?: return@forEach
            val data = ItemDataLoader.getItemById(itemId) ?: return@forEach
            data.effects.filter { it.type == EffectType.PASSIVE }.forEach { effect ->
                applyStatEffect(player, effect, "passive-$itemId")
            }
        }
    }

    fun handleClearEffects(player: Player) {
        player.activePotionEffects.forEach { effect ->
            player.removePotionEffect(effect.type)
        }
    }

    fun applyEffect(attacker: Player, target: LivingEntity, effect: ItemEffect) {

        val chance = effect.chance ?: 1.0
        val rand = Math.random()
        if (rand > chance) {
            RPGCORE.instance.logger.info("효과 발동 실패 (확률 미달)")
            return
        }

        when (effect.action) {
            "CAST_SKILL" -> {
                val customSkillId = effect.skill ?: run {
                    RPGCORE.instance.logger.info("스킬 ID가 null임")
                    return
                }

                val customSkill = SkillDataManager.getSkillById(customSkillId) ?: run {
                    RPGCORE.instance.logger.warning("ID '$customSkillId'를 가진 스킬을 찾을 수 없습니다.")
                    return
                }

                val playerId = attacker.uniqueId
                val skillId = customSkill.id

                if (CooldownManager.isOnCooldown(playerId.toString(), skillId)) {
                    val remaining = CooldownManager.getRemainingCooldown(playerId.toString(), skillId)
                    val now = System.currentTimeMillis()

                    val lastSentTime = lastCooldownMessageTime[playerId] ?: 0L

                    if (now - lastSentTime >= MESSAGE_COOLDOWN_MS) {

                        val seconds = remaining / 1000

                        val formattedMessage = "§8§l! §f재사용 대기시간이 §e§o${seconds}s §7남았습니다."

                        attacker.sendMessage(formattedMessage)

                        lastCooldownMessageTime[playerId] = now
                    }

                    return
                }

                val baseCd = customSkill.cooldown
                val cdr = attacker.getStatMetaDouble(StatMetaKeys.SKILL_CDR_PERCENT, 0.0).coerceIn(0.0, 99.0)
                val adjustedCd = (baseCd * (1.0 - cdr / 100.0)).toLong()

                try {
                    if (customSkill.type == SkillType.MYSTICMOB) {
                        customSkill.executor.execute(attacker, target, customSkill)
                    } else {
                        customSkill.executor.execute(attacker, target, customSkill)
                    }

                    CooldownManager.setCooldown(playerId.toString(), skillId, adjustedCd)

                } catch (ex: Exception) {
                    RPGCORE.instance.logger.severe("스킬 '${customSkill.name}' 실행 중 오류 발생:")
                    ex.printStackTrace()
                }
            }
            else -> {
                RPGCORE.instance.logger.info("알 수 없는 액션: ${effect.action}, 처리 생략")
            }
        }
    }
    private fun applyStatEffect(player: Player, effect: ItemEffect, source: String) {
        if (effect.stat != null && effect.value != null) {
            StatDataManager.get(player).addModifier(
                StatModifier(source, effect.stat, effect.value)
            )
        }
    }
}