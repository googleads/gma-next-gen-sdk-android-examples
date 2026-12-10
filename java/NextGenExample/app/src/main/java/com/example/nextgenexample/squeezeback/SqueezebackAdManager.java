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

package com.example.nextgenexample.squeezeback;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.nextgenexample.Constant;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.AdValue;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAd;
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAdEventCallback;
import com.google.android.libraries.ads.mobile.sdk.squeezeback.SqueezebackAdRequest;

/** Singleton manager that loads, manages lifecycle, and handles events for squeezeback ads. */
public final class SqueezebackAdManager {
  @NonNull private static final String AD_UNIT_ID = "ca-app-pub-3940256099942544/9983381271";

  @Nullable private static SqueezebackAd squeezebackAd;
  private static boolean isAdShowing;
  private static boolean isAdPresenting;
  @Nullable private static Listener listener;

  private SqueezebackAdManager() {}

  /** Listener for receiving squeezeback ad presentation state updates. */
  public interface Listener {
    /** Called when the squeezeback ad is shown on screen. */
    void onAdShown();

    /** Called when the squeezeback ad is hidden or dismissed. */
    void onAdHidden();

    /**
     * Called when the squeezeback ad fails to show on screen.
     *
     * @param error The error describing why the ad failed to show.
     */
    void onAdFailedToShow(@NonNull FullScreenContentError error);
  }

  /** Listener invoked when a squeezeback ad loads successfully. */
  public interface OnAdLoadedListener {
    /**
     * Called when the squeezeback ad finishes loading.
     *
     * @param ad The loaded squeezeback ad instance.
     */
    void onAdLoaded(@NonNull SqueezebackAd ad);
  }

  /** Listener invoked when a squeezeback ad fails to load. */
  public interface OnAdFailedToLoadListener {
    /**
     * Called when the squeezeback ad fails to load.
     *
     * @param adError The error describing why the ad load failed.
     */
    void onAdFailedToLoad(@NonNull LoadAdError adError);
  }

  /**
   * Returns the currently loaded squeezeback ad, or {@code null} if none is loaded.
   *
   * @return The loaded {@link SqueezebackAd} instance, or {@code null}.
   */
  @Nullable
  public static SqueezebackAd getSqueezebackAd() {
    return squeezebackAd;
  }

  /**
   * Returns whether a squeezeback ad is currently showing on screen.
   *
   * @return {@code true} if an ad is currently showing.
   */
  public static boolean isAdShowing() {
    return isAdShowing;
  }

  /**
   * Returns whether a squeezeback ad is currently animating onto the screen.
   *
   * @return {@code true} if an ad presentation animation is in progress.
   */
  public static boolean isAdPresenting() {
    return isAdPresenting;
  }

  /**
   * Returns the active UI presentation state listener, or {@code null} if none is registered.
   *
   * @return The registered {@link Listener}, or {@code null}.
   */
  @Nullable
  public static Listener getListener() {
    return listener;
  }

  /**
   * Sets the UI presentation state listener.
   *
   * @param adListener The {@link Listener} to notify, or {@code null} to clear.
   */
  public static void setListener(@Nullable Listener adListener) {
    listener = adListener;
  }

  /**
   * Loads a squeezeback ad.
   *
   * @param onAdLoaded Optional callback invoked when the ad finishes loading.
   * @param onAdFailedToLoad Optional callback invoked when the ad fails to load.
   */
  public static void loadAd(
      @Nullable OnAdLoadedListener onAdLoaded,
      @Nullable OnAdFailedToLoadListener onAdFailedToLoad) {
    if (isAdShowing || isAdPresenting) {
      Log.w(Constant.TAG, "Cannot load a new squeezeback ad while one is currently showing.");
      return;
    }

    SqueezebackAdRequest request = new SqueezebackAdRequest.Builder(AD_UNIT_ID).build();

    SqueezebackAd.load(
        request,
        new AdLoadCallback<SqueezebackAd>() {
          @Override
          public void onAdLoaded(@NonNull SqueezebackAd ad) {
            handleAdLoaded(ad, onAdLoaded);
          }

          @Override
          public void onAdFailedToLoad(@NonNull LoadAdError adError) {
            Log.w(Constant.TAG, "Squeezeback ad failed to load: " + adError);
            if (onAdFailedToLoad != null) {
              onAdFailedToLoad.onAdFailedToLoad(adError);
            }
          }
        });
  }

