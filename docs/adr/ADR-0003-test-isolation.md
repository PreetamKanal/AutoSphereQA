# ADR-0003: Test isolation - per-method state reset, per-class browser

- **Status:** Accepted
- **Date:** 2026-12-26

## Context

`BaseTest` created one browser per class, but test classes held two or more
`@Test` methods with no per-method reset. TestNG gives no ordering guarantee
for methods within a class, so the second method started on whatever page the
first one left: after a successful login, the next method's first action
threw `NoSuchElementException` because there is no login form on the
inventory page. Also, `teardown()` called `driver.quit()` unguarded, so a
failed `setup()` produced a `NullPointerException` that masked the real
failure.

## Decision

- Keep one browser per class (startup is expensive).
- Add `resetToStartUrl()` as a superclass `@BeforeMethod` that navigates to
  the start URL before every test method. TestNG runs superclass `@BeforeMethod`
  before subclass `@BeforeMethod`, so every test begins on the login page
  regardless of method order.
- Guard teardown with a null check so the original setup error reaches the
  report.

## Consequences

- Positive: every test is independent; method order can change (including
  future parallel runs) without breaking the suite; failures are legible.
- Trade-off: one extra navigation per test (~hundreds of milliseconds).
- Alternative considered: browser-per-method gives maximal isolation but
  multiplies startup cost; revisit if a shared Selenium Grid makes startup
  cheap.

## Update (2026-12-26): reset also clears cookies

Navigating to the start URL resets the *page*, not necessarily the *session*:
a still-valid session cookie can bounce the browser straight to the products
page. `resetToStartUrl()` now calls `deleteAllCookies()` before navigating,
so every test starts logged out regardless of method order.
