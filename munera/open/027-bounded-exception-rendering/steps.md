# Steps

- [x] Reproduce: `stacktrace-str` throws StackOverflowError on a self-referential atom, renders 589 KB for a 100k vector, and adds `:stacktrace` to `:pass` events.
- [x] Bounded `render-value`, leaked-lock guard, and hand-rendered `stacktrace-str` with fallbacks in `scry.capture`.
- [x] `assertion` adds `:stacktrace` only for `:error` (covers core and Kaocha paths).
- [x] Bounded `report-string` printing; bounded `str` in the EDN sanitizer placeholder.
- [x] Fixture `scry.fixtures.exception-rendering` plus tests in capture, clojure-test, cli, and kaocha test namespaces.
- [x] Docs: `scry.core/run` docstring (regenerated `doc/API.md`), README section, AGENTS.md architecture note, CHANGELOG.
- [x] Command-line verification (see implementation.md).
