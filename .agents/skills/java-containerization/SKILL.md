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

- Build from the project artifact produced by the declared build tool.
- Keep the HTTP port configurable and document its default.
- Supply the JSON file location through environment-backed application
  configuration.
- Ensure the application can read the mounted file without requiring root.
- Prefer a non-root runtime user when supported by the selected base image.
- Do not put credentials or environment-specific data in the image.

## Verification

1. Build the image from `api/` using the documented command.
2. Run it with a temporary JSON file and the configured file path.
3. Call `GET /api/read-file` and verify the response.
4. Confirm the container process can read the file as its runtime user.
5. Document image build, run, port, and configuration commands.
