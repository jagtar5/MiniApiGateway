# M2 White-Box Test Design

Audit date: 2026-12-05

## Source and repository state

- Integrated source revision: `52d00291e5cf0d296c6d9483850bca7857cf4a6a` (`main`).
- `RateLimitFilter.doFilter()` and its focused tests are currently uncommitted working-tree changes on top of that revision; its CFG describes the actual current file.
- Cache implementation: `gateway-core/src/main/java/com/mag/core/upstream/impl/CachingUpstreamClient.java`, introduced in `8094301` and subsequently hardened in `7913638`.
- Circuit implementation: `gateway-core/src/main/java/com/mag/core/resilience/CircuitBreaker.java`, introduced in `ef37bd6`.
- JUnit references below name methods present in the repository. A path is marked tested only where a matching test exists; a designed path is not a coverage claim.

## 1. `RateLimitFilter.doFilter()`

- Source: `gateway-core/src/main/java/com/mag/core/filter/impl/RateLimitFilter.java:30`
- Source state: working tree on `main@52d0029`; not yet committed.
- Requirement mapping: `MAG-FR-02`, and `MAG-QR-01` for client-key isolation.

### CFG

Each condition is one decision. The Boolean expression `authRequired ? headers : Map.of()` has two outgoing edges, both joining at request construction.

```mermaid
flowchart TD
    R1[1 Entry] --> R2{2 routeId == null?}
    R2 -->|yes| R3[3 throw IllegalStateException]
    R2 -->|no| R4{4 routeId.isBlank?}
    R4 -->|yes| R5[5 throw IllegalStateException]
    R4 -->|no| R6{6 authRequired == null?}
    R6 -->|yes| R7[7 throw IllegalStateException]
    R6 -->|no| R8{8 authRequired ternary}
    R8 -->|true: request headers| R9[9 RequestView and guard.check]
    R8 -->|false: empty headers| R9
    R9 --> R10{10 result.allowed?}
    R10 -->|no| R11[11 shortCircuit 429; return]
    R10 -->|yes| R12[12 chain.proceed]
    R3 --> R13[13 Exit]
    R5 --> R13
    R7 --> R13
    R11 --> R13
    R12 --> R13
```

Node/edge accounting treats the two ternary outcomes as separate directed edges even though they merge at node 9:

`N = 13`, `E = 17`, `P = 1`; therefore `V(G) = E - N + 2P = 17 - 13 + 2 = 6`.

The six basis paths below cover the five decisions and the independent paths ending in each validation failure, allow, and reject outcomes.

| ID | Input trigger / basis path | Expected behavior | Actual JUnit reference | Requirement | Evidence status |
|---|---|---|---|---|---|
| WB-01 | Route ID absent; decision 2 is true | Throw `IllegalStateException`; do not call chain | `RateLimitFilterTest.rejectsContextWithoutRouteId` | `MAG-FR-02` | Tested |
| WB-02 | Blank route ID; decision 2 false, decision 4 true | Throw `IllegalStateException`; do not call chain | `RateLimitFilterTest.rejectsBlankRouteId` | `MAG-FR-02` | Tested |
| WB-03 | Valid route ID, authentication-state attribute absent; decision 6 true | Throw `IllegalStateException` | `RateLimitFilterTest.rejectsContextWithoutAuthenticationState` | `MAG-FR-02` | Tested |
| WB-04 | Public route, no configured rule; ternary selects empty headers, guard allows | Continue filter chain | `RateLimitFilterTest.allowsRequestsWithoutARuleAndContinuesTheChain` | `MAG-FR-02` | Tested |
| WB-05 | Auth-required route with distinct JWT subject claims; ternary selects request headers | Each subject gets its own limit key; both first requests proceed | `RateLimitFilterTest.usesJwtSubjectForAuthRequiredRouteRateLimits` | `MAG-FR-02`, `MAG-QR-01` | Tested |
| WB-06 | Configured limit already consumed; guard rejects | Return 429 with `Retry-After`; do not continue chain | `RateLimitFilterTest.returns429AndShortCircuitsAfterTheConfiguredLimit` | `MAG-FR-02` | Tested |

