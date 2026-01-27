package org.wayggstar.rPGCORE.stat.effects

import io.lumine.mythic.bukkit.events.MythicDamageEvent
import org.bukkit.Sound
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.EventPriority.HIGHEST
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.scheduler.BukkitRunnable
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.msg.MessageManager
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import studio.magemonkey.fabled.api.event.SkillDamageEvent
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

abstract class StatCombatListener : Listener {
    protected fun calculatePlayerDamage(attacker: Player, target: LivingEntity): Double {
        var damage = attacker.getAttackDamageStat()
        val data = PassivePlayerDataManager.get(attacker)

        damage *= attacker.getPhyDamageMultiplier()

        if (data.learned.contains("강타자")) {
            damage += (attacker.maxHealth / 1000).toInt() * 5.0
        }

        if (data.learned.contains("별의부름") && attacker.hasMetadata("BLESSING_DISCORDANCE")) {
            if (Random.nextDouble() < 0.5) damage *= 1.8
        }

        if (Random.nextDouble() < attacker.getCritChance()) {
            val critMultiplier = attacker.getCritDamageMultiplier()
            damage *= critMultiplier

            playCriticalEffects(attacker, target, damage)
        }

        if (Random.nextDouble() < attacker.getCritChance()) {
            val critMultiplier = attacker.getCritDamageMultiplier()
            damage *= critMultiplier

            playCriticalEffects(attacker, target, damage)
        }

        return max(0.0, damage)
    }

    protected fun playCriticalEffects(attacker: Player, target: LivingEntity, finalDamage: Double) {
        attacker.playSound(attacker.location, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.5f)
        attacker.sendMessage("§c§lCRITICAL! §f적에게 §e${String.format("%.1f", finalDamage)}§f의 치명타 피해를 입혔습니다!")
    }
    protected fun applyFinalDefense(attacker: LivingEntity, target: LivingEntity, damage: Double): Double {
        var finalDmg = damage
        if (target is Player) {
            if (Random.nextDouble() < target.getDodgeChance() / 100.0) return -1.0
            val def = target.getDefense()
            val pen = if (attacker is Player) attacker.getArmorPenetration() else 0.0
            finalDmg = max(0.0, finalDmg - max(0.0, def - pen))
        }
        if (attacker is Player) {
            attacker.health = min(attacker.health + attacker.getLifeStealAmount(), attacker.maxHealth)
        }
        return finalDmg
    }
}

class FabledListener : StatCombatListener() {
    @EventHandler(priority = HIGHEST, ignoreCancelled = true)
    fun onFabledSkill(e: SkillDamageEvent) {
        val attacker = e.damager as? Player ?: return
        var dmg = calculatePlayerDamage(attacker, e.target) * e.damage
        attacker.setMetadata("SKILL_PROCESSED", FixedMetadataValue(RPGCORE.instance, true))
        dmg = applyFinalDefense(attacker, e.target, dmg)
        if (dmg < 0) e.isCancelled = true else e.damage = dmg
    }
}

class MythicMobsListener : StatCombatListener() {
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onMythicSkill(e: MythicDamageEvent) {
        val attacker = e.caster as? Player ?: return
        val target = e.target as? LivingEntity ?: return
        var dmg = calculatePlayerDamage(attacker, target) * e.damage
        attacker.setMetadata("SKILL_PROCESSED", FixedMetadataValue(RPGCORE.instance, true))
        dmg = applyFinalDefense(attacker, target, dmg)
        if (dmg < 0) e.isCancelled = true else e.damage = dmg
    }
}

class VanillaCombatListener : StatCombatListener() {
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onNormalDamage(e: EntityDamageByEntityEvent) {
        val attacker = e.damager as? LivingEntity ?: return
        val target = e.entity as? LivingEntity ?: return

        if (attacker.hasMetadata("SKILL_PROCESSED")) {
            object : BukkitRunnable() {
                override fun run() { attacker.removeMetadata("SKILL_PROCESSED", RPGCORE.instance) }
            }.runTaskLater(RPGCORE.instance, 1L)
            return
        }

        val base = if (attacker is Player) calculatePlayerDamage(attacker, target) else e.damage
        val final = applyFinalDefense(attacker, target, base)

        if (final < 0 || final <= 0.0) e.isCancelled = true else e.damage = final
    }
}