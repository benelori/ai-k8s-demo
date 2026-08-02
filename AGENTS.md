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

## Agent Routing

- Use [`k8s-expert`](.agents/agents/k8s-expert.agent.md) for Kubernetes
  manifests, Gateway API routing, Services, Deployments, configuration,
  storage, Namespaces, scaling, Nodes, and Boot.dev lesson-based Kubernetes
  guidance. Its referenced skills contain the introductory resource
  explanations and exact Boot.dev sources.
- Use [`java-expert`](.agents/agents/java-expert.agent.md) for the Java
  application under `api/`, including Spring Boot, HTTP behavior, testing,
  filesystem access, and containerization.

The root `AGENTS.md` defines repository-wide policies. The specialized agents
own the detailed implementation context and should be loaded for their
respective work.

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
that every lesson is independent or that its current order cannot change. The
introductory Kubernetes skills used by `k8s-expert` are intentionally generated
from their corresponding Boot.dev lessons and document their exact sources.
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
