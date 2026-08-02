---
name: spring-boot
description: Use for creating or modifying the Spring Boot application, configuration, lifecycle, dependency management, health behavior, and production-ready runtime settings.
compatibility: Spring Boot version declared by api/pom.xml or api/build.gradle.
metadata:
  source: Spring Boot reference documentation
  role: framework-foundation
---

# Spring Boot

Use the Spring Boot version declared by the project and consult the matching
official reference documentation when behavior is version-sensitive.

## Workflow

1. Inspect `api/pom.xml` or `api/build.gradle` before adding dependencies.
2. Use Spring Boot starters and auto-configuration where they fit the feature.
3. Keep application configuration externalized through properties, YAML, or
   environment-backed configuration.
4. Keep startup and runtime behavior observable through logs and health checks.
5. Avoid speculative framework upgrades or unrelated auto-configuration.

## Application Contract

The service must support the `/api/read-file` endpoint and a configurable JSON
file location. Configuration must not depend on a developer's local path.

## Verification

- Start the application using the documented build command.
- Verify the configured HTTP port.
- Exercise the endpoint with a representative JSON file.
- Run unit and integration tests available in the project.
