# CampusLoop

A second-hand marketplace where college students buy from and sell to each other. Built for the CSE 5234 take-home final (Option 1: a working multi-tier e-commerce application) by Yuhan Zhou.

- **Presentation tier:** React storefront (Home, catalog with search and category filter, item detail, bag, four-step checkout, confirmation, About Us, Contact Us).
- **Business tier:** two Spring Boot microservices with JSON REST APIs: **inventory-management** (list, look up by ID or name) and **order-processing** (validate, check availability, deduct stock and save the order in one transaction).
- **Data tier:** MySQL 8.4 with schema and seed scripts.
- **Gateway:** nginx serves the storefront and routes `/api/*` to the services, as API Gateway would on AWS.

All people, listings and orders are synthetic. Payment is simulated: no card is charged or stored.

## Quick start

You need **Docker** (with the Compose plugin) or **Podman** with `podman-compose`. Nothing else: the services and the storefront are built inside containers.

```bash
git clone https://github.com/YuhanZo/campusloop.git
cd campusloop
cp .env.example .env          # then replace the placeholder passwords in .env
docker compose up -d --build  # Podman: podman-compose up -d --build
```

The first build downloads dependencies and takes a few minutes. When all four containers are up (`docker compose ps`: db, inventory-service and order-service show *healthy*), open **http://localhost:8080**.

If port 8080 is taken, set another one in `.env` (for example `GATEWAY_PORT=8081`) and run the `up` command again.

### Try it

1. Browse **Shop**, search by name (for example `guitar`) or filter by category.
2. Open a listing and **Add to bag**; quantities stop at the available stock.
3. **Bag → Checkout.** Use the **Fill sample details**, **Fill sample address** and **Fill test card** buttons. Do not enter real data; the test card is `4111 1111 1111 1111`.
4. **Place order** to get a confirmation number. The stock of what you bought goes down.

### Stop or reset

```bash
docker compose down       # stop; data is kept
docker compose down -v    # stop and delete the database: the next `up` reloads the seed data
```

After changing code, rebuild with `docker compose up -d --build`. **With podman-compose,** run `podman-compose down` first, then `podman-compose up -d --build`: `up` alone can keep the old containers.

## Tests

The automated tests need **JDK 21+**, **Maven 3.9+**, **Node 22+**, and Docker or Podman (the service tests start MySQL 8.4 in a container with Testcontainers).

```bash
scripts/run-tests.sh
```

This runs both services' tests (unit tests and the MySQL tests: transaction rollback, concurrent orders, no card data stored) and the storefront tests, then writes the full logs and `summary.md` to `evidence/test-results/`. Exit code: 0 pass, 1 a suite failed, 2 results could not be written.

With **Podman only**, enable its API socket once so Testcontainers can use it: `systemctl --user enable --now podman.socket`. The script then finds it automatically.

### Integration checks

On a **fresh** running stack (`down -v`, then `up -d`):

```bash
scripts/verify-integration.sh
```

This sends five scenarios through the gateway (successful order, insufficient stock, invalid requests, unknown item, two concurrent orders for the last unit) and records each request, response and the database state before and after in `evidence/db-state/`. It refuses to run on a used database (exit 2) because the expected stock levels would not hold.

## Project layout

| Path | Contents |
|---|---|
| `specs/` | Requirements, acceptance criteria, API contract, data model, architecture, tasks (written before the code) |
| `db/` | `schema.sql`, `seed.sql` (loaded automatically on the first start) |
| `services/inventory-service/` | Inventory-management microservice (Java 21, Spring Boot, MyBatis) |
| `services/order-service/` | Order-processing microservice |
| `frontend/` | React storefront (TypeScript, Vite) |
| `gateway/` | nginx configuration and the image that builds and serves the storefront |
| `scripts/` | `run-tests.sh`, `verify-integration.sh` |
| `evidence/` | Test logs, database before/after records, screenshots |
| `docs/` | Report (`report.docx`, `report.pdf`), diagrams, review findings, plan, style research |
| `recording/` | Demonstration video (5 minutes) and its narration script |
| `compose.yaml`, `.env.example` | The local stack and its configuration template |

## API

Through the gateway (`http://localhost:8080`):

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/inventory/items` | All items; `?name=` filters by name (case-insensitive) |
| GET | `/api/inventory/items/{id}` | One item, or 404 |
| POST | `/api/orders` | Place an order: 201 with a confirmation number; 400, 404, 409 or 502 with a JSON error body |

Full contract: [`specs/api.md`](specs/api.md).

## Troubleshooting

| Problem | Fix |
|---|---|
| `set MYSQL_ROOT_PASSWORD in .env` | Create `.env` from `.env.example` first. |
| Port 8080 already in use | Set `GATEWAY_PORT` in `.env`. |
| The page shows 502 right after `up` | The services are still starting; wait until they are *healthy*. |
| Code changes do not show up (Podman) | `podman-compose down`, then `podman-compose up -d --build`. |
| Tests cannot start containers (Podman) | `systemctl --user enable --now podman.socket`. |

## Credits

- Code adapted from the author's Lab 5–8 group project (CSE 5234 Autumn 2026); details and original authors are in the report ([`docs/report.pdf`](docs/report.pdf)), section 10.2.
- Product photos: see [`frontend/public/images/items/CREDITS.md`](frontend/public/images/items/CREDITS.md).
- Fonts: Cormorant Garamond and Nunito Sans (SIL Open Font License), self-hosted through Fontsource.
- Built with Claude Code; see the AI-use statement in the report.
