/*
 * Copyright 2022 EPAM Systems.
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultTransitOperations;

class VaultServiceTest {

  private VaultOperations vaultOperations;
  private VaultTransitOperations transitOperations;

  @BeforeEach
  void setUp() {
    vaultOperations = mock(VaultOperations.class);
    transitOperations = mock(VaultTransitOperations.class);
  }

  @Test
  void shouldDecryptUsingConfiguredTransitPathAndKey() {
    var service = new VaultService("my-key", "my-transit", vaultOperations);
    when(vaultOperations.opsForTransit("my-transit")).thenReturn(transitOperations);
    when(transitOperations.decrypt("my-key", "cipher")).thenReturn("plaintext");

    var result = service.decrypt("cipher");

    assertThat(result).isEqualTo("plaintext");
    verify(vaultOperations).opsForTransit("my-transit");
    verify(transitOperations).decrypt("my-key", "cipher");
  }

  @Test
  void shouldUseDefaultTransitPathWhenNotOverridden() {
    var service = new VaultService("my-key", "transit", vaultOperations);
    when(vaultOperations.opsForTransit("transit")).thenReturn(transitOperations);
    when(transitOperations.decrypt("my-key", "cipher")).thenReturn("plaintext");

    service.decrypt("cipher");

    verify(vaultOperations).opsForTransit("transit");
  }
}
