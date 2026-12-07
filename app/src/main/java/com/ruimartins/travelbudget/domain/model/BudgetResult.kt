package com.ruimartins.travelbudget.domain.model

data class BudgetResult (
    val total: Double,
    val perPerson: Double,
    val totalByCategory: Map<ExpenseCategory, Double>
)