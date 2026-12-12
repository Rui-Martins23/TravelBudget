package com.ruimartins.travelbudget.presentation.splash

import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ruimartins.travelbudget.R
import com.ruimartins.travelbudget.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SplashFragment : Fragment(R.layout.fragment_splash) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSplashBinding.bind(view)

        playEntranceAnimation(binding)

        viewLifecycleOwner.lifecycleScope.launch {
            delay(SPLASH_DURATION_MS.milliseconds)
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.splashFragment) {
                navController.navigate(R.id.action_splash_to_destination)
            }
        }
    }

    private fun playEntranceAnimation(binding: FragmentSplashBinding) {
        val interpolator = DecelerateInterpolator()

        binding.iconLogo.apply {
            alpha = 0f
            scaleX = 0.8f
            scaleY = 0.8f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(500L)
                .setInterpolator(interpolator)
                .start()
        }

        val textOffsetPx = 24f * resources.displayMetrics.density
        listOf(binding.textAppTitle, binding.textTagline).forEachIndexed { index, textView ->
            textView.apply {
                alpha = 0f
                translationY = textOffsetPx
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(120L + index * 80L)
                    .setDuration(450L)
                    .setInterpolator(interpolator)
                    .start()
            }
        }

        binding.containerLoading.apply {
            alpha = 0f
            animate()
                .alpha(1f)
                .setStartDelay(300L)
                .setDuration(400L)
                .setInterpolator(interpolator)
                .start()
        }
    }

    private companion object {
        const val SPLASH_DURATION_MS = 2000L
    }
}