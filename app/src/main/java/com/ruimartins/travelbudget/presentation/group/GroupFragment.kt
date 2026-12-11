package com.ruimartins.travelbudget.presentation.group

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentGroupBinding
import com.ruimartins.travelbudget.domain.model.TransportMode
import com.ruimartins.travelbudget.presentation.BudgetViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class GroupFragment : Fragment(R.layout.fragment_group) {

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGroupBinding.bind(view)
        val viewModel = ViewModelProvider(requireActivity())[BudgetViewModel::class.java]

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT"))
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        viewModel.trip.observe(viewLifecycleOwner) { trip ->
            binding.textTripName.text = trip.name

            val departure = trip.startDateMillis?.let { dateFormat.format(Date(it)) } ?: "-"
            val returnDate = trip.endDateMillis?.let { dateFormat.format(Date(it)) } ?: "-"
            binding.textTripDates.text = "$departure a $returnDate"

            binding.textTravelerCount.text = trip.travelers.toString()

            binding.buttonPlane.isChecked = trip.transportMode == TransportMode.PLANE
            binding.buttonCar.isChecked = trip.transportMode == TransportMode.CAR
            binding.buttonBus.isChecked = trip.transportMode == TransportMode.BUS
            binding.buttonTrain.isChecked = trip.transportMode == TransportMode.TRAIN
        }

        binding.buttonDecrease.setOnClickListener {
            val travelers = viewModel.trip.value?.travelers ?: 1
            viewModel.setTravelers(travelers - 1)
        }

        binding.buttonIncrease.setOnClickListener {
            val travelers = viewModel.trip.value?.travelers ?: 1
            viewModel.setTravelers(travelers + 1)
        }

        binding.buttonPlane.setOnClickListener {
            viewModel.setTransportMode(TransportMode.PLANE)
        }
        binding.buttonCar.setOnClickListener {
            viewModel.setTransportMode(TransportMode.CAR)
        }
        binding.buttonBus.setOnClickListener {
            viewModel.setTransportMode(TransportMode.BUS)
        }
        binding.buttonTrain.setOnClickListener {
            viewModel.setTransportMode(TransportMode.TRAIN)
        }

        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonContinue.setOnClickListener {
            findNavController().navigate(R.id.action_group_to_expenses)
        }
    }
}