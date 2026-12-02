# user-publisher

### Overview

The main purpose of the application is to import users from a csv file to Keycloak. Сsv file, located in Ceph bucket and encrypted with vault.

The application runs like a kubernetes job. It starts, receives, as command line arguments, the id of the csv file, the access_token of the user who launched 
the import of users and the request_id that the user sent to start the import of users.

The workflow:

* Get csv file from Ceph bucket
* Decrypt file using Vault
* Get all users from Keycloak and if there are users in the file that duplicate users from Keycloak, then skip them
* Split the list of all users into groups of M users.
* Submit a request to Keycloak to import M users. If at least one user has become corrupted and Keycloak returned a 500 error, then import users from this batch one by one.
* For each successfully imported user, an audit log is sent to Kafka, which then gets into the database using Kafka Connect.
* When all users are imported, the application stops and the pod is destroyed. Logs can be viewed in kibana.

### Validators Configuration

The application supports three types of validators that validate user data during import. **All validators are disabled by default** and can be enabled through configuration.

#### Available Validators:

1. **KATOTTG Validator** (`katottg`)
   - Validates Administrative Territory Classification (KATOTTG) codes
   - Checks valid characters and count of KATOTTG entries
   - Useful for Ukrainian administrative divisions validation

2. **Roles Validator** (`roles`)
   - Validates that each user has at least one realm role
   - Ensures roles are not empty strings
   - Verifies that roles exist in the Keycloak realm

3. **Custom Attributes Validator** (`customAttributes`)
   - Validates presence of custom attributes for users
   - Checks that attribute names contain only valid characters
   - Enforces maximum length (255 characters) for attribute values

#### Field Validators:

Field-level validators are configured for specific CSV columns and can be **customized for any country or use case**. Each field validator can enforce:

- **name**: Field identifier from CSV header
- **required**: Whether the field is mandatory (true/false)
- **pattern**: Regular expression to validate field format
- **patternErrorMessage**: Error message if pattern validation fails
- **presenceErrorMessage**: Error message if required field is missing

You can add as many custom fields as needed. Each field will be validated according to its configuration.

#### Enabling Validators:

**By default**, all validators are disabled. To enable them:

1. **For local development** (`src/main/resources/application-local.yaml` or `application.yaml`):
```yaml
validation:
  defaultValidators:
    katottg:
      enabled: true
    roles:
      enabled: true
    customAttributes:
      enabled: true
```

2. **In Helm deployment** (`deploy-templates/values.yaml`), override the defaults:
```yaml
validation:
  defaultValidators:
    katottg:
      enabled: true        # Enable KATOTTG validation
    roles:
      enabled: true        # Enable roles validation
    customAttributes:
      enabled: true        # Enable custom attributes validation
```

#### Validation Configuration Structure:

```yaml
validation:
  fields:                                  # CSV field validators
    - name: pin
      required: true
      pattern: "^\\d{7}$"
      patternErrorMessage: "PIN must be 7 digits"
      presenceErrorMessage: "User does not contain PIN"
    
    - name: voen
      required: false
      pattern: "^\\d{10}$"
      patternErrorMessage: "VOEN must be 10 digits"

  defaultValidators:                       # Default validators
    katottg:
      enabled: false
    roles:
      enabled: true
    customAttributes:
      enabled: true

  userMapping:                             # Username construction
    usernameFields:
      - pin
      - voen
    fullNameField: ""
```

#### When Validation Fails:

If validation fails, the application will:
1. Log the validation errors with user sequence number and error messages
2. Skip the invalid user (if batch mode) or retry individually
3. Send error details to audit logs via Kafka
4. Continue processing remaining users

### Usage

#### Prerequisites:

* Kafka is configured and running.
* Vault is configured and running.
* Ceph is configured and running.
* Postgres database is configured and running;
* Keycloak is configured and running;

#### Run application:

* `--id=<cephId> --USER_ACCESS_TOKEN=<user_access_token> --REQUEST_ID=<request_id>`

### Local development

Run spring boot application using 'local' profile:

* `mvn spring-boot:run -Drun.profiles=local` OR using appropriate functions of your IDE;
* `application-local.yml` - configuration file for local profile.

### Test execution

* Tests could be run via maven command:
    * `mvn verify -P test` OR using appropriate functions of your IDE.

### License

The ddm-bpm is Open Source software released under
the [Apache 2.0 license](https://www.apache.org/licenses/LICENSE-2.0).
