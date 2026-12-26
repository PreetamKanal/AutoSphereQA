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
