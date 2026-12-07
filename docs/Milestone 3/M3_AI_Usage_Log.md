# Milestone 3 AI Usage Log

This log records only verified M3 AI-assisted activity. Each member should add and maintain their own entries. Do not copy M2 history into this file or claim human review, adoption, or verification without evidence.

<<<<<<< Updated upstream
=======
## Status reconciliation - 2026-12-07

The owner entries below preserve their original dates and branch/test snapshots. Subsequent repository history shows PRs #9--#17 merged to `main`, with PR #17 producing candidate `0d8cbe66b8f8058d300d1feba09d957be6a127aa`. Therefore, statements below that work was uncommitted/no PR describe the status at the time of those entries, not the current merge status. Current local verification of the merged candidate is 205 tests (204 passed, 1 skipped, 0 failures/errors), on Eclipse Temurin JDK 21.0.13.1 and Maven 3.9.9. The skipped test requires Docker/PostgreSQL. This is not a verified GitHub Actions result for PR #17. Do not interpret historical test/coverage values as measurements of the final merged candidate.

## Anamta Akmal (2023113)

### M3-AA-01 - Phases 1-4 M-B/M-E implementation and SQA evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-B rate-limit algorithms and key extraction; M-E configuration validation, admin updates, PostgreSQL persistence and migration; AA-owned M3 SQA/RTM evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. The exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Complete the AA-owned M-B/M-E work in the execution plan, replace the three skipped rate-limit contracts with implementations, add boundary/negative-input and persistence tests, connect active admin mutations to the configured persistence adapter, refactor the complex `ConfigValidator`, and reconcile existing M3 evidence documents with actual local results.
- **Material generated and retained:** Rate-limit algorithm/key-extractor implementation and tests; `ConfigurationPersistence`, in-memory and PostgreSQL adapters, persisted snapshot model and Flyway V2 migration; admin validation changes/tests; updates to the existing M3 SCD, SQA, risk, static-analysis, SCM and AI-log documents; sanitized Surefire, JaCoCo, Checkstyle and SpotBugs XML under the existing dated evidence folders.
- **Human modifications / review:** No independent human edit, peer review or approval is evidenced. The changes remain uncommitted on `feature/aa-m3-phase1`, based on `main` at `7bd87f3`; no PR or CI run exists for this worktree.
- **Verification performed:** `mvn -B -ntp clean verify` passed under Eclipse Temurin JDK 21.0.13.1 with 205 tests (204 passed, 0 failures/errors, 1 skipped). JaCoCo line coverage: core 91.20% (1,047/1,148), app 74.01% (484/654); branch coverage: core 78.23%, app 57.80%. The Java 24 workflow test command also passed with `-Dnet.bytebuddy.experimental=true`. Checkstyle: 0 violations, 3 complexity warnings. SpotBugs: 11 core and 5 app findings; the report goals succeeded and both configured `spotbugs:check` goals failed. The PostgreSQL Testcontainers integration test was skipped because Docker is unavailable; live database migration/round-trip behavior is not verified.
- **Commands / versions:** Apache Maven 3.9.11; Eclipse Temurin JDK 21.0.13.1 for `mvn -B -ntp clean verify` and static analysis; Oracle JDK 24.0.2 for `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`; JaCoCo 0.8.12; Checkstyle Maven plugin 3.5.0 / engine 9.3; SpotBugs Maven plugin 4.8.6.4 / engine 4.8.6.
- **Commit / PR:** None. No commit, PR, peer review, merge or release tag is claimed.
- **Open confirmation:** Run the PostgreSQL integration test in a Docker-enabled environment, obtain peer review, create a reviewed PR if the team approves, rerun CI on the proposed commit, and confirm the exact deadline/submission and PDF review status.

### M3-AA-02 - Phase 4 evidence reconciliation and submission checklist

