# Acceptance Criteria

Format: Given / When / Then. Each criterion names its requirement and how it is verified: **U** unit test, **I** integration check (API + database), **M** manual check with screenshot.

## Presentation tier

| ID | Req | Criterion | Verify |
|---|---|---|---|
| AC-01 | FR-01 | Every page shows the same navigation bar and footer; layout works at 375 px and 1280 px wide. | M |
| AC-02 | FR-02–04 | Home, About Us (mission, strategy, four fictional leaders) and Contact Us (support channels) are reachable from the navigation. | M |
| AC-03 | FR-05 | Given the seeded database, when the catalog loads, then at least five items show name, price and available quantity, all fetched from the inventory API. | M, I |
| AC-04 | FR-06 | Given an item in the cart, when the user changes its quantity or removes it, then the cart and its total update. Quantity cannot go below 1 or above available stock. | U, M |
| AC-05 | FR-07–10 | Checkout collects customer, shipping and payment details, then shows each line, quantity, line total and order total before submission. | M |
| AC-06 | FR-11 | Given a valid order, when it is submitted, then the confirmation page shows the confirmation number returned by the API. | M |
| AC-07 | FR-12 | Given an invalid field (e.g. ZIP `123`, past expiry date), when the user continues, then the field shows a specific message and the form does not advance. | U, M |
| AC-08 | FR-12, FR-21 | Given the API rejects an order for stock, then the user sees which items are short and their available quantity. | M |

## Business tier

| ID | Req | Criterion | Verify |
|---|---|---|---|
| AC-09 | FR-13 | `GET /api/inventory/items` returns 200 and a JSON array of all items. | I |
| AC-10 | FR-14 | `GET /api/inventory/items/{id}` returns 200 and the item; an unknown ID returns 404 with a JSON error. | U, I |
| AC-11 | FR-14 | `GET /api/inventory/items?name=calc` returns items whose name contains "calc", case-insensitive; no match returns 200 and `[]`. | U, I |
| AC-12 | FR-15 | A valid `POST /api/orders` returns 201 with a confirmation number and the server-computed total. | U, I |
| AC-13 | FR-15 | A request with missing, invalid or over-length fields (limits in `api.md`) returns 400 with a message per field; nothing is written to the database. Example: `quantity` of `1.9`, `2.0` or `"2"` returns 400 and leaves stock and orders unchanged. | U, I |
| AC-14 | FR-15 | An order for an unknown item returns 404; nothing is written. | U, I |
| AC-15 | FR-15 | The order total uses database prices, not prices sent by the client. | U |
| AC-16 | FR-15 | Duplicate lines for the same item are merged before the limit and stock checks; two lines of 60 units of one item return 400. | U |
| AC-16b | FR-15 | One item never becomes two lines: an item ID outside ASCII letters, digits and hyphens (e.g. `ćl-001`) returns 400 from the order API and 404 from the inventory API; and lines whose IDs resolve to the same inventory item are merged by that item's ID, with the limit rechecked. Stock and orders stay unchanged on rejection. | U, I |

## Data tier and integration

| ID | Req | Criterion | Verify |
|---|---|---|---|
| AC-17 | FR-16 | A fresh start creates the schema and loads at least five items with no manual step. | I |
| AC-18 | FR-17, FR-20 | Given item A with stock 3, when an order for 2 of A succeeds, then A's stock is 1; the order, its line items, its shipping address and its payment reference exist in the database; and the order's `CONFIRMATION_NUMBER` is not null and equals the number the API returned. | U, I |
| AC-19 | FR-21 | Given item A with stock 3 and item B with stock 1, when an order asks for 1 of A and 2 of B, then the API returns 409 listing B (requested 2, available 1), and no stock changes and no order rows exist for it. | U, I |
| AC-19b | FR-21 | Given items A (`cl-001`) and B (`cl-002`) both pass the availability check, when B's stock drops before the transaction so that A's deduction succeeds and B's fails, then the API returns 409 listing B, A's stock is restored, and no order, line or address rows remain. Ascending ID order makes A deduct first. Verified on MySQL. | I |
| AC-20 | FR-21 | Given two concurrent orders for the last unit of an item, then exactly one succeeds, the other gets 409 with `available` 0, and stock never goes below 0. Verified on MySQL. | U, I |
| AC-20b | FR-21 | Given two concurrent orders for items A and B, listed as A, B in one and B, A in the other, then neither fails with a database error; each returns 201 or 409. Verified on MySQL. | I |
| AC-21 | FR-19 | After any order, no database column holds a card number or CVV; only a `PAY-…` reference is stored. Card data never appears in logs. | U, I |
| AC-22 | FR-18 | The frontend and the services contain no item or order data; all of it comes from the database. | M (code review) |

## Non-functional

| ID | Req | Criterion | Verify |
|---|---|---|---|
| AC-23 | NFR-01, NFR-02 | On a clean machine, following the README, one command starts all tiers and the storefront works. | M |
| AC-24 | NFR-04 | One command runs all unit tests; output is saved under `evidence/test-results/`. | U |
| AC-25 | NFR-05 | One script runs the success and insufficient-stock scenarios and records database state before and after under `evidence/db-state/`. | I |
| AC-26 | NFR-07 | The repository holds no secrets: `.env` is ignored and only `.env.example` is committed. | M |
