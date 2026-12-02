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

package com.epam.digital.data.platform.user.config;

import com.epam.digital.data.platform.user.model.FieldConfig;
import com.epam.digital.data.platform.user.provider.ExistingRolesProvider;
import com.epam.digital.data.platform.user.validate.GenericFieldValidator;
import com.epam.digital.data.platform.user.validate.ValidationProperties;
import com.epam.digital.data.platform.user.validate.Validator;
import com.epam.digital.data.platform.user.validate.custom.CustomAttributeCharactersValidator;
import com.epam.digital.data.platform.user.validate.custom.CustomAttributeLengthValidator;
import com.epam.digital.data.platform.user.validate.custom.CustomAttributePresenceValidator;
import com.epam.digital.data.platform.user.validate.katottg.KatottgCharactersValidator;
import com.epam.digital.data.platform.user.validate.katottg.KatottgCountValidator;
import com.epam.digital.data.platform.user.validate.role.RoleCountValidator;
import com.epam.digital.data.platform.user.validate.role.RolePresenceInRealmValidator;
import com.epam.digital.data.platform.user.validate.role.RolePresenceValidator;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class ValidatorsConfig {

  @Bean
  public List<Validator> validators(ValidationProperties properties, ExistingRolesProvider rolesProvider) {

    List<Validator> validators = new ArrayList<>();

    for (FieldConfig field : properties.getFields()) {
      validators.add(new GenericFieldValidator(field));
    }

    if (properties.getDefaultValidators().getKatottg().isEnabled()) {
      validators.add(new KatottgCharactersValidator());
      validators.add(new KatottgCountValidator());
    }

    if (properties.getDefaultValidators().getRoles().isEnabled()) {
      validators.add(new RoleCountValidator());
      validators.add(new RolePresenceValidator());
      validators.add(new RolePresenceInRealmValidator(rolesProvider));
    }

    if (properties.getDefaultValidators().getCustomAttributes().isEnabled()) {
      validators.add(new CustomAttributePresenceValidator());
      validators.add(new CustomAttributeCharactersValidator());
      validators.add(new CustomAttributeLengthValidator());
    }

    return validators;
  }
}