- **Date:** 2026-12-07
- **Module / deliverables:** Existing M3 Software Construction and Development report, Software Quality Assurance report, and this shared AI usage log.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Reconcile stale candidate/merge claims in the existing M3 reports to repository history; report current local test and coverage evidence; make all 17 requirement traceability entries explicit; distinguish measured results from unverified inspection, CI, database, demo, PDF, and presentation gates; and add a submission checklist mapped to SE423/SE431 deliverables.
- **Material generated and retained:** Documentation updates only in the two existing M3 `.tex` reports and this log. No source code or additional README/report file was created.
- **Human modifications / review:** No independent human review or approval of this documentation update is evidenced.
- **Verification performed:** Used the existing dated Surefire, JaCoCo, Checkstyle and SpotBugs reports and the repository merge history. The recorded local clean verification on `0d8cbe6` is 205 tests (204 passed, 1 skipped); core line/branch coverage 91.20%/78.23%, app 74.01%/57.80%. The Docker-dependent PostgreSQL integration test remains skipped. The documented HTTP framing regression test covers an unauthorized 401 response, not a successful cacheable response.
- **Commit / PR:** No commit or PR was created for this documentation update. PR #17 is the merge that produced the candidate described above.
- **Open confirmation:** Run/retain the final candidate Actions result; run PostgreSQL migration/round-trip tests with Docker; verify successful-route response body and headers; confirm inspection/review and official submission deadline; compile and visually inspect PDFs; record individual Q&A and upload receipt.

>>>>>>> Stashed changes
## Ahmad Nawaz (2023085)

### M3-AN-01 - Phase 1 M-A pipeline, forwarding and CI preparation

