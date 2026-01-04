package org.wayggstar.rPGCORE.passive

import org.bukkit.configuration.file.FileConfiguration
import org.wayggstar.rPGCORE.RPGCORE
import java.io.File

object PassiveTreeManager {
    private val trees = mutableMapOf<String, PassiveTree>()
    private val dataFolder = File(RPGCORE.instance.dataFolder, "passives").apply { if (!exists()) mkdirs() }

    fun loadAll() {
        trees.clear()
        val files = dataFolder.listFiles { f -> f.isFile && f.name.endsWith(".yml") } ?: return
        for (f in files) {
            val cfg = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f)
            val treeId = cfg.getString("tree-id") ?: f.nameWithoutExtension
            val nodes = mutableListOf<PassiveNode>()
            val section = cfg.getConfigurationSection("nodes") ?: continue
            for (key in section.getKeys(false)) {
                val nodeSection = section.getConfigurationSection(key) ?: continue
                val id = key
                val name = nodeSection.getString("name", id) ?: "none"
                val desc = nodeSection.getString("description", "") ?: "none"
                val reqLevel = nodeSection.getInt("required-level", 1)
                val cost = nodeSection.getInt("cost", 1)
                val slot = nodeSection.getInt("slot", -1)
                val effects = mutableListOf<PassiveEffect>()
                val effSection = nodeSection.getConfigurationSection("effects")
                effSection?.getKeys(false)?.forEach { statKey ->
                    val valNum = effSection.getDouble(statKey, 0.0)
                    effects.add(PassiveEffect(statKey, valNum))
                }
                nodes.add(PassiveNode(id, name, desc, reqLevel, cost, slot, effects))
            }
            trees[treeId] = PassiveTree(treeId, nodes)
            RPGCORE.instance.logger.info("[Passive] Loaded tree '$treeId' with ${nodes.size} nodes.")
        }
    }

    fun getTree(id: String): PassiveTree? = trees[id]
    fun getAnyTree(): PassiveTree? = trees.values.firstOrNull()
}