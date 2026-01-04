package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.ChatColor
import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.wayggstar.rPGCORE.RPGCORE
import java.util.*

object ItemBuilder {

    private fun cleanKeyForNBT(key: String): String {
        return key.lowercase().replace(Regex("[^a-z0-9_]"), "_")
    }

    private fun serializeStats(stats: Map<String, Double>): String {
        return stats.entries.joinToString(",") { (key, value) ->
            "${key}:${"%.4f".format(value)}"
        }
    }

    private fun serializeEffects(effects: List<ItemEffect>): String {
        return effects.joinToString(";") { effect ->
            val fields = mutableListOf<String>()

            fields.add("type=${effect.type}")

            effect.clickType?.let { fields.add("clickType=$it") }
            effect.action?.let { fields.add("action=$it") }
            effect.stat?.let { fields.add("stat=$it") }
            effect.value?.let { fields.add("value=%.4f".format(it)) }
            effect.effect?.let { fields.add("effect=$it") }
            effect.duration?.let { fields.add("duration=$it") }
            effect.amplifier?.let { fields.add("amplifier=$it") }
            effect.chance?.let { fields.add("chance=%.4f".format(it)) }
            effect.spell?.let { fields.add("spell=$it") }
            effect.skill?.let { fields.add("skill=$it") }

            fields.joinToString(",")
        }
    }

    fun build(itemData: ItemData): ItemStack {
        val item = ItemStack(itemData.material)
        val meta = item.itemMeta ?: return item

        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', itemData.displayName))
        meta.isUnbreakable = true

        val allStats = mutableMapOf<String, Double>()
        allStats.putAll(itemData.stats)

        itemData.requiremnets.forEach { (key, value) ->
            allStats["REQ_$key"] = value
        }

        val replacedLore = itemData.lore.map { line ->
            var replaced = ChatColor.translateAlternateColorCodes('&', line)

            allStats.forEach { (key, value) ->
                val loreKey = key.lowercase().replace('_', '-')

                val finalLoreKey = if (key.startsWith("REQ_")) "${key.removePrefix("REQ_").lowercase().replace('_', '-')}-req" else loreKey

                val formatted = if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(value)
                replaced = replaced.replace("{$key}", formatted)
                replaced = replaced.replace("{$loreKey}", formatted)
                replaced = replaced.replace("{$finalLoreKey}", formatted)
            }
            replaced
        }.toMutableList()

        if (itemData.bind ?: false) {replacedLore.add(ChatColor.YELLOW.toString() + "귀속됨")}
        meta.lore = replacedLore

        itemData.customModelData?.let {
            meta.setCustomModelData(it)
        }


        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "item-id"),
            PersistentDataType.STRING,
            itemData.id
        )

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "rpg-item-type"),
            PersistentDataType.STRING,
            RPGItemType.EQUIPMENT.name
        )

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "enhance-level"),
            PersistentDataType.INTEGER,
            0
        )
        itemData.stats.forEach { (key, value) ->
            val nbtKey = cleanKeyForNBT(key)
            meta.persistentDataContainer.set(
                NamespacedKey(RPGCORE.instance, "stat_$nbtKey"),
                PersistentDataType.DOUBLE,
                value
            )
        }
        itemData.requiremnets.forEach { (key, value) ->
            val nbtKey = cleanKeyForNBT(key)
            meta.persistentDataContainer.set(
                NamespacedKey(RPGCORE.instance, "req_$nbtKey"),
                PersistentDataType.DOUBLE,
                value
            )
        }

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "stats"),
            PersistentDataType.STRING,
            serializeStats(itemData.stats)
        )

        meta.persistentDataContainer.set(
            NamespacedKey(RPGCORE.instance, "item-effects"),
            PersistentDataType.STRING,
            serializeEffects(itemData.effects)
        )


        meta.addItemFlags(
            ItemFlag.HIDE_ATTRIBUTES,
            ItemFlag.HIDE_UNBREAKABLE,
            ItemFlag.HIDE_ENCHANTS,
        )

        val materialName = itemData.material.name
        val slot: EquipmentSlot = when {
            materialName.endsWith("_HELMET") || materialName.endsWith("_SKULL") -> EquipmentSlot.HEAD
            materialName.endsWith("_CHESTPLATE") || materialName.endsWith("_ELYTRA") -> EquipmentSlot.CHEST
            materialName.endsWith("_LEGGINGS") -> EquipmentSlot.LEGS
            materialName.endsWith("_BOOTS") -> EquipmentSlot.FEET
            else -> EquipmentSlot.HAND
        }

        meta.removeAttributeModifier(Attribute.GENERIC_ARMOR)
        meta.addAttributeModifier(
            Attribute.GENERIC_ARMOR,
            AttributeModifier(
                UUID.randomUUID(),
                "rpg_nullify_armor",
                0.0,
                AttributeModifier.Operation.ADD_NUMBER,
                slot
            )
        )

        meta.removeAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE)
        meta.addAttributeModifier(
            Attribute.GENERIC_ATTACK_DAMAGE,
            AttributeModifier(
                UUID.randomUUID(),
                "rpg_nullify_damage",
                0.0,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
            )
        )

        item.itemMeta = meta
        return item
    }
}