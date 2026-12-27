# AutoSphereQA - Selenium Test Automation Framework

A Java + Selenium + TestNG framework that automates the checkout journey of
[SauceDemo](https://www.saucedemo.com) (a public practice e-commerce app):
smoke check, login (valid and invalid), product catalog, cart, and complete
order flow - with per-test isolation, failure screenshots, coverage gates,
and a CI pipeline that runs it all headless on every push.

> CI badge (visible once the project lives on GitLab):
> `[![pipeline status](https://gitlab.com/<YOUR-GITLAB-NAMESPACE>/AutoSphereQA/badges/master/pipeline.svg)](https://gitlab.com/<YOUR-GITLAB-NAMESPACE>/AutoSphereQA/-/commits/master)`

## Architecture

```mermaid
flowchart LR
    subgraph TestNG["TestNG suite (testng.xml)"]
        T["SmokeTest · LoginTest · ProductTest · CartTest · CheckOutTest"]
        L["TestListener<br/>(screenshot + page source on failure)"]
    end
    subgraph Framework
        B["BaseTest<br/>lifecycle · isolation · login idiom"]
        P["Page objects<br/>LoginPage · ProductPage · CartPage · CheckOutPage"]
        C["ConfigReader<br/>sys prop -> env var -> config.properties"]
    end
    S["Selenium WebDriver + Chrome<br/>(headless in CI/Docker)"]
    APP[("SauceDemo")]

    T --> B --> P --> S --> APP
    B --> C
    L --> T
    L --> B
```

## Tech stack

| Layer | Choice |
|-------|--------|
| Language / build | Java 17 (enforced), Maven |
| Test runner | TestNG 7.12 (`testng.xml` is the single source of what runs) |
| Browser automation | Selenium WebDriver 4.43 |
| Driver resolution | WebDriverManager 6.3 |
| Logging | SLF4J + Logback |
| Coverage | JaCoCo (80% line gate on core logic) |
| CI / packaging | GitLab CI, Docker + docker compose |

## Quick start

Prerequisites: **Java 17+**, **Maven**, **Chrome** (skip Chrome if you use Docker).

```bash
git clone <your-repo-url> && cd AutoSphereQA
make setup          # download dependencies
make test           # run the full suite in a visible browser
make test-headless  # run without a browser window
```

First run should take a few minutes (dependency download). To run one class:
`mvn test -Dtest=LoginTest`.

### One command with Docker (no local Chrome needed)

```bash
make docker-build
make docker-run     # failure screenshots land in ./target/screenshots/
```

## Configuration

Resolution order (first match wins): **system property -> environment
variable -> `config.properties` default**. Copy `.env.example` for local
overrides; never commit real credentials.

| Purpose | System property | Environment variable | Default |
|---------|-----------------|----------------------|---------|
| Application URL | `-Durl=` | `AUT_URL` | `https://www.saucedemo.com` |
| Username | `-Dusername=` | `AUT_USERNAME` | `standard_user` |
| Password | `-Dpassword=` | `AUT_PASSWORD` | `secret_sauce` |
| Headless browser | `-Dheadless=true` | - | `false` |

> `standard_user` / `secret_sauce` are SauceDemo's own publicly documented
> demo credentials - not a secret. See `SECURITY.md`.

## Test suite

| Test class | What it verifies |
|------------|------------------|
| `SmokeTest` | App is reachable and the login page is shown |
| `LoginTest` | Valid login lands on the inventory page; invalid login shows the exact error and stays put |
| `ProductTest` | Adding the backpack updates the cart badge and the catalog price is correct |
| `CartTest` | The cart page lists the item that was added |
| `CheckOutTest` | Full order flow ends on the confirmation page with "Thank you for your order!" |
| `ConfigReaderTest` | Config precedence chain (unit test, no browser) |

### Coverage

`mvn verify` produces `target/site/jacoco/index.html` and enforces an 80%
line-coverage gate on `com.autosphere.utils` (core logic). Page objects are
thin Selenium wrappers exercised by the UI suite itself - they are
deliberately not unit-mocked, which would only test the mocks.

### Failure artifacts

On any test failure the `TestListener` saves a screenshot and the full page
source to `target/screenshots/`, published as CI artifacts.

### API and hybrid tests

Alongside the SauceDemo UI suite, REST Assured tests cover the
[automationexercise.com](https://automationexercise.com) API (chosen
because it offers a UI and an API on the same application — see
ADR-0005). They share one `RequestSpecification`, model the create-account
payload as a `UserRequest` POJO, use a unique email per run and delete
their accounts afterwards. The hybrid test creates a user through the API
and logs in with the same credentials through the browser UI.

Run everything with `mvn verify`, or run `testng-api.xml` from your IDE
for an API-only pass (no browser needed).

## Project structure

```
src/main/java
├── com.autosphere.base        BaseTest (lifecycle, isolation, login)
├── com.autosphere.pages       Page objects
├── com.autosphere.listeners   TestListener (failure artifacts)
└── com.autosphere.utils       ConfigReader (12-factor config)
src/main/resources             config.properties, logback.xml
src/test/java                  UI tests + unit tests
docs/adr                       Architecture decision records
testng.xml                     Test suite definition
Dockerfile, docker-compose.yml Headless runs
.gitlab-ci.yml                 Pipeline: build -> test -> security
Makefile                       make setup / test / verify / docker-*
```

## Design decisions and trade-offs

Recorded as short [ADRs](docs/adr/) - each one explains the problem, the
decision, and what we consciously gave up:

- [ADR-0001](docs/adr/ADR-0001-wait-strategy.md) - wait strategy: implicit floor over scattered sleeps
- [ADR-0002](docs/adr/ADR-0002-configuration-precedence.md) - config precedence chain (12-factor)
- [ADR-0003](docs/adr/ADR-0003-test-isolation.md) - per-test state reset vs browser-per-method
- [ADR-0004](docs/adr/ADR-0004-ci-design.md) - CI stages and free-tier-compatible security scans

## Roadmap

- [ ] Driver factory with `ThreadLocal` drivers and Selenium Grid support
- [ ] Parallel class execution in CI (wall-clock win)
- [ ] Semantic locators replacing the remaining positional XPaths (price/description)
- [ ] Data-driven tests (`@DataProvider`): checkout field validation, `locked_out_user`
- [ ] Allure reporting with trend history
- [ ] A recorded demo GIF / screenshots of the suite running

## License

[MIT](LICENSE)
