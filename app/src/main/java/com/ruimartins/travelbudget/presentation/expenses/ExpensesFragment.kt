package com.ruimartins.travelbudget.presentation.expenses

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import com.ruimartins.travelbudget.domain.model.ExpenseCategory
import com.ruimartins.travelbudget.databinding.ItemExtraExpenseBinding
import com.ruimartins.travelbudget.domain.model.Trip
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentExpensesBinding
import com.ruimartins.travelbudget.domain.model.TransportMode
import com.ruimartins.travelbudget.presentation.BudgetViewModel
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ExpensesFragment : Fragment(R.layout.fragment_expenses) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentExpensesBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[BudgetViewModel::class.java]
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT"))
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        binding.iconTransport.imageTintList = ColorStateList.valueOf(Color.WHITE)

        binding.cardLodging.visibility = View.GONE
        binding.cardFood.visibility = View.GONE
        binding.cardActivities.visibility = View.GONE

        binding.cardLodging.visibility = View.GONE
        binding.cardFood.visibility = View.GONE
        binding.cardActivities.visibility = View.GONE

        binding.buttonAddExpense.setOnClickListener {
            showExpenseCategoryDialog(viewModel)
        }

        viewModel.trip.observe(viewLifecycleOwner) { trip ->
            binding.textTripName.text = trip.name
            val start = trip.startDateMillis?.let { dateFormat.format(Date(it)) }
            val end = trip.endDateMillis?.let { dateFormat.format(Date(it)) }
            binding.textTripMeta.text = if (start != null && end != null) {
                "${trip.destination} · $start a $end"
            } else {
                trip.destination
            }

            binding.textTravelersHint.text = if (trip.travelers == 1) {
                "Estima o valor por categoria para 1 viajante."
            } else {
                "Estima o valor por categoria para ${trip.travelers} viajantes."
            }

            val (transportName, transportIcon) = when (trip.transportMode) {
                TransportMode.PLANE -> "Avião" to R.drawable.ic_expenses_plane
                TransportMode.CAR -> "Carro" to R.drawable.ic_group_car
                TransportMode.BUS -> "Autocarro" to R.drawable.ic_group_bus
                TransportMode.TRAIN -> "Comboio" to R.drawable.ic_group_train
            }

            binding.textTransportSubtitle.text = transportName
            binding.iconTransport.setImageResource(transportIcon)

            val mainCost = trip.expenses.firstOrNull { it.isMainTransport }?.amount ?: 0.0
            binding.textTransportValue.text = formatEuros(mainCost)
            renderExtras(binding, viewModel, trip)
        }

        binding.textTransportValue.setOnClickListener {
            showTransportCostDialog(viewModel)
        }

        viewModel.budgetResult.observe(viewLifecycleOwner) { result ->
            binding.textSubtotal.text = formatEuros(result.total)
        }

        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonSummary.setOnClickListener {
            findNavController().navigate(R.id.action_expenses_to_summary)
        }
    }

    private fun showTransportCostDialog(viewModel: BudgetViewModel) {
        val current = viewModel.trip.value?.expenses
            ?.firstOrNull { it.isMainTransport }?.amount

        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ex.: 76,50"
            current?.let {
                setText(it.toString().replace('.', ','))
                setSelection(text.length)
            }
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Custo do transporte")
            .setMessage("Quanto custa o transporte principal, no total?")
            .setView(input)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = input.text.toString().trim()
            val amount = if (text.isEmpty()) 0.0 else text.replace(',', '.').toDoubleOrNull()

            if (amount == null || !amount.isFinite() || amount < 0) {
                input.error = "Indica um valor válido"
            } else {
                viewModel.setMainTransportCost(amount)
                dialog.dismiss()
            }
        }
    }

    private fun showExpenseCategoryDialog(viewModel: BudgetViewModel) {
        val options = listOf(
            "Alojamento" to ExpenseCategory.ACCOMMODATION,
            "Comida" to ExpenseCategory.FOOD,
            "Atividades" to ExpenseCategory.ACTIVITIES,
            "Transporte extra" to ExpenseCategory.TRANSPORT
        )
        val labels = options.map { it.first }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Adicionar despesa")
            .setItems(labels) { _, index ->
                val (label, category) = options[index]
                showExtraAmountDialog(viewModel, label, category)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showExtraAmountDialog(
        viewModel: BudgetViewModel,
        label: String,
        category: ExpenseCategory
    ) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ex.: 12,50"
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(label)
            .setView(input)
            .setPositiveButton("Adicionar", null)
            .setNegativeButton("Cancelar", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val amount = input.text.toString().trim().replace(',', '.').toDoubleOrNull()
            if (amount == null || !amount.isFinite() || amount <= 0) {
                input.error = "Indica um valor superior a zero"
            } else {
                viewModel.addExpense(category, amount)
                dialog.dismiss()
            }
        }
    }

    private fun renderExtras(
        binding: FragmentExpensesBinding,
        viewModel: BudgetViewModel,
        trip: Trip
    ) {
        val container = binding.containerExtras
        container.removeAllViews()

        for ((index, expense) in trip.expenses.withIndex()) {
            if (expense.isMainTransport) continue

            val row = ItemExtraExpenseBinding.inflate(layoutInflater, container, false)
            val (label, icon) = when (expense.category) {
                ExpenseCategory.ACCOMMODATION -> "Alojamento" to R.drawable.ic_expenses_lodging
                ExpenseCategory.FOOD -> "Comida" to R.drawable.ic_expenses_food
                ExpenseCategory.ACTIVITIES -> "Atividades" to R.drawable.ic_expenses_activities
                ExpenseCategory.TRANSPORT -> "Transporte extra" to R.drawable.ic_expenses_plane
            }
            val iconBackground = when (expense.category) {
                ExpenseCategory.ACCOMMODATION, ExpenseCategory.ACTIVITIES ->
                    R.drawable.bg_expenses_icon_orange
                else -> R.drawable.bg_expenses_icon_teal
            }

            row.iconExtra.setImageResource(icon)
            row.iconExtra.setBackgroundResource(iconBackground)
            row.textExtraLabel.text = label
            row.textExtraValue.text = formatEuros(expense.amount)
            row.buttonRemoveExtra.contentDescription = "Remover despesa: $label"
            row.buttonRemoveExtra.setOnClickListener {
                viewModel.removeExpenseAtIndex(index)
            }
            container.addView(row.root)
        }
    }

    private fun formatEuros(value: Double): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-PT")).format(value)
}