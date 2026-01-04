package org.wayggstar.rPGCORE.orb

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.wayggstar.rPGCORE.debug.DebugUtil
import org.wayggstar.rPGCORE.stat.*
import org.wayggstar.rPGCORE.stat.effects.StatMetaKeys

object OrbEffectApplier {

    private const val ORB_SOURCE = "ORB_SYSTEM"

    fun apply(player: Player, contents: Array<ItemStack?>) {
        val data = StatDataManager.get(player)
        data.removeModifiersBySource(ORB_SOURCE)

        val sum = mutableMapOf<String, Double>()
        val usedMaster = mutableSetOf<OrbType>()

        DebugUtil.debug(player, "----[OrbEffectApplier.apply() 시작]----")

        contents.forEach { item ->
            if (item == null || !OrbUtils.isOrb(item)) return@forEach

            val type = OrbUtils.getOrbType(item)
            val lvl = OrbUtils.getOrbLevel(item)

            if (type == null || lvl == null) {
                DebugUtil.debug(player, "오브 타입/레벨 읽기 실패: $item")
                return@forEach
            }

            val stats = OrbType.getStats(type, lvl)
            if (stats == null) {
                DebugUtil.debug(player, "$type 레벨 $lvl 에 대한 스텟 없음")
                return@forEach
            }

            val (a, b) = stats

            if (OrbUtils.isMasterOrb(item) && !usedMaster.add(type)) {
                DebugUtil.debug(player, "마스터 오브 중복 적용 무시: $type")
                return@forEach
            }

            DebugUtil.debug(player, "오브 적용: 타입=$type, 레벨=$lvl, a=$a, b=$b")

            when (type) {
                OrbType.TIME -> add(sum, StatMetaKeys.SKILL_CDR_PERCENT, a)
                OrbType.REGEN -> add(sum, StatMetaKeys.HP_REGEN_PER_5S, a)
                OrbType.DESTRUCTION -> add(sum, StatMetaKeys.PHY_DMG_MULT, a - 100)
                OrbType.SPEED -> {
                    add(sum, "MOVE_SPEED_PERCENT", a)
                    add(sum, StatMetaKeys.DODGE_CHANCE, b)
                }
                OrbType.CRITICAL -> {
                    add(sum, StatMetaKeys.CRIT_CHANCE, a)
                    add(sum, StatMetaKeys.CRIT_DAMAGE, b)
                }
            }
        }

        sum.forEach { (k, v) ->
            data.addModifier(StatModifier(ORB_SOURCE, k, v))
            DebugUtil.debug(player, "합산 스텟 적용: $k += $v")
        }

        DebugUtil.debug(player, "----[OrbEffectApplier.apply() 종료]----")
    }

    private fun add(map: MutableMap<String, Double>, key: String, value: Double) {
        map[key] = (map[key] ?: 0.0) + value
    }
}