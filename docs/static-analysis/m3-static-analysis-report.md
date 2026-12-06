# M3 Static Analysis Report

Audit date: 2026-12-07
Candidate: `main` at `b7813301f582a331b165d3ff89f03f22d5777b8b`
Audited modules: `gateway-core`, `gateway-app`

## Environment and commands

- Apache Maven 3.9.11
- Eclipse Temurin OpenJDK 21.0.13.1+2-LTS, Windows 10 x64
- Checkstyle Maven plugin 3.5.0; Checkstyle engine 9.3
- SpotBugs Maven plugin 4.8.6.4; SpotBugs engine 4.8.6
- JaCoCo 0.8.12

Commands run from the repository root:

```powershell
mvn -B -ntp clean verify
mvn -B -ntp -pl gateway-core,gateway-app checkstyle:check
mvn -B -ntp -pl gateway-core,gateway-app spotbugs:spotbugs
mvn -B -ntp -pl gateway-core,gateway-app spotbugs:check
```

Local analysis used JDK 21 because the configured JaCoCo 0.8.12 and SpotBugs 4.8.6 toolchain cannot analyze Java 24 class-file version 68. The GitHub Actions workflow still uses Java 24 for Maven tests.

`clean verify` succeeded, including the configured JaCoCo 60% gate. Checkstyle completed successfully with warnings. SpotBugs generated reports without missing classes or analysis errors, but `spotbugs:check` failed because findings remain in both modules. The app analysis initially saw a stale locally installed core JAR without `HeaderPolicy`; the current core artifact was installed locally and the app analysis rerun. The archived app report has `missingClasses=0`. No dependency manifest was changed. The GitHub Actions workflow runs Maven tests only; it does not run Checkstyle, SpotBugs, or JaCoCo.

## Raw machine reports

All files below are copied unchanged from Maven's generated output:

- [gateway-core Checkstyle XML](raw/m3-2026-12-07/gateway-core-checkstyle.xml)
- [gateway-app Checkstyle XML](raw/m3-2026-12-07/gateway-app-checkstyle.xml)
- [gateway-core SpotBugs XML](raw/m3-2026-12-07/gateway-core-spotbugs.xml)
- [gateway-app SpotBugs XML](raw/m3-2026-12-07/gateway-app-spotbugs.xml)
- [gateway-core JaCoCo XML](raw/m3-2026-12-07/gateway-core-jacoco.xml)
- [gateway-app JaCoCo XML](raw/m3-2026-12-07/gateway-app-jacoco.xml)

Surefire XML reports are retained under [`docs/test-results/m3-2026-12-07`](../test-results/m3-2026-12-07/).

## Findings and disposition

`Fixed` means the finding was corrected in the audited candidate. `Deferred` means an owner review or coordinated code change is still required. `False Positive` means the reported pattern was checked against the actual implementation and does not expose the claimed representation/behavior.

