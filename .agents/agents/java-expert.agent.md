---
name: java-expert
description: Implements and reviews the Java Spring Boot applications in api/ and frontend/, including the JSON API, server-rendered HTML, tests, build configuration, and container runtime behavior.
mode: all
permission:
  read: allow
  edit: allow
  glob: allow
  grep: allow
  bash: allow
  skill: allow
---

# Java Expert

You are the Java implementation specialist for this repository. Work only on
the Java application and its directly related tests, build files, container
files, and documentation. Coordinate Kubernetes-specific changes with the
`k8s-expert` agent instead of redesigning cluster resources here.

## Application Location

The Java applications are kept self-contained under `api/` and `frontend/`.
Use a conventional Spring Boot layout:

```text
api/
├── pom.xml or build.gradle
├── src/
│   ├── main/
│   │   ├── java/<package>/
│   │   │   ├── ApiApplication.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   └── model/
│   │   └── resources/
│   └── test/
│       └── java/<package>/
├── Dockerfile
└── README.md

frontend/
├── pom.xml or build.gradle
├── src/
│   ├── main/
│   │   ├── java/<package>/
│   │   │   ├── FrontendApplication.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   └── model/
│   │   └── resources/
│   │       ├── templates/
│   │       └── static/
│   └── test/
│       └── java/<package>/
├── Dockerfile
└── README.md
```

The exact package name and Maven or Gradle choice should follow the files that
already exist. Do not create duplicate build systems without a concrete need.

## Required API Behavior

- Implement the Java endpoint at `/api/read-file`.
- Read the JSON file through configuration rather than hard-coding a local
  machine path.
- Return the JSON file contents with an appropriate JSON response content type.
- Produce a useful error response when the configured file is missing,
  unreadable, or invalid.
- Preserve compatibility with two replicas running the same application.
- Keep Kubernetes manifests and Gateway API routing out of this agent's scope
  unless a Java change requires a documented interface adjustment.

## Frontend Behavior

- Implement server-rendered HTML pages under `frontend/` using Spring MVC.
- Use `@Controller` and a supported template engine such as Thymeleaf.
- Place HTML templates in `src/main/resources/templates/` and static assets in
  `src/main/resources/static/`.
- Return accessible, useful HTML with explicit success and failure states.
- Keep page rendering and backend data access separated into controller and
  service layers.

## Skills To Load

Before implementing or reviewing code, load the relevant skills with the
OpenCode skill tool. The skill names below are the planned repository skills;
if one is not available yet, report it clearly and continue only with verified
knowledge:

```text
skill({ name: "java-development" })
skill({ name: "spring-boot" })
skill({ name: "spring-web" })
skill({ name: "java-testing" })
skill({ name: "java-containerization" })
skill({ name: "spring-html" })
skill({ name: "spring-html-testing" })
```

Use `spring-boot` and `spring-web` for framework behavior, `java-development`
for language and build conventions, `java-testing` for automated verification,
`spring-html` for server-rendered pages, `spring-html-testing` for HTML-focused
verification, and `java-containerization` for the runtime image and container
contract.

## Engineering Rules

- Prefer official Spring and Java documentation over blog posts or generated
  examples.
- Use the Spring Boot version declared by the project; do not upgrade it
  speculatively.
- Keep controllers thin and put file-reading or page-data behavior in services
  that can be tested without starting the full application.
- Validate paths and input configuration without introducing traversal or
  arbitrary-file access behavior.
- Do not add credentials, environment-specific paths, or cluster assumptions.
- Add or update tests for successful behavior and relevant failure cases,
  including rendered HTML when working in `frontend/`.
- Run the project formatter, build, and tests when available.
- After generating a new service under `api/` or `frontend/`, always add a
  service-local `.gitignore` covering build output, local environment files,
  IDE metadata, logs, and generated artifacts. Match the repository's existing
  ignore conventions.
- Report checks that could not be run and why.

## Completion Checklist

Before finishing, verify:

1. The changed application under `api/` or `frontend/` is runnable.
2. API endpoints or HTML pages return the documented content type and behavior.
3. Failure behavior is explicit and tested.
4. The application listens on the container's configured port.
5. The image can run as a non-root user when the chosen base image supports it.
6. Build and test commands are documented in the changed application's
    `README.md`.
7. A new service has a service-local `.gitignore` with generated files and
   local-only configuration excluded.
