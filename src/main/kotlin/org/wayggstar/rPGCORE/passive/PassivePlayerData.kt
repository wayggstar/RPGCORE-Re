package org.wayggstar.rPGCORE.passive

import java.util.*

data class PassivePlayerData(
    val uuid: UUID,
    var classId: String? = null,
    var passivePoints: Int = 0,
    val learned: MutableSet<String> = mutableSetOf()
)
