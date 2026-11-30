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

import android.app.Activity
import android.util.Log
import com.example.nextgenexample.Constant
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdValue
import com.google.android.libraries.ads.mobile.sdk.common.ExperimentalApi
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAd
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAdRequest

/** Singleton object that loads, manages lifecycle, and handles events for squeezeback ads. */
@OptIn(ExperimentalApi::class)
object SqueezebackAdManager {
  private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/9983381271"

  /** Listener for receiving squeezeback ad presentation state updates. */
  interface Listener {
    /** Called when the squeezeback ad is shown on screen. */
    fun onAdShown()

    /** Called when the squeezeback ad is hidden or dismissed. */
    fun onAdHidden()

    /**
     * Called when the squeezeback ad fails to show on screen.
     *
     * @param error The error describing why the ad failed to show.
     */
    fun onAdFailedToShow(error: FullScreenContentError)
  }

  /** The currently loaded squeezeback ad, or `null` if none is loaded. */
  var squeezebackAd: SqueezebackAd? = null
    private set

  /** Whether a squeezeback ad is currently showing on screen. */
  var isAdShowing: Boolean = false
    private set

  /** Whether a squeezeback ad is currently animating onto the screen. */
  var isAdPresenting: Boolean = false
    private set

  /** Optional UI listener notified of squeezeback ad presentation state changes. */
  var listener: Listener? = null

  /**
   * Loads a squeezeback ad.
   *
   * @param onAdLoaded Optional callback invoked when the ad finishes loading.
   * @param onAdFailedToLoad Optional callback invoked when the ad fails to load.
   */
  fun loadAd(
    onAdLoaded: ((SqueezebackAd) -> Unit)? = null,
    onAdFailedToLoad: ((LoadAdError) -> Unit)? = null,
  ) {
    if (isAdShowing || isAdPresenting) {
      Log.w(Constant.TAG, "Cannot load a new squeezeback ad while one is currently showing.")
      return
    }

    val request = SqueezebackAdRequest.Builder(AD_UNIT_ID).build()

    SqueezebackAd.load(
      request,
      object : AdLoadCallback<SqueezebackAd> {
        override fun onAdLoaded(ad: SqueezebackAd) {
          handleAdLoaded(ad, onAdLoaded)
        }

        override fun onAdFailedToLoad(adError: LoadAdError) {
          Log.w(Constant.TAG, "Squeezeback ad failed to load: $adError")
          onAdFailedToLoad?.invoke(adError)
        }
      },
    )
  }

  /**
   * Shows the squeezeback ad.
   *
   * @param activity The [Activity] that hosts the squeezeback ad.
   */
  fun showAd(activity: Activity) {
    val ad = squeezebackAd
    if (ad == null || !isAdAvailable()) {
      Log.d(Constant.TAG, "No squeezeback ad available to show.")
      return
    }
    isAdPresenting = true
    ad.show(activity)
  }

  /** Hides the currently showing squeezeback ad. */
  fun hideAd() {
    squeezebackAd?.hide()
  }

  /** Destroys the squeezeback ad and cleans up resources. */
  fun destroyAd() {
    isAdPresenting = false
    isAdShowing = false
    val ad = squeezebackAd ?: return
    squeezebackAd = null
    ad.adEventCallback = null
    ad.hide()
    ad.destroy()
  }

  /**
   * Checks if an ad is loaded and available to show.
   *
   * @return `true` if a squeezeback ad is loaded and not currently showing.
   */
  fun isAdAvailable(): Boolean {
    return squeezebackAd != null && !isAdShowing && !isAdPresenting
  }

  private fun handleAdLoaded(ad: SqueezebackAd, onAdLoaded: ((SqueezebackAd) -> Unit)?) {
    if (isAdShowing || isAdPresenting) {
      ad.destroy()
      return
    }
    Log.d(Constant.TAG, "Squeezeback ad loaded.")
    destroyAd()
    squeezebackAd = ad
    setAdEventCallback(ad)
    onAdLoaded?.invoke(ad)
  }

  private fun setAdEventCallback(ad: SqueezebackAd) {
    ad.adEventCallback =
      object : SqueezebackAdEventCallback {
        override fun onAdShown() {
          handleAdShown(ad)
        }

        override fun onAdHidden() {
          handleAdHidden(ad)
        }

        override fun onAdFailedToShow(error: FullScreenContentError) {
          handleAdFailedToShow(ad, error)
        }

        override fun onAdImpression() {
          Log.d(Constant.TAG, "Squeezeback ad recorded an impression.")
        }

        override fun onAdClicked() {
          Log.d(Constant.TAG, "Squeezeback ad recorded a click.")
        }

        override fun onAdShowedFullScreenContent() {
          Log.d(Constant.TAG, "Squeezeback ad showed full screen content.")
        }

        override fun onAdDismissedFullScreenContent() {
          Log.d(Constant.TAG, "Squeezeback ad dismissed full screen content.")
        }

        override fun onAdFailedToShowFullScreenContent(
          fullScreenContentError: FullScreenContentError
        ) {
          Log.w(
            Constant.TAG,
            "Squeezeback ad failed to show full screen content: $fullScreenContentError",
          )
        }

        override fun onAdPaid(value: AdValue) {
          Log.d(Constant.TAG, "Squeezeback ad paid: ${value.valueMicros} ${value.currencyCode}")
        }
      }
  }

  private fun handleAdShown(ad: SqueezebackAd) {
    Log.d(Constant.TAG, "Squeezeback ad shown.")
    if (squeezebackAd !== ad) return
    isAdPresenting = false
    isAdShowing = true
    listener?.onAdShown()
  }

  private fun handleAdHidden(ad: SqueezebackAd) {
    Log.d(Constant.TAG, "Squeezeback ad hidden.")
    if (squeezebackAd !== ad) return
    isAdPresenting = false
    isAdShowing = false
    listener?.onAdHidden()
  }

  private fun handleAdFailedToShow(ad: SqueezebackAd, error: FullScreenContentError) {
    Log.w(Constant.TAG, "Squeezeback ad failed to show: $error")
    if (squeezebackAd !== ad) return
    isAdPresenting = false
    if (!isAdShowing && error.code == FullScreenContentError.ErrorCode.AD_REUSED) {
      destroyAd()
    }
    listener?.onAdFailedToShow(error)
  }
}
