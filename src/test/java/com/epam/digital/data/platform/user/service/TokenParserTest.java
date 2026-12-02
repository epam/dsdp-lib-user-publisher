/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.user.exception.JwtParsingException;
import com.epam.digital.data.platform.user.model.JwtClaims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class TokenParserTest {

  // header: {"alg":"RS256"}, payload: {"sub":"test-sub"}, dummy signature
  private static final String VALID_TOKEN =
      "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0LXN1YiJ9.AAAA";

  private JsonMapper objectMapper;
  private TokenParser tokenParser;

  @BeforeEach
  void setUp() {
    objectMapper = mock(JsonMapper.class);
    tokenParser = new TokenParser(objectMapper);
  }

  @Test
  @SuppressWarnings("unchecked")
  void shouldParseValidToken() {
    var expected = new JwtClaims();
    expected.setSubject("test-sub");
    when(objectMapper.readValue(anyString(), any(Class.class))).thenReturn(expected);

    var result = tokenParser.parseClaims(VALID_TOKEN);

    assertThat(result.getSubject()).isEqualTo("test-sub");
  }

  @Test
  void shouldThrowJwtParsingExceptionOnMalformedToken() {
    assertThrows(JwtParsingException.class, () -> tokenParser.parseClaims("not-a-jwt"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void shouldThrowJwtParsingExceptionOnJacksonException() {
    when(objectMapper.readValue(anyString(), any(Class.class)))
        .thenThrow(mock(JacksonException.class));

    assertThrows(JwtParsingException.class, () -> tokenParser.parseClaims(VALID_TOKEN));
  }
}
