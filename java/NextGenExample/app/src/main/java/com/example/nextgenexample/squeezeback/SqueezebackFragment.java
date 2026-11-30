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
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.nextgenexample.AdFragment;
import com.example.nextgenexample.databinding.FragmentSqueezebackBinding;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;

/**
 * A Fragment subclass that demonstrates loading, showing, and hiding squeezeback ads across screens
 * using {@link SqueezebackAdManager}.
 */
public class SqueezebackFragment extends AdFragment<FragmentSqueezebackBinding> {

  @NonNull
  private final SqueezebackAdManager.Listener adManagerListener =
      new SqueezebackAdManager.Listener() {
        @Override
        public void onAdShown() {
          handleAdShown();
        }

        @Override
        public void onAdHidden() {
          handleAdHidden();
        }

        @Override
        public void onAdFailedToShow(@NonNull FullScreenContentError error) {
          handleAdFailedToShow(error);
        }
      };

  public SqueezebackFragment() {}

  @NonNull
  @Override
  protected BindingInflater<FragmentSqueezebackBinding> getBindingInflater() {
    return FragmentSqueezebackBinding::inflate;
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);

    SqueezebackAdManager.setListener(adManagerListener);
    updateButtonStates();

    binding.loadAdButton.setOnClickListener(v -> loadAd());
    binding.showAdButton.setOnClickListener(v -> showAd());
    binding.hideAdButton.setOnClickListener(v -> hideAd());
  }

  private void loadAd() {
    if (SqueezebackAdManager.isAdShowing() || SqueezebackAdManager.isAdPresenting()) {
      return;
    }

    binding.loadAdButton.setEnabled(false);
    binding.showAdButton.setEnabled(false);
    binding.hideAdButton.setEnabled(false);

    SqueezebackAdManager.loadAd(ad -> handleAdLoaded(), this::handleAdFailedToLoad);
  }

  private void handleAdLoaded() {
    runOnUiThread(() -> {
      if (getView() == null || binding == null) {
        return;
      }
      showToast("Squeezeback ad loaded.");
      updateButtonStates();
    });
  }

  private void handleAdFailedToLoad(@NonNull LoadAdError adError) {
    runOnUiThread(() -> {
      if (getView() == null || binding == null) {
        return;
      }
      showToast("Squeezeback ad failed to load: " + adError.getMessage());
      updateButtonStates();
    });
  }

  private void showAd() {
    if (!SqueezebackAdManager.isAdAvailable()) {
      if (SqueezebackAdManager.getSqueezebackAd() == null) {
        showToast("No ad loaded to show.");
      }
      return;
    }

    Activity currentActivity = getActivity();
    if (currentActivity != null) {
      binding.showAdButton.setEnabled(false);
      SqueezebackAdManager.showAd(currentActivity);
    }
  }

  private void hideAd() {
    SqueezebackAdManager.hideAd();
  }

  private void handleAdShown() {
    runOnUiThread(() -> {
      if (getView() == null || binding == null) {
        return;
      }
      updateButtonStates();
    });
  }

  private void handleAdHidden() {
    runOnUiThread(() -> {
      if (getView() == null || binding == null) {
        return;
      }
      showToast("Squeezeback ad hidden.");
      updateButtonStates();
    });
  }

  private void handleAdFailedToShow(@NonNull FullScreenContentError error) {
    runOnUiThread(() -> {
      if (getView() == null || binding == null) {
        return;
      }
      showToast("Squeezeback ad failed to show: " + error.getMessage());
      updateButtonStates();
    });
  }

  private void updateButtonStates() {
    if (getView() == null || binding == null) {
      return;
    }
    boolean isBusy = SqueezebackAdManager.isAdShowing() || SqueezebackAdManager.isAdPresenting();
    binding.loadAdButton.setEnabled(!isBusy);
    binding.showAdButton.setEnabled(SqueezebackAdManager.isAdAvailable());
    binding.hideAdButton.setEnabled(SqueezebackAdManager.isAdShowing());
  }

  @Override
  public void onDestroyView() {
    if (SqueezebackAdManager.getListener() == adManagerListener) {
      SqueezebackAdManager.setListener(null);
    }
    super.onDestroyView();
  }
}
