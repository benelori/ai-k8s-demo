---
name: java-development
description: Use for implementing or reviewing maintainable Java application code, project structure, configuration, and standard library behavior.
compatibility: Java 17 or later; use the version declared by the project.
metadata:
  source: Official Java documentation
  role: language-and-build-conventions
---

# Java Development

Use this skill for Java language decisions and general application structure.

## Workflow

1. Inspect the existing build file and declared Java version before changing
   code.
2. Follow the existing package, naming, formatting, and dependency conventions.
3. Prefer simple, explicit Java over clever abstractions.
4. Use immutable values where practical and keep I/O at clear boundaries.
5. Preserve checked failure information at boundaries instead of swallowing
   exceptions.
6. Add focused tests for new behavior and run the project build afterward.

## Repository Contract

The application lives under `api/`. Do not introduce a second build tool or
change the Java version without a concrete repository requirement.

## Review Checklist

- Inputs and external resources are validated.
- Resource ownership and closing behavior are clear.
- Error handling preserves useful context.
- Public behavior has tests.
- Dependencies are necessary and compatible with the declared Java version.
