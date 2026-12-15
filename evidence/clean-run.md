# Clean-environment run (AC-23)

On 2026-12-15 the repository was cloned into an empty folder and set up by following `README.md` step by step, as a new user would. Port 8080 was already in use on the machine, so the README's instruction for that case was used (`GATEWAY_PORT=8091`).

Machine: Linux, Podman 5.8.9 with podman-compose 1.6.0, JDK 21 (Maven), Node 22.

| Step (README section) | Command | Result |
|---|---|---|
| Quick start: clone | `git clone …` into a new folder | OK |
| Quick start: configuration | `cp .env.example .env`; replace the placeholder passwords; set `GATEWAY_PORT=8091` | OK |
| Quick start: build | `podman-compose build --no-cache` (forced a build without any cached layers: 36 build steps, 0 cache hits, 46 s) | OK |
| Quick start: start | `podman-compose up -d --build` | db, inventory-service, order-service *healthy*; gateway on `127.0.0.1:8091` |
| Quick start: open | `http://localhost:8091` | 200, storefront loads |
| Tests | `scripts/run-tests.sh` | exit 0: 18 + 40 + 25 tests passed |
| Integration checks (fresh stack) | `scripts/verify-integration.sh` | exit 0: 5 of 5 scenarios passed |
| Stop or reset | `podman-compose down -v`, then `podman-compose up -d` | Fresh database with the seed data |
| Try it (in a browser) | Search `guitar`, add 2 × calculator and the yoga set, check out with the sample buttons, place the order | Confirmation `CL-000001`; bag emptied; calculator stock 3 → 1; no browser errors |
| Troubleshooting | `compose` without `.env` | Shows `set MYSQL_ROOT_PASSWORD in .env`, as documented |

Nothing in the README had to be corrected. The clone and its containers were removed afterwards.
