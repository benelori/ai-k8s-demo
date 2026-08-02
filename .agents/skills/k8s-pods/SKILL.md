---
name: k8s-pods
description: Use when creating or reviewing Kubernetes Pods and their relationship to containers and deployable application units.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Pods

A Pod is the smallest and simplest unit in the Kubernetes object model that a
user creates or deploys. It represents one or more running containers. A Pod
wraps the container and provides the Kubernetes abstraction for managing the
container and the resources it needs.

For this repository, the Java application runs in Pods created by a
Deployment. Treat Pods as replaceable runtime units rather than permanent
machines or durable storage.

## Repository template

Pod behavior is declared in the Deployment template; use
[`../k8s-deployments/resources/api-deployment.yaml`](../k8s-deployments/resources/api-deployment.yaml)
when generating application Pods rather than creating standalone Pods.

## Sources

- [Boot.dev Pods](https://www.boot.dev/lessons/02957d87-58be-4fb5-b2b2-768170ed7860)
