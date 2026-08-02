---
name: k8s-configmaps
description: Use when storing and supplying non-secret application configuration with Kubernetes ConfigMaps.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes ConfigMaps

A ConfigMap stores non-secret configuration separately from a container image.
This decoupling allows configuration values to change without rebuilding the
image.

For this repository, a ConfigMap can provide values such as the application
port or `JSON_FILE_PATH`. Sensitive values do not belong in a ConfigMap.

## Repository template

Use [`resources/api-configmap.yaml`](resources/api-configmap.yaml) as the
starting template for application configuration manifests.

## Sources

- [Boot.dev Config Maps](https://www.boot.dev/lessons/9eb61c75-e1c4-4e1c-9d57-984575974e0d)
