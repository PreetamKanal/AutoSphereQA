# AutoSphereQA — Production-Readiness Audit

> **Phase 1 deliverable.** No code was changed in this phase.
> Audited on 2026-12-26 · Feature branch forked from `master` @ `e817f357` (to be pushed as `feature/production-readiness`)
> Scope: all 16 tracked files (5 test classes, 4 page classes, base class, config reader, POM, TestNG XML, README, .gitignore, config.properties).

**How to read this document:** each finding has a severity, the exact location (`file:line`), why it matters in plain language, and a concrete fix. Severities: **Critical** = blocks or corrupts the purpose of the project; **High** = the suite can lie to you (false green) or randomly fail; **Medium** = hurts maintainability, robustness, or credibility; **Low** = polish.

---

## 1. Findings at a glance

| ID | Sev | Location | Summary |
|----|-----|----------|---------|
| B1 | High | `src/test/java/com/autosphere/tests/LoginTest.java:13-21` | `validLogin()` has zero assertions — can never fail |
| B2 | High | `src/test/java/com/autosphere/tests/CartTest.java:28-32` | Cart test never opens the cart — asserts the product page |
| B3 | High | `src/test/java/com/autosphere/tests/CheckOutTest.java:23-31` | Checkout test has zero assertions |
| B4 | High | `src/test/java/com/autosphere/tests/LoginTest.java` + `BaseTest.java:19-27` | Order-dependent tests: 2nd method in class runs on the 1st method's page |
| B5 | High | `BaseTest.java`, all page classes | No waits anywhere — timing flakiness on any machine slower than localhost |
| B6 | Medium | `pom.xml:9-25` | `testng.xml` is dead config: Surefire ignores it; unintended tests run |
| B7 | Medium | `src/main/java/com/autosphere/utils/ConfigReader.java:14-18` | CWD-relative config path, swallowed exception, unclosed stream |
| B8 | Medium | `src/main/java/com/autosphere/base/BaseTest.java:36-40` | `teardown()` NPE masks the real setup failure |
| B9 | Medium | `ProductPage.java:14,21-22`, `CartPage.java:10`, `ProductPage.java:12,19` | Positional XPaths break on any DOM change; dead locators kept |
| B10 | Low | `src/test/java/com/autosphere/tests/Smoke_Test.java` | Fake test: opens Chrome to `System.out.println("Browser launched")` |
| S1 | Medium | `src/main/resources/config.properties:2-3` + 2 test classes | Credentials committed in git (see §3 — no rotation needed, but pattern is wrong) |
| S2 | Medium | `pom.xml` (absent) | No dependency-vulnerability scanning anywhere |
| S3 | Low | `pom.xml:9-25` | Pinned versions valid but drifted behind latest releases |
| S4 | Low | `pom.xml` (absent) | No `maven.compiler.release`, no source encoding — build is machine-dependent |
| Q1 | Medium | `CartTest.java:14-25`, `ProductTest.java:13-21`, `LoginTest.java:13-21`, `CheckOutTest.java:14-21` | Same login flow implemented 4 different ways (duplication) |
| Q2 | Low | `ProductPage.java:29,33,37,41-55`, `CartPage.java:12`, `CheckOutPage.java:15` | Typos/misnomers in public method names (`chceckout`, `finsih`, `Discription`) |
| Q3 | Low | `ProductTest.java:27`, `LoginTest.java:32`, `Smoke_Test.java:12` | `System.out.println` debugging instead of logging |
| Q4 | Low | `LoginPage.java:25`, `ProductPage.java:57` | Parameter shadows field; unused public methods |
| A1 | Medium | Whole repo | No test framework infrastructure: no listeners, reporting, logging, screenshots |
| A2 | Medium | `BaseTest.java:17` | Driver lifecycle blocks parallel execution (no factory / ThreadLocal) |
| A3 | Medium | Repo-level | No CI, no Docker, no Makefile, no coverage tooling |
| M1 | Medium | `README.md:35-39` | README claims tests that don't do what it says |
| M2 | Low | `.gitignore:1-6` | Missing IDE artifacts (`.idea/`, `.vscode/`), reports, `.env` |
| M3 | Low | Repo-level | No `LICENSE` (matters for a public portfolio repo) |

