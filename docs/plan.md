# CampusLoop: Master Plan

Goal: full marks on CSE 5234 Take-Home Final, Option 1 (solo).
Approach: spec-driven development (spec → implement → verify), with evidence for every requirement.
Spec: `requirements/` (local only).

## Phases

| Phase | Scope | Deliverables | Rubric (points) | Done when |
|---|---|---|---|---|
| P0 Setup ✅ | Repo, rules, instructor spec | `CLAUDE.md`, `.gitignore`, `requirements/` | — | Done |
| P1 Specs | Business context, FR/NFR, acceptance criteria, API, data model, architecture, tasks | `specs/` (6 files) | Requirements 10, Process 20 | Each file approved; every instructor requirement covered, nothing added |
| P2 Data tier | Clean schema; seed with student sellers and second-hand listings | `db/schema.sql`, `db/seed.sql` | Data tier 15 | Container starts and loads schema and seed automatically |
| P3 Business tier | Port inventory and order services from the Lab project: drop AWS dependencies, mock payment, consistent errors | `services/` + unit tests | Business/API 15, Testing 15 | Unit tests pass; insufficient stock rolls back the whole order |
| P4 Integration | nginx gateway + compose, one-command start | `gateway/`, `compose.yaml`, `.env.example` | Architecture 10 | `compose up` serves every API through the gateway |
| P5 Presentation tier | Port the Lab frontend with a new CampusLoop UI: Home, About, Contact, catalog, cart, checkout, confirmation; validation and errors; frontend tests | `frontend/` | Presentation 15 | Full order flow works; all data comes from the backend |
| P6 Verification | Integration checks (success and insufficient stock, with database state); review and corrections; verify every acceptance criterion; clean-environment run | `scripts/`, `evidence/`, `docs/review-findings.md` (traceability matrix: report section 5) | Testing 15, Requirements 10 | Evidence for every acceptance criterion; at least one finding → fix → re-check |
| P7 Documentation | README; diagrams, cloud mapping, security; report; prompt log; code provenance; AI disclosure | `README.md`, `docs/`, `prompt-log/` | Process 20, Architecture 10 | Every report section matches the submission checklist |
| P8 Demo and submission | 5–8 minute recording; checklist review; instructor repository access | Video (outside the repo), submission | Architecture 10 | Every checklist item ticked |

## Working rules

- Break each phase into a small plan; start only after approval. One task at a time.
- Commit and push per logical unit; report each commit.
- Update the prompt log at the end of each phase.
- At the end of each phase, re-check the instructor spec for gaps.

## Key decisions

- Name: CampusLoop, a second-hand marketplace for college students.
- Code: reuse the Lab 5–8 group project heavily (new UI and some interactions); disclose reused code in the report.
- Out of scope: seller listing creation, login and student verification (sellers come from seed data).
- Runtime: local, with distinct tiers (React, two Spring Boot microservices behind an nginx gateway, MySQL), started with compose; the report maps each component to AWS (API Gateway, Lambda, RDS).
- The two services share one MySQL database so that stock deduction and order persistence happen in one transaction; the report explains this tradeoff and the alternative (database per service with a saga).

## Open items

1. Deadline (Carmen).
2. Install a compose tool before P2 (`sudo dnf install podman-compose`).
3. Instructor GitHub username before P8 (private repository access).
4. Image source for listings and seller avatars (AI-generated or a free stock library, credited).
5. Where the prompt log starts (proposed: P1).
