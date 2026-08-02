---
name: k8s-nodes
description: Use when reasoning about Kubernetes worker machines, Pod placement, and cluster capacity.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Nodes

Nodes are the worker machines in a Kubernetes cluster. Kubernetes abstracts
much of the underlying infrastructure, allowing the same Kubernetes commands
to work across local and production clusters. Nodes provide the capacity on
which Pods run.

Use this concept when checking whether the cluster can place the two Java Pods
and provide the resources required by the workload.

## Repository template

Use [`resources/api-placement-notes.yaml`](resources/api-placement-notes.yaml)
as the reminder to avoid provider-specific placement settings until cluster
requirements are known.

## Sources

- [Boot.dev Nodes](https://www.boot.dev/lessons/4b55347f-d1a4-4da1-b70e-184babd76750)
