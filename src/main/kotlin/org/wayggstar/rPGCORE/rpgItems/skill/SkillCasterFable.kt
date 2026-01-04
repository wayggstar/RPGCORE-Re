package org.wayggstar.rPGCORE.rpgItems.skill

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import studio.magemonkey.fabled.api.player.PlayerData
import studio.magemonkey.fabled.api.skills.Skill as FabledSkill
import org.wayggstar.rPGCORE.RPGCORE
import studio.magemonkey.fabled.Fabled

class FabledSkillExecutor(private val fabledSkillName: String) : SkillExecutor {

    override fun execute(player: Player, target:LivingEntity, skill: Skill) {

        val fabledSkill: FabledSkill = Fabled.getSkill(fabledSkillName) ?: run {
            RPGCORE.instance.logger.warning("Fabled 스킬 '$fabledSkillName'을(를) 찾을 수 없습니다. (RPGCORE ID: ${skill.id})")
            player.sendMessage("§c스킬 발동 오류: Fabled 스킬 '$fabledSkillName'을 찾을 수 없습니다.")
            return
        }

        val playerAccounts = Fabled.getPlayerAccounts(player)
        val playerData: PlayerData = playerAccounts?.activeData ?: run {
            player.sendMessage("§c스킬 발동 오류: Fabled 플레이어 데이터가 활성화되지 않았습니다. 클래스를 선택해주세요.")
            return
        }


        try {
            playerData.cast(fabledSkillName)

        } catch (e: Exception) {
            RPGCORE.instance.logger.severe("Fabled 스킬 시전 중 오류 발생 (스킬: $fabledSkillName): ${e.message}")
            e.printStackTrace()
            player.sendMessage("§c스킬 시전 중 오류가 발생했습니다. (클래스/스킬 습득 여부 확인 필요)")
        }
    }
}