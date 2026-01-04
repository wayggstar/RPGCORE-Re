package org.wayggstar.rPGCORE.stat.effects

import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.Player
import org.bukkit.metadata.FixedMetadataValue
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.mana.ManaManager
import org.wayggstar.rPGCORE.orb.OrbType
import java.util.*

object StatMetaKeys {
    const val DEFENSE = "defense"
    const val DODGE_CHANCE = "dodge-chance"
    const val CRIT_CHANCE = "crit-chance"
    const val CRIT_DAMAGE = "crit-damage"
    const val LIFE_STEAL = "life-steal"
    const val ARMOR_PENETRATION = "armor-penetration"
    const val LIFESTEAL_PERCENT = "lifesteal-percent"
    const val MAGIC_DAMAGE = "magic-damage"
    const val ATTACK_DAMAGE = "attack-damage"
    const val PHY_DMG_MULT = "phy-dmg-mult"
    const val SKILL_CDR_PERCENT = "skill-cdr-percent"
    const val HP_REGEN_PER_5S = "hp-regen-per-5s"

    const val EXTRA_DAMAGE_PERCENT = "extra-damage-percent"
    const val EXTRA_DAMAGE_CHANCE = "extra-damage-chance"
    const val LOW_HP_DAMAGE = "low-hp-damage"
    const val DARK_SHARD = "dark-shard"
    const val DARK_SHARD_CHANCE = "dark-shard-chance"

    const val HOLY_FIRST_HIT = "holy-first-hit"
    const val HOLY_EXPLOSION = "holy-explosion"
    const val HOLY_EXPLOSION_CHANCE = "holy-explosion-chance"

    val ADDITIVE_KEYS = setOf(
        DEFENSE, DODGE_CHANCE, CRIT_CHANCE, CRIT_DAMAGE,
        LIFE_STEAL, ARMOR_PENETRATION, LIFESTEAL_PERCENT,
        MAGIC_DAMAGE, ATTACK_DAMAGE, PHY_DMG_MULT,
        SKILL_CDR_PERCENT, HP_REGEN_PER_5S,
        EXTRA_DAMAGE_PERCENT, EXTRA_DAMAGE_CHANCE,
        LOW_HP_DAMAGE, DARK_SHARD, DARK_SHARD_CHANCE,
        HOLY_FIRST_HIT, HOLY_EXPLOSION, HOLY_EXPLOSION_CHANCE
    )
}

/** ==================== Player Extensions ==================== */
fun Player.getStatMetaDouble(key: String, default: Double = 0.0): Double {
    val meta = this.getMetadata(key)
    if (meta.isEmpty()) return default
    return meta.firstOrNull()?.asDouble() ?: default
}

fun Player.getDefense(): Double = getStatMetaDouble(StatMetaKeys.DEFENSE)
fun Player.getDodgeChance(): Double = getStatMetaDouble(StatMetaKeys.DODGE_CHANCE)
fun Player.getCritChance(): Double = getStatMetaDouble(StatMetaKeys.CRIT_CHANCE) / 100.0
fun Player.getPhyDamageMultiplier(): Double = 1.0 + getStatMetaDouble(StatMetaKeys.PHY_DMG_MULT) / 100.0
fun Player.getCritDamageMultiplier(): Double = 2.0 + getStatMetaDouble(StatMetaKeys.CRIT_DAMAGE) / 100.0
fun Player.getLifeStealAmount(): Double = getStatMetaDouble(StatMetaKeys.LIFE_STEAL)
fun Player.getArmorPenetration(): Double = getStatMetaDouble(StatMetaKeys.ARMOR_PENETRATION)
fun Player.getLifestealPercent(): Double = getStatMetaDouble(StatMetaKeys.LIFESTEAL_PERCENT)
fun Player.getMagicDamageMultiplier(): Double = getStatMetaDouble(StatMetaKeys.MAGIC_DAMAGE, 1.0)
fun Player.getMaxHealthStat(): Double = this.getAttribute(Attribute.GENERIC_MAX_HEALTH)?.baseValue ?: 20.0
fun Player.getAttackDamageStat(): Double = getStatMetaDouble(StatMetaKeys.ATTACK_DAMAGE)
fun Player.getAttackSpeedStat(): Double = this.getAttribute(Attribute.GENERIC_ATTACK_SPEED)?.baseValue ?: 4.0

fun Player.getExtraDamagePercent(): Double = getStatMetaDouble(StatMetaKeys.EXTRA_DAMAGE_PERCENT)/ 100.0
fun Player.getExtraDamageChance(): Double = getStatMetaDouble(StatMetaKeys.EXTRA_DAMAGE_CHANCE)/ 100.0
fun Player.getLowHpDamage(): Double = getStatMetaDouble(StatMetaKeys.LOW_HP_DAMAGE)/ 100.0
fun Player.getDarkShard(): Double = getStatMetaDouble(StatMetaKeys.DARK_SHARD)/ 100.0
fun Player.getDarkShardChance(): Double = getStatMetaDouble(StatMetaKeys.DARK_SHARD_CHANCE)/ 100.0

fun Player.getHolyFirstHit(): Double = getStatMetaDouble(StatMetaKeys.HOLY_FIRST_HIT)/ 100.0
fun Player.getHolyExplosion(): Double = getStatMetaDouble(StatMetaKeys.HOLY_EXPLOSION)/ 100.0
fun Player.getHolyExplosionChance(): Double = getStatMetaDouble(StatMetaKeys.HOLY_EXPLOSION_CHANCE)/ 100.0


