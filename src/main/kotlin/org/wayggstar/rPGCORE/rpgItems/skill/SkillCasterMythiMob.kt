package org.wayggstar.rPGCORE.rpgItems.skill

import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.entity.Player
import org.wayggstar.rPGCORE.RPGCORE
import org.bukkit.Location
import org.bukkit.entity.LivingEntity

class MysticMobSkillExecutor(private val mythicMobSkillId: String) : SkillExecutor {

    override fun execute(player: Player, target: LivingEntity, skill: Skill) {
        if (skill.type != SkillType.MYSTICMOB) {
            RPGCORE.instance.logger.warning("잘못된 SkillExecutor 사용: ${skill.id}는 MYSTICMOB 타입이 아닙니다.")
            return
        }

        val origin = player.location


        try {
            val success = MythicBukkit.inst().apiHelper.castSkill(
                player,
                mythicMobSkillId,
                target,
                target.location,
                listOf(target),
                listOf(origin),
                1.0F
            )

            if (!success) {
                player.sendMessage("§c스킬 발동 실패: MythicMobs 스킬 '$mythicMobSkillId' 발동 조건 불충족.")
            }

        } catch (e: Exception) {
            RPGCORE.instance.logger.severe("MythicMobs 스킬 시전 중 오류 발생 (스킬: $mythicMobSkillId): ${e.message}")
            e.printStackTrace()
            player.sendMessage("§c스킬 시전 중 오류가 발생했습니다. (API 확인 필요)")
        }
    }
}