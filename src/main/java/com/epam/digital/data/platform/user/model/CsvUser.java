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

package com.epam.digital.data.platform.user.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvUser {

  public static final String REALM_ROLES = "Realm Roles";
  public static final String KATOTTG = "KATOTTG";

  private List<String> realmRoles;
  private List<String> katottg;
  private Map<String, List<String>> customAttributes;
  private Map<String, String> fields = new HashMap<>();

  public String getFieldValue(String fieldName) {
    return fields.get(fieldName);
  }

  public void setFieldValue(String fieldName, String value) {
    fields.put(fieldName, value);
  }

  public Map<String, String> getFields() { return fields; }
  public void setFields(Map<String, String> fields) { this.fields = fields; }

  public List<String> getRealmRoles() { return realmRoles; }
  public void setRealmRoles(List<String> realmRoles) { this.realmRoles = realmRoles; }

  public List<String> getKatottg() { return katottg; }
  public void setKatottg(List<String> katottg) { this.katottg = katottg; }

  public Map<String, List<String>> getCustomAttributes() { return customAttributes; }
  public void setCustomAttributes(Map<String, List<String>> customAttributes) {
    this.customAttributes = customAttributes;
  }
}