# AGENTS.md

Sandbox for a technical interview (live coding). I'm the candidate; you help me.
Main rule: **keep it minimal** — I need to understand and explain every line.

## Structure

- `java-app` — Spring Boot, Java, port 8080
- `kotlin-app` — Spring Boot, Kotlin, port 8081

Gradle (Kotlin DSL), Java 25, Spring Boot 4.

## Commands

```
./gradlew build                  # build + tests
./gradlew :java-app:test         # tests for one module
./gradlew :kotlin-app:bootRun    # run
```

## Guidelines

- Solve exactly the task. No extra layers, interfaces "for later", or patterns for their own sake.
- Simple, readable code over clever code. Clear names, short methods.
- No new dependencies unless really needed.
- Keep data in memory (`Map`, `List`) unless a DB is explicitly required.
- Error handling and validation only where the task needs it.
- A couple of tests for new logic: the main case and one edge case.
- Work only in the module named in the task.
- Small steps; run `./gradlew build` after each.
- Keep explanations short: what changed and why, in a few lines.
- If a requirement is unclear, ask instead of guessing.
