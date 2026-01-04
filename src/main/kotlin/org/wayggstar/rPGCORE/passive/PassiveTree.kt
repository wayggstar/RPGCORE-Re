package org.wayggstar.rPGCORE.passive

class PassiveTree(val id: String, val nodes: List<PassiveNode>) {

    private val slotMap: Map<Int, PassiveNode> by lazy {
        val map = mutableMapOf<Int, PassiveNode>()
        var nextSlot = 0
        for (n in nodes) {
            if (n.slot >= 0) {
                map[n.slot] = n
            } else {
                while (map.containsKey(nextSlot)) nextSlot++
                map[nextSlot] = n
            }
        }
        map
    }

    fun getNodeAtSlot(slot: Int): PassiveNode? = slotMap[slot]
    fun allNodes(): Collection<PassiveNode> = slotMap.values

    fun getNodeById(id: String): PassiveNode? {
        return slotMap.values.firstOrNull { it.id == id }
    }
}