# Review Findings

Every defect found by review or testing during development, what was done about it, and how the fix was verified (NFR-06).

## How the work was reviewed

- **Specs before code.** Requirements, acceptance criteria, API, data model and architecture (`specs/`) were written and reviewed before any implementation.
- **Independent reviewer.** After each task the author asked Codex to review the uncommitted changes, in a reviewer role (`AGENTS.md`: report findings, never change code). Its findings were reproduced or confirmed by the author before anything was changed. Source **R** below.
- **Self-checks** by the author (with Claude Code). Source **S** below.
  - *Mutation testing:* deliberately breaking a behaviour to confirm that a test fails, then restoring the code from git.
  - *Browser runs:* the real stack in headless Chrome: full order, stock conflict, delisted item, desktop and mobile layouts.
  - *Integration script:* `scripts/verify-integration.sh`, with database state before and after.
  - *Resilience checks* (service restarts), *contrast checks* (WCAG AA), and a *secrets scan* (below).
- **Rule:** no fix without first reproducing or confirming the problem; every fix re-verified; commits only after the author's review.

Severity: High = wrong result or crash in a core path; Med = incorrect behaviour in an edge case or a requirement gap; Low = coverage, wording or polish.

## Findings

| ID | Phase | Src | Sev | Finding | Disposition and fix | Verification |
|---|---|---|---|---|---|---|
| R-01 | Specs | R | High | AC-19's short item failed the availability check, so a broken rollback would still pass. | Added AC-19b (rollback after a partial deduction, on MySQL). `8b92599` | `OrderApiMySqlTest.failedDeductionRollsBackEarlierDeductions`; fails when `@Transactional` is removed (mutation). |
| R-02 | Specs | R | High | Inputs had no length limits while columns do: long input could reach the database and return 500. | Lengths in `api.md` match the columns; AC-13 covers over-length input. `8b92599`, `f260f8d` | City of 65 characters → 400 (`OrderValidatorTest`, `OrderApiMySqlTest`). |
| R-03 | Specs | R | Med | `available` in a 409 had no defined source when the in-transaction update fails. | Locking read of current stock before rollback. `8b92599`, `f260f8d` | AC-20: the losing order gets `available: 0`. |
| R-04 | Specs | R | Med | Some criteria (AC-13/14 database checks, AC-26) were not assigned to any task. | Assigned in `tasks.md`. `8b92599` | Integration scenarios 03/04; secrets check below. |
| R-05 | Specs | R | Low | NFR-06 and D-04 were stricter than the exam wording ("if identified", "suggested 5–8 minutes"). | Reworded to match the spec. `8b92599` | Compared with the exam text. |
| R-06 | Specs | R | Med | Limits were defined after merging duplicate lines but checked before merging. | Order: validate lines → merge → check merged limits. `b3a454f` | 60 + 60 units of one item → 400 (AC-16). |
| R-07 | Specs | R | Med | Multi-item orders could lock rows in different orders and deadlock. | Deduct in ascending item ID order. `b3a454f`, `f260f8d` | AC-20b test (20 concurrent rounds, opposite order) fails when locks follow request order (mutation). |
| R-08 | Specs | R | Low | AC-19b checks API + MySQL but was marked as a unit test. | Marked as integration. `b3a454f` | — |
| R-09 | Data | R | Med | DB health check could pass during initialization (temporary socket-only server). | Healthy only when the app user can read seed data over TCP. `21d2f3e` | Polled during a fresh start: healthy only after the seed loaded; a missing row fails the check. |
| R-10 | Data | R | Low | AC-18 did not check the stored confirmation number. | AC-18 compares database and response. `5b8002e` | `OrderApiMySqlTest`; integration scenario 01. |
| R-11 | Business | R | Low | Error bodies omitted `details`; unknown paths and wrong methods used Spring's own format. | One error body for every service error. `1718448`, `cf61c5c` | Tests for 404 item, 404 path, 405, 500. |
| R-12 | Business | R | Low | Tests did not cover the unknown path or `details` on 500. | Added. `7d5be24` | — |
| S-13 | Business | S | Low | Mutation: `jsonPath("$.details").isEmpty()` also passes for `null`, so a `details: null` bug went unnoticed. | Assert `isMap()` and `isEmpty()`. `7d5be24` | Same mutation now fails 5 tests. |
| R-14 | Business | R | Med | Quantity `1.9` was truncated to 1 and `"2"` coerced, so a decimal order was placed. | Reject non-integer JSON numbers and string coercion; field-level 400. `37394af`, `f260f8d` | HTTP: `1.9`, `2.0`, `"2"` → 400 with no database change; mutation caught. |
| R-15 | Business | R | Med | MySQL's accent-insensitive collation matched `ćl-001` to `cl-001`; one item could become two lines and bypass the 99-unit limit. | ASCII item-ID rule in both services; lines merged again by the inventory's ID. `37394af`, `f260f8d` | HTTP: `ćl-001` → 400 / 404; `OrderServiceTest` (second layer); mutation caught. |
| S-16 | Business | S | Low | Mutation: removing the sort inside the transaction went unnoticed (lines already arrive sorted). | Unit test of the transaction with unsorted input. `8d91035` | Mutation now caught. |
| S-17 | Business | S | Low | Flaky test: a random UUID can contain the CVV digits. | Assert the exact `PAY-<uuid>` format instead. `8d91035` | Repeated runs. |
| S-18 | Business | S | Low | The log check saw card data printed by MockMvc when another test failed (a test artefact, not an application leak). | Check only the output of the test's own request. `8d91035` | Mutations that log card data are caught; others no longer trip it. |
| R-19 | Business | R | Low | Opposite-order concurrency test accepted two rejections. | Both orders must succeed; stock and order counts checked. `8d91035` | A false 409 (mutation) is now caught. |
| R-20 | Business | R | Low | CVV log check missed formats like `cvv=987`. | Pattern with field boundary. `8d91035` | Logging `cvv=987` (mutation) is now caught. |
| R-21 | Gateway | R | Low | `/api` (no slash) returned the HTML page. | JSON 404 for `/api` and unknown `/api/...`. `a50f7e2` | Path matrix through the gateway. |
| S-22 | Gateway | S | Low | `/api/inventory` answered with a 301 redirect. | Narrower routes. `a50f7e2` | Path matrix. |
| R-23 | Gateway | R | Low | Prefix route matched `/api/inventory/items-extra`, returning 502 when inventory was down. | Exact `/items` plus `/items/` prefix. `a50f7e2` | Checked with inventory stopped: gateway 404. |
| S-24 | Gateway | S | Med | nginx resolved service IPs once at startup; after a service restart (new IP) the gateway returned 502 until restarted. | Resolve per request (`resolver` + variables; DNS server filled in at startup). `a50f7e2` | Restarted both services onto new IPs: recovered without restarting the gateway. |
| S-25 | Gateway | S | Low | `podman-compose up -d` kept an old container after an image rebuild, so a fix seemed not to work. | Process, not code: restart with `down` then `up -d --build`; check the container's image ID (README). | — |
| S-26 | Data | S | Low | Six listing descriptions did not match their licensed photos. | Descriptions edited. `1c3a45c` | Photos reviewed one by one. |
| S-27 | Storefront | S | High | Navigation crashed: Chrome's `window.scrollTo` returns a Promise, which an expression-bodied `useEffect` returned as its "cleanup". | Block bodies for all such effects. `f6ee9df` | Browser runs: no page errors. |
| S-28 | Storefront | S | Low | Mobile item photo was cropped to a narrow strip. | `height: auto` on the gallery image. `f6ee9df` | Mobile screenshot. |
| S-29 | Storefront | S | Low | Fixing one shortage cleared the fixes for the others. | Remove only the fixed line. `f6ee9df` | Browser stock-conflict run. |
| S-30 | Storefront | S | Low | Step headings and alerts scrolled under the sticky navigation bar. | `scroll-margin-top`; alerts scroll into view. `f6ee9df` | Screenshots. |
| S-31 | Storefront | S | Low | Two text pairings were below WCAG AA (4.42:1, 4.19:1). | Darker gold text `#7A5D19`, lighter hero gradient end. `f6ee9df` | Ratios recomputed (≥ 4.73:1). |
| R-32 | Storefront | R | Med | Checkout summary could skip a delisted item while the order still sent it. | Shared `cartProblems()` blocks checkout until fixed. `c1d3ce3`, `f6ee9df` | Browser run: item delisted at review → blocked → removed → ordered. |
| R-33 | Storefront | R | Med | `cc-*` autofill invited real card details, against the synthetic-data rule. | Autofill off on all checkout fields; test-card note; sample-data buttons. `c1d3ce3`, `f6ee9df` | Browser run: all fields `autocomplete="off"`; order with sample data only. |
| R-34 | Storefront | R | Low | An open shortage alert hid other blocking problems. | Hide only the items it lists. `f6ee9df` | Browser run with a mocked 409 plus a real delisting. |
| R-35 | Storefront | R | Low | Removing a delisted item also cleared the shortage alert. | Clear only the "not found" message. `f6ee9df` | Same run, opposite fix order. |
| R-36 | Verification | R | Med | A failed `npm ci` could still be summarized as PASS. | Install is part of the frontend step. `4b042e5` | Stand-in commands: install fails → FAIL, exit 1. |
| R-37 | Verification | R | Low | A failed summary write still exited 0. | Exit 2. `4b042e5` | `summary.md` as a directory → exit 2. |
| R-38 | Verification | R | Low | An unwritable suite log exited 1 instead of 2. | Check each log before its suite. `4b042e5` | Log as a directory → exit 2, suite not run. |
| S-39 | Verification | S | Low | `summary.md` reported the `java` on the PATH (25) while Maven ran on `JAVA_HOME` (21). | Report the JDK Maven uses. *(this commit)* | Summary now shows Maven's JDK. Also confirmed separately: all 83 tests pass on JDK 25. |
| S-40 | Verification | S | Low | Committed test logs contained the author's home path and user name (personal data, not a secret). | Logs are redacted when written (`~`, `<user>`). The earlier copy in `4b042e5` stays in history: it is not a secret, and rewriting shared history was judged worse. *(this commit)* | Regenerated logs contain neither. |

