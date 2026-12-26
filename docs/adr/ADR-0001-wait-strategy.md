# ADR-0001: Wait strategy - implicit floor, no scattered explicit sleeps

- **Status:** Accepted
- **Date:** 2026-12-26

## Context

Every interaction in the framework used raw `findElement` immediately after a
click. SauceDemo is fast on a developer laptop, so tests passed locally but
the suite had no tolerance for real-world latency: any slower machine, CI
runner, or added loading spinner would produce random
`NoSuchElementException` failures.

## Decision

Set a 5-second implicit wait and a 30-second page load timeout once in
`BaseTest.setup()`, rather than sprinkling explicit `WebDriverWait` calls
through every page object.

## Consequences

- Positive: flakiness floor removed; page objects stay simple; one place to
  tune timing.
- Trade-off: implicit waits cannot target a *specific* condition (they only
  gate element presence). If tests later need to wait for text changes,
  visibility, or dismissal of a loader, add explicit `WebDriverWait` on that
  specific condition and keep the implicit floor.
- Anti-pattern avoided: `Thread.sleep` hard-codes a guess; it is both slow
  when the app is fast and flaky when the guess is wrong.

## Update (2026-12-26): real-world flake - the lost login click

The first run on a developer machine surfaced an intermittent failure: the
browser stayed on the login page after `login()`, with no error banner. The
failure screenshot showed a pristine login form; the diagnosis was a click
dispatched in the milliseconds after page load, before the app's JavaScript
had attached its event handlers - DOM present, click a no-op. An implicit
wait cannot fix this: it gates element *presence*, not handler readiness,
and a lost click never self-heals by waiting.

Escalation applied, exactly as this ADR predicted:
- `LoginPage` waits for *visibility* before typing (clearing fields first)
  and *clickability* before clicking (explicit waits).
- `BaseTest.login()` explicitly waits for the URL to become the inventory
  page; if it does not, it re-types the credentials and retries once, then
  fails with a clear message naming the current URL.
- The 5-second implicit floor remains the baseline; explicit waits handle
  the specific state conditions the floor cannot express.
