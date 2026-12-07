package com.ruimartins.travelbudget.domain.model

object BudgetCalculator {

    fun calculate(trip: Trip): BudgetResult {
        val total = trip.expenses.sumOf { it.amount }
        val travelers = trip.travelers.coerceAtLeast(1) // Para travelers ser no mínimo 1
        val perPerson = total / travelers

        val totalByCategory = trip.expenses
            .groupBy { it.category }
            .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }

        return BudgetResult(total, perPerson, totalByCategory)
    }
}