package com.ruimartins.travelbudget.presentation.expenses

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentExpensesBinding
import com.ruimartins.travelbudget.databinding.ItemExtraExpenseBinding
import com.ruimartins.travelbudget.domain.model.ExpenseCategory
import com.ruimartins.travelbudget.domain.model.TransportMode
import com.ruimartins.travelbudget.domain.model.Trip
import com.ruimartins.travelbudget.presentation.BudgetViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

class ExpensesFragment : Fragment(R.layout.fragment_expenses) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentExpensesBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[BudgetViewModel::class.java]
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        binding.iconTransport.imageTintList = ColorStateList.valueOf(Color.WHITE)

        binding.buttonAddExpense.setOnClickListener {
            showExpenseCategoryDialog(viewModel)
        }

        binding.cardTransport.setOnClickListener {
            showTransportCostDialog(viewModel)
        }
        binding.textTransportValue.setOnClickListener {
            showTransportCostDialog(viewModel)
        }

        viewModel.trip.observe(viewLifecycleOwner) { trip ->
            val total = viewModel.budgetResult.value?.total
                ?: trip.expenses.sumOf { it.amount }
            renderTrip(binding, viewModel, trip, total, dateFormat)
        }

        viewModel.budgetResult.observe(viewLifecycleOwner) { result ->
            binding.textSubtotal.text = formatEuros(result.total)
            viewModel.trip.value?.let { trip ->
                renderTrip(binding, viewModel, trip, result.total, dateFormat)
            }
        }

        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonSummary.setOnClickListener {
            findNavController().navigate(R.id.action_expenses_to_summary)
        }
    }

    private fun renderTrip(
        binding: FragmentExpensesBinding,
        viewModel: BudgetViewModel,
        trip: Trip,
        total: Double,
        dateFormat: SimpleDateFormat
    ) {
        binding.textTripName.text = trip.name.ifBlank { trip.destination }.ifBlank { "Nova viagem" }

        val start = trip.startDateMillis?.let { dateFormat.format(Date(it)) }
        val end = trip.endDateMillis?.let { dateFormat.format(Date(it)) }
        val datesText = if (start != null && end != null) "$start a $end" else null
        val activeCategories = (trip.expenses.map { it.category }.toSet() + ExpenseCategory.TRANSPORT).size
        val categoriesLabel = if (activeCategories == 1) "1 categoria" else "$activeCategories categorias"
        binding.textTripMeta.text = listOfNotNull(
            datesText ?: trip.destination.takeIf { it.isNotBlank() },
            categoriesLabel
        ).joinToString(" · ")

        val travelersCount = trip.travelers.coerceAtLeast(1)
        binding.textTravelersHint.text = if (travelersCount == 1) {
            "Estima o valor por categoria para 1 viajante."
        } else {
            "Estima o valor por categoria para $travelersCount viajantes."
        }

        val (transportSubtitle, transportIcon) = when (trip.transportMode) {
            TransportMode.PLANE -> "Avião · Voos e transfers" to R.drawable.ic_expenses_plane
            TransportMode.CAR -> "Carro · Combustível e portagens" to R.drawable.ic_group_car
            TransportMode.BUS -> "Autocarro · Bilhetes e transfers" to R.drawable.ic_group_bus
            TransportMode.TRAIN -> "Comboio · Bilhetes e transfers" to R.drawable.ic_group_train
        }

        binding.textTransportSubtitle.text = transportSubtitle
        binding.iconTransport.setImageResource(transportIcon)

        val mainCost = trip.expenses.firstOrNull { it.isMainTransport }?.amount ?: 0.0
        binding.textTransportValue.text = formatEuros(mainCost)
        binding.progressTransport.progress = calculateProgress(mainCost, total)

        renderExtras(binding, viewModel, trip, total)
    }

    private fun showTransportCostDialog(viewModel: BudgetViewModel) {
        val current = viewModel.trip.value?.expenses
            ?.firstOrNull { it.isMainTransport }?.amount

        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ex.: 380,00"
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
                showAmountDialog(viewModel, label, category)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showAmountDialog(
        viewModel: BudgetViewModel,
        label: String,
        category: ExpenseCategory,
        editingIndex: Int? = null,
        currentAmount: Double? = null
    ) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ex.: 120,00"
            currentAmount?.let {
                setText(it.toString().replace('.', ','))
                setSelection(text.length)
            }
        }

        val positiveText = if (editingIndex != null) "Guardar" else "Adicionar"
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(label)
            .setView(input)
            .setPositiveButton(positiveText, null)
            .setNegativeButton("Cancelar", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val amount = input.text.toString().trim().replace(',', '.').toDoubleOrNull()
            if (amount == null || !amount.isFinite() || amount <= 0) {
                input.error = "Indica um valor superior a zero"
            } else {
                if (editingIndex != null) {
                    viewModel.updateExpenseAtIndex(editingIndex, amount)
                } else {
                    viewModel.addExpense(category, amount)
                }
                dialog.dismiss()
            }
        }
    }

    private fun renderExtras(
        binding: FragmentExpensesBinding,
        viewModel: BudgetViewModel,
        trip: Trip,
        total: Double
    ) {
        val container = binding.containerExtras
        container.removeAllViews()

        val nightsSubtitle = calculateNightsSubtitle(trip.startDateMillis, trip.endDateMillis)

        for ((index, expense) in trip.expenses.withIndex()) {
            if (expense.isMainTransport) continue

            val row = ItemExtraExpenseBinding.inflate(layoutInflater, container, false)
            val (label, subtitle, icon) = when (expense.category) {
                ExpenseCategory.ACCOMMODATION ->
                    Triple("Alojamento", nightsSubtitle, R.drawable.ic_expenses_lodging)
                ExpenseCategory.FOOD ->
                    Triple("Comida", "Refeições e cafés", R.drawable.ic_expenses_food)
                ExpenseCategory.ACTIVITIES ->
                    Triple("Atividades", "Museus e passeios", R.drawable.ic_expenses_activities)
                ExpenseCategory.TRANSPORT ->
                    Triple("Transporte extra", "Deslocações locais", R.drawable.ic_expenses_plane)
            }
            val isOrange = expense.category == ExpenseCategory.ACCOMMODATION ||
                expense.category == ExpenseCategory.ACTIVITIES
            val iconBackground = if (isOrange) {
                R.drawable.bg_expenses_icon_orange
            } else {
                R.drawable.bg_expenses_icon_teal
            }
            val progressDrawableRes = if (isOrange) {
                R.drawable.bg_summary_progress_orange
            } else {
                R.drawable.bg_summary_progress_teal
            }

            row.iconExtra.setImageResource(icon)
            row.iconExtra.setBackgroundResource(iconBackground)
            row.textExtraLabel.text = label
            row.textExtraSubtitle.text = subtitle
            row.textExtraValue.text = formatEuros(expense.amount)
            row.textExtraValue.setOnClickListener {
                showAmountDialog(viewModel, label, expense.category, index, expense.amount)
            }
            row.progressExtra.progressDrawable =
                ContextCompat.getDrawable(requireContext(), progressDrawableRes)?.mutate()
            row.progressExtra.progress = calculateProgress(expense.amount, total)

            row.buttonRemoveExtra.contentDescription = "Remover despesa: $label"
            row.buttonRemoveExtra.setOnClickListener {
                viewModel.removeExpenseAtIndex(index)
            }
            container.addView(row.root)
        }
    }

    private fun calculateNightsSubtitle(startMillis: Long?, endMillis: Long?): String {
        if (startMillis == null || endMillis == null || endMillis <= startMillis) {
            return "Estadia e reservas"
        }
        val nights = ((endMillis - startMillis) / MILLIS_PER_DAY).toInt().coerceAtLeast(1)
        return if (nights == 1) "1 noite" else "$nights noites"
    }

    private fun calculateProgress(amount: Double, total: Double): Int =
        if (total > 0) ((amount / total) * PROGRESS_MAX).roundToInt() else 0

    private fun formatEuros(value: Double): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-PT")).format(value)

    private companion object {
        const val PROGRESS_MAX = 1000
        const val MILLIS_PER_DAY = 86_400_000L
    }
}
