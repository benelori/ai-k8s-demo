---
name: k8s-services
description: Use when creating or reviewing Kubernetes Services that provide stable endpoints and route traffic to Pods.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Services

A Service provides a stable endpoint for a group of Pods and load-balances
traffic across matching Pods. The endpoint remains available even when an
individual Pod is destroyed and recreated.

For this repository, the HTTP Service should select the two Java application
Pods and forward traffic to the port on which the app listens.

## Repository template

Use [`resources/api-service.yaml`](resources/api-service.yaml) as the starting
template. Its selector must exactly match the application Pod labels.

## Sources

- [Boot.dev Services](https://www.boot.dev/lessons/878c09be-806b-4a32-bdde-efedc0f21fde)