| ID | Rule | Severity | File:line | Description | Disposition / owner |
|---|---|---|---|---|---|
| CS-CORE-01 | `CyclomaticComplexityCheck` | Warning | `gateway-core/src/main/java/com/mag/core/filter/impl/AuthFilter.java:34` | Complexity 11 exceeds configured maximum 10. | Deferred — AN; outside JS-owned code. |
| CS-CORE-02 | `CyclomaticComplexityCheck` | Warning | `gateway-core/src/main/java/com/mag/gateway/config/ConfigValidator.java:25` | Complexity 18 exceeds configured maximum 10. | Deferred — AA; outside JS-owned code. |
| CS-APP-01 | `CyclomaticComplexityCheck` | Warning | `gateway-app/src/main/java/com/mag/app/servlet/GatewayServletEntryPoint.java:65` | Complexity 12 exceeds configured maximum 10. | Deferred — AN; no uncoordinated refactor. |
| CS-APP-02 | `CyclomaticComplexityCheck` | Warning | `gateway-app/src/main/java/com/mag/app/upstream/SimpleHttpUpstreamClient.java:40` | Complexity 12 exceeds configured maximum 10. | Deferred — AN; no uncoordinated refactor. |
| SB-CORE-01 | `CT_CONSTRUCTOR_THROW` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/cache/BoundedLruCache.java:29` | Invalid capacity throws during construction; SpotBugs warns about a partially initialized object and finalizer exposure. | Deferred — JS; review whether the public class should be final or use a factory. |
| SB-CORE-02 | `IA_AMBIGUOUS_INVOCATION_OF_INHERITED_OR_OUTER_METHOD` | Priority 1 (high) | `gateway-core/src/main/java/com/mag/core/cache/BoundedLruCache.java:35` | `removeEldestEntry` calls unqualified `size()`, potentially resolving to the inner `LinkedHashMap` or the outer cache method. | Deferred — JS; make the intended receiver explicit after owner review. Existing LRU tests pass, but the ambiguity remains. |
| SB-CORE-03 | `EI_EXPOSE_REP` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/cache/CacheKey.java:92` | Getter returns the query-parameter map. | False Positive — JS; constructor stores a sorted defensive copy wrapped as unmodifiable, and `CacheKey` is final. |
| SB-CORE-04 | `EI_EXPOSE_REP` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/config/RouteConfig.java:45` | `getMethods()` returns the methods list. | False Positive — AA; the constructor uses `List.copyOf`, and `RouteConfig` is final. |
| SB-CORE-05 | `EI_EXPOSE_REP` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/config/RouteConfig.java:44` | `getUpstreamUrls()` returns the upstream URL list. | False Positive — AA; the constructor uses `List.copyOf`, and `RouteConfig` is final. |
| SB-CORE-06 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/config/RouteConfig.java:80` | Builder stores the caller's methods list before `build()`. | False Positive — AA; the builder is intentionally mutable, while the resulting immutable `RouteConfig` copies the list. |
| SB-CORE-07 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/config/RouteConfig.java:79` | Builder stores the caller's upstream URL list before `build()`. | False Positive — AA; the builder is intentionally mutable, while the resulting immutable `RouteConfig` copies the list. |
| SB-CORE-08 | `CT_CONSTRUCTOR_THROW` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/resilience/impl/HalfOpenState.java:28` | Invalid probe count throws during construction; SpotBugs warns about a partially initialized object and finalizer exposure. | Deferred — JS; review class extensibility and constructor-validation policy. |
| SB-CORE-09 | `EI_EXPOSE_REP` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/core/upstream/impl/CachingUpstreamClient.java:187` | Public `getCache()` exposes the mutable cache, including `put`, `remove`, and `clear`. | Deferred — JS; app code currently uses the accessor, so changing the API needs coordinated review. |
| SB-CORE-10 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/gateway/config/AdminService.java:17` | Constructor stores `ConfigManager` collaborator. | False Positive — AA; this is intentional dependency injection, not owned representation data. |
| SB-CORE-11 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-core/src/main/java/com/mag/gateway/config/RateLimiterRegistryRefresher.java:21` | Constructor stores `RateLimiterRegistry` collaborator. | False Positive — AA; the registry is an intentional shared collaborator. |
| SB-APP-01 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/admin/AdminController.java:61` | Constructor stores `RateLimiterRegistry` collaborator. | False Positive — AA; intentional dependency injection. |
| SB-APP-02 | `CT_CONSTRUCTOR_THROW` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/auth/JjwtTokenVerifier.java:44` | Invalid JWT secret is rejected during construction; SpotBugs warns about a partially initialized object and finalizer exposure. | Deferred — AA; review class extensibility and fail-fast startup validation. |
| SB-APP-03 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/gateway/config/web/AdminController.java:28` | Constructor stores `AdminService` collaborator. | False Positive — AA; intentional dependency injection. |

### Triage totals

| Tool | Findings | Fixed | Deferred | False Positive |
|---|---:|---:|---:|---:|
| Checkstyle | 4 | 0 | 4 | 0 |
| SpotBugs | 14 | 0 | 5 | 9 |
| **Total** | **18** | **0** | **9** | **9** |

No finding was silently fixed in another member's code. No critical functional defect was exposed by the completed M-C/M-D test run. The two remaining M-C/M-D SpotBugs deferrals are the ambiguous `size()` call and the mutable cache accessor; constructor warnings require an owner decision. The report therefore records triage, not a clean static-analysis gate.

## Related code-review corrections

These are not static-tool findings:

- `MC-DEF-01`: oversized cache `max-age` handling is covered by `CachingUpstreamClientTest.testOversizedMaxAgeFallsBackToDefaultTtl`; the test passed on this candidate.
- `MD-DEF-01`: null upstream response handling is covered by `ResilientUpstreamClientTest.testNullUpstreamResponse`; the test passed on this candidate.

Both corrections are present in the integrated candidate. Their detailed outcomes and remaining verification gaps are recorded in the M3 SQA evidence.
