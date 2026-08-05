# Kubernetes basics: interview summary

This is a short operational overview for a backend developer. A **Pod** is
replaceable, and controllers plus Services provide the reliability that an
individual Pod does not. The examples below are from this repository's
manifests.

## What Kubernetes does first

Kubernetes manages applications across a **cluster**: a set of worker
machines, called **Nodes**, where containers can run. You describe the desired
state, such as “run two copies of this application,” and Kubernetes works to
make the cluster match it.

The **Kubernetes scheduler** is the control-plane component that chooses which
Node should run each newly created workload. It considers available CPU and
memory, resource requests, placement rules, and other constraints. In this
context, **scheduling** simply means assigning work to a suitable Node; it does
not mean scheduling a future time. Kubernetes is therefore an orchestrator,
not only a scheduler: controllers create and replace workloads, while the
scheduler places them.

## kubectl

**What is `kubectl`?** `kubectl` is the command-line client for Kubernetes. It
uses the Kubernetes API to inspect resources, apply manifests, and request
operations such as scaling or rolling back a Deployment. It does not run the
workloads itself; the Kubernetes control plane receives and reconciles those
requests.

The basic interaction looks like this:

```text
┌──────────────┐     Kubernetes API      ┌─────────────────────┐
│   kubectl    │ ──────────────────────> │   Control plane     │
│  (your CLI)  │ <────────────────────── │  (API + controllers)│
└──────────────┘                         └─────────┬───────────┘
                                                   │ schedules and manages
                                                   v
                                           ┌─────────────────────┐
                                           │ Worker Nodes        │
                                           │  └── Pods/containers│
                                           └─────────────────────┘
```

The command uses the current **context** from the local kubeconfig to choose a
cluster and identity. Always check the context and namespace before operating
on a real cluster:

```sh
kubectl config current-context
kubectl get pods -n file-api
kubectl apply -f k8s/manifests/ -n file-api
```

`kubectl` is commonly shortened to `k`; the two commands are equivalent only
when a shell alias has been configured.

## Pods

**What is a container?** A container is an isolated application environment,
usually centered around one main process and packaged with its runtime
dependencies. It is lighter than a virtual machine because containers share
the host operating system kernel. Kubernetes runs containers, but schedules
and manages them through Pods. A container can technically start child
processes, but the usual operational model is one main process per container.

**What is a Pod?** The smallest Kubernetes scheduling unit: one or more tightly
coupled containers that share networking and volumes. Therefore, it is not
precise to say that a Pod runs a single process: a Pod can run multiple
containers, and each container normally has its own main process. In the usual
case, a Pod contains one application container. Usually, do not create
application Pods directly; let a Deployment create and replace them.

The relationship looks like this:

```text
Kubernetes cluster
└── Node (worker machine chosen by the scheduler)
    └── Pod (smallest scheduling unit)
        ├── Container: application process and its dependencies
        ├── Shared network: one Pod IP and localhost between containers
        └── Shared volumes: files mounted for the Pod's containers
```

Most applications use one container per Pod. Multiple containers are useful
when they must share the same network and volumes and should be managed as one
unit, such as an application plus a closely coupled helper.

