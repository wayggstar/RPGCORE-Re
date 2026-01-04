package org.wayggstar.rPGCORE.stat.effects

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.debug.DebugUtil
import org.wayggstar.rPGCORE.msg.MessageManager
import kotlin.math.max
import kotlin.random.Random

object DamagePipeline {

    fun calculate(attacker: Player, target: LivingEntity): Double {
        var damage = 0.0

        val flatAtk = attacker.getAttackDamageStat()
        damage += flatAtk
        DebugUtil.debug(attacker, "Flat ATK +$flatAtk → $damage")

        val phyMult = attacker.getPhyDamageMultiplier()
        damage *= phyMult
        DebugUtil.debug(attacker, "Physical Multiplier x$phyMult → $damage")

        val critChance = attacker.getCritChance()
        val critMult = attacker.getCritDamageMultiplier()
        val roll = Random.nextDouble()

        if (roll < critChance / 100.0) {
            damage *= critMult
            attacker.sendMessage(MessageManager.get("combat.crit"))
            DebugUtil.debug(attacker, "Critical! roll=$roll < $critChance% → x$critMult → $damage")
        }

        if (target is Player) {
            val dodgeChance = target.getDodgeChance()
            val dodgeRoll = Random.nextDouble()

            if (dodgeRoll < dodgeChance / 100.0) {
                DebugUtil.debug(attacker, "Target ${target.name} dodged! ($dodgeRoll < $dodgeChance%)")
                target.sendMessage(MessageManager.get("combat.dodge"))
                attacker.sendMessage(MessageManager.get("combat.dodge-notify"))
                return -1.0
            }
        }

        if (target is Player) {
            val def = target.getDefense()
            val pen = attacker.getArmorPenetration()
            val eff = max(0.0, def - pen)

            damage -= eff
            DebugUtil.debug(attacker, "Defense=$def AP=$pen Effective=$eff → $damage")
        }

        val lsPercent = attacker.getLifestealPercent()
        val lsFlat = attacker.getLifeStealAmount()

        var heal = 0.0
        if (lsPercent > 0) heal += damage * (lsPercent / 100.0)
        if (lsFlat > 0) heal += lsFlat

        if (heal > 0) {
            attacker.health = (attacker.health + heal).coerceAtMost(attacker.maxHealth)
            DebugUtil.debug(attacker, "Lifesteal total=$heal → HP=${attacker.health}")
        }

        DebugUtil.debug(attacker, "Final Damage → $damage")
        return damage
    }
}