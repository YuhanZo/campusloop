# CampusLoop: A Student-to-Student Marketplace

**CSE 5234 Distributed Enterprise Computing, Autumn 2026. Take-home final**\
**Student:** Yuhan Zhou (individual submission)\
**Selected option:** Option 1, AI-assisted software development\
**Repository:** https://github.com/YuhanZo/campusloop\
**Date:** December 2026

---

## 1. Business context

**CampusLoop** is a second-hand marketplace where college students buy from and sell to each other.

- **Problem.** Every semester students throw away textbooks, dorm furniture, electronics and hobby gear that other students would buy. General marketplaces put buyers in touch with strangers and are not organized around student life.
- **Customers.** Students aged 18–25. Buyers are mostly new students and students on a budget; sellers are graduating students and anyone clearing out at the end of a term.
- **Value proposition.** (1) *Peers, not strangers:* every seller is a student, shown with major and class year. (2) *Honest condition grades:* New, Like New, Good, Fair, with live stock levels. (3) *Built for campus culture:* categories follow what students actually trade: textbooks, dorm living, electronics, gaming, sneakers and streetwear, fandom merch, music, sports and outdoors.
- **Revenue (context only).** A small platform fee per sale; not implemented.
- **Scope.** The full buyer journey: browse, search, bag, checkout, confirmation, plus About Us and Contact Us. Out of scope: listing creation by sellers, login and student verification, real payments and carriers (all listed in `specs/requirements.md` §5).

All people, listings and orders in the system are synthetic.

## 2. Architecture

### 2.1 Logical architecture

![Figure 1. Logical architecture of the local deployment](diagrams/architecture.svg)

*Figure 1. Logical architecture. Arrows point from caller to callee and are labeled with the protocol. All integrations are synchronous.*

The system has the three tiers the assignment requires, each in its own container:

| Component | Business function | Interfaces |
|---|---|---|
| Storefront | Catalog, search, bag, checkout, confirmation, About Us, Contact Us | Calls the API on the same origin |
| Gateway (nginx) | Single entry point: serves the storefront and routes `/api/inventory/items` and `/api/orders`; JSON 404 for any other `/api` path | HTTP |
| Inventory-management service | Lists items; looks them up by ID or by name | `GET /api/inventory/items[?name=]`, `GET /api/inventory/items/{id}` |
| Order-processing service | Validates an order, checks availability through the inventory API, deducts stock and saves the order in one transaction, takes a mock payment reference | `POST /api/orders` |
| MySQL 8.4 | Items, sellers, categories, orders, order lines, shipping addresses | JDBC |

*Table 1. Components.*

### 2.2 Placing an order

![Figure 2. Sequence of POST /api/orders](diagrams/order-sequence.svg)

*Figure 2. Placing an order (`specs/api.md`).*

Availability is checked twice on purpose. The first check is the call to the inventory API, which the assignment requires and which returns a clear 409 listing every short line. The second is a conditional `UPDATE … WHERE AVAILABLE_QUANTITY >= ?` inside the transaction, which rechecks under a row lock and so handles two buyers racing for the last unit. Rows are locked in ascending item ID order, so concurrent orders cannot deadlock. If any line fails, the transaction rolls back: there are no partial updates.

### 2.3 Mapping to cloud-native services

![Figure 3. AWS mapping](diagrams/cloud-mapping.svg)

*Figure 3. How the local components map to AWS.*

| Local | AWS | Notes |
|---|---|---|
| Storefront files in the gateway image | Amplify Hosting (or S3 + CloudFront) | Static build output |
| nginx gateway | API Gateway (REST) | Same routes; the same JSON 404 for unknown paths |
| Two Spring Boot services | Two Lambda functions (Java 21) in a VPC | Both are plain Spring Boot apps; on Lambda they would run behind an adapter |
| MySQL container | RDS for MySQL in private subnets | Same schema and seed scripts |
| `.env` file | Secrets Manager | Credentials read at start |
| Container logs | CloudWatch Logs | |

*Table 2. Cloud mapping.*

I deployed this kind of stack to AWS during Labs 7–10 (API Gateway, Lambda, RDS, Amplify). For this exam the stack runs locally, which the assignment allows, so the instructor can reproduce it with one command.

### 2.4 Data model

![Figure 4. Data model](diagrams/er.svg)

