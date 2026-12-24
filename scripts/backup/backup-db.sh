#!/usr/bin/env bash
set -euo pipefail

CONTAINER_NAME="${CONTAINER_NAME:-softwareprofile-postgres-prod}"
DB_NAME="${DB_NAME:-software_portfolio}"
DB_USER="${DB_USER:-portfolio_user}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP_DIR="${BACKUP_DIR:-${SCRIPT_DIR}/../../backups}"
RETENTION_DAYS="${RETENTION_DAYS:-30}"

mkdir -p "${BACKUP_DIR}"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
FILE_NAME="${DB_NAME}-${TIMESTAMP}.dump"
HOST_FILE="${BACKUP_DIR}/${FILE_NAME}"
CONTAINER_FILE="/tmp/${FILE_NAME}"

cleanup() {
  docker exec "${CONTAINER_NAME}" rm -f "${CONTAINER_FILE}" >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "[backup] Dumping ${DB_NAME} from container ${CONTAINER_NAME}..."
docker exec "${CONTAINER_NAME}" pg_dump -U "${DB_USER}" -d "${DB_NAME}" -Fc -Z 6 -f "${CONTAINER_FILE}"
docker cp "${CONTAINER_NAME}:${CONTAINER_FILE}" "${HOST_FILE}"

if [ ! -s "${HOST_FILE}" ]; then
  echo "[backup] ERROR: backup file is empty: ${HOST_FILE}" >&2
  exit 1
fi

echo "[backup] Created ${HOST_FILE} ($(wc -c < "${HOST_FILE}") bytes)"

find "${BACKUP_DIR}" -maxdepth 1 -type f -name "${DB_NAME}-*.dump" -mtime +"${RETENTION_DAYS}" -print -delete
