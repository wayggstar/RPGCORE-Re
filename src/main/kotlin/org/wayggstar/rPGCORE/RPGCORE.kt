package org.wayggstar.rPGCORE

import org.bukkit.Bukkit
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import org.wayggstar.rPGCORE.commands.EventCommand
import org.wayggstar.rPGCORE.commands.RPGCoreCommand
import org.wayggstar.rPGCORE.commands.RPGCoreTabCompleter
import org.wayggstar.rPGCORE.configs.ConfigManager
import org.wayggstar.rPGCORE.gui.GuiListener
import org.wayggstar.rPGCORE.level.LevelManager
import org.wayggstar.rPGCORE.level.NPCLevelManager
import org.wayggstar.rPGCORE.listeners.PlayerLevelListener
import org.wayggstar.rPGCORE.mana.ManaManager
import org.wayggstar.rPGCORE.mm.MythicMobExpListener
import org.wayggstar.rPGCORE.msg.MessageManager
import org.wayggstar.rPGCORE.orb.OrbCommand
import org.wayggstar.rPGCORE.orb.OrbInventoryListener
import org.wayggstar.rPGCORE.orb.OrbInventoryManager
import org.wayggstar.rPGCORE.papi.RPGPlaceholderExpansion
import org.wayggstar.rPGCORE.passive.PassiveCommand
import org.wayggstar.rPGCORE.passive.PassiveGUI
import org.wayggstar.rPGCORE.passive.PassiveItemManager
import org.wayggstar.rPGCORE.passive.PassivePlayerDataManager
import org.wayggstar.rPGCORE.passive.PassiveRegistry
import org.wayggstar.rPGCORE.passive.passives.PassiveSlayerListener
import org.wayggstar.rPGCORE.passive.passives.PassiveSpecialLogic
import org.wayggstar.rPGCORE.rpgItems.EnhancementManager
import org.wayggstar.rPGCORE.rpgItems.EquipmentListener
import org.wayggstar.rPGCORE.rpgItems.ItemDataLoader
import org.wayggstar.rPGCORE.rpgItems.RPGItemCommand
import org.wayggstar.rPGCORE.rpgItems.enhancement.EnhancementListener
import org.wayggstar.rPGCORE.rpgItems.enhancement.RPGItemEnhanceCommand
import org.wayggstar.rPGCORE.rpgItems.skill.SkillDataManager
import org.wayggstar.rPGCORE.rpgItems.skill.SkillLoader
import org.wayggstar.rPGCORE.stat.PlayerDataListener
import org.wayggstar.rPGCORE.stat.StatDataManager
import org.wayggstar.rPGCORE.stat.StatRegistry
import org.wayggstar.rPGCORE.stat.StatUpdateListener
import org.wayggstar.rPGCORE.stat.effects.*
import org.wayggstar.rPGCORE.tasks.RegenerationTask
import java.io.File
import kotlin.coroutines.Continuation
import kotlin.properties.Delegates

class RPGCORE : JavaPlugin() {

    companion object{
        lateinit var instance: RPGCORE
        var DEBUG_MODE by Delegates.notNull<Boolean>()

    }

    lateinit var npcLevelManager: NPCLevelManager


    override fun onEnable() {
        instance = this
        DEBUG_MODE = false

        commandRegister()

        val skillLoader = SkillLoader()
        skillLoader.loadAllSkills()
        SkillDataManager.initialize(skillLoader.getSkills())
        ConfigManager.loadAll(this)
        ItemDataLoader.loadAllItems()
        PassiveRegistry.loadAll()
        OrbInventoryManager.initialize()

        EventRegister(this)
        HooksRegister()
        PAPIchecker()
        RegenerationTask.start()

        npcLevelManager = NPCLevelManager()
        npcLevelManager.loadNPCLevels()
        server.pluginManager.registerEvents(npcLevelManager, this)

        for (player in Bukkit.getOfflinePlayers()) {
            StatDataManager.load(player.player ?: return)
        }

        logger.info("§aRPGCORE Plugin Enabled")
    }

    private fun commandRegister() {
        getCommand("rpgcore")?.apply {
            setExecutor(RPGCoreCommand())
            tabCompleter = RPGCoreTabCompleter()
        }

        getCommand("rpgitem")?.apply {
            setExecutor(RPGItemCommand())
            tabCompleter = RPGItemCommand()
        }
        getCommand("orb")?.setExecutor(OrbCommand())

        getCommand("강화")?.setExecutor(RPGItemEnhanceCommand())

        getCommand("패시브")?.apply {
            setExecutor(PassiveCommand())
            tabCompleter = PassiveCommand()
        }

        getCommand("event")?.apply {
            setExecutor(EventCommand())
            tabCompleter = EventCommand()
        }
    }

    private fun EventRegister(plugin: JavaPlugin) {
        val pm = server.pluginManager

        pm.registerEvents(GuiListener(), plugin)
        pm.registerEvents(PlayerDataListener(), plugin)
        pm.registerEvents(StatUpdateListener(), plugin)
        pm.registerEvents(EnhancementListener(), plugin)
        pm.registerEvents(PlayerLevelListener(), plugin)
        pm.registerEvents(OrbInventoryListener(), plugin)

        pm.registerEvents(PassiveGUI(), plugin)
        pm.registerEvents(PassiveItemManager(), plugin)

        pm.registerEvents(VanillaCombatListener(), plugin)
        if (pm.isPluginEnabled("Fabled")) {
            pm.registerEvents(FabledListener(), plugin)
        }
        if (pm.isPluginEnabled("MythicMobs")) {
            pm.registerEvents(MythicMobsListener(), plugin)
        }

        pm.registerEvents(PassiveSpecialLogic(), plugin)
        pm.registerEvents(PassiveSlayerListener(), plugin)

        pm.registerEvents(EquipmentListener(), plugin)

    }
    private fun PAPIchecker(){
        if (server.pluginManager.isPluginEnabled("PlaceholderAPI")){
            RPGPlaceholderExpansion().register()
        }
    }

    private fun HooksRegister(){
        StatEffectHookRegistry.register(MoveSpeedAmountHook)
        StatEffectHookRegistry.register(MoveSpeedPercentHook)
        StatEffectHookRegistry.register(MaxHealthHook)
        StatEffectHookRegistry.register(AttackDamageHook)
        StatEffectHookRegistry.register(DefenseHook)
        StatEffectHookRegistry.register(DodgeChanceHook)
        StatEffectHookRegistry.register(CritChanceHook)
        StatEffectHookRegistry.register(CritDamageHook)
        StatEffectHookRegistry.register(MagicDamageHook)
        StatEffectHookRegistry.register(MaxManaHook)
        StatEffectHookRegistry.register(ManaRegenHook)
        StatEffectHookRegistry.register(LifeStealHook)
        StatEffectHookRegistry.register(ArmorPenetrationHook)
        StatEffectHookRegistry.register(SkillCDRHook)
        StatEffectHookRegistry.register(HPRegenPer5sHook)
        StatEffectHookRegistry.register(PhyDmgMultHook)
        StatEffectHookRegistry.register(MoveSpeedAmountHook)
        StatEffectHookRegistry.register(MoveSpeedPercentHook)
    }

    override fun onDisable() {
        logger.info("§cRPGCORE Plugin Disabled")

        for (player in Bukkit.getOnlinePlayers()){
            StatDataManager.save(player)
        }
    }
}
