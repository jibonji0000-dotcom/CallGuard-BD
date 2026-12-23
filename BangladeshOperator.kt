package com.example.callguard

object BangladeshOperator {
    // Original allocation only. Mobile Number Portability can change the current operator.
    fun lookup(input: String): String {
        val local = NumberStore.canonical(input) ?: return "Unknown / invalid format"
        return when (local.substring(0, 3)) {
            "013", "017" -> "Grameenphone (original allocation)"
            "014", "019" -> "Banglalink (original allocation)"
            "015" -> "Teletalk (original allocation)"
            "016", "018" -> "Robi / former Airtel range (original allocation)"
            else -> "Unknown / unallocated prefix"
        }
    }
}
