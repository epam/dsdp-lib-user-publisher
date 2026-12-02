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

package com.epam.digital.data.platform.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.user.exception.MappingException;
import com.epam.digital.data.platform.user.model.BatchOfUsers;
import com.epam.digital.data.platform.user.model.User;
import com.epam.digital.data.platform.utils.MockUser;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class BatchHelperTest {

  private JsonMapper objectMapper;
  private BatchHelper batchHelper;

  @BeforeEach
  void setUp() {
    objectMapper = mock(JsonMapper.class);
    batchHelper = new BatchHelper(objectMapper, 2);
  }

  @Test
  void shouldSerializeBatchToString() {
    var batch = new BatchOfUsers<>(List.of());
    when(objectMapper.writeValueAsString(any())).thenReturn("{\"users\":[]}");

    assertThat(batchHelper.batchToString(batch)).isEqualTo("{\"users\":[]}");
  }

  @Test
  void shouldThrowMappingExceptionWhenSerializationFails() {
    var batch = new BatchOfUsers<>(List.of());
    when(objectMapper.writeValueAsString(any())).thenThrow(mock(JacksonException.class));

    assertThrows(MappingException.class, () -> batchHelper.batchToString(batch));
  }

  @Test
  void shouldReturnAllUsersWhenListSizeWithinBatchSize() {
    List<User> users = new ArrayList<>(List.of(
        MockUser.user().username("user1").build(),
        MockUser.user().username("user2").build()
    ));

    BatchOfUsers<User> batch = batchHelper.getBatchOfUsers(users);

    assertThat(batch.getUsers()).hasSize(2);
    assertThat(users).isEmpty();
  }

  @Test
  void shouldReturnFirstBatchAndRemoveFromListWhenExceedsBatchSize() {
    List<User> users = new ArrayList<>(List.of(
        MockUser.user().username("user1").build(),
        MockUser.user().username("user2").build(),
        MockUser.user().username("user3").build()
    ));

    BatchOfUsers<User> batch = batchHelper.getBatchOfUsers(users);

    assertThat(batch.getUsers()).hasSize(2);
    assertThat(users).hasSize(1);
    assertThat(users.get(0).getUsername()).isEqualTo("user3");
  }

  @Test
  void shouldWrapSingleUserInBatch() {
    User user = MockUser.user().username("solo").build();

    BatchOfUsers<User> batch = batchHelper.getBatchOfUsers(user);

    assertThat(batch.getUsers()).containsExactly(user);
  }
}
