#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <backup-file.dump>" >&2
  exit 2
fi

BACKUP_FILE="$1"
CONTAINER_NAME="${CONTAINER_NAME:-softwareprofile-postgres-prod}"
DB_NAME="${DB_NAME:-software_portfolio}"
DB_USER="${DB_USER:-portfolio_user}"

if [ ! -f "${BACKUP_FILE}" ]; then
  echo "[restore] ERROR: backup file not found: ${BACKUP_FILE}" >&2
  exit 1
fi

CONTAINER_FILE="/tmp/restore-$(date +%Y%m%d-%H%M%S).dump"

cleanup() {
  docker exec "${CONTAINER_NAME}" rm -f "${CONTAINER_FILE}" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "[restore] Copying ${BACKUP_FILE} into container ${CONTAINER_NAME}..."
docker cp "${BACKUP_FILE}" "${CONTAINER_NAME}:${CONTAINER_FILE}"

echo "[restore] Restoring into database ${DB_NAME}..."
docker exec "${CONTAINER_NAME}" pg_restore -U "${DB_USER}" -d "${DB_NAME}" \
  --clean --if-exists --no-owner --no-privileges "${CONTAINER_FILE}"

echo "[restore] Restore completed successfully."
