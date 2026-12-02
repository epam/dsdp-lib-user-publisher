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

import com.epam.digital.data.platform.user.model.FieldConfig;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "validation")
@Data
public class ValidationProperties {
  private List<FieldConfig> fields = new ArrayList<>();
  private DefaultValidators defaultValidators = new DefaultValidators();
  private UserMapping userMapping = new UserMapping();

  @Data
  public static class DefaultValidators {
    private ToggleConfig katottg = new ToggleConfig();
    private ToggleConfig roles = new ToggleConfig();
    private ToggleConfig customAttributes = new ToggleConfig();
  }

  @Data
  public static class ToggleConfig {
    private boolean enabled = false;
  }

  @Data
  public static class UserMapping {
    private List<String> usernameFields = new ArrayList<>();
  }
}