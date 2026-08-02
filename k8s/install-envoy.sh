#!/usr/bin/env bash

set -euo pipefail

# Pinned to the version documented by Envoy Gateway's quickstart. The Helm
# chart installs the compatible Gateway API CRDs and the Envoy Gateway
# controller into its own namespace.
ENVOY_GATEWAY_VERSION="v1.8.3"
NAMESPACE="envoy-gateway-system"

command -v helm >/dev/null || { printf '%s\n' 'helm is required' >&2; exit 1; }
command -v kubectl >/dev/null || { printf '%s\n' 'kubectl is required' >&2; exit 1; }

helm upgrade --install eg \
  oci://docker.io/envoyproxy/gateway-helm \
  --version "${ENVOY_GATEWAY_VERSION}" \
  --namespace "${NAMESPACE}" \
  --create-namespace \
  --take-ownership

kubectl wait --timeout=5m \
  --namespace "${NAMESPACE}" \
  deployment/envoy-gateway \
  --for=condition=Available
