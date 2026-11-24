// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
// https://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.example.snippets;

import static java.nio.charset.StandardCharsets.UTF_8;

import androidx.annotation.NonNull;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/** Java code snippets for the troubleshoot ad preloading developer guide. */
public final class PreloadValidatorSnippets {

  // [START read_preload_validator_logs]
  @NonNull
  private List<String> getPreloadValidatorWarnings() throws IOException {
    Process process =
        new ProcessBuilder("logcat", "-d", "-v", "brief", "GoogleMobileAds:W", "*:S")
            .redirectErrorStream(true)
            .start();
    List<String> warnings = new ArrayList<>();
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(process.getInputStream(), UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (line.contains("[GMA Validator")) {
          warnings.add(line);
        }
      }
    }
    return warnings;
  }
  // [END read_preload_validator_logs]
}
