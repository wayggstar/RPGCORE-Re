package org.wayggstar.rPGCORE.rpgItems

import org.bukkit.Material
import org.bukkit.configuration.file.YamlConfiguration
import org.wayggstar.rPGCORE.RPGCORE
import java.io.File

object ItemDataLoader {
    val items = mutableMapOf<String, ItemData>()
    val scrolls = mutableMapOf<String, EnhancementScrollData>()

    fun loadAllItems(){
        items.clear()
        scrolls.clear()

        val baseItemFolder = File(RPGCORE.instance.dataFolder, "items")
        if (!baseItemFolder.exists()){baseItemFolder.mkdirs()}

        val equipmentFolder = File(baseItemFolder, "equipment")
        if (!equipmentFolder.exists()){equipmentFolder.mkdirs()}

        equipmentFolder.walkTopDown().filter { it.extension == "yml" }.forEach { file ->
            val config = YamlConfiguration.loadConfiguration(file)
            val item = parseItemData(config)
            items[item.id] = item
            RPGCORE.instance.logger.info("§a[Loader] Equipment ItemData 로드: ${item.id}")
        }

        val scrollFolder = File(baseItemFolder, "scrolls")
        if (!scrollFolder.exists()){scrollFolder.mkdirs()}

        scrollFolder.walkTopDown().filter { it.extension == "yml" }.forEach { file ->
            val config = YamlConfiguration.loadConfiguration(file)
            val scroll = parseScrollData(config)
            scrolls[scroll.id] = scroll
            RPGCORE.instance.logger.info("§a[Loader] Enhancement ScrollData 로드: ${scroll.id}")
        }
    }

    fun getItemById(id: String): ItemData? = items[id]
    fun getScrollData(id: String): EnhancementScrollData? = scrolls[id]

    private fun parseItemData(config: YamlConfiguration): ItemData {
        return ItemData(
            id = config.getString("id") ?: "unknown",
            material = Material.valueOf(config.getString("material") ?: "STONE"),
            displayName = config.getString("display-name") ?: "&fUnknown Item",
            lore = config.getStringList("lore"),
            customModelData = config.getInt("custom-model-data").takeIf { it > 0 },

            requiremnets = config.getConfigurationSection("requirements")?.getValues(false)
                ?.mapValues { it.value.toString().toDouble() }
                ?.mapKeys { it.key.uppercase() }
                ?: emptyMap(),

            stats = config.getConfigurationSection("stats")?.getValues(false)
                ?.mapValues { it.value.toString().toDouble() }
                ?.mapKeys { it.key.uppercase() }
                ?: emptyMap(),

            effects = parseEffects(config.getConfigurationSection("effects")),
            bind = config.getBoolean("bind") ?: false
        )
    }

    private fun parseScrollData(config: YamlConfiguration): EnhancementScrollData {
        return EnhancementScrollData(
            id = config.getString("id") ?: "unknown_scroll",
            material = Material.valueOf(config.getString("material") ?: "PAPER"),
            displayName = config.getString("display-name") ?: "&fUnknown Scroll",
            lore = config.getStringList("lore"),
            customModelData = config.getInt("custom-model-data").takeIf { it > 0 },

            successRate = config.getDouble("successRate", 0.0),

            stats = config.getConfigurationSection("stats")?.getValues(false)
                ?.mapValues { it.value.toString().toDouble() }
                ?.mapKeys { it.key.uppercase() }
                ?: emptyMap(),

            requiremnets = config.getConfigurationSection("requirements")?.getValues(false)
                ?.mapValues { it.value.toString().toDouble() }
                ?.mapKeys { it.key.uppercase() }
                ?: emptyMap(),
            bind = config.getBoolean("bind", false)
        )
    }

    private fun parseEffects(section: org.bukkit.configuration.ConfigurationSection?): List<ItemEffect> {
        if (section == null) return emptyList()
        return section.getKeys(false).mapNotNull { key ->
            val s = section.getConfigurationSection(key) ?: return@mapNotNull null
            ItemEffect(
                type = EffectType.valueOf(s.getString("type") ?: "PASSIVE"),
                stat = s.getString("stat"),
                value = s.getDouble("value"),
                action = s.getString("action"),
                effect = s.getString("effect"),
                duration = s.getInt("duration"),
                amplifier = s.getInt("amplifier"),
                chance = s.getDouble("chance"),
                clickType = s.getString("click-type"),
                skill = s.getString("skill")
            )
        }
    }
}