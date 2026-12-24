#!/usr/bin/env bash
# Applies the realistic seed dataset to a PostgreSQL database running in a Docker container.
# Intended for the local/UAT application database (default: software_portfolio), not the automated
# test database. The SQL script is idempotent and uses fixed identifiers.
set -euo pipefail

CONTAINER_NAME="${CONTAINER_NAME:-softwareprofile-postgres}"
DB_NAME="${DB_NAME:-software_portfolio}"
DB_USER="${DB_USER:-portfolio_user}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SQL_FILE="${1:-${SCRIPT_DIR}/seed-real-data.sql}"

if [[ ! -f "${SQL_FILE}" ]]; then
  echo "Seed SQL file not found: ${SQL_FILE}" >&2
  exit 1
fi

CONTAINER_SQL_PATH="/tmp/seed-real-data.sql"
docker cp "${SQL_FILE}" "${CONTAINER_NAME}:${CONTAINER_SQL_PATH}"
cleanup() {
  docker exec "${CONTAINER_NAME}" rm -f "${CONTAINER_SQL_PATH}" >/dev/null 2>&1 || true
}
trap cleanup EXIT

docker exec "${CONTAINER_NAME}" psql -v ON_ERROR_STOP=1 -U "${DB_USER}" -d "${DB_NAME}" -f "${CONTAINER_SQL_PATH}"
echo "Seed dataset applied to ${DB_NAME} in ${CONTAINER_NAME}."