**What is already fine** (so you don't fix what isn't broken): the three pinned dependency versions all exist upstream (Selenium `4.43.0`, TestNG `7.12.0`, WebDriverManager `6.3.4` — verified against upstream release tags); there are **no real secrets** in the repo (the committed credentials are the publicly documented SauceDemo demo account, see S1); `.gitignore` exists and covers Maven/Eclipse output; no injection/unsafe-deserialization surface (the only external inputs are `sendKeys` strings into a demo site); README structure is reasonable.

---

## 2. Bugs and errors

### B1 — `validLogin()` cannot fail (High)
**Where:** `src/test/java/com/autosphere/tests/LoginTest.java:13-21`

The method types credentials, clicks Login, and ends. There is no assertion of any kind.

**Why it matters:** a test that cannot fail is not a test — it's a slow screenshot. If `config.properties` pointed to the wrong URL, if the login button moved, if the app started rejecting *every* user, this test stays green and you report "login works" to your team. For a QA role, an interviewer reading this repo will spot it in seconds: it is the single most damaging line in the project.

**Fix:** assert the outcome — the URL after login (`driver.getCurrentUrl().contains("inventory.html")`) and/or that the products header (`[data-test='title']`) reads "Products".

### B2 — The cart test never opens the cart (High)
**Where:** `src/test/java/com/autosphere/tests/CartTest.java:28-32` (with `CartPage.java:10`)

`@BeforeMethod` (`CartTest.java:14-25`) logs in and clicks "Add to cart" **on the products page**. Then `verifyName()` immediately reads `getCartItemName()`. But nothing navigated to the cart — `CartPage.clickCartIcon()` (the method that exists exactly for this) is never called. The test passes anyway, because the XPath `//*[@id="item_4_title_link"]/div` matches the product title on the *inventory page* too, and that text happens to also be "Sauce Labs Backpack".

**Why it matters:** this is a false positive by design coincidence. If Sauce Labs renamed the backpack, this test *would* catch it — but it is not testing the cart page at all. Cart rendering, quantity display, and the remove button are untested while the suite reports them covered.

**Fix:** call `cartPage.clickCartIcon()` before reading the item name (this is what `CheckOutTest` correctly does at its `CartPage.java` usage, lines 18-20).

### B3 — The checkout test has zero assertions (High)
**Where:** `src/test/java/com/autosphere/tests/CheckOutTest.java:23-31`

Fills first name / last name / postal code, clicks Continue, clicks Finish, ends. No assertion on the confirmation page, the order message, or anything else. The only failure mode is a missing element.

**Why it matters:** this is the "complete order flow" — the highest-business-value journey in the app — and the suite would stay green if checkout started rejecting every order.

**Fix:** assert `[data-test='complete-header']` == "Thank you for your order!" and the URL contains `checkout-complete.html`.

### B4 — Tests inside a class run against the previous test's state (High)
**Where:** `src/test/java/com/autosphere/tests/LoginTest.java` + `src/main/java/com/autosphere/base/BaseTest.java:19-27,36-40`

`BaseTest` creates one browser per **class** (`@BeforeClass`/`@AfterClass`), but `LoginTest` has two `@Test` methods and no per-method reset. Whichever method TestNG runs second starts on whatever page the first one left behind. After `validLogin`, the browser sits on `/inventory.html` — which has no `user-name` field — so `invalidLogin`'s first action throws `NoSuchElementException`.

**Why it matters:** TestNG does not guarantee method order within a class. The suite may pass today on one machine and fail tomorrow on CI, depending on reflection order — the classic "works on my machine" flake. Every class needs the invariant: *every `@Test` starts from a known state*.

**Fix (two options, both legitimate):**
1. Make browser lifecycle per-method (`@BeforeMethod`/`@AfterMethod`) — cleanest isolation, more startup cost; pair with `parallel` support (A2).
2. Keep per-class browser but reset state (`driver.navigate().to(baseURL)` in `@BeforeMethod`) — faster, adequate here.

### B5 — Zero waits in the whole framework (High)
**Where:** `BaseTest.java:19-27` (no implicit wait), `LoginPage.java:33-36`, `ProductPage.java:61-63`, `CheckOutPage.java:33-43`

Every interaction is `findElement(...)` immediately after a click. Examples: `errorMsg()` reads the error banner in the same instant the click is dispatched; `getCartCount()` reads the badge before React finishes re-rendering; `CheckOutTest` clicks Continue → Finish across a page navigation.

**Why it matters:** SauceDemo is a small static-ish React app served fast from localhost connections, so it usually passes on a dev laptop. On CI, on corporate networks, or on the day the app adds a spinner, these become random `NoSuchElementException` / `StaleElementReferenceException` flakes. Intermittent failures train people to re-run instead of investigate — that is how real teams stop trusting automation.

