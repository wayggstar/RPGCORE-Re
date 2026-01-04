package org.wayggstar.rPGCORE.passive

data class PassiveEffect(
    val stat: String,
    val value: Double
)

data class PassiveNode(
    val id: String,
    val name: String,
    val description: String = "",
    val requiredLevel: Int = 1,
    val cost: Int = 1,
    val slot: Int = -1,
    val effects: List<PassiveEffect> = emptyList()
)