# Data Model

MySQL 8, InnoDB, `utf8mb4`. One database, `campusloop`, shared by both services (see `architecture.md`, Decision 2).

## ER diagram

```mermaid
erDiagram
    CATEGORY ||--o{ ITEM : groups
    SELLER ||--o{ ITEM : lists
    CUSTOMER_ORDER ||--|{ ORDER_LINE : contains
    ITEM ||--o{ ORDER_LINE : "ordered as"
    CUSTOMER_ORDER ||--|| SHIPPING_ADDRESS : "ships to"
```

## Tables

### CATEGORY
| Column | Type | Rules |
|---|---|---|
| ID | VARCHAR(32) | PK, e.g. `textbooks` |
| NAME | VARCHAR(64) | NOT NULL |

### SELLER
| Column | Type | Rules |
|---|---|---|
| ID | BIGINT | PK, auto-increment |
| DISPLAY_NAME | VARCHAR(64) | NOT NULL |
| MAJOR | VARCHAR(64) | NOT NULL |
| CLASS_YEAR | VARCHAR(16) | NOT NULL, e.g. `Junior` |

### ITEM
| Column | Type | Rules |
|---|---|---|
| ID | VARCHAR(16) | PK, e.g. `cl-001` |
| NAME | VARCHAR(128) | NOT NULL |
| DESCRIPTION | TEXT | NOT NULL |
| ITEM_CONDITION | VARCHAR(16) | NOT NULL; `New`, `Like New`, `Good`, `Fair` |
| PRICE | DECIMAL(10,2) | NOT NULL, 0–9,999.99 |
| AVAILABLE_QUANTITY | INT | NOT NULL, ≥ 0 |
| IMAGE_URL | VARCHAR(255) | nullable |
| CATEGORY_ID | VARCHAR(32) | FK → CATEGORY, NOT NULL |
| SELLER_ID | BIGINT | FK → SELLER, NOT NULL |

### CUSTOMER_ORDER
| Column | Type | Rules |
|---|---|---|
| ID | BIGINT | PK, auto-increment |
| CONFIRMATION_NUMBER | VARCHAR(16) | UNIQUE; `CL-` + 6-digit ID, e.g. `CL-000042` |
| CUSTOMER_NAME | VARCHAR(128) | NOT NULL |
| CUSTOMER_EMAIL | VARCHAR(255) | NOT NULL |
| TOTAL | DECIMAL(10,2) | NOT NULL, ≥ 0 |
| PAYMENT_REFERENCE | VARCHAR(64) | NOT NULL; mock `PAY-<uuid>`, no card data |
| STATUS | VARCHAR(16) | NOT NULL, `Confirmed` |
| CREATED_AT | TIMESTAMP | NOT NULL, default now |

### ORDER_LINE
| Column | Type | Rules |
|---|---|---|
| ID | BIGINT | PK, auto-increment |
| ORDER_ID | BIGINT | FK → CUSTOMER_ORDER, NOT NULL |
| ITEM_ID | VARCHAR(16) | FK → ITEM, NOT NULL |
| ITEM_NAME | VARCHAR(128) | NOT NULL; snapshot at purchase |
| UNIT_PRICE | DECIMAL(10,2) | NOT NULL; snapshot at purchase |
| QUANTITY | INT | NOT NULL, > 0 |
| LINE_TOTAL | DECIMAL(10,2) | NOT NULL |

### SHIPPING_ADDRESS
| Column | Type | Rules |
|---|---|---|
| ID | BIGINT | PK, auto-increment |
| ORDER_ID | BIGINT | FK → CUSTOMER_ORDER, UNIQUE, NOT NULL |
| RECIPIENT_NAME | VARCHAR(128) | NOT NULL |
| ADDRESS_LINE_1 | VARCHAR(255) | NOT NULL |
| ADDRESS_LINE_2 | VARCHAR(255) | nullable |
| CITY | VARCHAR(64) | NOT NULL |
| STATE | CHAR(2) | NOT NULL |
| ZIP | VARCHAR(10) | NOT NULL |

## Integrity rules

- `CHECK (AVAILABLE_QUANTITY >= 0)` is the last line of defense against overselling.
- Stock is deducted with a conditional update inside the order transaction, one item at a time in ascending ID order so concurrent orders lock rows in the same order:
  `UPDATE ITEM SET AVAILABLE_QUANTITY = AVAILABLE_QUANTITY - ? WHERE ID = ? AND AVAILABLE_QUANTITY >= ?`
  Zero rows updated means insufficient stock: the current stock is read with `SELECT … FOR UPDATE` for the 409 response, and the whole transaction rolls back.
- Totals cannot overflow: at most 50 items × 99 units × 9,999.99 ≈ 49.5 million, below the DECIMAL(10,2) maximum.
- No table has a card number or CVV column.

## Seed data

All data is synthetic.

- 8 categories: Textbooks, Dorm Living, Electronics, Gaming, Sneakers & Streetwear, Fandom & Merch, Music, Sports & Outdoors.
- 6 sellers (fictional students, mixed majors and years).
- About 20 items, at least two per category. Most have quantity 1 (typical for second-hand); a few have 2–5; one has 0, to show a sold-out item.
- Seed scripts run automatically on the first database start.
