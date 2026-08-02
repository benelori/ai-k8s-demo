---
name: java-testing
description: Use for designing and implementing Java tests for services, JSON file access, Spring web endpoints, configuration, and container-facing behavior.
compatibility: Use the test framework already declared by the project.
metadata:
  source: Official Java and Spring testing documentation
  role: verification
---

# Java Testing

Test behavior at the lowest practical level, then add focused web tests for
the public HTTP contract.

## Minimum Coverage

- A valid JSON file is returned by `GET /api/read-file`.
- A missing or unreadable file produces the documented error response.
- Invalid JSON is handled without leaking implementation details.
- The configured file path is used rather than a developer-local default.

## Test Strategy

- Unit-test the file-reading service with temporary files or injected test
  fixtures.
- Use Spring web-layer tests for controller status codes, content types, and
  response bodies.
- Use a full application test only when configuration or integration behavior
  cannot be verified at a smaller scope.
- Keep tests deterministic and independent of a Kubernetes cluster.
