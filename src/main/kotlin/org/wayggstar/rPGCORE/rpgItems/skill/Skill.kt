package org.wayggstar.rPGCORE.rpgItems.skill

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player

enum class SkillType {
    FABLED,
    MAGICSPELL,
    MYSTICMOB
}
data class Skill(
    val id: String,
    val name: String,
    val type: SkillType,
    val cooldown: Long,
    val executor: SkillExecutor
)

interface SkillExecutor {
    fun execute(player: Player, target: LivingEntity, skill: Skill)}