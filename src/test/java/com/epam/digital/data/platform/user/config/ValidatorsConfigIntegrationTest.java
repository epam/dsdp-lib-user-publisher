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

import static com.epam.digital.data.platform.utils.MockCsvUser.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.user.model.CsvUser;
import com.epam.digital.data.platform.user.provider.ExistingRolesProvider;
import com.epam.digital.data.platform.user.service.ValidationService;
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
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = {ValidatorsConfig.class, ValidationService.class})
@EnableConfigurationProperties(ValidationProperties.class)
@ActiveProfiles("test")
class ValidatorsConfigIntegrationTest {

  @MockitoBean
  ExistingRolesProvider existingRolesProvider;

  @Autowired
  List<Validator> validators;

  @Autowired
  ValidationService validationService;

  @BeforeEach
  void setUp() {
    when(existingRolesProvider.getExistingRoles()).thenReturn(Set.of("officer"));
  }

  @Test
  void shouldCreateExactlyElevenValidators() {
    // 3 GenericFieldValidator (edrpou, drfo, fullName)
    // KatottgCharactersValidator, KatottgCountValidator
    // RoleCountValidator, RolePresenceValidator, RolePresenceInRealmValidator
    // CustomAttributePresenceValidator, CustomAttributeCharactersValidator,
    // CustomAttributeLengthValidator
    assertThat(validators).hasSize(11);
  }

  @Test
  void shouldContainCorrectValidatorTypes() {
    assertThat(validators)
        .hasExactlyElementsOfTypes(
            GenericFieldValidator.class,       // edrpou
            GenericFieldValidator.class,       // drfo
            GenericFieldValidator.class,       // fullName
            KatottgCharactersValidator.class,
            KatottgCountValidator.class,
            RoleCountValidator.class,
            RolePresenceValidator.class,
            RolePresenceInRealmValidator.class,
            CustomAttributePresenceValidator.class,
            CustomAttributeCharactersValidator.class,
            CustomAttributeLengthValidator.class);
  }

  private CsvUser validUser() {
    return user()
        .field("edrpou", "12345678")
        .field("drfo", "AB123456")
        .field("fullName", "Іванов Іван Іванович")
        .realmRoles(List.of("officer"))
        .katottg(List.of("UA80000000000093317"))
        .build();
  }

  @Test
  void happyPath_validUserPassesAllValidators() {
    var result = validationService.validate(List.of(validUser()));

    assertThat(result).isEmpty();
  }

  @Test
  void shouldFailWhenEdrpouIsMissing() {
    CsvUser user = validUser();
    user.setFieldValue("edrpou", null);

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("User does not contain EDRPOU");
  }

  @Test
  void shouldFailWhenEdrpouContainsNonDigits() {
    CsvUser user = validUser();
    user.setFieldValue("edrpou", "1234AB78");

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("EDRPOU must contain only digits");
  }

  @Test
  void shouldFailWhenDrfoIsMissing() {
    CsvUser user = validUser();
    user.setFieldValue("drfo", null);

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("User does not contain DRFO");
  }

  @Test
  void shouldFailWhenDrfoContainsInvalidSymbols() {
    CsvUser user = validUser();
    user.setFieldValue("drfo", "DRFO#@!");

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("DRFO contains invalid symbols");
  }

  @Test
  void shouldFailWhenFullNameIsMissing() {
    CsvUser user = validUser();
    user.setFieldValue("fullName", null);

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("User does not contain FullName");
  }

  @Test
  void shouldFailWhenFullNameContainsInvalidSymbols() {
    CsvUser user = validUser();
    user.setFieldValue("fullName", "Іванов@#$");

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("FullName contains invalid symbols");
  }

  @Test
  void shouldFailWhenRolesListIsEmpty() {
    CsvUser user = validUser();
    user.setRealmRoles(List.of());

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("User must contain at least one role, but contains zero");
  }

  @Test
  void shouldFailWhenRoleIsEmptyString() {
    CsvUser user = validUser();
    user.setRealmRoles(List.of(""));

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("Role cannot be null or empty string");
  }

  @Test
  void shouldFailWhenRoleDoesNotExistInRealm() {
    CsvUser user = validUser();
    user.setRealmRoles(List.of("unknown-role"));

    var result = validationService.validate(List.of(user));

    assertThat(result).hasSize(1);
    assertThat(result.get(0)).contains("Realm does not contain role: unknown-role");
  }
}


