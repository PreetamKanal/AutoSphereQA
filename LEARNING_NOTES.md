# Learning Notes

Plain-language explanations of every major change in this project, the
concept behind it, and the interview questions it can trigger. Written so
*you* can defend every line of this repo in an interview.

---

## 1. Tests that cannot fail are false positives

**What was wrong:** three of six tests had no assertions at all (`validLogin`,
the checkout flow, the old smoke test), and the cart test read the item name
without ever opening the cart - the locator coincidentally matched the
products page, so it "passed" while verifying nothing.

**Why it matters:** a test suite's job is to *fail loudly when the product is
broken*. Tests without assertions can only fail on a crash, not on wrong
behavior. A green suite built on these is worse than no suite: it creates
false confidence. An interviewer will spot this instantly, and it is also the
#1 review comment real QA teams make.

**What I changed:** every test now ends with an assertion of observable
outcome - the URL after login, the confirmation header after checkout, the
cart contents read *from the cart page*.

**Interview questions:**

1. *What is a false positive in test automation?* - A test that passes while
   the behavior it claims to verify is broken; usually caused by missing or
   misplaced assertions.
2. *How do you make sure a test actually verifies something?* - End every
   test with an assertion on an observable outcome (URL, element text,
   state), and mentally "break the app" to imagine what would catch it.
3. *Why did the cart test pass without opening the cart?* - The locator
   matched an element with identical text on the products page; the
   assertion checked the string, not the page. Precise locators prevent this.
4. *What does a good assertion look like?* - Specific, tied to user-visible
   behavior, with a descriptive failure message so triage is instant.
5. *Can a test be green and still be worthless?* - Yes - no assertions,
   assertions on the wrong page/element, or assertions that only repeat
   setup steps.

## 2. Test isolation and the TestNG lifecycle

**What was wrong:** one browser per class but no reset between methods, so
the second method in a class started on the first method's page and threw
`NoSuchElementException`. TestNG does not guarantee method order, so this is
a nondeterministic failure. Teardown also crashed with an NPE when setup had
failed, hiding the real cause.

**Why it matters:** order-dependent tests are the classic "works on my
machine" flake. A suite must have the invariant: *every test starts from a
known state*. And failure output must show the root cause, not a teardown
crash on top of it.

**What I changed:** a superclass `@BeforeMethod` navigates to the start URL
before every method (superclass hooks run first, so subclass setup always
begins on the login page); teardown is null-guarded.

**Interview questions:**

1. *What is the difference between `@BeforeClass` and `@BeforeMethod`?* -
   Class-level setup runs once per class (browser creation); method-level
   runs before every test (state reset).
2. *Which `@BeforeMethod` runs first - parent or child class?* - The
   superclass's, which is exactly why the reset in `BaseTest` is safe.
3. *How would you make tests fully independent?* - Per-test fresh browser or
   a state reset; my trade-off is reset-per-method with browser-per-class.
4. *Why guard `driver.quit()` with a null check?* - If setup failed, TestNG
   still runs `@AfterClass`; without the guard, an NPE masks the real error.
5. *How do you prepare a suite for parallel execution?* - No shared mutable
   state; per-worker drivers (ThreadLocal); isolation guarantees already in
   place (which is why the reset was added before parallelism).

## 3. Waiting for the application instead of sleeping

**What was wrong:** zero waits anywhere - every `findElement` ran the
instant a click was dispatched. Fine on a fast laptop, random on CI.

**Why it matters:** UI tests fail when they act faster than the app renders.
`Thread.sleep` hard-codes a guess; dynamic waits wait for a *condition*, so
they are as fast as possible and as slow as necessary.

**What I changed:** a 5-second implicit wait and 30-second page load timeout
set once in `BaseTest` (ADR-0001 explains why a floor, not scattered explicit
waits).

**Interview questions:**