- **Date:** 2026-12-07
- **Module / deliverables:** M-A proxy pipeline response/forwarding boundaries and Maven CI Java runtime.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. The exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Review the AN-owned M-A forwarding path, identify the cacheable response-framing defect recorded during M-C live verification, add focused red/green coverage, strip hop-by-hop headers at the upstream and servlet boundaries, and align the workflow runtime with Java 24.
- **Merge failure correction:** PR #11's Java 24 Maven run failed because `RequestIdFilter` used `UUID` without `java.util.UUID` import. Restored the missing import and reran the local AN verification scope.
- **Material generated and retained:** Changes in `ForwardFilter`, `SimpleHttpUpstreamClient`, `GatewayServletEntryPoint`, `ForwardFilterTest`, `GatewayIntegrationTest`, and `.github/workflows/maven-tests.yml`; this AI-log entry; AN Phase 1 rows in the M3 SE423 and SE431 documents.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The original worktree changes were subsequently committed as `2ac553d` and `c5f1c4a`; commit history does not establish independent review or adoption review.
- **Verification performed:** The AN focused core `ForwardFilterTest` run passed 3/3. The app integration/HTTP contract run passed 8/8. The full Maven test phase passed 163 core tests and 20 app tests (183 total): 180 passed, 3 skipped, 0 failures and 0 errors. The workflow change itself has not been exercised by a genuine GitHub Actions run.
- **Post-merge failure verification:** PR #11 failed at gateway-core compilation because `RequestIdFilter` referenced `UUID` without import. After restoring `java.util.UUID`, the focused request-ID/forwarding run passed 6/6; the intermediate full Maven run at that point passed 72 tests: 69 passed, 3 skipped, 0 failures and 0 errors. The later candidate verification is recorded under M3-AN-03. A genuine Java 24 GitHub Actions rerun is still required.
- **Commands / versions:** OpenJDK 21.0.13.1. `mvn -B -ntp -pl gateway-core -Dtest=ForwardFilterTest -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp -pl gateway-app -am -Dtest=GatewayIntegrationTest,SimpleHttpUpstreamClientLspContractTest -Dsurefire.failIfNoSpecifiedTests=false -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/filter/impl/ForwardFilter.java`; `gateway-core/src/test/java/com/mag/core/filter/impl/ForwardFilterTest.java`; `gateway-app/src/main/java/com/mag/app/upstream/SimpleHttpUpstreamClient.java`; `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java`; `gateway-app/src/test/java/com/mag/app/GatewayIntegrationTest.java`; `.github/workflows/maven-tests.yml`; `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** Commits `2ac553d` and `c5f1c4a`; no verified corrected Java 24 Actions pass or independent peer review is recorded here.
- **Open confirmation:** Confirm the exact AI model/version, independent review/reviewer, and a real Actions run on the corrected candidate revision.

### M3-AN-02 - Phase 2 M-A refactoring and injected failures

- **Date:** 2026-12-07
- **Module / deliverables:** M-A HTTP header policy, forwarding/servlet refactoring, and upstream failure evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Centralize duplicated hop-by-hop HTTP-header handling under an AN-owned core utility and add local transport-failure regression coverage for timeout and unavailable upstream scenarios.
- **Material generated and retained:** `HeaderPolicy.java`, `HeaderPolicyTest.java`, refactoring in `ForwardFilter.java`, `SimpleHttpUpstreamClient.java`, and `GatewayServletEntryPoint.java`, timeout/unavailable tests in `SimpleHttpUpstreamClientLspContractTest.java`, AN Phase 2 rows in the M3 SE423 and SE431 documents.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The original worktree change was subsequently committed as `d66e493`; commit history does not establish independent review.
- **Verification performed:** Targeted core tests passed 8/8; targeted app tests passed 9/9. The current branch full Maven test phase passed 76 tests: 73 passed, 3 skipped, 0 failures and 0 errors. The timeout fixture used 50 ms against a 300 ms delayed response; the unavailable fixture used a stopped local HttpServer.
- **Commands / versions:** OpenJDK 21.0.13.1. `mvn -B -ntp -pl gateway-core -Dtest=HeaderPolicyTest,ForwardFilterTest,RequestIdFilterTest -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp -pl gateway-app -am -Dtest=SimpleHttpUpstreamClientLspContractTest,GatewayIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/http/HeaderPolicy.java`; `gateway-core/src/test/java/com/mag/core/http/HeaderPolicyTest.java`; `gateway-core/src/main/java/com/mag/core/filter/impl/ForwardFilter.java`; `gateway-app/src/main/java/com/mag/app/upstream/SimpleHttpUpstreamClient.java`; `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java`; `gateway-app/src/test/java/com/mag/app/upstream/SimpleHttpUpstreamClientLspContractTest.java`; M3 construction/SQA documents.
- **Commit / PR:** Refactor and related tests are committed as `d66e493`; no independent review or PR status is verified here.
- **Open confirmation:** Confirm exact AI model/version, independent peer review, and integrated-candidate/CI rerun.

### M3-AN-03 - Phase 3 M-A test execution, coverage and GQM evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-A final verification data, coverage, Checkstyle triage, CI evidence, and GQM preparation.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Execute the candidate Maven verification lifecycle, extract actual module coverage, run static Checkstyle analysis, summarize PR #11 CI failure and correction, and add AN-only M-A GQM/test evidence without claiming a final integrated candidate.
- **Material generated and retained:** Phase 3 rows in the M3 construction and SQA documents, AN GQM subsection, JaCoCo reports under `gateway-core/target/site/jacoco/jacoco.xml` and `gateway-app/target/site/jacoco/jacoco.xml`, this log entry.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The code candidate is `59a2f5f`; Phase 3 evidence was documented in `db7e26e`. Those commits do not establish independent review or a final release candidate.
- **Verification performed:** Candidate `59a2f5fe455614de684c2a3efab5abd0ff6df90c` with local Java 21 ran `mvn clean verify`: gateway-core 165 tests (162 passed, 3 skipped), gateway-app 22 tests (22 passed), 187 total (184 passed, 3 skipped), 0 failures/errors. JaCoCo core line coverage was 90.81% (899/990) and app line coverage 64.52% (311/482); both checks met. `mvn checkstyle:check` had 0 violations and warnings for AN-adjacent cyclomatic complexity 12 in `GatewayServletEntryPoint.handle()` and `SimpleHttpUpstreamClient.execute()`.
- **Commands / versions:** Apache Maven 3.9.11, OpenJDK 21.0.13.1 locally. `mvn -B -ntp clean verify -Dnet.bytebuddy.experimental=true`; `mvn -B -ntp checkstyle:check`.
- **CI evidence:** PR #11 Java 24 run `47700086329/job/146241908479` failed before tests because `RequestIdFilter` lacked `java.util.UUID`. The import was corrected; a genuine rerun on the corrected PR/final candidate remains required.
- **Commit / PR:** Branch candidate `59a2f5f`; Phase 3 documentation commit `db7e26e`. No corrected Java 24 Actions pass, independent review or final release candidate is verified.
- **Open confirmation:** Confirm exact AI model/version, Java 24 rerun, final candidate identity and peer-review evidence.

### M3-AN-04 - Phase 4 M-A documentation and submission evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-A reproducible setup, README/build guidance, final contribution/Q&A evidence and M3 consistency review.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Update the README and AN-owned M3 entries with exact mock/PostgreSQL startup paths, Maven verification command, Java 21 local versus Java 24 CI distinction, AN contribution, design decision, test/refactor/failure evidence and unresolved final-candidate limitations.
- **Material generated and retained:** README prerequisite/build updates; AN Phase 4 reproducible-demo, contribution and final-status rows in the construction report; AN presentation and consistency entries in the SQA report; this log entry.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The original Phase 4 README and M3 documentation changes were committed as `316c552`; this later consolidation is not yet committed. These commits do not establish peer review.
- **Verification performed:** The local mock dashboard was opened in a browser and displayed gateway metrics and configured routes; this does not verify the persistent PostgreSQL profile. `git diff --check` is used for documentation/worktree validation. No PDF build was run. Branch-local Maven verification remains 184 passed / 187 total tests, 3 skipped, 0 failures/errors; core and app JaCoCo line coverage remain 90.81% and 64.52%.
- **Commands / versions:** Apache Maven 3.9.11 and local OpenJDK 21.0.13.1 for verification evidence; GitHub Actions workflow target is Temurin Java 24.
- **Related files:** `README.md`; `.github/workflows/maven-tests.yml`; `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** Original Phase 4 documentation is in `316c552`; the consolidation changes remain uncommitted. No PR or independent review is verified.
- **Open confirmation:** Confirm exact AI model/version, final candidate, JDK 24 rerun, peer review, PDF compilation and rehearsal status.

