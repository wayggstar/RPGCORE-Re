package org.wayggstar.rPGCORE.stat

import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.bukkit.metadata.FixedMetadataValue
import org.wayggstar.rPGCORE.RPGCORE
import org.wayggstar.rPGCORE.mana.ManaManager
import org.wayggstar.rPGCORE.orb.OrbType
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys

object StatResetter {
    fun reset(player: Player) {
        for (key in StatMetaKeys.ADDITIVE_KEYS) {
            player.setMetadata(key, FixedMetadataValue(RPGCORE.instance, 0.0))
        }
        player.setMetadata(OrbType.REGEN.typeKey, FixedMetadataValue(RPGCORE.instance, 0.0))
        val attributes = listOf(
            Attribute.GENERIC_MOVEMENT_SPEED,
            Attribute.GENERIC_ATTACK_SPEED,
            Attribute.GENERIC_MAX_HEALTH
        )

        for (attr in attributes) {
            val inst = player.getAttribute(attr) ?: continue
            inst.modifiers.filter { it.name.startsWith("rpgcore-") }.forEach { inst.removeModifier(it) }
        }
    }
}