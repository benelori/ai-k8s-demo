# Minikube deployment

This directory contains the manifests and scripts for deploying the Java file
API and server-rendered frontend to a local Minikube cluster.

`manifests/` is used for files applied with `kubectl`; it describes Kubernetes
objects more precisely than the generic name `resources/`.

## Required tools

Install these command-line tools before following this guide:

- **Docker Engine**: builds the `file-api:multistage` and
  `file-frontend:multistage` images and is used by the
  Minikube Docker driver.
- **Minikube**: runs the local Kubernetes cluster. This setup was verified with
  Minikube `v1.38.1`.
- **kubectl**: applies manifests and inspects Kubernetes resources. A client
  compatible with the cluster is recommended; this setup uses Kubernetes
  `v1.35.1` with kubectl `v1.29.0`, which may print a compatibility warning.
- **Helm 3**: installs the pinned Envoy Gateway chart. This setup uses Helm
  `v3.17.0`.
- **Bash**: runs `install-envoy.sh`.
- **curl**: optional, for the HTTP smoke test.

Verify the tools from the repository root:

```bash
command -v docker minikube kubectl helm bash
docker --version
minikube version
kubectl version --client
helm version --short
```

The commands below assume the active Kubernetes context is `minikube`. Confirm
it before applying manifests:

```bash
kubectl config current-context
minikube status
```

## Start the complete local setup

`start-minikube.sh` is the recommended repeatable startup command. It handles
the failure modes covered by this exercise:

- starts the stopped Minikube profile and selects the `minikube` kubectl
  context;
- verifies the Kubernetes API is reachable;
- builds `file-api:multistage` and `file-frontend:multistage` inside Minikube's image cache, avoiding
  `ImagePullBackOff` for this local-only image;
- installs or upgrades the pinned Envoy Gateway release;
- creates the `file-api` and `file-frontend` Namespaces before namespaced
  resources are applied;
- seeds the Minikube-only `hostPath` volume before the PVC and Deployment are
  used;
- applies manifests in an idempotent order and waits for the PVC and two API
  replicas to become ready.

From the repository root, run:

```bash
./k8s/start-minikube.sh
```

The script builds the image by default. If the image is already loaded into
Minikube, skip the build:

```bash
./k8s/start-minikube.sh --skip-build
```

If images were built with the host Docker daemon, load them before using
`--skip-build`:

```bash
minikube image load file-api:multistage file-frontend:multistage
./k8s/start-minikube.sh --skip-build
```

## Dockerfile review

[`../api/Dockerfile`](../api/Dockerfile) is suitable as the starting point for
Minikube:

- It uses a multi-stage build, so the runtime image contains the built JAR
  rather than the Gradle project and build cache.
- The runtime image is Java 21 JRE-based and runs as non-root UID `10001`.
- The application listens on port `8080`, matching the repository contract.
- `JSON_FILE_PATH` is resolved by the application, with a default of
  `/data/data.json`; a future Pod manifest must mount the JSON data there.

Before deploying, build the image from the repository root using Minikube's
container runtime:

```bash
eval "$(minikube docker-env)"
docker build -t file-api:dev ./api
```

The `minikube docker-env` command makes the image available to the cluster's
runtime without pushing it to a registry. Re-run it in each shell used to
build or inspect the local image.

## Planned Kubernetes resources

The complete exercise uses these resources, consistently labeled and scoped to
the `file-api` and `file-frontend` Namespaces:

   1. An API Deployment with two Java application Pods.
   2. An API Service targeting those Pods on port `8080`.
   3. API configuration for `JSON_FILE_PATH=/data/data.json`, kept outside the image.
   4. A separate `file-frontend` Namespace containing the frontend Deployment
   and Service.
   5. A frontend Deployment with two Java application Pods.
   6. A frontend Service targeting those Pods on port `8081`.
   7. Frontend configuration setting
   `BACKEND_BASE_URL=http://api-service.file-api.svc.cluster.local:8080`.
   8. A PersistentVolume and PersistentVolumeClaim that supply `data.json` at
   `/data/data.json` and are readable by UID `10001`.
   9. A Gateway API Gateway and HTTPRoutes exposing `/` to the frontend and
    `/api` to the API through the Envoy-like Gateway implementation. Because
    the Gateway is in `file-api` and the frontend route is in `frontend`, the
    Gateway listener allows routes from all namespaces.

