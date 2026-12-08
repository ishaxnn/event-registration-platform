# Contributing

Thanks for helping improve the Event Registration Platform.

## Before you start

1. Check existing issues and pull requests for related work.
2. For a larger change, open an issue to agree on the behavior first.
3. Create a focused branch from `main` and keep each commit about one change.

## Local workflow

- Use Java 21.
- Run `./mvnw test` (or `.\mvnw.cmd test` in PowerShell) before submitting backend changes.
- Keep secrets in an untracked `.env` file; never include them in examples or screenshots.
- Update the README or API guides when routes or configuration change.

## Pull requests

Describe the user-visible change, list the verification you ran, and call out configuration or database implications. Keep the diff focused and do not commit generated `target/` output.