*Figure 4. Data model (`db/schema.sql`).*

Constraints enforce the business rules at the last line of defense: stock can never go below 0, prices are capped at 9,999.99 (so totals cannot overflow), condition takes one of four values, and each order has exactly one shipping address. **No table has a column for a card number or CVV**: an order stores only the mock payment reference `PAY-<uuid>`.

### 2.5 Security choices

| Concern | Choice |
|---|---|
| Card data | Used in memory only; never stored, never logged (tested: AC-21); browser autofill turned off on checkout fields; the page asks for a test card |
| Trust in client data | Every rule is re-enforced on the server; totals use database prices, not client prices |
| Input validation | Per-field rules with lengths that match the columns; non-integer quantities and non-ASCII item IDs are rejected |
| SQL injection | Parameterized queries only (MyBatis `#{}`) |
| Secrets | From environment variables; `.env` is git-ignored; gitleaks found no secrets in the full history |
| Exposure | Only the gateway port is published, on `127.0.0.1`; services and database are on the internal network; the database is used through an application account, not root |
| Errors | One JSON error body; no stack traces or SQL in responses |

*Table 3. Security choices.*

**Design tradeoff.** Both services share one database, so stock deduction and order persistence commit in a single transaction, the simplest guarantee of no partial updates. The alternative is a database per service, with a saga and compensating actions: looser coupling, but more complexity than this scope needs.

## 3. Technology choices

| Layer | Technology | Why |
|---|---|---|
| Storefront | React 19, TypeScript, Vite, React Router | Typed and component-based; continues the Lab 5–7 frontend |
| Services | Java 21, Spring Boot 4.1, MyBatis | Continues Labs 7–8; explicit SQL for the conditional stock update |
| Database | MySQL 8.4 LTS | Relational with check constraints and row locks; same engine as RDS in the labs |
| Gateway | nginx 1.30 | Lightweight reverse proxy and static server, standing in for API Gateway |
| Runtime | Docker or Podman with Compose | One-command, reproducible local stack |
| Tests | JUnit 5, Mockito, Spring MockMvc, Testcontainers (MySQL 8.4), Vitest | Unit tests plus tests against the real database engine |
| Design | "Dawn & Dusk" style (inspired by otome-game UI), Cormorant Garamond and Nunito Sans | Distinctive but readable, and meets WCAG AA contrast (`docs/design/style-research.md`) |

*Table 4. Technology choices.*

## 4. Development approach

I used **spec-driven development** with Claude Code, in phases (`docs/plan.md`):

1. **Specs first (P1).** Requirements traced to the exam text, 29 Given/When/Then acceptance criteria, the API contract, the data model, the architecture and a task list, all written and reviewed before any code.
2. **Build tier by tier (P2–P5):** database, then the two services, gateway and compose, then the storefront. Each task followed the same loop: plan → my approval → implement → verify (tests, real HTTP calls, database queries, browser runs) → independent review → fixes → my review → commit.
3. **Verification (P6):** a test runner, integration checks with database evidence, screenshots, a review record and a secrets scan.

Working rules (`CLAUDE.md`): one task at a time; plan first and wait for approval; commit in logical units only after I review; meet every exam requirement without adding features beyond it.

**Independent review.** After each task I asked **Codex** to review the uncommitted changes (`AGENTS.md`: report findings only, never change code). I checked each finding against the code before deciding what to do.

**Evidence over claims.** Every behaviour that matters has a test or a recorded check. Mutation testing (deliberately breaking code to see a test fail) confirmed that the important tests really detect the bugs they target.

The history has more than 30 commits, each a logical unit with a descriptive message.

## 5. Requirements and evidence

Each requirement in `specs/requirements.md` with where it is implemented and how it was verified. Evidence paths are in the repository.

