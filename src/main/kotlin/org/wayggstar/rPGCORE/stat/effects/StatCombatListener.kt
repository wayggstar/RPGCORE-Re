package org.wayggstar.rPGCORE.stat.effects

import io.lumine.mythic.bukkit.events.MythicDamageEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.scheduler.BukkitRunnable
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.msg.MessageManager
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys.HOLY_EXPLOSION
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys.HOLY_FIRST_HIT
import kotlin.math.max
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys.HOLY_EXPLOSION_CHANCE
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys.HOLY_FIRST_HIT
import kotlin.math.max
import kotlin.random.Random
import studio.magemonkey.fabled.api.event.SkillDamageEvent
import kotlin.math.min

class FabledCombatListener : Listener {

    private val holyFirstHitCooldowns = mutableMapOf<Player, Long>()

    // ⭐️ SkillDamageEvent: 5600 데미지 계산의 핵심
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onFabledSkillDamage(event: SkillDamageEvent) {
        val attacker = event.damager as? Player ?: return
        val target = event.target

        val skillCoefficient = event.damage

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §7받은 스킬 계수: $skillCoefficient")
        }

        var finalDamage = calculatePlayerDamage(attacker, target)

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §7기본 데미지 (스탯 적용): $finalDamage")
        }

        finalDamage *= skillCoefficient

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §e최종 계산 데미지 (계수 적용): $finalDamage")
        }

        attacker.setMetadata("SKILL_PROCESSED", FixedMetadataValue(RPGCORE.instance, true))

        if (target is Player) {
            val dodgeChance = target.getDodgeChance()
            if (Random.nextDouble() < dodgeChance / 100.0) {
                target.sendMessage(MessageManager.get("combat.dodge"))
                event.isCancelled = true
                return
            }

            val def = target.getDefense()
            val defpeen = attacker.getArmorPenetration()

            // ⭐️ 방어력 적용 로직 수정: 방어 관통 적용 후 남은 방어력만큼 차감
            finalDamage = max(0.0, finalDamage - max(0.0, def - defpeen))
        }

        val lifesteal = attacker.getLifeStealAmount()
        val currentHealth = attacker.health
        val maxHealth = attacker.maxHealth
        attacker.health = min(currentHealth + lifesteal, maxHealth)

        if (finalDamage <= 0.0) {
            event.isCancelled = true
        } else {
            event.damage = finalDamage
        }
    }

    // ---

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onEntityDamageByPlayer(event: EntityDamageByEntityEvent) {
        val attacker = event.damager as? LivingEntity ?: return
        val target = event.entity as? LivingEntity ?: return

        if (attacker.hasMetadata("SKILL_PROCESSED")) {
            if (RPGCORE.DEBUG_MODE) {
                (attacker as? Player)?.sendMessage("§3[DEBUG] §6[EntityDamage] §7스킬 플래그 감지. 데미지 계산 스킵. ({${event.damage}})")
            }

            object : BukkitRunnable() {
                override fun run() {
                    attacker.removeMetadata("SKILL_PROCESSED", RPGCORE.instance)
                }
            }.runTaskLater(RPGCORE.instance, 1L)
            return
        }

        var finalDamage: Double

        if (attacker is Player) {
            finalDamage = calculatePlayerDamage(attacker, target)
        } else {
            if (target !is Player) return

            finalDamage = event.damage

            if (RPGCORE.DEBUG_MODE) {
                (target as? Player)?.sendMessage("§3[DEBUG] §6[MonsterAttack] §7몬스터 기본 데미지 (Bukkit): ${finalDamage}")
            }
        }

        if (target is Player) {
            val dodgeChance = target.getDodgeChance()
            if (Random.nextDouble() < dodgeChance / 100.0) {
                target.sendMessage(MessageManager.get("combat.dodge"))
                event.isCancelled = true
                return
            }

            val def = target.getDefense()

            val attackerPenetration = if (attacker is Player) {
                attacker.getArmorPenetration()
            } else {
                0.0
            }

            finalDamage = max(0.0, finalDamage - max(0.0, def - attackerPenetration))

            if (RPGCORE.DEBUG_MODE) {
                target.sendMessage("§3[DEBUG] §6[MonsterAttack] §7방어력($def) 및 관통력($attackerPenetration) 적용 후 데미지: $finalDamage")
            }
        }

        if (attacker is Player) {
            val lifesteal = attacker.getLifeStealAmount()
            val currentHealth = attacker.health
            val maxHealth = attacker.maxHealth
            attacker.health = min(currentHealth + lifesteal, maxHealth)
        }
        if (finalDamage <= 0.0) event.isCancelled = true
        else event.damage = finalDamage
    }


    private fun calculatePlayerDamage(attacker: Player, target: LivingEntity): Double {
        var damage = attacker.getAttackDamageStat()
        val messages = mutableListOf<String>()

        val isSkillProcessing = attacker.hasMetadata("SKILL_PROCESSED")

        // ⭐️ [로그 수정] 일반 공격일 때만 상세 디버그 출력
        if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7기본 공격력: $damage")
            attacker.sendMessage("§3[DEBUG] §7대상: ${target.name}")
        }

        val atDamage = damage * attacker.getPhyDamageMultiplier()
        damage *= attacker.getPhyDamageMultiplier()

        if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7물리 배율 적용 후: $damage")
        }
        val lowHpBonus = attacker.getLowHpDamage()
        if (attacker.health / attacker.maxHealth <= 0.3 && lowHpBonus > 0.0) {
            val bonus = atDamage * lowHpBonus
            damage += bonus
            messages.add("§4§l[파열의 욕망] §7체력 30% 이하! §6+${bonus.toInt()} 공격력 발동!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §c저체력 보너스 적용: +${bonus.toInt()}")
            }
        }

        val extraChance = attacker.getExtraDamageChance()
        val extraPercent = attacker.getExtraDamagePercent()
        if (Random.nextDouble() < extraChance && extraPercent > 0.0) {
            val extra = atDamage * extraPercent
            damage += extra
            messages.add("§c§l[지옥의 잔불] §7추가 피해 발생! §6+${extra.toInt()} 데미지!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7지옥 잔불 발동: chance=$extraChance percent=$extraPercent")
            }
        }

        val shardChance = attacker.getDarkShardChance()
        val shardPercent = attacker.getDarkShard()
        if (Random.nextDouble() < shardChance && shardPercent > 0.0) {
            val extra = atDamage * shardPercent
            damage += extra
            messages.add("§5§l[심연의 울림] §7암흑 파편 발동! §6+${extra.toInt()} 피해!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7암흑 파편 발동: chance=$shardChance percent=$shardPercent")
            }
        }

        val beforeHoly = damage
        // applyHolyFirstHit 내부에서는 messages 리스트에만 추가합니다.
        damage = applyHolyFirstHit(attacker, damage, messages)
        if (RPGCORE.DEBUG_MODE && beforeHoly != damage && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7광휘의 검 발동: +${damage - beforeHoly}")
        }

        val holyExplosionPercent = attacker.getHolyExplosion()
        val holyExplosionChance = attacker.getHolyExplosionChance()
        if (Random.nextDouble() < holyExplosionChance && holyExplosionPercent > 0.0) {
            val extra = atDamage * holyExplosionPercent
            damage += extra
            messages.add("§b§l[천상 초월] §7빛 폭발! §6+${extra.toInt()} 피해!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7천상 폭발 발동: +${extra.toInt()}")
            }
        }

        val critRoll = Random.nextDouble()
        if (critRoll < attacker.getCritChance()) {
            val critDamage = damage * (attacker.getCritDamageMultiplier() - 1)
            damage *= attacker.getCritDamageMultiplier()
            messages.add("§e§l[크리티컬] §7공격! §6+${critDamage.toInt()} 데미지!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §e크리티컬 발생! 배율: ${attacker.getCritDamageMultiplier()}")
            }
        } else if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7크리티컬 미발생 (roll=$critRoll)")
        }

        if (RPGCORE.DEBUG_MODE) {
            // 이 로그는 스킬/일반 공격 모두 출력되어 최종 계산된 기본 데미지(700 혹은 770 등)를 확인합니다.
            attacker.sendMessage("§3[DEBUG] §a최종 데미지: $damage")
        }

        // ⭐️ [로그 수정] 일반 공격일 때만 사용자에게 보이는 상세 메시지 출력
        if (!isSkillProcessing) {
            messages.forEach { attacker.sendMessage(it) }
        }

        return max(0.0, damage)
    }

    // ---

    private fun applyHolyFirstHit(player: Player, damage: Double, messages: MutableList<String>): Double {
        val now = System.currentTimeMillis()
        val last = holyFirstHitCooldowns[player] ?: 0L
        val cooldown = 15_000L

        if (now - last < cooldown) return damage

        val firstHitPercent = player.getHolyFirstHit()
        if (firstHitPercent <= 0.0) return damage

        val extra = damage * firstHitPercent
        holyFirstHitCooldowns[player] = now
        messages.add("§f§l[광휘의 검] §7타격 발동! §6+${extra.toInt()} 빛 피해!")
        return damage + extra
    }
}

