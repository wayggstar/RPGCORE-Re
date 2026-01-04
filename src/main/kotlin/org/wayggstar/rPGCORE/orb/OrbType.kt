package org.wayggstar.rPGCORE.orb

enum class OrbType(val typeKey: String) {
    TIME("CDR"),
    REGEN("HP_REGEN"),
    DESTRUCTION("PHY_DMG_MULT"),
    SPEED("SPEED_DODGE"),
    CRITICAL("CRIT_CHANCE_DMG");

    companion object {
        private val TIER_STATS = mapOf(
            TIME to mapOf(
                1 to Pair(10.0, 0.0), 2 to Pair(15.0, 0.0), 3 to Pair(20.0, 0.0), 4 to Pair(30.0, 0.0)
            ),
            REGEN to mapOf(
                1 to Pair(3.0, 0.0), 2 to Pair(5.0, 0.0), 3 to Pair(7.0, 0.0), 4 to Pair(15.0, 0.0)
            ),
            DESTRUCTION to mapOf(
                1 to Pair(110.0, 0.0), 2 to Pair(120.0, 0.0), 3 to Pair(130.0, 0.0), 4 to Pair(150.0, 0.0)
            ),
            SPEED to mapOf(
                1 to Pair(5.0, 2.0), 2 to Pair(10.0, 4.0), 3 to Pair(15.0, 6.0), 4 to Pair(30.0, 10.0)
            ),
            CRITICAL to mapOf(
                1 to Pair(5.0, 10.0), 2 to Pair(10.0, 20.0), 3 to Pair(15.0, 30.0), 4 to Pair(20.0, 50.0)
            )
        )

        fun getStats(type: OrbType, level: Int): Pair<Double, Double>? {
            return TIER_STATS[type]?.get(level)
        }
    }
}