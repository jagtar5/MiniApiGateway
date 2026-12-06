# M3 Risk Register and CAPA Update

Audit date: 2026-12-07
Candidate reviewed: `main` at `b7813301f582a331b165d3ff89f03f22d5777b8b`
Baseline ratings and owners below are carried forward from [M1 SQA](Milestone%201/Software%20Quality%20Assurance.tex). Statuses reflect available M3 evidence; they do not imply that another member's implementation was independently inspected.

## Continuous risks

| ID | Risk | Initial P / I / priority | M3 mitigation evidence and effectiveness | Owner | Current status | Residual risk |
|---|---|---|---|---|---|---|
| R1 | Races in rate-limit counters, cache, or circuit breaker | H / H / High | M-C single-flight test observed one upstream call for 100 same-key concurrent misses; breaker probe-budget test limited 20 contenders to the configured total of three probes; concurrent failure transition test passed. Rate-limit concurrency tests also ran in the integrated suite. No external inspection or load/soak evidence was produced. | AA; JS for M-C/M-D | Partially mitigated; open pending inspection and broader load evidence. | Medium: unit tests do not establish production-load behavior. |
| R2 | Scope creep and schedule overrun across both courses | H / M / High | Phase 3 evidence is being produced against an identified candidate, but the M3 plan still has no verified calendar `T`; the final SQAP/SCD, deadline, PDF and submission checks remain outstanding. | AN | Open. | High until the actual deadline and submission gates are confirmed. |
| R3 | AI-generated code the owner cannot explain or verify | M / H / High | The integrated suite passed 184 of 187 tests and Jagtar's AI log records Phase 1–3 work and verification. This is test evidence, not proof of an individual walkthrough or substantive review; the PR #12 approval comment itself relies on Copilot. | JS | Partially mitigated; keep open through individual Q&A and meaningful peer review. | Medium. |
| R4 | JWT defects, including `alg=none`, expiry, or signature handling | M / H / High | `JjwtTokenVerifierTest` in the integrated test suite covers missing/malformed, expired, bad-signature, and unsecured-token cases; the full suite passed. No independent M3 security review is documented. | AA | Mitigated by automated tests; continue monitoring and review. | Low to medium; no separate security sign-off recorded. |
| R5 | Cache serves one user's response to another | M / H / High | Cache tests for distinct users and authenticated identity precedence passed. SpotBugs still flags the public mutable `CachingUpstreamClient.getCache()` accessor, and a successful `/api/cacheable` response was not verified on the final candidate. | JS | Partially mitigated; open pending API review and successful-path integration check. | Medium to high until the accessor and end-to-end path are reviewed. |
| R6 | Time-based tests are flaky or hide defects | M / M / Medium | Circuit-breaker boundary tests use `FakeClock`, but test fixtures still use `Thread.sleep` for delayed HTTP/cache scenarios, and CI has no rule banning sleeps. | AN; JS evidence for cache/resilience tests | Partially mitigated; retain as open. | Medium: timing fixtures can still be scheduler-sensitive. |
| R7 | No external inspector for the M2 Fagan inspection | M / H / High | The M2 SQA inspection roles, checklist outcomes, meeting record, defect log and CAPA remain template placeholders. No M3 formal inspection evidence was found. | AN (M1 owner); AA coordinates SQA | Open; no closure claimed. | High until an inspection is performed and recorded. |

## Defect and corrective/preventive action status

| ID | Finding and source | Corrective action / prevention | Owner | Status | Verification or next action |
|---|---|---|---|---|---|
| MC-DEF-01 | Oversized cache `max-age` expiry handling; M2 static-analysis report and `CachingUpstreamClient.java`. | Fall back to the configured TTL for overflow; retain regression coverage. | JS | Closed | `CachingUpstreamClientTest.testOversizedMaxAgeFallsBackToDefaultTtl` passed on candidate `b781330`. |
| MD-DEF-01 | Null upstream response handling; M2 static-analysis report and `ResilientUpstreamClient.java`. | Convert null response to a structured 502 without swallowing JVM `Error`; retain regression coverage. | JS | Closed | `ResilientUpstreamClientTest.testNullUpstreamResponse` passed on candidate `b781330`. |
| CAPA-MA-FRAMING | Earlier successful `/api/cacheable` response had conflicting transfer framing; corrected in PR #11. | Header filtering is present and the integration suite passes, but the current framing test exercises an unauthenticated 401 response, not a successful cacheable response. | AN | Open — verification pending | Add/execute a successful-path regression or live check on the candidate and verify the body and framing headers. |
| CAPA-MB-LSP | Three skipped rate-limit contract tests explicitly say they await AA's implementations. | Complete or explicitly disposition the `TokenBucket`, `FixedWindow`, and `SlidingWindowCounter` contracts; do not treat skips as passes. | AA | Open | `RateLimitAlgorithmLspContractTest` Surefire XML is archived with the three skip reasons. |
| CAPA-M2-INSPECTION | M2 Fagan-style inspection evidence is unfilled. | Arrange and document participants, inspected commit/files, checklist outcomes, defect log and follow-up. | AN / AA | Open | No meeting, attendance, or inspection finding log was available for this audit. |
| CAPA-STATIC-ANALYSIS | 4 Checkstyle warnings and 14 SpotBugs findings on the final candidate. | Findings are individually classified as Deferred or False Positive; no cross-owner code was changed. | Respective module owners | Open for 9 deferred findings | See [M3 static-analysis report](static-analysis/m3-static-analysis-report.md); owners should review deferred findings. |

## Tracking limitations

GitHub returned zero issues for this repository at the time of the audit. The open CAPA items are documented here but do not yet have GitHub issue IDs or due dates. The exact Teams/instructor deadline is still missing from the M3 plan, so no due dates have been inferred.
