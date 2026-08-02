---
name: k8s-namespaces
description: Use when organizing Kubernetes resources into isolated groups with Namespaces.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Namespaces

Namespaces isolate cluster resources into groups. They are similar to
directories in that resources with the same name can exist in different
Namespaces, and resource operations can be scoped to a Namespace.

Use a Namespace when the repository needs an explicit boundary for its
application resources. Always make the target Namespace clear in manifests and
commands.

## Repository template

Use [`resources/namespace.yaml`](resources/namespace.yaml) as the starting
template for the application Namespace.

## Sources

- [Boot.dev Namespaces](https://www.boot.dev/lessons/e82c89b8-0f72-4a61-8934-10040bbe4438)