**Fix:** an implicit wait (`driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5))`) as a floor, plus explicit `WebDriverWait` on state-changing reads (badge count, error banner, confirmation header). Prefer explicit waits for assertions.

### B6 — `testng.xml` is dead config (Medium)
**Where:** `pom.xml` (no `<build>` section at all) vs `testng.xml:1-12`

`README.md:33` says run `mvn clean test`, but Surefire is unconfigured, so it ignores `testng.xml` and scans classes matching its default include patterns — which includes **`Smoke_Test.java`** (`**/*Test.java` matches `Smoke_Test`). Consequences:

- Every run launches a full Chrome browser just for `Smoke_Test` to print one line (B10).
- Any future edit to `testng.xml` (ordering, parallelism, includes/excludes) silently does nothing — the config *looks* load-bearing but isn't.

**Fix:** pin `maven-surefire-plugin` and wire the suite:
```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.5.4</version>
  <configuration>
    <suiteXmlFiles><suiteXmlFile>testng.xml</suiteXmlFile></suiteXmlFiles>
  </configuration>
</plugin>
```

### B7 — `ConfigReader` breaks outside the repo root and hides its own failure (Medium)
**Where:** `src/main/java/com/autosphere/utils/ConfigReader.java:12-19`

Three problems in nine lines:
1. `new FileInputStream("src/main/resources/config.properties")` is a **working-directory-relative** path. Run from the repo root it works; run from anywhere else (IDE with a different run-configuration working dir, CI step, Docker container) it silently loads nothing.
2. The `IOException` is only `printStackTrace()`-ed (line 16-18). The program continues with an empty `Properties`; every getter returns `null`; the first symptom is `driver.get(null)` dying with an `IllegalArgumentException` three classes away from the cause.
3. The `FileInputStream` is never closed.

**Fix:** the file is already on the classpath — load it with `ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")` in a try-with-resources block, and fail fast with a clear message (`throw new IllegalStateException("config.properties missing from classpath", e)`).

### B8 — `teardown()` NPE masks the real failure (Medium)
**Where:** `src/main/java/com/autosphere/base/BaseTest.java:36-40`

If `setup()` throws (no Chrome installed, WebDriverManager download fails, URL unreachable), TestNG still runs `@AfterClass`, and `driver.quit()` throws `NullPointerException`. In the report you see the NPE, not the actual root cause. Also line 38 is a commented-out `driver.close()` — dead code.

**Fix:** `if (driver != null) { driver.quit(); }` and delete the commented line.

### B9 — Positional XPaths + dead locators (Medium)
**Where:** `ProductPage.java:14` (`div/div[1]/div[2]/div[2]/div`), `:21-22`, `CartPage.java:10`, plus dead `ProductPage.java:10`, `CartPage.java:13`, unused `ProductPage.java:57`

The price/description locators depend on exact DOM *position* (`div[1]`, `div[2]`...). Any reordering of the product grid breaks them — and they're brittle *even when the app is fine*, because they encode layout, not meaning. Meanwhile the same file already uses the app's stable `data-test` attributes (`ProductPage.java:15,17`) — the inconsistency is avoidable with what's already in use. `ProductPage.getBackprice()` and `getbikelightPrice()` are defined but never called by any test: **price verification exists in the page layer but is tested nowhere.**

**Fix:** switch to semantic locators (`.inventory_item:nth-child(1) [data-test='inventory-item-price']`, or index into a list of `.inventory_item` elements). Delete dead locators. Add tests that actually assert prices ($29.99 backpack / $9.99 bike light).

### B10 — `Smoke_Test` is a fake test (Low)
**Where:** `src/test/java/com/autosphere/tests/Smoke_Test.java:8-14`

Extends `BaseTest` (so `@BeforeClass` launches real Chrome, navigates to SauceDemo) and then asserts nothing — just prints "Browser launched". It costs ~5-10 seconds per run and adds a "test" to the count that verifies nothing.

**Fix:** either delete it, or make it a real smoke check: assert the login page is displayed (title / `login-button` visible). A smoke test *is* a good idea — it just has to assert something.

---

## 3. Security issues

### S1 — Credentials committed to git (Medium — pattern issue, no rotation needed)
**Where:** `src/main/resources/config.properties:2-3` (`standard_user` / `secret_sauce`), duplicated as string literals in `CartTest.java:18-19` and `ProductTest.java:17-18`.

