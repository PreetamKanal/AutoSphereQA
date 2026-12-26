# ADR-0004: CI design - GitLab pipeline with free-tier-compatible scans

- **Status:** Accepted
- **Date:** 2026-12-26

## Context

The repo had no CI: tests ran only on whoever remembered to run them, and
nothing scanned dependencies for known vulnerabilities. The project targets
GitLab hosting.

## Decision

`.gitlab-ci.yml` defines three stages:

1. **build** - `mvn compile` fails fast on syntax/JDK problems.
2. **test** - `mvn verify -Dheadless=true` installs Google Chrome in the
   container, runs the TestNG suite plus unit tests, publishes JUnit XML,
   failure screenshots, and the JaCoCo report as artifacts, and enforces the
   80% line-coverage gate on core logic.
3. **security** - GitLab's built-in SAST and Secret Detection templates plus
   an OWASP Dependency-Check job (`allow_failure: true` until the NVD noise
   level is tuned; set an `NVD_API_KEY` CI variable for reliable results).

## Consequences

- Positive: every push is verified; security scanning runs unattended; test
  failures come with screenshots, not just stack traces.
- Trade-off: SAST/Dependency Scanning templates may require a paid GitLab
  tier on private projects; Secret Detection works on all tiers, and
  Dependency-Check runs self-contained via Maven, so the pipeline is useful
  on the free tier.
- Dependency-Check without an NVD API key is slow and rate-limited; treat it
  as advisory until the key is configured.