  /**
   * Shows the squeezeback ad.
   *
   * @param activity The {@link Activity} that hosts the squeezeback ad.
   */
  public static void showAd(@NonNull Activity activity) {
    SqueezebackAd ad = squeezebackAd;
    if (ad == null || !isAdAvailable()) {
      Log.d(Constant.TAG, "No squeezeback ad available to show.");
      return;
    }
    isAdPresenting = true;
    ad.show(activity);
  }

  /** Hides the currently showing squeezeback ad. */
  public static void hideAd() {
    SqueezebackAd ad = squeezebackAd;
    if (ad != null) {
      ad.hide();
    }
  }

  /** Destroys the squeezeback ad and cleans up resources. */
  public static void destroyAd() {
    isAdPresenting = false;
    isAdShowing = false;
    SqueezebackAd ad = squeezebackAd;
    if (ad == null) {
      return;
    }
    squeezebackAd = null;
    ad.setAdEventCallback(null);
    ad.hide();
    ad.destroy();
  }

  /**
   * Checks if an ad exists and is available to show.
   *
   * @return {@code true} if a squeezeback ad is loaded and not currently showing.
   */
  public static boolean isAdAvailable() {
    return squeezebackAd != null && !isAdShowing && !isAdPresenting;
  }

  private static void handleAdLoaded(
      @NonNull SqueezebackAd ad, @Nullable OnAdLoadedListener onAdLoaded) {
    if (isAdShowing || isAdPresenting) {
      ad.destroy();
      return;
    }
    Log.d(Constant.TAG, "Squeezeback ad loaded.");
    destroyAd();
    squeezebackAd = ad;
    setAdEventCallback(ad);
    if (onAdLoaded != null) {
      onAdLoaded.onAdLoaded(ad);
    }
  }

  private static void setAdEventCallback(@NonNull SqueezebackAd ad) {
    ad.setAdEventCallback(
        new SqueezebackAdEventCallback() {
          @Override
          public void onAdShown() {
            handleAdShown(ad);
          }

          @Override
          public void onAdHidden() {
            handleAdHidden(ad);
          }

          @Override
          public void onAdFailedToShow(@NonNull FullScreenContentError error) {
            handleAdFailedToShow(ad, error);
          }

          @Override
          public void onAdImpression() {
            Log.d(Constant.TAG, "Squeezeback ad recorded an impression.");
          }

          @Override
          public void onAdClicked() {
            Log.d(Constant.TAG, "Squeezeback ad recorded a click.");
          }

          @Override
          public void onAdShowedFullScreenContent() {
            Log.d(Constant.TAG, "Squeezeback ad showed full screen content.");
          }

          @Override
          public void onAdDismissedFullScreenContent() {
            Log.d(Constant.TAG, "Squeezeback ad dismissed full screen content.");
          }

          @Override
          public void onAdFailedToShowFullScreenContent(
              @NonNull FullScreenContentError fullScreenContentError) {
            Log.w(
                Constant.TAG,
                "Squeezeback ad failed to show full screen content: " + fullScreenContentError);
          }

          @Override
          public void onAdPaid(@NonNull AdValue value) {
            Log.d(
                Constant.TAG,
                "Squeezeback ad paid: " + value.getValueMicros() + " " + value.getCurrencyCode());
          }
        });
  }

  private static void handleAdShown(@NonNull SqueezebackAd ad) {
    Log.d(Constant.TAG, "Squeezeback ad shown.");
    if (squeezebackAd != ad) {
      return;
    }
    isAdPresenting = false;
    isAdShowing = true;
    Listener currentListener = listener;
    if (currentListener != null) {
      currentListener.onAdShown();
    }
  }

  private static void handleAdHidden(@NonNull SqueezebackAd ad) {
    Log.d(Constant.TAG, "Squeezeback ad hidden.");
    if (squeezebackAd != ad) {
      return;
    }
    isAdPresenting = false;
    isAdShowing = false;
    Listener currentListener = listener;
    if (currentListener != null) {
      currentListener.onAdHidden();
    }
  }

  private static void handleAdFailedToShow(
      @NonNull SqueezebackAd ad, @NonNull FullScreenContentError error) {
    Log.w(Constant.TAG, "Squeezeback ad failed to show: " + error);
    if (squeezebackAd != ad) {
      return;
    }
    isAdPresenting = false;
    Listener currentListener = listener;
    if (currentListener != null) {
      currentListener.onAdFailedToShow(error);
    }
  }
}
