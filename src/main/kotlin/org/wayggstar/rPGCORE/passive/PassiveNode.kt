package org.wayggstar.rPGCORE.passive

import java.util.*

data class PassiveEffect(
    val stat: String,
    val value: Double
)

data class PassiveNode(
    val id: String,
    val name: String,
    val description: List<String>,
    val effects: List<PassiveEffect> = emptyList()
)

data class PassivePlayerData(
    val uuid: UUID,
    val learned: MutableSet<String> = mutableSetOf(),
    val metadata: MutableMap<String, Double> = mutableMapOf()
)