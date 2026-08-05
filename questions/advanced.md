# Advanced Kubernetes interview questions

## What is the difference between liveness, readiness, and startup probes?

These are health checks configured for a **container** in a Pod. They can use a
command, an HTTP request, or a TCP connection.

**What is the kubelet?** The kubelet is the Kubernetes agent that runs on each
worker Node. It receives the desired Pod configuration from the control plane,
works with the container runtime to keep the Pod's containers running, and
reports their status back to Kubernetes. The kubelet runs the configured
probes; it is not the application and it is not the cluster scheduler.

```text
┌────────────────────┐
│ Kubernetes control  │
│ plane               │
│ desired Pod state   │
└─────────┬──────────┘
          │ Pod specification and status
          v
┌──────────────────────────────────────┐
│ Worker Node                          │
│  ┌──────────────┐   ┌──────────────┐ │
│  │ kubelet      │──>│ container    │ │
│  │ runs probes  │   │ runtime      │ │
│  │ reports state│   └──────┬───────┘ │
│  └──────────────┘          │         │
│                            v         │
│                    ┌──────────────┐ │
│                    │ Pod/container │ │
│                    │ application   │ │
│                    └──────────────┘ │
└──────────────────────────────────────┘
```

- **Liveness probe:** “Is this container still healthy enough to keep running?”
  If it fails repeatedly, the kubelet restarts the container. Use it to recover
  from deadlocks or processes that are running but no longer useful.
- **Readiness probe:** “Can this Pod receive traffic right now?” If it fails,
  Kubernetes removes the Pod from the ready backends advertised through the
  Service's EndpointSlices. The container is not restarted. Use it while the
  application is warming up, overloaded, or temporarily unable to serve.
- **Startup probe:** “Has this container finished its initial startup?” While a
  startup probe is configured and has not succeeded, Kubernetes does not run
  the liveness or readiness probes. This protects slow-starting applications
  from being restarted or marked unready too early. Once it succeeds, the
  normal liveness and readiness checks take over.

```text
Container starts
      │
      v
Startup probe ── fails ──> keep waiting; do not run liveness/readiness yet
      │ succeeds
      ├──> Liveness probe ── fails repeatedly ──> restart container
      └──> Readiness probe ── fails ──> stop sending Service traffic
```

Choose probe paths that represent useful application behavior, not merely that
the process has a listening socket. Configure delays, periods, timeouts, and
failure thresholds for the application's real startup and recovery behavior.
This repository's API Deployment currently has no probes, so it does not yet
automatically detect a hung Java process:
[`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml#L21-L34).

Observe probe failures with:

```sh
kubectl describe pod <pod-name> -n file-api
kubectl get endpointslice -n file-api
kubectl get events -n file-api --sort-by=.lastTimestamp
```

- Source: [Kubernetes probe configuration](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/)
- Source: [Kubernetes kubelet](https://kubernetes.io/docs/concepts/architecture/kubelet/)
- Related answer: [Health checks in the basics guide](basics.md#health-checks)

## How do you control resources such as CPU and memory?

Set resource **requests** and **limits** for each container in its Pod
specification:

```yaml
resources:
  requests:
    cpu: "250m"
    memory: "256Mi"
  limits:
    cpu: "500m"
    memory: "512Mi"
```

- A **request** is the amount Kubernetes uses when scheduling the Pod. The
  scheduler places the Pod only on a Node with enough allocatable requested
  CPU and memory.
- A **limit** is the maximum allowed usage. CPU is throttled when the limit is
  reached; a container that exceeds its memory limit is commonly terminated
  with an out-of-memory (OOM) kill.

Requests and limits are per container, so add the container values to reason
  about the Pod's total requested or limited resources. Requests also influence
  the Pod's QoS class and help prevent one workload from consuming all Node
  capacity. They do not create capacity: the cluster still needs Nodes with
  enough allocatable resources.

Inspect configured resources and placement with:

```sh
kubectl describe pod <pod-name> -n file-api
kubectl describe node <node-name>
kubectl top pod -n file-api       # requires Metrics Server
kubectl top node                  # requires Metrics Server
```

The example Deployment currently does not define resource requests or limits,
so the scheduler has no application-specific CPU or memory reservation from
this manifest. Add values based on measurements, then monitor for throttling,
OOM kills, and pending Pods. Do not copy the example numbers blindly.

- Source: [Kubernetes resource management for Pods and containers](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/)
- Related answer: [Scaling and Nodes in the basics guide](basics.md#scaling)

## Describe the process of deploying your application to Kubernetes

- Git repository with Dockerfile
- Pipelines have **access** to remote Docker registry, where they have **push permissions** to push the built image that will run in the pod
- After push, the Kubernetes manifest files are deployed (e.g. with `kubectl`, `helm` or other deployment tools). This assumes that the pipeline or the machine that deploys **has access** to the Kubernetes Control plan and it's API
- Kubernetes receives the deployment request, and tries to pull the image. If it has **access** to the Docker container registry and has **pull permissions** for the image, it will pull the image and deploy it
- Pods of `Job` kind should run database migrations through tools like e.g. `Flyway`, before normal pods of a `Deployment`
- Health checks run, pod goes through it's health lifecycle and is `Ready`

## What is the lifecycle of a Pod?

A Pod is created from a specification, scheduled to a Node, started by the
kubelet, and eventually removed or reaches a terminal state. A Pod is normally
replaceable; a Deployment creates a replacement rather than repairing a Pod
that has been deleted.

```text
Created
   │
   v
Pending ──> Running ──> Succeeded
   │           │
   │           └──────> Failed
   │
   └── scheduling, image pull, or startup is still in progress

Unknown = Kubernetes cannot currently determine the Pod's state
```

- **Pending:** Kubernetes has accepted the Pod, but it is not running yet. It
  may be waiting for scheduling, image download, volumes, or init containers.
- **Running:** The Pod has been assigned to a Node and at least one container
  has started. The containers can still be starting, restarting, or failing.
- **Succeeded:** All containers completed successfully and will not be
  restarted.
- **Failed:** All containers completed, but at least one failed.
- **Unknown:** The control plane cannot obtain reliable information about the
  Pod, often because of a communication problem with the Node.

`Ready` is not a separate Pod phase. It is a condition normally controlled by
readiness probes and indicates whether the Pod should receive Service traffic.
A Pod can be `Running` but not `Ready`; for example, while the application is
still warming up. A liveness failure normally restarts a container inside the
Pod, while a Deployment may create a new Pod if the Pod itself is lost.

Inspect the lifecycle with:

```sh
kubectl get pod <pod-name> -n file-api -o wide
kubectl describe pod <pod-name> -n file-api
kubectl get pod <pod-name> -n file-api -o jsonpath='{.status.phase}{"\n"}'
```

- Source: [Kubernetes Pod lifecycle](https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/)
- Related answers: [Pods in the basics guide](basics.md#pods),
  [Health checks](#what-is-the-difference-between-liveness-readiness-and-startup-probes)