`RateLimitFilterTest.ignoresUnverifiedJwtSubjectForPublicRouteRateLimits` additionally verifies that caller-supplied JWT subjects do not create separate public-route keys. It exercises helper/key behavior outside a separate `doFilter()` basis path.

The unit test sets the auth-required context flag directly; it verifies header/key selection, not signature validation. In the integrated pipeline, `AuthFilter` precedes `RateLimitFilter` and is responsible for authenticating protected requests.

## 2. `CircuitBreaker.allowRequest()` and delegated state behavior

### Direct method

- Source: `gateway-core/src/main/java/com/mag/core/resilience/CircuitBreaker.java:43`
- Commit: `ef37bd6` (integrated at `52d0029`).
- Requirement mapping: `MAG-QR-02`.

The method contains no explicit branch; it delegates to the current polymorphic state.

```mermaid
flowchart TD
    C1[1 Entry] --> C2[2 state.get().allowRequest(this)]
    C2 --> C3[3 Return delegated result / exit]
```

`N = 3`, `E = 2`, `P = 1`; `V(G) = 2 - 3 + 2 = 1`. There is one direct path; branch coverage for the effective behavior resides in the state implementations.

### Effective delegated CFGs

#### CLOSED — `ClosedState.allowRequest()`

```mermaid
flowchart TD
    CL1[1 Entry] --> CL2[2 return true] --> CL3[3 Exit]
```

`N = 3`, `E = 2`, `V(G) = 1`.

#### OPEN — `OpenState.allowRequest()`

```mermaid
flowchart TD
    O1[1 Entry] --> O2{2 open duration elapsed?}
    O2 -->|no| O3[3 return false]
    O2 -->|yes| O4[4 construct HalfOpenState]
    O4 --> O5{5 CAS transition succeeds?}
    O5 -->|yes| O6[6 delegate to new state]
    O5 -->|no| O7[7 re-dispatch through context]
    O3 --> O8[8 Exit]
    O6 --> O8
    O7 --> O8
```

`N = 8`, `E = 9`, `V(G) = 9 - 8 + 2 = 3`. Decisions: timeout elapsed and CAS success.

#### HALF-OPEN — `HalfOpenState.allowRequest()`

```mermaid
flowchart TD
    H1[1 Entry] --> H2{2 probe slot available?}
    H2 -->|yes| H3[3 return true]
    H2 -->|no| H4[4 return false]
    H3 --> H5[5 Exit]
    H4 --> H5
```

`N = 5`, `E = 5`, `V(G) = 5 - 5 + 2 = 2`.

| ID | Effective state path / trigger | Expected behavior | Actual JUnit reference | Requirement | Evidence status |
|---|---|---|---|---|---|
| WB-07 | CLOSED; no failures reported | `allowRequest()` returns true | `CircuitBreakerTest.testInitialStateClosed` | `MAG-QR-02` | Tested |
| WB-08 | OPEN; open duration has not elapsed | Return false / fail fast | `ResilientUpstreamClientTest.testTripCircuitBreakerFailsFast` | `MAG-QR-02` | Tested through the resilient client |
| WB-09 | OPEN; timeout elapsed and CAS wins | Transition to HALF-OPEN and allow an available probe | `CircuitBreakerTest.testOpenToHalfOpenTransition` | `MAG-QR-02`, `MAG-QR-10` | Tested |
| WB-10 | OPEN; timeout elapsed but CAS loses to another thread | Re-dispatch through the winning current state | No dedicated test asserts the CAS-loser branch | `MAG-QR-02` | Designed; not directly tested |
| WB-11 | HALF-OPEN; probe budget available | Decrement probe budget and return true | `CircuitBreakerTest.testHalfOpenLimitsProbes`, `testOpenToHalfOpenTransition` | `MAG-QR-02` | Tested |
| WB-12 | HALF-OPEN; probe budget exhausted | Return false | `CircuitBreakerTest.testHalfOpenLimitsProbes` | `MAG-QR-02` | Tested |

