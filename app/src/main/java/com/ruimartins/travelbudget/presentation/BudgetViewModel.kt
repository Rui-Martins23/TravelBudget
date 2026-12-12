package com.ruimartins.travelbudget.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.ruimartins.travelbudget.domain.model.BudgetCalculator
import com.ruimartins.travelbudget.domain.model.BudgetResult
import com.ruimartins.travelbudget.domain.model.Expense
import com.ruimartins.travelbudget.domain.model.ExpenseCategory
import com.ruimartins.travelbudget.domain.model.TransportMode
import com.ruimartins.travelbudget.domain.model.Trip

class BudgetViewModel : ViewModel() {
    private val _trip = MutableLiveData(Trip())
    val trip: LiveData<Trip> = _trip

    val budgetResult: LiveData<BudgetResult> = trip.map { currentTrip ->
        BudgetCalculator.calculate(currentTrip)
    }

    private fun updateTrip(transform: (Trip) -> Trip) {
        val current = _trip.value ?: Trip()
        _trip.value = transform(current)
    }

    fun setName(name: String) {
        updateTrip { it.copy(name = name) }
    }

    fun setDestination(destination: String) {
        updateTrip { it.copy(destination = destination) }
    }

    fun setDates(startDateMillis: Long?, endDateMillis: Long?) {
        updateTrip { it.copy(startDateMillis = startDateMillis, endDateMillis = endDateMillis) }
    }

    fun setTravelers(travelers: Int) {
        updateTrip { it.copy(travelers = travelers.coerceAtLeast(1)) }
    }

    fun setTransportMode(mode: TransportMode) {
        updateTrip { it.copy(transportMode = mode) }
    }

    fun addExpense(category: ExpenseCategory, amount: Double) {
        if (!amount.isFinite() || amount <= 0) return

        updateTrip { it.copy(expenses = it.expenses + Expense(category, amount)) }
    }

    fun updateExpenseAtIndex(index: Int, amount: Double) {
        if (!amount.isFinite() || amount <= 0) return

        updateTrip { trip ->
            val updatedExpenses = trip.expenses.mapIndexed { position, expense ->
                if (position == index) expense.copy(amount = amount) else expense
            }
            trip.copy(expenses = updatedExpenses)
        }
    }

    fun removeExpenseAtIndex(index: Int) {
        updateTrip { trip ->
            val remainingExpenses = trip.expenses.filterIndexed { position, _ ->
                position != index
            }

            trip.copy(expenses = remainingExpenses)
        }
    }

    fun setMainTransportCost(amount: Double) {
        if (!amount.isFinite() || amount < 0) return

        updateTrip { trip ->
            val extras = trip.expenses.filterNot { it.isMainTransport }
            val expenses = if (amount == 0.0) {
                extras
            } else {
                extras + Expense(ExpenseCategory.TRANSPORT, amount, isMainTransport = true)
            }

            trip.copy(expenses = expenses)
        }
    }

    fun resetTrip() {
        updateTrip { Trip() }
    }
}
