# user-publisher

## Overview

This Java 21 and Spring Boot 4.1.x Maven application runs as a Kubernetes Job to
import users from CSV into Keycloak. It reads the CSV from Ceph, decrypts it
through Vault, validates the records, skips duplicates, and sends audit events
through Kafka. The application runs without a web server.

## Build and test

- Run `mvn clean verify` from this repository.
- Unit tests are under `src/test/java`. Integration test sources are under `src/it/java`.

The entry point is `UserPublisherApplication`. Job configuration lives under
`deploy-templates`. See the [README](README.md) for the import workflow,
validator configuration, and required services.
