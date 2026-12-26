# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added
- Failure artifacts: TestNG listener captures screenshot and page source on
  every failure under `target/screenshots/`.
- Headless mode (`-Dheadless=true`) for CI and Docker runs.
- Unit tests for `ConfigReader` with a JaCoCo 80% line-coverage gate on core
  logic (`mvn verify`, report in `target/site/jacoco/`).
- Multi-stage `Dockerfile` (non-root user, headless Chrome) and
  `docker-compose.yml` for one-command local runs.
- GitLab CI pipeline: build, headless UI test, SAST, Secret Detection,
  OWASP Dependency-Check.
- `Makefile` with common commands, `.env.example`, ADRs under `docs/adr/`,
  `SECURITY.md`, `CONTRIBUTING.md`, MR/issue templates, MIT license.
- GitHub Actions CI workflow (build, headless tests, report artifacts).

### Fixed
- Tests that could never fail now assert real outcomes: valid login lands on
  the inventory page, cart contents are read from the cart page, checkout
  ends on the order-confirmation page with the correct header.
- Every test method now starts from a known state (start URL reset), so test
  order cannot break the suite.
- Teardown no longer throws `NullPointerException` when setup failed.
- Configuration loads from the classpath with system-property and
  environment-variable overrides and fails fast with a clear message
  instead of leaking `null` into tests.
- 5-second implicit wait and 30-second page load timeout remove the
  timing flakiness floor.
- Misleading identifiers renamed (`clickfinish` -> `clickFinish`,
  `getBackpackDiscription` -> `getBackpackDescription`, dead locators and
  commented-out code removed).
- Login form interactions now wait for visibility/clickability, and a lost
  login click (browser never leaves the login page) is retried once before
  failing with a clear error.
- Per-test reset clears cookies, so a leftover session cannot skip the
  login page.

### Changed
- All tests use the single `BaseTest.login()` idiom backed by configuration;
  hardcoded credentials were removed from test classes.
- `testng.xml` is now wired into Surefire and is the single source of what
  the suite runs; the smoke test asserts the login page is actually shown.
- Selenium WebDriver bumped 4.43.0 -> 4.55.0 to match current Chrome
  DevTools implementations (removes CDP version warnings).