1. *Implicit vs explicit waits?* - Implicit: global timeout for element
   presence polling. Explicit: `WebDriverWait` for a specific condition
   (visibility, text, clickability) on a specific element.
2. *Why is `Thread.sleep` an anti-pattern?* - Wastes time when the app is
   fast, still races when the app is slow; it encodes hope, not conditions.
3. *What is a stale element exception?* - The element reference points to a
   DOM node that was re-rendered after you found it; fix by re-finding after
   the triggering action.
4. *Why an implicit wait floor instead of explicit waits everywhere?* - One
   tuning point, simple page objects; escalate to explicit waits only for
   specific state conditions (documented in ADR-0001).
5. *What happens if implicit wait is too high?* - Legitimate "element is
   gone" checks become slow - every miss pays the full timeout.

## 4. 12-factor configuration

**What was wrong:** config loaded from a working-directory-relative path,
failures were swallowed into `null`, credentials were hard-coded as literals
in three test classes.

**Why it matters:** code that only works when run from one directory is not
portable (CI, Docker, IDE launch configs all differ). Config that varies per
environment belongs in the environment, not the code - that is the 12-factor
app principle. And swallowed errors push debugging far from the cause.

**What I changed:** classpath loading with try-with-resources, fail-fast with
a clear message, and a precedence chain: system property -> environment
variable -> file default, covered by unit tests.

**Interview questions:**

1. *What does 12-factor mean for config?* - Store config in the environment,
   keep the artifact identical across environments.
2. *Why classpath loading instead of file paths?* - The file is packaged
   with the build, so it resolves from any working directory.
3. *Why fail fast?* - A missing config should stop the run immediately with
   a clear message, not surface three classes later as `driver.get(null)`.
4. *How do you keep secrets out of git?* - Env vars / CI variables, an
   `.env.example` that documents shape without values, and secret scanning
   in CI.
5. *How would you add a new config value?* - Add the key to
   `config.properties`, wire the env-var name into `ConfigReader`, document
   it in `.env.example` and the README table, and extend the precedence test.

## 5. CI, coverage gates, and security scanning

**What was wrong:** no CI at all, no dependency scanning, `testng.xml`
silently ignored by Maven (Surefire ran its own scan, including a fake
smoke test).

**Why it matters:** untested merges, invisible dependency vulnerabilities,
and config that *looks* load-bearing but is not - all are credibility
killers in a portfolio repo.

**What I changed:** Surefire now runs `testng.xml` (single source of what
executes); the pipeline is build -> headless test (JUnit XML, screenshots,
JaCoCo report, 80% gate on core logic) -> SAST, Secret Detection, and OWASP
Dependency-Check.

**Interview questions:**

1. *Why wire testng.xml into Surefire?* - One definition of what runs; Maven
   and IDE runs agree; excludes/order/parallelism in the XML take effect.
2. *What does the 80% coverage gate apply to and why only there?* - Core
   logic (`com.autosphere.utils`); page objects are thin Selenium wrappers
   covered by UI tests - unit-mocking them tests the mocks, not the code.
3. *Why is dependency-check `allow_failure: true`?* - Its NVD feed is slow
   and noisy without an API key; it starts advisory and gets promoted to
   blocking after tuning.
4. *What does secret detection protect against?* - Accidental commits of
   real credentials; the demo credentials here are public by design.
5. *What artifacts does a failing CI run leave?* - JUnit XML for the GitLab
   test report, screenshot + page source per failure, logs.

---

## How to explain this project in 30 seconds

"I own a Selenium-TestNG framework for SauceDemo. I audited it, found that a
third of its tests couldn't fail, and rebuilt it: real assertions on every
flow, per-test isolation so order can never break it, 12-factor config with
environment overrides, headless Chrome runs in a non-root Docker image, and
a GitLab pipeline that runs build, tests with failure screenshots and a
coverage gate, plus SAST and dependency scanning on every push. Decisions are
documented as ADRs."
