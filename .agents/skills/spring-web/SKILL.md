---
name: spring-web
description: Use for implementing and reviewing Spring MVC HTTP endpoints, request mappings, JSON responses, status codes, and web-layer error handling.
compatibility: Spring Boot version declared by the project.
metadata:
  source: Spring Framework and Spring Boot reference documentation
  role: http-api
---

# Spring Web

Use Spring Web conventions for the HTTP API. Keep the controller focused on
HTTP concerns and delegate file access and parsing to a service.

## Endpoint Contract

- Implement `GET /api/read-file`.
- Return valid JSON with `application/json` when the configured file is valid.
- Return a suitable 4xx or 5xx response with a safe, useful error body when
  the file cannot be read or parsed.
- Do not expose local filesystem paths, stack traces, or sensitive configuration
  in responses.

## Design Rules

- Use explicit request mappings and response types.
- Keep controllers thin and services independently testable.
- Centralize predictable exception-to-response mapping.
- Do not add request parameters for file selection unless the repository
  requirements explicitly introduce a safe allowlist.
- Test both successful and failed HTTP interactions.
