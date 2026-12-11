package com.ruimartins.travelbudget.presentation.summary

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentSummaryBinding
import com.ruimartins.travelbudget.domain.model.ExpenseCategory
import com.ruimartins.travelbudget.domain.model.TransportMode
import com.ruimartins.travelbudget.presentation.BudgetViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

class SummaryFragment : Fragment(R.layout.fragment_summary) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSummaryBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[BudgetViewModel::class.java]
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT"))
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        viewModel.trip.observe(viewLifecycleOwner) { trip ->
            val start = trip.startDateMillis?.let { dateFormat.format(Date(it)) }
            val end = trip.endDateMillis?.let { dateFormat.format(Date(it)) }
            val dates = if (start != null && end != null) "$start a $end" else "Sem datas"
            val travelers = if (trip.travelers == 1) "1 viajante" else "${trip.travelers} viajantes"
            val transport = when (trip.transportMode) {
                TransportMode.PLANE -> "Avião"
                TransportMode.CAR -> "Carro"
                TransportMode.BUS -> "Autocarro"
                TransportMode.TRAIN -> "Comboio"
            }

            binding.textTripName.text = trip.name
            binding.textTripDates.text = dates
            binding.textTotalMeta.text = "${trip.name} · $dates · $travelers · $transport"
            binding.textPerPersonSubtitle.text = "Divisão igual por $travelers"
        }

        viewModel.budgetResult.observe(viewLifecycleOwner) { result ->
            binding.textTotalValue.text = formatEuros(result.total)
            binding.textPerPersonValue.text = formatEuros(result.perPerson)

            val amounts = result.totalByCategory
            bindCategory(binding.textValueAccommodation, binding.progressAccommodation,
                amounts[ExpenseCategory.ACCOMMODATION] ?: 0.0, result.total)
            bindCategory(binding.textValueTransport, binding.progressTransport,
                amounts[ExpenseCategory.TRANSPORT] ?: 0.0, result.total)
            bindCategory(binding.textValueFood, binding.progressFood,
                amounts[ExpenseCategory.FOOD] ?: 0.0, result.total)
            bindCategory(binding.textValueActivities, binding.progressActivities,
                amounts[ExpenseCategory.ACTIVITIES] ?: 0.0, result.total)
        }

        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonNewBudget.setOnClickListener {
            viewModel.resetTrip()
            findNavController().navigate(R.id.action_summary_to_destination)
        }
    }

    private fun bindCategory(valueText: TextView, bar: ProgressBar, value: Double, total: Double) {
        valueText.text = formatEuros(value)
        bar.max = 1000
        bar.progress = if (total > 0) ((value / total) * bar.max).roundToInt() else 0
    }

    private fun formatEuros(value: Double): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-PT")).format(value)
}