# user-publisher

![Version: 0.1.0](https://img.shields.io/badge/Version-0.1.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.7.0.4](https://img.shields.io/badge/AppVersion-1.7.0.4-informational?style=flat-square)

A Helm chart for Kubernetes

**Homepage:** <https://github.com/epam/dsdp-lib-user-publisher>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| DEV Team |  |  |

## Source Code

* <https://github.com/epam/dsdp-lib-user-publisher>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| audit.kafka.schemaRegistryUrl | string | `""` |  |
| clusterName | string | `""` |  |
| fullnameOverride | string | `""` |  |
| global.imagePullSecrets | list | `[]` |  |
| image.pullPolicy | string | `"IfNotPresent"` |  |
| image.repository | string | `"user-publisher"` |  |
| image.tag | string | `"latest"` |  |
| kafka.bootstrapServers | string | `""` |  |
| kafka.schemaRegistrySecretName | string | `""` |  |
| kafka.ssl.enabled | bool | `true` |  |
| keycloak.importUsersJobClient.clientName | string | `"import-users-job"` |  |
| keycloak.importUsersJobClient.secretName | string | `"keycloak-client-import-users-job-realm-officer-secret"` |  |
| keycloak.realms.officer | string | `"officer-portal"` |  |
| keycloak.url | string | `""` |  |
| nameOverride | string | `""` |  |
| portals.officer.individualAccessEnabled | bool | `false` |  |
| s3.certificateAuthority.private | bool | `false` |  |
| s3.certificateAuthority.secret.key | string | `""` |  |
| s3.certificateAuthority.secret.mountPath | string | `"/certs/s3"` |  |
| s3.certificateAuthority.secret.name | string | `""` |  |
| s3.url | string | `""` |  |
| s3.userImportArchiveBucket.name | string | `"user-import-archive"` |  |
| s3.userImportArchiveBucket.nameOverride | string | `""` |  |
| s3.userImportArchiveBucket.secretName | string | `"user-import-archive"` |  |
| s3.userImportBucket.name | string | `"user-import"` |  |
| s3.userImportBucket.nameOverride | string | `""` |  |
| s3.userImportBucket.secretName | string | `"user-import"` |  |
| serviceAccount.annotations | object | `{}` |  |
| serviceAccount.create | bool | `true` |  |
| serviceAccount.name | string | `"user-publisher"` |  |
| userAccessToken.key | string | `"userAccessToken"` |  |
| userAccessToken.secretName | string | `"user-import-access-token"` |  |
| userPublisher.batchSize | int | `10` |  |
| userPublisher.jobName | string | `"publish-users-job"` |  |
| validation.defaultValidators.customAttributes.enabled | bool | `false` |  |
| validation.defaultValidators.katottg.enabled | bool | `false` |  |
| validation.defaultValidators.roles.enabled | bool | `false` |  |
| validation.fields | list | `[]` |  |
| validation.userMapping.usernameFields | list | `[]` |  |
| vault.certificateAuthority.private | bool | `false` |  |
| vault.certificateAuthority.secret.key | string | `""` |  |
| vault.certificateAuthority.secret.mountPath | string | `"/certs/vault"` |  |
| vault.certificateAuthority.secret.name | string | `""` |  |
| vault.decryptionKey | string | `"registry-regulation-management-encryption-key"` |  |
| vault.decryptionRole | string | `"user-publisher-job-decryption-only-role"` |  |
| vault.kubernetesPath | string | `"kubernetes"` |  |
| vault.namespace | string | `""` |  |
| vault.transitPath | string | `"transit"` |  |
| vault.url | string | `""` |  |