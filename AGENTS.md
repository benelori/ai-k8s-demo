# AI Kubernetes Demo

## Purpose

This repository is an AI-first project: code and documentation are generated with
the help of AI, and the repository itself demonstrates how AI-oriented projects
can be structured and maintained.

It has two equally important goals:

- Demonstrate an AI-first repository, including `AGENTS.md`, skills, custom
  agents, and other agent-oriented project conventions.
- Teach Kubernetes theory and practical operations to learners who are building
  their foundational understanding.

Changes should support at least one of these goals without undermining the
other. When a change serves both, favor that approach.

## Kubernetes Information Sources

Use two complementary sources when creating Kubernetes material:

- [Official Kubernetes documentation](https://kubernetes.io/docs/): the
  authoritative source for basic concepts, APIs, behavior, advanced features,
  and debugging.
- [Boot.dev Learn Kubernetes](https://www.boot.dev/lessons/85d0acd6-b0ac-4afe-a061-a7f9effc1d3c):
  the beginner-oriented progression and practical exercise source. The table
  below records the published lesson navigation starting from its first lesson.

Boot.dev content should be checked against the official documentation before it
is presented as authoritative. The lesson list is a navigation map, not a claim
that every lesson is independent or that its current order cannot change.

### Boot.dev Lesson Structure

The table follows the chapter-local order shown by Boot.dev. The numbered
chapter in the second column is Boot.dev's chapter, not a claim about the
official Kubernetes learning order.

| # | Chapter | Lesson | Boot.dev reference |
|---:|---|---|---|
| 1 | Install | Welcome to Learn Kubernetes | [Lesson](https://www.boot.dev/lessons/85d0acd6-b0ac-4afe-a061-a7f9effc1d3c) |
| 2 | Install | What Is Kubernetes? | [Lesson](https://www.boot.dev/lessons/1d05e083-2103-4f3f-a741-28a8eb21a1e4) |
| 3 | Install | Kubectl | [Lesson](https://www.boot.dev/lessons/402f9141-74ef-4933-abb1-5be6404b4b83) |
| 4 | Install | Minikube | [Lesson](https://www.boot.dev/lessons/6b0e3570-98b1-4436-bcf4-62e06b21816d) |
| 5 | Install | Deploying Synergychat | [Lesson](https://www.boot.dev/lessons/56b45923-3c78-42e7-a601-e0834206983d) |
| 6 | Install | Minikube vs. Prod | [Lesson](https://www.boot.dev/lessons/272bd3c6-97cc-4ac0-83ac-9ee445990737) |
| 7 | Pods | Pods | [Lesson](https://www.boot.dev/lessons/02957d87-58be-4fb5-b2b2-768170ed7860) |
| 8 | Pods | Ephemeral | [Lesson](https://www.boot.dev/lessons/f421b3b4-4319-4f6d-95fc-e2e6b4db0f62) |
| 9 | Pods | Unique IP Addresses | [Lesson](https://www.boot.dev/lessons/a26859b6-0a24-4cba-b15b-2c1d87041df1) |
| 10 | Deployments | Deployments | [Lesson](https://www.boot.dev/lessons/9aa64616-7dbc-4bdc-bd69-47f19e9edf98) |
| 11 | Deployments | Replica Sets | [Lesson](https://www.boot.dev/lessons/eb71ccae-0fc0-4a77-9e1e-74e4e5698031) |
| 12 | Deployments | YAML Config | [Lesson](https://www.boot.dev/lessons/3e795eca-ca37-4b36-8a3f-1e521297b885) |
| 13 | Deployments | API Service | [Lesson](https://www.boot.dev/lessons/4643aa6b-ede1-4f01-ab4c-9a05763ee0ef) |
| 14 | Deployments | Thrashing Pods | [Lesson](https://www.boot.dev/lessons/71ffd81d-6386-40cb-87a5-517ead8d3714) |
| 15 | ConfigMaps | Config Maps | [Lesson](https://www.boot.dev/lessons/9eb61c75-e1c4-4e1c-9d57-984575974e0d) |
| 16 | ConfigMaps | Applying the Config Map | [Lesson](https://www.boot.dev/lessons/505b095c-1664-46e6-b95a-c955fca396ac) |
| 17 | ConfigMaps | Config Maps Are Insecure | [Lesson](https://www.boot.dev/lessons/519e0067-6c65-4f01-ab9c-b2952b2ec86c) |
| 18 | ConfigMaps | Crawler | [Lesson](https://www.boot.dev/lessons/dbf82547-ad2c-4db6-a487-bf91708d9576) |
| 19 | Services | Services | [Lesson](https://www.boot.dev/lessons/878c09be-806b-4a32-bdde-efedc0f21fde) |
| 20 | Services | Service Types | [Lesson](https://www.boot.dev/lessons/f7a73046-0144-4369-b9c4-389c218f7c04) |
| 21 | Services | API Service | [Lesson](https://www.boot.dev/lessons/6f81378a-5e3f-4bb0-a42f-1758c818ecfa) |
| 22 | Services | Crawler Service | [Lesson](https://www.boot.dev/lessons/db04200b-2a25-4056-a282-0f1ac8a45b8b) |
| 23 | Services | Change API Service | [Lesson](https://www.boot.dev/lessons/a9288c7c-8d52-4840-8c90-695c9f570ee0) |
| 24 | Gateway | Gateway | [Lesson](https://www.boot.dev/lessons/5ae8de92-2736-47d9-a52b-b8f418ad4b3a) |
| 25 | Gateway | DNS | [Lesson](https://www.boot.dev/lessons/b6bef391-ddfd-4e08-b97a-57b7f915016f) |
| 26 | Gateway | Tunnel | [Lesson](https://www.boot.dev/lessons/640500c6-3793-478e-aa31-a520ea9875b4) |
| 27 | Gateway | Gateway Types | [Lesson](https://www.boot.dev/lessons/5769defc-9847-44de-a502-91c74ccf12e2) |
| 28 | Gateway | Chat | [Lesson](https://www.boot.dev/lessons/57951b40-b570-4ad6-8dbd-07a7c11f1e0a) |
| 29 | Storage | Storage in Kubernetes | [Lesson](https://www.boot.dev/lessons/f9b0320a-b9ab-4b91-81ce-b4c855b9ccff) |
| 30 | Storage | Ephemeral Volumes | [Lesson](https://www.boot.dev/lessons/3bcab91d-0e79-4257-8bd9-ee5001719785) |
| 31 | Storage | Containers in Pods | [Lesson](https://www.boot.dev/lessons/e5cfc37c-a3dc-46fe-856d-e2b8825d1a20) |
| 32 | Storage | Persistence | [Lesson](https://www.boot.dev/lessons/7fd2771b-ec75-4eee-9c89-0a11c22b0a36) |
| 33 | Storage | Attach Persistence | [Lesson](https://www.boot.dev/lessons/e4666980-7eb1-4a7e-add6-1814c84ca3c4) |
| 34 | Storage | Databases | [Lesson](https://www.boot.dev/lessons/ecfa662a-ac00-4d71-8524-ff9b1627c3b6) |
| 35 | Namespaces | Namespaces | [Lesson](https://www.boot.dev/lessons/e82c89b8-0f72-4a61-8934-10040bbe4438) |
| 36 | Namespaces | Moving Namespaces | [Lesson](https://www.boot.dev/lessons/65ea7b61-a3b9-4bbb-a381-f5768f72546a) |
| 37 | Namespaces | Intra-Cluster DNS | [Lesson](https://www.boot.dev/lessons/44394041-e160-42da-a76f-2e5705d49d49) |
| 38 | Namespaces | Namespace and Routing Review | [Lesson](https://www.boot.dev/lessons/08f94953-75f1-446f-8eb9-a39bc2b32e54) |
| 39 | Scaling | Top | [Lesson](https://www.boot.dev/lessons/00800baa-5763-4ca3-bc25-78fceb4e919a) |
| 40 | Scaling | Vertical and Horizontal Scaling | [Lesson](https://www.boot.dev/lessons/a266869c-ebd8-4625-887d-434dd63b5fec) |
| 41 | Scaling | Resource Limits | [Lesson](https://www.boot.dev/lessons/662d61c6-ca8d-4b97-9dbe-55b8fa1c12a9) |
| 42 | Scaling | Limits - RAM | [Lesson](https://www.boot.dev/lessons/09ee02ac-8a75-42c9-9258-e65423a01809) |
| 43 | Scaling | Breaking the Limits | [Lesson](https://www.boot.dev/lessons/b305bdc1-b433-43a8-b901-614993f9884d) |
| 44 | Scaling | Fix the Limits | [Lesson](https://www.boot.dev/lessons/184f4f71-7ae3-43a8-b901-614993f9884d) |
| 45 | Scaling | Horizontal Pod Autoscaling (HPA) | [Lesson](https://www.boot.dev/lessons/89d40166-b81a-45c0-8d96-f8391e802398) |
| 46 | Scaling | HPA - Web | [Lesson](https://www.boot.dev/lessons/b6fb9d58-ef7a-4c2e-866d-853168d469a0) |
| 47 | Scaling | HPA Fix | [Lesson](https://www.boot.dev/lessons/523f39dd-4d1f-4460-9690-605f52e4e4dd) |
| 48 | Nodes | Nodes | [Lesson](https://www.boot.dev/lessons/4b55347f-d1a4-4da1-b70e-184babd76750) |
| 49 | Nodes | Node Types | [Lesson](https://www.boot.dev/lessons/00bb886b-0056-487d-a29e-827ac1fdd246) |
| 50 | Nodes | Resource Requests | [Lesson](https://www.boot.dev/lessons/9c7da970-887b-4f19-be36-1a2d61668c18) |
| 51 | Nodes | Requests | [Lesson](https://www.boot.dev/lessons/8fa9b42f-f293-41d9-a524-8ee900150edf) |
## Working Principles

- Treat the repository as educational material, not only as an application.
- Prefer clear, explicit examples over clever or unnecessarily abstract code.
- Explain Kubernetes behavior, terminology, and trade-offs at the point where a
  learner encounters them.
- Keep generated code understandable and reviewable by a human beginner.
- Do not present AI-generated output as authoritative without checking it.
- Preserve reproducibility: document prerequisites, commands, expected output,
  and assumptions for practical exercises.
- Keep project instructions, skills, and custom agents discoverable and focused;
  do not add agent configuration only for decoration.

## Kubernetes Content

- Use standard Kubernetes terminology and distinguish resources, controllers,
  workloads, services, configuration, storage, and cluster infrastructure.
- Prefer official Kubernetes behavior and documented APIs over provider-specific
  assumptions unless an example explicitly targets a provider.
- Examples must state the Kubernetes version or feature assumptions when they
  affect behavior.
- Demonstrate both the desired state declared in manifests and the commands
  used to observe or troubleshoot the resulting state.
- Include cleanup instructions for resources created by an exercise.
- Never include real credentials, tokens, private keys, or other sensitive
  material in examples. Use obviously fake values and explain how learners
  should supply secrets safely.
- Avoid destructive commands by default. If an operation can delete data or
  affect a cluster broadly, label the risk and require an explicit, narrow
  target where practical.

## Code and Documentation

- Follow the conventions already established by the files being changed.
- Keep examples small and runnable. Avoid introducing dependencies that are not
  necessary to explain the concept.
- Use comments to explain Kubernetes-specific intent or non-obvious behavior,
  not to narrate every line.
- Keep documentation synchronized with commands, manifests, scripts, and
  expected behavior.
- When behavior or structure changes, update the nearest relevant learning
  material and explain what a learner should notice.
- Use ASCII by default unless the surrounding file already requires otherwise.

## Agent-Oriented Changes

- `AGENTS.md` files define working instructions; skills and custom agents should
  have a clear purpose, scope, and example of when they should be used.
- Prefer a small root policy plus narrowly scoped nested instructions over one
  large, repetitive instruction file.
- Do not duplicate rules across agent files when a reference or more specific
  scoped rule is sufficient.
- When adding an agent or skill, document its inputs, outputs, limitations, and
  how a contributor can verify its work.
- Do not encode secrets, personal preferences, local absolute paths, or
  machine-specific assumptions in committed agent instructions.

## Validation

Before considering a change complete:

- Run the relevant formatters, linters, unit tests, and example checks available
  in the repository.
- Validate Kubernetes manifests with appropriate tooling when available, such
  as `kubectl apply --dry-run=client` or schema validation.
- Check commands and paths from a clean, documented starting state.
- For documentation-only changes, verify links, command syntax, manifests, and
  stated expected results manually.
- Report checks that could not be run and why.

## Change Scope

- Make the smallest change that fully addresses the task.
- Avoid unrelated refactors, generated-file churn, and speculative framework
  additions.
- Ask for clarification when a task conflicts with the repository's educational
  purpose, requires an unstated cluster or cloud provider, or could cause
  irreversible data loss.
