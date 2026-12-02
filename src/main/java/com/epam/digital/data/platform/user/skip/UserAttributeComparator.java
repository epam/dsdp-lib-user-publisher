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

package com.epam.digital.data.platform.user.skip;

import com.epam.digital.data.platform.user.model.FieldConfig;
import com.epam.digital.data.platform.user.model.User;
import com.epam.digital.data.platform.user.validate.ValidationProperties;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class UserAttributeComparator {

  private final ValidationProperties validationProperties;

  public UserAttributeComparator(ValidationProperties validationProperties) {
    this.validationProperties = validationProperties;
  }

  public boolean hasSameAttributes(User a, User b) {
    return validationProperties.getFields().stream()
        .allMatch(field -> Objects.equals(
            a.getAttributes().get(field.getName()),
            b.getAttributes().get(field.getName())
        ));
  }

  public String getFieldNamesAsString() {
    return validationProperties.getFields().stream()
        .map(FieldConfig::getName)
        .collect(Collectors.joining(", "));
  }
}