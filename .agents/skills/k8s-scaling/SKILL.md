---
name: k8s-scaling
description: Use when reasoning about Kubernetes application capacity, replica counts, or cluster resource growth.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Scaling

Scaling means adjusting application or cluster capacity to handle workload
needs. For an application, increasing the number of replicated Pods is a form
of horizontal scaling. Cluster capacity can also grow by adding worker Nodes.

For this repository, the initial HTTP Deployment requirement is two Java Pods.
Changing that count is an intentional scaling change and should be observable
through Kubernetes status commands.

## Repository template

Replica count belongs in
[`../k8s-deployments/resources/api-deployment.yaml`](../k8s-deployments/resources/api-deployment.yaml);
use its `spec.replicas` value as the scaling input.

## Sources

- [Boot.dev Top](https://www.boot.dev/lessons/00800baa-5763-4ca3-bc25-78fceb4e919a)
