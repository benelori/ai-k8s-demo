#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
API_IMAGE="file-api:multistage"
FRONTEND_IMAGE="file-frontend:multistage"
PROFILE="minikube"
SKIP_BUILD=false

usage() {
  cat <<'EOF'
Usage: ./k8s/start-minikube.sh [--skip-build]

Starts Minikube when necessary, builds the API and frontend images in Minikube's
container runtime, installs Envoy Gateway, seeds the Minikube PV, and applies
the application manifests.

Use --skip-build when both application images have already been loaded into
the Minikube image cache.
EOF
}

for arg in "$@"; do
  case "$arg" in
    --skip-build) SKIP_BUILD=true ;;
    --help|-h) usage; exit 0 ;;
    *) printf 'unknown argument: %s\n' "$arg" >&2; usage >&2; exit 2 ;;
  esac
done

require_command() {
  command -v "$1" >/dev/null 2>&1 || {
    printf 'required command not found: %s\n' "$1" >&2
    exit 1
  }
}

for command in minikube kubectl helm docker; do
  require_command "$command"
done

cd "$ROOT_DIR"

if ! minikube status -p "$PROFILE" --output=json 2>/dev/null \
  | grep -Eq '"Host"[[:space:]]*:[[:space:]]*"Running"'; then
  printf '%s\n' 'Starting the Minikube profile...'
  minikube start -p "$PROFILE" --driver=docker
fi

kubectl config use-context "$PROFILE" >/dev/null
kubectl cluster-info >/dev/null

if [[ "$SKIP_BUILD" == false ]]; then
  printf '%s\n' 'Building the image inside Minikube...'
  eval "$(minikube docker-env -p "$PROFILE")"
  docker build -t "$API_IMAGE" ./api
  docker build -t "$FRONTEND_IMAGE" ./frontend
else
  if ! minikube image ls -p "$PROFILE" | grep -q "${API_IMAGE}" \
    || ! minikube image ls -p "$PROFILE" | grep -q "${FRONTEND_IMAGE}"; then
    printf 'both application images must be loaded in Minikube; omit --skip-build or run:\n' >&2
    printf '  minikube image load %s %s\n' "$API_IMAGE" "$FRONTEND_IMAGE" >&2
    exit 1
  fi
fi

printf '%s\n' 'Installing or updating Envoy Gateway...'
./k8s/install-envoy.sh

printf '%s\n' 'Creating the application namespace...'
kubectl apply -f k8s/manifests/namespace.yaml
kubectl apply -f k8s/manifests/frontend-namespace.yaml

printf '%s\n' 'Preparing the Minikube hostPath volume...'
minikube ssh -p "$PROFILE" -- \
  'sudo mkdir -p /mnt/data/file-api && sudo chmod 755 /mnt/data/file-api'
minikube cp -p "$PROFILE" api/src/main/resources/data.json \
  "$PROFILE:/mnt/data/file-api/data.json"
minikube ssh -p "$PROFILE" -- \
  'sudo chmod 644 /mnt/data/file-api/data.json'

printf '%s\n' 'Applying application manifests...'
kubectl apply -f k8s/manifests/

printf '%s\n' 'Waiting for the PersistentVolumeClaim...'
kubectl wait --for=jsonpath='{.status.phase}'=Bound \
  pvc/api-data -n file-api --timeout=120s

printf '%s\n' 'Waiting for the API Deployment...'
kubectl rollout status deployment/file-api -n file-api --timeout=180s

printf '%s\n' 'Waiting for the frontend Deployment...'
kubectl rollout status deployment/file-frontend -n file-frontend --timeout=180s

printf '%s\n' 'Startup completed.'
kubectl get pods,svc -n file-api
kubectl get pv,pvc -n file-api
printf '%s\n' 'Use the README port-forward command for the HTTP smoke test.'
