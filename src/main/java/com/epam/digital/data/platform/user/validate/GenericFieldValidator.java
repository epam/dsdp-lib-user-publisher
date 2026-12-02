/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.user.validate;

import com.epam.digital.data.platform.user.model.CsvUser;
import com.epam.digital.data.platform.user.model.FieldConfig;
import com.epam.digital.data.platform.user.model.ValidationResult;

public class GenericFieldValidator extends Validator {

  private final FieldConfig config;

  public GenericFieldValidator(FieldConfig config) {
    this.config = config;
  }

  @Override
  public ValidationResult validate(int seq, CsvUser user, ValidationResult results) {
    String value = user.getFieldValue(config.getName());

    if (config.isRequired() && (value == null || value.isEmpty())) {
      results.add(seq, config.getPresenceErrorMessage());
      return validateNext(seq, user, results);
    }

    if (value != null && !value.isEmpty() && config.getPattern() != null && !value.matches(config.getPattern())) {
        results.add(seq, config.getPatternErrorMessage());
      }

    return validateNext(seq, user, results);
  }
}