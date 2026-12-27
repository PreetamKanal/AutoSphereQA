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
  HTTP client by default. Since 7.0.0 the path engines are separate
  test-scope modules, not bundled transitively: `json-path-gpath` for JSON
  content types and `xml-path-gpath` because automationexercise answers
  API calls with an HTML content type, which REST Assured routes to the
  HTML/XML path engine. (First CI run proved this: without the modules,
  every `body(...)` assertion threw `IllegalStateException: no HTML path
  engine on the classpath`.)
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

## Update (2026-12-27): live API tests quarantined from PR-required CI

CI runs against the corrected envelope contract still failed with
HTTP 403 on every automationexercise call: the demo API's bot protection
rejects GitHub-hosted runner (datacenter) IPs regardless of request
correctness. Gating pull requests on an external service that blocks the
CI network makes the required check permanently red for reasons
unrelated to the change under review.

Decision: the API and hybrid classes moved out of the main `testng.xml`
suite into `testng-api.xml`, executed only via the Maven `api-live`
profile or an IDE. A dedicated GitHub workflow ("API Live Tests") runs
them weekly and on manual dispatch; a 403 there remains a genuine
failure of that workflow. PR-required CI (UI suite + unit tests) stays
deterministic and environment-independent. Assertions were not weakened
to make the 403s pass — the quarantine is about *where* live tests run,
not about hiding their failures.
