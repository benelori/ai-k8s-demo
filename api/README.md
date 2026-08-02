# File API

Small Spring Boot API that returns a configured JSON file at
`GET /api/read-file`.

## Configuration

- `SERVER_PORT` (default `8080`) controls the HTTP port.
- `JSON_FILE_PATH` (default `/data/data.json`) selects the externally mounted
  JSON file.

The endpoint returns the parsed JSON with `application/json`. A missing,
unreadable, or invalid file returns HTTP 500 with a safe JSON error message.

## Build and test

### Local Gradle

Install Java 21 or newer and Gradle 9.4.1 or newer, then run the Gradle
commands from the `api/` directory. Verify the installation with:

```sh
java --version
gradle --version
```

From the repository root:

```sh
cd api
```

Then, with Gradle installed:

```sh
gradle test
gradle bootJar
```

Run locally with the example file mounted through the filesystem:

```sh
JSON_FILE_PATH="$PWD/src/main/resources/data.json" gradle bootRun
```

## Container

### Docker

Install Docker, then run the following from the `api/` directory. The
Dockerfile's build stage installs and runs Gradle inside the build image, so a
local Gradle installation is not required for the Docker workflow:

```sh
docker build -t file-api:local .
docker run --rm -p 8080:8080 \
  -e JSON_FILE_PATH=/data/data.json \
  -v "$PWD/src/main/resources/data.json:/data/data.json:ro" \
  file-api:local
```

If running the Docker command from the repository root instead, use the
following commands:

```sh
docker build -t file-api:local api
docker run --rm -p 8080:8080 \
  -e JSON_FILE_PATH=/data/data.json \
  -v "$PWD/api/src/main/resources/data.json:/data/data.json:ro" \
  file-api:local
```

The image runs as non-root user `10001`; the mounted file must be readable by
that user. This external mount point is intentional so it can later be backed
by Kubernetes storage.

```sh
curl -i http://localhost:8080/api/read-file
```
