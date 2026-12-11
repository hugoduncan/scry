# Implementation Notes

2026-12-11 — Reproduced in the project REPL before changes: `(#'scry.capture/stacktrace-str (ex-info "boom" {:self a}))`, with `a` an atom containing itself, threw StackOverflowError. `{:v (vec (range 100000))}` rendered 589,407 chars. `(assertion {:type :pass :actual (ex-info …)} [])` contained `:stacktrace`.

2026-12-11 — Implementation:
- `stacktrace-str` no longer calls `.printStackTrace` or `toString` on user throwables. It builds the `printStackTrace` shape itself. Only the header's `ex-data` goes through `render-value`. Frame, cause, and suppressed rendering uses `StackTraceElement.toString` and class names, which never reach `print-method`.
- The limited writer aborts printing with a marker ex-info once the character budget is exhausted. This bounds both time and memory for huge strings, which `*print-length*` does not cover.
- The leaked-lock guard was verified by holding a real `print-method` read lock on the test thread. The test uses only already-cached dispatch types, so a broken guard shows up as an assertion failure rather than a deadlock.
- Discovery: the dev REPL (cider/orchard) installs a `#atom[...]` print-method for atoms. Plain Clojure prints `#object[clojure.lang.Atom …]`. Tests assert only on the `{:self #` prefix and on bounds.

2026-12-11 — Verification:
- `bb test:core`: 96 tests, 854 pass, 0 fail, 0 error.
- `bb test:kaocha`: adapter 27 tests / 141 assertions, CLI 16 tests / 118 assertions, 0 failures.
- `bb clj-fmt:check` passes. `bb clj-kondo:lint`: 0 errors, 0 warnings.
- `bb api-docs --check` passes. API-doc content regression: 1 test / 65 assertions, 0 failures.
- `clojure -M:test -m scry.cli --namespace scry.fixtures.exception-rendering`: exit 1 (expected), completes in under a second, and writes 4 result files of 4.5–7.5 KB.
- `clojure -M:test:kaocha -m scry.cli --runner kaocha --config-file <tmp tests.edn>`: exit 1 (expected), 4 result files of 8–14 KB, readable with `clojure.edn`.
