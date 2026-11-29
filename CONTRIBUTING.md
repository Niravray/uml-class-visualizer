# Contributing

## Workflow

1. Pick a task from the project board and assign it to yourself.
2. Create a branch named after the task, for example `parser-folder-scanner`.
3. Make small commits with clear messages.
4. Run `mvn clean test` before you push.
5. Open a pull request, link the task (`Closes #12`), and ask a teammate to review.
6. Merge into `main` once the review is done. Do not push straight to `main`.

## Code style

- Private fields with getters; keep classes small and focused.
- Add a short comment above each class saying what it is for.
- Throw our own exceptions (`UmlToolException` and subclasses) instead of crashing.
- Add a test for every new behavior.
