# Requirements

Source: `requirements/` (CSE 5234 Take-Home Final, Option 1). Every item traces to that spec; nothing is added beyond it.

## 1. Business context

**CampusLoop** is a second-hand marketplace where college students buy from and sell to each other.

- **Mission:** keep useful things in circulation on campus, at student prices, with less waste.
- **Customers:** students aged 18–25. Buyers: new students and students on a budget. Sellers: graduating students and anyone clearing out at the end of a term.
- **Why CampusLoop:** every seller is a student, so buyers trade with peers rather than strangers. The catalog follows what students actually buy: textbooks, dorm living, electronics, gaming, sneakers and streetwear, fandom merch, music, sports and outdoor gear.
- **Revenue:** a small platform fee per sale (business context only; not implemented).
- **Leadership (fictional):** four founders, shown on About Us.

## 2. Functional requirements

| ID | Requirement | Spec source |
|---|---|---|
| **Presentation tier** | | |
| FR-01 | Responsive, professional storefront in React, with consistent navigation and footer on every page. | Presentation tier |
| FR-02 | Home page. | Presentation tier |
| FR-03 | About Us page: mission, strategy, fictional leadership profiles. | Presentation tier |
| FR-04 | Contact Us page: customer support. | Presentation tier |
| FR-05 | Catalog shows at least five items retrieved from the backend, each with name, price and available quantity. | Catalog and cart |
| FR-06 | Users add items to the cart, change or remove quantities, and review the cart. | Catalog and cart |
| FR-07 | Checkout collects synthetic customer information. | Checkout |
| FR-08 | Checkout collects shipping information. | Checkout |
| FR-09 | Checkout collects simulated payment information. | Checkout |
| FR-10 | Checkout shows an order summary and total before submission. | Checkout |
| FR-11 | Submitting the order shows a unique confirmation number. | Checkout |
| FR-12 | Inputs are validated; errors are understandable. | Checkout |
| **Business tier** | | |
| FR-13 | Inventory-management microservice with a JSON REST API that lists items. | Business tier |
| FR-14 | Inventory supports lookup by ID and by name. | Business tier |
| FR-15 | Order-processing microservice with a JSON REST API that accepts an order, checks inventory availability and returns a confirmation or a meaningful error. | Business tier |
| **Data tier** | | |
| FR-16 | Relational database, seeded with at least five items. | Data tier |
| FR-17 | Persist customer orders, line items, shipping information and the simulated payment reference. | Data tier |
| FR-18 | No hardcoded inventory or order data in the frontend or the services. | Data tier |
| FR-19 | Never persist raw card numbers or CVVs; store a mock payment reference instead. | Checkout |
| **Integration** | | |
| FR-20 | A successful order is persisted and inventory is reduced consistently. | Integration |
| FR-21 | An order with insufficient stock is rejected with no partial updates. | Integration |

## 3. Non-functional requirements

| ID | Requirement | Spec source |
|---|---|---|
| NFR-01 | Runs locally with distinct presentation, service/API and persistent data tiers; not a static mockup. | §2 Technology |
| NFR-02 | Reproducible setup: dependency and configuration examples, and commands to run the application and the tests. | §2, checklist |
| NFR-03 | Documented mapping to cloud-native services (API Gateway, Lambda, RDS). | §2 Technology |
| NFR-04 | Automated unit tests for core business logic (inventory validation, totals, order handling), with actual results. | §5 Testing |
| NFR-05 | Integration checks for a successful order and an insufficient-stock order, including database state. | §5 Testing |
| NFR-06 | Document at least one review or test-driven correction if identified; if no defect is found, explain the checks performed. Identify own decisions and verification steps. | §5 Testing |
| NFR-07 | Synthetic data only; no secrets, real customer data or payment credentials in the repository. | General |
| NFR-08 | Chronological prompt log of every AI prompt (number or timestamp, tool, full prompt, task, output summary). | §4 Prompt log |
| NFR-09 | Disclose AI tools and their contribution; cite external resources and reused code. | General |

## 4. Deliverables

| ID | Deliverable | Contents |
|---|---|---|
| D-01 | Report | Name, option, numbered sections, labeled diagrams and tables: business context, architecture diagram, technology choices, development approach, review findings, test results, brief reflection. |
| D-02 | GitHub repository | Source, README, configuration examples, schema and seed scripts, run and test commands; instructor access. |
| D-03 | Prompt log | Per NFR-08, with supporting artifacts. |
| D-04 | Demo recording | Suggested 5–8 minutes: storefront, successful order, insufficient-stock rejection, persistent database changes. |

## 5. Out of scope

- Seller listing creation (sellers and items come from seed data).
- Login and student verification.
- Real payment processing and real shipping carriers.
- Cloud deployment (mapping documented instead, NFR-03).
