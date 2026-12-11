package com.ruimartins.travelbudget.presentation.destination

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentDestinationBinding
import com.ruimartins.travelbudget.presentation.BudgetViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DestinationFragment : Fragment(R.layout.fragment_destination) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentDestinationBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[BudgetViewModel::class.java]

        viewModel.trip.value?.let { trip ->
            binding.editTripName.setText(trip.name)
            binding.editDestination.setText(trip.destination)
        }

        val format = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT"))
        format.timeZone = TimeZone.getTimeZone("UTC")

        viewModel.trip.observe(viewLifecycleOwner) { trip ->
            binding.buttonDepartureDate.text = trip.startDateMillis
                ?.let { format.format(Date(it)) } ?: "Escolher"

            binding.buttonReturnDate.text = trip.endDateMillis
                ?.let { format.format(Date(it)) } ?: "Escolher"
        }

        binding.buttonDepartureDate.setOnClickListener {
            showDatePicker(
                "Escolher data de partida",
                "departure_date",
                viewModel.trip.value?.startDateMillis
            ) { date ->
                viewModel.setDates(date, viewModel.trip.value?.endDateMillis)
            }
        }

        binding.buttonReturnDate.setOnClickListener {
            showDatePicker(
                "Escolher data de regresso",
                "return_date",
                viewModel.trip.value?.endDateMillis
            ) { date ->
                viewModel.setDates(viewModel.trip.value?.startDateMillis, date)
            }
        }

        // Botão para aceder a Orçamentos Guardados
        binding.cardSavedBudgets.setOnClickListener {
            findNavController().navigate(R.id.action_destination_to_saved)
        }

        binding.buttonContinue.setOnClickListener {
            val name = binding.editTripName.text.toString().trim()
            val destination = binding.editDestination.text.toString().trim()
            val trip = viewModel.trip.value
            val departure = trip?.startDateMillis
            val arrival = trip?.endDateMillis

            when {
                name.isBlank() -> binding.editTripName.error = "Indica o nome da viagem"
                destination.isBlank() -> binding.editDestination.error = "Indica o destino"
                departure == null || arrival == null ->
                    Snackbar.make(view, "Escolhe as duas datas", Snackbar.LENGTH_SHORT).show()
                arrival < departure -> Snackbar.make(
                    view, "O regresso não pode ser antes da partida", Snackbar.LENGTH_SHORT
                ).show()

                else -> {
                    viewModel.setName(name)
                    viewModel.setDestination(destination)
                    findNavController().navigate(R.id.action_destination_to_group)
                }
            }
        }
    }

    private fun showDatePicker(
        title: String,
        tag: String,
        selectedDate: Long?,
        onDateSelected: (Long) -> Unit
    ) {
        val builder = MaterialDatePicker.Builder.datePicker().setTitleText(title)
        selectedDate?.let { builder.setSelection(it) }

        val picker = builder.build()
        picker.addOnPositiveButtonClickListener { date -> onDateSelected(date) }
        picker.show(childFragmentManager, tag)
    }
}