class MythicMobsCombatListener: Listener{

    private val holyFirstHitCooldowns = mutableMapOf<Player, Long>()

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onMMSkillDamage(event: MythicDamageEvent) {
        val attacker = event.caster as? Player ?: return
        val target = event.target as? LivingEntity ?: return

        val skillCoefficient = event.damage

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §7받은 스킬 계수: $skillCoefficient")
        }

        var finalDamage = calculatePlayerDamage(attacker, target)

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §7기본 데미지 (스탯 적용): $finalDamage")
        }

        finalDamage *= skillCoefficient

        if (RPGCORE.DEBUG_MODE) {
            attacker.sendMessage("§3[DEBUG] §6[SkillDamage] §e최종 계산 데미지 (계수 적용): $finalDamage")
        }

        attacker.setMetadata("SKILL_PROCESSED", FixedMetadataValue(RPGCORE.instance, true))

        if (target is Player) {
            val dodgeChance = target.getDodgeChance()
            if (Random.nextDouble() < dodgeChance / 100.0) {
                target.sendMessage(MessageManager.get("combat.dodge"))
                event.isCancelled = true
                return
            }

            val def = target.getDefense()
            val defpeen = attacker.getArmorPenetration()


            finalDamage = max(0.0, finalDamage - max(0.0, def - defpeen))
        }

        val lifesteal = attacker.getLifeStealAmount()
        val currentHealth = attacker.health
        val maxHealth = attacker.maxHealth
        attacker.health = min(currentHealth + lifesteal, maxHealth)

        if (finalDamage <= 0.0) {
            event.isCancelled = true
        } else {
            event.damage = finalDamage
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onEntityDamageByPlayer(event: EntityDamageByEntityEvent) {
        val attacker = event.damager as? LivingEntity ?: return
        val target = event.entity as? LivingEntity ?: return

        if (attacker.hasMetadata("SKILL_PROCESSED")) {
            if (RPGCORE.DEBUG_MODE) {
                (attacker as? Player)?.sendMessage("§3[DEBUG] §6[EntityDamage] §7스킬 플래그 감지. 데미지 계산 스킵. ({${event.damage}})")
            }

            object : BukkitRunnable() {
                override fun run() {
                    attacker.removeMetadata("SKILL_PROCESSED", RPGCORE.instance)
                }
            }.runTaskLater(RPGCORE.instance, 1L)
            return
        }

        var finalDamage: Double

        if (attacker is Player) {
            finalDamage = calculatePlayerDamage(attacker, target)
        } else {
            if (target !is Player) return

            finalDamage = event.damage

            if (RPGCORE.DEBUG_MODE) {
                (target as? Player)?.sendMessage("§3[DEBUG] §6[MonsterAttack] §7몬스터 기본 데미지 (Bukkit): ${finalDamage}")
            }
        }

        if (target is Player) {
            val dodgeChance = target.getDodgeChance()
            if (Random.nextDouble() < dodgeChance / 100.0) {
                target.sendMessage(MessageManager.get("combat.dodge"))
                event.isCancelled = true
                return
            }

            val def = target.getDefense()

            val attackerPenetration = if (attacker is Player) {
                attacker.getArmorPenetration()
            } else {
                0.0
            }

            finalDamage = max(0.0, finalDamage - max(0.0, def - attackerPenetration))

            if (RPGCORE.DEBUG_MODE) {
                target.sendMessage("§3[DEBUG] §6[MonsterAttack] §7방어력($def) 및 관통력($attackerPenetration) 적용 후 데미지: $finalDamage")
            }
        }

        if (attacker is Player) {
            val lifesteal = attacker.getLifeStealAmount()
            val currentHealth = attacker.health
            val maxHealth = attacker.maxHealth
            attacker.health = min(currentHealth + lifesteal, maxHealth)
        }

        if (finalDamage <= 0.0) event.isCancelled = true
        else event.damage = finalDamage
    }
    // ---

    private fun calculatePlayerDamage(attacker: Player, target: LivingEntity): Double {
        var damage = attacker.getAttackDamageStat()
        val messages = mutableListOf<String>()

        val isSkillProcessing = attacker.hasMetadata("SKILL_PROCESSED")

        // ⭐️ [로그 수정] 일반 공격일 때만 상세 디버그 출력
        if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7기본 공격력: $damage")
            attacker.sendMessage("§3[DEBUG] §7대상: ${target.name}")
        }

        val atDamage = damage * attacker.getPhyDamageMultiplier()
        damage *= attacker.getPhyDamageMultiplier()

        if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7물리 배율 적용 후: $damage")
        }
        val lowHpBonus = attacker.getLowHpDamage()
        if (attacker.health / attacker.maxHealth <= 0.3 && lowHpBonus > 0.0) {
            val bonus = atDamage * lowHpBonus
            damage += bonus
            messages.add("§4§l[파열의 욕망] §7체력 30% 이하! §6+${bonus.toInt()} 공격력 발동!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §c저체력 보너스 적용: +${bonus.toInt()}")
            }
        }

        val extraChance = attacker.getExtraDamageChance()
        val extraPercent = attacker.getExtraDamagePercent()
        if (Random.nextDouble() < extraChance && extraPercent > 0.0) {
            val extra = atDamage * extraPercent
            damage += extra
            messages.add("§c§l[지옥의 잔불] §7추가 피해 발생! §6+${extra.toInt()} 데미지!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7지옥 잔불 발동: chance=$extraChance percent=$extraPercent")
            }
        }

        val shardChance = attacker.getDarkShardChance()
        val shardPercent = attacker.getDarkShard()
        if (Random.nextDouble() < shardChance && shardPercent > 0.0) {
            val extra = atDamage * shardPercent
            damage += extra
            messages.add("§5§l[심연의 울림] §7암흑 파편 발동! §6+${extra.toInt()} 피해!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7암흑 파편 발동: chance=$shardChance percent=$shardPercent")
            }
        }

        val beforeHoly = damage
        // applyHolyFirstHit 내부에서는 messages 리스트에만 추가합니다.
        damage = applyHolyFirstHit(attacker, damage, messages)
        if (RPGCORE.DEBUG_MODE && beforeHoly != damage && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7광휘의 검 발동: +${damage - beforeHoly}")
        }

        val holyExplosionPercent = attacker.getHolyExplosion()
        val holyExplosionChance = attacker.getHolyExplosionChance()
        if (Random.nextDouble() < holyExplosionChance && holyExplosionPercent > 0.0) {
            val extra = atDamage * holyExplosionPercent
            damage += extra
            messages.add("§b§l[천상 초월] §7빛 폭발! §6+${extra.toInt()} 피해!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §7천상 폭발 발동: +${extra.toInt()}")
            }
        }

        val critRoll = Random.nextDouble()
        if (critRoll < attacker.getCritChance()) {
            val critDamage = damage * (attacker.getCritDamageMultiplier() - 1)
            damage *= attacker.getCritDamageMultiplier()
            messages.add("§e§l[크리티컬] §7공격! §6+${critDamage.toInt()} 데미지!")

            if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
                attacker.sendMessage("§3[DEBUG] §e크리티컬 발생! 배율: ${attacker.getCritDamageMultiplier()}")
            }
        } else if (RPGCORE.DEBUG_MODE && !isSkillProcessing) {
            attacker.sendMessage("§3[DEBUG] §7크리티컬 미발생 (roll=$critRoll)")
        }

        if (RPGCORE.DEBUG_MODE) {
            // 이 로그는 스킬/일반 공격 모두 출력되어 최종 계산된 기본 데미지(700 혹은 770 등)를 확인합니다.
            attacker.sendMessage("§3[DEBUG] §a최종 데미지: $damage")
        }

        // ⭐️ [로그 수정] 일반 공격일 때만 사용자에게 보이는 상세 메시지 출력
        if (!isSkillProcessing) {
            messages.forEach { attacker.sendMessage(it) }
        }

        return max(0.0, damage)
    }

    private fun applyHolyFirstHit(player: Player, damage: Double, messages: MutableList<String>): Double {
        val now = System.currentTimeMillis()
        val last = holyFirstHitCooldowns[player] ?: 0L
        val cooldown = 15_000L

        if (now - last < cooldown) return damage

        val firstHitPercent = player.getHolyFirstHit()
        if (firstHitPercent <= 0.0) return damage

        val extra = damage * firstHitPercent
        holyFirstHitCooldowns[player] = now
        messages.add("§f§l[광휘의 검] §7타격 발동! §6+${extra.toInt()} 빛 피해!")
        return damage + extra
    }
}