# 01. Successful order

Gateway: `http://127.0.0.1:8080`. Run: 2026-12-15 03:21 UTC by `scripts/verify-integration.sh`.

## Request

`POST /api/orders`: 2 × cl-001 (stock 3), synthetic customer and test card.

## Response

HTTP 201

```json
{"confirmationNumber":"CL-000001","total":90.00,"lines":[{"itemId":"cl-001","name":"TI-84 Plus Graphing Calculator","unitPrice":45.00,"quantity":2,"lineTotal":90.00}]}
```

## Database before

```
+--------+--------------------------------+--------------------+
| ID     | NAME                           | AVAILABLE_QUANTITY |
+--------+--------------------------------+--------------------+
| cl-001 | TI-84 Plus Graphing Calculator |                  3 |
| cl-002 | Organic Chemistry Model Kit    |                  1 |
+--------+--------------------------------+--------------------+
```

## Database after

```
+--------+--------------------------------+--------------------+
| ID     | NAME                           | AVAILABLE_QUANTITY |
+--------+--------------------------------+--------------------+
| cl-001 | TI-84 Plus Graphing Calculator |                  1 |
| cl-002 | Organic Chemistry Model Kit    |                  1 |
+--------+--------------------------------+--------------------+
+----+---------------------+---------------+-------+------------------------------------------+-----------+
| ID | CONFIRMATION_NUMBER | CUSTOMER_NAME | TOTAL | PAYMENT_REFERENCE                        | STATUS    |
+----+---------------------+---------------+-------+------------------------------------------+-----------+
|  1 | CL-000001           | Jordan Lee    | 90.00 | PAY-3cb1b473-0aa8-4777-94f1-515068ed900e | Confirmed |
+----+---------------------+---------------+-------+------------------------------------------+-----------+
+----------+---------+--------------------------------+------------+----------+------------+
| ORDER_ID | ITEM_ID | ITEM_NAME                      | UNIT_PRICE | QUANTITY | LINE_TOTAL |
+----------+---------+--------------------------------+------------+----------+------------+
|        1 | cl-001  | TI-84 Plus Graphing Calculator |      45.00 |        2 |      90.00 |
+----------+---------+--------------------------------+------------+----------+------------+
+----------+----------------+----------+-------+-------+
| ORDER_ID | RECIPIENT_NAME | CITY     | STATE | ZIP   |
+----------+----------------+----------+-------+-------+
|        1 | Jordan Lee     | Columbus | OH    | 43210 |
+----------+----------------+----------+-------+-------+
```

## Checks: PASS

| Check | Actual | Expected | |
|---|---|---|---|
| HTTP status | `201` | `201` | ✅ |
| orders / lines / addresses | `1/1/1` | `1/1/1` | ✅ |
| cl-001 stock | `1` | `1` | ✅ |
| stored confirmation number equals response | `CL-000001` | `CL-000001` | ✅ |
| stored total | `90.00` | `90.00` | ✅ |
| payment reference is a mock PAY- token | `1` | `1` | ✅ |
| line item | `cl-001 x2 = 90.00` | `cl-001 x2 = 90.00` | ✅ |
