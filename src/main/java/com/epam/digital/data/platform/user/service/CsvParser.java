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

import static com.epam.digital.data.platform.user.model.CsvUser.KATOTTG;
import static com.epam.digital.data.platform.user.model.CsvUser.REALM_ROLES;
import com.epam.digital.data.platform.user.model.FieldConfig;
import static com.epam.digital.data.platform.user.util.Util.listToString;
import static com.epam.digital.data.platform.user.util.Util.trimToNull;

import com.epam.digital.data.platform.user.exception.FileHasDuplicateColumnsException;
import com.epam.digital.data.platform.user.exception.MappingException;
import com.epam.digital.data.platform.user.model.CsvUser;
import com.epam.digital.data.platform.user.validate.ValidationProperties;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.MappingIterator;
import tools.jackson.databind.ObjectReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class CsvParser {

  public static final String UTF8_BOM = "\uFEFF";
  private final ObjectReader csvMapper;
  private final ValidationProperties validationProperties;

  public CsvParser(ObjectReader csvMapper, ValidationProperties validationProperties) {
    this.csvMapper = csvMapper;
    this.validationProperties = validationProperties;
  }

  public List<CsvUser> getCsvUsers(String csv) {
    csv = removeUtf8BomIfExist(csv);
    checkingHeaderDuplicates(csv);
    try {
      MappingIterator<CsvMap> iterator = csvMapper.readValues(csv);
      return iterator.readAll().stream()
          .map(this::mapToCsvUser)
          .collect(Collectors.toList());
    } catch (JacksonException e) {
      throw new MappingException("Unable to map csv file to List<User>", e);
    }
  }

  private void checkingHeaderDuplicates(String csv) {
    var headers = csv.split("\n", 2);
    var listOfHeaders = Arrays.stream(headers[0].split(";"))
        .map(String::trim).collect(Collectors.toList());

    var temp = new HashSet<String>();
    var duplicates = listOfHeaders.stream()
        .filter(header -> !temp.add(header))
        .collect(Collectors.toSet());

    if (!duplicates.isEmpty()) {
      throw new FileHasDuplicateColumnsException(
          "The following columns have duplicates: " + duplicates);
    }
  }

  private CsvUser mapToCsvUser(Map<String, List<String>> csvMap) {
    var csvUser = new CsvUser();

    for (FieldConfig field : validationProperties.getFields()) {
      List<String> values = csvMap.remove(field.getName());
      String value = listToString(values);
      csvUser.setFieldValue(field.getName(), value);
    }

    if (validationProperties.getDefaultValidators().getRoles().isEnabled()) {
      csvUser.setRealmRoles(trimToNull(csvMap.remove(REALM_ROLES)));
    } else {
      csvMap.remove(REALM_ROLES);
    }

    if (validationProperties.getDefaultValidators().getKatottg().isEnabled()) {
      csvUser.setKatottg(trimToNull(csvMap.remove(KATOTTG)));
    } else {
      csvMap.remove(KATOTTG);
    }

    if (validationProperties.getDefaultValidators().getCustomAttributes().isEnabled()) {
      csvUser.setCustomAttributes(trimToNull(csvMap));
    }

    return csvUser;
  }

  private String removeUtf8BomIfExist(String s) {
    while (s.startsWith(UTF8_BOM)) {
      s = s.substring(1);
    }
    return s;
  }

  public static class CsvMap extends HashMap<String, List<String>> {

  }
}
