---
name: k8s-deployments
description: Use when creating or reviewing Kubernetes Deployments that manage replicated application Pods.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Deployments

A Deployment describes the desired state for a replicated application workload.
It manages the Pods running an application and can maintain a requested number
of replicas as Pods are created, replaced, or removed.

For this repository, the HTTP service should select the two Java Pods managed by
the application Deployment.

## Repository template

Use [`resources/api-deployment.yaml`](resources/api-deployment.yaml) as the
starting template. The initial application replica count is two, and the
runtime UID must remain compatible with the image.

## Sources

- [Boot.dev Deployments](https://www.boot.dev/lessons/9aa64616-7dbc-4bdc-bd69-47f19e9edf98)
