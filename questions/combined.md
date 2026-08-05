# Combined Kubernetes interview questions

## What's the difference between a Pod, a Service, and a Deployment?

They operate at different layers and answer different operational questions:

```text
     manages desired replicas and updates
┌────────────────────────────────────────┐
│ Deployment: "keep 2 Pods running"      │
└────────────────────┬───────────────────┘
                     │ creates/replaces
                     v
┌────────────────────────────────────────┐
│ Pods: the actual running application   │
│ ┌──────────────┐    ┌──────────────┐   │
│ │ Pod          │    │ Pod          │   │
│ │ └─container  │    │ └─container  │   │
│ └──────────────┘    └──────────────┘   │
└────────────────────┬───────────────────┘
                     │ labels matched by
                     │ selector
┌────────────────────v───────────────────┐
│ Service: stable endpoint and routing   │
│              traffic to ready Pods     │
└────────────────────────────────────────┘
```

| Resource | Main question | Lifetime and responsibility | Network role |
| --- | --- | --- | --- |
| **Pod** | “Where are these containerized processes running together?” | A temporary, replaceable execution unit. It can run one or more containers on one Node, but does not maintain replicas or replace itself. | Has a Pod IP, but that IP can change when the Pod is recreated. |
| **Deployment** | “How many copies should be running, and how should versions change?” | A controller that maintains the desired number of Pods and manages rollouts and rollbacks. | Does not provide a stable endpoint for clients. |
| **Service** | “How can clients reliably reach the current Pods?” | A stable virtual endpoint that remains while Pods come and go. It does not create or update Pods. | Uses a [selector](basics.md#services) to find matching Pod labels and load-balance traffic to them. |

In short: **a Pod runs one or more containerized processes, a Deployment manages the Pods, and a
Service finds and exposes the right Pods**. A Deployment and a Service are not
parent and child resources: they are connected through Pod labels and
selectors. The Deployment keeps matching Pods running; the Service routes to
those Pods.

The Deployment and Service are connected by labels and selectors. In this
example, the Deployment puts `app.kubernetes.io/name: file-api` on each Pod;
the Deployment selector and the Service selector use that same label. If the
labels and selectors do not match, the Service has no backend endpoints.

For the repository's API, [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml)
runs two Java Pod replicas, while [`api-service.yaml`](../k8s/manifests/api-service.yaml)
routes port 8080 to those Pods. External `/api` traffic is then routed to the
Service by the Gateway in [`gateway.yaml`](../k8s/manifests/gateway.yaml).

### Related answers

- [Pods](basics.md#pods)
- [Deployments](basics.md#deployments)
- [Services](basics.md#services)

## Can a container have multiple Pods, and can a Pod run multiple containers?

- **Can one container belong to multiple Pods? No.** A running container is
  created inside exactly one Pod. If the same application needs multiple
  instances, Kubernetes creates multiple Pods, each with its own container
  instance. The container image can be reused, but the running container is
  not shared between Pods.
- **Can one Pod run multiple containers? Yes.** Containers in the same Pod
  share the Pod's network namespace and can share mounted volumes, so they can
  communicate over `localhost` and be managed as one unit. This is useful for
  a tightly coupled helper or sidecar, but unrelated applications should
  normally run in separate Pods.

For the usual one-container-per-Pod application, a Deployment with three
replicas means three Pods and three container instances—not one container
shared by three Pods. See the [container and Pod explanation](basics.md#pods)
and the [Pod diagram](basics.md#pods).