| ID | Requirement | Implementation | Verification | Status |
|---|---|---|---|---|
| FR-01 | Responsive storefront; consistent navigation and footer | `frontend/src/components/layout/` | Screenshots 01, 02, 04, 20 (desktop and 375 px) | Met |
| FR-02 | Home page | `pages/HomePage.tsx` | Screenshot 01 | Met |
| FR-03 | About Us: mission, strategy, fictional leadership | `pages/AboutPage.tsx` | Screenshot 09 | Met |
| FR-04 | Contact Us: customer support | `pages/ContactPage.tsx` | Screenshot 10 | Met |
| FR-05 | ≥ 5 items from the backend with name, price, available quantity | `pages/ShopPage.tsx`, `api/inventory.ts` (20 items) | Screenshot 03; `InventoryApiMySqlTest` | Met |
| FR-06 | Add, change or remove quantities; review the bag | `context/CheckoutContext.tsx`, `utils/cart.ts`, `pages/CartPage.tsx` | `cart.test.ts`; screenshots 11, 12 | Met |
| FR-07 | Synthetic customer information | Checkout step 1 | Screenshots 13, 16 | Met |
| FR-08 | Shipping information | Checkout step 2 | Screenshots 14, 16; DB evidence 01 | Met |
| FR-09 | Simulated payment information | Checkout step 3 | Screenshots 15, 16 | Met |
| FR-10 | Order summary and total before submitting | Review step | Screenshot 16 | Met |
| FR-11 | Unique confirmation number | `ConfirmationPage.tsx`; `CL-` + order ID (unique column) | Screenshot 17; DB evidence 01 | Met |
| FR-12 | Input validation with understandable errors | `utils/validation.ts`, `OrderValidator` | `validation.test.ts`, `OrderValidatorTest`, `OrderControllerTest`; screenshots 13–15; DB evidence 03 | Met |
| FR-13 | Inventory microservice: list items (JSON REST) | `InventoryController` | `InventoryApiMySqlTest`, `InventoryControllerTest` | Met |
| FR-14 | Look up by ID and by name | `InventoryService`, `InventoryMapper.xml` | Same tests; screenshots 05, 07 | Met |
| FR-15 | Order microservice: accept, check availability, confirm or explain | `OrderService`, `OrderPlacementService` | `OrderServiceTest`, `OrderApiMySqlTest`; DB evidence 01–05 | Met |
| FR-16 | Relational database, ≥ 5 seeded items | `db/schema.sql`, `db/seed.sql` | Compose health check; clean run | Met |
| FR-17 | Persist orders, lines, shipping, payment reference | `OrderMapper.xml` | `OrderApiMySqlTest.successfulOrderIsPersistedAndStockReduced`; DB evidence 01 | Met |
| FR-18 | No hardcoded inventory or order data | All data from the API; seed only in `db/` | Code review; screenshots show API data | Met |
| FR-19 | Never persist card numbers or CVVs | No card columns; `MockPaymentGateway` | `noCardDataIsStoredOrLogged`; autofill off (R-33) | Met |
| FR-20 | Successful order persisted, inventory reduced | Transaction in `OrderPlacementService` | DB evidence 01; screenshot 18 | Met |
| FR-21 | Insufficient stock rejected with no partial updates | Availability check plus conditional update and rollback | DB evidence 02, 05; `failedDeductionRollsBackEarlierDeductions`; screenshot 19 | Met |
| NFR-01 | Distinct tiers, running locally | `compose.yaml` (4 containers) | `evidence/clean-run.md` | Met |
| NFR-02 | Reproducible setup and commands | `README.md`, `.env.example`, scripts | `evidence/clean-run.md` | Met |
| NFR-03 | Cloud mapping documented | Section 2.3 | — | Met |
| NFR-04 | Unit tests for core logic with results | 83 automated tests | `evidence/test-results/` | Met |
| NFR-05 | Integration: success and insufficient stock, with database state | `scripts/verify-integration.sh` | `evidence/db-state/` | Met |
| NFR-06 | Review or test-driven corrections documented | — | `docs/review-findings.md` (40 findings) | Met |
| NFR-07 | Synthetic data only; no secrets | Sample data, test card, `.gitignore` | gitleaks (no leaks) | Met |
| NFR-08 | Chronological prompt log | `prompt-log/prompt-log.md` | All 138 Claude Code prompts accounted for (checked by script); Codex prompts given as representative summaries | Met |
| NFR-09 | AI disclosure; cite resources and reused code | Section 9 | — | Met |

*Table 5. Requirements and evidence. Screenshots are in `evidence/screenshots/`; DB evidence is in `evidence/db-state/`.*

## 6. Review findings

The review record (`docs/review-findings.md`) lists **40 findings**, each with its fix commit and how the fix was verified: **25 from the independent reviewer** and **15 from my own checks**. 39 were fixed in code or tests; one (podman-compose keeping old containers) is a tooling behaviour and is documented in the README.

