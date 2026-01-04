package org.wayggstar.rPGCORE.rpgItems.skill

import org.wayggstar.rPGCORE.RPGCORE

object SkillDataManager {
    private var skills: Map<String, Skill> = emptyMap()
        private set

    fun initialize(loadedSkills: Map<String, Skill>){
        if (this.skills.isNotEmpty()){
            RPGCORE.instance.logger.warning("SkillDataManager가 이미 초기화되었습니다. 데이터를 덮어씁니다.")
        }
        this.skills = loadedSkills
        RPGCORE.instance.logger.info("${this.skills.size}개의 스킬 데이터가 SkillDataManager에 로드되었습니다.")
    }

    fun getSkillById(id: String): Skill?{
        return skills[id]
    }

    fun getAllSkills(): Map<String, Skill> = skills
}