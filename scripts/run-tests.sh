#!/usr/bin/env bash
# Runs every automated test (both services and the storefront) and saves the output as evidence.
#   Usage: scripts/run-tests.sh
#   Needs: JDK 21+, Maven 3.9+, Node 22+, and Docker or Podman (the service tests start MySQL 8.4
#   in a container with Testcontainers). Output: evidence/test-results/ (or $TEST_RESULTS_DIR)
#   Exit codes: 0 all suites passed, 1 a suite failed, 2 the results could not be written.
set -uo pipefail

ROOT=$(cd "$(dirname "$0")/.." && pwd)
OUT="${TEST_RESULTS_DIR:-$ROOT/evidence/test-results}"
mkdir -p "$OUT" || { echo "error: cannot create $OUT" >&2; exit 2; }

# Testcontainers talks to the Docker API. With Podman only, point it at Podman's socket
# (start it once with: systemctl --user enable --now podman.socket).
if [ -z "${DOCKER_HOST:-}" ] && ! command -v docker >/dev/null 2>&1 && command -v podman >/dev/null 2>&1; then
  export DOCKER_HOST="unix://$(podman info --format '{{.Host.RemoteSocket.Path}}')"
fi

failed=0
declare -a rows

# Logs are committed as evidence: replace the home directory and user name (personal data) with
# placeholders. Portable (no sed -i), so it also works with BSD sed on macOS.
redact() {
  local file=$1
  sed -e "s#${HOME}#~#g" -e "s#started by ${USER:-$(id -un)} #started by <user> #g" "$file" > "$file.tmp" && mv "$file.tmp" "$file"
}

# run <name> <dir> <command...>: runs a suite, keeps its full log and its pass/fail line.
run() {
  local name=$1 dir=$2; shift 2
  echo "==> $name"
  # A log that cannot be written is a results problem (exit 2), not a test failure.
  : > "$OUT/$name.log" 2>/dev/null || { echo "error: cannot write $OUT/$name.log" >&2; exit 2; }
  (cd "$ROOT/$dir" && "$@") > "$OUT/$name.log" 2>&1
  local status=$?
  redact "$OUT/$name.log"
  local result
  if [ "$name" = frontend ]; then
    result=$(grep -E '^\s+Tests\s' "$OUT/$name.log" | tail -1 | sed -E 's/\x1b\[[0-9;]*m//g; s/^\s+//')
  else
    result=$(grep -E 'Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$' "$OUT/$name.log" | tail -1 | sed 's/^\[[A-Z]*\] //')
  fi
  if [ $status -eq 0 ]; then rows+=("| $name | PASS | $result |"); else rows+=("| $name | **FAIL** (exit $status) | $result |"); failed=1; fi
  echo "    ${result:-no summary found} (exit $status)"
}

run inventory-service services/inventory-service mvn -B test
run order-service services/order-service mvn -B test
# A clean install from package-lock.json is part of the step: if it fails, the frontend fails.
run frontend frontend sh -c 'npm ci --no-audit --no-fund && npm test -- --reporter=verbose'

{
  echo "# Test results"
  echo
  echo "Run: $(date -u '+%Y-%m-%d %H:%M UTC') by \`scripts/run-tests.sh\`. Full logs: \`<suite>.log\` in this folder."
  echo
  echo "| Suite | Result | Summary |"
  echo "|---|---|---|"
  printf '%s\n' "${rows[@]}"
  echo
  echo "Environment:"
  echo
  echo '```'
  # The JDK that ran the service tests is Maven's (JAVA_HOME), not necessarily the java on the PATH.
  mvn -v 2>/dev/null | head -1
  mvn -v 2>/dev/null | grep 'Java version' | sed 's/, runtime.*//' 
  echo "node $(node -v)"
  (docker --version 2>/dev/null || podman --version 2>/dev/null)
  echo '```'
} > "$OUT/summary.md" || { echo "error: could not write $OUT/summary.md" >&2; exit 2; }

echo "Summary: $OUT/summary.md"
exit $failed
