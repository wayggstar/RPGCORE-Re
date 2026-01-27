package org.wayggstar.rPGCORE.passive

import org.bukkit.configuration.file.YamlConfiguration
import org.wayggstar.rPGCORE.RPGCORE
import java.io.File

object PassiveRegistry {
    private val passives = mutableMapOf<String, PassiveNode>()
    private val folder = File(RPGCORE.instance.dataFolder, "passives").apply { if (!exists()) mkdirs() }

    fun loadAll() {
        passives.clear()
        val files = folder.listFiles { f -> f.extension == "yml" } ?: return
        for (f in files) {
            val cfg = YamlConfiguration.loadConfiguration(f)
            val id = f.nameWithoutExtension
            val name = cfg.getString("name", id) ?: id
            val desc = cfg.getStringList("description")

            val effects = mutableListOf<PassiveEffect>()
            cfg.getConfigurationSection("effects")?.let { section ->
                for (key in section.getKeys(false)) {
                    effects.add(PassiveEffect(key, section.getDouble(key)))
                }
            }
            passives[id] = PassiveNode(id, name, desc, effects)
        }
    }

    fun getPassive(id: String): PassiveNode? = passives[id]
    fun getAll(): Collection<PassiveNode> = passives.values
}