# Milestone 3 AI Usage Log

This log records only verified M3 AI-assisted activity. Each member should add and maintain their own entries. Do not copy M2 history into this file or claim human review, adoption, or verification without evidence.

## Jagtar Singh (2023266)

### M3-JS-01 — Phase 1 M-C, M-D, dashboard, and quality preparation

- **Date:** 2026-12-06
- **Module / deliverables:** M-C cache, M-D circuit breaker, dashboard, SE423/SQA Phase 1 evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session; confirmation required.
- **Purpose and activity:** Review Jagtar-owned Phase 1 work, add regression coverage for cache identity precedence, locale-independent Cache-Control handling, single-flight failure behavior, and half-open probe limits; correct confirmed defects and improve dashboard unavailable/error states and route wording. Refine Jagtar's M2 cases into an M3 execution checklist and update only his M3 evidence, GQM questions, and code-smell candidates.
- **Material generated and retained:** Regression tests in `CachingUpstreamClientTest` and new `CircuitBreakerProbeBudgetTest`; fixes in `CacheKey`, `CachingUpstreamClient`, and `HalfOpenState`; dashboard changes in `dashboard.js` and `index.html`; Jagtar's Phase 1 rows in the M3 SE423/SQA documents; this log entry.
- **Human modifications / review:** No independent human edits, review, or approval are evidenced in this session. Jagtar should review and confirm the adopted changes before submission.
- **Verification performed:** The initial targeted run had 5 failures across 18 tests. After fixes, the targeted 18 tests passed. The full Maven test phase passed with 179 tests, 0 failures, 0 errors, and 3 skipped. `mvn -q checkstyle:check` and `node --check` passed. No live dashboard run or peer review is claimed.
- **Commands:** `mvn -q -pl gateway-core -Dtest=CachingUpstreamClientTest,CircuitBreakerProbeBudgetTest -Dnet.bytebuddy.experimental=true test`; `mvn -q -Dnet.bytebuddy.experimental=true test`; `mvn -q checkstyle:check`; `node --check gateway-app\src\main\resources\static\dashboard.js`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/cache/CacheKey.java`; `gateway-core/src/main/java/com/mag/core/upstream/impl/CachingUpstreamClient.java`; `gateway-core/src/main/java/com/mag/core/resilience/impl/HalfOpenState.java`; `gateway-core/src/test/java/com/mag/core/upstream/impl/CachingUpstreamClientTest.java`; `gateway-core/src/test/java/com/mag/core/resilience/CircuitBreakerProbeBudgetTest.java`; `gateway-app/src/main/resources/static/dashboard.js`; `gateway-app/src/main/resources/static/index.html`; `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** None for this worktree change at the time of this entry.
- **Open confirmation:** Confirm the exact model/version if available, human review/adoption, and peer reviewer/PR details when those exist.