### M3-AN-05 - Consolidating AN evidence into shared M3 documents

- **Date:** 2026-12-07
- **Module / deliverables:** Ahmad Nawaz's M-A carry-forward evidence in the shared M3 construction, SQA and AI usage documents.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Compare the separate AN M2 materials with the shared M3 documents, carry forward only relevant and verifiable AN-owned design/test/baseline evidence, distinguish historical M2 metrics from M3 candidate results, and reconcile commit/demo status. Do not copy stale M2 placeholders or alter Anamta Akmal/Jagtar Singh sections.
- **Material generated and retained:** AN-owned sections/rows in `Software construction and Development.tex`, `Software Quality Assurance.tex`, and this log. The M2 test/coverage figures are explicitly labeled historical.
- **Human modifications / review:** Scope was confirmed by the user. No independent peer review is evidenced; the current documentation changes remain uncommitted.
- **Verification performed:** `git diff --check` passed; the changed paths are limited to the three shared M3 documents. A LaTeX compiler was not available in the environment, so PDF compilation was not verified.
- **Commit / PR:** None for this consolidation.
- **Open confirmation:** Review the merged M3 entries against the final submission revision and compile both LaTeX documents when a compiler is available.

## Jagtar Singh (2023266)

### M3-JS-01 — Phase 1 M-C, M-D, dashboard, and quality preparation