**Assessment:** I checked these carefully. `standard_user`/`secret_sauce` are the **publicly documented credentials of the SauceDemo practice site** — they are printed on the app's own login page. They are not a secret, and **no rotation is required**. Flagging the *pattern*, not the value:

- If this project ever pointed at anything real (a staging environment, a client app), committing credentials would be a leak, and leaked git history requires rotation + history rewrite.
- The duplication makes it worse: the credential string lives in 3 files, so "move to env var" later means hunting literals.

**Fix:** single source in config, overridden by environment variables in CI (12-factor, Phase 2 item 6). Add a `.env.example` documenting the variables, and keep the demo values as non-secret defaults. Add GitLab Secret Detection to the pipeline so any *real* secret gets caught before push.

### S2 — No dependency-vulnerability scanning (Medium)
**Where:** `pom.xml` (nothing configured); no CI at all.

Nothing in this repo scans dependencies for known CVEs. For a resume project targeting SDET roles, "my pipeline scans dependencies" is a baseline expectation.

**Fix (Phase 2, item 8):** GitLab CI with built-in **SAST** and **Secret Detection** templates (free tier), plus a dependency-audit job (`OWASP Dependency-Check` Maven plugin or a `versions:display-dependency-updates` report job — Dependency Scanning template proper needs GitLab Ultimate; I'll use the free-tier-compatible equivalents and document it).

### S3 — Dependency versions drifted behind latest (Low)
**Where:** `pom.xml:12,18,24` — Selenium 4.43.0, TestNG 7.12.0, WebDriverManager 6.3.4.

All three exist and work (I verified the upstream tags). They are simply a few releases behind current (Selenium upstream is at 4.55.x, TestNG 7.13.0, WDM 6.4.1). No known CVE is being claimed here — the point is process: with a dependency-check job in CI (S2), drift becomes visible automatically instead of requiring someone to remember.

**Fix:** bump in Phase 2 as one `chore:` commit, then let CI keep watch.

### S4 — Build is machine-dependent: no compiler release, no encoding (Low)
**Where:** `pom.xml` (no `<properties>`, no `<build>`)

No `maven.compiler.release`, so the bytecode level depends on whatever JDK/Maven combination runs the build; no `project.build.sourceEncoding`, so compilation is platform-dependent on file encoding. The README claims "Java JDK 17+" but nothing enforces it.

**Fix:** `<properties>` with `maven.compiler.release=17` and `project.build.sourceEncoding=UTF-8`; optionally `maven-enforcer-plugin` to fail the build on an old JDK.

*Explicitly checked and **not** present:* injection sinks (no `Runtime.exec`, no SQL), unsafe deserialization, `eval`-style APIs, external network calls besides the AUT and driver downloads. Nothing to fix there.

---

## 4. Code quality issues

### Q1 — The same login flow exists in four variants (Medium)
**Where:** `CartTest.java:14-20` and `ProductTest.java:14-20` (hardcoded literals), `LoginTest.java:14-21` (ConfigReader, inline), `CheckOutTest.java:14-15` (`BaseTest.login()`), with the flow itself living in `BaseTest.java:29-34`.

Four classes, four ways to log in. If the credentials change or login gains a step (CAPTCHA, SSO redirect), you have four places to fix and some will be missed. A framework's job is to make the *right* way the *easy* way.

**Fix:** `BaseTest.login()` as the single idiom; page objects for the mechanics; config for the data.

### Q2 — Misleading names (Low)
`CartPage.java:12` `chceckout`, `CheckOutPage.java:15` `finsih` + `:41` `clickfinish()`, `ProductPage.java:29,37` `Discription`, `:33` `getbikelightPrice` (inconsistent casing), `ProductTest.java:14` a `@BeforeMethod` named `loginpage()` (it's a login *action*). Names are documentation; typos in a portfolio repo are the first thing a reviewer sees.

### Q3 — `System.out.println` as logging (Low)
`ProductTest.java:27`, `LoginTest.java:32` (commented), `Smoke_Test.java:12`. No SLF4J/logback anywhere. Phase 2 adds structured logging so CI logs are greppable and failures are diagnosable.

### Q4 — Shadowing and unused API (Low)
`LoginPage.java:25` — parameter `password` shadows the field `password`; it only works because of `this.password`, and one refactor away from sending the password string to the password *field locator*. `ProductPage.java:57` `getBackprice()` and `:33` `getbikelightPrice()` are public API nobody calls (either test them or delete them).

---

## 5. Architecture and structure problems

### A1 — No framework layer between "tests" and "Selenium" (Medium)
What exists: `BaseTest` (driver + login flow mixed together), page classes, `ConfigReader`. What's missing for anything beyond a demo: a **driver factory** (headless flag, browser choice, remote/grid support from config), a **TestNG listener** (screenshot on failure, logging per test), a **retry analyzer** (network blips get retried once, marked as such), and **real reporting** (Allure or Extent). These are precisely the "framework" skills SDET interviews probe — right now the repo is "tests using Selenium", not "a test automation framework".

### A2 — Driver lifecycle blocks parallel execution (Medium)
`BaseTest.java:17` — an instance field, one browser per class, no factory, no `ThreadLocal`. TestNG's `parallel="classes"` in `testng.xml` would mostly work with per-class drivers, but per-method parallelism or a shared-grid setup would collapse. Parallelism is also the single biggest wall-clock win available to this suite (5 classes × browser startup are paid sequentially today). Phase 2 introduces a `DriverFactory` with `ThreadLocal<WebDriver>`, making `parallel="classes"` safe and reproducible.

### A3 — Configuration is one hardcoded properties file (Medium)
`config.properties` read via a fragile path (B7), no environment override, no per-environment profiles (local vs CI vs Docker-in-grid), no 12-factor story. Phase 2: priority chain **system property → environment variable → properties file**, `.env.example`, no behavior change for existing local runs (same file keeps working).

### A4 — Test data hardcoded inline (Low)
`CheckOutTest.java:26-28` (`"Preetam"`, `"K"`, `"1233"`), invalid-login literals in `LoginTest.java:27-28`, expected strings inline. Fine at this scale, but a `testdata` pattern (constants class or JSON fixture) demonstrates data-driven testing (`@DataProvider` is the TestNG-native answer and an interview staple).

---

## 6. Missing tests, docs, CI, and config management

| Area | Status | Detail |
|------|--------|--------|
| Unit tests | **None** | Zero JUnit/TestNG unit tests for utility code; everything requires a live browser |
| Assertion quality | **3 of 6 tests have none** | `validLogin`, `verifyCheckOutPage`, `verifyLaunch`; a 4th (`verifyName`) asserts the right string on the wrong page (B2) |
| Coverage tooling | **None** | No JaCoCo, no report, no gate. Realistic target: 80%+ on `com.autosphere.utils` + new core logic; page objects are covered by the Selenium integration tests, and claiming 80% on those via unit tests would be dishonest |
| CI/CD | **None** | No `.gitlab-ci.yml` / GitHub Actions / Jenkinsfile anywhere |
| Docker | **None** | No Dockerfile, no compose; runs require a locally installed Chrome |
| Reporting | **Surefire defaults** | No screenshots on failure, no HTML report beyond surefire's plain text |
| Docs | **Partial** | README's "Test Cases" section (lines 35-39) overstates what the tests verify (B1-B3); no CONTRIBUTING/SECURITY/CHANGELOG; **no LICENSE** |
| Config management | **Weak** | See A3/B7 |
| `.gitignore` | **Partial** | `.gitignore:1-6` covers Maven/Eclipse output but not `.idea/`, `*.iml`, `.vscode/`, `allure-results/`, `screenshots/`, `logs/`, `.env` |
| Makefile / task runner | **None** | Every workflow is a raw `mvn` incantation |

---

## 7. Prioritized roadmap

### Quick wins — each under an hour (Phase 2, commits 1-3)
1. **B1/B3:** add the missing assertions to `validLogin` and `verifyCheckOutPage` — `fix: assert outcomes of validLogin and checkout flow`
2. **B2:** open the cart before asserting its contents — `fix: navigate to cart page before verifying cart item`
3. **B4:** reset state per test method; **B8:** guard teardown; delete dead `driver.close()` — `fix: isolate test state and teardown`
4. **B6:** pin Surefire, wire `testng.xml`; **B10:** turn `Smoke_Test` into a real smoke check or delete — `fix: make testng.xml the single source of test execution`
5. **B7:** classpath-based, fail-fast `ConfigReader` (+ a unit test with a missing-resource case) — `fix: load config from classpath and fail fast`
6. **Q1:** all tests use `BaseTest.login()` — `refactor: single login idiom`
7. **S4 + encoding + enforcer:** `build: pin compiler release and encoding`
8. **Q2/Q4:** rename typos, remove dead locators/methods — `refactor: rename misleading identifiers, drop dead code`
9. `.gitignore` + `LICENSE` — `chore: complete gitignore, add license`

### Medium — roughly one day total (Phase 2, commits 4-9)
10. **B5 + A1 (partial):** implicit wait floor + `WebDriverWait` helpers in page objects — `feat: wait strategy`
11. **A2:** `DriverFactory` + `ThreadLocal` + headless/browser-from-config — `feat: driver factory with headless and browser config`
12. **A1:** failure listener (screenshot + page source on failure) + SLF4J/logback — `feat: failure artifacts and structured logging`
13. Unit tests + JaCoCo with coverage gate on core logic — `test: unit tests and coverage report`
14. Spotless + Checkstyle + SpotBugs wired to `verify`, `.pre-commit-config.yaml` — `build: lint and format gates`
15. 12-factor config chain + `.env.example` — `feat: environment-first configuration`
16. Multi-stage Dockerfile (non-root, headless Chrome) + docker-compose with Selenium Grid — `build: dockerized test runs`
17. `.gitlab-ci.yml`: lint → unit → UI tests (Docker) → security scans → reports — `ci: gitlab pipeline`
18. `Makefile` (setup, test, lint, report, docker) — `chore: makefile`
19. Docs: SECURITY/CONTRIBUTING/CHANGELOG, README corrections, MR/issue templates — `docs: governance and accurate readme`

### Big — multi-day (Phase 3, each its own commit series)
20. **Differentiators:** ADRs + Mermaid architecture diagram; retries-with-backoff (`IRetryAnalyzer`) with reason logging; CHANGELOG + semantic version tags; reproducible parallel-vs-sequential wall-clock measurements (only numbers actually produced by CI runs — no invented metrics); Allure report published as a GitLab Pages artifact.
21. **Phase 4 (AI, your choice):** candidates below.
22. **Phase 5:** README rewrite, `LEARNING_NOTES.md`, `RESUME.md`.

### Deliberately N/A (with justification, so nothing is bolted on for show)
- **Health check endpoint / graceful HTTP shutdown:** this project runs tests; it serves no traffic. A health endpoint would be fake architecture. Its *spirit* maps to: a `make smoke` sanity job, graceful driver teardown in all paths (B8 fix), and CI health via pipeline status.
- **OpenAPI/rate limiting/caching/pagination, k6/Locust load testing, Terraform/Helm, circuit breakers:** no service under test to model; GitLab CI + Docker compose is the entire "infrastructure".
- **80%+ coverage on everything:** page objects are thin Selenium wrappers; unit-mocking them mostly tests Mockito. Coverage gate applies to core logic (utils, factory, waits, listeners, AI plumbing) — stated honestly, enforced in CI.

---

## 8. Phase 4 AI candidates (pick one when we get there; decide now or later)

1. **Failure-triage bot** — a TestNG listener captures failure context (stack trace, URL, screenshot, page source); an LLM classifies root cause (selector drift / timing / data / environment / genuine bug) into a validated JSON report artifact. Strongest fit: real daily use, great interview story, clean provider abstraction + eval set of labeled failures. *(Recommended.)*
2. **Self-healing locator suggester** — on `NoSuchElementException`, propose ranked alternative locators from the live page source, saved for human approval (never auto-applied).
3. **AI MR review job** — a GitLab CI job that reviews test diffs against a QA rubric (assertion quality, coverage of behavior change) and comments on the MR.

---

## 9. Decisions needed before Phase 2

1. **Branch naming:** all work happens on the current feature branch (forked from `master`'s tip; `master` is untouched). When pushing to GitLab, rename it in your local clone first: `git branch -m feature/production-readiness` — commits carry over unchanged. If the MR is squash-merged, the branch name does not appear in `master` history at all.
2. **Hosting reality:** the repo's `origin` is GitHub while the target platform is GitLab. Simplest path: keep the work local and push it to GitLab yourself (as `feature/production-readiness`), then open the MR there with the provided description. A GitHub-side PR is possible but unnecessary.
3. **Behavior changes to approve** (Rule 2 disclosure): tests that are currently green will become *meaningful* — after fixes they should genuinely pass, but if SauceDemo contradicts an expectation the new assertions will fail and I'll adapt the test. `Smoke_Test` will change or be removed. Wiring `testng.xml` changes execution order/what runs. Nothing else changes behavior.
4. **License:** none exists. Propose MIT for a portfolio repo — confirm or pick another.