| Phase | Findings | Examples |
|---|---|---|
| Specs | 8 | AC-19 could pass with a broken rollback, so AC-19b was added; deadlock risk led to a fixed lock order; input lengths were aligned with the columns |
| Data | 3 | DB health check could pass during initialization; listing text not matching the photos |
| Business tier | 10 | Quantity `1.9` was truncated to 1; MySQL's accent-insensitive collation could turn one item into two order lines; weak test assertions found by mutation testing |
| Gateway | 5 | nginx cached service IP addresses, so a restarted service stayed unreachable; routing edge cases |
| Storefront | 9 | A crash on navigation (Chrome's `scrollTo` returns a Promise); browser autofill offering real cards; the checkout summary able to omit an item |
| Verification | 5 | Test runner reporting PASS after a failed install; wrong JDK in the summary; personal paths in logs |

*Table 6. Review findings by phase (details in `docs/review-findings.md`).*

Two corrections illustrate the process:

- **Decimal quantities (R-14).** The reviewer reported that `"quantity": 1.9` was accepted. I reproduced it: Jackson truncated the value to 1, validation passed, and one unit was ordered. Fix: reject non-integer numbers and string coercion, and return a field-level 400. Verified over HTTP (`1.9`, `2.0` and `"2"` give 400 and leave the database unchanged) and by a mutation that re-enables truncation, which the tests now catch.
- **Weak assertion (S-13).** Mutation testing showed that `jsonPath("$.details").isEmpty()` also passes for `null`, so a missing error field would go unnoticed. The assertions now require an empty *object*, and the same mutation fails five tests.

## 7. Test results

| Suite | Kind | Tests | Result |
|---|---|---|---|
| inventory-service | Unit, MockMvc, MySQL (Testcontainers) | 18 | Pass |
| order-service | Unit, MockMvc, MySQL: transactions, rollback, concurrency, no card data | 40 | Pass |
| storefront | Vitest: validation, cart, API mapping, sample data | 25 | Pass |
| **Total** | | **83** | **Pass** |

*Table 7. Automated tests (`scripts/run-tests.sh`; logs in `evidence/test-results/`). Run on JDK 21; also checked on JDK 25.*

| # | Integration scenario (through the gateway) | Database check | Result |
|---|---|---|---|
| 01 | Successful order, 2 × cl-001 | 1 order, 1 line, 1 address; stock 3 → 1; stored confirmation number equals the response | Pass |
| 02 | Insufficient stock (1 × cl-001, 2 × cl-002) | 409 listing cl-002; no rows added; **both** stock levels unchanged | Pass |
| 03 | Invalid requests (`1.9`, ZIP `123`) | 400 with field errors; nothing written | Pass |
| 04 | Unknown item | 404; nothing written | Pass |
| 05 | Two concurrent orders for the last unit | One 201 and one 409 (`available: 0`); stock 0, never negative | Pass |

*Table 8. Integration checks (`scripts/verify-integration.sh`; before and after records in `evidence/db-state/`).*

Beyond the scripts, I also ran the full order, stock-conflict and delisted-item journeys in headless Chrome with no browser errors, recorded 20 screenshots (`evidence/screenshots/`), and did a clean-environment run that followed the README from a fresh clone (`evidence/clean-run.md`).

## 8. Reflection

- **Specs before code paid off.** Eight design gaps (an untestable rollback, a deadlock risk, unbounded inputs) were fixed on paper before any code existed, when they were cheapest to fix.
- **Correct concurrency needs evidence.** The difficult part was not the happy path but two buyers racing for the last unit. A conditional update, a fixed lock order and a transaction gave the guarantee; tests against a real MySQL, plus mutation testing, proved it.
- **The platform hides surprises.** Several defects came from behaviour I did not expect: MySQL's accent-insensitive comparison, Jackson's number coercion, nginx resolving DNS only at startup, and Chrome's `scrollTo` returning a Promise. Testing against the real engines (MySQL, Chrome, nginx), not mocks alone, is what found them.
- **AI speeds up the work, but every claim needs checking.** Claude Code produced specs, code and tests quickly, and a second tool, Codex, reviewing the uncommitted changes, found 25 issues the first pass missed. AI output can sound confident and still be wrong, though: one claim that the tests ran on JDK 25 was made before it was checked, and I corrected it once the logs showed JDK 21 (finding S-39). Keeping every plan and commit behind my review, and backing each claim with a test or a recorded check, kept the result trustworthy.
- **Next steps.** A persisted cart, student sign-in with verification, seller listing creation, a CI pipeline, and on AWS a database per service with a saga.

## 9. AI use, reused code and sources

### 9.1 AI tools

- **Tools:** Claude Code (Anthropic) in the terminal, model Claude Opus 5.5, as the development assistant; OpenAI Codex as the independent reviewer.
- **What it did:** drafted the plan, specs, code, tests, scripts, diagrams and documentation; ran builds, tests, browser checks and database queries; and, as sub-agents, sourced the licensed product photos and researched the visual style.
- **Independent review:** Codex, in a reviewer role (`AGENTS.md`), reviewed the uncommitted changes after each task; it reported findings only and changed no code.
- **My role:** I chose the option, the business idea, the name, the scope and the visual direction; approved every plan before work started; ran the reviewer and decided how to handle each finding; reviewed every change before it was committed; and checked the running application myself.
- **Prompt log:** `prompt-log/prompt-log.md`: every prompt in order (in English translation), with its task and output.

### 9.2 Reused code

The code is adapted from my CSE 5234 Lab 5–8 group project (repository `healther3/CSE5234WebApp`). Authors are listed as they appear in that repository's git history; the numbers are commit counts to each file.

| Lab file (adapted) | Original authors (git) | Used for | Main changes |
|---|---|---|---|
| `inventory-management/.../InventoryController.java`, `InventoryMapper.xml` | anemone | `inventory-service` controller and SQL | New paths and schema (category, seller, condition); `200 []` for no match; one error body; AWS Lambda packaging removed |
| `inventory-management/.../InventoryService.java` | Yujie Yang (3), anemone (2), Yuhan Zhou (1) | Name search with escaped wildcards | ASCII ID rule; not-found handling |
| `order-processing/.../OrderService.java` | anemone (3), Yuhan Zhou (2), Yujie Yang (1) | Validate, merge, check stock, total | Field-level validation, merged limits, re-merge by inventory ID, all shortages at once |
| `order-processing/.../OrderPlacementService.java`, `OrderMapper.xml` | anemone (1–2), Yujie Yang (1) | Transaction with conditional update and sorted locks | Locking read for the 409, mock payment instead of the remote payment service, new tables |
| `order-processing/.../InventoryClient.java` | Yuhan Zhou (3), anemone (2), Yujie Yang (1) | HTTP call to inventory | New path, timeouts, 404 and 502 mapping |
| `order-processing/.../OrderStockTransactionTest.java` | anemone | Idea for database transaction tests | Rewritten for MySQL Testcontainers and new cases |
| `frontend/src/api/*.ts` | Yuhan Zhou (1–3), anemone (1) | API client and order outcomes | New endpoints, fields and error mapping |
| `frontend/src/context/*.tsx` | Yuhan Zhou (3–4), anemone (1–2) | Catalog and checkout state | New data, cart limits, problems check, card data cleared |
| `frontend/src/utils/validation.ts`, `cardNumber.ts`, `orderPricing.ts`, `stock.ts` | anemone, Yujie Yang, Yuhan Zhou | Validation, card formatting, totals, stock labels | Rules mirror the new API; totals in cents |
| `services/database/schema.sql` | Yujie Yang, anemone | Table design reference | Rewritten without duplicate or legacy columns |

*Table 9. Reused code.*

Everything else is new for this final: the user interface and styles, the gateway, the compose stack, both test suites (beyond the one idea above), the scripts, specs and documentation. Dropped from the Lab project: the separate payment and shipping services, EventBridge and SNS messaging, the batch job, and AWS deployment workflows.

### 9.3 External resources

- **Product photos:** Unsplash, Wikimedia Commons (CC0, CC BY, CC BY-SA, public domain), each credited in `frontend/public/images/items/CREDITS.md`, with the changes made noted.
- **Fonts:** Cormorant Garamond and Nunito Sans (SIL Open Font License) via Fontsource.
- **Libraries:** React, React Router, Vite, Vitest, Spring Boot, MyBatis, Testcontainers, MySQL Connector/J, nginx, MySQL, under their respective open-source licenses.
- **Style research sources:** listed in `docs/design/style-research.md`. No game characters, artwork, logos or UI assets were used.