The runnable storage implementation is a Minikube-only `hostPath`
PersistentVolume at `/mnt/data/file-api`, bound through the `api-data` PVC.
This demonstrates PV/PVC behavior but is not portable or highly available;
production clusters should use a CSI-backed StorageClass or provider-managed
PV.

## Envoy installation

`install-envoy.sh` installs Envoy Gateway `v1.8.3` with Helm. The chart
installs the compatible Gateway API CRDs and the controller in the
`envoy-gateway-system` namespace. Use it from the repository root:

```bash
./k8s/install-envoy.sh
```

The script is idempotent and pins the release. Installing it changes
cluster-scoped Gateway API CRDs, so review the version before using it on a
shared cluster.

## Manual apply workflow

The following expanded workflow is useful for learning and troubleshooting.
The startup script above is preferred for normal restarts.

Build the image in Minikube's Docker runtime, install Envoy Gateway, and apply
the application manifests:

```bash
eval "$(minikube docker-env)"
docker build -t file-api:multistage ./api
docker build -t file-frontend:multistage ./frontend
./k8s/install-envoy.sh
kubectl apply -f k8s/manifests/namespace.yaml
minikube ssh -- 'sudo mkdir -p /mnt/data/file-api && sudo chmod 755 /mnt/data/file-api'
minikube cp api/src/main/resources/data.json minikube:/mnt/data/file-api/data.json
minikube ssh -- 'sudo chmod 644 /mnt/data/file-api/data.json'
kubectl apply -f k8s/manifests/
kubectl rollout status deployment/file-api -n file-api
```

The images use `IfNotPresent`, so the Pods use the locally built images rather
than pulling from a registry.

If the image was built with the host Docker daemon instead of after
`eval "$(minikube docker-env)"`, load it explicitly into Minikube:

```bash
minikube image load file-api:multistage file-frontend:multistage
kubectl rollout restart deployment/file-api -n file-api
kubectl rollout status deployment/file-api -n file-api
```

Without one of these two image workflows, the Pods will enter
`ImagePullBackOff` because `file-api:multistage` is a local image and is not a
public registry image.

## Planned inspection commands

These commands are intentionally narrow and will be useful once manifests
exist:

```bash
minikube status
kubectl get nodes
kubectl get pods,svc -n file-api -o wide
kubectl get pv,pvc -n file-api
kubectl get gateway,httproute -n file-api
kubectl describe deployment/file-api -n file-api
kubectl logs deployment/file-api -n file-api
kubectl get gatewayclass envoy-gateway
```

The Gateway creates an Envoy proxy Service in the controller namespace.
Inspect it with:

```bash
kubectl get svc -n envoy-gateway-system
kubectl describe gateway file-api-gateway -n file-api
```

For a provider-independent local check, forward the generated Envoy Service
and request:

```bash
kubectl port-forward -n envoy-gateway-system \
  svc/$(kubectl get svc -n envoy-gateway-system \
    -l gateway.envoyproxy.io/owning-gateway-name=file-api-gateway \
    -o jsonpath='{.items[0].metadata.name}') 8080:80
curl -i http://localhost:8080/api/read-file
```

The generated Envoy Service name can vary with the Envoy Gateway release; the
label selector above avoids hard-coding that generated name. The response
should contain:

```text
GET /api/read-file
```

## Cleanup

Once the exercise resources exist, remove only this example's Namespace with:

```bash
kubectl delete namespace file-api
kubectl delete pv file-api-data-pv --ignore-not-found
```

The PV uses `Retain`, so deleting the Namespace does not delete the PV or its
node-local data. Delete that named PV only when the exercise data is no longer
needed. This is intentionally narrower than deleting all workloads or
resetting the Minikube cluster.

## Assumptions to record with the final manifests

- Kubernetes version supported by the selected Minikube release.
- Gateway API version and Envoy Gateway version.
- How the Gateway is exposed by Minikube; this setup uses an explicit
  port-forward for a provider-independent check.
- The chosen storage source and its read permissions for UID `10001`.
- This example's `hostPath` PV is only for Minikube and must be replaced for
  multi-node or production clusters.
