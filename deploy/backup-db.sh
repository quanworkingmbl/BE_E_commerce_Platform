#!/bin/sh
# Backup PostgreSQL database from Docker compose stack
# Usage: ./backup-db.sh [output_dir]

set -e
OUTPUT_DIR="${1:-./backups}"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
mkdir -p "$OUTPUT_DIR"

docker exec ecommerce-db pg_dump -U "${DB_USER:-ecommerce}" "${DB_NAME:-ecommerce}" \
  > "$OUTPUT_DIR/ecommerce_${TIMESTAMP}.sql"

echo "Backup saved to $OUTPUT_DIR/ecommerce_${TIMESTAMP}.sql"
