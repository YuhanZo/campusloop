# API Contract

JSON over HTTP. The browser calls everything through the gateway at `/api`. The services listen on internal ports only.

## Error format

Every error response from the services uses one shape. `details` is always present (`{}` when empty).

```json
{ "error": "VALIDATION_FAILED", "message": "Readable summary.", "details": { } }
```

| Status | `error` | When |
|---|---|---|
| 400 | `VALIDATION_FAILED` | Missing or invalid fields; `details` maps each field to a message |
| 404 | `ITEM_NOT_FOUND` | Unknown item ID |
| 409 | `INSUFFICIENT_STOCK` | One or more lines exceed stock; `details.shortages` lists them |
| 502 | `INVENTORY_UNAVAILABLE` | Order service cannot reach inventory |
| 500 | `INTERNAL_ERROR` | Unexpected failure; no internal details exposed |
| 404 | `NOT_FOUND` | Unknown path |
| 405 | `METHOD_NOT_ALLOWED` | Wrong HTTP method; the `Allow` header lists the valid ones |

Errors produced by the gateway itself (for example 502 when a service is not running) are outside this contract.

## Inventory service

### `GET /api/inventory/items`
Lists all items. Optional `?name=` filters by case-insensitive substring of the name.

`200`:
```json
[
  {
    "id": "cl-001",
    "name": "TI-84 Plus Graphing Calculator",
    "description": "Three calculators left over from a tutoring program. All tested, with fresh batteries.",
    "condition": "Good",
    "price": 45.00,
    "availableQuantity": 3,
    "imageUrl": "/images/items/cl-001.webp",
    "category": { "id": "textbooks", "name": "Textbooks" },
    "seller": { "id": 1, "displayName": "Maya R.", "major": "Mechanical Engineering", "classYear": "Junior" }
  }
]
```
No match for `name` returns `200` with `[]`.

### `GET /api/inventory/items/{id}`
`200`: one item, same shape as above. `404`: `ITEM_NOT_FOUND`, also for any ID that is not 1–16 ASCII letters, digits or hyphens (the same rule as the order service).

## Order service

### `POST /api/orders`

Request:
```json
{
  "customer": { "name": "Alex Kim", "email": "alex.kim@example.edu" },
  "items": [ { "itemId": "cl-001", "quantity": 1 } ],
  "shipping": {
    "recipientName": "Alex Kim",
    "addressLine1": "123 College Rd",
    "addressLine2": "Apt 4",
    "city": "Columbus",
    "state": "OH",
    "zip": "43210"
  },
  "payment": {
    "cardHolderName": "Alex Kim",
    "cardNumber": "4111111111111111",
    "expirationDate": "12/28",
    "cvv": "123"
  }
}
```

Validation (server-side, also mirrored in the frontend):

Maximum lengths match the database columns, so any input that passes validation can be stored.

| Field | Rule |
|---|---|
| `customer.name` | required, ≤ 128 |
| `customer.email` | required, valid email, ≤ 255 |
| `items` | 1–50 distinct items after merging duplicates |
| `items[].itemId` | required, ≤ 16, ASCII letters, digits and hyphens only |
| `items[].quantity` | JSON integer ≥ 1 (decimals such as `1.9` or `2.0` and strings such as `"2"` are rejected); merged quantity per item ≤ 99 |
| `shipping.recipientName` | required, ≤ 128 |
| `shipping.addressLine1` | required, ≤ 255 |
| `shipping.addressLine2` | optional, ≤ 255 |
| `shipping.city` | required, ≤ 64 |
| `shipping.state` | two-letter US state code |
| `shipping.zip` | `12345` or `12345-6789` |
| `payment.cardHolderName` | required, ≤ 128 (not stored) |
| `payment.cardNumber` | 13–19 digits |
| `payment.expirationDate` | `MM/YY`, not in the past |
| `payment.cvv` | 3–4 digits |

Processing order:
1. Validate each field and each line (400 on failure).
2. Merge duplicate lines by `itemId`, adding quantities without overflow.
3. Validate the merged limits: at most 50 items, at most 99 units per item (400 on failure).
4. Fetch each item from the inventory service (404 if unknown, 502 if unreachable). Merge again by the canonical ID that inventory returns, recheck the per-item limit (400), then check each quantity against `availableQuantity` (409 if short).
5. Compute the total from inventory prices.
6. In one database transaction: deduct stock with the conditional update, one item at a time in ascending `itemId` order (a fixed order, so concurrent orders cannot deadlock), take a mock payment reference, insert the order, its lines and its shipping address. If any deduction fails, read that item's current stock with a locking read in the same transaction, roll back everything, and return 409 with that value as `available`.
7. Return the confirmation.

The mock payment accepts any valid card and returns `PAY-<uuid>`. Card data is used in memory only: never stored, never logged.

`201`:
```json
{
  "confirmationNumber": "CL-000042",
  "total": 45.00,
  "lines": [ { "itemId": "cl-001", "name": "TI-84 Plus Graphing Calculator", "unitPrice": 45.00, "quantity": 1, "lineTotal": 45.00 } ]
}
```

`409`:
```json
{
  "error": "INSUFFICIENT_STOCK",
  "message": "Some items do not have enough stock.",
  "details": { "shortages": [ { "itemId": "cl-007", "requested": 2, "available": 1 } ] }
}
```
