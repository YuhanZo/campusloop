# 05. Two concurrent orders for the last unit

Gateway: `http://127.0.0.1:8080`. Run: 2026-12-15 03:21 UTC by `scripts/verify-integration.sh`.

## Request

Two `POST /api/orders` sent at the same time, each 1 × cl-002 (stock 1). The losing order is stopped either by the inventory check or by the conditional update inside the transaction; both report `available: 0`. The forced in-transaction race is covered by `OrderApiMySqlTest` (AC-20, AC-20b).

## Response

HTTP 201 and 409

```json
First request:
{"confirmationNumber":"CL-000002","total":22.00,"lines":[{"itemId":"cl-002","name":"Organic Chemistry Model Kit","unitPrice":22.00,"quantity":1,"lineTotal":22.00}]}
Second request:
{"error":"INSUFFICIENT_STOCK","message":"Some items do not have enough stock.","details":{"shortages":[{"itemId":"cl-002","requested":1,"available":0}]}}
```

## Database before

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

## Database after

```
+--------+--------------------------------+--------------------+
| ID     | NAME                           | AVAILABLE_QUANTITY |
+--------+--------------------------------+--------------------+
| cl-001 | TI-84 Plus Graphing Calculator |                  1 |
| cl-002 | Organic Chemistry Model Kit    |                  0 |
+--------+--------------------------------+--------------------+
+----+---------------------+---------------+-------+------------------------------------------+-----------+
| ID | CONFIRMATION_NUMBER | CUSTOMER_NAME | TOTAL | PAYMENT_REFERENCE                        | STATUS    |
+----+---------------------+---------------+-------+------------------------------------------+-----------+
|  1 | CL-000001           | Jordan Lee    | 90.00 | PAY-3cb1b473-0aa8-4777-94f1-515068ed900e | Confirmed |
|  2 | CL-000002           | Jordan Lee    | 22.00 | PAY-f9440e13-472a-47b4-8aad-27fccb40a48d | Confirmed |
+----+---------------------+---------------+-------+------------------------------------------+-----------+
+----------+---------+--------------------------------+------------+----------+------------+
| ORDER_ID | ITEM_ID | ITEM_NAME                      | UNIT_PRICE | QUANTITY | LINE_TOTAL |
+----------+---------+--------------------------------+------------+----------+------------+
|        1 | cl-001  | TI-84 Plus Graphing Calculator |      45.00 |        2 |      90.00 |
|        2 | cl-002  | Organic Chemistry Model Kit    |      22.00 |        1 |      22.00 |
+----------+---------+--------------------------------+------------+----------+------------+
+----------+----------------+----------+-------+-------+
| ORDER_ID | RECIPIENT_NAME | CITY     | STATE | ZIP   |
+----------+----------------+----------+-------+-------+
|        1 | Jordan Lee     | Columbus | OH    | 43210 |
|        2 | Jordan Lee     | Columbus | OH    | 43210 |
+----------+----------------+----------+-------+-------+
```

## Checks: PASS

| Check | Actual | Expected | |
|---|---|---|---|
| HTTP statuses | `201 409` | `201 409` | ✅ |
| loser reports available 0 | `"available":0` | `"available":0` | ✅ |
| orders / lines / addresses | `2/2/2` | `2/2/2` | ✅ |
| cl-002 stock (not negative) | `0` | `0` | ✅ |
