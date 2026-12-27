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
- API automation with REST Assured 7.0.1 against automationexercise.com:
  catalogue endpoints (products, brands, search), `verifyLogin` happy and
  negative paths, and the account lifecycle (create, read back, duplicate
  rejection, delete) via a `UserRequest` POJO and a reusable
  `RequestSpecification`.
- Hybrid API+UI test: a user created through the API logs in through the
  browser UI (`AutomationExerciseLoginPage`); the account is deleted after
  the test. See ADR-0005.
- Standalone `testng-api.xml` suite for API-only runs without a browser.
- Six additional UI tests (12 total): `problem_user` login, price sorting,
  product detail page, cart item removal, continue-shopping, and checkout
  cancel.

### Fixed
- REST Assured 7 path-engine modules added (`json-path-gpath` and
  `xml-path-gpath`, test scope): v7 no longer bundles them, and the demo
  API answers with an HTML content type, so body assertions need both.
- automationexercise create-account returns HTTP 200 with
  `response_code` 201 in the body (not HTTP 201); account-creation
  assertions now check both.
- Create-account payload now sends the required `mobile_number`
  parameter (without it the API rejects the account with
  `response_code` 400), and API assertions follow the demo API envelope
  throughout: HTTP 200 plus the body's `response_code`.
- Envelope field corrected to `responseCode` (camelCase): the API returns
  `{"responseCode": 201, ...}` — assertions in the API and hybrid tests
  now read the field the API actually sends.
- Live API and hybrid tests quarantined from PR-required CI into the
  scheduled/manual "API Live Tests" workflow (`testng-api.xml` +
  `api-live` Maven profile): the demo API answers HTTP 403 to datacenter
  IPs, so gating PRs on it would be permanently red. Assertions unchanged.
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
- The main `testng.xml` suite now also runs the API and hybrid classes, so
  a single `mvn verify` (locally and in CI) covers UI, API and hybrid
  layers.
