# Milestone 3 AI Usage Log

This log records only verified M3 AI-assisted activity. Each member should add and maintain their own entries. Do not copy M2 history into this file or claim human review, adoption, or verification without evidence.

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

## Ahmad Nawaz (2023085)

### M3-AN-01 - Phase 1 M-A pipeline, forwarding and CI preparation

- **Date:** 2026-12-07
- **Module / deliverables:** M-A proxy pipeline response/forwarding boundaries and Maven CI Java runtime.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. The exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Review the AN-owned M-A forwarding path, identify the cacheable response-framing defect recorded during M-C live verification, add focused red/green coverage, strip hop-by-hop headers at the upstream and servlet boundaries, and align the workflow runtime with Java 24.
- **Merge failure correction:** PR #11's Java 24 Maven run failed because `RequestIdFilter` used `UUID` without `java.util.UUID` import. Restored the missing import and reran the local AN verification scope.
- **Material generated and retained:** Changes in `ForwardFilter`, `SimpleHttpUpstreamClient`, `GatewayServletEntryPoint`, `ForwardFilterTest`, `GatewayIntegrationTest`, and `.github/workflows/maven-tests.yml`; this AI-log entry; AN Phase 1 rows in the M3 SE423 and SE431 documents.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The changes are uncommitted at the time of this entry. Ahmad Nawaz must review the diff and provide or obtain the planned peer reviewer/PR evidence.
- **Verification performed:** The AN focused core `ForwardFilterTest` run passed 3/3. The app integration/HTTP contract run passed 8/8. The full Maven test phase passed 163 core tests and 20 app tests (183 total): 180 passed, 3 skipped, 0 failures and 0 errors. The workflow change itself has not been exercised by a genuine GitHub Actions run.
- **Post-merge failure verification:** PR #11 failed at gateway-core compilation because `RequestIdFilter` referenced `UUID` without import. After restoring `java.util.UUID`, the focused request-ID/forwarding run passed 6/6 and the current worktree full Maven suite passed 72 tests: 69 passed, 3 skipped, 0 failures and 0 errors. A genuine GitHub Actions rerun is still required.
- **Commands / versions:** OpenJDK 21.0.13.1. `mvn -B -ntp -pl gateway-core -Dtest=ForwardFilterTest -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp -pl gateway-app -am -Dtest=GatewayIntegrationTest,SimpleHttpUpstreamClientLspContractTest -Dsurefire.failIfNoSpecifiedTests=false -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/filter/impl/ForwardFilter.java`; `gateway-core/src/test/java/com/mag/core/filter/impl/ForwardFilterTest.java`; `gateway-app/src/main/java/com/mag/app/upstream/SimpleHttpUpstreamClient.java`; `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java`; `gateway-app/src/test/java/com/mag/app/GatewayIntegrationTest.java`; `.github/workflows/maven-tests.yml`; `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** None at the time of this entry.
- **Open confirmation:** Confirm the exact AI model/version, human adoption/review, commit/PR, reviewer, and a real Actions run on the candidate revision.

### M3-AN-02 - Phase 2 M-A refactoring and injected failures

- **Date:** 2026-12-07
- **Module / deliverables:** M-A HTTP header policy, forwarding/servlet refactoring, and upstream failure evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Centralize duplicated hop-by-hop HTTP-header handling under an AN-owned core utility and add local transport-failure regression coverage for timeout and unavailable upstream scenarios.
- **Material generated and retained:** `HeaderPolicy.java`, `HeaderPolicyTest.java`, refactoring in `ForwardFilter.java`, `SimpleHttpUpstreamClient.java`, and `GatewayServletEntryPoint.java`, timeout/unavailable tests in `SimpleHttpUpstreamClientLspContractTest.java`, AN Phase 2 rows in the M3 SE423 and SE431 documents.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The work is uncommitted at the time of this entry. Ahmad Nawaz must review/adopt it and obtain the planned Jagtar peer review.
- **Verification performed:** Targeted core tests passed 8/8; targeted app tests passed 9/9. The current branch full Maven test phase passed 76 tests: 73 passed, 3 skipped, 0 failures and 0 errors. The timeout fixture used 50 ms against a 300 ms delayed response; the unavailable fixture used a stopped local HttpServer.
- **Commands / versions:** OpenJDK 21.0.13.1. `mvn -B -ntp -pl gateway-core -Dtest=HeaderPolicyTest,ForwardFilterTest,RequestIdFilterTest -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp -pl gateway-app -am -Dtest=SimpleHttpUpstreamClientLspContractTest,GatewayIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false -Dnet.bytebuddy.experimental=true test`; `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`.
- **Related files:** `gateway-core/src/main/java/com/mag/core/http/HeaderPolicy.java`; `gateway-core/src/test/java/com/mag/core/http/HeaderPolicyTest.java`; `gateway-core/src/main/java/com/mag/core/filter/impl/ForwardFilter.java`; `gateway-app/src/main/java/com/mag/app/upstream/SimpleHttpUpstreamClient.java`; `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java`; `gateway-app/src/test/java/com/mag/app/upstream/SimpleHttpUpstreamClientLspContractTest.java`; M3 construction/SQA documents.
- **Commit / PR:** None at the time of this entry.
- **Open confirmation:** Confirm exact AI model/version, human adoption/review, commit/PR, integrated-candidate rerun and peer reviewer.

### M3-AN-03 - Phase 3 M-A test execution, coverage and GQM evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-A final verification data, coverage, Checkstyle triage, CI evidence, and GQM preparation.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Execute the candidate Maven verification lifecycle, extract actual module coverage, run static Checkstyle analysis, summarize PR #11 CI failure and correction, and add AN-only M-A GQM/test evidence without claiming a final integrated candidate.
- **Material generated and retained:** Phase 3 rows in the M3 construction and SQA documents, AN GQM subsection, JaCoCo reports under `gateway-core/target/site/jacoco/jacoco.xml` and `gateway-app/target/site/jacoco/jacoco.xml`, this log entry.
- **Human modifications / review:** No independent human edits or peer review are evidenced. The verification is branch-local and uncommitted. Ahmad Nawaz must confirm adoption and obtain review/PR evidence.
- **Verification performed:** Candidate `59a2f5fe455614de684c2a3efab5abd0ff6df90c` with local Java 21 ran `mvn clean verify`: gateway-core 165 tests (162 passed, 3 skipped), gateway-app 22 tests (22 passed), 187 total (184 passed, 3 skipped), 0 failures/errors. JaCoCo core line coverage was 90.81% (899/990) and app line coverage 64.52% (311/482); both checks met. `mvn checkstyle:check` had 0 violations and warnings for AN-adjacent cyclomatic complexity 12 in `GatewayServletEntryPoint.handle()` and `SimpleHttpUpstreamClient.execute()`.
- **Commands / versions:** Apache Maven 3.9.11, OpenJDK 21.0.13.1 locally. `mvn -B -ntp clean verify -Dnet.bytebuddy.experimental=true`; `mvn -B -ntp checkstyle:check`.
- **CI evidence:** PR #11 Java 24 run `47700086329/job/146241908479` failed before tests because `RequestIdFilter` lacked `java.util.UUID`. The import was corrected; a genuine rerun on the corrected PR/final candidate remains required.
- **Commit / PR:** Branch candidate `59a2f5f`; no PR merge or final integrated commit was verified.
- **Open confirmation:** Confirm exact AI model/version, Java 24 rerun, final candidate commit, peer review and PR status.

### M3-AN-04 - Phase 4 M-A documentation and submission evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-A reproducible setup, README/build guidance, final contribution/Q&A evidence and M3 consistency review.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Update the README and AN-owned M3 entries with exact mock/PostgreSQL startup paths, Maven verification command, Java 21 local versus Java 24 CI distinction, AN contribution, design decision, test/refactor/failure evidence and unresolved final-candidate limitations.
- **Material generated and retained:** README prerequisite/build updates; AN Phase 4 reproducible-demo, contribution and final-status rows in the construction report; AN presentation and consistency entries in the SQA report; this log entry.
- **Human modifications / review:** No independent human edits or peer review are evidenced. Ahmad Nawaz must verify the setup instructions and adopted evidence against the final candidate.
- **Verification performed:** `git diff --check` is used for documentation/worktree validation. No PDF build or live final-candidate demonstration was executed in this Phase 4 pass. Branch-local Maven verification remains 184 passed / 187 total tests, 3 skipped, 0 failures/errors; core and app JaCoCo line coverage remain 90.81% and 64.52%.
- **Commands / versions:** Apache Maven 3.9.11 and local OpenJDK 21.0.13.1 for verification evidence; GitHub Actions workflow target is Temurin Java 24.
- **Related files:** `README.md`; `.github/workflows/maven-tests.yml`; `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`.
- **Commit / PR:** No Phase 4 commit or PR created.
- **Open confirmation:** Confirm exact AI model/version, final candidate, JDK 24 rerun, peer review, PDF compilation and rehearsal status.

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

### M3-JS-03 — Phase 3 integrated-candidate verification and evidence

- **Date:** 2026-12-07
- **Module / deliverables:** M-C/M-D final test evidence; static-analysis triage; risk register, CAPA and SCM evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Reconcile the integrated `main` candidate with the M3 execution plan, inspect generated Surefire/JaCoCo/Checkstyle/SpotBugs reports, classify each analysis finding, and record verified CI/PR/review/tag evidence without changing implementation code or another member's code.
- **Material generated and retained:** Dated machine reports under `docs/static-analysis/raw/m3-2026-12-07/` and `docs/test-results/m3-2026-12-07/`; `docs/static-analysis/m3-static-analysis-report.md`; `docs/scm/m3-scm-evidence.md`; updated `docs/risk-register.md`; Jagtar's Phase 3 rows in the M3 SE423/SQA documents; this entry.
- **Human modifications / review:** No independent human edits or review of this evidence are recorded yet. Deferred findings, skipped tests, missing inspection evidence, and the successful-cacheable-response verification gap remain explicitly open with owners.
- **Verification performed:** On candidate `b7813301f582a331b165d3ff89f03f22d5777b8b`, Maven verification passed 187 tests (184 passed, 3 skipped, 0 failures/errors). JaCoCo reported 90.81% line and 79.84% branch coverage for `gateway-core`, and 64.52% line and 43.59% branch coverage for `gateway-app`; the configured 60% gate passed. Checkstyle reported 4 warnings. SpotBugs reported 11 core and 3 app findings; the report goal succeeded, while `spotbugs:check` failed on those findings. GitHub Actions run #19 passed on the same candidate.
- **Commands / versions:** Apache Maven 3.9.11; Eclipse Temurin JDK 21.0.13.1+2-LTS; Checkstyle Maven plugin 3.5.0 / engine 9.3; SpotBugs Maven plugin 4.8.6.4 / engine 4.8.6; JaCoCo 0.8.12. `mvn -B -ntp clean verify`; `mvn -B -ntp -pl gateway-core,gateway-app checkstyle:check`; `mvn -B -ntp -pl gateway-core,gateway-app spotbugs:spotbugs`; `mvn -B -ntp -pl gateway-core,gateway-app spotbugs:check`.
- **Commit / PR:** Candidate is the merged `main` revision `b781330`; this evidence branch has not been committed or opened as a PR.
- **Open confirmation:** Jagtar should review the evidence and retain the documented owner follow-ups. AA/AN should disposition their findings and evidence gaps. The exact model/version is unavailable.

### M3-JS-04 — Phase 4 candidate reconciliation and demo rehearsal

- **Date:** 2026-12-07
- **Module / deliverables:** Phase 4 candidate verification, sanitized reports, SCD/SQA consistency, SCM/risk updates and live demo evidence.
- **AI tool / model version:** AI assistant using Copilot SDK in VS Code. Exact underlying model and version are not exposed in this session.
- **Purpose and activity:** Start Phase 4 on a fresh branch from the latest fetched `main` after confirming PR #15 had already merged the Phase 3 evidence. Rerun the integrated build and static analysis on candidate `61fa222`; refresh the dated Surefire and static-analysis report copies while removing machine-specific environment properties/paths; reconcile documentation and attempt the mock-profile dashboard, proxy, cache and timeout demo. In the follow-up, complete only Jagtar-owned Phase 4 rows and written Q&A preparation; AN/AA sections and application source remain untouched.
- **Material generated and retained:** Sanitized Surefire XML reports under `docs/test-results/m3-2026-12-07/`; path-redacted Checkstyle, SpotBugs and JaCoCo report copies under `docs/static-analysis/raw/m3-2026-12-07/`; updates to Jagtar-owned M3 SCD/SQA sections (including Phase 0 evidence gap, M-C/M-D status, demo commands/results and written Q&A prep), `docs/static-analysis/m3-static-analysis-report.md`, `docs/scm/m3-scm-evidence.md`, `docs/risk-register.md`, and this entry. No application source code was changed.
- **Human modifications / review:** The user selected a fresh branch from latest `main`; the work is on `feature/js-m3-phase4-current`, based on `61fa22223122a1ed891ab534dd2249b77299edf2`. No independent human review of this Phase 4 work is recorded. Ahmad's approval on PR #15 applies to the Phase 3 evidence, not this update.
- **Verification performed:** `mvn -B -ntp clean verify` passed on `61fa222`: 187 tests (184 passed, 3 skipped, 0 failures/errors); JaCoCo core line/branch coverage 90.81%/79.84%, app 64.52%/43.59%. GitHub Actions Run #29 passed on the same commit. Checkstyle produced 4 warnings and 0 violations. `spotbugs:spotbugs` reported 11 core and 3 app findings; `spotbugs:check` failed on the 11 core findings and stopped before the app check. Live mock-profile checks loaded `/` with HTTP 200 and `/api/slow` returned HTTP 504; `/api/fast` and `/api/cacheable` returned HTTP 200 with both `Transfer-Encoding: chunked` and `Content-Length`, and `curl` exited 56 while reading the body. The M-A response-framing issue is reproduced and remains assigned to AN; no fix or successful cache-hit claim is made. All 35 Surefire XML reports parse, retain their suite/test-case results, and contain no checked local path/property markers. The two LaTeX documents' environment nesting and `git diff --check` pass; no LaTeX compiler is installed. Written Jagtar Q&A preparation is added, but no oral rehearsal is claimed.
- **Commands / versions:** Apache Maven 3.9.11; Maven verification used Eclipse Temurin JDK 21.0.13.1+2-LTS; the live mock-profile Java processes ran on JDK 24. Checkstyle Maven plugin 3.5.0 / engine 9.3; SpotBugs Maven plugin 4.8.6.4 / engine 4.8.6; JaCoCo 0.8.12. `mvn -B -ntp clean verify`; `mvn -B -ntp -pl gateway-core,gateway-app checkstyle:check spotbugs:spotbugs`; `mvn -B -ntp -pl gateway-core,gateway-app spotbugs:check`; `curl.exe -sS -i --max-time 8 http://localhost:8080/api/fast`; `curl.exe -sS -i --max-time 8 http://localhost:8080/api/cacheable`; `curl.exe -sS -i --max-time 12 http://localhost:8080/api/slow`.
- **Related files:** `docs/Milestone 3/Software construction and Development.tex`; `docs/Milestone 3/Software Quality Assurance.tex`; `docs/static-analysis/m3-static-analysis-report.md`; `docs/scm/m3-scm-evidence.md`; `docs/risk-register.md`; `docs/test-results/m3-2026-12-07/`; `docs/static-analysis/raw/m3-2026-12-07/`.
- **Commit / PR:** Candidate base `61fa222`; no Phase 4 commit or PR created.
- **Open confirmation:** Confirm the exact model/version if available; arrange substantive peer review; have AN resolve the reproduced response-framing defect; complete the individual demo rehearsal and PDF review; verify the exact submission deadline and any approved baseline tag.
