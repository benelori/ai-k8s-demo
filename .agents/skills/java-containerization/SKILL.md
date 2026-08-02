---
name: java-containerization
description: Use for packaging the Java application in api/ as a reproducible container, including build output, runtime configuration, ports, filesystem access, and non-root execution.
compatibility: Follow the container tooling and Java version selected by the project.
metadata:
  source: Spring Boot deployment guidance and container best practices
  role: runtime-image
---

# Java Containerization

Create the smallest understandable runtime image that matches the application
build and deployment contract.

## Runtime Contract

- Use a multi-stage Dockerfile:
  - The build stage uses the project's Gradle or Maven build tool and a JDK to
    compile the application and produce its deployable artifact.
  - The runtime stage uses a JRE-only image where practical and copies only the
    compiled artifact from the build stage.
  - Do not copy the source tree, build tool, dependency caches, or credentials
    into the runtime stage.
- Build the runtime image from the artifact produced by the build stage rather
  than requiring a pre-built artifact on the host.
- Keep the HTTP port configurable and document its default.
- Supply the JSON file location through environment-backed application
  configuration.
- Ensure the application can read the mounted file without requiring root.
- Prefer a non-root runtime user when supported by the selected base image.
- Do not put credentials or environment-specific data in the image.

## Verification

1. Build the multi-stage image from `api/` using the documented command.
2. Confirm the build stage completes the declared Gradle or Maven build and
   the runtime stage copies the resulting artifact.
3. Confirm the final image contains the runtime artifact but not the source
   tree or build tool caches.
4. Run it with a temporary JSON file and the configured file path.
5. Call `GET /api/read-file` and verify the response.
6. Confirm the container process can read the file as its runtime user.
7. Document image build, run, port, and configuration commands.
