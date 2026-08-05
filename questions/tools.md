# Kubernetes tools: interview summary

This is a short operational overview of Helm and `kubectl`. They are related,
but they solve different problems.

## What is Helm?

**What is Helm?** Helm is a package manager for Kubernetes. It groups related
Kubernetes resources into a versioned, configurable release and installs or
updates that release through the Kubernetes API. Helm is useful when an
application has multiple manifests or needs reusable configuration for
different environments.

Helm does not replace Kubernetes or run containers. Kubernetes still creates,
schedules, and manages the resulting resources; Helm manages how those
resources are packaged and released.

```text
┌──────────────┐     renders and submits      ┌────────────────────┐
│     Helm     │ ───────────────────────────> │ Kubernetes API      │
│ chart +      │                              │ Deployments,        │
│ values       │                              │ Services, Config... │
└──────────────┘                              └────────────────────┘
```

Typical commands are:

```sh
helm install file-api ./charts/file-api -n file-api
helm upgrade file-api ./charts/file-api -n file-api
helm list -n file-api
helm uninstall file-api -n file-api
```

- Source: [Helm documentation](https://helm.sh/docs/)

## What are the differences between Helm and `kubectl`?

They both communicate with the Kubernetes API, but at different levels:

| Tool | Main purpose | Typical use |
| --- | --- | --- |
| **`kubectl`** | Directly inspect and operate on individual Kubernetes resources. | `kubectl get pods`, `kubectl describe deployment/file-api`, `kubectl apply -f manifest.yaml` |
| **Helm** | Package, configure, install, upgrade, and track a group of resources as one release. | `helm upgrade file-api ./charts/file-api -n file-api` |

In short, **`kubectl` operates Kubernetes objects directly, while Helm
manages an application's packaged release**. Helm may create a Deployment,
Service, ConfigMap, and other resources, but you can inspect those resources
afterward with `kubectl`.

For this repository, the raw manifests are operated on directly with
`kubectl`; there is currently no Helm chart. The relevant resources include
the [`api-deployment.yaml`](../k8s/manifests/api-deployment.yaml),
[`api-service.yaml`](../k8s/manifests/api-service.yaml), and
[`api-configmap.yaml`](../k8s/manifests/api-configmap.yaml) files.

- Related answer: [`kubectl` in the basics guide](basics.md#kubectl)
- Source: [kubectl overview](https://kubernetes.io/docs/reference/kubectl/)

## What is a Helm chart?

**What is a Helm chart?** A chart is a directory containing the files needed to
define, configure, and install a Kubernetes application. A chart commonly
contains:

- `Chart.yaml`: chart metadata such as its name and version.
- `values.yaml`: default configuration values that users can override.
- `templates/`: parameterized Kubernetes manifests rendered by Helm.
- `charts/`: optional dependent charts.

The chart is the package or blueprint; an installed instance is a **release**.
The same chart can produce separate releases, such as `file-api-dev` and
`file-api-prod`, with different values and namespaces.

```text
file-api-chart/
├── Chart.yaml
├── values.yaml
└── templates/
    ├── deployment.yaml
    ├── service.yaml
    └── configmap.yaml
```

Helm renders templates using values, then submits the resulting Kubernetes
objects. Use `helm template` to inspect the generated YAML before installing:

```sh
helm template file-api ./charts/file-api -n file-api
```

- Source: [Helm charts](https://helm.sh/docs/topics/charts/)
