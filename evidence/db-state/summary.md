# Integration evidence

Run: 2026-12-15 03:21 UTC by `scripts/verify-integration.sh` against `http://127.0.0.1:8080` (gateway only).
Each file shows the request, the response, the database before and after, and the checks.

| # | Scenario | Result |
|---|---|---|
| 01 | [Successful order](01-success.md) | PASS |
| 02 | [Insufficient stock rejects the whole order](02-insufficient-stock.md) | PASS |
| 03 | [Invalid requests are rejected with field errors](03-invalid-request.md) | PASS |
| 04 | [Unknown item is rejected](04-unknown-item.md) | PASS |
| 05 | [Two concurrent orders for the last unit](05-concurrent-last-unit.md) | PASS |
