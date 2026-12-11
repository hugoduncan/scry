# Changelog

## Unreleased

- Fixed scry hanging forever or throwing `StackOverflowError` while rendering results for exceptions with large, cyclic, or unprintable `ex-data`. Rendering used to print each exception through `Throwable.toString`, which printed the entire `ex-data` with no limits. A stack overflow inside Clojure's printer could also leak a `print-method` lock and deadlock the next print on that thread. `:stacktrace` strings now print `ex-data` with `*print-length*` 20 and `*print-level*` 6, cap frames, nested exceptions, and total length, and never throw. Values whose printing fails render as `#<unprintable ...>` placeholders. When a leaked `print-method` lock is detected, scry skips printing instead of deadlocking. `report-string` prints `:expected`/`:actual` with the same limits.
- `:stacktrace` is now added only to `:error` assertions, as documented. Passing `(is (thrown? ...))` assertions and `:fail` events no longer render a stacktrace. This applies to both the `clojure.test` runner and the Kaocha adapter.

## [0.1.61] - 2026-09-14

- CLI failure artifacts now publish synchronously and atomically as each concrete failing or erroring var completes, in both core and optional Kaocha modes. Final `.edn` names are never exposed until complete; temporary files are internal and ignored by consumers.
- CLI reconciliation retries contained artifact-publication failures and writes synthetic suite/load failures after a normal run. Earlier published artifacts survive later catchable runner errors and remain in `:result-files`; unresolved publication diagnostics now identify incremental versus final-reconciliation phases.
- Forwarded Kaocha plugin selections now execute in both `-m --plugin` and `-X :kaocha-extra {:plugin ...}` modes, while scry's completed-entry observer remains last so incremental artifacts include preceding plugin changes.

## [0.1.56] - 2026-08-07

- Fixed a "case has int tests, but tested expression is not primitive" performance warning in the invocation-scope classifier by inlining the test-var count as a primitive long in the case test position.
- Eliminated all `*warn-on-reflection*` warnings in the project's own source, build, and test code (the only remaining reflection warnings come from the `clojure.data.xml` dependency).
- Added clj-kondo config imports from dependencies (Babashka.fs, http-kit, rewrite-clj, taoensso.encore), ignored the clj-kondo cache, and added a `dev/user.clj` + `.nrepl.edn` setup that enables `*warn-on-reflection*` for REPL work.
- Added `bb test` / `bb test:core` / `bb test:kaocha` / `bb test:build` / `bb test:release` tasks wrapping each CI-aligned test slice as a shell invocation.

## [0.1.50] - 2026-07-07

- Fixed CLI failure-detail serialization for pathological failure data: `.scry-results/*.edn` normalization is now bounded and cycle-safe, Throwable data is serialized through a bounded shape, and post-run result-file diagnostic failures preserve the test-derived outcome/summary while adding bounded top-level `:scry.cli/diagnostic-error` metadata and empty `:result-files` instead of collapsing the run into `:scry.cli/runner-error`.

## [0.1.48] - 2026-06-30

- Fixed the `scry.cli` runner collapsing an entire run into `:scry.cli/runner-error` (with an empty diagnostic, no summary, and no `.scry-results`) when a test emitted output or activity from threads scry's per-test capture does not own (e.g. native/JNI background threads or direct `System.err` writes). Output routing is now contained and thread-safe, per-var Throwables are contained as errors so the run still completes with a normal pass/fail summary, and any genuine runner-level error now carries a non-empty message plus the underlying exception.

## [0.1.45] - 2026-06-24

- Fixed `cli/run` (`clojure -X`) crashing with an argument error when invoked with no `:exec-args` or key-value overrides; `clojure -X:alias` (alias supplies only `:exec-fn`) passes `nil` to the exec fn, which is now treated as an empty options map.

## [0.1.43] - 2026-06-24

