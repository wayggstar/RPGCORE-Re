package org.wayggstar.rPGCORE.papi

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.stat.effects.getAttackDamageStat

class RPGPlaceholderExpansion: PlaceholderExpansion() {
    override fun getIdentifier() = "rpgcore"
    override fun getAuthor() = "wayggstar"
    override fun getVersion() = "1.0"

    override fun canRegister(): Boolean {
        return true
    }
    override fun onPlaceholderRequest(player: Player, identifier: String): String? {
        if (identifier.equals("attack-damage", ignoreCase = true)) {

             val damageValue = player.getAttackDamageStat()

             return "%.2f".format(damageValue)
        }
        return null
    }
}