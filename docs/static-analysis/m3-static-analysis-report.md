# M3 Static Analysis Report

Audit date: 2026-12-07
Merged baseline: `main` at `7bd87f3b0c84398310bbcf4d38d29ba42a946d07`
Audited worktree: `feature/aa-m3-phase1`, based on `main`; AA changes are uncommitted and are not a merged candidate.
Audited modules: `gateway-core`, `gateway-app`

## Environment and commands

- Apache Maven 3.9.11
- Eclipse Temurin OpenJDK 21.0.13.1, Windows 10 x64
- Checkstyle Maven plugin 3.5.0; Checkstyle engine 9.3
- SpotBugs Maven plugin 4.8.6.4; SpotBugs engine 4.8.6
- JaCoCo 0.8.12

Commands run from the repository root on the AA worktree:

```powershell
mvn -B -ntp clean verify
mvn -B -ntp -pl gateway-core,gateway-app checkstyle:check spotbugs:spotbugs
mvn -B -ntp -pl gateway-core spotbugs:check
mvn -B -ntp -pl gateway-app spotbugs:check
mvn -B -ntp test "-Dnet.bytebuddy.experimental=true"
```

Under JDK 21.0.13.1, `mvn -B -ntp clean verify` passed: 205 tests, 204 passed, 0 failures, 0 errors and 1 skipped. The configured JaCoCo line-coverage gate passed: core 91.20% (1,047/1,148 lines) and app 74.01% (484/654 lines); branch coverage was 78.23% (381/487) and 57.80% (126/218), respectively. The skipped case is the PostgreSQL Testcontainers integration test; its report states Docker is unavailable, so the migration and real database round-trip were not verified.

The repository's Java 24 CI command, `mvn -B -ntp test -Dnet.bytebuddy.experimental=true`, also passed locally after quoting the property for PowerShell. A separate Java 24 `clean verify` without that compatibility property failed in `AuthFilterTest` because Mockito/Byte Buddy could not mock `ForwardFilter`; use the recorded CI command for the Java 24 test result and JDK 21 for coverage/static analysis. Checkstyle completed with zero violations and three complexity warnings. SpotBugs report generation had no analysis errors and found 11 core and 5 app issues; `spotbugs:check` failed separately in each module. No dependency manifest was changed. GitHub Actions runs tests only, not Checkstyle, SpotBugs or JaCoCo. No CI run exists for this uncommitted AA worktree.

## Machine-generated report copies

The reports below were refreshed from Maven output for the audited AA worktree. Local user-home and repository-root path prefixes are replaced with `%USERPROFILE%` and `%REPOSITORY_ROOT%`; report counts, finding details, source locations and coverage counters are retained. Surefire property and console-output blocks and JaCoCo machine session IDs were removed from the archived copies. The unmodified tool outputs remain in the local module `target` directories.

- [gateway-core Checkstyle XML](raw/m3-2026-12-07/gateway-core-checkstyle.xml)
- [gateway-app Checkstyle XML](raw/m3-2026-12-07/gateway-app-checkstyle.xml)
- [gateway-core SpotBugs XML](raw/m3-2026-12-07/gateway-core-spotbugs.xml)
- [gateway-app SpotBugs XML](raw/m3-2026-12-07/gateway-app-spotbugs.xml)
- [gateway-core JaCoCo XML](raw/m3-2026-12-07/gateway-core-jacoco.xml)
- [gateway-app JaCoCo XML](raw/m3-2026-12-07/gateway-app-jacoco.xml)

Surefire XML reports, with environment properties removed and local paths redacted, are retained under [`docs/test-results/m3-2026-12-07`](../test-results/m3-2026-12-07/).

## Findings and disposition

`Fixed` means the finding was corrected in the audited candidate. `Deferred` means an owner review or coordinated code change is still required. `False Positive` means the reported pattern was checked against the actual implementation and does not expose the claimed representation/behavior.

| ID | Rule | Severity | File:line | Description | Disposition / owner |
|---|---|---|---|---|---|
| CS-CORE-01 | `CyclomaticComplexityCheck` | Warning | `gateway-core/src/main/java/com/mag/core/filter/impl/AuthFilter.java:34` | Complexity 11 exceeds configured maximum 10. | Deferred — AN; outside AA ownership. |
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
| SB-APP-01 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/admin/AdminController.java:67` | Constructor stores `RateLimiterRegistry` collaborator. | False Positive — AA; intentional dependency injection. |
| SB-APP-02 | `CT_CONSTRUCTOR_THROW` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/auth/JjwtTokenVerifier.java:44` | Invalid JWT secret is rejected during construction; SpotBugs warns about a partially initialized object and finalizer exposure. | Deferred — AA; review class extensibility and fail-fast startup validation. |
| SB-APP-03 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/config/persistence/PostgresConfigurationPersistence.java:36` | Constructor stores `JdbcTemplate` collaborator. | False Positive — AA; intentional dependency injection. |
| SB-APP-04 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/app/config/persistence/PostgresConfigurationPersistence.java:37` | Constructor stores `ObjectMapper` collaborator. | False Positive — AA; intentional dependency injection. |
| SB-APP-05 | `EI_EXPOSE_REP2` | Priority 2 (medium) | `gateway-app/src/main/java/com/mag/gateway/config/web/AdminController.java:28` | Constructor stores `AdminService` collaborator. | False Positive — AA; intentional dependency injection. |

### Triage totals

| Tool | Findings | Fixed | Deferred | False Positive |
|---|---:|---:|---:|---:|
| Checkstyle | 3 | 0 | 3 | 0 |
| SpotBugs | 16 | 0 | 5 | 11 |
| **Total** | **19** | **0** | **8** | **11** |

The `ConfigValidator` complexity warning from the earlier baseline is no longer present after the AA refactor; `ConfigValidatorTest` passes all 11 tests. No other member's code was changed to suppress a finding. Five SpotBugs findings remain deferred (four in JS-owned core code and the JWT verifier constructor policy); 11 dependency-injection/defensive-copy findings are classified as false positives. The SpotBugs gate is not clean, and the PostgreSQL integration gap remains open.

## Related code-review corrections

These are not static-tool findings:

- `MC-DEF-01`: oversized cache `max-age` handling is covered by `CachingUpstreamClientTest.testOversizedMaxAgeFallsBackToDefaultTtl`; the test passed on this candidate.
- `MD-DEF-01`: null upstream response handling is covered by `ResilientUpstreamClientTest.testNullUpstreamResponse`; the test passed on this candidate.

Both corrections are present in the integrated candidate. Their detailed outcomes and remaining verification gaps are recorded in the M3 SQA evidence.
