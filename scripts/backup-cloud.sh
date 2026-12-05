#!/usr/bin/env bash
set -euo pipefail
umask 077

: "${PGHOST:?}" "${PGDATABASE:?}" "${PGUSER:?}" "${PGPASSWORD:?}"
: "${R2_ENDPOINT:?}" "${R2_BUCKET:?}" "${R2_READ_KEY:?}" "${R2_READ_SECRET:?}"
: "${BACKUP_AGE_RECIPIENT:?}" "${BACKUP_S3_ENDPOINT:?}" "${BACKUP_S3_BUCKET:?}"
: "${BACKUP_S3_KEY:?}" "${BACKUP_S3_SECRET:?}" "${BACKUP_S3_REGION:?}"

if [[ "$R2_ENDPOINT" == "$BACKUP_S3_ENDPOINT" && "$R2_BUCKET" == "$BACKUP_S3_BUCKET" ]]; then
  echo 'The backup destination must be a separate bucket.' >&2
  exit 1
fi

scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
mkdir "$scratch/uploads"

export PGPORT="${PGPORT:-5432}" PGSSLMODE=verify-full PGSSLROOTCERT=system
docker run --rm -e PGHOST -e PGPORT -e PGDATABASE -e PGUSER -e PGPASSWORD \
  -e PGSSLMODE -e PGSSLROOTCERT postgres:18-alpine \
  pg_dump --format=custom --no-password > "$scratch/database.dump"

# Uploads are written before their database references, and the app never deletes these objects.
AWS_ACCESS_KEY_ID="$R2_READ_KEY" AWS_SECRET_ACCESS_KEY="$R2_READ_SECRET" AWS_DEFAULT_REGION=auto \
  aws --endpoint-url "$R2_ENDPOINT" s3 sync --only-show-errors \
    "s3://$R2_BUCKET/" "$scratch/uploads/"

name="contractoros-$(date -u +%Y%m%dT%H%M%SZ).tar.gz.age"
tar -C "$scratch" -czf - database.dump uploads | age -r "$BACKUP_AGE_RECIPIENT" -o "$scratch/$name"

AWS_ACCESS_KEY_ID="$BACKUP_S3_KEY" AWS_SECRET_ACCESS_KEY="$BACKUP_S3_SECRET" AWS_DEFAULT_REGION="$BACKUP_S3_REGION" \
  aws --endpoint-url "$BACKUP_S3_ENDPOINT" s3 cp --only-show-errors \
    "$scratch/$name" "s3://$BACKUP_S3_BUCKET/contractoros/$name"
