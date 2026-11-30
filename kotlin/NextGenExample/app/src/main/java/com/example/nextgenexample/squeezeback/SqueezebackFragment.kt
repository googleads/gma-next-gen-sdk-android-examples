/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.nextgenexample.squeezeback

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.nextgenexample.AdFragment
import com.example.nextgenexample.databinding.FragmentSqueezebackBinding
import com.google.android.libraries.ads.mobile.sdk.common.ExperimentalApi
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

/**
 * A [Fragment] subclass that demonstrates loading, showing, and hiding squeezeback ads across
 * screens using [SqueezebackAdManager].
 */
@OptIn(ExperimentalApi::class)
class SqueezebackFragment : AdFragment<FragmentSqueezebackBinding>() {

  override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentSqueezebackBinding
    get() = FragmentSqueezebackBinding::inflate

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    SqueezebackAdManager.listener = adManagerListener
    updateButtonStates()

    binding.loadAdButton.setOnClickListener { loadAd() }
    binding.showAdButton.setOnClickListener { showAd() }
    binding.hideAdButton.setOnClickListener { hideAd() }
  }

  private fun loadAd() {
    if (SqueezebackAdManager.isAdShowing || SqueezebackAdManager.isAdPresenting) {
      return
    }
    binding.loadAdButton.isEnabled = false
    binding.showAdButton.isEnabled = false
    binding.hideAdButton.isEnabled = false

    SqueezebackAdManager.loadAd(
      onAdLoaded = { handleAdLoaded() },
      onAdFailedToLoad = { adError -> handleAdFailedToLoad(adError) },
    )
  }

  private fun handleAdLoaded() {
    runOnUiThread {
      if (this@SqueezebackFragment.view == null) return@runOnUiThread
      showToast("Squeezeback ad loaded.")
      updateButtonStates()
    }
  }

  private fun handleAdFailedToLoad(adError: LoadAdError) {
    runOnUiThread {
      if (this@SqueezebackFragment.view == null) return@runOnUiThread
      showToast("Squeezeback ad failed to load: ${adError.message}")
      updateButtonStates()
    }
  }

  private fun showAd() {
    if (!SqueezebackAdManager.isAdAvailable()) {
      showToast("No ad loaded to show.")
      return
    }

    val currentActivity = activity
    if (currentActivity != null) {
      binding.showAdButton.isEnabled = false
      SqueezebackAdManager.showAd(currentActivity)
    }
  }

  private fun hideAd() {
    SqueezebackAdManager.hideAd()
  }

  private fun updateButtonStates() {
    if (this.view == null) return
    val isBusy = SqueezebackAdManager.isAdShowing || SqueezebackAdManager.isAdPresenting
    binding.loadAdButton.isEnabled = !isBusy
    binding.showAdButton.isEnabled = SqueezebackAdManager.isAdAvailable()
    binding.hideAdButton.isEnabled = SqueezebackAdManager.isAdShowing
  }

  override fun onDestroyView() {
    if (SqueezebackAdManager.listener === adManagerListener) {
      SqueezebackAdManager.listener = null
    }
    super.onDestroyView()
  }

  private val adManagerListener =
    object : SqueezebackAdManager.Listener {
      override fun onAdShown() {
        runOnUiThread {
          if (this@SqueezebackFragment.view == null) return@runOnUiThread
          updateButtonStates()
        }
      }

      override fun onAdHidden() {
        runOnUiThread {
          if (this@SqueezebackFragment.view == null) return@runOnUiThread
          showToast("Squeezeback ad hidden.")
          updateButtonStates()
        }
      }

      override fun onAdFailedToShow(error: FullScreenContentError) {
        runOnUiThread {
          if (this@SqueezebackFragment.view == null) return@runOnUiThread
          showToast("Squeezeback ad failed to show: ${error.message}")
          updateButtonStates()
        }
      }
    }
}
