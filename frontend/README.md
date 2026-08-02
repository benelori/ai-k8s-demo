# File frontend

Server-rendered Spring Boot application that calls the backend API at
`GET /api/read-file` and displays its `message` value in a browser.

## Configuration

- `SERVER_PORT` (default `8081`) controls the frontend HTTP port.
- `BACKEND_BASE_URL` (default `http://localhost:8080`) selects the backend
  origin. The frontend appends `/api/read-file` and does not accept a file path
  from the browser.
- `THYMELEAF_CACHE` (default `true`) controls template caching.

If the backend cannot be reached or returns invalid JSON, the page displays a
clear error state without exposing stack traces or local configuration.

## Build and test

Run from the `frontend/` directory with Java 17+ and Gradle 8.14+:

```sh
gradle test
gradle bootJar
gradle bootRun
```

To use the backend from the repository locally, start the API separately and
run:

```sh
BACKEND_BASE_URL=http://localhost:8080 gradle bootRun
```

Then open <http://localhost:8081/>.

## Container

Containers do not share `localhost`: inside the frontend container,
`localhost:8080` means the frontend container itself, not the backend
container. The recommended approach is to put both containers on a Docker
network and use the backend container name as the hostname.

Create a network and start the applications from the repository root:

```sh
docker network create file-demo

docker build -t file-api:local ./api
docker build -t file-frontend:local ./frontend

docker run --rm --name file-api --network file-demo -p 8080:8080 \
  -e JSON_FILE_PATH=/data/data.json \
  -v "$PWD/api/src/main/resources/data.json:/data/data.json:ro" \
  file-api:local

# Run this in a second terminal.
docker run --rm --name file-frontend --network file-demo -p 8081:8081 \
  -e BACKEND_BASE_URL=http://file-api:8080 \
  file-frontend:local
```

The image uses a non-root user (`10001`) and keeps the backend origin
configurable at runtime. Open <http://localhost:8081/> after both containers
are running.

For a backend running directly on the host instead, Linux Docker users should
add the host gateway explicitly:

```sh
docker run --rm --name file-frontend --add-host=host.docker.internal:host-gateway \
  --network bridge -p 8081:8081 \
  -e BACKEND_BASE_URL=http://host.docker.internal:8080 \
  file-frontend:local
```
