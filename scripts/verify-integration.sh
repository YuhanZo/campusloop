#!/usr/bin/env bash
# Integration checks against the running stack, through the gateway only, with database state
# recorded before and after each scenario (AC-13, AC-14, AC-18, AC-19, AC-20, AC-25).
#   Usage: start a fresh stack first (compose down -v && compose up -d --build), then
#          scripts/verify-integration.sh
#   Needs: bash, curl, and docker or podman. Output: evidence/db-state/ (or $DB_STATE_DIR)
#   Exit codes: 0 all scenarios passed, 1 a scenario failed, 2 cannot run (stack not fresh or not reachable).
set -uo pipefail

ROOT=$(cd "$(dirname "$0")/.." && pwd)
OUT="${DB_STATE_DIR:-$ROOT/evidence/db-state}"
PROJECT="${COMPOSE_PROJECT_NAME:-$(basename "$ROOT" | tr '[:upper:]' '[:lower:]')}"
if [ -f "$ROOT/.env" ]; then GATEWAY_PORT="${GATEWAY_PORT:-$(sed -n 's/^GATEWAY_PORT=//p' "$ROOT/.env")}"; fi
BASE="${BASE_URL:-http://127.0.0.1:${GATEWAY_PORT:-8080}}"

RT=$(command -v docker || command -v podman) || { echo "error: docker or podman is required" >&2; exit 2; }
DB=$("$RT" ps --filter "label=com.docker.compose.project=$PROJECT" --filter "label=com.docker.compose.service=db" --format '{{.Names}}' | head -1)
[ -n "$DB" ] || { echo "error: no running db container for compose project '$PROJECT'" >&2; exit 2; }
mkdir -p "$OUT" || { echo "error: cannot create $OUT" >&2; exit 2; }

