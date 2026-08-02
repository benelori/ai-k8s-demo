---
name: spring-html-testing
description: Use for testing Spring Boot applications that render server-side HTML, including MVC view resolution, template content, static assets, and error pages.
compatibility: Use the test framework and Spring Boot version declared by the project.
metadata:
  source: Spring MVC testing and Spring Boot testing reference documentation
  role: html-verification
---

# Spring HTML Testing

Test server-rendered HTML at the web boundary while keeping service behavior
covered at the lowest practical level.

## Minimum Coverage

- A successful page request returns HTTP 200 and `text/html`.
- The response contains the expected page title and primary user-visible
  content.
- Dynamic model data is rendered into the correct HTML elements.
- Static assets or links used by the page resolve as expected.
- Missing, invalid, or otherwise failed backend data produces a safe,
  user-facing error state rather than a stack trace.

## Test Strategy

- Use `@WebMvcTest` or standalone `MockMvc` tests for controller mappings,
  status codes, content types, view names, and rendered content.
- Mock service dependencies at the MVC boundary; unit-test services separately.
- Use full application tests only when template-engine configuration, resource
  packaging, or application configuration cannot be verified at a smaller scope.
- Assert stable semantic content rather than brittle whitespace or generated
  markup details.
- Keep tests deterministic and independent of a Kubernetes cluster or external
  browser service.