**Totals:** 40 findings: 25 from the reviewer, 15 from self-checks. All are fixed except S-25, which was a tooling behaviour and is documented.

## Checked and not changed

| Item | Decision |
|---|---|
| Small brand marks visible in some product photos (e.g. on a calculator, headphones) | Accepted by the owner: normal for second-hand listings. |
| The bag is kept in memory, so a full page reload empties it | By design: the requirements do not ask for persistence. |
| Gateway-generated errors (413 body too large, 502/504 when a service is down) are nginx pages, not JSON | Outside the API error contract, as stated in `specs/api.md`. |

## Secrets and personal data check (AC-26)

Run on 2026-12-15 over the full history (29 commits):

- **gitleaks** (`zricethezav/gitleaks`, `git` mode, full history): *no leaks found*.
- `.env` has never been committed; only `.env.example` (placeholder values) is tracked.
- The local database passwords from `.env` appear nowhere in the history.
- The instructor's `requirements/` folder has never been committed.
- Test logs are redacted when written: the home path and user name are replaced (S-40).
- No hardcoded item or order data (AC-22): searching the frontend and service source (tests excluded) for item IDs, names and prices finds only one code comment.
- All people, orders and card numbers in seed data, tests and evidence are synthetic; the only card number used is the standard test number `4111 1111 1111 1111` (and `4111222233334444` in tests).

## Own decisions

Main design decisions taken by the author during review, with the alternative considered:

- **One shared database for both services:** keeps stock deduction and order persistence in one transaction, which guarantees no partial updates. The alternative was a database per service with a saga (`specs/architecture.md`).
- **Reject `2.0` as a quantity:** "no decimal point" is a simpler rule than "decimal but integral".
- **The mock payment always approves:** the exam asks only for a simulated payment reference, so no declined-card path was built.
- **Cart page instead of a drawer, and no "message seller" button:** simpler and keyboard-friendly, and no entry point to a feature that does not exist.
- **Local deployment with a documented AWS mapping:** the exam allows either, and a local stack is reproducible by the instructor.
