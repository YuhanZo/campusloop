# Architecture

## Logical view

```mermaid
flowchart LR
    U[Student browser] -->|HTTP| GW[Gateway<br/>nginx]
    GW -->|serves static files| FE[Storefront<br/>React SPA]
    GW -->|HTTP /api/inventory| INV[Inventory-management<br/>service]
    GW -->|HTTP /api/orders| ORD[Order-processing<br/>service]
    ORD -->|HTTP: check availability| INV
    INV -->|JDBC: read items| DB[(MySQL<br/>campusloop)]
    ORD -->|JDBC: transaction| DB
```

Arrows point from caller to callee. All calls are synchronous.

| Component | Responsibility | Technology |
|---|---|---|
| Storefront | Catalog, cart, checkout, About Us, Contact Us | React 19, TypeScript, Vite |
| Gateway | Serves the storefront; routes `/api/*` to the services; one origin, so no cross-origin calls | nginx |
| Inventory-management service | List items, look up by ID and by name | Java 21, Spring Boot, MyBatis |
| Order-processing service | Validate orders, check availability, deduct stock, mock payment, persist orders | Java 21, Spring Boot, MyBatis |
| Database | Items, sellers, categories, orders, lines, shipping addresses | MySQL 8 |

Four containers (gateway with the built storefront, two services, database), started with one compose command (NFR-01, NFR-02).

## Key decisions

1. **Two microservices behind a gateway.** Matches the required inventory and order services; the gateway plays the role of API Gateway locally.
2. **One shared database.** Stock deduction and order persistence commit in one transaction, the simplest way to guarantee no partial updates (FR-21). Tradeoff: the services share a schema. Alternative: a database per service with a saga and compensating actions, which gives looser coupling at the cost of more complexity.
3. **Availability checked twice.** The order service first asks the inventory API (required by FR-15, gives a clear 409 early), then the conditional update in the transaction rechecks under a row lock, which handles concurrent orders (AC-20).
4. **Mock payment inside the order service.** No external payment service is required; a real gateway would replace one class.
5. **Reuse.** Service and frontend code is adapted from the author's Lab 5–8 group project; the report lists what was reused, its authors and what changed (NFR-09).

## Cloud mapping (NFR-03)

| Local component | AWS service |
|---|---|
| Storefront files | Amplify Hosting (or S3 + CloudFront) |
| Gateway | API Gateway (REST) |
| Inventory and order services | Lambda (Java 21) in a VPC |
| MySQL container | RDS for MySQL in private subnets |
| `.env` file | Secrets Manager |
| Container logs | CloudWatch Logs |

## Security

| Concern | Measure |
|---|---|
| Card data | Never stored or logged; only a `PAY-…` reference is persisted (FR-19). |
| Trust in client data | All rules re-enforced on the server; totals use database prices (AC-15). |
| SQL injection | Parameterized queries only (MyBatis `#{}`). |
| Secrets | Read from environment variables; `.env` is git-ignored; only `.env.example` is committed. |
| Database access | Services use an application user, not root. |
| Exposure | Only the gateway port is published; services and database stay on the internal network. |
| Errors | Responses never include stack traces or SQL. |
