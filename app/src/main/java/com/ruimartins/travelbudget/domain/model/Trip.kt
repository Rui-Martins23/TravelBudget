package com.ruimartins.travelbudget.domain.model

data class Trip(
    val name: String = "",
    val destination: String = "",
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val travelers: Int = 1,
    val transportMode: TransportMode = TransportMode.PLANE,
    val expenses: List<Expense> = emptyList()
)