private fun getHookUUID(key: String): UUID = UUID.nameUUIDFromBytes(key.toByteArray())

fun applyAdditiveMetadata(player: Player, key: String, value: Double) {
    val current = player.getMetadata(key).firstOrNull()?.asDouble() ?: 0.0
    player.setMetadata(key, FixedMetadataValue(RPGCORE.instance, current + value))
}

fun applyConditionalAttribute(
    player: Player,
    attr: Attribute,
    key: String,
    value: Double,
    operation: AttributeModifier.Operation,
    scale: Double = 1.0
) {
    val instance = player.getAttribute(attr) ?: return
    val uuid = getHookUUID(key)
    instance.modifiers.filter { it.uniqueId == uuid }.forEach { instance.removeModifier(it) }

    if (value != 0.0) {
        val modifier = AttributeModifier(uuid, "rpgcore_$key", value * scale, operation)
        instance.addModifier(modifier)
    }
}


abstract class AttributeHook(
    private val attribute: Attribute,
    override val key: String,
    private val operation: AttributeModifier.Operation,
    private val scale: Double = 1.0
) : StatEffectHook {
    private val uuid: UUID = getHookUUID(key)

    override fun apply(player: Player, value: Double) {
        val instance = player.getAttribute(attribute) ?: return
        instance.modifiers.filter { it.uniqueId == uuid }.forEach { instance.removeModifier(it) }
        if (value != 0.0) {
            instance.addModifier(AttributeModifier(uuid, "rpgcore-$key", value * scale, operation))
        }
    }
}

abstract class MetadataHook(override val key: String) : StatEffectHook {
    override fun apply(player: Player, value: Double) {
        player.setMetadata(key, FixedMetadataValue(RPGCORE.instance, value))
    }
}


object MoveSpeedPercentHook : AttributeHook(
    Attribute.GENERIC_MOVEMENT_SPEED,
    "move-speed-percent",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1,
    0.01
)

object MoveSpeedAmountHook : AttributeHook(
    Attribute.GENERIC_MOVEMENT_SPEED,
    "move-speed-amount",
    AttributeModifier.Operation.ADD_NUMBER
)

object AttackSpeedHook : AttributeHook(
    Attribute.GENERIC_ATTACK_SPEED,
    "attack-speed",
    AttributeModifier.Operation.ADD_NUMBER
)

object MaxHealthHook : StatEffectHook {
    override val key = "max-health"

    override fun apply(player: Player, value: Double) {
        val attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH) ?: return
        val currentHealth = player.health

        attr.setBaseValue(20.0)
        attr.modifiers.filter { it.uniqueId == getHookUUID(key) }.forEach { attr.removeModifier(it) }

        if (value != 0.0) {
            attr.addModifier(AttributeModifier(getHookUUID(key), "rpgcore-$key", value, AttributeModifier.Operation.ADD_NUMBER))
        }

        player.health = currentHealth.coerceAtMost(attr.value.coerceAtLeast(1.0))
    }
}

object AttackDamageHook : MetadataHook(StatMetaKeys.ATTACK_DAMAGE)
object PhyDmgMultHook : MetadataHook(StatMetaKeys.PHY_DMG_MULT)
object DefenseHook : MetadataHook(StatMetaKeys.DEFENSE)
object DodgeChanceHook : MetadataHook(StatMetaKeys.DODGE_CHANCE)
object CritChanceHook : MetadataHook(StatMetaKeys.CRIT_CHANCE)
object CritDamageHook : MetadataHook(StatMetaKeys.CRIT_DAMAGE)
object ArmorPenetrationHook : MetadataHook(StatMetaKeys.ARMOR_PENETRATION)
object LifeStealHook : MetadataHook(StatMetaKeys.LIFE_STEAL)
object MagicDamageHook : MetadataHook(StatMetaKeys.MAGIC_DAMAGE)
object SkillCDRHook : MetadataHook(StatMetaKeys.SKILL_CDR_PERCENT)
object HPRegenPer5sHook : MetadataHook(StatMetaKeys.HP_REGEN_PER_5S)

object ExtraDamagePercentHook : MetadataHook(StatMetaKeys.EXTRA_DAMAGE_PERCENT)
object ExtraDamageChanceHook : MetadataHook(StatMetaKeys.EXTRA_DAMAGE_CHANCE)
object LowHpDamageHook : MetadataHook(StatMetaKeys.LOW_HP_DAMAGE)
object DarkShardHook : MetadataHook(StatMetaKeys.DARK_SHARD)
object DarkShardChanceHook : MetadataHook(StatMetaKeys.DARK_SHARD_CHANCE)

object HolyFirstHitHook : MetadataHook(StatMetaKeys.HOLY_FIRST_HIT)
object HolyExplosionHook : MetadataHook(StatMetaKeys.HOLY_EXPLOSION)
object HolyExplosionChanceHook : MetadataHook(StatMetaKeys.HOLY_EXPLOSION_CHANCE)

object MaxManaHook : StatEffectHook {
    override val key = "max-mana"

    override fun apply(player: Player, value: Double) {
        val data = ManaManager.get(player)
        data.maxMana += value
        data.currentMana = data.currentMana.coerceAtMost(data.maxMana)
    }
}

object ManaRegenHook : StatEffectHook {
    override val key = "mana-regen"

    override fun apply(player: Player, value: Double) {
        ManaManager.get(player).regenRate += value
    }
}