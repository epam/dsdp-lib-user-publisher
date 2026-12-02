/*
 * Copyright 2023 EPAM Systems.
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

package com.epam.digital.data.platform.user.service;

import com.epam.digital.data.platform.user.config.ValidatorsConfig;
import com.epam.digital.data.platform.user.validate.ValidationProperties;
import static com.epam.digital.data.platform.utils.MockCsvUser.user;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.user.model.CsvUser;
import com.epam.digital.data.platform.user.provider.ExistingRolesProvider;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = {ValidatorsConfig.class, ValidationService.class})
@EnableConfigurationProperties(ValidationProperties.class)
@ActiveProfiles("test")
public abstract class BaseValidationServiceTest {

  @MockitoBean
  ExistingRolesProvider existingRolesProvider;
  @Autowired
  ValidationService validationService;

  @BeforeEach
  void beforeEach() {
    when(existingRolesProvider.getExistingRoles()).thenReturn(Set.of("officer"));
  }

  CsvUser mockUser() {
    return
        user()
            .field("drfo", "11111111")
            .field("edrpou", "11111111")
            .field("fullName", "some-full-name")
            .realmRoles(List.of("officer"))
            .katottg(List.of("UA80000000000093317"))
            .build();
  }
}
