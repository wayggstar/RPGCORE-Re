package org.wayggstar.rPGCORE.rpgItems.skill

object CooldownManager {
    private val cooldowns = mutableMapOf<String, MutableMap<String, Long>>() // playerId -> skillId -> expireTime

    fun isOnCooldown(playerId: String, skillId: String): Boolean {
        val now = System.currentTimeMillis()
        return cooldowns[playerId]?.get(skillId)?.let { it > now } ?: false
    }

    fun getRemainingCooldown(playerId: String, skillId: String): Long {
        val now = System.currentTimeMillis()
        return cooldowns[playerId]?.get(skillId)?.let { it - now }?.coerceAtLeast(0) ?: 0
    }

    fun setCooldown(playerId: String, skillId: String, cooldownMs: Long) {
        val playerCooldowns = cooldowns.getOrPut(playerId) { mutableMapOf() }
        playerCooldowns[skillId] = System.currentTimeMillis() + cooldownMs
    }
    fun clearCooldown(playerId: String, skillId: String) {
        cooldowns[playerId]?.remove(skillId)
    }

    fun clearAllCooldowns(playerId: String) {
        cooldowns[playerId]?.clear()
    }

    fun reduceCooldownPercent(playerId: String, skillId: String, percent: Double): Long {
        val playerMap = cooldowns[playerId] ?: return 0
        val expire = playerMap[skillId] ?: return 0

        val now = System.currentTimeMillis()
        val remaining = (expire - now).coerceAtLeast(0)

        if (remaining <= 0) return 0

        val reduceAmount = (remaining * (percent / 100.0)).toLong()
        val newRemaining = (remaining - reduceAmount).coerceAtLeast(0)

        val newExpire = now + newRemaining
        playerMap[skillId] = newExpire

        return newRemaining
    }
}