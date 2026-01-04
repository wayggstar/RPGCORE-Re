package org.wayggstar.rPGCORE

import org.bukkit.Bukkit
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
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
import org.wayggstar.rPGCORE.passive.PassivePluginHooks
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

        val skillLoader = SkillLoader()
        skillLoader.loadAllSkills()
        SkillDataManager.initialize(skillLoader.getSkills())
        ConfigManager.loadAll(this)
        ItemDataLoader.loadAllItems()
        MythicMobExpListener.register(this)
        EventRegister(this)
        getCommand("rpgcore")?.apply {
            setExecutor(RPGCoreCommand())
            tabCompleter = RPGCoreTabCompleter()
        }
        getCommand("rpgitem")?.setExecutor(RPGItemCommand())
        getCommand("orb")?.apply {
            setExecutor(OrbCommand())
        }
        getCommand("패시브")?.setExecutor(PassiveCommand())
        getCommand("강화")?.setExecutor(RPGItemEnhanceCommand())
        HooksRegister()
        PAPIchecker()
        RegenerationTask.start()
        OrbInventoryManager.initialize()

        PassivePluginHooks.onEnable()
        npcLevelManager = NPCLevelManager()
        npcLevelManager.loadNPCLevels()
        server.pluginManager.registerEvents(npcLevelManager, this)

        logger.info("§aRPGCORE Plugin Enabled")
    }

    private fun PAPIchecker(){
        if (server.pluginManager.isPluginEnabled("PlaceholderAPI")){
            RPGPlaceholderExpansion().register()
        }
    }
    private fun EventRegister(plugin: JavaPlugin){
        server.pluginManager.registerEvents(GuiListener(), plugin)
        server.pluginManager.registerEvents(PlayerDataListener(), plugin)
        server.pluginManager.registerEvents(FabledCombatListener(), plugin)
        server.pluginManager.registerEvents(MythicMobsCombatListener(), plugin)
        server.pluginManager.registerEvents(EquipmentListener(), plugin)
        server.pluginManager.registerEvents(StatUpdateListener(), plugin)
        server.pluginManager.registerEvents(EnhancementListener(), plugin)
        server.pluginManager.registerEvents(PlayerLevelListener(), plugin)
        server.pluginManager.registerEvents(OrbInventoryListener(), plugin)
        server.pluginManager.registerEvents(PassiveGUI(), plugin)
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

        StatEffectHookRegistry.register(ExtraDamagePercentHook)
        StatEffectHookRegistry.register(ExtraDamageChanceHook)
        StatEffectHookRegistry.register(LowHpDamageHook)
        StatEffectHookRegistry.register(DarkShardHook)
        StatEffectHookRegistry.register(DarkShardChanceHook)

        StatEffectHookRegistry.register(HolyFirstHitHook)
        StatEffectHookRegistry.register(HolyExplosionHook)
        StatEffectHookRegistry.register(HolyExplosionChanceHook)
    }

    override fun onDisable() {
        logger.info("§cRPGCORE Plugin Disabled")

        for (player in Bukkit.getOnlinePlayers()){
            StatDataManager.save(player)
        }
        PassivePluginHooks.onDisable()

    }
}
