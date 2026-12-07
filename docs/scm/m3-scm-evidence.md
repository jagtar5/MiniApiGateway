# M3 SCM and Repository Discipline Evidence

Audit date: 2026-12-07
Repository: `jagtar5/MiniApiGateway`
Current merged baseline: `main` at `7bd87f3b0c84398310bbcf4d38d29ba42a946d07`
AA worktree: `feature/aa-m3-phase1`, based on that baseline; changes are uncommitted and have no PR, review or CI run.

## Branch and pull-request evidence

The local/remote branch refs show `main` and `origin/main` at `7bd87f3`; the merge commit identifies PR #16 from `feature/js-m3-phase4`. Earlier GitHub evidence reported `main` as protected. Other observed branches include `ahmed`, `feature/aa-config-admin`, `feature/aa-rate-limiting`, `feature/js-integration`, and `feature/js-m3-phase1-verification`. The current AA branch has no commit of its own yet.

| PR | Author / merged revision | Review evidence | Assessment |
|---|---|---|---|
| [#9](https://github.com/jagtar5/MiniApiGateway/pull/9) | Jagtar; merged to `main` at `3e52cbc` | Ahmad Nawaz submitted an approval stating the work was checked. | Independent review recorded. |
| [#10](https://github.com/jagtar5/MiniApiGateway/pull/10) | Jagtar; merged to `main` at `716a0cf` | Ahmad Nawaz submitted an approval and a comment. | Independent review recorded; review depth is limited. |
| [#11](https://github.com/jagtar5/MiniApiGateway/pull/11) | Ahmad Nawaz; merged at `64fc23f` | Jagtar submitted an approval. | Reviewer differs from author; approval is brief. |
| [#12](https://github.com/jagtar5/MiniApiGateway/pull/12) | Ahmad Nawaz; merged at `b781330` | Jagtar submitted an approval, but the review text says the change was trusted because Copilot produced it. | Approval exists, but it does not demonstrate substantive independent review. |
| [#13](https://github.com/jagtar5/MiniApiGateway/pull/13) | Ahmad Nawaz; merged at `6247d54` | Jagtar approved with “Well Documented”. | Approval recorded; the comment does not describe technical review. |
| [#14](https://github.com/jagtar5/MiniApiGateway/pull/14) | Ahmad Nawaz; merged at `0307f03` | Jagtar approved with “Well documented”. | Approval recorded; the comment does not describe technical review. |
| [#15](https://github.com/jagtar5/MiniApiGateway/pull/15) | Jagtar; merged at `61fa222` | Ahmad Nawaz approved with “kya baat hai jagtar”. | Independent approval exists, but its text does not demonstrate substantive technical review. |
| [#16](https://github.com/jagtar5/MiniApiGateway/pull/16) | Jagtar; merge commit `7bd87f3` is present on `main` | Reviewer evidence was not rechecked for this update. | Merge is confirmed by local history; do not infer approval or a passing check from the merge commit alone. |

The PR history demonstrates use of feature branches and PR merges. The evidence does not establish that every change received substantive independent review.

## CI evidence

The repository has a `Maven Tests` workflow. The latest observed run on `main` is #29. Selected runs:

| Run | Event / commit | Result | Evidence |
|---|---|---|---|
| [#29](https://github.com/jagtar5/MiniApiGateway/actions/runs/47706949658) | Push to `main`, `61fa222` | Success; latest observed run on the audited candidate. | Maven Tests; merged PR #15 |
| [#25](https://github.com/jagtar5/MiniApiGateway/actions/runs/47705503731) | Push to `main`, `0307f03` | Success after PR #14. | Maven Tests |
| [#22](https://github.com/jagtar5/MiniApiGateway/actions/runs/47704886013) | Push to `main`, `6247d54` | Success after PR #13. | Maven Tests |
| [#19](https://github.com/jagtar5/MiniApiGateway/actions/runs/47703482660) | Push to `main`, `b781330` | Success after PR #12. | Maven Tests |
| [#16](https://github.com/jagtar5/MiniApiGateway/actions/runs/47702157910) | Push to `main`, `64fc23f` | Success after PR #11. | Maven Tests |
| [#10](https://github.com/jagtar5/MiniApiGateway/actions/runs/47696431702) | Push to `main`, `716a0cf` | Success after PR #10. | Maven Tests |
| [#7](https://github.com/jagtar5/MiniApiGateway/actions/runs/47682587809) | Push to `main`, `3e52cbc` | Success after PR #9. | Maven Tests |
| [#11](https://github.com/jagtar5/MiniApiGateway/actions/runs/47699597869) and [#12](https://github.com/jagtar5/MiniApiGateway/actions/runs/47700086329) | Pushes to Ahmad's branch for PR #11 | Both failed before the corrected commit; [#13](https://github.com/jagtar5/MiniApiGateway/actions/runs/47700949620) later succeeded. | Initial failure was corrected before the PR merged. |
| [#1](https://github.com/jagtar5/MiniApiGateway/actions/runs/47666176489) | Initial workflow push to `main` | Failure; later [#2](https://github.com/jagtar5/MiniApiGateway/actions/runs/47666547073) succeeded. | Workflow setup failure followed by a passing run. |

PR #11 and #12 status checks expose the context `Run tests`, and their listed checks succeeded at merge. The workflow currently runs `mvn -B -ntp test -Dnet.bytebuddy.experimental=true` on Temurin Java 24. It does not run JaCoCo, Checkstyle, or SpotBugs. The older evidence in this document's run table ends at Run #29 on `61fa222`; no Actions run for `7bd87f3` or the uncommitted AA worktree was verified in this update.

## GitHub Flow rules: evidence and limits

| Rule / practice | Evidence | Finding |
|---|---|---|
| Feature branches and PRs to `main` | Merged PRs #9–#16; local/remote refs show feature branches. | Demonstrated for these merges; AA's current uncommitted work still needs a reviewed PR if adopted. |
| Independent review | PR #9/#10 approvals by Ahmad; PR #11–#14 by Jagtar; PR #15 by Ahmad. | Approval records exist. Several comments are generic; PR #12 explicitly relies on Copilot rather than describing human review. |
| Protected `main` | Branch listing reports `protected: true`. | Protection is reported as enabled. |
| Required status context and failing-check prevention | `Run tests` appears on PR #11/#12; initial failing runs preceded later success and merge. | Exact active ruleset details, whether `Run tests` is required, strict/stale-review behavior, bypass actors, and proof that a failing check blocks merge could not be fetched (GitHub API returned 403 for ruleset details). Do not claim these settings are verified. |
| Merge method | PRs are merged, with merge commits visible in history. | Actual examples are consistent with merge commits; repository-wide squash policy/settings were not verified. |
| Commit convention | Some commits use prefixes such as `refactor:` and `test:`. Recent subjects include `a4afd9b Refactor dashboard route table rendering`, `c5f1c4a Restore missing UUID import`, and `d66e493 Centralize HTTP header policy and test failures`; PR #12 is titled `Ahmed`. | Partial adherence; recent commit subjects lack the planned prefixes, and one PR title is uninformative. |
| Defect/deviation issue tracking | GitHub issue listing returned zero issues. | No issue currently records these SCM deviations or static-analysis deferrals. |
| Baseline tag | No local or remote tags were returned. | Neither `m2-baseline` nor `m3-baseline` exists. No shared tag was created or moved. |
| AA current work | `feature/aa-m3-phase1` is checked out at base commit `7bd87f3`; modified files are visible in the worktree. | No AA implementation commit, PR, reviewer, merge or CI evidence exists yet; GitHub Flow is not complete for this work. |

## Open SCM actions

1. Obtain administrator-visible evidence of the active `main` ruleset and verify required status checks, stale-review handling, bypass policy, strictness, and merge methods.
2. Require and retain substantive human review comments; an approval alone is not proof of a meaningful review.
3. Decide whether the team will track the remaining static-analysis and SCM deviations as GitHub issues.
4. Create a baseline tag only after team approval of the release commit; no local or remote tags exist at this audit.
5. After human consistency review, decide whether to commit and open a reviewed PR for the AA worktree; rerun CI on that proposed commit.

The old M2 SCM report remains a historical audit. Its branch-protection and CI observations predate the current `main.protected: true` state and the Maven Tests workflow; this M3 report records the newer evidence without rewriting the earlier audit.
