# ADR-0002: Configuration precedence - system property, then env var, then file

- **Status:** Accepted
- **Date:** 2026-12-26

## Context

`ConfigReader` read `src/main/resources/config.properties` via a
working-directory-relative `FileInputStream`, swallowed the `IOException`,
and left every getter returning `null` when loading failed - the failure
surfaced later as a confusing `driver.get(null)` error. Credentials were also
hard-coded as string literals in three test classes.

## Decision

Configuration resolves through a fixed precedence chain, checked in order:

1. JVM system property (`-Durl=...`)
2. Environment variable (`AUT_URL`, `AUT_USERNAME`, `AUT_PASSWORD`)
3. Default in `config.properties` on the classpath

The file is loaded from the classpath (`getResourceAsStream`) in
try-with-resources, and a load failure throws immediately with a clear
message (fail fast). `.env.example` documents the variables; no real secrets
are stored in git - the SauceDemo account is the site's own public demo
credential.

## Consequences

- Positive: runs from any working directory (IDE, CI, Docker); environments
  override without code changes; one source of truth for credentials.
- Trade-off: the file must stay on the classpath (it is in
  `src/main/resources`, packaged into every build).
- 12-factor principle: config that varies between environments lives in the
  environment, not the codebase.