- Example: the Pod template is in [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L13-L38).
- Sources: [Kubernetes containers](https://kubernetes.io/docs/concepts/containers/),
  [Kubernetes Pods](https://kubernetes.io/docs/concepts/workloads/pods/),
  [Boot.dev Pods](https://www.boot.dev/lessons/02957d87-58be-4fb5-b2b2-768170ed7860)

## Deployments

**What does a Deployment do?** It declares the desired state for a replicated
application and manages ReplicaSets and Pods to reach it. This API Deployment
requests two replicas (`spec.replicas: 2`).

**How does a rolling update work?** Changing the Pod template (for example, the
image) creates a new ReplicaSet. Kubernetes gradually starts new Pods and
removes old ones, subject to rollout strategy limits, so the application can
remain available. Check progress with
`kubectl rollout status deployment/file-api -n file-api`; undo with
`kubectl rollout undo deployment/file-api -n file-api` when appropriate.

- Example: [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L1-L38).
- Sources: [Kubernetes Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/),
  [Boot.dev Deployments](https://www.boot.dev/lessons/9aa64616-7dbc-4bdc-bd69-47f19e9edf98)


## Services

**Why use a Service?** A Service gives a stable virtual endpoint and sends
traffic to matching, ready Pods. It decouples clients from changing Pod IPs.
The `ClusterIP` Service below selects Pods with the
`app.kubernetes.io/name: file-api` label and forwards port 8080 to the named
container port `http`.

**What is a selector?** A selector is a label-based query. Kubernetes compares
the labels on objects against the selector: a Deployment selector identifies
the Pods it owns, while a Service selector identifies the Pods that should
receive its traffic. The Deployment's selector and Pod-template labels must
match; the Service selector must match those same Pod labels.

For example, these Pods have the label `app.kubernetes.io/name=file-api`:

```text
$ kubectl get pods -n file-api --show-labels
NAME                        READY   STATUS    RESTARTS   AGE    LABELS
file-api-56b8969598-hthm6   1/1     Running   0          3d5h   app.kubernetes.io/name=file-api,pod-template-hash=56b8969598
file-api-56b8969598-zv25z   1/1     Running   0          3d5h   app.kubernetes.io/name=file-api,pod-template-hash=56b8969598
```

The Service manifest contains this selector:

```yaml
selector:
  app.kubernetes.io/name: file-api
```

The equivalent query asks Kubernetes to return only Pods with that label:

```text
$ kubectl get pods -n file-api -l app.kubernetes.io/name=file-api
NAME                        READY   STATUS    RESTARTS   AGE
file-api-56b8969598-hthm6   1/1     Running   0          3d5h
file-api-56b8969598-zv25z   1/1     Running   0          3d5h
```

The `-l` option means “filter by label.” If a Pod does not have the matching
label, this Service will not route traffic to it.

- Example: [`api-service.yaml`](../k8s/manifests/api-service.yaml#L1-L15).
- Sources: [Kubernetes Services](https://kubernetes.io/docs/concepts/services-networking/service/),
  [Boot.dev Services](https://www.boot.dev/lessons/878c09be-806b-4a32-bdde-efedc0f21fde)

## Ingress and Gateway API

**What is an Ingress?** An Ingress describes HTTP(S) routing from outside the
cluster to Services, but it requires an Ingress controller. The Ingress API is
stable, though the Kubernetes project recommends Gateway API for newer designs.

**What does this repository use?** It uses Gateway API instead: a
`GatewayClass` identifies the Envoy Gateway implementation, a `Gateway` opens
an HTTP listener, and an `HTTPRoute` sends `/api` to `api-service`. This requires
Gateway API `v1` CRDs and an installed, compatible Envoy Gateway controller;
the YAML alone does not install that implementation.

- Example: [`gateway.yaml`](../k8s/manifests/gateway.yaml#L1-L38).
- Sources: [Kubernetes Ingress](https://kubernetes.io/docs/concepts/services-networking/ingress/),
  [Kubernetes Gateway API](https://kubernetes.io/docs/concepts/services-networking/gateway/),
  [Boot.dev Gateway](https://www.boot.dev/lessons/5ae8de92-2736-47d9-a52b-b8f418ad4b3a)

## ConfigMaps

**What is a ConfigMap?** Non-secret configuration stored separately from the
image. It can be injected as environment variables or mounted files. Here it
sets `JSON_FILE_PATH` to `/data/data.json`, so the same image can run with
different configuration.

- Example: [`api-configmap.yaml`](../k8s/manifests/api-configmap.yaml#L1-L7),
  consumed by [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L28-L30).
- Sources: [Kubernetes ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/),
  [Boot.dev Config Maps](https://www.boot.dev/lessons/9eb61c75-e1c4-4e1c-9d57-984575974e0d)

## Secrets

**What is a Secret?** A Kubernetes object intended for small sensitive values
such as tokens, passwords, and TLS material. It is not automatically secure:
use least-privilege RBAC, encryption at rest, and an external secret manager
when appropriate. Do not put credentials in Git or a ConfigMap.

There is no Secret manifest in this example because the application currently
has no declared secret input. If one is needed, reference it from the
Deployment with `env[].valueFrom.secretKeyRef` or a volume, and provide it
through a secure deployment process.

- Example status: [manifest directory](../k8s/manifests/).
- Source: [Kubernetes Secrets](https://kubernetes.io/docs/concepts/configuration/secret/)

## Namespaces

**Why use namespaces?** They scope and organize namespaced resources and are a
boundary for policies, quotas, and RBAC (not a complete security boundary by
themselves). Names must be paired with the intended namespace in commands.
This repository keeps the API in `file-api` and the frontend in
`file-frontend`.

- Examples: [`namespace.yaml`](../k8s/manifests/namespace.yaml#L1-L2),
  [`frontend-namespace.yaml`](../k8s/manifests/frontend-namespace.yaml#L1-L2).
- Sources: [Kubernetes Namespaces](https://kubernetes.io/docs/concepts/overview/working-with-objects/namespaces/),
  [Boot.dev Namespaces](https://www.boot.dev/lessons/e82c89b8-0f72-4a61-8934-10040bbe4438)

## Scaling

**How do I scale?** Horizontal application scaling changes the number of
identical Pod replicas: `kubectl scale deployment/file-api --replicas=3 -n
file-api`. A Deployment then creates or removes Pods, and the Service balances
traffic across them. Scaling also requires enough Node capacity; inspect it
with `kubectl get nodes` and `kubectl describe nodes`.

- Example: [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L8-L12).
- Sources: [Kubernetes scaling](https://kubernetes.io/docs/concepts/cluster-administration/cluster-management/),
  [Boot.dev Scaling](https://www.boot.dev/lessons/00800baa-5763-4ca3-bc25-78fceb4e919a),
  [Boot.dev Nodes](https://www.boot.dev/lessons/4b55347f-d1a4-4da1-b70e-184babd76750)

## Health checks

**What are probes?** A `readinessProbe` answers “should this Pod receive
traffic?”; a failing readiness probe removes it from Service endpoints without
necessarily restarting it. A `livenessProbe` answers “should this container be
restarted?”; a `startupProbe` gives slow-starting applications time to boot
before liveness checking begins. Probes should test real, useful behavior and
have sensible delays and timeouts.

This Deployment currently defines **no probes**, so Kubernetes cannot detect a
hung Java process through health checks. Add endpoint-appropriate probes after
the application exposes a health endpoint; then observe results with
`kubectl describe pod <pod> -n file-api` and
`kubectl get endpointslice -n file-api`.

- Related example: [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L21-L34).
- Source: [Kubernetes probe configuration](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/)

## PersistentVolumeClaims (PVCs)

**What is a PersistentVolume (PV)?** A PersistentVolume is a cluster storage
resource made available to Kubernetes. It represents storage with a defined
capacity, access mode, and implementation, independently of a particular Pod.
Because a Pod's local filesystem is ephemeral, a PV can preserve files when a
Pod is replaced. The actual durability and portability depend on the storage
implementation behind the PV.

Think of a PV as storage that Kubernetes can lend to an application. Depending
on the cluster, it might be:

- a folder on a worker machine's hard disk or SSD;
- a network filesystem shared by multiple machines;
- a cloud provider's block disk, similar to an attached virtual hard drive; or
- an object-storage-backed or vendor-specific storage system exposed through a
  Kubernetes storage driver.

The PV is the Kubernetes description of that storage, not necessarily the
physical disk itself. For example, this repository's PV describes the folder
`/mnt/data/file-api` inside a Minikube worker machine.

**Why are both a PV and a PVC needed?** They separate two different concerns:

- The **PV** describes storage that the cluster can provide: its size, access
  mode, lifecycle policy, and storage implementation.
- The **PVC** describes what an application needs: for example, “give me 1Mi of
  storage that I can mount.”

This is useful because the application and the infrastructure can be managed
independently. A developer puts a PVC in the application's manifests without
needing to know whether the storage is a local folder, network filesystem, or
cloud disk. An operator can provide or replace the underlying PV without
changing the Pod. Kubernetes binds a PVC to a compatible PV, so the claim is
the application's portable request and the volume is the cluster's supply.

**What is a PVC?** A PersistentVolumeClaim is a workload's request for
storage. It asks for properties such as capacity and access mode without
coupling the application directly to a particular disk or machine. Kubernetes
binds the claim to a matching **PersistentVolume (PV)**, and a Pod mounts the
claim as a volume.

The distinction is:

```text
PVC: "I need 1Mi of ReadWriteOnce storage"
                 │ binds to
                 v
PV:  "I provide 1Mi at this storage location"
                 │ mounted by
                 v
Pod: mounts the claim at /data
```

In this repository, [`api-persistent-volume.yaml`](../k8s/manifests/api-persistent-volume.yaml#L1-L28)
defines both the PV and the `api-data` PVC. The Deployment consumes that PVC
and mounts it at `/data`, so the application can read `/data/data.json`:
[`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L31-L38).

The included PV uses `hostPath`, which is suitable for the documented
Minikube/local-cluster exercise but is not portable production storage. A
production cluster should use its storage provider's supported CSI-backed
StorageClass or another deliberately managed storage implementation.

- Sources: [Kubernetes Persistent Volumes](https://kubernetes.io/docs/concepts/storage/persistent-volumes/),
  [Boot.dev Storage in Kubernetes](https://www.boot.dev/lessons/f9b0320a-b9ab-4b91-81ce-b4c855b9ccff)

## Jobs

**What is a Job?** A Job is a Kubernetes controller for a finite task. It
creates one or more Pods and tracks them until the required number complete
successfully. Unlike a Deployment, which keeps long-running application Pods
available, a Job is expected to finish, such as importing data, generating a
report, or running a database migration.

```text
Job: "complete this task once"
             │ creates
             v
       Pod runs command
             │
       ┌─────┴─────┐
       v           v
   Succeeded     Failed ──> Job may retry the Pod
```

Use `completions` when several successful runs are required and `parallelism`
when multiple Pods may work at the same time. A Job's Pod is not automatically
restarted forever after success; inspect completion and failures explicitly.
For scheduled recurring work, use a **CronJob**, which creates Jobs according
to a schedule.

There is no Job manifest in this repository. The API workload is a long-running
HTTP server, so it correctly uses a Deployment instead:
[`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L1-L12).

- Source: [Kubernetes Jobs](https://kubernetes.io/docs/concepts/workloads/controllers/job/)

## Useful first checks

```sh
kubectl get pods,deployments,services -n file-api
kubectl describe deployment/file-api -n file-api
kubectl get events -n file-api --sort-by=.lastTimestamp
kubectl rollout status deployment/file-api -n file-api
```

For this repository, storage is also part of the request path: the Deployment
mounts the PVC at `/data`, where the application expects `/data/data.json`.
The included `hostPath` PV is explicitly Minikube/local-cluster specific, not
a portable production storage design: [`api-persistent-volume.yaml`](../k8s/manifests/api-persistent-volume.yaml#L1-L28).
