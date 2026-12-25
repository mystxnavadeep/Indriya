package com.mystx.indriya

data class Memory(val time: Long, val note: String, val scan: String) {
    fun matches(query: String): Boolean {
        val combined = "$note\n$scan"
        return query.trim().split(Regex("\\s+")).all { combined.contains(it, ignoreCase = true) }
    }
}
