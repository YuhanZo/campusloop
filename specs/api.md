# API Contract

JSON over HTTP. The browser calls everything through the gateway at `/api`. The services listen on internal ports only.

## Error format

Every error response uses one shape:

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

## Inventory service

### `GET /api/inventory/items`
Lists all items. Optional `?name=` filters by case-insensitive substring of the name.

`200`:
```json
[
  {
    "id": "cl-001",
    "name": "TI-84 Plus Graphing Calculator",
    "description": "Works perfectly; new batteries.",
    "condition": "Good",
    "price": 45.00,
    "availableQuantity": 1,
    "imageUrl": "/images/items/cl-001.webp",
    "category": { "id": "textbooks", "name": "Textbooks" },
    "seller": { "id": 1, "displayName": "Maya R.", "major": "Mechanical Engineering", "classYear": "Junior" }
  }
]
```
No match for `name` returns `200` with `[]`.

### `GET /api/inventory/items/{id}`
`200`: one item, same shape as above. `404`: `ITEM_NOT_FOUND`.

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

| Field | Rule |
|---|---|
| `customer.name` | required |
| `customer.email` | required, valid email |
| `items` | at least one line; `itemId` required; `quantity` integer ≥ 1 |
| `shipping.recipientName`, `addressLine1`, `city` | required |
| `shipping.addressLine2` | optional |
| `shipping.state` | two-letter US state code |
| `shipping.zip` | `12345` or `12345-6789` |
| `payment.cardHolderName` | required |
| `payment.cardNumber` | 13–19 digits |
| `payment.expirationDate` | `MM/YY`, not in the past |
| `payment.cvv` | 3–4 digits |

Processing order:
1. Validate the request (400 on failure).
2. Merge duplicate lines by `itemId`.
3. Fetch each item from the inventory service (404 if unknown, 502 if unreachable) and check requested quantity against `availableQuantity` (409 if short).
4. Compute the total from inventory prices.
5. In one database transaction: deduct stock with the conditional update (409 and roll back if any line fails), take a mock payment reference, insert the order, its lines and its shipping address.
6. Return the confirmation.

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
