# M2 SCM Quality-Gate Evidence

Audit date: 2026-12-05

Repository: `jagtar5/MiniApiGateway`
Integrated revision: `52d00291e5cf0d296c6d9483850bca7857cf4a6a` (`main`)

## GitHub Flow assessment

| Requirement | Observed evidence | Result |
|---|---|---|
| Feature branches merge into `main` by PR | Merged PRs #3, #4, #5, #7, and #8 exist, in addition to #1 and #2. | Demonstrated |
| At least three actual merged PRs | PRs #3/#4/#5 are merged feature contributions; #7/#8 are also merged. | Demonstrated |
| Named non-author reviewers | GitHub review API returned no submitted reviews for #3/#4/#5/#7/#8. No reviewer names or approvals can be cited. | Missing |
| Protected `main` | Current GitHub branch listing reports `main.protected = false`; ruleset-based enforcement was not separately checked. This conflicts with the user's statement that branch protection was set; confirm effective policy with the repository administrator. | Unverified / discrepancy |
| CI before merge | GitHub Actions currently lists zero workflows; no CI run/check evidence is available. | Missing |
| Commit convention | Several M-C/M-D commits use `test:` and `feat:`; older and other commits have nonconforming subjects. | Partial / deviation |
| P2-4 issue tracking | GitHub issue listing returns zero open and zero closed issues; no issue tracks the observed attribution or prefix deviations. | Missing |
| Non-squash merge policy | No repository setting evidence was obtained. | Undetermined |
| Annotated `m2-baseline` | No local or remote `m2-baseline` tag was found. `m1-baseline` exists but is not an M2 baseline. | Missing |

## Merged PRs and reviewer records

| PR | Title | Author | Merged at (UTC) | Review evidence |
|---|---|---|---|---|
| [#3](https://github.com/jagtar5/MiniApiGateway/pull/3) | Ahmed | `ahmednawazqwe` | 2026-11-22 | No submitted reviews returned. |
| [#4](https://github.com/jagtar5/MiniApiGateway/pull/4) | feat: rate limiting module (P1-2) | `Anamta66` | 2026-11-22 | No submitted reviews returned. |
| [#5](https://github.com/jagtar5/MiniApiGateway/pull/5) | feat: config manager and admin API (P1-4) | `Anamta66` | 2026-11-22 | No submitted reviews returned. |
| [#7](https://github.com/jagtar5/MiniApiGateway/pull/7) | docs: add black-box test design (EP and BVA) | `Anamta66` | 2026-12-05 | No submitted reviews returned. |
| [#8](https://github.com/jagtar5/MiniApiGateway/pull/8) | docs: add thread-safety strategy mapping hazards to tests | `Anamta66` | 2026-12-05 | No submitted reviews returned. |

The PR list also includes #1 and #2 by `jagtar5`. PR existence and authorship are evidence of merged work, not of independent review. The closed PR #6 was not merged and is not counted.

## Branch, commit, CI, and tag evidence

GitHub branch listing includes `main`, `ahmed`, `feature/aa-rate-limiting`, `feature/aa-config-admin`, `docs/aa-blackbox-tests`, `feature/aa-concurrency-doc`, and `feature/js-integration`. The API reports `protected: false` for each; ruleset-based enforcement was not separately checked.

Representative conforming commits:

- `8094301` `feat: implement M-C Fast-Path Cache with BoundedLruCache, TTL, and single-flight`
- `9b78180` `test: add unit and concurrency test suite for M-C Fast-Path Cache`
- `ef37bd6` `feat: implement M-D Resilience Engine with State pattern and atomic CAS`
- `a7b6f1c` `test: add state machine and resilience tests for M-D CircuitBreaker`
- `251275c` `test: add integration test suite for gateway shell and admin dashboard API`
- `56cf134` `feat: complete M2 P1-5 integration decorator chain and three-panel demo dashboard`

Nonconforming examples include `Implement closed circuit failure window`, `Add dummy upstream test fixtures`, and older messages (`minor errors`, `documents`, `editted`). Commit-prefix adherence is therefore partial.

GitHub Actions workflow listing returned zero workflows. No CI run, status-check, artifact, or green CI baseline can be documented. Local `git tag --list` contains `m1-baseline` but not `m2-baseline`; no remote `m2-baseline` was found. This report does not create or move a shared tag.

## Deviations and required follow-up

1. Reconcile the claimed branch-protection setup with the current API result (`main` is unprotected).
2. Add/enable CI and preserve a verifiable green run before establishing a baseline.
3. Obtain non-author review records and reviewer names for merged work.
4. Record the repository's merge policy and whether squash is disabled.
5. Obtain team approval before creating an annotated `m2-baseline`.
6. Preserve the observed commit-prefix deviations and clarify whether historical commits are exempt.
7. Track the attribution/prefix deviations in GitHub Issues as required by P2-4; no issue currently exists.

See also [repository discipline audit](../m2-repo-discipline.md).