- **Breaking (`-m` Kaocha mode):** `scry.cli --runner kaocha` is now a drop-in for Kaocha's own CLI — scry consumes only its own flags and forwards everything else verbatim to Kaocha. Removed `-m --focus`, `--kaocha-opt`, and `--suite`/`-s`/`--suites`; use plain Kaocha flags/positionals instead. Malformed Kaocha options surface as runner/load errors rather than argument errors. `-X` `:suite`/`:suites`/`:kaocha-extra` API and core mode are unchanged; adapter gains a `-m`-only `:kaocha-argv` option.
- Kaocha load failures now emit a `suite-error-1` progress label; CLI writes a `.scry-results/` stderr pointer for any failure and, for load errors, the failing message and root-cause class/message inline.
- Kaocha's `Randomized with --seed N` stdout is captured and surfaced as structured `:summary :seed`; CLI prints it after the summary on failing runs.
- `--help` is now runner-sensitive: core mode shows only core selector options, Kaocha mode shows only Kaocha options/positionals, no/unknown runner shows the combined annotated help.
- Added a generated API reference at `doc/API.md`; regenerate with `bb api-docs`, verify with `bb api-docs --check`.
- CLI now always emits `No tests run — scry CLI error outcome: <kind>` on stdout for `:scry.cli/runner-error` and `:scry.cli/argument-error` outcomes. Supplementary human output only: `:summary` stays `nil`, exit codes, `:scry.cli/outcome-kind`, and `.scry-results/*.edn` are unchanged.

## [0.1.28] - 2026-06-04

- Added machine-readable CLI outcome classification via `:scry.cli/outcome-kind` on `run-cli`/`clojure -X` outcomes and non-zero ex-data, distinguishing pass, argument error, runner error, synthetic load error, test failure, unknown result, and zero-test outcomes without parsing stderr.
- Fixed CLI progress and `.scry-results/` handling for synthetic suite-level failing/erroring entries without concrete vars, writing deterministic files such as `suite-error-1.edn` instead of crashing on nil `:var` values.

## [0.1.26] - 2026-06-04

- Fixed nested/reentrant in-process capture so nested `scry`, optional Kaocha, and raw `clojure.test` runs no longer leak inner events or output into an enclosing `scry` result, while preserving inner raw `clojure.test` assertion counters.
- Added `scry.cli` command-line entry points for `clojure -M -m` and `clojure -X` runs, with live per-test-var progress, stdout summaries, non-zero exits for failures/errors/no executable tests, and detailed `.scry-results/*.edn` files for failed or erroring vars.
- Added command-line selector support for core `clojure.test` dirs, namespaces, vars, and namespace patterns, plus optional Kaocha CLI mode for suite/config/fallback options when the Kaocha adapter is on the classpath.
- Added an optional `org.hugoduncan/scry-kaocha` adapter artifact built from `src-kaocha`, released at the same version as `org.hugoduncan/scry`, with release builds/deploys/GitHub Releases now carrying both jars while keeping the core jar free of Kaocha code and dependencies.
- Added public Maven POM metadata for both `org.hugoduncan/scry` and `org.hugoduncan/scry-kaocha`, including project descriptions, project URL, EPL-2.0 license metadata, SCM metadata, and maintainer/developer metadata for Clojars consumers.
- Added Babashka release tasks and a GitHub Actions release workflow for safe dry-run verification, strict `v0.1.<git-count>` tag publishing, Clojars deploy, and GitHub Release creation.
- Added a GitHub Actions CI workflow for pull requests and pushes to `master` that runs formatting checks, Clojure linting, core tests, optional Kaocha adapter tests, focused build checks, and the jar build.
- Added a `tools.build` jar workflow with `clojure -T:build jar` for the `org.hugoduncan/scry` artifact, using Git-derived `0.1.<git-revcount>` versions and core-only packaging that excludes the optional Kaocha adapter.
- Updated `scry.kaocha/run` to load project `tests.edn` suites by default when present, falling back to the synthetic `:unit` suite only when no Kaocha config file exists.
- Added REPL suite selection for the Kaocha adapter via `:suite` and `:suites`, including exact suite-id matching, unique string/name fallback matching, and clear `ex-info` errors for conflicting, invalid, unknown, or ambiguous selectors.
- Preserved supplied full Kaocha configs passed with `:config` while still supporting suite selection and quiet structured scry output defaults.
- Changed test result maps to use `:results` as the canonical formatted collection, with detail selected by invocation scope.
- Broad suite and multi-test runs now default to compact failing/erroring entries with assertion summaries and no captured output.
- Single-namespace runs now return entries for every executed test var with full assertion details, including passing assertions, and no captured output by default.
- Single-var runs now return the executed var with full assertion details plus captured `:out` and `:err` by default.
- Added per-scope `:result-format` customization for top-level keys, entry keys, assertion inclusion, and output inclusion.
- Retained `:failures` as a compatibility collection/accessor for failing or erroring entries when included by the selected format.