- **Date:** 2026-12-06
- **Module / deliverables:** M-C cache, M-D circuit breaker, dashboard, SE423/SQA Phase 1 evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session; confirmation required.
- **Purpose and activity:** Review Jagtar-owned Phase 1 work, add regression coverage for cache identity precedence, locale-independent Cache-Control handling, single-flight failure behavior, and half-open probe limits; correct confirmed defects and improve dashboard unavailable/error states and route wording. Refine Jagtar's M2 cases into an M3 execution checklist and update only his M3 evidence, GQM questions, and code-smell candidates.
- **Material generated and retained:** Regression tests in `CachingUpstreamClientTest`, `CircuitBreakerProbeBudgetTest`, and new `CircuitBreakerTimeoutBoundaryTest`; fixes in `CacheKey`, `CachingUpstreamClient`, and `HalfOpenState`; dashboard changes in `dashboard.js` and `index.html`; Jagtar's Phase 1 rows/checklist in the M3 SE423/SQA documents; this log entry.
- **Human modifications / review:** No independent human edits are evidenced. PR #9 for the preceding Phase 1 changes was approved by Ahmad Nawaz and merged to `main` on 2026-12-06; this follow-up test/evidence is not included in PR #9. The planned AA review and a PR for this follow-up remain pending. Jagtar should review and confirm the adopted changes.
- **Verification performed:** The initial targeted run had 5 failures across 18 tests. After fixes, the targeted 18 tests passed; the full Maven test phase ran 181 tests: 178 passed, 0 failures, 0 errors, and 3 skipped. The new open-timeout boundary test passed. The full test command skipped JaCoCo instrumentation because the configured JaCoCo 0.8.12 agent reports unsupported JDK 24 class-file version 68. `mvn -q checkstyle:check` and `node --check` passed. Live mock-profile browser verification loaded the dashboard, authenticated metrics and route table; `/api/slow` returned 504 in about 5 seconds against its 10-second dummy endpoint. `/api/cacheable` returned HTTP 200 headers including both `Transfer-Encoding: chunked` and `Content-Length: 50`, then `curl` exited 56 when the JSON body appeared where a chunk length was expected; the browser tester remained pending. The M-A response writer was not changed.
- **Commands:** `mvn -q -pl gateway-core -Dtest=CircuitBreakerTimeoutBoundaryTest -Dnet.bytebuddy.experimental=true test`; `mvn -q -pl gateway-core -Dtest=CachingUpstreamClientTest,CircuitBreakerProbeBudgetTest -Dnet.bytebuddy.experimental=true test`; `mvn -q -Djacoco.skip=true -Dnet.bytebuddy.experimental=true test`; `mvn -q checkstyle:check`; `node --check gateway-app\src\main\resources\static\dashboard.js`; browser/curl against `http://localhost:8080` with `dummy-upstreams` at `http://localhost:9090`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/cache/CacheKey.java`; `gateway-core/src/main/java/com/mag/core/upstream/impl/CachingUpstreamClient.java`; `gateway-core/src/main/java/com/mag/core/resilience/impl/HalfOpenState.java`; `gateway-core/src/test/java/com/mag/core/upstream/impl/CachingUpstreamClientTest.java`; `gateway-core/src/test/java/com/mag/core/resilience/CircuitBreakerProbeBudgetTest.java`; `gateway-core/src/test/java/com/mag/core/resilience/CircuitBreakerTimeoutBoundaryTest.java`; `gateway-app/src/main/resources/static/dashboard.js`; `gateway-app/src/main/resources/static/index.html`; `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java` (observed blocker; not edited); `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** None for this worktree change at the time of this entry.
- **Open confirmation:** Confirm the exact model/version if available, human review/adoption, and peer reviewer/PR details when those exist.

### M3-JS-02 — Phase 2 dashboard refactoring and M-C/M-D robustness evidence

- **Date:** 2026-12-06
- **Module / deliverables:** Dashboard route viewer, M-C cache/M-D resilience execution evidence, Phase 2 entries in the SE423 and SE431 documents.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session; confirmation required.
- **Purpose and activity:** Validate the Phase 1 dashboard code-smell candidate and separate route-table rendering from API/authentication handling without changing the displayed route data or controls. Execute the owner-scoped cache, breaker, timeout, failure-recovery and concurrency tests, and record only branch-local outcomes.
- **Material generated and retained:** `renderRouteTable()` extraction in `gateway-app/src/main/resources/static/dashboard.js`; Jagtar's Phase 2 refactoring, injected-failure and concurrency evidence in `Software construction and Development.tex`; Jagtar's Phase 2 quality evidence in `Software Quality Assurance.tex`; this log entry.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The refactor and documentation are uncommitted on `feature/js-m3-phase1-verification`; user review and the planned AA peer review remain pending.
- **Verification performed:** Focused M-C/M-D tests passed 32/32 (0 failures/errors/skips). The full Maven test phase ran 181 tests (178 passed, 3 skipped, 0 failures/errors), and `checkstyle:check` passed; JaCoCo was skipped because the configured JaCoCo 0.8.12 agent does not support JDK 24 class-file version 68. `node --check` and `git diff --check` passed. The authenticated local dashboard displayed the five route rows and their TTL/rate-limit controls after the refactor.
- **Commands / versions:** Apache Maven 3.9.11, Oracle JDK 24.0.2, Node.js v22.19.0. `mvn -q -pl gateway-core -Djacoco.skip=true -Dnet.bytebuddy.experimental=true -Dtest=CachingUpstreamClientTest,ResilientUpstreamClientTest,CircuitBreakerTest,CircuitBreakerProbeBudgetTest,CircuitBreakerTimeoutBoundaryTest test`; `mvn -q -Djacoco.skip=true -Dnet.bytebuddy.experimental=true test checkstyle:check`; `node --check gateway-app\src\main\resources\static\dashboard.js`; `git diff --check`.
- **Commit / PR:** No commit or PR for this Phase 2 work yet. Current base is `71874c4`; integration and review remain pending.
- **Open confirmation:** Confirm exact model/version if available, review/adoption, peer-review evidence, and integrated-candidate rerun.
