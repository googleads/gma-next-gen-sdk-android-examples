/*
 * Copyright 2024 Google LLC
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

package com.example.nextgenexample.fullscreennative

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.ViewModelProvider
import com.example.nextgenexample.AdFragment
import com.example.nextgenexample.databinding.FragmentFullScreenNativeBinding
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

class FullScreenNativeFragment : AdFragment<FragmentFullScreenNativeBinding>() {
  override val bindingInflater:
    (LayoutInflater, ViewGroup?, Boolean) -> FragmentFullScreenNativeBinding
    get() = FragmentFullScreenNativeBinding::inflate

  private val viewModel: NativeAdViewModel by lazy {
    ViewModelProvider(requireParentFragment())[NativeAdViewModel::class]
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    applyWindowInsets()
    val nativeAd = viewModel.nativeAd
    if (nativeAd != null) {
      displayNativeAd(nativeAd)
    }
  }

  override fun onResume() {
    super.onResume()
    (activity as? AppCompatActivity)?.supportActionBar?.hide()
  }

  override fun onDestroyView() {
    (activity as? AppCompatActivity)?.supportActionBar?.show()
    super.onDestroyView()
  }

  private fun applyWindowInsets() {
    val initialParams = binding.adInfoCard.layoutParams as ViewGroup.MarginLayoutParams
    val baseStartMargin = initialParams.marginStart
    val baseEndMargin = initialParams.marginEnd
    val baseBottomMargin = initialParams.bottomMargin
    ViewCompat.setOnApplyWindowInsetsListener(binding.adInfoCard) { card, windowInsets ->
      val insets =
        windowInsets.getInsets(
          WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
      val isRtl = card.layoutDirection == View.LAYOUT_DIRECTION_RTL
      val startInset = if (isRtl) insets.right else insets.left
      val endInset = if (isRtl) insets.left else insets.right
      card.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        marginStart = baseStartMargin + startInset
        marginEnd = baseEndMargin + endInset
        bottomMargin = baseBottomMargin + insets.bottom
      }
      windowInsets
    }
    ViewCompat.requestApplyInsets(binding.adInfoCard)
  }

  private fun displayNativeAd(nativeAd: NativeAd) {
    // Map each asset view property to the corresponding view in the layout.
    binding.fullScreenNativeAd.bodyView = binding.adBody
    binding.fullScreenNativeAd.callToActionView = binding.adCallToAction
    binding.fullScreenNativeAd.headlineView = binding.adHeadline
    binding.fullScreenNativeAd.iconView = binding.adAppIcon

    // Set the view element with the native ad assets.
    binding.adBody.text = nativeAd.body
    binding.adCallToAction.text = nativeAd.callToAction
    binding.adHeadline.text = nativeAd.headline
    binding.adAppIcon.setImageDrawable(nativeAd.icon?.drawable)

    // Hide views for assets that don't have data.
    binding.adBody.visibility = if (nativeAd.body == null) View.GONE else View.VISIBLE
    binding.adCallToAction.visibility =
      if (nativeAd.callToAction == null) View.GONE else View.VISIBLE
    binding.adAppIcon.visibility = if (nativeAd.icon == null) View.INVISIBLE else View.VISIBLE

    // Inform the Google Mobile Ads SDK that you have finished populating the native ad views
    // with this native ad.
    binding.fullScreenNativeAd.registerNativeAd(nativeAd, binding.adMedia)
  }
}
