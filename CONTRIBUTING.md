# Contributing

## Setup

```bash
make setup     # download dependencies
make test      # full suite, needs a local Chrome
make verify    # tests + coverage report + coverage gate
```

Java 17+ and Maven are required (the build enforces the JDK version).

## Branches and commits

- Branch from `master`, name branches by what they do:
  `feature/...`, `fix/...`, `chore/...`.
- Follow [Conventional Commits](https://www.conventionalcommits.org/):
  `feat:`, `fix:`, `test:`, `docs:`, `build:`, `ci:`, `chore:`, `refactor:`.
- Keep each commit one logical change.

## Before opening a merge request

- [ ] `mvn verify` passes locally (includes the coverage gate on core logic)
- [ ] New behavior has tests; fixes come with a test that fails without the fix
- [ ] No secrets or local configuration committed (use `AUT_*` env vars / CI variables)
- [ ] Meaningful docs updated (README, ADR for architecture-level decisions)

## Architecture decisions

Changes that affect how the framework is structured (wait strategy,
config resolution, lifecycle, CI design) get an
[ADR](docs/adr/) so the reasoning survives the author's memory.
