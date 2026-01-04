package org.wayggstar.rPGCORE.rpgItems.skill

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.wayggstar.rPGCORE.RPGCORE
import java.io.File
import java.util.logging.Level

class SkillLoader {

    private val loadedSkill = mutableMapOf<String, Skill>()

    fun getSkills(): Map<String, Skill> = loadedSkill

    fun loadAllSkills(folderName: String = "Skills") {
        loadedSkill.clear()

        val skillsFolder = File(RPGCORE.instance.dataFolder, folderName)
        if (!skillsFolder.exists()) {
            skillsFolder.mkdirs()
            RPGCORE.instance.logger.info("'$folderName' 폴더를 생성했습니다. 여기에 스킬 설정 파일을 넣어주세요.")
            return
        }

        val skillFiles = skillsFolder.listFiles { file ->
            file.isFile && (file.extension.equals("yml", true) || file.extension.equals("yaml", true))
        }

        if (skillFiles == null || skillFiles.isEmpty()) {
            RPGCORE.instance.logger.warning("'$folderName' 폴더에서 로드할 스킬 파일을 찾을 수 없습니다.")
            return
        }

        for (skillFile in skillFiles) {
            val fileName = skillFile.name

            val config = try {
                YamlConfiguration.loadConfiguration(skillFile)
            } catch (e: Exception) {
                RPGCORE.instance.logger.log(Level.SEVERE, "파일 '$fileName' YAML 파싱 실패: ${e.message}", e)
                continue
            }

            try {
                val id = config.getString("id")
                    ?: throw IllegalArgumentException("'id'가 누락되었습니다.")

                val name = config.getString("name")
                    ?: throw IllegalArgumentException("'name'이 누락되었습니다.")

                val typeString = config.getString("type")
                    ?: throw IllegalArgumentException("'type'이 누락되었습니다.")

                val type = try {
                    SkillType.valueOf(typeString.uppercase())
                } catch (e: Exception) {
                    throw IllegalArgumentException("알 수 없는 스킬 타입 '$typeString'")
                }

                val cooldownMs = (config.getDouble("cooldown_sec", 0.0) * 1000).toLong()

                val params = config.getConfigurationSection("executor_params")
                    ?: throw IllegalArgumentException("executor_params 섹션이 누락되었습니다.")

                val executor = createExecutor(type, params)

                if (loadedSkill.containsKey(id)) {
                    throw IllegalStateException("스킬 ID '$id'는 이미 다른 파일에서 로드되었습니다.")
                }

                loadedSkill[id] = Skill(
                    id = id,
                    name = name,
                    type = type,
                    cooldown = cooldownMs,
                    executor = executor
                )

            } catch (e: Exception) {
                RPGCORE.instance.logger.log(Level.SEVERE, "파일 '$fileName' 로드 실패: ${e.message}", e)
                continue
            }
        }

        RPGCORE.instance.logger.info("${loadedSkill.size}개의 스킬을 성공적으로 로드했습니다.")
    }

    private fun createExecutor(type: SkillType, params: ConfigurationSection): SkillExecutor {
        return when (type) {
            SkillType.FABLED -> {
                val fabledName = params.getString("fabled_name")
                    ?: throw IllegalArgumentException("FABLED 타입 스킬에 fabled_name이 누락되었습니다.")
                FabledSkillExecutor(fabledName)
            }
            SkillType.MYSTICMOB -> {
                val mysticMobSkillId = params.getString("mythicmob_id")
                    ?: throw IllegalArgumentException("MYSTICMOB 타입 스킬에 'mythicmob_id'가 누락되었습니다.")
                MysticMobSkillExecutor(mysticMobSkillId)
            }
            else -> throw IllegalStateException("존재하지 않는 스킬타입: $type")
        }
    }
}