## 3. `CachingUpstreamClient.execute()`

- Source: `gateway-core/src/main/java/com/mag/core/upstream/impl/CachingUpstreamClient.java:61`
- Source commit: `8094301`; current overflow-safe TTL handling is in the integrated source at `7913638`.
- Requirement mapping: `MAG-FR-03`, `MAG-QR-02`, `MAG-QR-06`, `MAG-QR-10`.

### CFG

`Objects.requireNonNull(request)` is a precondition call and is shown with entry; its exceptional outcome is not counted as an explicit branch. The compound cache condition is expanded into its actual short-circuit decisions.

```mermaid
flowchart TD
    K1[1 Entry / require non-null request] --> K2{2 method is non-GET?}
    K2 -->|yes| K3[3 delegate.execute and return]
    K2 -->|no| K4[4 construct CacheKey]
    K4 --> K5[5 cache.get]
    K5 --> K6{6 cached != null?}
    K6 -->|no| K9[9 executeSingleFlight and return]
    K6 -->|yes| K7{7 cached entry expired?}
    K7 -->|no| K8[8 return cached response]
    K7 -->|yes| K9
    K3 --> K10[10 Exit]
    K8 --> K10
    K9 --> K10
```

`N = 10`, `E = 12`, `P = 1`; `V(G) = 12 - 10 + 2 = 4` (one non-GET decision plus two short-circuit cache decisions).

| ID | Input trigger / basis path | Expected behavior | Actual JUnit reference | Requirement | Evidence status |
|---|---|---|---|---|---|
| WB-13 | Non-GET request | Bypass cache and delegate directly | `CachingUpstreamClientTest.testNonGetRequestsNeverCached` | `MAG-FR-03` | Tested |
| WB-14 | GET with no cache entry | Enter single-flight load path | `CachingUpstreamClientTest.testCacheHitAndMiss`, `testSingleFlight100ConcurrentRequests` | `MAG-FR-03`, `MAG-QR-06` | Tested |
| WB-15 | GET with expired entry | Enter single-flight path and fetch again | `CachingUpstreamClientTest.testTtlExpiry`, `testCacheControlMaxAgeTtl` | `MAG-FR-03`, `MAG-QR-10` | Tested |
| WB-16 | GET with a valid entry | Return cached response without delegate call | `CachingUpstreamClientTest.testCacheHitAndMiss`, `testCacheHitBypassesResilientUpstreamClient` | `MAG-FR-03`, `MAG-QR-02` | Tested |

Other real helper tests cover non-200, `Set-Cookie`, `private`/`no-store`, user separation, and `testOversizedMaxAgeFallsBackToDefaultTtl`; these are not additional `execute()` basis paths.

## Test status summary

| Target | Direct complexity | Independent basis paths | Repository JUnit evidence | Known gap |
|---|---:|---:|---|---|
| `RateLimitFilter.doFilter()` | 6 | 6 | Six basis-path cases listed above; one additional public-route subject-isolation test | Working-tree changes must be committed; app-level persistence of rule configuration is not claimed |
| `CircuitBreaker.allowRequest()` | 1 | 1 direct dispatch; delegated effective paths documented | CLOSED/OPEN/HALF-OPEN paths have tests | OPEN CAS-loser path has no dedicated assertion |
| `CachingUpstreamClient.execute()` | 4 | 4 | All four direct basis paths have JUnit references | No direct basis-path gap identified |

These are source-derived test-design results, not a coverage report. JaCoCo coverage for the current Java 24 test run is unavailable because JaCoCo is skipped for compatibility.
