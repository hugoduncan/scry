# 027 — Bounded, failure-proof exception rendering

## Goal

A test's values (exception `ex-data`, assertion `:expected`/`:actual`) must never be able to hang, overflow, or crash scry's result reporting.

## Context

In psi, a full `bb test` run through scry 0.1.48 (Kaocha runner) hung forever after all tests finished. The thread dump showed `scry.kaocha/testable->entry` → `scry.capture/assertion` → `stacktrace-str` → `ExceptionInfo.toString` → `print-method` → `MultiFn.findAndCacheBestMethod` parked on `ReentrantReadWriteLock$WriteLock.lock`.

Root cause: an earlier StackOverflowError hit inside `findAndCacheBestMethod` between `readLock().lock()` and its `finally unlock()`. The main thread kept a read hold on the `print-method` lock. A read hold cannot be upgraded, so the next print of an uncached dispatch type on that thread deadlocks against itself.

scry made this likely and impossible to diagnose:

1. `assertion` added `:stacktrace` for any Throwable `:actual`, including passing `thrown?` assertions and `:fail` events. That contradicts its docstring.
2. `stacktrace-str` used `.printStackTrace`, which calls `ExceptionInfo.toString`. That prints the full `ex-data` with no `*print-length*` or `*print-level*`, and nothing catches a failure.

## Constraints

- Keep the public result shape: `:stacktrace` is still a `printStackTrace`-shaped string for errors.
- No Kaocha dependency in core. The Kaocha adapter keeps using `scry.capture/assertion`.
- Tests use real runs and returned or written data, with no mocks.

## Acceptance

- A passing `(is (thrown? ExceptionInfo …))` has no `:stacktrace`, and neither does a `:fail` event (core and Kaocha).
- An error with cyclic ex-data (an atom containing itself) completes the run and gives a bounded `:stacktrace` containing the message, with no StackOverflowError.
- An error whose ex-data `print-method` throws still produces an entry, using fallback rendering.
- An error with a 100k-element ex-data vector gives a bounded `:stacktrace`.
- Ordinary errors still render class, message, and frames.
- `report-string` and `.scry-results/*.edn` stay bounded for the same values.
- CHANGELOG entry and user-facing docs describe the behaviour.