# sql <query>: runs a query as the application user inside the db container.
sql() { "$RT" exec "$DB" sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER" campusloop "$@"' sh "$@"; }
table() { sql -t -e "$1"; }
value() { sql -N -B -e "$1"; }

STATE="SELECT ID, NAME, AVAILABLE_QUANTITY FROM ITEM WHERE ID IN ('cl-001','cl-002') ORDER BY ID;
SELECT ID, CONFIRMATION_NUMBER, CUSTOMER_NAME, TOTAL, PAYMENT_REFERENCE, STATUS FROM CUSTOMER_ORDER ORDER BY ID;
SELECT ORDER_ID, ITEM_ID, ITEM_NAME, UNIT_PRICE, QUANTITY, LINE_TOTAL FROM ORDER_LINE ORDER BY ID;
SELECT ORDER_ID, RECIPIENT_NAME, CITY, STATE, ZIP FROM SHIPPING_ADDRESS ORDER BY ID;"
counts() { value "SELECT CONCAT((SELECT COUNT(*) FROM CUSTOMER_ORDER), '/', (SELECT COUNT(*) FROM ORDER_LINE), '/', (SELECT COUNT(*) FROM SHIPPING_ADDRESS))"; }
stock() { value "SELECT AVAILABLE_QUANTITY FROM ITEM WHERE ID = '$1'"; }

# Synthetic order; $1 is the JSON items array. The card is the standard test number.
order_json() {
  printf '{"customer":{"name":"Jordan Lee","email":"jordan.lee@example.edu"},"items":%s,"shipping":{"recipientName":"Jordan Lee","addressLine1":"100 Campus Loop Dr","addressLine2":null,"city":"Columbus","state":"OH","zip":"43210"},"payment":{"cardHolderName":"Jordan Lee","cardNumber":"4111111111111111","expirationDate":"12/30","cvv":"123"}}' "$1"
}
# post <json> <body file>: prints the HTTP status.
post() { curl -s -o "$2" -w '%{http_code}' -H 'Content-Type: application/json' --data "$1" "$BASE/api/orders"; }

# Preconditions: reachable, and the seed data untouched (so expected numbers are known).
curl -s -o /dev/null --max-time 5 "$BASE/api/inventory/items" || { echo "error: gateway not reachable at $BASE" >&2; exit 2; }
if [ "$(counts)" != "0/0/0" ] || [ "$(stock cl-001)" != 3 ] || [ "$(stock cl-002)" != 1 ]; then
  echo "error: the database is not fresh (need 0 orders, cl-001 stock 3, cl-002 stock 1)." >&2
  echo "       Reset it: compose down -v && compose up -d" >&2
  exit 2
fi

failed=0
declare -a rows
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# scenario <nn> <title> <request description> <status> <body file> <expected> <checks...>
# Each check is "description|actual|expected". Writes one evidence file per scenario.
record() {
  local nn=$1 slug=$2 title=$3 request=$4 status=$5 body=$6 before=$7; shift 7
  local file="$OUT/$nn-$slug.md" result=PASS lines=""
  for check in "$@"; do
    IFS='|' read -r what actual expected <<< "$check"
    if [ "$actual" = "$expected" ]; then lines+="| $what | \`$actual\` | \`$expected\` | ✅ |"$'\n'
    else lines+="| $what | \`$actual\` | \`$expected\` | ❌ |"$'\n'; result=FAIL; fi
  done
  {
    echo "# $nn. $title"
    echo
    echo "Gateway: \`$BASE\`. Run: $(date -u '+%Y-%m-%d %H:%M UTC') by \`scripts/verify-integration.sh\`."
    echo
    echo "## Request"
    echo
    echo "$request"
    echo
    echo "## Response"
    echo
    echo "HTTP $status"
    echo
    echo '```json'
    cat "$body"; echo
    echo '```'
    echo
    echo "## Database before"
    echo
    echo '```'
    echo "$before"
    echo '```'
    echo
    echo "## Database after"
    echo
    echo '```'
    table "$STATE"
    echo '```'
    echo
    echo "## Checks: $result"
    echo
    echo "| Check | Actual | Expected | |"
    echo "|---|---|---|---|"
    printf '%s' "$lines"
  } > "$file" || { echo "error: cannot write $file" >&2; exit 2; }
  rows+=("| $nn | [$title]($nn-$slug.md) | $result |")
  [ $result = PASS ] || failed=1
  echo "$nn $title: $result"
}

# 1. Successful order (AC-18): persisted with lines, address and payment reference; stock reduced.
before=$(table "$STATE")
status=$(post "$(order_json '[{"itemId":"cl-001","quantity":2}]')" "$TMP/1.json")
conf=$(sed -n 's/.*"confirmationNumber":"\([^"]*\)".*/\1/p' "$TMP/1.json")
record 01 success "Successful order" "\`POST /api/orders\`: 2 × cl-001 (stock 3), synthetic customer and test card." \
  "$status" "$TMP/1.json" "$before" \
  "HTTP status|$status|201" \
  "orders / lines / addresses|$(counts)|1/1/1" \
  "cl-001 stock|$(stock cl-001)|1" \
  "stored confirmation number equals response|$(value "SELECT CONFIRMATION_NUMBER FROM CUSTOMER_ORDER")|${conf:-<none>}" \
  "stored total|$(value "SELECT TOTAL FROM CUSTOMER_ORDER")|90.00" \
  "payment reference is a mock PAY- token|$(value "SELECT PAYMENT_REFERENCE LIKE 'PAY-%' FROM CUSTOMER_ORDER")|1" \
  "line item|$(value "SELECT CONCAT(ITEM_ID, ' x', QUANTITY, ' = ', LINE_TOTAL) FROM ORDER_LINE")|cl-001 x2 = 90.00"

# 2. Insufficient stock (AC-19): whole order rejected, nothing written, no stock change.
before=$(table "$STATE")
status=$(post "$(order_json '[{"itemId":"cl-001","quantity":1},{"itemId":"cl-002","quantity":2}]')" "$TMP/2.json")
record 02 insufficient-stock "Insufficient stock rejects the whole order" "\`POST /api/orders\`: 1 × cl-001 (stock 1) and 2 × cl-002 (stock 1)." \
  "$status" "$TMP/2.json" "$before" \
  "HTTP status|$status|409" \
  "shortage reported|$(grep -o '"itemId":"cl-002","requested":2,"available":1' "$TMP/2.json")|\"itemId\":\"cl-002\",\"requested\":2,\"available\":1" \
  "orders / lines / addresses (unchanged)|$(counts)|1/1/1" \
  "cl-001 stock (unchanged, no partial update)|$(stock cl-001)|1" \
  "cl-002 stock (unchanged)|$(stock cl-002)|1"

# 3. Invalid requests (AC-13): field errors, nothing written.
#    a) quantity 1.9: rejected while reading the JSON; b) well-formed body with ZIP 123: field rule.
before=$(table "$STATE")
status_a=$(post "$(order_json '[{"itemId":"cl-002","quantity":1.9}]')" "$TMP/3a.json")
status_b=$(post "$(order_json '[{"itemId":"cl-002","quantity":1}]' | sed 's/"zip":"43210"/"zip":"123"/')" "$TMP/3b.json")
{ echo "a) quantity 1.9:"; cat "$TMP/3a.json"; echo; echo "b) ZIP 123:"; cat "$TMP/3b.json"; } > "$TMP/3.json"
record 03 invalid-request "Invalid requests are rejected with field errors" "Two \`POST /api/orders\`: (a) 1 × cl-002 with quantity \`1.9\`; (b) 1 × cl-002 with ZIP \`123\`." \
  "$status_a and $status_b" "$TMP/3.json" "$before" \
  "HTTP statuses|$status_a $status_b|400 400" \
  "(a) field error on quantity|$(grep -o '"items\[0\].quantity":"[^"]*"' "$TMP/3a.json")|\"items[0].quantity\":\"Must be a whole number.\"" \
  "(b) field error on ZIP|$(grep -o '"shipping.zip":"[^"]*"' "$TMP/3b.json")|\"shipping.zip\":\"Use a 5-digit ZIP or ZIP+4 (12345 or 12345-6789).\"" \
  "orders / lines / addresses (unchanged)|$(counts)|1/1/1" \
  "cl-002 stock (unchanged)|$(stock cl-002)|1"

# 4. Unknown item (AC-14): 404, nothing written.
before=$(table "$STATE")
status=$(post "$(order_json '[{"itemId":"cl-002","quantity":1},{"itemId":"cl-999","quantity":1}]')" "$TMP/4.json")
record 04 unknown-item "Unknown item is rejected" "\`POST /api/orders\`: 1 × cl-002 and 1 × cl-999 (does not exist)." \
  "$status" "$TMP/4.json" "$before" \
  "HTTP status|$status|404" \
  "error code|$(grep -o '"error":"[A-Z_]*"' "$TMP/4.json")|\"error\":\"ITEM_NOT_FOUND\"" \
  "orders / lines / addresses (unchanged)|$(counts)|1/1/1" \
  "cl-002 stock (unchanged)|$(stock cl-002)|1"

# 5. Two concurrent orders for the last unit (AC-20): exactly one wins, stock never negative.
before=$(table "$STATE")
json=$(order_json '[{"itemId":"cl-002","quantity":1}]')
post "$json" "$TMP/5a.json" > "$TMP/5a.status" &
post "$json" "$TMP/5b.json" > "$TMP/5b.status" &
wait
statuses=$(sort "$TMP/5a.status" "$TMP/5b.status" | tr '\n' ' ' | sed 's/ $//')
{ echo "First request:"; cat "$TMP/5a.json"; echo; echo "Second request:"; cat "$TMP/5b.json"; } > "$TMP/5.json"
record 05 concurrent-last-unit "Two concurrent orders for the last unit" "Two \`POST /api/orders\` sent at the same time, each 1 × cl-002 (stock 1). The losing order is stopped either by the inventory check or by the conditional update inside the transaction; both report \`available: 0\`. The forced in-transaction race is covered by \`OrderApiMySqlTest\` (AC-20, AC-20b)." \
  "$(cat "$TMP/5a.status") and $(cat "$TMP/5b.status")" "$TMP/5.json" "$before" \
  "HTTP statuses|$statuses|201 409" \
  "loser reports available 0|$(grep -ho '"available":0' "$TMP/5a.json" "$TMP/5b.json")|\"available\":0" \
  "orders / lines / addresses|$(counts)|2/2/2" \
  "cl-002 stock (not negative)|$(stock cl-002)|0"

{
  echo "# Integration evidence"
  echo
  echo "Run: $(date -u '+%Y-%m-%d %H:%M UTC') by \`scripts/verify-integration.sh\` against \`$BASE\` (gateway only)."
  echo "Each file shows the request, the response, the database before and after, and the checks."
  echo
  echo "| # | Scenario | Result |"
  echo "|---|---|---|"
  printf '%s\n' "${rows[@]}"
} > "$OUT/summary.md" || { echo "error: cannot write $OUT/summary.md" >&2; exit 2; }

echo "Summary: $OUT/summary.md"
exit $failed
