---
name: spring-html
description: Use for building Spring Boot applications that render server-side HTML views, including MVC controllers, templates, static assets, and view-model data.
compatibility: Spring Boot version declared by the project.
metadata:
  source: Spring MVC, Spring Boot, and Thymeleaf reference documentation
  role: server-rendered-html
---

# Spring HTML

Use Spring MVC with server-side templates for HTML responses. Keep web
controllers focused on request handling and view-model preparation, and keep
business or filesystem behavior in independently testable services.

## Application Contract

- Return HTML views with an appropriate `text/html` response content type.
- Put templates under `src/main/resources/templates/`.
- Put browser assets such as CSS, JavaScript, and images under
  `src/main/resources/static/`.
- Use the template engine selected by the project, preferably Thymeleaf for a
  conventional Spring Boot server-rendered application.
- Externalize ports, file locations, and other runtime configuration.
- Do not expose stack traces, local filesystem paths, credentials, or sensitive
  configuration in rendered pages.

## Design Rules

- Use explicit `@Controller` mappings for HTML pages; reserve `@RestController`
  for JSON or other data endpoints.
- Keep controllers thin and pass only the data required by the template.
- Prefer accessible semantic HTML, labels for form controls, useful page titles,
  and clear error states.
- Use static asset URLs compatible with the application's context path.
- Avoid introducing a JavaScript framework when server-rendered HTML satisfies
  the requirement.

## Verification

- Verify successful requests return HTTP 200 and `text/html`.
- Verify the expected page title, key content, links, forms, and error states.
- Verify templates and static assets are packaged into the application artifact.
- Test controller behavior without requiring a Kubernetes cluster.
