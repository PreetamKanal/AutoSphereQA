# ADR-0005: API integration and hybrid tests - automationexercise target

Status: Accepted (2026-12-26)

## Context

The framework was UI-only (SauceDemo). A hybrid framework needs an API
surface on the *same* application as a UI, otherwise API+UI tests cannot
exist. SauceDemo exposes no API. Restful-booker exposes an API but no UI.
automationexercise.com exposes both: a public REST API
(`/api/productsList`, `/api/verifyLogin`, `/api/createAccount`, ...) and a
matching web UI with stable `data-qa` hooks.

## Decision

- REST Assured **7.0.1** (`io.rest-assured:rest-assured`). v7 uses the JDK
  HTTP client by default and ships the GPath JSON-path engine
  (`json-path-gpath`) plus Jackson transitively, so one dependency covers
  body assertions and POJO handling.
- API tests under `src/test/java/com/autosphere/api/`, sharing one
  `RequestSpecification` from `BaseApiTest`. Account payloads are modelled
  as the `UserRequest` POJO, converted explicitly to form parameters.
- Every test account uses a unique email (`uniqueEmail`) and is deleted in
  teardown — the API is shared public infrastructure.
- One hybrid test (`HybridLoginTest`): create the user via API in
  `@BeforeMethod`, log in through the UI via `AutomationExerciseLoginPage`,
  assert the header shows the logged-in name, delete the account in
  `@AfterMethod`. It extends `BaseTest` to reuse browser lifecycle,
  headless mode and failure screenshots.
- API and hybrid classes join the main `testng.xml` suite (single source
  of what runs, per ADR-0003 era conventions). `testng-api.xml` exists for
  API-only runs from an IDE; the hybrid test is deliberately excluded
  there because it needs a browser.

## Consequences

- The suite now demonstrates both layers and their agreement (API-created
  state visible in the UI) — the defining hybrid-framework story.
- API assertions are limited to documented status codes and messages of a
  public demo API; if that API changes, these tests fail loudly rather
  than silently passing.
- No parallel execution was added: API accounts are unique per run, but
  the UI suite still shares one demo account, so parallel UI methods
  would interfere (see ADR-0003).
