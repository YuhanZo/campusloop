# Tasks

Status: ☐ to do · ◐ in progress · ☑ done. One task at a time; each ends with a commit.

## P2 Data tier
| ID | Task | Covers | Status |
|---|---|---|---|
| T2.1 | `db/schema.sql`: tables and constraints from `data-model.md` | FR-16, FR-17, FR-19 | ☑ |
| T2.2 | `db/seed.sql`: categories, sellers, ~20 items | FR-16 | ☑ |
| T2.3 | `compose.yaml` with the MySQL service; schema and seed load on first start | AC-17 | ☑ |

## P3 Business tier
| ID | Task | Covers | Status |
|---|---|---|---|
| T3.1 | Inventory service: port from Lab, remove AWS dependencies, new schema, endpoints per `api.md` | FR-13, FR-14 | ☑ |
| T3.2 | Inventory unit tests | AC-10, AC-11 | ☑ |
| T3.3 | Order service: port from Lab; validation, line merge, inventory check, transaction, mock payment, error format | FR-15, FR-17, FR-19–21 | ☑ |
| T3.4 | Order unit tests: validation (incl. length limits), totals, merge, success, insufficient stock, rollback after partial deduction, concurrency, no card data; transaction tests on MySQL (Testcontainers), including opposite item order | AC-12–16, AC-16b, AC-18–21, AC-19b, AC-20b | ☑ |
| T3.5 | Dockerfiles for both services | NFR-01 | ☑ |

## P4 Integration
| ID | Task | Covers | Status |
|---|---|---|---|
| T4.1 | `gateway/nginx.conf`: static files and `/api` routing | NFR-01 | ☑ |
| T4.2 | Full `compose.yaml` and `.env.example` | NFR-02, NFR-07 | ☑ |

## P5 Presentation tier
| ID | Task | Covers | Status |
|---|---|---|---|
| T5.1 | Port the Lab frontend; point the API layer at the new contract | FR-05, FR-18 | ☑ |
| T5.2 | CampusLoop UI: layout, navigation, footer, Home | FR-01, FR-02 | ☑ |
| T5.3 | About Us and Contact Us | FR-03, FR-04 | ☑ |
| T5.4 | Catalog, search, item detail with condition and seller | FR-05, FR-14 | ☑ |
| T5.5 | Cart | FR-06 | ☑ |
| T5.6 | Checkout: customer, shipping, payment, review, confirmation; validation (same length limits as the API) and error display | FR-07–12 | ☑ |
| T5.7 | Frontend unit tests (validation, cart totals) | AC-04, AC-07 | ☑ |
| T5.8 | Build the storefront into the gateway image | NFR-01 | ☑ |

## P6 Verification
| ID | Task | Covers | Status |
|---|---|---|---|
| T6.1 | `scripts/run-tests.sh`: all unit tests and the MySQL (Testcontainers) tests, output to `evidence/test-results/` | AC-24, AC-19b, AC-20b | ☑ |
| T6.2 | `scripts/verify-integration.sh`: success and insufficient-stock scenarios with database state; 400 and 404 requests leave no rows; concurrent orders for the last unit | AC-13, AC-14, AC-18–20, AC-25 | ☑ |
| T6.3 | Code review, including a secrets check of the repository; record findings, fixes and re-checks in `docs/review-findings.md` | NFR-06, AC-26 | ☑ |
| T6.4 | Manual checks with screenshots | AC-01–08, AC-22 | ☑ |
| T6.5 | Traceability matrix: merged into the report, section 5 (requirement → implementation → verification → status) | FR-all | ☑ |
| T6.6 | Clean-environment run following the README | AC-23 | ☑ |

## P7 Documentation
| ID | Task | Covers | Status |
|---|---|---|---|
| T7.1 | `README.md`: setup, run, test, layout | NFR-02 | ☑ |
| T7.2 | Diagrams: architecture, ER | D-01 | ☑ |
| T7.3 | Report | D-01, NFR-03, NFR-09 | ☑ |
| T7.4 | Prompt log | NFR-08, D-03 | ☑ |

## P8 Demo and submission
| ID | Task | Covers | Status |
|---|---|---|---|
| T8.1 | Record the demo | D-04 | ☐ |
| T8.2 | Submission checklist review; instructor repository access | D-01–D-04 | ☐ |
