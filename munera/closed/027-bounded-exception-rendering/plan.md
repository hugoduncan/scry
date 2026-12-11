# Plan

## Approach

- `scry.capture`:
  - Add `render-limits`, `render-value`, `print-lock-poisoned?`, and a hand-written `stacktrace-str`.
  - `render-value` binds `*print-length*` 20 and `*print-level*` 6. It prints into a limited writer that aborts once `:max-value-chars` is exceeded, so huge strings are never materialised. It catches every Throwable and returns `#<unprintable …>`.
  - `stacktrace-str` mirrors `Throwable.printStackTrace` (header, frames, `... n more`, `Suppressed:`, `Caused by:`, circular references). It renders the header itself so `ex-data` goes through `render-value`, and bounds frames per throwable, throwable count, and total characters.
  - The fallback chain is: full rendering → rendering without `ex-data` → class, message, and frames only. None of the fallbacks print `ex-data`.
  - `assertion` adds `:stacktrace` only for `:error` events.
- Leaked-lock guard: read `MultiFn.rw` reflectively. If the current thread holds a read lock on `print-method`, skip all printing (`#<unrendered …>`). Clojure only holds that lock transiently inside method lookup, so a hold seen from scry's code is a leak.
- `scry.core/report-string`: use `render-value` for `:expected`/`:actual`.
- `scry.cli.results/non-edn-placeholder`: bind the print limits around `str`, and skip `str` when the lock is poisoned.

## Decisions

- Limits are small and fixed (`render-limits`) rather than user-configurable, to keep the API surface small.
- The guard cannot fix the Clojure hazard. It only prevents scry from deadlocking on it in its own printing.
- CLI streaming or watchdog (optional item): not needed. The CLI already prints per-var progress live, and `bb test` uses `babashka.process/shell` with inherited IO, so output is streamed, not captured.

## Risks

- `MultiFn.rw` is a private field. If it is renamed or inaccessible, the guard returns false and bounded printing still applies.
