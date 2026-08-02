---
name: k8s-gateway
description: Use when creating or reviewing Gateway API resources, GatewayClasses, Gateways, and HTTPRoutes for external HTTP traffic.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Gateway API

A Gateway represents traffic-handling infrastructure that exposes services to
clients and can accept, filter, balance, or split traffic. The Gateway API is a
specification with multiple implementations. An HTTPRoute defines HTTP routing
rules associated with a Gateway and a backend Service.

For this repository, the Gateway implementation is Envoy-like and the
HTTPRoute exposes the `/api` entrypoint to the Java Service.

## Repository template

Use [`resources/gateway.yaml`](resources/gateway.yaml) as the starting
template when generating GatewayClass, Gateway, and HTTPRoute manifests for
this repository. Replace every `<...>` placeholder and keep the Gateway API
version and Envoy Gateway controller assumptions explicit.

## Sources

- [Boot.dev Gateway](https://www.boot.dev/lessons/5ae8de92-2736-47d9-a52b-b8f418ad4b3a)
