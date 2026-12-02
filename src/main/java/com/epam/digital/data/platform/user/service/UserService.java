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
import com.epam.digital.data.platform.user.model.FieldConfig;

import static com.epam.digital.data.platform.user.util.Constants.FIRST_USER_OFFSET;
import com.epam.digital.data.platform.user.validate.ValidationProperties;
import org.springframework.util.StringUtils;
import com.epam.digital.data.platform.user.model.CsvUser;
import com.epam.digital.data.platform.user.model.EnumerableUser;
import com.epam.digital.data.platform.user.model.User;
import com.epam.digital.data.platform.user.util.KatottgUtil;
import com.epam.digital.data.platform.user.util.UserNameUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

@Component
public class UserService {

  private final CsvParser csvParser;
  private final ValidationProperties validationProperties;

  public UserService(CsvParser csvParser, ValidationProperties validationProperties) {
    this.csvParser = csvParser;
    this.validationProperties = validationProperties;
  }

  public List<CsvUser> getCsvUsers(String csv) {
    return csvParser.getCsvUsers(csv);
  }

  public List<User> convertToKeycloakUsers(List<CsvUser> csvUsers) {
    List<User> result = new ArrayList<>(csvUsers.size());
    for (var csvUser : csvUsers) {
      result.add(getKeycloakUser(csvUser));
    }
    return result;
  }

  public List<EnumerableUser> convertToEnumerableUsers(List<User> users) {
    List<EnumerableUser> result = new ArrayList<>(users.size());
    int i = 0;
    for (User user : users) {
      var tempUser = new EnumerableUser(user);
      tempUser.setSerialNumber(i++);
      result.add(tempUser);
    }
    return result;
  }

  public List<Integer> collapseKatottg(List<EnumerableUser> users) {
    if (!validationProperties.getDefaultValidators().getKatottg().isEnabled()) {
      return List.of();
    }
    List<Integer> result = new ArrayList<>();
    for (var user : users) {
      List<String> katottgs = user.getAttributes().get(KATOTTG);
      if (katottgs != null) {
        int beforeFiltering = katottgs.size();
        user.getAttributes().put(KATOTTG, KatottgUtil.retainPrefixes(katottgs));
        int afterFiltering = user.getAttributes().get(KATOTTG).size();
        if (beforeFiltering != afterFiltering) {
          result.add(user.getSerialNumber() + FIRST_USER_OFFSET);
        }
      }
    }
    return result;
  }

  private User getKeycloakUser(CsvUser csvUser) {
    var user = new User();

    for (FieldConfig field : validationProperties.getFields()) {
      String value = csvUser.getFieldValue(field.getName());
      if (StringUtils.hasText(value)) {
        user.getAttributes().put(field.getName(), List.of(value));
      }
    }

    if (validationProperties.getDefaultValidators().getKatottg().isEnabled()
        && csvUser.getKatottg() != null && !csvUser.getKatottg().isEmpty()) {
      user.getAttributes().put(KATOTTG, csvUser.getKatottg());
    }

    if (validationProperties.getDefaultValidators().getCustomAttributes().isEnabled()
        && csvUser.getCustomAttributes() != null) {
      user.getAttributes().putAll(csvUser.getCustomAttributes());
    }

    if (validationProperties.getDefaultValidators().getRoles().isEnabled()) {
      user.setRealmRoles(csvUser.getRealmRoles());
    }

    String fullName = csvUser.getFieldValue("fullName");
    if (StringUtils.hasText(fullName)) {
      user.setFirstName(UserNameUtils.getFirstAndMiddleName(fullName));
      user.setLastName(UserNameUtils.getLastName(fullName));
    }

    user.setUsername(createUsername(csvUser));
    return user;
  }

  private String createUsername(CsvUser csvUser) {
    List<String> usernameFields = validationProperties.getUserMapping().getUsernameFields();
    
    StringBuilder sb = new StringBuilder();
    for (String fieldName : usernameFields) {
      String value = csvUser.getFieldValue(fieldName);
      
      if (value != null) {
        sb.append(value.toLowerCase());
      }
    }

    return  DigestUtils.sha256Hex(sb.toString().getBytes(StandardCharsets.UTF_8));
  }
}
