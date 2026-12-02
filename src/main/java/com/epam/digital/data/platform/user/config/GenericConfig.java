/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.user.config;

import com.epam.digital.data.platform.user.service.CsvParser.CsvMap;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.dataformat.csv.CsvMapper;
import tools.jackson.dataformat.csv.CsvReadFeature;
import tools.jackson.dataformat.csv.CsvSchema;

@Configuration
public class GenericConfig {

  @Bean
  public JsonMapper objectMapper() {
    return JsonMapper.builder()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .build();
  }

  @Bean
  ObjectReader csvMapper() {
    return CsvMapper.builder()
        .enable(CsvReadFeature.TRIM_SPACES)
        .build()
        .readerFor(CsvMap.class)
        .with(CsvSchema.emptySchema()
            .withHeader()
            .withColumnSeparator(';')
            .withArrayElementSeparator(","));
  }

  @Bean
  public Clock clock() {
    return Clock.systemDefaultZone();
  }
}
