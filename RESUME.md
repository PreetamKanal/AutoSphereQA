# Resume Output - AutoSphereQA

## Project summary line

**AutoSphereQA** - Selenium/TestNG test automation framework for the
SauceDemo e-commerce app (Java 17, Maven, Docker, GitLab CI). Public repo:
`github.com/PreetamKanal/AutoSphereQA`.

## Resume bullets (all numbers are real and verifiable in the repo)

- Audited a Selenium/TestNG framework and **identified and fixed 25 findings
  across bugs, security, quality and architecture** (see `AUDIT.md`),
  including **3 tests that passed without verifying anything** - rebuilt each
  to assert observable outcomes (URL, confirmation header, cart contents).
- Designed **per-test isolation and lifecycle management** (TestNG
  `@BeforeClass`/`@BeforeMethod`, wait floor, guarded teardown) that
  eliminates order-dependent flakiness and masked-failure NPEs.
- Implemented **12-factor configuration** (system property -> env var ->
  file precedence, fail-fast classpath loading) with unit tests, removing
  hardcoded credentials from test code and enabling CI/Docker overrides.
- Containerized headless test runs in a **multi-stage, non-root Docker
  image** and built a **GitLab CI pipeline (build -> test -> security)** that
  publishes JUnit reports, failure screenshots and a JaCoCo report, with an
  **80% line-coverage gate on core logic**, SAST, Secret Detection and OWASP
  Dependency-Check.
- Documented **4 Architecture Decision Records**, a changelog, security and
  contributing policies, and MR/issue templates; **rewrote the README** with
  an architecture diagram, config table and quick start.

*(If you need exactly 4, use bullets 1, 3, 4 and merge 2 into 1.)*

## 30-second interview pitch

"This is a Selenium-TestNG framework I built and hardened end to end for the
SauceDemo e-commerce app. I started with a full audit - the honest headline
was that several tests passed without asserting anything, so I fixed the
suite first, then the framework underneath it: per-test isolation so method
order can never break a run, wait floors instead of sleeps, and 12-factor
config with environment overrides. From there I made it production-shaped:
headless Chrome in a non-root Docker image, and a GitLab pipeline that runs
build, tests and security scans on every push, with failure screenshots and
a coverage gate as artifacts. Every architectural decision is written up as
an ADR, so the reasoning is part of the deliverable, not just the code."

## Claim-evidence map (what to point at when asked)

| Claim in bullets | Evidence in repo |
|---|---|
| "25 findings" | `AUDIT.md` §1 findings table (10 bug, 4 security, 4 quality, 4 architecture, 3 docs) |
| "3 tests without verification" | `AUDIT.md` B1, B3, B10 (plus B2, the wrong-page assertion) |
| "12-factor config" | `ConfigReader.java`, `ADR-0002`, `.env.example`, `ConfigReaderTest` |
| "80% coverage gate" | `pom.xml` jacoco `check-coverage` execution, `ADR-0004` |
| "CI stages" | `.gitlab-ci.yml` (build / ui-tests / dependency-check + SAST, Secret Detection) |
| "Failure screenshots" | `TestListener.java`, CI artifacts config |
| "Non-root Docker" | `Dockerfile` (`USER selenium`, uid 10001) |

## Honest limitations to state before anyone asks

- The pipeline has not yet run on GitLab (repo is still GitHub-hosted);
  first-run CI tweaks are expected - that is the next verification step.
- A few locators are still positional XPaths (price/description); the fix is
  on the README roadmap.
- Parallel execution is designed for (isolation, config) but not yet enabled.
