package com.ruimartins.travelbudget.domain.model

data class Expense(
    val category: ExpenseCategory,
    val amount: Double,
    val isMainTransport: Boolean = false
)