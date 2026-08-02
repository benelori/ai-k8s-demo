---
name: k8s-storage
description: Use when configuring Kubernetes storage, mounted files, ephemeral filesystem behavior, or persistent application data.
metadata:
  source: Boot.dev Learn Kubernetes
  scope: introductory-concepts-only
---

# Kubernetes Storage

Container and Pod filesystems are ephemeral by default. When a Pod is deleted,
data written only to that filesystem is lost. Kubernetes storage mechanisms
provide a way to mount data into workloads and, where required, preserve data
beyond the lifetime of an individual Pod.

For this repository, storage must make the JSON file available at
`/data/data.json` and readable by the non-root Java process.

## Repository template

Use [`resources/api-persistent-volume.yaml`](resources/api-persistent-volume.yaml)
as the starting template for this repository's PersistentVolume (PV) and
PersistentVolumeClaim (PVC). The Deployment should consume the PVC rather
than referring directly to a PV. This demonstrates the normal separation:
the PV describes available storage, while the PVC is the workload's request
for storage.

The runnable Minikube example uses a `hostPath` PV backed by
`/mnt/data/file-api` inside the Minikube node. This is intentionally
Minikube-specific and is not a portable production storage design. The file
must be seeded into that node path and readable by runtime UID `10001` before
the application is expected to serve requests. Production clusters should
replace `hostPath` with their storage provider's CSI-backed StorageClass or a
carefully managed PV.

## Sources

- [Boot.dev Storage in Kubernetes](https://www.boot.dev/lessons/f9b0320a-b9ab-4b91-81ce-b4c855b9ccff)
