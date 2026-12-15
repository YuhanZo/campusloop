# 03. Invalid requests are rejected with field errors

Gateway: `http://127.0.0.1:8080`. Run: 2026-12-15 03:21 UTC by `scripts/verify-integration.sh`.

## Request

Two `POST /api/orders`: (a) 1 × cl-002 with quantity `1.9`; (b) 1 × cl-002 with ZIP `123`.

## Response

HTTP 400 and 400

```json
a) quantity 1.9:
{"error":"VALIDATION_FAILED","message":"Some fields are missing or invalid.","details":{"items[0].quantity":"Must be a whole number."}}
b) ZIP 123:
{"error":"VALIDATION_FAILED","message":"Some fields are missing or invalid.","details":{"shipping.zip":"Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789)."}}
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
| HTTP statuses | `400 400` | `400 400` | ✅ |
| (a) field error on quantity | `"items[0].quantity":"Must be a whole number."` | `"items[0].quantity":"Must be a whole number."` | ✅ |
| (b) field error on ZIP | `"shipping.zip":"Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789)."` | `"shipping.zip":"Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789)."` | ✅ |
| orders / lines / addresses (unchanged) | `1/1/1` | `1/1/1` | ✅ |
| cl-002 stock (unchanged) | `1` | `1` | ✅ |
